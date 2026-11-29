import {
    Flag,
    LockKeyhole,
    Send,
    Loader2,
    AlertCircle,
    CheckCircle2,
    Trophy,
    Info,
    ShieldCheck,
} from 'lucide-react'

import type {
    FlagSubmissionRequest,
    FlagSubmissionResponse,
} from '../xss.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface FlagSubmissionProps {
    flagInput: string

    isFlagUnlocked: boolean
    isSubmitting: boolean
    isCompleted: boolean

    submissionResult: FlagSubmissionResponse | null
    error: string | null

    maxScore: number

    onFlagChange: (flag: string) => void

    onSubmitFlag: (
        request: FlagSubmissionRequest
    ) => void
}

// ==================================================
// FLAG SUBMISSION
// ==================================================

function FlagSubmission({
                            flagInput,

                            isFlagUnlocked,
                            isSubmitting,
                            isCompleted,

                            submissionResult,
                            error,

                            maxScore,

                            onFlagChange,
                            onSubmitFlag,
                        }: FlagSubmissionProps) {

    const isLocked =
        !isFlagUnlocked ||
        isSubmitting ||
        isCompleted

    const canSubmit =
        !isLocked &&
        flagInput.trim().length > 0 &&
        flagInput.trim().length <= 200

    const isSuccessful =
        submissionResult?.correct === true &&
        submissionResult.status === 'COMPLETED'

    const displayedMaxScore =
        submissionResult?.maxScore ?? maxScore

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    function handleSubmit() {

        if (!canSubmit) {
            return
        }

        const request: FlagSubmissionRequest = {
            flag: flagInput.trim(),
        }

        onSubmitFlag(request)
    }

    return (
        <section
            className="overflow-hidden rounded-xl
                       border border-slate-200 bg-white"
        >

            {/* Panel header */}
            <header
                className="border-b border-slate-200
                           bg-slate-50 p-5"
            >

                <div className="flex items-start gap-3">

                    <div className="rounded-xl bg-blue-100 p-3">

                        <Flag
                            size={25}
                            className="text-blue-600"
                        />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h2
                            className="text-lg font-bold
                                       text-slate-800"
                        >
                            Flag Submission
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Submit the flag obtained from your
                            successful investigation to complete
                            the TechStore challenge.
                        </p>

                    </div>

                </div>

                {/* Maximum score */}
                <div
                    className="mt-4 flex items-center
                               justify-between gap-3"
                >

                    <span
                        className="text-xs
                                   text-slate-500"
                    >
                        Maximum Score
                    </span>

                    <span
                        className="inline-flex items-center
                                   gap-2 rounded-full
                                   bg-amber-100 px-3 py-1
                                   text-xs font-semibold
                                   text-amber-700"
                    >

                        <Trophy size={14} />

                        {displayedMaxScore} points

                    </span>

                </div>

            </header>

            <div className="space-y-5 p-5">

                {/* Locked state */}
                {!isFlagUnlocked && !isCompleted && (
                    <div
                        className="rounded-xl border
                                   border-dashed border-slate-300
                                   bg-slate-50 p-6 text-center"
                    >

                        <div
                            className="mx-auto flex h-14 w-14
                                       items-center justify-center
                                       rounded-full bg-slate-200"
                        >

                            <LockKeyhole
                                size={26}
                                className="text-slate-500"
                            />

                        </div>

                        <h3
                            className="mt-4 font-semibold
                                       text-slate-700"
                        >
                            Submission Locked
                        </h3>

                        <p
                            className="mt-2 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Complete the investigation and
                            unlock the challenge flag before
                            submitting your answer.
                        </p>

                    </div>
                )}

                {/* Unlocked state */}
                {isFlagUnlocked && !isCompleted && (
                    <div
                        className="flex items-start gap-3
                                   rounded-lg border
                                   border-green-200
                                   bg-green-50 p-4"
                    >

                        <ShieldCheck
                            size={21}
                            className="shrink-0 text-green-600"
                        />

                        <div>

                            <h3
                                className="text-sm font-semibold
                                           text-green-800"
                            >
                                Flag Submission Unlocked
                            </h3>

                            <p
                                className="mt-1 text-xs
                                           leading-relaxed
                                           text-green-700"
                            >
                                Your investigation has been
                                verified successfully.
                                Enter the unlocked flag below.
                            </p>

                        </div>

                    </div>
                )}

                {/* Flag submission form */}
                {!isCompleted && (
                    <form
                        onSubmit={event => {
                            event.preventDefault()
                            handleSubmit()
                        }}
                        className="space-y-4"
                    >

                        <div>

                            <label
                                htmlFor="techstore-flag"
                                className="block text-sm
                                           font-semibold
                                           text-slate-700"
                            >
                                Challenge Flag
                            </label>

                            <div className="relative mt-2">

                                <Flag
                                    size={19}
                                    className="pointer-events-none
                                               absolute left-3
                                               top-1/2
                                               -translate-y-1/2
                                               text-slate-400"
                                />

                                <input
                                    id="techstore-flag"
                                    type="text"
                                    value={flagInput}
                                    disabled={isLocked}
                                    maxLength={200}
                                    autoComplete="off"
                                    autoCapitalize="none"
                                    spellCheck={false}
                                    onChange={event =>
                                        onFlagChange(
                                            event.target.value
                                        )
                                    }
                                    placeholder="FLAG{...}"
                                    className="w-full rounded-lg
                                               border border-slate-200
                                               bg-white py-3
                                               pl-11 pr-4
                                               font-mono text-sm
                                               text-slate-800
                                               outline-none
                                               focus:border-blue-500
                                               focus:ring-1
                                               focus:ring-blue-500
                                               disabled:cursor-not-allowed
                                               disabled:bg-slate-100"
                                />

                            </div>

                            <div
                                className="mt-2 flex items-center
                                           justify-between gap-3"
                            >

                                <p
                                    className="text-xs
                                               text-slate-500"
                                >
                                    Flags are case-sensitive.
                                </p>

                                <span
                                    className="text-xs
                                               text-slate-400"
                                >
                                    {flagInput.length}/200
                                </span>

                            </div>

                        </div>

                        {/* Submit button */}
                        <button
                            type="submit"
                            disabled={!canSubmit}
                            className="inline-flex w-full
                                       items-center justify-center
                                       gap-2 rounded-lg
                                       bg-blue-600 px-4 py-3
                                       text-sm font-semibold
                                       text-white transition-colors
                                       hover:bg-blue-700
                                       disabled:cursor-not-allowed
                                       disabled:bg-slate-300"
                        >

                            {isSubmitting ? (
                                <>

                                    <Loader2
                                        size={18}
                                        className="animate-spin"
                                    />

                                    Verifying Flag...

                                </>
                            ) : (
                                <>

                                    <Send size={18} />

                                    Submit Flag

                                </>
                            )}

                        </button>

                    </form>
                )}

                {/* API error */}
                {error && !isCompleted && (
                    <div
                        role="alert"
                        className="flex items-start gap-3
                                   rounded-xl border
                                   border-red-200
                                   bg-red-50 p-4"
                    >

                        <AlertCircle
                            size={21}
                            className="shrink-0 text-red-600"
                        />

                        <div className="min-w-0">

                            <h3
                                className="text-sm font-semibold
                                           text-red-800"
                            >
                                Submission Failed
                            </h3>

                            <p
                                className="mt-2 break-words
                                           text-sm text-red-700"
                            >
                                {error}
                            </p>

                        </div>

                    </div>
                )}

                {/* Invalid flag */}
                {submissionResult?.status === 'INVALID_FLAG' &&
                    !isCompleted && (
                        <div
                            role="status"
                            className="flex items-start gap-3
                                   rounded-xl border
                                   border-amber-200
                                   bg-amber-50 p-4"
                        >

                            <AlertCircle
                                size={21}
                                className="shrink-0 text-amber-600"
                            />

                            <div className="min-w-0">

                                <h3
                                    className="font-semibold
                                           text-amber-800"
                                >
                                    Incorrect Flag
                                </h3>

                                <p
                                    className="mt-2 text-sm
                                           leading-relaxed
                                           text-amber-700"
                                >
                                    {submissionResult.message}
                                </p>

                                <p
                                    className="mt-2 text-xs
                                           leading-relaxed
                                           text-amber-700"
                                >
                                    Check the flag obtained from
                                    your investigation and try again.
                                </p>

                            </div>

                        </div>
                    )}

                {/* Successful submission */}
                {isSuccessful && submissionResult && (
                    <section
                        aria-live="polite"
                        className="overflow-hidden rounded-xl
                                   border border-green-200"
                    >

                        {/* Completion banner */}
                        <div
                            className="bg-linear-to-br
                                       from-green-600
                                       to-emerald-500
                                       px-5 py-8 text-center
                                       text-white"
                        >

                            <div
                                className="mx-auto flex
                                           h-16 w-16
                                           items-center
                                           justify-center
                                           rounded-full
                                           bg-white/20"
                            >

                                <Trophy size={34} />

                            </div>

                            <h3
                                className="mt-4 text-xl
                                           font-bold"
                            >
                                Challenge Completed!
                            </h3>

                            <p
                                className="mt-2 text-sm
                                           leading-relaxed
                                           text-green-100"
                            >
                                {submissionResult.message}
                            </p>

                        </div>

                        {/* Final score */}
                        <div
                            className="bg-green-50
                                       p-6 text-center"
                        >

                            <p
                                className="text-xs font-semibold
                                           uppercase tracking-wide
                                           text-green-700"
                            >
                                Final Score
                            </p>

                            <div
                                className="mt-3 flex
                                           items-baseline
                                           justify-center gap-2"
                            >

                                <span
                                    className="text-5xl font-bold
                                               text-green-700"
                                >
                                    {submissionResult.score}
                                </span>

                                <span
                                    className="text-xl
                                               font-medium
                                               text-green-600"
                                >
                                    / {submissionResult.maxScore}
                                </span>

                            </div>

                            <p
                                className="mt-2 text-sm
                                           text-green-700"
                            >
                                Points Earned
                            </p>

                        </div>

                        {/* Completion details */}
                        <div
                            className="space-y-3
                                       bg-white p-5"
                        >

                            <div
                                className="flex items-center
                                           gap-3 text-sm
                                           text-slate-700"
                            >

                                <CheckCircle2
                                    size={19}
                                    className="shrink-0
                                               text-green-600"
                                />

                                Investigation verified

                            </div>

                            <div
                                className="flex items-center
                                           gap-3 text-sm
                                           text-slate-700"
                            >

                                <CheckCircle2
                                    size={19}
                                    className="shrink-0
                                               text-green-600"
                                />

                                Challenge flag accepted

                            </div>

                            <div
                                className="flex items-center
                                           gap-3 text-sm
                                           text-slate-700"
                            >

                                <CheckCircle2
                                    size={19}
                                    className="shrink-0
                                               text-green-600"
                                />

                                Final score calculated

                            </div>

                            {submissionResult.writeup && (
                                <div
                                    className="flex items-center
                                               gap-3 text-sm
                                               text-slate-700"
                                >

                                    <CheckCircle2
                                        size={19}
                                        className="shrink-0
                                                   text-green-600"
                                    />

                                    Challenge write-up unlocked

                                </div>
                            )}

                        </div>

                    </section>
                )}

                {/* Write-up information */}
                {isSuccessful && submissionResult?.writeup && (
                    <div
                        className="flex items-start gap-3
                                   rounded-lg border
                                   border-blue-100
                                   bg-blue-50 p-4"
                    >

                        <Info
                            size={18}
                            className="mt-0.5 shrink-0
                                       text-blue-600"
                        />

                        <p
                            className="text-xs leading-relaxed
                                       text-blue-700"
                        >
                            The challenge write-up is now
                            available. Review the investigation
                            process, root cause and recommended
                            remediation measures.
                        </p>

                    </div>
                )}

            </div>

        </section>
    )
}

export default FlagSubmission