
import {
    Lightbulb,
    Lock,
    Eye,
    Loader2,
    CheckCircle2,
    AlertCircle,
    Info,
} from 'lucide-react'

import type {
    ChallengeHint,
} from '../netwatch.types'

import {
    getNextHintNumber,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ChallengeHintsProps {
    totalHints: number

    revealedHints: ChallengeHint[]

    loadingHintNumber: number | null

    revealDisabled: boolean

    error: string | null

    onRevealHint: (hintNumber: number) => void
}

// ==================================================
// HINT CARD TYPES
// ==================================================

type HintCardStatus =
    | 'AVAILABLE'
    | 'LOADING'
    | 'REVEALED'
    | 'LOCKED'

interface HintCardProps {
    hintNumber: number

    status: HintCardStatus

    content: string | null

    lockedDescription: string

    onReveal: () => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5 text-slate-100'

const focusClassName =
    'focus-visible:outline-2 ' +
    'focus-visible:outline-sky-400'

// ==================================================
// HINT STATUS CONFIGURATION
// ==================================================

function getHintStatusConfiguration(
    status: HintCardStatus
) {

    switch (status) {

        case 'AVAILABLE':
            return {
                label: 'Available',
                icon: Lightbulb,
                textClass: 'text-amber-400',
                cardClass:
                    'border-amber-500/30 bg-amber-500/5',
            }

        case 'LOADING':
            return {
                label: 'Loading',
                icon: Loader2,
                textClass: 'text-amber-400',
                cardClass:
                    'border-amber-500/30 bg-amber-500/5',
            }

        case 'REVEALED':
            return {
                label: 'Revealed',
                icon: CheckCircle2,
                textClass: 'text-emerald-400',
                cardClass:
                    'border-emerald-500/30 bg-emerald-500/5',
            }

        case 'LOCKED':
            return {
                label: 'Locked',
                icon: Lock,
                textClass: 'text-slate-500',
                cardClass:
                    'border-slate-700 bg-slate-950/50',
            }
    }
}

// ==================================================
// HINT CARD COMPONENT
// ==================================================

function HintCard({
                      hintNumber,
                      status,
                      content,
                      lockedDescription,
                      onReveal,
                  }: HintCardProps) {

    const configuration =
        getHintStatusConfiguration(status)

    const StatusIcon =
        configuration.icon

    const isAvailable =
        status === 'AVAILABLE'

    const isLoading =
        status === 'LOADING'

    const isRevealed =
        status === 'REVEALED'

    function handleReveal() {

        if (!isAvailable) {
            return
        }

        onReveal()
    }

    return (
        <section
            aria-busy={isLoading}
            className={`min-w-0 rounded-lg border p-4 ${configuration.cardClass}`}
        >

            {/* ================================== */}
            {/* HINT HEADER                        */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-2">

                <div className="flex min-w-0 items-center gap-2">

                    <StatusIcon
                        size={18}
                        aria-hidden="true"
                        className={`shrink-0 ${configuration.textClass} ${
                            isLoading
                                ? 'animate-spin'
                                : ''
                        }`}
                    />

                    <h3 className="text-sm font-semibold text-slate-200">

                        Hint {hintNumber}

                    </h3>

                </div>

                <span className={`text-xs font-medium ${configuration.textClass}`}>

                    {configuration.label}

                </span>

            </div>

            {/* ================================== */}
            {/* REVEALED HINT CONTENT              */}
            {/* ================================== */}

            {isRevealed ? (

                <div className="mt-3 border-t border-emerald-500/20 pt-3">

                    <div className="whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                        {content}

                    </div>

                </div>

            ) : isAvailable || isLoading ? (

                <>

                    <p className="mt-3 text-xs leading-relaxed text-slate-400">

                        {isLoading
                            ? 'Retrieving hint content from the server.'
                            : 'Reveal this hint if you need additional investigation guidance.'}

                    </p>

                    <button
                        type="button"
                        disabled={!isAvailable}
                        onClick={handleReveal}
                        className={`mt-3 flex w-full items-center justify-center gap-2 rounded-lg px-3 py-2.5 text-xs font-semibold transition-colors ${focusClassName} ${
                            isLoading
                                ? 'cursor-not-allowed border border-amber-500/20 bg-amber-500/10 text-amber-400'
                                : 'bg-amber-600 text-white hover:bg-amber-500'
                        }`}
                    >

                        {isLoading ? (

                            <>

                                <Loader2
                                    size={16}
                                    aria-hidden="true"
                                    className="animate-spin"
                                />

                                Loading Hint...

                            </>

                        ) : (

                            <>

                                <Eye
                                    size={16}
                                    aria-hidden="true"
                                />

                                Reveal Hint {hintNumber}

                            </>

                        )}

                    </button>

                </>

            ) : (

                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                    {lockedDescription}

                </p>

            )}

        </section>
    )
}

// ==================================================
// CHALLENGE HINTS COMPONENT
// ==================================================

function ChallengeHints({
                            totalHints,
                            revealedHints,
                            loadingHintNumber,
                            revealDisabled,
                            error,
                            onRevealHint,
                        }: ChallengeHintsProps) {

    // ==============================================
    // VALIDATE HINT CONFIGURATION
    // ==============================================

    const validTotalHints =
        Number.isSafeInteger(totalHints) &&
        totalHints > 0
            ? totalHints
            : 0

    // ==============================================
    // RESOLVE REVEALED HINTS
    // ==============================================

    const revealedHintMap =
        new Map<number, ChallengeHint>()

    for (const hint of revealedHints) {

        if (
            !Number.isSafeInteger(hint.number) ||
            hint.number < 1 ||
            hint.number > validTotalHints ||
            hint.content.trim() === ''
        ) {
            continue
        }

        if (!revealedHintMap.has(hint.number)) {

            revealedHintMap.set(
                hint.number,
                hint
            )
        }
    }

    const validRevealedHints =
        Array.from(revealedHintMap.values())

    const revealedCount =
        revealedHintMap.size

    // ==============================================
    // DERIVE HINT SEQUENCE
    // ==============================================

    const nextHintNumber =
        getNextHintNumber(
            validRevealedHints,
            validTotalHints
        )

    const isLoadingAnyHint =
        loadingHintNumber !== null

    const allHintsRevealed =
        validTotalHints > 0 &&
        revealedCount === validTotalHints

    const hintNumbers = Array.from(
        { length: validTotalHints },
        (_, index) => index + 1
    )

    // ==============================================
    // REVEAL GUARD
    // ==============================================

    function canRevealHint(
        hintNumber: number
    ): boolean {

        return (
            Number.isSafeInteger(hintNumber) &&
            hintNumber >= 1 &&
            hintNumber <= validTotalHints &&
            hintNumber === nextHintNumber &&
            !revealedHintMap.has(hintNumber) &&
            !isLoadingAnyHint &&
            !revealDisabled
        )
    }

    function handleRevealHint(
        hintNumber: number
    ) {

        if (!canRevealHint(hintNumber)) {
            return
        }

        onRevealHint(hintNumber)
    }

    // ==============================================
    // DERIVE CARD STATUS
    // ==============================================

    function getHintCardStatus(
        hintNumber: number
    ): HintCardStatus {

        if (revealedHintMap.has(hintNumber)) {
            return 'REVEALED'
        }

        if (loadingHintNumber === hintNumber) {
            return 'LOADING'
        }

        if (canRevealHint(hintNumber)) {
            return 'AVAILABLE'
        }

        return 'LOCKED'
    }

    function getLockedDescription(
        hintNumber: number
    ): string {

        if (revealDisabled) {

            return 'Additional hints are currently unavailable.'
        }

        if (isLoadingAnyHint) {

            return 'Wait until the current hint request finishes.'
        }

        if (
            nextHintNumber !== null &&
            hintNumber > nextHintNumber
        ) {

            return `Reveal Hint ${nextHintNumber} first.`
        }

        return 'This hint is not available yet.'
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

                <div className="shrink-0 rounded-xl bg-amber-500/10 p-3">

                    <Lightbulb
                        size={24}
                        aria-hidden="true"
                        className="text-amber-400"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold text-slate-100">

                        Challenge Hints

                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">

                        Reveal hints if you need
                        assistance with your investigation.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* HINT COUNTER                       */}
            {/* ================================== */}

            <div className="mt-5 flex flex-wrap items-center justify-between gap-2 rounded-lg border border-slate-700 bg-slate-950/60 p-3">

                <span className="text-xs font-medium text-slate-400">

                    Hints Revealed

                </span>

                <span
                    aria-live="polite"
                    className="text-lg font-bold tabular-nums text-amber-400"
                >

                    {revealedCount} / {validTotalHints}

                </span>

            </div>

            {/* ================================== */}
            {/* HINT REQUEST ERROR                 */}
            {/* ================================== */}

            {error && (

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

                            Hint Request Failed

                        </p>

                        <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                            {error}

                        </p>

                        {nextHintNumber !== null &&
                            canRevealHint(nextHintNumber) && (

                                <p className="mt-2 text-xs leading-relaxed text-slate-400">

                                    Select Reveal Hint again
                                    to retry the request.

                                </p>

                            )}

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* HINT CARDS                         */}
            {/* ================================== */}

            {validTotalHints === 0 ? (

                <div className="mt-4 rounded-lg border border-slate-700 bg-slate-950/50 p-4 text-center">

                    <p className="text-xs text-slate-500">

                        No hints are available for this challenge.

                    </p>

                </div>

            ) : (

                <div className="mt-4 space-y-3">

                    {hintNumbers.map(hintNumber => (

                        <HintCard
                            key={hintNumber}
                            hintNumber={hintNumber}
                            status={getHintCardStatus(
                                hintNumber
                            )}
                            content={
                                revealedHintMap.get(
                                    hintNumber
                                )?.content ?? null
                            }
                            lockedDescription={
                                getLockedDescription(
                                    hintNumber
                                )
                            }
                            onReveal={() =>
                                handleRevealHint(
                                    hintNumber
                                )
                            }
                        />

                    ))}

                </div>

            )}

            {/* ================================== */}
            {/* HINT COMPLETION NOTICE             */}
            {/* ================================== */}

            {allHintsRevealed ? (

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-emerald-500/20 bg-emerald-500/5 p-3">

                    <CheckCircle2
                        size={16}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-emerald-400"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">

                        All available hints have been
                        revealed. You can review their
                        contents at any time.

                    </p>

                </div>

            ) : revealDisabled &&
            validTotalHints > 0 ? (

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-slate-700 bg-slate-950/50 p-3">

                    <Lock
                        size={16}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-slate-500"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">

                        Additional hint requests are
                        currently disabled. Previously
                        revealed hints remain available
                        for review.

                    </p>

                </div>

            ) : null}

            {/* ================================== */}
            {/* HINT SCORING POLICY                */}
            {/* ================================== */}

            <div className="mt-5 flex items-start gap-2 border-t border-slate-700 pt-4">

                <Info
                    size={16}
                    aria-hidden="true"
                    className="mt-0.5 shrink-0 text-slate-500"
                />

                <p className="text-xs leading-relaxed text-slate-400">

                    Using hints does not reduce your
                    challenge score.

                </p>

            </div>

        </section>
    )
}

export default ChallengeHints
