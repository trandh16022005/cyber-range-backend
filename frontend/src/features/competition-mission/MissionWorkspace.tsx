import SharedSecurityWorkbench from './SharedSecurityWorkbench'
import InvestigationWorkbench from './InvestigationWorkbench'
import {
    useCallback,
    useEffect,
    useState,
} from 'react'

import {
    CheckCircle2,
    ClipboardList,
    Database,
    Lock,
    Play,
    RefreshCw,
    Send,
    Shield,
} from 'lucide-react'

import { missionService } from './missionService'

import type {
    MatchMission,
    MissionDataset,
    MissionSide,
    MissionStatus,
    MissionValidationResult,
} from './mission.types'

interface Props {
    matchId: number
    side: MissionSide
}

const categories = [
    'ASSET_GOVERNANCE',
    'POLICY_DEVIATION',
    'AUTHENTICATION_ANOMALY',
    'IDENTITY_RISK',
    'CONFIGURATION_DRIFT',
    'CONTROL_REVIEW',
    'SERVICE_DISRUPTION',
    'CORRELATED_INCIDENT',
    'REMEDIATION_REQUIRED',
    'IDENTITY_PROTECTION',
    'BASELINE_RESTORATION',
    'RECOVERY_REQUIRED',
    'FINAL_REVIEW',
]

const statusStyles: Record<MissionStatus, string> = {
    LOCKED:
        'bg-slate-700 text-slate-300',
    AVAILABLE:
        'bg-blue-900 text-blue-200',
    IN_PROGRESS:
        'bg-amber-900 text-amber-200',
    SUBMITTED:
        'bg-violet-900 text-violet-200',
    COMPLETED:
        'bg-emerald-900 text-emerald-200',
}

const phaseNames = [
    'Enterprise Operations Baseline',
    'Authentication Anomaly',
    'Identity Security Alert',
    'Configuration Integrity Alert',
    'Service Continuity Incident',
    'Enterprise Incident Response',
]

function errorMessage(error: unknown): string {
    if (typeof error === 'object' && error !== null) {
        const value = error as {
            response?: {
                data?: {
                    message?: string
                }
            }
            message?: string
        }

        return value.response?.data?.message
            ?? value.message
            ?? 'Mission request failed.'
    }

    return String(error)
}

function StatusBadge({
    status,
}: {
    status: MissionStatus
}) {
    return (
        <span className={
            `rounded-full px-2 py-1 text-xs font-semibold ${
                statusStyles[status] ?? 'bg-slate-700'
            }`
        }>
            {status.replace(/_/g, ' ')}
        </span>
    )
}

