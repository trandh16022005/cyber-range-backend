import {
    ArrowLeft,
    Database,
    GraduationCap,
    ShieldCheck,
    Trophy,
    Clock,
    Layers,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    EduVaultWorkspaceResponse,
    EduVaultSessionResponse,
} from '../eduvault.types'

interface EduVaultHeaderProps {
    workspace: EduVaultWorkspaceResponse
    session: EduVaultSessionResponse
}

export default function EduVaultHeader({
                                           workspace,
                                           session,
                                       }: EduVaultHeaderProps) {

    const statistics = [
        {
            label: 'Database Tables',
            value: workspace.totalTables,
            icon: Database,
        },
        {
            label: 'Academic Records',
            value: workspace.totalRecords,
            icon: Layers,
        },
        {
            label: 'Missions',
            value: `${session.verifiedMissionCount}/${workspace.totalMissions}`,
            icon: ShieldCheck,
        },
        {
            label: 'Total Score',
            value: `${session.score.totalScore}/${session.score.maxScore}`,
            icon: Trophy,
        },
    ]

    const statusLabel = {
        NOT_STARTED: 'Not Started',
        IN_PROGRESS: 'In Progress',
        COMPLETED: 'Completed',
    }[session.stage]

    return (
        <div className="space-y-4">

            <Link
                to="/practice-labs/categories/database-security"
                className="inline-flex items-center gap-2 text-sm
                           font-medium text-slate-600 hover:text-blue-700"
            >
                <ArrowLeft size={17} />
                Quay lại Database Security
            </Link>

            <header className="overflow-hidden rounded-xl
                               border border-slate-200 bg-white shadow-sm">

                <div className="flex flex-wrap items-center
                                justify-between gap-4 p-6">

                    <div className="flex items-center gap-4">

                        <div className="rounded-xl bg-blue-50
                                        p-4 text-blue-700">
                            <GraduationCap size={36} />
                        </div>

                        <div>
                            <p className="text-xs font-semibold
                                          uppercase tracking-widest
                                          text-blue-600">
                                Academic Database Security
                            </p>

                            <h1 className="mt-1 text-2xl
                                           font-bold text-slate-900">
                                {workspace.universityName}
                            </h1>

                            <p className="mt-1 text-sm text-slate-500">
                                {workspace.systemName}
                            </p>
                        </div>

                    </div>

                    <div className="space-y-2 text-right">

                        <span className="inline-flex items-center gap-2
                                         rounded-full bg-emerald-50 px-3
                                         py-1 text-xs font-medium
                                         text-emerald-700">
                            <ShieldCheck size={14} />
                            Virtual Simulation
                        </span>

                        <p className="text-sm font-medium text-slate-600">
                            {statusLabel}
                        </p>

                    </div>

                </div>

                <div className="flex flex-wrap items-center gap-5
                                border-t border-slate-100
                                bg-slate-50 px-6 py-3
                                text-xs text-slate-600">

                    <span className="flex items-center gap-2">
                        <Database size={15} />
                        {workspace.databaseName}
                    </span>

                    <span>{workspace.academicYear}</span>

                    <span>{workspace.currentSemester}</span>

                    <span className="flex items-center gap-2">
                        <Clock size={15} />
                        {workspace.estimatedMinutes} phút
                    </span>

                </div>

            </header>

            <div className="grid grid-cols-2 gap-4 xl:grid-cols-4">

                {statistics.map(item => {

                    const Icon = item.icon

                    return (
                        <div
                            key={item.label}
                            className="rounded-xl border border-slate-200
                                       bg-white p-5 shadow-sm"
                        >
                            <div className="flex items-center
                                            justify-between gap-2">

                                <p className="text-sm text-slate-500">
                                    {item.label}
                                </p>

                                <Icon
                                    size={20}
                                    className="text-blue-600"
                                />

                            </div>

                            <p className="mt-3 text-2xl
                                          font-bold text-slate-900">
                                {item.value}
                            </p>

                        </div>
                    )
                })}

            </div>

        </div>
    )
}
