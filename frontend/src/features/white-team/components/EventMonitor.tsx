import { useEffect, useMemo, useState } from 'react'
import { Activity, RefreshCw } from 'lucide-react'

import api from '../../../services/api'

import type {
    ApiResponse,
} from '../../exercises/exercise.types'

import {
    getWhiteTeamError,
} from '../useWhiteTeamSession'

interface ExerciseEvent {
    id: number
    exerciseId: number
    assetId: number | null
    assetName: string | null
    serviceId: number | null
    serviceName: string | null
    eventType: string
    severity: string | null
    eventTimestamp: string
    source: string | null
    data: unknown
    createdAt: string
}

interface Props {
    exerciseId: number
    startedAt: string | null
    finishedAt: string | null
}

const PAGE_SIZE = 10

function severityClass(severity: string | null) {
    switch (severity?.toUpperCase()) {
        case 'CRITICAL':
        case 'HIGH':
            return 'bg-red-950 text-red-300'
        case 'MEDIUM':
        case 'WARNING':
            return 'bg-amber-950 text-amber-300'
        case 'LOW':
        case 'INFO':
            return 'bg-blue-950 text-blue-300'
        default:
            return 'bg-slate-700 text-slate-200'
    }
}

function formatDate(value: string) {
    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? '-'
        : date.toLocaleString('vi-VN')
}

