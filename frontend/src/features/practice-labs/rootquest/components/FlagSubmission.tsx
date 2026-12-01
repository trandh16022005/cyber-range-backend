import { useId } from 'react'

import {
    Flag,
    Lock,
    LockOpen,
    CheckCircle2,
    AlertCircle,
    Send,
    Loader2,
    Trophy,
} from 'lucide-react'

import type {
    RootQuestSessionResponse,
    FlagSubmissionResponse,
} from '../rootquest.types'

interface FlagSubmissionProps {
    session: RootQuestSessionResponse
    flagInput: string
    isSubmitting: boolean
    submissionDisabled: boolean
    submissionResult: FlagSubmissionResponse | null
    error: string | null
    onFlagInputChange: (flag: string) => void
    onSubmit: () => void
}

const MAX_FLAG_LENGTH = 200

const scoreFormatter = new Intl.NumberFormat(
    'en-US',
    {
        maximumFractionDigits: 2,
    }
)

function FlagSubmission({
                            session,
                            flagInput,
                            isSubmitting,
                            submissionDisabled,
                            submissionResult,
                            error,
                            onFlagInputChange,
                            onSubmit,
                        }: FlagSubmissionProps) {

    const inputId = useId()

    const isCompleted =
        session.stage === 'COMPLETED'

    const isFlagUnlocked =
        session.stage === 'FLAG_DISCOVERED' &&
        session.flagSubmissionEnabled

    const canEditFlag =
        isFlagUnlocked &&
        !isCompleted &&
        !isSubmitting &&
        !submissionDisabled

    const hasFlagInput =
        flagInput.trim().length > 0

    const isFlagTooLong =
        flagInput.length > MAX_FLAG_LENGTH

    const canSubmit =
        canEditFlag &&
        hasFlagInput &&
        !isFlagTooLong

    const hasInvalidFlagResult =
        submissionResult?.correct === false

    function handleFlagInputChange(value: string) {

        if (
            !canEditFlag ||
            value.length > MAX_FLAG_LENGTH
        ) {
            return
        }

        onFlagInputChange(value)
    }

    function handleSubmit() {

        if (canSubmit) {
            onSubmit()
        }
    }

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* PANEL HEADER */}

            <div className="flex items-start gap-3">

                <div className={`shrink-0 rounded-xl p-3 ${
                    isCompleted
                        ? 'bg-emerald-500/10'
                        : 'bg-amber-500/10'
                }`}>

                    <Flag
                        size={24}
                        aria-hidden="true"
                        className={
                            isCompleted
                                ? 'text-emerald-400'
                                : 'text-amber-400'
                        }
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold">
                        Flag Submission
                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">
                        Submit the discovered flag to complete the challenge.
                    </p>

                </div>

            </div>

            {isCompleted ? (

                /* COMPLETED SESSION */

                <div
                    role="status"
                    className="mt-5 rounded-lg border border-emerald-500/30 bg-emerald-500/5 p-5"
                >

                    <div className="flex flex-col items-center text-center">

                        <div className="rounded-full bg-emerald-500/10 p-4">

                            <CheckCircle2
                                size={36}
                                className="text-emerald-400"
                                aria-hidden="true"
                            />

                        </div>

                        <h3 className="mt-4 text-lg font-bold text-emerald-400">
                            Challenge Completed
                        </h3>

                        <p className="mt-2 text-xs leading-relaxed text-slate-300">

                            {submissionResult?.correct
                                ? submissionResult.message
                                : 'Your completed session has been restored from the server.'}

                        </p>

                    </div>

                    <div className="mt-5 rounded-lg border border-emerald-500/20 bg-slate-950/60 p-4 text-center">

                        <div className="flex items-center justify-center gap-2">

                            <Trophy
                                size={18}
                                className="text-emerald-400"
                                aria-hidden="true"
                            />

                            <span className="text-xs text-slate-400">
                                Final Challenge Score
                            </span>

                        </div>

                        <p className="mt-3 text-3xl font-bold tabular-nums text-emerald-400">

                            {scoreFormatter.format(session.score)}

                            <span className="mx-2 text-lg text-slate-500">
                                /
                            </span>

                            {scoreFormatter.format(session.maxScore)}

                        </p>

                        <p className="mt-2 text-xs text-slate-500">
                            Points awarded by the server
                        </p>

                    </div>

                </div>

            ) : (

                <>

                    {/* FLAG AVAILABILITY */}

                    <div className="mt-5">

                        {isFlagUnlocked ? (

                            <div className="rounded-lg border border-emerald-500/30 bg-emerald-500/5 p-4">

                                <div className="flex items-center gap-2">

                                    <LockOpen
                                        size={20}
                                        className="text-emerald-400"
                                        aria-hidden="true"
                                    />

                                    <h3 className="text-sm font-semibold text-emerald-400">
                                        Flag Submission Unlocked
                                    </h3>

                                </div>

                                <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                    Enter the flag discovered in the virtual workspace.
                                </p>

                            </div>

                        ) : (

                            <div className="flex flex-col items-center rounded-lg border border-slate-700 bg-slate-950/50 px-4 py-7 text-center">

                                <div className="rounded-full bg-slate-800 p-4">

                                    <Lock
                                        size={30}
                                        className="text-slate-500"
                                        aria-hidden="true"
                                    />

                                </div>

                                <h3 className="mt-4 text-sm font-semibold text-slate-300">
                                    Flag Submission Locked
                                </h3>

                                <p className="mt-2 text-xs leading-relaxed text-slate-500">
                                    Complete the simulation and discover the challenge flag first.
                                </p>

                            </div>

                        )}

                    </div>

                    {/* FLAG INPUT */}

                    <form
                        className="mt-5 border-t border-slate-700 pt-5"
                        onSubmit={event => {
                            event.preventDefault()
                            handleSubmit()
                        }}
                    >

                        <label
                            htmlFor={inputId}
                            className="text-sm font-semibold text-slate-200"
                        >
                            Challenge Flag
                        </label>

                        <input
                            id={inputId}
                            type="text"
                            value={flagInput}
                            maxLength={MAX_FLAG_LENGTH}
                            disabled={!canEditFlag}
                            autoComplete="off"
                            autoCapitalize="off"
                            spellCheck={false}
                            aria-invalid={
                                isFlagTooLong ||
                                hasInvalidFlagResult
                            }
                            onChange={event =>
                                handleFlagInputChange(
                                    event.target.value
                                )
                            }
                            placeholder="Enter your flag"
                            className="mt-3 w-full min-w-0 rounded-lg border border-slate-700 bg-slate-950 px-3 py-3 font-mono text-sm text-slate-200 outline-none placeholder:text-slate-600 focus:border-sky-500 focus:ring-1 focus:ring-sky-500 disabled:cursor-not-allowed disabled:opacity-50"
                        />

                        <div className="mt-2 flex items-center justify-between gap-2 text-xs text-slate-500">

                            <span>
                                Maximum {MAX_FLAG_LENGTH} characters
                            </span>

                            <span className="tabular-nums">
                                {flagInput.length} / {MAX_FLAG_LENGTH}
                            </span>

                        </div>

                        {/* REQUEST ERROR */}

                        {error && (

                            <div
                                role="alert"
                                className="mt-4 flex items-start gap-2 rounded-lg border border-red-500/30 bg-red-500/10 p-3"
                            >

                                <AlertCircle
                                    size={18}
                                    className="shrink-0 text-red-400"
                                    aria-hidden="true"
                                />

                                <div className="min-w-0">

                                    <p className="text-xs font-semibold text-red-400">
                                        Flag Submission Failed
                                    </p>

                                    <p className="mt-2 whitespace-pre-wrap break-words text-xs text-slate-300">
                                        {error}
                                    </p>

                                </div>

                            </div>

                        )}

                        {/* INCORRECT FLAG */}

                        {!error &&
                            isFlagUnlocked &&
                            hasInvalidFlagResult &&
                            !isSubmitting && (

                                <div
                                    role="status"
                                    className="mt-4 flex items-start gap-2 rounded-lg border border-amber-500/30 bg-amber-500/10 p-3"
                                >

                                    <AlertCircle
                                        size={18}
                                        className="shrink-0 text-amber-400"
                                        aria-hidden="true"
                                    />

                                    <div className="min-w-0">

                                        <p className="text-xs font-semibold text-amber-400">
                                            Invalid Flag
                                        </p>

                                        <p className="mt-2 whitespace-pre-wrap break-words text-xs text-slate-300">
                                            {submissionResult.message}
                                        </p>

                                        <p className="mt-2 text-xs text-slate-400">
                                            Check the flag and try again.
                                        </p>

                                    </div>

                                </div>

                            )}

                        {/* SUBMIT BUTTON */}

                        <button
                            type="submit"
                            disabled={!canSubmit}
                            aria-busy={isSubmitting}
                            className="mt-5 flex w-full items-center justify-center gap-2 rounded-lg bg-sky-600 px-4 py-3 text-sm font-semibold text-white transition-colors hover:bg-sky-500 disabled:cursor-not-allowed disabled:bg-slate-800 disabled:text-slate-500"
                        >

                            {isSubmitting ? (

                                <>
                                    <Loader2
                                        size={18}
                                        className="animate-spin"
                                    />
                                    Submitting Flag...
                                </>

                            ) : (

                                <>
                                    {isFlagUnlocked
                                        ? <Send size={17} />
                                        : <Lock size={17} />
                                    }

                                    Submit Flag
                                </>

                            )}

                        </button>

                    </form>

                </>

            )}

        </section>
    )
}

export default FlagSubmission