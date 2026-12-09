import {
    ShieldCheck,
    LockKeyhole,
    Fingerprint,
    FileCheck,
    KeyRound,
    Flag,
    CheckCircle2,
    ArrowRight,
    RefreshCw,
} from 'lucide-react'

import type {
    OSIVaultSessionResponse,
    OSIVaultFinalPhase,
    OSIVaultFinalPhaseStatus,
} from '../../osivault.types'

interface OSIVaultFinalDashboardProps {
    session: OSIVaultSessionResponse
    busy: boolean
    onOpenPhase: (phase: OSIVaultFinalPhase) => void
    onRefresh: () => void
}

const phaseIcons = {
    CROSS_LAYER_INTEGRITY: Fingerprint,
    FINAL_MESSAGE_RECONSTRUCTION: FileCheck,
    VAULT_AUTHORIZATION: KeyRound,
}

const phaseDescriptions = {
    CROSS_LAYER_INTEGRITY:
        'Verify the integrity of the recovered artifact chain.',

    FINAL_MESSAGE_RECONSTRUCTION:
        'Reconstruct the original message and recovery manifest.',

    VAULT_AUTHORIZATION:
        'Associate the seven recovered layer keys with their corresponding records.',
}

const statusStyles: Record<OSIVaultFinalPhaseStatus, string> = {
    LOCKED: 'bg-slate-800 text-slate-400',
    AVAILABLE: 'bg-cyan-500/10 text-cyan-300',
    IN_PROGRESS: 'bg-amber-500/10 text-amber-300',
    COMPLETED: 'bg-emerald-500/10 text-emerald-300',
}

function formatScore(value: number): string {
    return value.toLocaleString('en-US', {
        maximumFractionDigits: 2,
    })
}

