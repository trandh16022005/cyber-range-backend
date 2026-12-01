
import {
    ArrowLeft,
    Terminal,
    RotateCcw,
    GraduationCap,
    Clock,
    Trophy,
    Activity,
} from 'lucide-react'

import type {
    PracticeLabDetail,
} from '../../practice.types'

import type {
    RootQuestResponse,
    RootQuestSessionResponse,
} from '../rootquest.types'

interface RootQuestHeaderProps {
    challenge: RootQuestResponse
    lab: PracticeLabDetail
    session: RootQuestSessionResponse
    resetDisabled: boolean
    onBack: () => void
    onReset: () => void
}

const statusLabels = {
    NOT_STARTED: 'Not Started',
    IN_PROGRESS: 'In Progress',
    ROOT_ACCESS: 'Virtual Workspace Unlocked',
    FLAG_DISCOVERED: 'Flag Discovered',
    COMPLETED: 'Completed',
} as const

const cardClassName =
    'min-w-0 rounded-lg border border-slate-700 ' +
    'bg-slate-950/60 p-4'

function RootQuestHeader({
                             challenge,
                             lab,
                             session,
                             resetDisabled,
                             onBack,
                             onReset,
                         }: RootQuestHeaderProps) {

    const completed = session.stage === 'COMPLETED'

    const canReset =
        !resetDisabled &&
        session.attemptId !== null

    return (
        <header className="rounded-xl border border-slate-700 bg-slate-900 p-5">

            <div className="flex flex-wrap items-center justify-between gap-3">

                <button
                    type="button"
                    onClick={onBack}
                    className="inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm text-slate-400 hover:bg-slate-800 hover:text-white"
                >
                    <ArrowLeft size={17} />
                    Back to Linux Security
                </button>

                <button
                    type="button"
                    disabled={!canReset}
                    onClick={onReset}
                    className="inline-flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm text-slate-300 hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-40"
                >
                    <RotateCcw size={16} />
                    Reset Challenge
                </button>

            </div>

            <div className="mt-5 flex items-start gap-4">

                <div className="rounded-xl bg-emerald-500/10 p-3">
                    <Terminal
                        size={28}
                        className="text-emerald-400"
                    />
                </div>

                <div className="min-w-0">

                    <h1 className="break-words text-xl font-bold text-slate-100 sm:text-2xl">
                        {challenge.challengeName}
                    </h1>

                    <p className="mt-2 text-sm text-slate-400">
                        {lab.categoryName} · {lab.labType}
                    </p>

                </div>

            </div>

            <dl className="mt-5 grid gap-3 border-t border-slate-700 pt-5 sm:grid-cols-2 xl:grid-cols-4">

                <div className={cardClassName}>

                    <dt className="flex items-center gap-2 text-xs text-slate-400">
                        <GraduationCap size={18} />
                        Difficulty
                    </dt>

                    <dd className="mt-3 font-semibold text-emerald-400">
                        {lab.difficulty}
                    </dd>

                </div>

                <div className={cardClassName}>

                    <dt className="flex items-center gap-2 text-xs text-slate-400">
                        <Clock size={18} />
                        Estimated Duration
                    </dt>

                    <dd className="mt-3 font-semibold text-slate-100">
                        {lab.estimatedMinutes} minutes
                    </dd>

                </div>

                <div className={cardClassName}>

                    <dt className="flex items-center gap-2 text-xs text-slate-400">
                        <Trophy size={18} />
                        Challenge Score
                    </dt>

                    <dd
                        aria-live="polite"
                        className={`mt-3 text-xl font-bold tabular-nums ${
                            completed
                                ? 'text-emerald-400'
                                : 'text-slate-100'
                        }`}
                    >
                        {session.score} / {session.maxScore}
                    </dd>

                </div>

                <div className={cardClassName}>

                    <dt className="flex items-center gap-2 text-xs text-slate-400">
                        <Activity size={18} />
                        Challenge Status
                    </dt>

                    <dd
                        aria-live="polite"
                        className={`mt-3 text-sm font-semibold ${
                            completed
                                ? 'text-emerald-400'
                                : 'text-sky-400'
                        }`}
                    >
                        {statusLabels[session.stage]}
                    </dd>

                </div>

            </dl>

        </header>
    )
}

export default RootQuestHeader
