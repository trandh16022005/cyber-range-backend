import { useState } from 'react'

import {
    BookOpen,
    LockKeyhole,
    UnlockKeyhole,
    ChevronDown,
    ChevronUp,
    GraduationCap,
    CheckCircle2,
    ShieldCheck,
    FileText,
    Info,
} from 'lucide-react'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ChallengeWriteupProps {
    isCompleted: boolean
    writeup: string | null
}

// ==================================================
// CHALLENGE WRITE-UP
// ==================================================

function ChallengeWriteup({
                              isCompleted,
                              writeup,
                          }: ChallengeWriteupProps) {

    const [isExpanded, setIsExpanded] =
        useState(true)

    const isUnlocked =
        isCompleted &&
        Boolean(writeup?.trim())

    // ==================================================
    // TOGGLE WRITE-UP
    // ==================================================

    function handleToggleWriteup() {

        if (!isUnlocked) {
            return
        }

        setIsExpanded(previous => !previous)
    }

    return (
        <section
            className="overflow-hidden rounded-xl
                       border border-slate-200 bg-white"
        >

            {/* Write-up header */}
            <header
                className="border-b border-slate-200
                           bg-slate-50 p-5"
            >

                <div className="flex items-start gap-3">

                    <div
                        className="rounded-xl
                                   bg-blue-100 p-3"
                    >

                        <BookOpen
                            size={25}
                            className="text-blue-600"
                        />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h2
                            className="text-lg font-bold
                                       text-slate-800"
                        >
                            Challenge Write-up
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Review the investigation process,
                            understand the root cause and learn
                            how to prevent similar security
                            issues.
                        </p>

                    </div>

                </div>

                {/* Write-up status */}
                <div
                    className="mt-4 flex items-center
                               justify-between gap-3"
                >

                    <span className="text-xs text-slate-500">
                        Learning Material
                    </span>

                    <span
                        className={`inline-flex items-center
                            gap-2 rounded-full px-3 py-1
                            text-xs font-medium
                            ${
                            isUnlocked
                                ? 'bg-green-100 text-green-700'
                                : 'bg-slate-200 text-slate-600'
                        }`}
                    >

                        {isUnlocked ? (
                            <>
                                <UnlockKeyhole size={14} />

                                Unlocked
                            </>
                        ) : (
                            <>
                                <LockKeyhole size={14} />

                                {isCompleted
                                    ? 'Unavailable'
                                    : 'Locked'}
                            </>
                        )}

                    </span>

                </div>

            </header>

            <div className="space-y-5 p-5">

                {/* Locked write-up */}
                {!isCompleted && (
                    <section
                        className="rounded-xl border
                                   border-dashed border-slate-300
                                   bg-slate-50 p-8 text-center"
                    >

                        <div
                            className="mx-auto flex h-16 w-16
                                       items-center justify-center
                                       rounded-full bg-slate-200"
                        >

                            <LockKeyhole
                                size={30}
                                className="text-slate-500"
                            />

                        </div>

                        <h3
                            className="mt-4 text-lg
                                       font-semibold
                                       text-slate-700"
                        >
                            Write-up Locked
                        </h3>

                        <p
                            className="mx-auto mt-3 max-w-md
                                       text-sm leading-relaxed
                                       text-slate-500"
                        >
                            Complete the TechStore challenge
                            by successfully submitting the flag
                            to unlock the official solution
                            and learning material.
                        </p>

                        {/* Unlock requirements */}
                        <div
                            className="mx-auto mt-6 max-w-sm
                                       space-y-3 text-left"
                        >

                            <div
                                className="flex items-center
                                           gap-3 rounded-lg
                                           border border-slate-200
                                           bg-white p-3"
                            >

                                <ShieldCheck
                                    size={19}
                                    className="shrink-0
                                               text-slate-400"
                                />

                                <span
                                    className="text-sm
                                               text-slate-600"
                                >
                                    Verify your investigation
                                </span>

                            </div>

                            <div
                                className="flex items-center
                                           gap-3 rounded-lg
                                           border border-slate-200
                                           bg-white p-3"
                            >

                                <CheckCircle2
                                    size={19}
                                    className="shrink-0
                                               text-slate-400"
                                />

                                <span
                                    className="text-sm
                                               text-slate-600"
                                >
                                    Submit the correct flag
                                </span>

                            </div>

                            <div
                                className="flex items-center
                                           gap-3 rounded-lg
                                           border border-slate-200
                                           bg-white p-3"
                            >

                                <BookOpen
                                    size={19}
                                    className="shrink-0
                                               text-slate-400"
                                />

                                <span
                                    className="text-sm
                                               text-slate-600"
                                >
                                    Unlock the official write-up
                                </span>

                            </div>

                        </div>

                    </section>
                )}

                {/* Completed but write-up unavailable */}
                {isCompleted && !isUnlocked && (
                    <div
                        role="status"
                        className="flex items-start gap-3
                                   rounded-xl border
                                   border-amber-200
                                   bg-amber-50 p-4"
                    >

                        <Info
                            size={20}
                            className="shrink-0 text-amber-600"
                        />

                        <div className="min-w-0">

                            <h3
                                className="font-semibold
                                           text-amber-800"
                            >
                                Write-up Unavailable
                            </h3>

                            <p
                                className="mt-2 text-sm
                                           leading-relaxed
                                           text-amber-700"
                            >
                                The challenge has been completed,
                                but no write-up content was
                                returned by the server.
                            </p>

                        </div>

                    </div>
                )}

                {/* Unlocked write-up */}
                {isUnlocked && (
                    <>

                        {/* Completion notice */}
                        <div
                            role="status"
                            className="flex items-start gap-3
                                       rounded-xl border
                                       border-green-200
                                       bg-green-50 p-4"
                        >

                            <div
                                className="rounded-lg
                                           bg-green-100 p-2"
                            >

                                <GraduationCap
                                    size={24}
                                    className="text-green-700"
                                />

                            </div>

                            <div className="min-w-0">

                                <h3
                                    className="font-semibold
                                               text-green-800"
                                >
                                    Learning Material Unlocked
                                </h3>

                                <p
                                    className="mt-2 text-sm
                                               leading-relaxed
                                               text-green-700"
                                >
                                    You have successfully completed
                                    the challenge. Review the official
                                    write-up to consolidate your
                                    understanding of the incident.
                                </p>

                            </div>

                        </div>

                        {/* Write-up document */}
                        <article
                            className="overflow-hidden rounded-xl
                                       border border-slate-200"
                        >

                            {/* Document header */}
                            <button
                                type="button"
                                aria-expanded={isExpanded}
                                aria-controls="techstore-writeup-content"
                                onClick={handleToggleWriteup}
                                className="flex w-full items-center
                                           gap-3 bg-slate-50 p-4
                                           text-left transition-colors
                                           hover:bg-slate-100"
                            >

                                <div
                                    className="rounded-lg
                                               bg-blue-100 p-2"
                                >

                                    <FileText
                                        size={21}
                                        className="text-blue-600"
                                    />

                                </div>

                                <div className="min-w-0 flex-1">

                                    <h3
                                        className="font-semibold
                                                   text-slate-800"
                                    >
                                        Official Challenge Write-up
                                    </h3>

                                    <p
                                        className="mt-1 text-xs
                                                   text-slate-500"
                                    >
                                        TechStore Security Investigation
                                    </p>

                                </div>

                                {isExpanded ? (
                                    <ChevronUp
                                        size={20}
                                        className="shrink-0
                                                   text-slate-500"
                                    />
                                ) : (
                                    <ChevronDown
                                        size={20}
                                        className="shrink-0
                                                   text-slate-500"
                                    />
                                )}

                            </button>

                            {/* Document content */}
                            <div
                                id="techstore-writeup-content"
                                hidden={!isExpanded}
                                className="border-t
                                           border-slate-200
                                           bg-white p-5
                                           sm:p-6"
                            >

                                <div
                                    className="whitespace-pre-wrap
                                               break-words
                                               text-sm
                                               leading-7
                                               text-slate-700"
                                >
                                    {writeup}
                                </div>

                            </div>

                        </article>

                        {/* Learning reminder */}
                        <div
                            className="flex items-start gap-3
                                       rounded-xl border
                                       border-blue-100
                                       bg-blue-50 p-4"
                        >

                            <Info
                                size={19}
                                className="mt-0.5 shrink-0
                                           text-blue-600"
                            />

                            <div className="min-w-0">

                                <h3
                                    className="text-sm font-semibold
                                               text-blue-800"
                                >
                                    Continue Learning
                                </h3>

                                <p
                                    className="mt-2 text-xs
                                               leading-relaxed
                                               text-blue-700"
                                >
                                    Focus on understanding why
                                    the security issue occurred,
                                    how the evidence supports
                                    your conclusion and which
                                    defensive measures can
                                    prevent similar incidents.
                                </p>

                            </div>

                        </div>

                    </>
                )}

            </div>

        </section>
    )
}

export default ChallengeWriteup