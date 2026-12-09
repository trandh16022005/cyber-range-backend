import {
    Flag,
    ShieldCheck,
    LockKeyhole,
    CheckCircle2,
    AlertCircle,
    Copy,
    RefreshCw,
    Trophy,
    Fingerprint,
    FileCheck,
    KeyRound,
} from 'lucide-react'

import {
    useEffect,
    useState,
} from 'react'

import type {
    OSIVaultSessionResponse,
    OSIVaultFinalFlagSubmissionResult,
} from '../../osivault.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface OSIVaultFinalFlagProps {
    session: OSIVaultSessionResponse

    finalFlag: string | null
    flagInput: string

    result: OSIVaultFinalFlagSubmissionResult | null

    busy: boolean

    canIssueFinalFlag: boolean
    canSubmitFinalFlag: boolean

    onFlagInputChange: (value: string) => void

    onIssueFlag: () => void
    onSubmitFlag: () => void
    onRefresh: () => void
}

// ==================================================
// SCORE FORMATTER
// ==================================================

function formatScore(value: number): string {

    return value.toLocaleString('en-US', {
        maximumFractionDigits: 2,
    })
}

// ==================================================
// FINAL FLAG WORKSPACE
// ==================================================

export default function OSIVaultFinalFlag({
                                              session,
                                              finalFlag,
                                              flagInput,
                                              result,
                                              busy,
                                              canIssueFinalFlag,
                                              canSubmitFinalFlag,
                                              onFlagInputChange,
                                              onIssueFlag,
                                              onSubmitFlag,
                                              onRefresh,
                                          }: OSIVaultFinalFlagProps) {

    // ==============================================
    // LOCAL UI STATE
    // ==============================================

    const [copyStatus, setCopyStatus] =
        useState<'IDLE' | 'COPIED' | 'FAILED'>('IDLE')

    const vault = session.finalVault

    const authorized =
        vault.unlocked &&
        vault.integrityVerified &&
        vault.messageReconstructed &&
        vault.vaultAuthorized

    const completed =
        session.completed &&
        vault.completed &&
        vault.finalFlagVerified

    const flagIssued =
        vault.finalFlagIssued

    const visibleFlag =
        authorized &&
        flagIssued &&
        !completed
            ? finalFlag
            : null

    const currentResult =
        result?.attemptId === session.attemptId &&
        result.revision === session.revision
            ? result
            : null

    const validInput =
        flagInput.trim().length > 0 &&
        flagInput.length <= 256

    // ==============================================
    // RESET CLIPBOARD STATUS
    // ==============================================

    useEffect(() => {

        setCopyStatus('IDLE')

    }, [session.attemptId, visibleFlag])

    // ==============================================
    // COPY SIMULATION FLAG
    // ==============================================

    async function copyFlag() {

        if (
            busy ||
            !visibleFlag ||
            completed
        ) {
            return
        }

        try {

            await navigator.clipboard.writeText(
                visibleFlag,
            )

            setCopyStatus('COPIED')

        } catch {

            setCopyStatus('FAILED')
        }
    }

    // ==============================================
    // VERIFICATION CHECKLIST
    // ==============================================

    const checkpoints = [
        {
            label: 'Cross-Layer Integrity Verified',
            description:
                'The recovered artifact chain has been validated.',
            verified: vault.integrityVerified,
            icon: Fingerprint,
        },
        {
            label: 'Original Message Reconstructed',
            description:
                'The recovery manifest and original message have been verified.',
            verified: vault.messageReconstructed,
            icon: FileCheck,
        },
        {
            label: 'Recovery Vault Authorized',
            description:
                'All seven simulation key associations have been verified.',
            verified: vault.vaultAuthorized,
            icon: KeyRound,
        },
    ]

    // ==============================================
    // WORKSPACE METRICS
    // ==============================================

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
            label: 'Final Artifacts',
            value: vault.recoveredArtifacts,
            total: vault.totalArtifacts,
        },
    ]

    // ==============================================
    // RENDER WORKSPACE
    // ==============================================

    return (
        <section className="space-y-6 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* HEADER */}

            <header className="flex flex-wrap items-center justify-between gap-4">

                <div className="flex items-center gap-3">

                    <div className="rounded-xl border border-emerald-500/30 bg-emerald-500/10 p-3">

                        <Flag className="h-8 w-8 text-emerald-400" />

                    </div>

                    <div>

                        <p className="text-xs font-semibold uppercase tracking-widest text-emerald-400">
                            Operation Last Signal
                        </p>

                        <h2 className="mt-1 text-xl font-bold">
                            Final Flag Workspace
                        </h2>

                        <p className="mt-1 text-sm text-slate-400">
                            NEXUS-07 — Final Recovery Protocol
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
                        className={`h-4 w-4 ${
                            busy ? 'animate-spin' : ''
                        }`}
                    />

                    Refresh

                </button>

            </header>

            {/* VAULT STATUS */}

            <div className={`space-y-4 rounded-2xl border p-8 text-center ${
                authorized
                    ? 'border-emerald-500/30 bg-emerald-950/20'
                    : 'border-slate-700 bg-slate-900'
            }`}>

                <div className="flex justify-center">

                    {completed ? (

                        <Trophy className="h-16 w-16 text-emerald-400" />

                    ) : authorized ? (

                        <ShieldCheck className="h-16 w-16 text-emerald-400" />

                    ) : (

                        <LockKeyhole className="h-16 w-16 text-slate-500" />

                    )}

                </div>

                <h3 className={`text-2xl font-bold tracking-wider ${
                    authorized
                        ? 'text-emerald-300'
                        : 'text-slate-400'
                }`}>

                    {completed
                        ? 'OPERATION COMPLETED'
                        : authorized
                            ? 'VAULT AUTHORIZED'
                            : 'VAULT LOCKED'}

                </h3>

                <p className="mx-auto max-w-xl text-sm leading-relaxed text-slate-400">

                    {completed
                        ? 'The final simulation flag has been verified. Operation Last Signal is complete.'
                        : authorized
                            ? 'All final recovery procedures have been verified. Retrieve and submit the final simulation flag to complete the operation.'
                            : 'Complete all three final phases before retrieving the final simulation flag.'}

                </p>

            </div>

            {/* VERIFICATION CHECKLIST */}

            <div className="space-y-3">

                <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-400">
                    Recovery Verification
                </h3>

                {checkpoints.map(checkpoint => {

                    const CheckpointIcon =
                        checkpoint.icon

                    return (

                        <article
                            key={checkpoint.label}
                            className={`flex items-start gap-3 rounded-xl border p-4 ${
                                checkpoint.verified
                                    ? 'border-emerald-500/20 bg-emerald-950/10'
                                    : 'border-slate-800 bg-slate-900'
                            }`}
                        >

                            <div className="rounded-lg bg-slate-800 p-2">

                                <CheckpointIcon
                                    className={`h-5 w-5 ${
                                        checkpoint.verified
                                            ? 'text-emerald-400'
                                            : 'text-slate-500'
                                    }`}
                                />

                            </div>

                            <div className="min-w-0 flex-1">

                                <p className="font-semibold">
                                    {checkpoint.label}
                                </p>

                                <p className="mt-1 text-xs leading-relaxed text-slate-400">
                                    {checkpoint.description}
                                </p>

                            </div>

                            {checkpoint.verified ? (

                                <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />

                            ) : (

                                <LockKeyhole className="h-5 w-5 shrink-0 text-slate-500" />

                            )}

                        </article>

                    )
                })}

            </div>

            {/* METRICS */}

            <div className="grid grid-cols-2 gap-3 xl:grid-cols-4">

                {metrics.map(metric => (

                    <article
                        key={metric.label}
                        className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                    >

                        <p className="text-xs text-slate-400">
                            {metric.label}
                        </p>

                        <p className="mt-2 text-2xl font-bold text-emerald-300">

                            {metric.value}

                            <span className="text-sm font-normal text-slate-500">
                                {' / '}{metric.total}
                            </span>

                        </p>

                    </article>

                ))}

            </div>

            {/* FINAL FLAG ISSUANCE */}

            {!completed && (

                <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                    <div className="flex items-center gap-3">

                        <Flag className="h-6 w-6 text-emerald-400" />

                        <div>

                            <h3 className="font-semibold">
                                Final Flag Retrieval
                            </h3>

                            <p className="mt-1 text-xs text-slate-500">
                                Attempt-specific simulation completion code.
                            </p>

                        </div>

                    </div>

                    <div className="rounded-xl border border-slate-700 bg-slate-950 p-4">

                        {visibleFlag ? (

                            <div className="space-y-3">

                                <p className="break-all font-mono text-sm leading-relaxed text-emerald-300">
                                    {visibleFlag}
                                </p>

                                <button
                                    type="button"
                                    disabled={busy}
                                    onClick={() => void copyFlag()}
                                    className="flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-xs hover:bg-slate-800 disabled:opacity-50"
                                >

                                    <Copy className="h-4 w-4" />

                                    {copyStatus === 'COPIED'
                                        ? 'Copied'
                                        : 'Copy Flag'}

                                </button>

                                {copyStatus === 'FAILED' && (

                                    <p
                                        role="status"
                                        className="text-xs text-amber-300"
                                    >
                                        Clipboard unavailable.
                                        Select and copy the displayed
                                        flag manually.
                                    </p>

                                )}

                            </div>

                        ) : (

                            <p className="text-sm text-slate-500">

                                {!authorized
                                    ? 'Final flag retrieval is locked.'
                                    : flagIssued
                                        ? 'A flag has already been issued for this attempt. Retrieve it again to continue.'
                                        : 'Awaiting final flag issuance.'}

                            </p>

                        )}

                    </div>

                    <button
                        type="button"
                        disabled={
                            busy ||
                            !authorized ||
                            !canIssueFinalFlag
                        }
                        onClick={onIssueFlag}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-600 px-4 py-3 text-sm font-semibold text-white hover:bg-emerald-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <Flag className="h-5 w-5" />

                        {busy
                            ? 'Processing...'
                            : flagIssued
                                ? 'Retrieve Existing Flag'
                                : 'Retrieve Final Flag'}

                    </button>

                    <p className="text-xs leading-relaxed text-slate-500">
                        The completion code is generated by the
                        simulation backend and belongs to the
                        current attempt.
                    </p>

                </article>

            )}

            {/* FINAL FLAG VERIFICATION */}

            {!completed && (

                <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                    <div className="flex items-center gap-3">

                        <ShieldCheck className="h-6 w-6 text-emerald-400" />

                        <div>

                            <h3 className="font-semibold">
                                Final Flag Verification
                            </h3>

                            <p className="mt-1 text-xs text-slate-500">
                                Submit the recovered simulation flag.
                            </p>

                        </div>

                    </div>

                    <label
                        htmlFor="osivault-final-flag"
                        className="text-sm font-medium text-slate-300"
                    >
                        Final Flag
                    </label>

                    <textarea
                        id="osivault-final-flag"
                        value={flagInput}
                        disabled={
                            busy ||
                            !authorized ||
                            !flagIssued
                        }
                        maxLength={256}
                        autoComplete="off"
                        spellCheck={false}
                        rows={3}
                        onChange={event =>
                            onFlagInputChange(
                                event.target.value,
                            )
                        }
                        placeholder="OSIVAULT{...}"
                        className="w-full resize-y rounded-xl border border-slate-700 bg-slate-950 p-4 font-mono text-sm text-slate-100 outline-none placeholder:text-slate-600 focus:border-emerald-500 disabled:opacity-50"
                    />

                    <div className="flex flex-wrap justify-between gap-2 text-xs text-slate-500">

                        <span>
                            Preserve the exact flag value.
                        </span>

                        <span>
                            {flagInput.length}/256
                        </span>

                    </div>

                    <button
                        type="button"
                        disabled={
                            busy ||
                            !authorized ||
                            !flagIssued ||
                            !canSubmitFinalFlag ||
                            !validInput
                        }
                        onClick={onSubmitFlag}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-600 px-4 py-3 text-sm font-semibold text-white hover:bg-emerald-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <ShieldCheck className="h-5 w-5" />

                        {busy
                            ? 'Verifying...'
                            : 'Complete Operation Last Signal'}

                    </button>

                </article>

            )}

            {/* SUBMISSION RESULT */}

            {currentResult && (

                <div
                    role="status"
                    className={`flex items-start gap-3 rounded-xl border p-4 ${
                        currentResult.correct
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                            : 'border-amber-500/30 bg-amber-500/10 text-amber-300'
                    }`}
                >

                    {currentResult.correct ? (

                        <CheckCircle2 className="h-6 w-6 shrink-0" />

                    ) : (

                        <AlertCircle className="h-6 w-6 shrink-0" />

                    )}

                    <div className="min-w-0 flex-1">

                        <p className="font-semibold">

                            {currentResult.correct
                                ? 'Final Flag Verified'
                                : 'Final Flag Verification Unsuccessful'}

                        </p>

                        <p className="mt-1 text-sm">
                            {currentResult.message}
                        </p>

                    </div>

                </div>

            )}

            {/* SCORE SUMMARY */}

            <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <h3 className="font-semibold">
                    Operation Score Summary
                </h3>

                <div className="grid gap-3 sm:grid-cols-2">

                    <div className="rounded-lg border border-slate-800 bg-slate-950 p-4">

                        <p className="text-xs text-slate-400">
                            Mission Score
                        </p>

                        <p className="mt-2 text-xl font-bold text-cyan-300">

                            {formatScore(
                                session.totalScore -
                                vault.awardedScore,
                            )}

                            {' / '}

                            {formatScore(
                                session.maxScore -
                                vault.maxScore,
                            )}

                        </p>

                    </div>

                    <div className="rounded-lg border border-slate-800 bg-slate-950 p-4">

                        <p className="text-xs text-slate-400">
                            Final Vault Score
                        </p>

                        <p className="mt-2 text-xl font-bold text-emerald-300">

                            {formatScore(vault.awardedScore)}

                            {' / '}

                            {formatScore(vault.maxScore)}

                        </p>

                    </div>

                </div>

                <div className="rounded-xl border border-emerald-500/20 bg-emerald-950/20 p-5 text-center">

                    <p className="text-xs font-semibold uppercase tracking-widest text-emerald-400">
                        Total Challenge Score
                    </p>

                    <p className="mt-2 text-4xl font-bold text-emerald-300">

                        {formatScore(session.totalScore)}

                        <span className="text-lg font-normal text-slate-500">
                            {' / '}
                            {formatScore(session.maxScore)}
                        </span>

                    </p>

                    <p className="mt-2 text-xs text-slate-500">
                        Final flag verification does not award
                        additional points.
                    </p>

                </div>

            </article>

            {/* COMPLETION NOTICE */}

            {completed && (

                <article className="space-y-3 rounded-xl border border-emerald-500/30 bg-emerald-950/20 p-6 text-center">

                    <div className="flex justify-center">

                        <Trophy className="h-12 w-12 text-emerald-400" />

                    </div>

                    <h3 className="text-xl font-bold text-emerald-300">
                        Beyond the Seven Layers
                    </h3>

                    <p className="text-sm leading-relaxed text-slate-300">
                        All seven OSI layers have been recovered.
                        The final simulation flag has been verified
                        and Operation Last Signal is complete.
                    </p>

                    <p className="text-xs text-slate-500">
                        Review the operation debrief to examine
                        your recovery performance.
                    </p>

                </article>

            )}

        </section>
    )
}
