import { useState } from 'react'

import {
    Lightbulb,
    LockKeyhole,
    UnlockKeyhole,
    ChevronDown,
    ChevronUp,
    Loader2,
    AlertCircle,
    Info,
    CheckCircle2,
} from 'lucide-react'

import type { ChallengeHint } from '../xss.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ChallengeHintsProps {
    hints: ChallengeHint[]
    totalHints: number
    isLoading: boolean
    isCompleted: boolean
    error: string | null

    onRequestHint: (number: number) => void
}

// ==================================================
// CHALLENGE HINTS
// ==================================================

function ChallengeHints({
                            hints,
                            totalHints,
                            isLoading,
                            isCompleted,
                            error,
                            onRequestHint,
                        }: ChallengeHintsProps) {

    const [expandedHints, setExpandedHints] =
        useState<number[]>([])

    // ==================================================
    // RESOLVE AVAILABLE HINTS
    // ==================================================

    const hintNumbers = Array.from(
        { length: totalHints },
        (_, index) => index + 1
    )

    const revealedCount = hintNumbers.filter(number =>
        hints.some(hint => hint.number === number)
    ).length

    const nextHintNumber = hintNumbers.find(number =>
        !hints.some(hint => hint.number === number)
    )

    const allHintsRevealed =
        revealedCount === totalHints

    // ==================================================
    // TOGGLE HINT CONTENT
    // ==================================================

    function handleToggleHint(number: number) {

        setExpandedHints(previous =>
            previous.includes(number)
                ? previous.filter(item => item !== number)
                : [...previous, number]
        )
    }

    // ==================================================
    // REQUEST NEXT HINT
    // ==================================================

    function handleRequestHint(number: number) {

        if (
            isLoading ||
            isCompleted ||
            number !== nextHintNumber
        ) {
            return
        }

        setExpandedHints(previous =>
            previous.includes(number)
                ? previous
                : [...previous, number]
        )

        onRequestHint(number)
    }

    return (
        <section
            className="overflow-hidden rounded-xl
                       border border-slate-200 bg-white"
        >

            {/* Hints header */}
            <header
                className="border-b border-slate-200
                           bg-slate-50 p-5"
            >

                <div className="flex items-start gap-3">

                    <div
                        className="rounded-xl
                                   bg-amber-100 p-3"
                    >

                        <Lightbulb
                            size={25}
                            className="text-amber-600"
                        />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h2
                            className="text-lg font-bold
                                       text-slate-800"
                        >
                            Challenge Hints
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Need some help? Reveal hints
                            gradually to guide your
                            investigation.
                        </p>

                    </div>

                </div>

                {/* Hint counter */}
                <div
                    className="mt-4 flex items-center
                               justify-between gap-3"
                >

                    <span className="text-xs text-slate-500">
                        Available assistance
                    </span>

                    <span
                        className="rounded-full bg-amber-100
                                   px-3 py-1 text-xs
                                   font-medium text-amber-700"
                    >
                        {revealedCount}/{totalHints} revealed
                    </span>

                </div>

            </header>

            <div className="space-y-4 p-5">

                {/* Hint usage information */}
                <div
                    className="flex items-start gap-3
                               rounded-lg border
                               border-amber-100
                               bg-amber-50 p-4"
                >

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0
                                   text-amber-600"
                    />

                    <p
                        className="text-xs leading-relaxed
                                   text-amber-700"
                    >
                        Hints are optional and can be
                        revealed in order. Try investigating
                        independently before requesting
                        additional assistance.
                        Using hints does not reduce
                        your challenge score.
                    </p>

                </div>

                {/* Hint list */}
                <div className="space-y-3">

                    {hintNumbers.map(number => {

                        const revealedHint = hints.find(
                            hint => hint.number === number
                        )

                        const isRevealed =
                            Boolean(revealedHint)

                        const isExpanded =
                            expandedHints.includes(number)

                        const canReveal =
                            !isRevealed &&
                            number === nextHintNumber &&
                            !isLoading &&
                            !isCompleted

                        const isRequesting =
                            isLoading &&
                            number === nextHintNumber

                        return (
                            <article
                                key={number}
                                className={`overflow-hidden
                                    rounded-xl border
                                    ${
                                    isRevealed
                                        ? 'border-amber-200'
                                        : 'border-slate-200'
                                }`}
                            >

                                {/* Hint header */}
                                <div
                                    className={`flex items-center
                                        gap-3 p-4
                                        ${
                                        isRevealed
                                            ? 'bg-amber-50'
                                            : 'bg-slate-50'
                                    }`}
                                >

                                    {/* Hint status icon */}
                                    <div
                                        className={`rounded-lg p-2
                                            ${
                                            isRevealed
                                                ? 'bg-amber-100'
                                                : 'bg-slate-200'
                                        }`}
                                    >

                                        {isRevealed ? (
                                            <UnlockKeyhole
                                                size={19}
                                                className="text-amber-600"
                                            />
                                        ) : (
                                            <LockKeyhole
                                                size={19}
                                                className="text-slate-400"
                                            />
                                        )}

                                    </div>

                                    {/* Hint title */}
                                    <div className="min-w-0 flex-1">

                                        <h3
                                            className="text-sm
                                                       font-semibold
                                                       text-slate-800"
                                        >
                                            Hint {number}
                                        </h3>

                                        <p
                                            className="mt-1 text-xs
                                                       text-slate-500"
                                        >

                                            {isRevealed
                                                ? 'Revealed'
                                                : 'Not revealed'}

                                        </p>

                                    </div>

                                    {/* Expand or reveal button */}
                                    {isRevealed ? (
                                        <button
                                            type="button"
                                            aria-label={
                                                isExpanded
                                                    ? `Collapse hint ${number}`
                                                    : `Expand hint ${number}`
                                            }
                                            aria-expanded={isExpanded}
                                            aria-controls={
                                                `techstore-hint-${number}`
                                            }
                                            onClick={() =>
                                                handleToggleHint(number)
                                            }
                                            className="rounded-lg
                                                       p-2
                                                       text-amber-700
                                                       hover:bg-amber-100"
                                        >

                                            {isExpanded ? (
                                                <ChevronUp size={20} />
                                            ) : (
                                                <ChevronDown size={20} />
                                            )}

                                        </button>
                                    ) : (
                                        <button
                                            type="button"
                                            disabled={!canReveal}
                                            onClick={() =>
                                                handleRequestHint(number)
                                            }
                                            className="inline-flex
                                                       items-center
                                                       justify-center
                                                       gap-2 rounded-lg
                                                       bg-amber-500
                                                       px-3 py-2
                                                       text-xs font-semibold
                                                       text-white
                                                       transition-colors
                                                       hover:bg-amber-600
                                                       disabled:cursor-not-allowed
                                                       disabled:bg-slate-300"
                                        >

                                            {isRequesting ? (
                                                <>
                                                    <Loader2
                                                        size={15}
                                                        className="animate-spin"
                                                    />

                                                    Loading...
                                                </>
                                            ) : (
                                                <>
                                                    <Lightbulb size={15} />

                                                    Reveal Hint
                                                </>
                                            )}

                                        </button>
                                    )}

                                </div>

                                {/* Revealed hint content */}
                                {revealedHint && (
                                    <div
                                        id={`techstore-hint-${number}`}
                                        hidden={!isExpanded}
                                        className="border-t
                                                   border-amber-200
                                                   bg-white p-4"
                                    >

                                        <div
                                            className="flex
                                                       items-start
                                                       gap-3"
                                        >

                                            <Lightbulb
                                                size={19}
                                                className="mt-0.5
                                                           shrink-0
                                                           text-amber-500"
                                            />

                                            <p
                                                className="whitespace-pre-wrap
                                                           break-words
                                                           text-sm
                                                           leading-relaxed
                                                           text-slate-700"
                                            >
                                                {revealedHint.content}
                                            </p>

                                        </div>

                                    </div>
                                )}

                            </article>
                        )
                    })}

                </div>

                {/* API error */}
                {error && (
                    <div
                        role="alert"
                        className="flex items-start gap-3
                                   rounded-lg border
                                   border-red-200
                                   bg-red-50 p-4"
                    >

                        <AlertCircle
                            size={19}
                            className="shrink-0 text-red-600"
                        />

                        <div className="min-w-0">

                            <h4
                                className="text-sm font-semibold
                                           text-red-800"
                            >
                                Unable to Load Hint
                            </h4>

                            <p
                                className="mt-1 break-words
                                           text-xs leading-relaxed
                                           text-red-700"
                            >
                                {error}
                            </p>

                        </div>

                    </div>
                )}

                {/* All hints revealed */}
                {allHintsRevealed && totalHints > 0 && (
                    <div
                        role="status"
                        className="flex items-start gap-3
                                   rounded-lg border
                                   border-green-200
                                   bg-green-50 p-4"
                    >

                        <CheckCircle2
                            size={19}
                            className="shrink-0 text-green-600"
                        />

                        <div>

                            <h4
                                className="text-sm font-semibold
                                           text-green-800"
                            >
                                All Hints Revealed
                            </h4>

                            <p
                                className="mt-1 text-xs
                                           leading-relaxed
                                           text-green-700"
                            >
                                You have revealed all available
                                hints. Review your evidence
                                and continue the investigation.
                            </p>

                        </div>

                    </div>
                )}

                {/* Completed challenge notice */}
                {isCompleted && (
                    <div
                        className="flex items-start gap-3
                                   rounded-lg bg-slate-100 p-4"
                    >

                        <CheckCircle2
                            size={19}
                            className="shrink-0 text-slate-500"
                        />

                        <p
                            className="text-xs leading-relaxed
                                       text-slate-600"
                        >
                            This challenge has been completed.
                            Previously revealed hints remain
                            available for review.
                        </p>

                    </div>
                )}

            </div>

        </section>
    )
}

export default ChallengeHints