function MissionWorkspaceContent({
    matchId,
    side,
}: Props) {

    const [missions, setMissions] =
        useState<MatchMission[]>([])

    const [selectedId, setSelectedId] =
        useState<number | null>(null)

    const [dataset, setDataset] =
        useState<MissionDataset | null>(null)

    const [recordId, setRecordId] = useState('')
    const [category, setCategory] = useState('')
    const [justification, setJustification] =
        useState('')

    const [result, setResult] =
        useState<MissionValidationResult | null>(null)

    const [loading, setLoading] = useState(true)
    const [busy, setBusy] = useState(false)

    const [error, setError] =
        useState<string | null>(null)

    const [notice, setNotice] =
        useState<string | null>(null)

    const isWhite = side === 'WHITE'

    const selected = missions.find(
        mission => mission.id === selectedId,
    )

    const completed = missions.filter(
        mission => mission.status === 'COMPLETED',
    ).length

    const submitted = missions.filter(
        mission => mission.status === 'SUBMITTED',
    ).length

    const available = missions.filter(
        mission =>
            mission.status === 'AVAILABLE'
            || mission.status === 'IN_PROGRESS',
    ).length

    const budget = missions.reduce(
        (total, mission) =>
            total + mission.definition.points,
        0,
    )

    const progress = missions.length
        ? Math.round(completed / missions.length * 100)
        : 0

    const refresh = useCallback(
        async (signal?: AbortSignal) => {
            const data = await missionService.list(
                matchId,
                signal,
            )

            if (signal?.aborted) return

            setMissions(data)

            setSelectedId(current => {
                if (
                    current !== null
                    && data.some(item => item.id === current)
                ) {
                    return current
                }

                return data.find(
                    item => item.status === 'AVAILABLE'
                        || item.status === 'IN_PROGRESS',
                )?.id ?? data[0]?.id ?? null
            })
        },
        [matchId],
    )

    useEffect(() => {
        const controller = new AbortController()
        let active = true
        let timer: ReturnType<typeof setTimeout>

        async function poll() {
            try {
                await refresh(controller.signal)
            } catch (failure) {
                if (active) {
                    setError(errorMessage(failure))
                }
            } finally {
                if (active) {
                    setLoading(false)
                    timer = setTimeout(poll, 5000)
                }
            }
        }

        void poll()

        return () => {
            active = false
            controller.abort()
            clearTimeout(timer)
        }
    }, [refresh])

    const canReadDataset =
        selected !== undefined
        && selected.status !== 'LOCKED'

    useEffect(() => {
        const controller = new AbortController()

        setDataset(null)
        setRecordId('')
        setCategory('')
        setJustification('')
        setResult(null)

        if (selectedId === null || !canReadDataset) {
            return () => controller.abort()
        }

        missionService.dataset(
            matchId,
            selectedId,
            controller.signal,
        ).then(data => {
            if (!controller.signal.aborted) {
                setDataset(data)
            }
        }).catch(failure => {
            if (!controller.signal.aborted) {
                setError(errorMessage(failure))
            }
        })

        return () => controller.abort()
    }, [matchId, selectedId, canReadDataset])

    async function perform(
        action: () => Promise<void>,
    ) {
        setBusy(true)
        setError(null)
        setNotice(null)

        try {
            await action()
            await refresh()
        } catch (failure) {
            setError(errorMessage(failure))
        } finally {
            setBusy(false)
        }
    }

    function initialize() {
        void perform(async () => {
            const response =
                await missionService.initialize(matchId)

            setNotice(
                `${response.created} missions created. `
                + `${response.total} missions configured.`,
            )
        })
    }

    function startMission() {
        if (!selected) return

        void perform(async () => {
            await missionService.start(
                matchId,
                selected.id,
            )

            setNotice('Mission started.')
        })
    }

    function submitAnswer() {
        if (!selected) return

        void perform(async () => {
            const response = await missionService.submit(
                matchId,
                selected.id,
                {
                    recordId,
                    category,
                    justification: justification.trim(),
                },
            )

            setResult(response)
        })
    }

    const accent = side === 'RED'
        ? 'text-red-300'
        : side === 'BLUE'
            ? 'text-blue-300'
            : 'text-violet-300'

    const buttonColor = side === 'RED'
        ? 'bg-red-700 hover:bg-red-600'
        : side === 'BLUE'
            ? 'bg-blue-700 hover:bg-blue-600'
            : 'bg-violet-700 hover:bg-violet-600'

    const columns = dataset?.records.length
        ? Array.from(new Set(
            dataset.records.flatMap(
                record => Object.keys(record),
            ),
        ))
        : []

    return (
        <section className="my-6 space-y-5 rounded-xl
            border border-slate-700 bg-slate-950
            p-5 text-slate-100 shadow-lg">

            <header className="flex flex-wrap items-center
                justify-between gap-4">

                <div>
                    <div className={`flex items-center gap-2 ${accent}`}>
                        <Shield size={22} />

                        <h2 className="text-xl font-bold">
                            {isWhite
                                ? 'Competition Mission Control'
                                : `${side} Team Mission Workspace`}
                        </h2>
                    </div>

                    <p className="mt-1 text-sm text-slate-400">
                        Nexus Enterprise / Match #{matchId}
                    </p>
                </div>

                <div className="flex gap-2">
                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => void perform(async () => {})}
                        className="flex items-center gap-2 rounded-lg
                            border border-slate-600 px-3 py-2
                            text-sm hover:bg-slate-800
                            disabled:opacity-50"
                    >
                        <RefreshCw size={16} />
                        Refresh
                    </button>

                    {isWhite && (
                        <button
                            type="button"
                            disabled={busy}
                            onClick={initialize}
                            className={`rounded-lg px-4 py-2
                                text-sm font-semibold
                                disabled:opacity-50 ${buttonColor}`}
                        >
                            Initialize Missions
                        </button>
                    )}
                </div>
            </header>

            {error && (
                <div role="alert"
                    className="rounded-lg border border-red-800
                        bg-red-950 p-3 text-sm text-red-200">
                    {error}
                </div>
            )}

            {notice && (
                <div className="rounded-lg border border-emerald-800
                    bg-emerald-950 p-3 text-sm text-emerald-200">
                    {notice}
                </div>
            )}

            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
                {[
                    ['MISSIONS', missions.length],
                    ['AVAILABLE', available],
                    ['SUBMITTED', submitted],
                    ['COMPLETED', completed],
                ].map(([label, value]) => (
                    <div key={label}
                        className="rounded-lg border border-slate-700
                            bg-slate-900 p-4">
                        <p className="text-xs text-slate-400">
                            {label}
                        </p>
                        <p className={`mt-1 text-2xl font-bold ${accent}`}>
                            {value}
                        </p>
                    </div>
                ))}
            </div>

            <div>
                <div className="mb-2 flex justify-between
                    text-xs text-slate-400">
                    <span>Mission completion</span>
                    <span>{progress}% / {budget} point budget</span>
                </div>

                <div className="h-2 overflow-hidden rounded-full
                    bg-slate-800">
                    <div className="h-full rounded-full
                        bg-emerald-500 transition-all"
                        style={{ width: `${progress}%` }} />
                </div>
            </div>

            {loading && (
                <p className="text-sm text-slate-400">
                    Loading missions...
                </p>
            )}

            {!loading && missions.length === 0 && (
                <div className="rounded-lg border border-dashed
                    border-slate-600 p-8 text-center">

                    <ClipboardList
                        className="mx-auto mb-3 text-slate-500"
                        size={32}
                    />

                    <h3 className="font-semibold">
                        No initialized missions
                    </h3>

                    <p className="mt-2 text-sm text-slate-400">
                        {isWhite
                            ? 'Initialize missions when the match is running and the Arena is ready.'
                            : 'Waiting for WHITE Team to initialize the mission catalog.'}
                    </p>
                </div>
            )}

            <SharedSecurityWorkbench
                matchId={matchId}
                isWhite={isWhite}
                side={side}
            />

            {missions.length > 0 && (
                <div className="grid gap-5 xl:grid-cols-[320px_minmax(0,1fr)]">

                    <aside className="space-y-2">
                        <h3 className="mb-3 text-sm font-bold
                            uppercase text-slate-400">
                            Mission Navigator
                        </h3>

                        {missions.map(mission => (
                            <button
                                type="button"
                                key={mission.id}
                                disabled={busy}
                                onClick={() => setSelectedId(mission.id)}
                                className={`w-full rounded-lg border
                                    p-3 text-left transition
                                    disabled:opacity-70 ${
                                        selectedId === mission.id
                                            ? 'border-slate-400 bg-slate-800'
                                            : 'border-slate-700 bg-slate-900 hover:bg-slate-800'
                                    }`}
                            >
                                <div className="flex items-center
                                    justify-between gap-2">

                                    <span className="text-xs font-bold
                                        text-slate-400">
                                        {mission.mission_code}
                                    </span>

                                    <StatusBadge
                                        status={mission.status}
                                    />
                                </div>

                                <div className="mt-2 flex
                                    items-center gap-2">

                                    {mission.status === 'LOCKED'
                                        ? <Lock size={15} />
                                        : mission.status === 'COMPLETED'
                                            ? <CheckCircle2
                                                size={15}
                                                className="text-emerald-400"
                                            />
                                            : <ClipboardList size={15} />
                                    }

                                    <span className="text-sm font-medium">
                                        {mission.definition.title}
                                    </span>
                                </div>

                                <p className="mt-2 text-xs text-slate-400">
                                    Phase {mission.definition.phase}
                                    {' / '}
                                    {mission.definition.points} points
                                </p>
                            </button>
                        ))}
                    </aside>

                    {selected && (
                        <main className="min-w-0 space-y-5
                            rounded-xl border border-slate-700
                            bg-slate-900 p-5">

                            <div className="flex flex-wrap
                                items-start justify-between gap-3">

                                <div>
                                    <p className="text-xs text-slate-400">
                                        Phase {selected.definition.phase}
                                        {' / '}
                                        {phaseNames[
                                            selected.definition.phase - 1
                                        ]}
                                    </p>

                                    <h3 className="mt-2 text-xl font-bold">
                                        {selected.mission_code}
                                        {' - '}
                                        {selected.definition.title}
                                    </h3>
                                </div>

                                <StatusBadge status={selected.status} />
                            </div>

                            <div className="rounded-lg border
                                border-slate-700 bg-slate-950 p-4">

                                <h4 className="font-semibold">
                                    Mission Briefing
                                </h4>

                                <p className="mt-2 text-sm text-slate-300">
                                    {selected.definition.briefing}
                                </p>

                                <h4 className="mt-4 font-semibold">
                                    Required Task
                                </h4>

                                <p className="mt-2 text-sm text-slate-300">
                                    {selected.definition.required_task}
                                </p>
                            </div>

                            {selected.status === 'LOCKED' && (
                                <div className="rounded-lg bg-slate-800
                                    p-6 text-center">
                                    <Lock className="mx-auto mb-2" />
                                    Complete prerequisite missions
                                    to unlock this mission.
                                </div>
                            )}

                            {selected.status === 'AVAILABLE'
                                && !isWhite && (
                                <button
                                    type="button"
                                    disabled={busy}
                                    onClick={startMission}
                                    className={`flex items-center gap-2
                                        rounded-lg px-5 py-3 font-semibold
                                        disabled:opacity-50 ${buttonColor}`}
                                >
                                    <Play size={17} />
                                    Start Mission
                                </button>
                            )}

                            {dataset && !isWhite && (
                                <InvestigationWorkbench
                                    key={`${matchId}:${selectedId}`}
                                    dataset={dataset}
                                />
                            )}


            {dataset && (
                                <div className="space-y-3">
                                    <div className="flex items-center gap-2">
                                        <Database size={19} />

                                        <h4 className="font-semibold">
                                            Investigation Dataset
                                        </h4>
                                    </div>

                                    <p className="text-xs text-slate-400">
                                        {dataset.datasetType}
                                        {' / '}
                                        {dataset.records.length} records
                                        {' / '}
                                        Simulated enterprise data
                                    </p>

                                    <p className="rounded-lg border
                                        border-blue-900 bg-blue-950
                                        p-3 text-sm text-blue-200">
                                        {dataset.instructions}
                                    </p>

                                    <div className="overflow-x-auto
                                        rounded-lg border border-slate-700">

                                        <table className="w-full text-left
                                            text-xs">

                                            <thead className="bg-slate-800">
                                                <tr>
                                                    {!isWhite && (
                                                        <th className="p-3">
                                                            Select
                                                        </th>
                                                    )}

                                                    {columns.map(column => (
                                                        <th
                                                            key={column}
                                                            className="whitespace-nowrap p-3"
                                                        >
                                                            {column}
                                                        </th>
                                                    ))}
                                                </tr>
                                            </thead>

                                            <tbody>
                                                {dataset.records.map(
                                                    (record, index) => {

                                                        const id = String(
                                                            record.recordId ?? index,
                                                        )

                                                        return (
                                                            <tr key={id}
                                                                className={`border-t
                                                                    border-slate-700 ${
                                                                        recordId === id
                                                                            ? 'bg-blue-950'
                                                                            : 'hover:bg-slate-800'
                                                                    }`}>

                                                                {!isWhite && (
                                                                    <td className="p-3">
                                                                        <input
                                                                            type="radio"
                                                                            name={`record-${selected.id}`}
                                                                            aria-label={`Select record ${id}`}
                                                                            checked={recordId === id}
                                                                            disabled={
                                                                                busy
                                                                                || selected.status !== 'IN_PROGRESS'
                                                                            }
                                                                            onChange={() => setRecordId(id)}
                                                                        />
                                                                    </td>
                                                                )}

                                                                {columns.map(column => (
                                                                    <td
                                                                        key={column}
                                                                        className="min-w-24 p-3 text-slate-300"
                                                                    >
                                                                        {typeof record[column] === 'object'
                                                                            ? JSON.stringify(record[column])
                                                                            : String(record[column] ?? '-')}
                                                                    </td>
                                                                ))}
                                                            </tr>
                                                        )
                                                    },
                                                )}
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            )}

                            {!isWhite
                                && selected.status === 'IN_PROGRESS'
                                && dataset && (

                                <form
                                    className="space-y-4 rounded-lg
                                        border border-slate-700
                                        bg-slate-950 p-4"
                                    onSubmit={event => {
                                        event.preventDefault()
                                        submitAnswer()
                                    }}
                                >
                                    <h4 className="font-semibold">
                                        Submit Investigation Findings
                                    </h4>

                                    <label className="block space-y-2">
                                        <span className="text-sm">
                                            Selected Record
                                        </span>

                                        <input
                                            value={recordId}
                                            readOnly
                                            placeholder="Select a record above"
                                            className="w-full rounded-lg
                                                border border-slate-700
                                                bg-slate-900 p-3 text-sm"
                                        />
                                    </label>

                                    <label className="block space-y-2">
                                        <span className="text-sm">
                                            Finding Category
                                        </span>

                                        <select
                                            value={category}
                                            disabled={busy}
                                            required
                                            onChange={event =>
                                                setCategory(event.target.value)
                                            }
                                            className="w-full rounded-lg
                                                border border-slate-700
                                                bg-slate-900 p-3 text-sm"
                                        >
                                            <option value="">
                                                Select classification
                                            </option>

                                            {categories.map(value => (
                                                <option
                                                    key={value}
                                                    value={value}
                                                >
                                                    {value.replace(/_/g, ' ')}
                                                </option>
                                            ))}
                                        </select>
                                    </label>

                                    <label className="block space-y-2">
                                        <span className="text-sm">
                                            Investigation Justification
                                        </span>

                                        <textarea
                                            value={justification}
                                            disabled={busy}
                                            required
                                            minLength={30}
                                            maxLength={4000}
                                            rows={5}
                                            onChange={event =>
                                                setJustification(event.target.value)
                                            }
                                            placeholder="Explain the finding and its security significance..."
                                            className="w-full rounded-lg
                                                border border-slate-700
                                                bg-slate-900 p-3 text-sm"
                                        />
                                    </label>

                                    <p className="text-xs text-slate-400">
                                        {justification.trim().length}
                                        {' / 4000 characters'}
                                        {' / Minimum 30'}
                                    </p>

                                    <button
                                        type="submit"
                                        disabled={
                                            busy
                                            || !recordId
                                            || !category
                                            || justification.trim().length < 30
                                        }
                                        className={`flex items-center gap-2
                                            rounded-lg px-5 py-3 font-semibold
                                            disabled:cursor-not-allowed
                                            disabled:opacity-50 ${buttonColor}`}
                                    >
                                        <Send size={16} />
                                        {busy
                                            ? 'Submitting...'
                                            : 'Submit Findings'}
                                    </button>
                                </form>
                            )}

                            {result && (
                                <div className={`rounded-lg border p-4
                                    text-sm ${
                                        result.accepted
                                            ? 'border-emerald-800 bg-emerald-950 text-emerald-200'
                                            : 'border-red-800 bg-red-950 text-red-200'
                                    }`}>
                                    {result.message}
                                </div>
                            )}

                            {selected.status === 'SUBMITTED' && (
                                <div className="rounded-lg border
                                    border-violet-800 bg-violet-950
                                    p-4 text-sm text-violet-200">
                                    Findings validated.
                                    Awaiting WHITE Team review.
                                </div>
                            )}

                            {selected.status === 'COMPLETED' && (
                                <div className="flex items-center gap-2
                                    rounded-lg border border-emerald-800
                                    bg-emerald-950 p-4 text-emerald-200">
                                    <CheckCircle2 size={18} />
                                    Mission completed.
                                </div>
                            )}
                        </main>
                    )}
                </div>
            )}
        </section>
    )
}

export default function MissionWorkspace(props: Props) {
    return (
        <MissionWorkspaceContent
            key={`${props.matchId}:${props.side}`}
            {...props}
        />
    )
}