
import {
    useCallback,
    useEffect,
    useRef,
    useState,
} from 'react'

import { useNavigate } from 'react-router'

import { isAxiosError } from 'axios'

import {
    AlertCircle,
    ArrowLeft,
    BookOpen,
    CheckCircle2,
    Clock,
    Loader2,
    LockKeyhole,
    Play,
    RefreshCw,
    RotateCcw,
    Target,
    Trophy,
} from 'lucide-react'

import ChallengeResources from './components/ChallengeResources'
import DecryptionTool from './components/DecryptionTool'
import ChallengePanel from './components/ChallengePanel'

import { aesvaultService } from './aesvaultService'

import {
    AESVAULT_STATUS,
} from './aesvault.types'

import type {
    AESVaultWorkspaceInfo,
    AESVaultSession,
    AttemptRequest,
    DecryptionFormData,
    DecryptResponse,
    SubmissionResponse,
} from './aesvault.types'

// ==================================================
// NAVIGATION CONFIGURATION
// ==================================================

const CRYPTOGRAPHY_CATALOG_PATH =
    '/practice-labs/categories/cryptography'

// ==================================================
// ERROR HANDLING
// ==================================================

function getErrorMessage(error: unknown): string {

    if (isAxiosError(error)) {

        const message = error.response?.data?.message

        if (typeof message === 'string') {
            return message
        }

        return error.message
    }

    if (error instanceof Error) {
        return error.message
    }

    return 'An unexpected error occurred.'
}

// ==================================================
// AESVAULT PRACTICE PAGE
// ==================================================

