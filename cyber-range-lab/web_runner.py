"""Host transport for the fixed Web Compose project. Called by the managed product runner."""
import json
from pathlib import Path
import subprocess
from urllib.error import HTTPError
from uuid import UUID

COMPOSE = Path(__file__).resolve().parent / "web" / "compose.yaml"
COMPONENTS = ("web-server", "web-application", "event-generator", "event-collector")


def tick(job, backend, runner_token, collector_token, env):
    session = UUID(job["id"])
    path = f"/web/{session}"

    def compose(*args, data=None, timeout=30):
        return subprocess.run(["docker", "compose", "-f", str(COMPOSE), "-p", f"cyber-range-web-{session}", *args],
                              input=data, capture_output=True, text=True, env=env, timeout=timeout, check=True).stdout

    def component(name, *args, data=None):
        return compose("exec", "-T", name, "python3", "/opt/web/web_lab.py", *args, data=data)

    def services():
        output = compose("ps", "--all", "--format", "json").strip()
        rows = json.loads(output) if output.startswith("[") else [json.loads(line) for line in output.splitlines()]
        return {r["Service"]: r for r in rows}

    health = dict.fromkeys(("server", "application", "generator", "collector", "http", "logging", "linked"), False)

    def report(status, error=None):
        backend(path + "/heartbeat", runner_token, {"status": status, "health": {**health, "error": error}})

    try:
        state = services()
        if not job["desiredRunning"]:
            if state:
                compose("stop", timeout=60)
            report("STOPPED")
            return
        if any(state.get(name, {}).get("State") != "running" for name in COMPONENTS):
            report("STARTING")
            inspect = subprocess.run(["docker", "image", "inspect", "cyber-range-web:v2"],
                                     env=env, timeout=15, capture_output=True)
            if inspect.returncode:
                base = subprocess.run(["docker", "image", "inspect", "cyber-range-lab-tooling:local"],
                                      env=env, timeout=15, capture_output=True)
                if base.returncode:
                    subprocess.run(["docker", "compose", "-f", str(COMPOSE.parent.parent / "compose.yaml"),
                                    "build", "event-collector"], env=env, timeout=240, check=True, capture_output=True)
                compose("build", "web-server", timeout=180)
            compose("up", "--detach", "--no-build", "--pull", "never", timeout=90)
            state = services()
        for key, name in zip(("server", "application", "generator", "collector"), COMPONENTS):
            health[key] = state.get(name, {}).get("Health") == "healthy"
        health["http"] = health["server"] and health["application"]
        health["logging"] = health["collector"]
        if all(health[key] for key in ("server", "application", "generator")) and job.get("connectionRequest"):
            request = UUID(job["connectionRequest"])
            try:
                component("event-generator", "probe", "target")
                connected = True
            except subprocess.CalledProcessError:
                connected = False
            backend(f"{path}/probe/{request}", runner_token, {"success": connected})
        if health["generator"] and job.get("runId"):
            component("event-generator", "generate", str(UUID(job["runId"])), job["activatedAt"])
        if health["http"] and health["generator"]:
            try:
                reads = backend(path + "/catalog", runner_token)
            except HTTPError as exc:
                if exc.code != 404:
                    raise
                reads = []
            for request in reads:
                read_id = UUID(request["id"])
                try:
                    status = int(component("event-generator", "catalog", str(read_id)).strip())
                except (ValueError, subprocess.SubprocessError):
                    status = 0
                backend(f"{path}/catalog/{read_id}", runner_token, {"status": status})
        if health["collector"]:
            records = json.loads(component("event-collector", "read"))
            receipts = backend(path + "/events", collector_token, records)
            if receipts:
                component("event-collector", "ack", data=json.dumps(receipts))
            health["linked"] = True
        if all(health.values()):
            report("RUNNING")
        elif any(r.get("Health") == "starting" for r in state.values()):
            report("STARTING")
        else:
            report("ERROR", "Một hoặc nhiều kiểm tra dịch vụ Web chưa đạt.")
    except (OSError, ValueError, RuntimeError, subprocess.SubprocessError) as exc:
        report("ERROR", "Runner Web: " + type(exc).__name__)
