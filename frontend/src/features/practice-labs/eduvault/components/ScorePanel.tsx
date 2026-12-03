import {
    Trophy,
    CheckCircle2,
    Target,
    ShieldCheck,
} from 'lucide-react'

import type {
    EduVaultSessionResponse,
} from '../eduvault.types'

interface ScorePanelProps {
    session: EduVaultSessionResponse
}

function formatScore(value: number): string {
    return Number(value).toFixed(2)
}

function progressWidth(value: number): string {
    return `${Math.min(100, Math.max(0, value))}%`
}

export default function ScorePanel({
                                       session,
                                   }: ScorePanelProps) {

    const score = session.score

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center gap-3">

                <Trophy className="text-amber-500" />

                <div>
                    <h3 className="font-bold text-slate-900">
                        Assessment Score
                    </h3>

                    <p className="text-xs text-slate-500">
                        Backend-calculated assessment results
                    </p>
                </div>

            </header>

            <div className="rounded-xl border border-blue-100
                            bg-blue-50 p-5">

                <div className="flex flex-wrap items-center
                                justify-between gap-4">

                    <div>

                        <p className="text-sm font-medium text-blue-700">
                            Total Score
                        </p>

                        <div className="mt-2 flex items-baseline gap-2">

                            <span className="text-4xl font-bold
                                             text-blue-700">
                                {formatScore(score.totalScore)}
                            </span>

                            <span className="text-lg text-slate-500">
                                / {formatScore(score.maxScore)}
                            </span>

                        </div>

                    </div>

                    <div className="rounded-xl bg-white p-4">
                        <Trophy size={32} className="text-amber-500" />
                    </div>

                </div>

                <div className="mt-5">

                    <div className="flex justify-between
                                    text-xs text-slate-600">

                        <span>Score Progress</span>

                        <span>{score.progressPercentage}%</span>

                    </div>

                    <div
                        role="progressbar"
                        aria-label="Assessment score progress"
                        aria-valuemin={0}
                        aria-valuemax={100}
                        aria-valuenow={score.progressPercentage}
                        className="mt-2 h-3 overflow-hidden
                                   rounded-full bg-blue-100"
                    >
                        <div
                            className="h-full rounded-full
                                       bg-blue-600 transition-all"
                            style={{
                                width: progressWidth(
                                    score.progressPercentage
                                ),
                            }}
                        />
                    </div>

                </div>

            </div>

            <div className="grid gap-3 sm:grid-cols-2">

                <div className="flex items-center gap-3 rounded-lg
                                border border-slate-200 p-4">

                    <Target className="text-blue-600" />

                    <div>
                        <p className="text-xs text-slate-500">
                            Verified Missions
                        </p>

                        <p className="mt-1 text-xl font-bold">
                            {session.verifiedMissionCount}
                            {' / '}
                            {score.missionScores.length}
                        </p>
                    </div>

                </div>

                <div className="flex items-center gap-3 rounded-lg
                                border border-slate-200 p-4">

                    <ShieldCheck className="text-emerald-600" />

                    <div>
                        <p className="text-xs text-slate-500">
                            Assessment Status
                        </p>

                        <p className="mt-1 font-semibold">
                            {session.completed
                                ? 'Completed'
                                : session.started
                                    ? 'In Progress'
                                    : 'Not Started'
                            }
                        </p>
                    </div>

                </div>

            </div>

            <div className="space-y-4">

                <h4 className="font-semibold text-slate-900">
                    Mission Score Breakdown
                </h4>

                {score.missionScores.map(mission => {

                    const percentage =
                        mission.maxScore > 0
                            ? mission.totalScore / mission.maxScore * 100
                            : 0

                    return (
                        <article
                            key={mission.missionNumber}
                            className="space-y-4 rounded-lg border
                                       border-slate-200 p-4"
                        >

                            <div className="flex flex-wrap items-start
                                            justify-between gap-3">

                                <div>

                                    <p className="text-xs font-medium
                                                  text-blue-600">
                                        Mission {mission.missionNumber}
                                    </p>

                                    <h5 className="mt-1 font-semibold">
                                        {mission.missionTitle}
                                    </h5>

                                </div>

                                <div className="flex items-center gap-2">

                                    {mission.fullScore && (
                                        <CheckCircle2
                                            size={19}
                                            className="text-emerald-600"
                                        />
                                    )}

                                    <span className="font-bold
                                                     text-slate-900">
                                        {formatScore(mission.totalScore)}
                                        {' / '}
                                        {formatScore(mission.maxScore)}
                                    </span>

                                </div>

                            </div>

                            <div className="h-2 overflow-hidden
                                            rounded-full bg-slate-100">

                                <div
                                    className={`h-full rounded-full
                                        ${mission.fullScore
                                        ? 'bg-emerald-500'
                                        : 'bg-blue-600'
                                    }`}
                                    style={{
                                        width: progressWidth(percentage),
                                    }}
                                />

                            </div>

                            <div className="grid grid-cols-2 gap-3
                                            lg:grid-cols-4">

                                {[
                                    {
                                        label: 'Investigation',
                                        value: mission.investigationScore,
                                    },
                                    {
                                        label: 'Remediation',
                                        value: mission.remediationScore,
                                    },
                                    {
                                        label: 'Validation',
                                        value: mission.validationScore,
                                    },
                                    {
                                        label: 'Flag',
                                        value: mission.flagScore,
                                    },
                                ].map(item => (
                                    <div
                                        key={item.label}
                                        className="rounded-lg
                                                   bg-slate-50 p-3"
                                    >
                                        <p className="text-xs text-slate-500">
                                            {item.label}
                                        </p>

                                        <p className="mt-2 text-lg font-bold">
                                            {formatScore(item.value)}
                                        </p>
                                    </div>
                                ))}

                            </div>

                        </article>
                    )
                })}

            </div>

            {score.fullScore && (
                <div className="flex items-center gap-3 rounded-lg
                                border border-emerald-200
                                bg-emerald-50 p-4
                                text-sm text-emerald-700">

                    <CheckCircle2 size={22} />

                    Maximum assessment score achieved.

                </div>
            )}

        </section>
    )
}
