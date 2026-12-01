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
    RevealedHint,
} from '../rootquest.types'

interface ChallengeHintsProps {
    totalHints: number
    revealedHints: RevealedHint[]
    loadingHintNumber: number | null
    revealDisabled: boolean
    error: string | null
    onRevealHint: (hintNumber: number) => void
}

function ChallengeHints({
                            totalHints,
                            revealedHints,
                            loadingHintNumber,
                            revealDisabled,
                            error,
                            onRevealHint,
                        }: ChallengeHintsProps) {

    const validTotalHints =
        Number.isSafeInteger(totalHints) &&
        totalHints > 0
            ? totalHints
            : 0

    const hintMap = new Map<number, RevealedHint>()

    for (const hint of revealedHints) {

        if (
            Number.isSafeInteger(hint.number) &&
            hint.number >= 1 &&
            hint.number <= validTotalHints &&
            hint.content.trim() !== ''
        ) {
            hintMap.set(hint.number, hint)
        }
    }

    const hintNumbers = Array.from(
        { length: validTotalHints },
        (_, index) => index + 1
    )

    const nextHintNumber =
        hintNumbers.find(number => !hintMap.has(number))
        ?? null

    const isLoadingAnyHint =
        loadingHintNumber !== null

    function canRevealHint(number: number): boolean {

        return (
            !revealDisabled &&
            !isLoadingAnyHint &&
            number === nextHintNumber &&
            !hintMap.has(number)
        )
    }

    function handleRevealHint(number: number) {

        if (canRevealHint(number)) {
            onRevealHint(number)
        }
    }

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* PANEL HEADER */}

            <div className="flex items-start gap-3">

                <div className="shrink-0 rounded-xl bg-amber-500/10 p-3">

                    <Lightbulb
                        size={24}
                        className="text-amber-400"
                        aria-hidden="true"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold">
                        Challenge Hints
                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">
                        Reveal additional guidance when needed.
                    </p>

                </div>

            </div>

            {/* HINT COUNTER */}

            <div className="mt-5 flex items-center justify-between rounded-lg border border-slate-700 bg-slate-950/60 p-3">

                <span className="text-xs text-slate-400">
                    Hints Revealed
                </span>

                <span
                    aria-live="polite"
                    className="text-lg font-bold tabular-nums text-amber-400"
                >
                    {hintMap.size} / {validTotalHints}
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
                            Hint Request Failed
                        </p>

                        <p className="mt-2 whitespace-pre-wrap break-words text-xs text-slate-300">
                            {error}
                        </p>

                    </div>

                </div>

            )}

            {/* HINT CARDS */}

            <div className="mt-4 space-y-3">

                {hintNumbers.map(number => {

                    const revealedHint = hintMap.get(number)

                    const isRevealed =
                        revealedHint !== undefined

                    const isLoading =
                        loadingHintNumber === number

                    const isAvailable =
                        canRevealHint(number)

                    const StatusIcon = isRevealed
                        ? CheckCircle2
                        : isLoading
                            ? Loader2
                            : isAvailable
                                ? Lightbulb
                                : Lock

                    const statusText = isRevealed
                        ? 'Revealed'
                        : isLoading
                            ? 'Loading'
                            : isAvailable
                                ? 'Available'
                                : 'Locked'

                    const statusClass = isRevealed
                        ? 'text-emerald-400'
                        : isAvailable || isLoading
                            ? 'text-amber-400'
                            : 'text-slate-500'

                    const cardClass = isRevealed
                        ? 'border-emerald-500/30 bg-emerald-500/5'
                        : isAvailable || isLoading
                            ? 'border-amber-500/30 bg-amber-500/5'
                            : 'border-slate-700 bg-slate-950/50'

                    return (

                        <section
                            key={number}
                            aria-busy={isLoading}
                            className={`min-w-0 rounded-lg border p-4 ${cardClass}`}
                        >

                            <div className="flex items-center justify-between gap-2">

                                <div className="flex items-center gap-2">

                                    <StatusIcon
                                        size={18}
                                        aria-hidden="true"
                                        className={`${statusClass} ${
                                            isLoading
                                                ? 'animate-spin'
                                                : ''
                                        }`}
                                    />

                                    <h3 className="text-sm font-semibold">
                                        Hint {number}
                                    </h3>

                                </div>

                                <span className={`text-xs ${statusClass}`}>
                                    {statusText}
                                </span>

                            </div>

                            {isRevealed ? (

                                <div className="mt-3 border-t border-emerald-500/20 pt-3">

                                    <p className="whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">
                                        {revealedHint.content}
                                    </p>

                                </div>

                            ) : isAvailable || isLoading ? (

                                <button
                                    type="button"
                                    disabled={!isAvailable}
                                    onClick={() => handleRevealHint(number)}
                                    className="mt-4 flex w-full items-center justify-center gap-2 rounded-lg bg-amber-600 px-3 py-2.5 text-xs font-semibold text-white transition-colors hover:bg-amber-500 disabled:cursor-not-allowed disabled:opacity-50"
                                >

                                    {isLoading ? (

                                        <>
                                            <Loader2
                                                size={16}
                                                className="animate-spin"
                                            />
                                            Loading Hint...
                                        </>

                                    ) : (

                                        <>
                                            <Eye size={16} />
                                            Reveal Hint {number}
                                        </>

                                    )}

                                </button>

                            ) : (

                                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                                    {revealDisabled
                                        ? 'Additional hints are currently unavailable.'
                                        : isLoadingAnyHint
                                            ? 'Wait for the current request to finish.'
                                            : nextHintNumber !== null
                                                ? `Reveal Hint ${nextHintNumber} first.`
                                                : 'This hint is unavailable.'}

                                </p>

                            )}

                        </section>

                    )
                })}

            </div>

            {validTotalHints === 0 && (

                <p className="mt-4 text-center text-xs text-slate-500">
                    No hints are available.
                </p>

            )}

            {/* SCORING POLICY */}

            <div className="mt-5 flex items-start gap-2 border-t border-slate-700 pt-4">

                <Info
                    size={16}
                    className="shrink-0 text-slate-500"
                    aria-hidden="true"
                />

                <p className="text-xs leading-relaxed text-slate-400">
                    Using hints does not reduce your challenge score.
                </p>

            </div>

        </section>
    )
}

export default ChallengeHints