function AESVaultPage() {

    const navigate = useNavigate()

    const [workspace, setWorkspace] =
        useState<AESVaultWorkspaceInfo | null>(null)

    const [session, setSession] =
        useState<AESVaultSession | null>(null)

    const [loading, setLoading] =
        useState(true)

    const [busy, setBusy] =
        useState(false)

    const [error, setError] =
        useState<string | null>(null)

    const [decryptResult, setDecryptResult] =
        useState<DecryptResponse | null>(null)

    const [submission, setSubmission] =
        useState<SubmissionResponse | null>(null)

    const [showResetConfirmation, setShowResetConfirmation] =
        useState(false)

    const operationLock = useRef(false)

    const active =
        session?.status === AESVAULT_STATUS.IN_PROGRESS

    const completed =
        session?.status === AESVAULT_STATUS.COMPLETED

    const started =
        session?.attemptId != null

    // ==================================================
    // LOAD WORKSPACE AND SESSION
    // ==================================================

    const loadWorkspace = useCallback(async () => {

        setLoading(true)
        setError(null)

        try {

            const [
                workspaceResponse,
                sessionResponse,
            ] = await Promise.all([
                aesvaultService.getWorkspace(),
                aesvaultService.getSession(),
            ])

            setWorkspace(workspaceResponse)
            setSession(sessionResponse)

            setDecryptResult(null)
            setSubmission(null)

        } catch (requestError) {

            setError(getErrorMessage(requestError))

        } finally {

            setLoading(false)
        }

    }, [])

    useEffect(() => {

        void loadWorkspace()

    }, [loadWorkspace])

    // ==================================================
    // BACK NAVIGATION
    // ==================================================

    function handleBack(): void {

        navigate(CRYPTOGRAPHY_CATALOG_PATH)
    }

    // ==================================================
    // ATTEMPT REQUEST
    // ==================================================

    function getAttemptRequest(): AttemptRequest {

        if (session?.attemptId == null) {

            throw new Error(
                'Start the challenge before performing this action.',
            )
        }

        return {
            attemptId: session.attemptId,
            revision: session.revision,
        }
    }

    // ==================================================
    // SERIALIZED API ACTIONS
    // ==================================================

    async function runAction(
        action: () => Promise<void>,
    ): Promise<void> {

        if (operationLock.current) {
            return
        }

        operationLock.current = true

        setBusy(true)
        setError(null)

        try {

            await action()

        } catch (requestError) {

            setError(getErrorMessage(requestError))

            // Refresh the session after a revision conflict.
            if (
                isAxiosError(requestError) &&
                requestError.response?.status === 409
            ) {

                try {

                    const latestSession =
                        await aesvaultService.getSession()

                    setSession(latestSession)
                    setDecryptResult(null)
                    setSubmission(null)

                } catch {

                    // Keep the original request error visible.
                }
            }

        } finally {

            operationLock.current = false

            setBusy(false)
        }
    }

    // ==================================================
    // START CHALLENGE
    // ==================================================

    async function handleStart(): Promise<void> {

        await runAction(async () => {

            const nextSession =
                await aesvaultService.start()

            setSession(nextSession)

            setDecryptResult(null)
            setSubmission(null)
        })
    }

    // ==================================================
    // DECRYPT MESSAGE
    // ==================================================

    async function handleDecrypt(
        data: DecryptionFormData,
    ): Promise<void> {

        if (!active) {
            return
        }

        await runAction(async () => {

            const response =
                await aesvaultService.decrypt({
                    ...getAttemptRequest(),
                    ...data,
                })

            setSession(response.session)

            setDecryptResult(response)
        })
    }

    // ==================================================
    // REVEAL HINT
    // ==================================================

    async function handleRevealHint(): Promise<void> {

        if (!active) {
            return
        }

        await runAction(async () => {

            const nextSession =
                await aesvaultService.revealHint(
                    getAttemptRequest(),
                )

            setSession(nextSession)
        })
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    async function handleSubmitFlag(
        flag: string,
    ): Promise<void> {

        if (!active) {
            return
        }

        await runAction(async () => {

            const response =
                await aesvaultService.submitFlag({
                    ...getAttemptRequest(),
                    flag,
                })

            setSession(response.session)

            setSubmission(response)
        })
    }

    // ==================================================
    // RESET CHALLENGE
    // ==================================================

    async function handleReset(): Promise<void> {

        await runAction(async () => {

            const nextSession =
                await aesvaultService.reset(
                    getAttemptRequest(),
                )

            setSession(nextSession)

            setDecryptResult(null)
            setSubmission(null)

            setShowResetConfirmation(false)
        })
    }

    // ==================================================
    // LOADING STATE
    // ==================================================

    if (loading) {

        return (

            <div className="flex min-h-96 items-center justify-center">

                <div className="text-center">

                    <Loader2 className="mx-auto mb-3 h-8 w-8 animate-spin text-blue-600" />

                    <p className="text-sm text-slate-500">
                        Loading AESVault workspace...
                    </p>

                </div>

            </div>

        )
    }

    // ==================================================
    // INITIAL LOAD ERROR
    // ==================================================

    if (!workspace || !session) {

        return (

            <div className="space-y-5">

                <button
                    type="button"
                    onClick={handleBack}
                    className="inline-flex items-center gap-2 text-sm font-medium text-slate-600 hover:text-blue-600"
                >

                    <ArrowLeft className="h-4 w-4" />

                    Back to Cryptography

                </button>

                <div className="rounded-xl border border-red-200 bg-white p-8 text-center">

                    <AlertCircle className="mx-auto mb-4 h-10 w-10 text-red-500" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        Unable to load AESVault
                    </h2>

                    <p className="mt-2 text-sm text-red-600">
                        {error ?? 'Workspace data is unavailable.'}
                    </p>

                    <button
                        type="button"
                        onClick={() => void loadWorkspace()}
                        className="mt-5 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                    >

                        <RefreshCw className="h-4 w-4" />

                        Try Again

                    </button>

                </div>

            </div>

        )
    }

    // ==================================================
    // MAIN WORKSPACE
    // ==================================================

    return (

        <div className="mx-auto max-w-6xl space-y-6">

            {/* ========================================== */}
            {/* NAVIGATION                                 */}
            {/* ========================================== */}

            <button
                type="button"
                onClick={handleBack}
                disabled={busy}
                className="inline-flex items-center gap-2 text-sm font-medium text-slate-600 hover:text-blue-600 disabled:opacity-50"
            >

                <ArrowLeft className="h-4 w-4" />

                Back to Cryptography

            </button>

            {/* ========================================== */}
            {/* HEADER                                     */}
            {/* ========================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <div className="flex flex-wrap items-start gap-4">

                    <div className="rounded-xl bg-blue-50 p-4 text-blue-600">

                        <LockKeyhole className="h-8 w-8" />

                    </div>

                    <div className="min-w-0 flex-1">

                        <div className="mb-2 flex flex-wrap items-center gap-2">

                            <span className="rounded-full bg-blue-50 px-3 py-1 text-xs font-medium text-blue-700">
                                Cryptography
                            </span>

                            <span className="rounded-full bg-green-50 px-3 py-1 text-xs font-medium text-green-700">
                                BEGINNER
                            </span>

                        </div>

                        <h1 className="text-2xl font-bold text-slate-900">

                            {workspace.challengeName}

                        </h1>

                        <p className="mt-2 text-sm text-slate-500">

                            AES-128 symmetric encryption challenge

                        </p>

                    </div>

                    {started && workspace.resetSupported && (

                        <button
                            type="button"
                            disabled={busy}
                            onClick={() =>
                                setShowResetConfirmation(true)
                            }
                            className="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-100 disabled:opacity-50"
                        >

                            <RotateCcw className="h-4 w-4" />

                            Reset Challenge

                        </button>

                    )}

                </div>

                {/* SUMMARY */}

                <div className="mt-6 grid grid-cols-1 gap-3 sm:grid-cols-3">

                    <div className="flex items-center gap-3 rounded-lg border border-slate-200 bg-slate-50 p-4">

                        <LockKeyhole className="h-5 w-5 text-blue-600" />

                        <div>

                            <p className="text-xs text-slate-500">
                                Algorithm
                            </p>

                            <p className="font-semibold text-slate-800">
                                {workspace.cryptoInfo.algorithm}
                            </p>

                        </div>

                    </div>

                    <div className="flex items-center gap-3 rounded-lg border border-slate-200 bg-slate-50 p-4">

                        <Clock className="h-5 w-5 text-slate-500" />

                        <div>

                            <p className="text-xs text-slate-500">
                                Estimated Duration
                            </p>

                            <p className="font-semibold text-slate-800">
                                {workspace.estimatedMinutes} minutes
                            </p>

                        </div>

                    </div>

                    <div className="flex items-center gap-3 rounded-lg border border-slate-200 bg-slate-50 p-4">

                        <Trophy className="h-5 w-5 text-amber-600" />

                        <div>

                            <p className="text-xs text-slate-500">
                                Current Score
                            </p>

                            <p className="font-semibold text-slate-800">
                                {session.score} / {session.maxScore}
                            </p>

                        </div>

                    </div>

                </div>

            </section>

            {/* ========================================== */}
            {/* GLOBAL ERROR                               */}
            {/* ========================================== */}

            {error && (

                <div
                    role="alert"
                    className="flex items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700"
                >

                    <AlertCircle className="mt-0.5 h-5 w-5 shrink-0" />

                    <div className="flex-1">

                        {error}

                    </div>

                    <button
                        type="button"
                        onClick={() => setError(null)}
                        className="text-xs font-medium hover:underline"
                    >

                        Dismiss

                    </button>

                </div>

            )}

            {/* ========================================== */}
            {/* COMPLETION BANNER                          */}
            {/* ========================================== */}

            {completed && (

                <div className="flex items-start gap-3 rounded-xl border border-green-200 bg-green-50 p-5">

                    <CheckCircle2 className="h-6 w-6 shrink-0 text-green-600" />

                    <div>

                        <h2 className="font-semibold text-green-800">
                            AESVault completed successfully!
                        </h2>

                        <p className="mt-1 text-sm text-green-700">
                            Your result has been recorded. Score: {session.score} / {session.maxScore}.
                        </p>

                    </div>

                </div>

            )}

            {/* ========================================== */}
            {/* CHALLENGE BRIEFING                         */}
            {/* ========================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                <div className="mb-4 flex items-center gap-3">

                    <BookOpen className="h-5 w-5 text-blue-600" />

                    <h2 className="text-lg font-semibold text-slate-900">
                        Challenge Briefing
                    </h2>

                </div>

                <p className="whitespace-pre-line text-sm leading-relaxed text-slate-600">

                    {workspace.briefing}

                </p>

                <div className="mt-5 border-t border-slate-200 pt-5">

                    <div className="mb-3 flex items-center gap-2">

                        <Target className="h-4 w-4 text-blue-600" />

                        <h3 className="font-semibold text-slate-800">
                            Learning Objectives
                        </h3>

                    </div>

                    <ul className="space-y-2">

                        {workspace.objectives.map(
                            (objective, index) => (

                                <li
                                    key={index}
                                    className="flex items-start gap-2 text-sm text-slate-600"
                                >

                                    <span className="mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full bg-blue-500" />

                                    {objective}

                                </li>

                            ),
                        )}

                    </ul>

                </div>

            </section>

            {/* ========================================== */}
            {/* START CHALLENGE                            */}
            {/* ========================================== */}

            {!started && (

                <section className="rounded-xl border border-slate-200 bg-white p-10 text-center shadow-sm">

                    <LockKeyhole className="mx-auto mb-4 h-12 w-12 text-blue-600" />

                    <h2 className="text-xl font-semibold text-slate-900">
                        Ready to begin?
                    </h2>

                    <p className="mx-auto mt-2 max-w-lg text-sm leading-relaxed text-slate-500">
                        Start the challenge to generate your encrypted message,
                        cryptographic configuration and recovery clue.
                    </p>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => void handleStart()}
                        className="mt-6 inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-6 py-3 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:opacity-50"
                    >

                        {busy ? (

                            <Loader2 className="h-4 w-4 animate-spin" />

                        ) : (

                            <Play className="h-4 w-4" />

                        )}

                        {busy ? 'Starting...' : 'Start Challenge'}

                    </button>

                </section>

            )}

            {/* ========================================== */}
            {/* ACTIVE OR COMPLETED WORKSPACE              */}
            {/* ========================================== */}

            {started && (

                <div
                    key={session.attemptId}
                    className="space-y-6"
                >

                    <ChallengeResources
                        resources={session.resources}
                        disabled={busy}
                    />

                    <DecryptionTool
                        cryptoInfo={workspace.cryptoInfo}
                        disabled={!active}
                        busy={busy}
                        result={decryptResult}
                        onDecrypt={handleDecrypt}
                        onClearResult={() =>
                            setDecryptResult(null)
                        }
                    />

                    <ChallengePanel
                        session={session}
                        busy={busy}
                        submission={submission}
                        onRevealHint={handleRevealHint}
                        onSubmitFlag={handleSubmitFlag}
                    />

                </div>

            )}

            {/* ========================================== */}
            {/* RESET CONFIRMATION                         */}
            {/* ========================================== */}

            {showResetConfirmation && (

                <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4">

                    <div
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="aesvault-reset-title"
                        className="w-full max-w-md rounded-xl bg-white p-6 shadow-xl"
                    >

                        <div className="mb-4 inline-flex rounded-lg bg-amber-50 p-3 text-amber-600">

                            <RotateCcw className="h-6 w-6" />

                        </div>

                        <h2
                            id="aesvault-reset-title"
                            className="text-lg font-semibold text-slate-900"
                        >

                            Reset Challenge?

                        </h2>

                        <p className="mt-3 text-sm leading-relaxed text-slate-600">

                            Resetting creates a new attempt with new cryptographic
                            resources and a new flag. Your previous challenge
                            inputs and current attempt state will no longer apply.

                        </p>

                        <p className="mt-2 text-sm text-slate-500">

                            Previously recorded best scores are preserved.

                        </p>

                        {error && (

                            <p
                                role="alert"
                                className="mt-3 text-sm text-red-600"
                            >

                                {error}

                            </p>

                        )}

                        <div className="mt-6 flex justify-end gap-3">

                            <button
                                type="button"
                                disabled={busy}
                                onClick={() =>
                                    setShowResetConfirmation(false)
                                }
                                className="rounded-lg border border-slate-300 px-4 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-100 disabled:opacity-50"
                            >

                                Cancel

                            </button>

                            <button
                                type="button"
                                disabled={busy}
                                onClick={() => void handleReset()}
                                className="inline-flex items-center gap-2 rounded-lg bg-red-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-red-700 disabled:opacity-50"
                            >

                                {busy && (

                                    <Loader2 className="h-4 w-4 animate-spin" />

                                )}

                                Reset Challenge

                            </button>

                        </div>

                    </div>

                </div>

            )}

        </div>

    )
}

export default AESVaultPage
