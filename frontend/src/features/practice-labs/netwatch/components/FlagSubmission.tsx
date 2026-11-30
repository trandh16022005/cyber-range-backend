
import {
    useState,
    useId,
} from 'react'

import {
    Flag,
    Lock,
    LockOpen,
    Copy,
    Check,
    CheckCircle2,
    AlertCircle,
    Send,
    Loader2,
    Trophy,
    Info,
} from 'lucide-react'

import type {
    ChallengeStatus,
    FlagSubmissionResponse,
} from '../netwatch.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface FlagSubmissionProps {
    challengeStatus: ChallengeStatus

    unlockedFlag: string | null

    flagInput: string

    isSubmitting: boolean

    submissionDisabled: boolean

    submissionResult: FlagSubmissionResponse | null

    error: string | null

    onFlagInputChange: (flag: string) => void

    onSubmit: () => void
}

// ==================================================
// CLIPBOARD TYPES
// ==================================================

type CopyStatus =
    | 'IDLE'
    | 'COPIED'
    | 'FAILED'

interface UnlockedFlagCardProps {
    flag: string
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const MAX_FLAG_LENGTH = 200

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5 text-slate-100'

const focusClassName =
    'focus-visible:outline-2 ' +
    'focus-visible:outline-sky-400'

const scoreFormatter = new Intl.NumberFormat(
    'en-US',
    {
        maximumFractionDigits: 2,
    }
)

// ==================================================
// UNLOCKED FLAG CARD
// ==================================================

function UnlockedFlagCard({
                              flag,
                          }: UnlockedFlagCardProps) {

    // ==============================================
    // CLIPBOARD UI STATE
    // ==============================================

    const [copyStatus, setCopyStatus] =
        useState<CopyStatus>('IDLE')

    // ==============================================
    // COPY FLAG
    // ==============================================

    async function handleCopyFlag() {

        if (!flag) {
            return
        }

        setCopyStatus('IDLE')

        try {

            await navigator.clipboard.writeText(
                flag
            )

            setCopyStatus('COPIED')

        } catch {

            setCopyStatus('FAILED')
        }
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 rounded-lg border border-amber-500/30 bg-amber-500/5 p-4">

            {/* ================================== */}
            {/* UNLOCKED HEADER                    */}
            {/* ================================== */}

            <div className="flex items-center gap-2">

                <LockOpen
                    size={19}
                    aria-hidden="true"
                    className="shrink-0 text-amber-400"
                />

                <h3 className="text-sm font-semibold text-amber-400">

                    Flag Unlocked

                </h3>

            </div>

            <p className="mt-2 text-xs leading-relaxed text-slate-400">

                Your investigation has been verified.
                Copy the unlocked flag and submit it
                to complete the challenge.

            </p>

            {/* ================================== */}
            {/* FLAG CONTENT                       */}
            {/* ================================== */}

            <div className="mt-4 rounded-lg border border-amber-500/20 bg-slate-950 p-3">

                <p className="text-xs font-medium text-slate-500">

                    Unlocked Challenge Flag

                </p>

                <code className="mt-2 block select-all whitespace-pre-wrap break-all font-mono text-sm font-medium leading-relaxed text-amber-400">

                    {flag}

                </code>

            </div>

            {/* ================================== */}
            {/* COPY ACTION                        */}
            {/* ================================== */}

            <button
                type="button"
                onClick={handleCopyFlag}
                className={`mt-3 flex w-full items-center justify-center gap-2 rounded-lg border px-3 py-2.5 text-xs font-semibold transition-colors ${focusClassName} ${
                    copyStatus === 'COPIED'
                        ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400 hover:bg-emerald-500/20'
                        : 'border-amber-500/30 bg-amber-500/10 text-amber-400 hover:bg-amber-500/20'
                }`}
            >

                {copyStatus === 'COPIED' ? (

                    <>

                        <Check
                            size={16}
                            aria-hidden="true"
                        />

                        Copied

                    </>

                ) : (

                    <>

                        <Copy
                            size={16}
                            aria-hidden="true"
                        />

                        Copy Flag

                    </>

                )}

            </button>

            {/* ================================== */}
            {/* CLIPBOARD FEEDBACK                 */}
            {/* ================================== */}

            {copyStatus === 'COPIED' && (

                <p
                    role="status"
                    className="mt-2 text-xs leading-relaxed text-emerald-400"
                >

                    Flag copied to clipboard.

                </p>

            )}

            {copyStatus === 'FAILED' && (

                <div
                    role="alert"
                    className="mt-3 flex items-start gap-2 rounded-lg border border-red-500/20 bg-red-500/5 p-3"
                >

                    <AlertCircle
                        size={16}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-red-400"
                    />

                    <p className="min-w-0 text-xs leading-relaxed text-slate-300">

                        Unable to copy the flag automatically.
                        Please select and copy it manually.

                    </p>

                </div>

            )}

        </section>
    )
}

// ==================================================
// FLAG SUBMISSION COMPONENT
// ==================================================

function FlagSubmission({
                            challengeStatus,

                            unlockedFlag,
                            flagInput,

                            isSubmitting,
                            submissionDisabled,

                            submissionResult,
                            error,

                            onFlagInputChange,
                            onSubmit,
                        }: FlagSubmissionProps) {

    // ==============================================
    // ACCESSIBILITY IDS
    // ==============================================

    const inputId = useId()

    const inputDescriptionId =
        `${inputId}-description`

    // ==============================================
    // DERIVED CHALLENGE STATE
    // ==============================================

    const isCompleted =
        challengeStatus === 'COMPLETED'

    const isFlagUnlocked =
        challengeStatus === 'FLAG_UNLOCKED'

    const hasUnlockedFlag =
        Boolean(unlockedFlag)

    const canEditFlag =
        isFlagUnlocked &&
        hasUnlockedFlag &&
        !isSubmitting &&
        !submissionDisabled

    // ==============================================
    // INPUT VALIDATION
    // ==============================================

    const hasFlagInput =
        flagInput.trim().length > 0

    const isFlagTooLong =
        flagInput.length > MAX_FLAG_LENGTH

    const canSubmit =
        isFlagUnlocked &&
        hasUnlockedFlag &&
        hasFlagInput &&
        !isFlagTooLong &&
        !isSubmitting &&
        !submissionDisabled

    // ==============================================
    // SUBMISSION RESULT
    // ==============================================

    const isSuccessfulSubmission =
        submissionResult?.correct === true &&
        submissionResult.status === 'COMPLETED'

    const hasCompletedResult =
        isCompleted &&
        isSuccessfulSubmission

    const hasInvalidFlagResult =
        submissionResult?.correct === false &&
        submissionResult.status === 'INVALID_FLAG'

    // ==============================================
    // EVENT HANDLERS
    // ==============================================

    function handleFlagInputChange(
        value: string
    ) {

        if (!canEditFlag) {
            return
        }

        if (value.length > MAX_FLAG_LENGTH) {
            return
        }

        onFlagInputChange(value)
    }

    function handleSubmit() {

        if (!canSubmit) {
            return
        }

        onSubmit()
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className={panelClassName}>

            {/* ================================== */}
            {/* PANEL HEADER                       */}
            {/* ================================== */}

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

                    <h2 className="text-lg font-bold text-slate-100">

                        Flag Submission

                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">

                        Submit the unlocked flag to
                        complete your challenge.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* COMPLETED CHALLENGE                */}
            {/* ================================== */}

            {isCompleted ? (

                <div className="mt-5">

                    {hasCompletedResult &&
                    submissionResult ? (

                        <div
                            role="status"
                            className="rounded-lg border border-emerald-500/30 bg-emerald-500/5 p-5"
                        >

                            <div className="flex flex-col items-center text-center">

                                <div className="rounded-full bg-emerald-500/10 p-4">

                                    <CheckCircle2
                                        size={36}
                                        aria-hidden="true"
                                        className="text-emerald-400"
                                    />

                                </div>

                                <h3 className="mt-4 text-lg font-bold text-emerald-400">

                                    Challenge Completed

                                </h3>

                                <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                                    {submissionResult.message}

                                </p>

                            </div>

                            {/* ================== */}
                            {/* FINAL SCORE        */}
                            {/* ================== */}

                            <div className="mt-5 rounded-lg border border-emerald-500/20 bg-slate-950/60 p-4 text-center">

                                <div className="flex items-center justify-center gap-2">

                                    <Trophy
                                        size={17}
                                        aria-hidden="true"
                                        className="text-emerald-400"
                                    />

                                    <p className="text-xs font-medium text-slate-400">

                                        Final Challenge Score

                                    </p>

                                </div>

                                <p className="mt-3 break-words text-3xl font-bold tabular-nums text-emerald-400">

                                    {scoreFormatter.format(
                                        submissionResult.score
                                    )}

                                    <span className="mx-1 text-lg font-medium text-slate-500">

                                        /

                                    </span>

                                    {scoreFormatter.format(
                                        submissionResult.maxScore
                                    )}

                                </p>

                                <p className="mt-2 text-xs text-slate-500">

                                    Points awarded by the server

                                </p>

                            </div>

                        </div>

                    ) : (

                        <div
                            role="status"
                            className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-950/50 p-4"
                        >

                            <Info
                                size={19}
                                aria-hidden="true"
                                className="mt-0.5 shrink-0 text-sky-400"
                            />

                            <div className="min-w-0">

                                <h3 className="text-sm font-semibold text-slate-200">

                                    Challenge Completed

                                </h3>

                                <p className="mt-2 text-xs leading-relaxed text-slate-400">

                                    The final submission result
                                    is currently unavailable.

                                </p>

                            </div>

                        </div>

                    )}

                    <button
                        type="button"
                        disabled
                        className="mt-4 flex w-full cursor-not-allowed items-center justify-center gap-2 rounded-lg border border-emerald-500/30 bg-emerald-500/10 px-4 py-3 text-sm font-semibold text-emerald-400"
                    >

                        <CheckCircle2
                            size={18}
                            aria-hidden="true"
                        />

                        Challenge Completed

                    </button>

                </div>

            ) : (

                <>

                    {/* ========================== */}
                    {/* FLAG AVAILABILITY          */}
                    {/* ========================== */}

                    <div className="mt-5">

                        {isFlagUnlocked &&
                        unlockedFlag ? (

                            <UnlockedFlagCard
                                key={unlockedFlag}
                                flag={unlockedFlag}
                            />

                        ) : isFlagUnlocked ? (

                            <div
                                role="alert"
                                className="flex items-start gap-3 rounded-lg border border-amber-500/30 bg-amber-500/5 p-4"
                            >

                                <AlertCircle
                                    size={20}
                                    aria-hidden="true"
                                    className="mt-0.5 shrink-0 text-amber-400"
                                />

                                <div className="min-w-0">

                                    <h3 className="text-sm font-semibold text-amber-400">

                                        Flag Unavailable

                                    </h3>

                                    <p className="mt-2 text-xs leading-relaxed text-slate-400">

                                        The unlocked flag is
                                        currently unavailable.
                                        Submission is disabled.

                                    </p>

                                </div>

                            </div>

                        ) : (

                            <div className="flex flex-col items-center rounded-lg border border-slate-700 bg-slate-950/50 px-4 py-7 text-center">

                                <div className="rounded-full bg-slate-800 p-4">

                                    <Lock
                                        size={30}
                                        aria-hidden="true"
                                        className="text-slate-500"
                                    />

                                </div>

                                <h3 className="mt-4 text-sm font-semibold text-slate-300">

                                    Flag Locked

                                </h3>

                                <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">

                                    Complete and verify your
                                    investigation to unlock
                                    the challenge flag.

                                </p>

                            </div>

                        )}

                    </div>

                    {/* ========================== */}
                    {/* FLAG INPUT                 */}
                    {/* ========================== */}

                    <div className="mt-5 border-t border-slate-700 pt-5">

                        <label
                            htmlFor={inputId}
                            className="text-sm font-semibold text-slate-200"
                        >

                            Challenge Flag

                        </label>

                        <p
                            id={inputDescriptionId}
                            className="mt-2 text-xs leading-relaxed text-slate-400"
                        >

                            Enter the unlocked flag exactly
                            as provided by the challenge.

                        </p>

                        <input
                            id={inputId}
                            type="text"
                            value={flagInput}
                            maxLength={MAX_FLAG_LENGTH}
                            disabled={!canEditFlag}
                            autoComplete="off"
                            autoCapitalize="off"
                            spellCheck={false}
                            aria-describedby={
                                inputDescriptionId
                            }
                            aria-invalid={
                                isFlagTooLong ||
                                (
                                    isFlagUnlocked &&
                                    hasInvalidFlagResult
                                )
                            }
                            onChange={event =>
                                handleFlagInputChange(
                                    event.target.value
                                )
                            }
                            placeholder="Enter your flag"
                            className={`mt-3 w-full min-w-0 rounded-lg border bg-slate-950 px-3 py-3 font-mono text-sm text-slate-200 outline-none transition-colors placeholder:text-slate-600 focus:ring-1 disabled:cursor-not-allowed disabled:bg-slate-950/50 disabled:text-slate-500 ${
                                isFlagTooLong ||
                                (
                                    isFlagUnlocked &&
                                    hasInvalidFlagResult
                                )
                                    ? 'border-red-500/50 focus:border-red-500 focus:ring-red-500'
                                    : 'border-slate-700 focus:border-sky-500 focus:ring-sky-500'
                            }`}
                        />

                        {/* ====================== */}
                        {/* CHARACTER COUNTER      */}
                        {/* ====================== */}

                        <div className="mt-2 flex flex-wrap items-center justify-between gap-2">

                            <span className="text-xs text-slate-500">

                                Maximum {MAX_FLAG_LENGTH} characters

                            </span>

                            <span className={`text-xs tabular-nums ${
                                isFlagTooLong
                                    ? 'text-red-400'
                                    : 'text-slate-500'
                            }`}>

                                {flagInput.length} / {MAX_FLAG_LENGTH}

                            </span>

                        </div>

                        {isFlagTooLong && (

                            <p
                                role="alert"
                                className="mt-2 text-xs leading-relaxed text-red-400"
                            >

                                The flag exceeds the maximum
                                allowed length.

                            </p>

                        )}

                    </div>

                    {/* ========================== */}
                    {/* REQUEST ERROR              */}
                    {/* ========================== */}

                    {error ? (

                        <div
                            role="alert"
                            className="mt-4 flex items-start gap-3 rounded-lg border border-red-500/30 bg-red-500/10 p-3"
                        >

                            <AlertCircle
                                size={18}
                                aria-hidden="true"
                                className="mt-0.5 shrink-0 text-red-400"
                            />

                            <div className="min-w-0">

                                <p className="text-xs font-semibold text-red-400">

                                    Flag Submission Failed

                                </p>

                                <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                                    {error}

                                </p>

                            </div>

                        </div>

                    ) : isFlagUnlocked &&
                    hasInvalidFlagResult &&
                    !isSubmitting &&
                    submissionResult ? (

                        <div
                            role="status"
                            className="mt-4 flex items-start gap-3 rounded-lg border border-amber-500/30 bg-amber-500/10 p-3"
                        >

                            <AlertCircle
                                size={18}
                                aria-hidden="true"
                                className="mt-0.5 shrink-0 text-amber-400"
                            />

                            <div className="min-w-0">

                                <p className="text-xs font-semibold text-amber-400">

                                    Invalid Flag

                                </p>

                                <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                                    {submissionResult.message}

                                </p>

                                <p className="mt-2 text-xs leading-relaxed text-slate-400">

                                    Your investigation remains
                                    verified. Check the flag
                                    and try again.

                                </p>

                            </div>

                        </div>

                    ) : null}

                    {/* ========================== */}
                    {/* SUBMIT ACTION              */}
                    {/* ========================== */}

                    <button
                        type="button"
                        disabled={!canSubmit}
                        aria-busy={isSubmitting}
                        onClick={handleSubmit}
                        className={`mt-5 flex w-full items-center justify-center gap-2 rounded-lg px-4 py-3 text-sm font-semibold transition-colors ${focusClassName} ${
                            canSubmit
                                ? 'bg-sky-600 text-white hover:bg-sky-500'
                                : 'cursor-not-allowed border border-slate-700 bg-slate-800 text-slate-500'
                        }`}
                    >

                        {isSubmitting ? (

                            <>

                                <Loader2
                                    size={18}
                                    aria-hidden="true"
                                    className="animate-spin"
                                />

                                Submitting Flag...

                            </>

                        ) : !isFlagUnlocked ||
                        !hasUnlockedFlag ? (

                            <>

                                <Lock
                                    size={17}
                                    aria-hidden="true"
                                />

                                Submit Flag

                            </>

                        ) : (

                            <>

                                <Send
                                    size={17}
                                    aria-hidden="true"
                                />

                                Submit Flag

                            </>

                        )}

                    </button>

                    {/* ========================== */}
                    {/* SUBMISSION GUIDANCE        */}
                    {/* ========================== */}

                    <p className="mt-3 text-center text-xs leading-relaxed text-slate-500">

                        {isSubmitting
                            ? 'Waiting for flag verification.'
                            : !isFlagUnlocked
                                ? 'Verify your investigation to unlock flag submission.'
                                : !hasUnlockedFlag
                                    ? 'The challenge flag is unavailable.'
                                    : submissionDisabled
                                        ? 'Flag submission is temporarily unavailable.'
                                        : isFlagTooLong
                                            ? 'The flag exceeds the allowed length.'
                                            : !hasFlagInput
                                                ? 'Enter the unlocked flag before submitting.'
                                                : 'Submit your flag for final challenge verification.'}

                    </p>

                </>

            )}

        </section>
    )
}

export default FlagSubmission
