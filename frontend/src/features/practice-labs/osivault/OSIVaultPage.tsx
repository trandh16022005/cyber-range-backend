import {
    AlertCircle,
    CheckCircle2,
    FolderOpen,
    KeyRound,
    Loader2,
    Lock,
    RefreshCw,
    Vault,
} from 'lucide-react'

import { useState } from 'react'

import useOSIVaultSession from './hooks/useOSIVaultSession'

import OSIVaultHeader from './components/OSIVaultHeader'
import OSIVaultBriefing from './components/OSIVaultBriefing'
import OSIVaultScoreboard from './components/OSIVaultScoreboard'
import OSIVaultLayerNavigator from './components/OSIVaultLayerNavigator'
import OSIVaultMissionPanel from './components/OSIVaultMissionPanel'
import OSIVaultWorkspaceTabs from './components/OSIVaultWorkspaceTabs'
import OSIVaultResetDialog from './components/OSIVaultResetDialog'

import {
    formatScore,
    missionStatusLabels,
    missionStatusStyles,
} from './osivault.utils'

export default function OSIVaultPage() {

    const state = useOSIVaultSession()

    const [resetDialogOpen, setResetDialogOpen] =
        useState(false)

    const {
        workspace,
        session,
        activeTab,
        setActiveTab,

        selectedMissionId,
        selectedMission,
        missionContent,

        answer,
        setAnswer,
        submissionResult,

        artifacts,
        layerKeys,
        revealedHints,

        busy,
        loadingAction,
        error,

        hasAttempt,
        canSubmit,
        canRevealHint,

        refresh,
        start,
        reset,
        selectMission,
        submitMission,
        revealHint,
        continueMission,
        resetAnswer,
        clearError,
    } = state

    async function handleReset() {

        setResetDialogOpen(false)

        await reset()
    }

    // ==============================================
    // INITIAL WORKSPACE LOADING
    // ==============================================

    if (!workspace) {

        return (
            <main className="min-h-screen rounded-2xl bg-slate-950 p-6 text-white">

                <div className="flex min-h-80 flex-col items-center justify-center gap-4">

                    {error ? (

                        <>
                            <AlertCircle
                                size={38}
                                className="text-red-400"
                            />

                            <h1 className="text-lg font-semibold">
                                Unable to Load OSIVault
                            </h1>

                            <p className="text-center text-sm text-slate-400">
                                {error}
                            </p>

                            <button
                                type="button"
                                disabled={busy}
                                onClick={() => void refresh()}
                                className="inline-flex items-center gap-2 rounded-lg bg-cyan-700 px-4 py-2 text-sm disabled:opacity-40"
                            >
                                <RefreshCw size={16} />

                                Retry
                            </button>
                        </>

                    ) : (

                        <>
                            <Loader2
                                size={36}
                                className="animate-spin text-cyan-400"
                            />

                            <p className="font-mono text-sm text-cyan-300">
                                Initializing OSIVault Workstation...
                            </p>
                        </>
                    )}

                </div>

            </main>
        )
    }

    // ==============================================
    // MAIN WORKSPACE
    // ==============================================

    return (
        <main className="min-h-screen space-y-5 rounded-2xl bg-slate-950 p-3 text-slate-200 md:p-5">

            <OSIVaultHeader
                workspace={workspace}
                session={session}
                busy={busy}
                onRefresh={() => void refresh()}
                onReset={() => setResetDialogOpen(true)}
            />

            {/* REQUEST STATUS */}

            {busy && (

                <div
                    role="status"
                    className="flex items-center gap-3 rounded-lg border border-cyan-900/50 bg-cyan-950/30 px-4 py-3 text-xs text-cyan-300"
                >

                    <Loader2
                        size={16}
                        className="animate-spin"
                    />

                    Processing: {loadingAction}

                </div>
            )}

            {/* ERROR BANNER */}

            {error && (

                <div
                    role="alert"
                    className="flex flex-wrap items-center gap-3 rounded-xl border border-red-500/30 bg-red-950/40 p-4"
                >

                    <AlertCircle
                        size={20}
                        className="text-red-400"
                    />

                    <p className="flex-1 text-sm text-red-200">
                        {error}
                    </p>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => void refresh()}
                        className="rounded-lg border border-red-900 px-3 py-2 text-xs text-red-200 hover:bg-red-950 disabled:opacity-40"
                    >
                        Reload Session
                    </button>

                    <button
                        type="button"
                        onClick={clearError}
                        className="text-xs text-slate-400 hover:text-white"
                    >
                        Dismiss
                    </button>

                </div>
            )}

            {/* INITIAL BRIEFING */}

            {!hasAttempt ? (

                session && !error ? (

                    <OSIVaultBriefing
                        workspace={workspace}
                        busy={busy}
                        onStart={() => void start()}
                    />

                ) : (

                    <div className="rounded-xl border border-slate-800 p-8 text-center text-sm text-slate-400">

                        {busy
                            ? 'Synchronizing session...'
                            : 'Reload the session before starting a recovery operation.'}

                    </div>
                )

            ) : (

                <>
                    <OSIVaultScoreboard
                        workspace={workspace}
                        session={session}
                        artifacts={artifacts}
                    />

                    <div className="grid items-start gap-5 xl:grid-cols-[300px_minmax(0,1fr)]">

                        {/* LEFT SIDEBAR */}

                        <OSIVaultLayerNavigator
                            workspace={workspace}
                            session={session}
                            selectedMissionId={selectedMissionId}
                            busy={busy}
                            onSelectMission={missionId =>
                                void selectMission(missionId)
                            }
                            onOpenFinalVault={() =>
                                setActiveTab('FINAL_VAULT')
                            }
                        />

                        {/* WORKSPACE CONTENT */}

                        <div className="min-w-0 space-y-4">

                            <OSIVaultWorkspaceTabs
                                activeTab={activeTab}
                                finalUnlocked={
                                    session?.finalChallengeUnlocked ?? false
                                }
                                busy={busy}
                                onChange={setActiveTab}
                            />

                            {/* INVESTIGATION */}

                            {activeTab === 'INVESTIGATION' && (

                                <OSIVaultMissionPanel
                                    key={`${session?.attemptId}:${selectedMissionId}`}
                                    mission={selectedMission}
                                    content={missionContent}
                                    answer={answer}
                                    result={submissionResult}
                                    hints={revealedHints}
                                    busy={busy}
                                    canSubmit={canSubmit}
                                    canRevealHint={canRevealHint}
                                    onAnswerChange={setAnswer}
                                    onSubmit={() => void submitMission()}
                                    onRevealHint={level =>
                                        void revealHint(level)
                                    }
                                    onResetAnswer={resetAnswer}
                                    onContinue={() =>
                                        void continueMission()
                                    }
                                />
                            )}

                            {/* ARTIFACT REPOSITORY */}

                            {activeTab === 'ARTIFACTS' && (

                                <section className="rounded-xl border border-slate-800 bg-slate-950 p-5">

                                    <h2 className="flex items-center gap-2 text-lg font-semibold text-white">

                                        <FolderOpen
                                            size={22}
                                            className="text-emerald-400"
                                        />

                                        Verified Artifact Repository

                                    </h2>

                                    <p className="mt-2 text-sm text-slate-400">
                                        {artifacts?.collectedArtifacts ?? 0}
                                        {' / '}
                                        {workspace.totalMissions}
                                        {' artifacts collected'}
                                    </p>

                                    <div className="mt-5 space-y-3">

                                        {artifacts?.artifacts.map(artifact => (

                                            <article
                                                key={artifact.artifactId}
                                                className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                                            >

                                                <div className="flex flex-wrap items-center justify-between gap-2">

                                                    <p className="font-mono text-xs text-cyan-300">
                                                        {artifact.missionId}
                                                    </p>

                                                    {artifact.verified && (

                                                        <span className="inline-flex items-center gap-1 text-xs text-emerald-400">

                                                            <CheckCircle2 size={14} />

                                                            Verified

                                                        </span>
                                                    )}

                                                </div>

                                                <h3 className="mt-3 font-semibold text-white">
                                                    {artifact.name}
                                                </h3>

                                                <p className="mt-1 font-mono text-xs text-slate-400">
                                                    {artifact.artifactType}
                                                </p>

                                                <dl className="mt-4 space-y-3 text-xs">

                                                    {[
                                                        ['Artifact ID', artifact.artifactId],
                                                        ['Content Type', artifact.contentType],
                                                        ['SHA-256', artifact.checksum],
                                                        ['Parent Artifact', artifact.parentArtifactId ?? 'Root'],
                                                    ].map(([label, value]) => (

                                                        <div key={label}>

                                                            <dt className="text-slate-500">
                                                                {label}
                                                            </dt>

                                                            <dd className="mt-1 break-all font-mono text-slate-300">
                                                                {value}
                                                            </dd>

                                                        </div>
                                                    ))}

                                                </dl>

                                            </article>
                                        ))}

                                        {!artifacts?.artifacts.length && (

                                            <p className="rounded-lg border border-dashed border-slate-800 p-8 text-center text-sm text-slate-500">
                                                No verified artifacts available.
                                            </p>
                                        )}

                                    </div>

                                </section>
                            )}

                            {/* LAYER KEY COLLECTION */}

                            {activeTab === 'LAYER_KEYS' && (

                                <section className="rounded-xl border border-slate-800 bg-slate-950 p-5">

                                    <h2 className="flex items-center gap-2 text-lg font-semibold text-white">

                                        <KeyRound
                                            size={22}
                                            className="text-violet-400"
                                        />

                                        Layer Key Collection

                                    </h2>

                                    <p className="mt-2 text-sm text-slate-400">
                                        {layerKeys?.recoveredKeys ?? 0}
                                        {' / '}
                                        {workspace.totalLayers}
                                        {' keys recovered'}
                                    </p>

                                    <div className="mt-5 grid gap-3 lg:grid-cols-2">

                                        {workspace.layers.map(layer => {

                                            const key = layerKeys?.keys.find(
                                                item =>
                                                    item.layerNumber === layer.layerNumber,
                                            )

                                            const recovered =
                                                key?.status === 'RECOVERED' &&
                                                key.key != null

                                            return (

                                                <article
                                                    key={layer.layerNumber}
                                                    className={`rounded-xl border p-4 ${
                                                        recovered
                                                            ? 'border-violet-500/30 bg-violet-500/5'
                                                            : 'border-slate-800 bg-slate-900'
                                                    }`}
                                                >

                                                    <div className="flex items-center gap-2">

                                                        {recovered
                                                            ? <KeyRound size={18} className="text-violet-400" />
                                                            : <Lock size={18} className="text-slate-600" />}

                                                        <h3 className="text-sm font-semibold">
                                                            L{layer.layerNumber}
                                                            {' · '}
                                                            {layer.layerName}
                                                        </h3>

                                                    </div>

                                                    <p className="mt-3 break-all rounded-lg bg-slate-950 p-3 font-mono text-sm text-violet-300">

                                                        {recovered
                                                            ? key?.key
                                                            : 'LOCKED'}

                                                    </p>

                                                    {recovered && (

                                                        <p className="mt-3 break-all text-xs text-slate-500">
                                                            Source: {key?.sourceArtifactType}
                                                        </p>
                                                    )}

                                                </article>
                                            )
                                        })}

                                    </div>

                                </section>
                            )}

                            {/* MISSION LOG */}

                            {activeTab === 'MISSION_LOG' && (

                                <section className="rounded-xl border border-slate-800 bg-slate-950 p-5">

                                    <h2 className="text-lg font-semibold text-white">
                                        Recovery Mission Log
                                    </h2>

                                    <div className="mt-5 overflow-x-auto">

                                        <table className="w-full min-w-[650px] text-left text-xs">

                                            <thead className="border-b border-slate-700 text-slate-500">

                                            <tr>
                                                <th className="p-3">Mission</th>
                                                <th className="p-3">Status</th>
                                                <th className="p-3">Attempts</th>
                                                <th className="p-3">Hints</th>
                                                <th className="p-3">Score</th>
                                            </tr>

                                            </thead>

                                            <tbody>

                                            {session?.missions.map(mission => (

                                                <tr
                                                    key={mission.missionId}
                                                    className="border-b border-slate-800"
                                                >

                                                    <td className="p-3">

                                                        <p className="font-mono text-cyan-300">
                                                            {mission.missionId}
                                                        </p>

                                                        <p className="mt-1 text-slate-400">
                                                            {mission.title}
                                                        </p>

                                                    </td>

                                                    <td className="p-3">

                                                            <span className={`rounded-md border px-2 py-1 ${missionStatusStyles[mission.status]}`}>
                                                                {missionStatusLabels[mission.status]}
                                                            </span>

                                                    </td>

                                                    <td className="p-3">
                                                        {mission.attempts}
                                                    </td>

                                                    <td className="p-3">
                                                        {mission.hintsUsed}/3
                                                    </td>

                                                    <td className="p-3 font-mono text-emerald-300">
                                                        {formatScore(mission.awardedScore)}
                                                        /{mission.maxScore}
                                                    </td>

                                                </tr>
                                            ))}

                                            </tbody>

                                        </table>

                                    </div>

                                </section>
                            )}

                            {/* FINAL VAULT FOUNDATION */}

                            {activeTab === 'FINAL_VAULT' && (

                                <section className="rounded-xl border border-violet-500/20 bg-slate-950 p-6">

                                    <Vault
                                        size={38}
                                        className="text-violet-400"
                                    />

                                    <h2 className="mt-4 text-xl font-bold text-white">
                                        {workspace.finalVault.title}
                                    </h2>

                                    <p className="mt-2 text-sm text-slate-400">
                                        Final Recovery Authorization
                                    </p>

                                    {!session?.finalChallengeUnlocked ? (

                                        <div className="mt-5 rounded-xl border border-slate-800 bg-slate-900 p-4">

                                            <p className="flex items-center gap-2 text-sm text-slate-400">

                                                <Lock size={16} />

                                                Final Vault Locked

                                            </p>

                                            <p className="mt-3 text-xs leading-6 text-slate-500">
                                                Requires {workspace.finalVault.requiredCompletedMissions} completed missions and {workspace.finalVault.requiredLayerKeys} recovered layer keys.
                                            </p>

                                        </div>

                                    ) : (

                                        <div className="mt-5 space-y-3">

                                            {workspace.finalVault.phases.map(phase => {

                                                const progress =
                                                    session.finalPhases.find(
                                                        item => item.phaseId === phase.phaseId,
                                                    )

                                                return (

                                                    <article
                                                        key={phase.phaseId}
                                                        className="rounded-xl border border-violet-500/20 bg-violet-500/5 p-4"
                                                    >

                                                        <p className="font-mono text-xs text-violet-400">
                                                            PHASE {phase.sequence}
                                                        </p>

                                                        <h3 className="mt-2 font-semibold text-white">
                                                            {phase.title}
                                                        </h3>

                                                        <p className="mt-2 text-xs text-slate-400">
                                                            {progress?.status ?? 'LOCKED'}
                                                            {' · '}
                                                            {phase.maxScore} pts
                                                        </p>

                                                    </article>
                                                )
                                            })}

                                            <div className="rounded-lg border border-amber-500/20 bg-amber-500/5 p-4 text-sm text-amber-200">
                                                Final Vault interaction is pending implementation.
                                            </div>

                                        </div>
                                    )}

                                </section>
                            )}

                        </div>

                    </div>
                </>
            )}

            {/* RESET CONFIRMATION */}

            <OSIVaultResetDialog
                open={resetDialogOpen}
                busy={busy}
                onClose={() => setResetDialogOpen(false)}
                onConfirm={() => void handleReset()}
            />

            {/* WORKSPACE FOOTER */}

            <footer className="flex flex-wrap justify-between gap-2 border-t border-slate-800 pt-4 font-mono text-[10px] tracking-wide text-slate-600">

                <span>
                    OSIVAULT / {workspace.station}
                    {' / '}
                    SIMULATED RECOVERY ENVIRONMENT
                </span>

                <span>
                    WORKSPACE V{workspace.workspaceVersion}.0
                    {' / '}
                    REVISION {session?.revision ?? 0}
                </span>

            </footer>

        </main>
    )
}
