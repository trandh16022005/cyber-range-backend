import {
    BookOpen,
    CheckCircle2,
    FileText,
    Info,
} from 'lucide-react'

import type {
    RootQuestSessionResponse,
} from '../rootquest.types'

interface ChallengeWriteupProps {
    session: RootQuestSessionResponse
}

function ChallengeWriteup({
                              session,
                          }: ChallengeWriteupProps) {

    // WRITEUP VISIBILITY GUARD

    if (
        session.stage !== 'COMPLETED' ||
        !session.writeup ||
        session.writeup.trim() === ''
    ) {
        return null
    }

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* PANEL HEADER */}

            <div className="flex items-start gap-3">

                <div className="shrink-0 rounded-xl bg-emerald-500/10 p-3">

                    <BookOpen
                        size={24}
                        className="text-emerald-400"
                        aria-hidden="true"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold">
                        Challenge Writeup
                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">
                        Review the official challenge explanation and learning outcomes.
                    </p>

                </div>

            </div>

            {/* COMPLETION NOTICE */}

            <div className="mt-5 flex items-start gap-3 rounded-lg border border-emerald-500/30 bg-emerald-500/5 p-4">

                <CheckCircle2
                    size={22}
                    className="mt-0.5 shrink-0 text-emerald-400"
                    aria-hidden="true"
                />

                <div className="min-w-0">

                    <h3 className="text-sm font-semibold text-emerald-400">
                        Challenge Successfully Completed
                    </h3>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">
                        Your challenge completion has been verified by the server.
                        The official writeup is available for review.
                    </p>

                </div>

            </div>

            {/* OFFICIAL WRITEUP */}

            <article className="mt-5 min-w-0 rounded-lg border border-slate-700 bg-slate-950/60">

                <header className="flex items-start gap-3 border-b border-slate-700 p-4 sm:p-5">

                    <div className="shrink-0 rounded-lg bg-sky-500/10 p-2.5">

                        <FileText
                            size={21}
                            className="text-sky-400"
                            aria-hidden="true"
                        />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h3 className="text-sm font-semibold text-slate-200">
                            Official Writeup
                        </h3>

                        <p className="mt-1 text-xs leading-relaxed text-slate-500">
                            Challenge explanation and defensive security recommendations.
                        </p>

                    </div>

                </header>

                <div className="min-w-0 p-4 sm:p-6">

                    <div className="whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">
                        {session.writeup}
                    </div>

                </div>

            </article>

            {/* LEARNING REMINDER */}

            <div className="mt-5 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-4">

                <Info
                    size={19}
                    className="mt-0.5 shrink-0 text-sky-400"
                    aria-hidden="true"
                />

                <div className="min-w-0">

                    <h3 className="text-sm font-semibold text-sky-400">
                        Learning Reminder
                    </h3>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">
                        Review the importance of least privilege,
                        authorization policies and access control.
                        RootQuest operates entirely within a simulated
                        application workspace.
                    </p>

                </div>

            </div>

        </section>
    )
}

export default ChallengeWriteup