export default function EventMonitor({
    exerciseId,
    startedAt,
    finishedAt,
}: Props) {
    const [events, setEvents] = useState<ExerciseEvent[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [version, setVersion] = useState(0)
    const [updatedAt, setUpdatedAt] = useState<number | null>(null)

    const [query, setQuery] = useState('')
    const [severity, setSeverity] = useState('ALL')
    const [matchOnly, setMatchOnly] = useState(true)
    const [page, setPage] = useState(0)

    useEffect(() => {
        const controller = new AbortController()

        let active = true
        let timer: ReturnType<typeof setTimeout> | undefined

        async function load() {
            if (!active) return

            setLoading(true)

            try {
                const response = await api.get<
                    ApiResponse<ExerciseEvent[]>
                >('/events', {
                    params: { exerciseId },
                    signal: controller.signal,
                })

                if (!active) return

                setEvents(response.data.data)
                setUpdatedAt(Date.now())
                setError(null)
            } catch (cause) {
                if (active) {
                    setError(getWhiteTeamError(cause))
                }
            } finally {
                if (active) {
                    setLoading(false)

                    timer = setTimeout(() => {
                        void load()
                    }, 10000)
                }
            }
        }

        void load()

        return () => {
            active = false
            controller.abort()

            if (timer !== undefined) {
                clearTimeout(timer)
            }
        }
    }, [exerciseId, version])

    const filteredEvents = useMemo(() => {
        const keyword = query.trim().toLowerCase()

        const start = startedAt
            ? Date.parse(startedAt)
            : null

        const end = finishedAt
            ? Date.parse(finishedAt)
            : null

        return events.filter(event => {
            if (event.exerciseId !== exerciseId) {
                return false
            }

            if (matchOnly) {
                const timestamp = Date.parse(event.eventTimestamp)

                if (
                    start === null ||
                    !Number.isFinite(start) ||
                    !Number.isFinite(timestamp) ||
                    timestamp < start
                ) {
                    return false
                }

                if (end !== null && timestamp > end) {
                    return false
                }
            }

            if (
                severity !== 'ALL' &&
                event.severity?.toUpperCase() !== severity
            ) {
                return false
            }

            const searchable = [
                event.id,
                event.eventType,
                event.source,
                event.assetName,
                event.serviceName,
            ].join(' ').toLowerCase()

            return !keyword || searchable.includes(keyword)
        }).sort((a, b) =>
            Date.parse(b.eventTimestamp) -
            Date.parse(a.eventTimestamp),
        )
    }, [
        events,
        exerciseId,
        startedAt,
        finishedAt,
        matchOnly,
        severity,
        query,
    ])

    const totalPages = Math.max(
        1,
        Math.ceil(filteredEvents.length / PAGE_SIZE),
    )

    const currentPage = Math.min(page, totalPages - 1)

    const visibleEvents = filteredEvents.slice(
        currentPage * PAGE_SIZE,
        (currentPage + 1) * PAGE_SIZE,
    )

    return (
        <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2">
                    <Activity className="h-5 w-5 text-cyan-400" />

                    <span className="text-sm font-medium">
                        {filteredEvents.length} matching events
                    </span>
                </div>

                <button
                    type="button"
                    disabled={loading}
                    onClick={() => setVersion(value => value + 1)}
                    className="rounded-lg border border-slate-600 p-2 disabled:opacity-40"
                    aria-label="Refresh events"
                >
                    <RefreshCw className="h-4 w-4" />
                </button>
            </div>

            <div className="grid gap-3 md:grid-cols-2">
                <input
                    value={query}
                    placeholder="Search event type, source or ID"
                    className="rounded-lg border border-slate-600 bg-slate-950 px-3 py-2 text-sm"
                    onChange={event => {
                        setQuery(event.target.value)
                        setPage(0)
                    }}
                />

                <select
                    value={severity}
                    aria-label="Filter severity"
                    className="rounded-lg border border-slate-600 bg-slate-950 px-3 py-2 text-sm"
                    onChange={event => {
                        setSeverity(event.target.value)
                        setPage(0)
                    }}
                >
                    {[
                        'ALL',
                        'CRITICAL',
                        'HIGH',
                        'MEDIUM',
                        'WARNING',
                        'LOW',
                        'INFO',
                    ].map(value => (
                        <option key={value} value={value}>
                            {value}
                        </option>
                    ))}
                </select>
            </div>

            <label className="flex items-center gap-2 text-sm text-slate-300">
                <input
                    type="checkbox"
                    checked={matchOnly}
                    onChange={event => {
                        setMatchOnly(event.target.checked)
                        setPage(0)
                    }}
                />

                Show events within match time window
            </label>

            {error && (
                <p role="alert" className="rounded-lg bg-red-950 p-3 text-sm text-red-300">
                    Event refresh failed: {error}
                    {events.length > 0 && ' Showing previously loaded data.'}
                </p>
            )}

            {matchOnly && (
                <p className="text-xs text-slate-400">
                    Time-window filtering is for display only.
                    It does not establish scoring eligibility.
                </p>
            )}

            <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                    <thead className="text-xs uppercase text-slate-400">
                        <tr>
                            <th className="p-3">ID</th>
                            <th className="p-3">Event</th>
                            <th className="p-3">Severity</th>
                            <th className="p-3">Source</th>
                            <th className="p-3">Timestamp</th>
                        </tr>
                    </thead>

                    <tbody>
                        {visibleEvents.map(event => (
                            <tr
                                key={event.id}
                                className="border-t border-slate-700"
                            >
                                <td className="p-3">
                                    #{event.id}
                                </td>

                                <td className="p-3">
                                    <p className="font-medium">
                                        {event.eventType}
                                    </p>

                                    <p className="text-xs text-slate-400">
                                        {event.assetName ?? '-'}
                                    </p>
                                </td>

                                <td className="p-3">
                                    <span className={`rounded px-2 py-1 text-xs ${severityClass(event.severity)}`}>
                                        {event.severity ?? 'UNKNOWN'}
                                    </span>
                                </td>

                                <td className="p-3">
                                    {event.source ?? '-'}
                                </td>

                                <td className="whitespace-nowrap p-3 text-xs">
                                    {formatDate(event.eventTimestamp)}
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            {visibleEvents.length === 0 && !error && (
                <div className="rounded-lg border border-dashed border-slate-700 p-8 text-center text-sm text-slate-400">
                    {loading
                        ? 'Loading events...'
                        : !startedAt && matchOnly
                            ? 'Match has not started.'
                            : 'No matching events recorded.'}
                </div>
            )}

            <div className="flex flex-wrap items-center justify-between gap-3">
                <p className="text-xs text-slate-400">
                    Page {currentPage + 1} / {totalPages}
                </p>

                <div className="flex gap-2">
                    <button
                        type="button"
                        disabled={currentPage === 0}
                        onClick={() =>
                            setPage(Math.max(0, currentPage - 1))
                        }
                        className="rounded border border-slate-600 px-3 py-1 text-sm disabled:opacity-40"
                    >
                        Previous
                    </button>

                    <button
                        type="button"
                        disabled={currentPage >= totalPages - 1}
                        onClick={() =>
                            setPage(currentPage + 1)
                        }
                        className="rounded border border-slate-600 px-3 py-1 text-sm disabled:opacity-40"
                    >
                        Next
                    </button>
                </div>
            </div>

            <p className="text-xs text-slate-500">
                Polling: 10 seconds
                {updatedAt !== null &&
                    ` / Last sync: ${new Date(updatedAt).toLocaleTimeString()}`}
            </p>
        </div>
    )
}