export default function OSIVaultFinalDashboard({
                                                   session,
                                                   busy,
                                                   onOpenPhase,
                                                   onRefresh,
                                               }: OSIVaultFinalDashboardProps) {

    const vault = session.finalVault

    const progress = vault.maxScore > 0
        ? Math.min(
            100,
            Math.max(
                0,
                vault.awardedScore / vault.maxScore * 100,
            ),
        )
        : 0

    const metrics = [
        {
            label: 'Completed Missions',
            value: session.completedMissions,
            total: session.totalMissions,
        },
        {
            label: 'Recovered Layer Keys',
            value: session.recoveredLayerKeys,
            total: session.totalLayers,
        },
        {
            label: 'Final Phases',
            value: vault.completedPhases,
            total: vault.totalPhases,
        },
        {
            label: 'Verified Artifacts',
            value: vault.recoveredArtifacts,
            total: vault.totalArtifacts,
        },
    ]

    return (
        <section className="space-y-6 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* HEADER */}

            <div className="flex flex-wrap items-center justify-between gap-4">

                <div className="flex items-center gap-4">

                    <div className="rounded-xl border border-cyan-500/30 bg-cyan-500/10 p-3">

                        <ShieldCheck className="h-8 w-8 text-cyan-400" />

                    </div>

                    <div>

                        <p className="text-xs font-semibold uppercase tracking-widest text-cyan-400">
                            Operation Last Signal
                        </p>

                        <h2 className="mt-1 text-2xl font-bold">
                            Beyond the Seven Layers
                        </h2>

                        <p className="mt-1 text-sm text-slate-400">
                            NEXUS-07 — Final Recovery Vault
                        </p>

                    </div>

                </div>

                <button
                    type="button"
                    disabled={busy}
                    onClick={onRefresh}
                    className="flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
                >

                    <RefreshCw
                        className={`h-4 w-4 ${busy ? 'animate-spin' : ''}`}
                    />

                    Refresh

                </button>

            </div>

            {/* VAULT STATUS */}

            <div className="flex items-center gap-3 rounded-xl border border-slate-700 bg-slate-900 p-4">

                {vault.completed ? (
                    <CheckCircle2 className="h-6 w-6 text-emerald-400" />
                ) : vault.unlocked ? (
                    <ShieldCheck className="h-6 w-6 text-cyan-400" />
                ) : (
                    <LockKeyhole className="h-6 w-6 text-slate-400" />
                )}

                <div>

                    <p className="text-sm font-semibold">
                        {vault.status.replace(/_/g, ' ')}
                    </p>

                    <p className="mt-1 text-xs text-slate-400">

                        {vault.completed
                            ? 'Operation Last Signal completed.'
                            : vault.unlocked
                                ? 'Final recovery procedures are available.'
                                : 'Complete all missions and recover all seven layer keys.'}

                    </p>

                </div>

            </div>

            {/* METRICS */}

            <div className="grid grid-cols-2 gap-3 xl:grid-cols-4">

                {metrics.map(metric => (

                    <div
                        key={metric.label}
                        className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                    >

                        <p className="text-xs text-slate-400">
                            {metric.label}
                        </p>

                        <p className="mt-2 text-2xl font-bold text-cyan-300">

                            {metric.value}

                            <span className="text-sm font-normal text-slate-500">
                                {' / '}{metric.total}
                            </span>

                        </p>

                    </div>

                ))}

            </div>

            {/* FINAL PHASES */}

            <div className="space-y-3">

                <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-400">
                    Final Vault Progression
                </h3>

                {[...vault.phases]
                    .sort((a, b) => a.sequence - b.sequence)
                    .map(phase => {

                        const PhaseIcon = phaseIcons[phase.phase]

                        const active =
                            vault.currentPhase === phase.phase &&
                            phase.accessible &&
                            !phase.completed

                        return (

                            <article
                                key={phase.phase}
                                className={`rounded-xl border p-4 ${
                                    active
                                        ? 'border-cyan-500/50 bg-cyan-950/20'
                                        : 'border-slate-800 bg-slate-900'
                                }`}
                            >

                                <div className="flex flex-wrap items-start gap-4">

                                    <div className="rounded-lg bg-slate-800 p-3">

                                        <PhaseIcon
                                            className={`h-6 w-6 ${
                                                phase.completed
                                                    ? 'text-emerald-400'
                                                    : active
                                                        ? 'text-cyan-400'
                                                        : 'text-slate-500'
                                            }`}
                                        />

                                    </div>

                                    <div className="min-w-0 flex-1">

                                        <p className="text-xs font-semibold tracking-widest text-slate-500">
                                            PHASE {phase.sequence}
                                        </p>

                                        <h4 className="mt-1 font-semibold">
                                            {phase.title}
                                        </h4>

                                        <p className="mt-1 text-sm text-slate-400">
                                            {phaseDescriptions[phase.phase]}
                                        </p>

                                    </div>

                                    <span
                                        className={`rounded-md px-2 py-1 text-xs font-semibold ${statusStyles[phase.status]}`}
                                    >
                                        {phase.status.replace(/_/g, ' ')}
                                    </span>

                                </div>

                                <div className="mt-4 grid grid-cols-2 gap-3 text-sm md:grid-cols-4">

                                    <div>
                                        <p className="text-xs text-slate-500">
                                            Attempts
                                        </p>
                                        <p>{phase.attempts}</p>
                                    </div>

                                    <div>
                                        <p className="text-xs text-slate-500">
                                            Hints
                                        </p>
                                        <p>
                                            {phase.hintsUsed}/{phase.maxHints}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="text-xs text-slate-500">
                                            Available Score
                                        </p>
                                        <p>
                                            {formatScore(phase.availableScore)}
                                        </p>
                                    </div>

                                    <div>
                                        <p className="text-xs text-slate-500">
                                            Awarded Score
                                        </p>
                                        <p>
                                            {formatScore(phase.awardedScore)}
                                            {' / '}
                                            {formatScore(phase.maxScore)}
                                        </p>
                                    </div>

                                </div>

                                {phase.artifactRecovered && (

                                    <div className="mt-4 flex items-center gap-2 text-xs text-emerald-400">

                                        <CheckCircle2 className="h-4 w-4" />

                                        Verified artifact recovered

                                    </div>

                                )}

                                {active && (

                                    <button
                                        type="button"
                                        disabled={busy}
                                        onClick={() => onOpenPhase(phase.phase)}
                                        className="mt-4 flex items-center gap-2 rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500 disabled:opacity-50"
                                    >

                                        {phase.status === 'IN_PROGRESS'
                                            ? 'Continue Phase'
                                            : 'Open Workspace'}

                                        <ArrowRight className="h-4 w-4" />

                                    </button>

                                )}

                            </article>

                        )

                    })}

            </div>

            {/* FINAL FLAG STATUS */}

            <div className="rounded-xl border border-slate-700 bg-slate-900 p-4">

                <div className="flex items-center gap-3">

                    <Flag
                        className={`h-6 w-6 ${
                            vault.finalFlagVerified
                                ? 'text-emerald-400'
                                : vault.vaultAuthorized
                                    ? 'text-cyan-400'
                                    : 'text-slate-500'
                        }`}
                    />

                    <div>

                        <h3 className="font-semibold">
                            Final Flag Verification
                        </h3>

                        <p className="mt-1 text-sm text-slate-400">

                            {vault.finalFlagVerified
                                ? 'Final flag successfully verified.'
                                : vault.finalFlagIssued
                                    ? 'Final flag issued. Verification pending.'
                                    : vault.vaultAuthorized
                                        ? 'Vault authorized. Final flag available.'
                                        : 'Complete all three final phases to unlock.'}

                        </p>

                    </div>

                </div>

            </div>

            {/* SCORE SUMMARY */}

            <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4">

                <div className="flex items-center justify-between">

                    <span className="text-sm text-slate-400">
                        Final Vault Score
                    </span>

                    <span className="font-bold text-cyan-300">

                        {formatScore(vault.awardedScore)}
                        {' / '}
                        {formatScore(vault.maxScore)} pts

                    </span>

                </div>

                <div
                    role="progressbar"
                    aria-label="Final Vault Score"
                    aria-valuenow={vault.awardedScore}
                    aria-valuemin={0}
                    aria-valuemax={vault.maxScore}
                    className="h-2 overflow-hidden rounded-full bg-slate-800"
                >

                    <div
                        className="h-full rounded-full bg-cyan-500 transition-all"
                        style={{ width: `${progress}%` }}
                    />

                </div>

                <div className="flex justify-between text-xs text-slate-400">

                    <span>
                        Hint penalty: {formatScore(vault.hintPenalty)} pts
                    </span>

                    <span>
                        Hints: {vault.hintsUsed}/{vault.maxHints}
                    </span>

                </div>

                <div className="flex justify-between border-t border-slate-800 pt-3">

                    <span className="text-sm text-slate-400">
                        Total Challenge Score
                    </span>

                    <span className="font-bold text-emerald-400">

                        {formatScore(vault.totalScore)}
                        {' / '}
                        {formatScore(vault.challengeMaxScore)} pts

                    </span>

                </div>

            </div>

        </section>
    )
}
