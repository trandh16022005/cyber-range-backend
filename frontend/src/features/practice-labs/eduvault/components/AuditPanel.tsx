import { useState } from 'react'

import {
    History,
    Search,
    ArrowRight,
    ClipboardList,
} from 'lucide-react'

import type {
    EduVaultSessionResponse,
    EduVaultMissionResponse,
} from '../eduvault.types'

interface AuditPanelProps {
    session: EduVaultSessionResponse
    missions: EduVaultMissionResponse[]
}

export default function AuditPanel({
                                       session,
                                       missions,
                                   }: AuditPanelProps) {

    const [missionFilter, setMissionFilter] = useState('all')
    const [search, setSearch] = useState('')

    const normalizedSearch = search.trim().toLowerCase()

    const entries = [...session.remediationAudit]
        .filter(entry => {

            const matchesMission =
                missionFilter === 'all' ||
                entry.missionNumber === Number(missionFilter)

            const matchesSearch = [
                entry.actionCode,
                entry.operation,
                entry.previousStatus,
                entry.newStatus,
            ].some(value =>
                value.toLowerCase().includes(normalizedSearch)
            )

            return matchesMission && matchesSearch
        })
        .sort((first, second) =>
            new Date(second.occurredAt).getTime() -
            new Date(first.occurredAt).getTime()
        )

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center gap-3">

                <History className="text-blue-600" />

                <div>
                    <h3 className="font-bold text-slate-900">
                        Remediation Audit Log
                    </h3>

                    <p className="text-xs text-slate-500">
                        {session.remediationAudit.length}
                        {' '}recorded remediation operations
                    </p>
                </div>

            </header>

            <div className="grid gap-3 md:grid-cols-2">

                <label className="block text-sm font-medium">

                    Filter by Mission

                    <select
                        value={missionFilter}
                        onChange={event =>
                            setMissionFilter(event.target.value)
                        }
                        className="mt-2 w-full rounded-lg border
                                   border-slate-200 bg-white p-3
                                   text-sm"
                    >

                        <option value="all">All Missions</option>

                        {missions.map(mission => (
                            <option
                                key={mission.missionNumber}
                                value={mission.missionNumber}
                            >
                                Mission {mission.missionNumber}
                                {' – '}
                                {mission.title}
                            </option>
                        ))}

                    </select>

                </label>

                <label className="block text-sm font-medium">

                    Search Audit Log

                    <div className="relative mt-2">

                        <Search
                            size={17}
                            className="absolute left-3 top-3.5
                                       text-slate-400"
                        />

                        <input
                            type="search"
                            value={search}
                            maxLength={200}
                            onChange={event =>
                                setSearch(event.target.value)
                            }
                            placeholder="Action code, operation, status..."
                            className="w-full rounded-lg border
                                       border-slate-200 bg-white
                                       py-3 pl-10 pr-3 text-sm"
                        />

                    </div>

                </label>

            </div>

            <div className="flex justify-between text-xs text-slate-500">

                <span>
                    Showing {entries.length} of
                    {' '}
                    {session.remediationAudit.length} entries
                </span>

                <span>Newest first</span>

            </div>

            {entries.length === 0 ? (
                <div className="flex flex-col items-center gap-3
                                rounded-lg border border-dashed
                                border-slate-200 bg-slate-50
                                p-10 text-center">

                    <ClipboardList
                        size={34}
                        className="text-slate-400"
                    />

                    <p className="font-medium text-slate-700">
                        No audit entries found
                    </p>

                    <p className="text-sm text-slate-500">
                        Remediation operations will appear here.
                    </p>

                </div>
            ) : (
                <div className="space-y-3">

                    {entries.map(entry => (
                        <article
                            key={entry.auditId}
                            className="space-y-3 rounded-lg border
                                       border-slate-200 p-4"
                        >

                            <div className="flex flex-wrap items-center
                                            justify-between gap-2">

                                <span className="rounded-md bg-blue-50
                                                 px-2 py-1 font-mono
                                                 text-xs text-blue-700">
                                    {entry.actionCode}
                                </span>

                                <time
                                    dateTime={entry.occurredAt}
                                    className="text-xs text-slate-500"
                                >
                                    {new Date(
                                        entry.occurredAt
                                    ).toLocaleString()}
                                </time>

                            </div>

                            <div>

                                <h4 className="font-semibold
                                               text-slate-800">
                                    {entry.operation}
                                </h4>

                                <p className="mt-1 text-xs text-slate-500">
                                    Mission {entry.missionNumber}
                                </p>

                            </div>

                            <div className="flex flex-wrap items-center
                                            gap-3 rounded-lg
                                            bg-slate-50 p-3">

                                <span className="rounded-md border
                                                 border-slate-200
                                                 bg-white px-2 py-1
                                                 text-xs text-slate-600">
                                    {entry.previousStatus}
                                </span>

                                <ArrowRight
                                    size={16}
                                    className="text-slate-400"
                                />

                                <span className="rounded-md border
                                                 border-blue-100
                                                 bg-blue-50 px-2 py-1
                                                 text-xs text-blue-700">
                                    {entry.newStatus}
                                </span>

                            </div>

                        </article>
                    ))}

                </div>
            )}

        </section>
    )
}
