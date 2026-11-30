
import {
    BookOpen,
    CheckCircle2,
    FileText,
    Info,
} from 'lucide-react'

import type {
    ChallengeStatus,
    FlagSubmissionResponse,
} from '../netwatch.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ChallengeWriteupProps {
    challengeStatus: ChallengeStatus

    submissionResult: FlagSubmissionResponse | null
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5 text-slate-100'

// ==================================================
// CHALLENGE WRITEUP COMPONENT
// ==================================================

function ChallengeWriteup({
                              challengeStatus,
                              submissionResult,
                          }: ChallengeWriteupProps) {

    // ==============================================
    // WRITEUP VISIBILITY GUARD
    // ==============================================

    if (
        challengeStatus !== 'COMPLETED' ||
        submissionResult?.correct !== true ||
        submissionResult.status !== 'COMPLETED'
    ) {
        return null
    }

    const writeup = submissionResult.writeup

    if (!writeup || writeup.trim() === '') {
        return null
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

                <div className="shrink-0 rounded-xl bg-emerald-500/10 p-3">

                    <BookOpen
                        size={24}
                        aria-hidden="true"
                        className="text-emerald-400"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold text-slate-100">

                        Challenge Writeup

                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">

                        Review the official investigation
                        explanation and learning outcomes.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* COMPLETION NOTICE                  */}
            {/* ================================== */}

            <div className="mt-5 flex items-start gap-3 rounded-lg border border-emerald-500/30 bg-emerald-500/5 p-4">

                <CheckCircle2
                    size={22}
                    aria-hidden="true"
                    className="mt-0.5 shrink-0 text-emerald-400"
                />

                <div className="min-w-0">

                    <h3 className="text-sm font-semibold text-emerald-400">

                        Challenge Successfully Completed

                    </h3>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">

                        Your challenge submission has been
                        verified by the server. The official
                        writeup is now available for review.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* OFFICIAL WRITEUP DOCUMENT           */}
            {/* ================================== */}

            <article className="mt-5 min-w-0 rounded-lg border border-slate-700 bg-slate-950/60">

                {/* DOCUMENT HEADER */}

                <header className="flex items-start gap-3 border-b border-slate-700 p-4 sm:p-5">

                    <div className="shrink-0 rounded-lg bg-sky-500/10 p-2.5">

                        <FileText
                            size={21}
                            aria-hidden="true"
                            className="text-sky-400"
                        />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h3 className="text-sm font-semibold text-slate-200">

                            Official Writeup

                        </h3>

                        <p className="mt-1 text-xs leading-relaxed text-slate-500">

                            Investigation explanation and
                            defensive security recommendations.

                        </p>

                    </div>

                </header>

                {/* DOCUMENT CONTENT */}

                <div className="min-w-0 p-4 sm:p-6">

                    <div className="whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">

                        {writeup}

                    </div>

                </div>

            </article>

            {/* ================================== */}
            {/* LEARNING REMINDER                  */}
            {/* ================================== */}

            <div className="mt-5 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-4">

                <Info
                    size={19}
                    aria-hidden="true"
                    className="mt-0.5 shrink-0 text-sky-400"
                />

                <div className="min-w-0">

                    <h3 className="text-sm font-semibold text-sky-400">

                        Learning Reminder

                    </h3>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">

                        Review how the collected evidence
                        supports the incident classification.
                        Distinguish observed facts from
                        assumptions and apply these analytical
                        principles in future authorized
                        defensive security exercises.

                    </p>

                </div>

            </div>

        </section>
    )
}

export default ChallengeWriteup
