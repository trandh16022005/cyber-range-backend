import {
    Target,
    CheckCircle2,
    Database,
    ClipboardList,
    ShieldCheck,
} from 'lucide-react'

import type {
    EduVaultMissionResponse,
    EduVaultSessionResponse,
} from '../eduvault.types'

interface MissionBriefingProps {
    mission: EduVaultMissionResponse
    session: EduVaultSessionResponse
}

export default function MissionBriefing({
                                            mission,
                                            session,
                                        }: MissionBriefingProps) {

    const score = session.score.missionScores.find(
        item => item.missionNumber === mission.missionNumber
    )

    const completed = session.verifiedMissions.includes(
        mission.missionNumber
    )

    const progress = score && score.maxScore > 0
        ? Math.min(
            100,
            Math.max(0, score.totalScore / score.maxScore * 100)
        )
        : 0

    return (
        <section className="space-y-5 rounded-xl
                            border border-slate-200 bg-white p-6">

            <div className="flex flex-wrap items-start
                            justify-between gap-4">

                <div className="flex items-start gap-3">

                    <div className="rounded-lg bg-blue-50
                                    p-3 text-blue-700">
                        <Target size={24} />
                    </div>

                    <div>

                        <p className="text-xs font-semibold
                                      uppercase tracking-wider
                                      text-blue-600">
                            Mission {mission.missionNumber}
                        </p>

                        <h2 className="mt-1 text-xl font-bold
                                       text-slate-900">
                            {mission.title}
                        </h2>

                    </div>

                </div>

                {completed && (
                    <span className="inline-flex items-center gap-2
                                     rounded-full bg-emerald-50 px-3
                                     py-1 text-xs font-medium
                                     text-emerald-700">
                        <CheckCircle2 size={15} />
                        Completed
                    </span>
                )}

            </div>

            <p className="text-sm leading-relaxed text-slate-600">
                {mission.description}
            </p>

            {mission.objective && (
                <div className="rounded-lg border border-blue-100
                                bg-blue-50 p-4">

                    <h3 className="text-sm font-semibold text-blue-900">
                        Mission Objective
                    </h3>

                    <p className="mt-2 text-sm leading-relaxed
                                  text-blue-800">
                        {mission.objective}
                    </p>

                </div>
            )}

            {score && (
                <div className="space-y-2">

                    <div className="flex justify-between
                                    text-sm text-slate-600">
                        <span>Mission Progress</span>

                        <span className="font-semibold">
                            {score.totalScore}/{score.maxScore}
                        </span>
                    </div>

                    <div
                        role="progressbar"
                        aria-label="Mission progress"
                        aria-valuemin={0}
                        aria-valuemax={100}
                        aria-valuenow={progress}
                        className="h-2 overflow-hidden rounded-full
                                   bg-slate-100"
                    >
                        <div
                            className="h-full rounded-full
                                       bg-blue-600 transition-all"
                            style={{ width: `${progress}%` }}
                        />
                    </div>

                </div>
            )}

            <div className="grid gap-4 lg:grid-cols-2">

                <div className="rounded-lg border
                                border-slate-200 p-4">

                    <h3 className="flex items-center gap-2
                                   text-sm font-semibold text-slate-800">
                        <ClipboardList size={17} />
                        Investigation Objectives
                    </h3>

                    <ul className="mt-3 space-y-2">

                        {(mission.investigationObjectives ?? [])
                            .map((objective, index) => (
                                <li
                                    key={index}
                                    className="flex gap-2 text-sm
                                               text-slate-600"
                                >
                                    <span className="text-blue-600">
                                        {index + 1}.
                                    </span>
                                    {objective}
                                </li>
                            ))}

                    </ul>

                </div>

                <div className="rounded-lg border
                                border-slate-200 p-4">

                    <h3 className="flex items-center gap-2
                                   text-sm font-semibold text-slate-800">
                        <ShieldCheck size={17} />
                        Validation Objectives
                    </h3>

                    <ul className="mt-3 space-y-2">

                        {(mission.validationObjectives ?? [])
                            .map((objective, index) => (
                                <li
                                    key={index}
                                    className="flex gap-2 text-sm
                                               text-slate-600"
                                >
                                    <span className="text-emerald-600">
                                        {index + 1}.
                                    </span>
                                    {objective}
                                </li>
                            ))}

                    </ul>

                </div>

            </div>

            <div className="border-t border-slate-100 pt-4">

                <h3 className="flex items-center gap-2
                               text-sm font-semibold text-slate-800">
                    <Database size={17} />
                    Related Tables
                </h3>

                <div className="mt-3 flex flex-wrap gap-2">

                    {mission.relatedTables.map(table => (
                        <span
                            key={table}
                            className="rounded-md border border-slate-200
                                       bg-slate-50 px-3 py-1.5
                                       font-mono text-xs text-slate-600"
                        >
                            {table}
                        </span>
                    ))}

                </div>

            </div>

        </section>
    )
}
