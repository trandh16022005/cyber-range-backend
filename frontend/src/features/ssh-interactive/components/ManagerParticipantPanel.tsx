import { useEffect, useState } from 'react'

import ManagerRedGradingPanel from './ManagerRedGradingPanel'
import { useManagerAssessment } from './ManagerAssessmentContext'
import ManagerBlueResultPanel from './ManagerBlueResultPanel'
import ManagerResultControlPanel from './ManagerResultControlPanel'

import {
    Users,
    Search,
    RefreshCw,
    FileText,
    ChevronLeft,
    ChevronRight,
} from 'lucide-react'

import type {
    SshSession,
    SshManagerParticipant,
    SshParticipantRole,
    SshRedReview,
    SshInvestigation,
} from '../sshInteractive.types'

import {
    getSshManagerParticipants,
    getSshManagerRedReports,
    getSshManagerBlueInvestigations,
} from '../sshInteractiveService'

interface Props {
    session: SshSession
}

type RoleFilter = 'ALL' | SshParticipantRole

const PAGE_SIZE = 50

const roleStyle: Record<SshParticipantRole, string> = {
    RED: 'bg-red-50 text-red-700 border-red-200',
    BLUE: 'bg-blue-50 text-blue-700 border-blue-200',
    WHITE: 'bg-slate-100 text-slate-700 border-slate-200',
}

const formatDate = (value: string | null): string =>
    value ? new Date(value).toLocaleString() : '—'

interface ReportState {
    requestKey: string
    red: SshRedReview[]
    blue: SshInvestigation[]
    error: string | null
}

interface ParticipantState {
    requestKey: string
    items: SshManagerParticipant[]
    error: string | null
}

export default function ManagerParticipantPanel({
    session,
}: Props) {
    const {
        sessionId,
        exerciseId,
        revision,
        status,
        accessRole,
        simulated,
    } = session

    const allowed =
        accessRole === 'MANAGER' &&
        simulated &&
        status !== 'CANCELLED'

    const finished = status === 'FINISHED'
    const assessment = useManagerAssessment()

    const [participantState, setParticipantState] =
        useState<ParticipantState | null>(null)

    const [search, setSearch] = useState('')
    const [roleFilter, setRoleFilter] =
        useState<RoleFilter>('ALL')

    const [selectedActorId, setSelectedActorId] =
        useState<number | null>(null)

    const [page, setPage] = useState(0)
    const [refreshVersion, setRefreshVersion] = useState(0)
    const [reportRefresh, setReportRefresh] = useState(0)

    const [reportState, setReportState] =
        useState<ReportState | null>(null)

    const participantRequestKey =
        `${sessionId}:${exerciseId}:${revision}:${status}:${refreshVersion}`

    const participantReady =
        allowed &&
        participantState?.requestKey === participantRequestKey

    const participants = participantReady
        ? participantState.items
        : []

    const participantError = participantReady
        ? participantState.error
        : null

    const loadingParticipants = allowed && !participantReady

    // ==========================================
    // LOAD CURRENT EXERCISE MEMBERSHIP
    // ==========================================

    useEffect(() => {
        if (!allowed) {
            return
        }

        const controller = new AbortController()

        getSshManagerParticipants(
            sessionId,
            controller.signal,
        )
            .then(items => {
                if (controller.signal.aborted) {
                    return
                }

                const valid = items.every(item =>
                    item.sessionId === sessionId &&
                    item.exerciseId === exerciseId &&
                    item.simulated &&
                    Number.isSafeInteger(item.actorId) &&
                    item.actorId > 0 &&
                    ['RED', 'BLUE', 'WHITE'].includes(
                        item.participantRole,
                    ),
                )

                const uniqueActors =
                    new Set(items.map(item => item.actorId))

                if (!valid || uniqueActors.size !== items.length) {
                    throw new Error('Participant scope mismatch')
                }

                setParticipantState({
                    requestKey: participantRequestKey,
                    items,
                    error: null,
                })
            })
            .catch(() => {
                if (!controller.signal.aborted) {
                    setParticipantState({
                        requestKey: participantRequestKey,
                        items: [],
                        error: 'Unable to load participants.',
                    })
                }
            })

        return () => controller.abort()
    }, [
        allowed,
        sessionId,
        exerciseId,
        participantRequestKey,
    ])

    const selected = participants.find(
        item => item.actorId === selectedActorId,
    )

    const selectedRole = selected?.participantRole

    const canReadReports =
        allowed &&
        finished &&
        participantReady &&
        !participantError &&
        selectedActorId !== null &&
        (selectedRole === 'RED' || selectedRole === 'BLUE')

    const reportRequestKey =
        `${participantRequestKey}:${selectedActorId}:${selectedRole}:${page}:${reportRefresh}:${assessment.operationVersion}`

    const reportReady =
        canReadReports &&
        reportState?.requestKey === reportRequestKey

    const loadingReports = canReadReports && !reportReady

    const redReports = reportReady
        ? reportState.red
        : []

    const blueReports = reportReady
        ? reportState.blue
        : []

    const reportError = reportReady
        ? reportState.error
        : null

    // ==========================================
    // LOAD SELECTED PARTICIPANT REPORTS
    // ==========================================

    useEffect(() => {
        if (!canReadReports || selectedActorId === null) {
            return
        }

        const controller = new AbortController()
        const actorId = selectedActorId

        async function loadReports() {
            try {
                let red: SshRedReview[] = []
                let blue: SshInvestigation[] = []

                if (selectedRole === 'RED') {
                    red = await getSshManagerRedReports(
                        sessionId,
                        actorId,
                        controller.signal,
                    )

                    if (!red.every(item =>
                        item.sessionId === sessionId &&
                        item.actorId === actorId &&
                        (
                            item.status === 'SUBMITTED' ||
                            item.status === 'REVIEWED'
                        ),
                    )) {
                        throw new Error('RED report scope mismatch')
                    }
                }

                if (selectedRole === 'BLUE') {
                    blue = await getSshManagerBlueInvestigations(
                        sessionId,
                        actorId,
                        page,
                        PAGE_SIZE,
                        controller.signal,
                    )

                    if (!blue.every(item =>
                        item.sessionId === sessionId &&
                        item.actorId === actorId &&
                        item.simulated,
                    )) {
                        throw new Error('BLUE report scope mismatch')
                    }
                }

                if (!controller.signal.aborted) {
                    setReportState({
                        requestKey: reportRequestKey,
                        red,
                        blue,
                        error: null,
                    })
                }
            } catch {
                if (!controller.signal.aborted) {
                    setReportState({
                        requestKey: reportRequestKey,
                        red: [],
                        blue: [],
                        error: 'Unable to load participant reports.',
                    })
                }
            }
        }

        void loadReports()

        return () => controller.abort()
    }, [
        canReadReports,
        sessionId,
        selectedActorId,
        selectedRole,
        page,
        reportRequestKey,
    ])

    // ==========================================
    // FILTER & SUMMARY
    // ==========================================

    const keyword = search.trim().toLowerCase()

    const filtered = participants.filter(item => {
        const matchesRole =
            roleFilter === 'ALL' ||
            item.participantRole === roleFilter

        const searchable = [
            item.username,
            item.fullName ?? '',
            item.teamName ?? '',
            String(item.actorId),
        ].join(' ').toLowerCase()

        return matchesRole && searchable.includes(keyword)
    })

    const roles: SshParticipantRole[] = [
        'RED',
        'BLUE',
        'WHITE',
    ]

    const filters: RoleFilter[] = [
        'ALL',
        ...roles,
    ]

    if (!allowed) {
        return null
    }

    return (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h3 className="flex items-center gap-2 font-semibold text-slate-900">
                        <Users className="h-5 w-5" />
                        Participant &amp; Report Management
                    </h3>

                    <p className="mt-1 text-sm text-slate-500">
                        Current exercise membership
                    </p>
                </div>

                <button
                    type="button"
                    disabled={loadingParticipants || assessment.busy}
                    onClick={() => {
                        setSelectedActorId(null)
                        setPage(0)
                        setRefreshVersion(value => value + 1)
                    }}
                    className="flex items-center gap-2 rounded-lg border px-3 py-2 text-sm disabled:opacity-50"
                >
                    <RefreshCw className="h-4 w-4" />
                    Refresh
                </button>
            </div>

            <p className="rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
                Membership reflects the current exercise roster,
                not a historical session snapshot.
            </p>

            <div className="grid gap-3 sm:grid-cols-3">
                {roles.map(role => (
                    <div
                        key={role}
                        className={`rounded-lg border p-4 ${roleStyle[role]}`}
                    >
                        <p className="text-sm font-medium">
                            {role} Participants
                        </p>

                        <p className="mt-1 text-2xl font-bold">
                            {participantReady && !participantError
                                ? participants.filter(
                                    item => item.participantRole === role,
                                ).length
                                : '—'}
                        </p>
                    </div>
                ))}
            </div>

            <div className="flex flex-wrap items-center gap-3">
                <label className="flex min-w-48 flex-1 items-center gap-2 rounded-lg border px-3 py-2">
                    <Search className="h-4 w-4 text-slate-400" />

                    <input
                        value={search}
                        onChange={event => setSearch(event.target.value)}
                        placeholder="Search participants..."
                        aria-label="Search participants"
                        className="w-full bg-transparent text-sm outline-none"
                    />
                </label>

                <div className="flex flex-wrap gap-1">
                    {filters.map(role => (
                        <button
                            key={role}
                            type="button"
                            aria-pressed={roleFilter === role}
                            onClick={() => setRoleFilter(role)}
                            className={`rounded-lg border px-3 py-2 text-xs font-medium ${
                                roleFilter === role
                                    ? 'border-slate-900 bg-slate-900 text-white'
                                    : 'border-slate-200 text-slate-600'
                            }`}
                        >
                            {role === 'ALL' ? 'All roles' : role}
                        </button>
                    ))}
                </div>
            </div>

            {loadingParticipants && (
                <p className="text-sm text-slate-500">
                    Loading participants...
                </p>
            )}

            {participantError && (
                <p role="alert" className="text-sm text-red-600">
                    {participantError}
                </p>
            )}

            {participantReady && !participantError && (
                <div className="overflow-x-auto rounded-lg border">
                    <table className="w-full text-left text-sm">
                        <thead className="bg-slate-50 text-slate-600">
                            <tr>
                                <th className="p-3">Participant</th>
                                <th className="p-3">Team</th>
                                <th className="p-3">Role</th>
                                <th className="p-3">Joined</th>
                                <th className="p-3">Action</th>
                            </tr>
                        </thead>

                        <tbody className="divide-y">
                            {filtered.map(item => (
                                <tr
                                    key={item.participantId}
                                    className={
                                        selectedActorId === item.actorId
                                            ? 'bg-blue-50/50'
                                            : ''
                                    }
                                >
                                    <td className="p-3">
                                        <p className="font-medium text-slate-900">
                                            {item.fullName || item.username}
                                        </p>

                                        <p className="text-xs text-slate-500">
                                            {item.username} · #{item.actorId}
                                        </p>
                                    </td>

                                    <td className="p-3">
                                        {item.teamName ?? '—'}
                                    </td>

                                    <td className="p-3">
                                        <span className={`rounded-full border px-2 py-1 text-xs ${roleStyle[item.participantRole]}`}>
                                            {item.participantRole}
                                        </span>
                                    </td>

                                    <td className="whitespace-nowrap p-3 text-xs">
                                        {formatDate(item.joinedAt)}
                                    </td>

                                    <td className="p-3">
                                        {item.participantRole === 'WHITE' ? (
                                            <span className="text-xs text-slate-500">
                                                Observer
                                            </span>
                                        ) : (
                                            <button
                                                type="button"
                                                disabled={!finished || assessment.busy}
                                                onClick={() => {
                                                    setSelectedActorId(item.actorId)
                                                    setPage(0)
                                                    setReportRefresh(value => value + 1)
                                                }}
                                                className="rounded-lg border border-blue-200 px-3 py-2 text-xs font-medium text-blue-700 disabled:opacity-40"
                                            >
                                                View reports
                                            </button>
                                        )}
                                    </td>
                                </tr>
                            ))}

                            {filtered.length === 0 && (
                                <tr>
                                    <td
                                        colSpan={5}
                                        className="p-6 text-center text-slate-500"
                                    >
                                        No matching participants.
                                    </td>
                                </tr>
                            )}
                        </tbody>
                    </table>
                </div>
            )}

            {assessment.busy && (
                <p role="status" className="rounded-lg bg-blue-50 p-3 text-sm">
                    Processing assessment operation...
                </p>
            )}

            {assessment.operationError && (
                <p role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">
                    {assessment.operationError}
                </p>
            )}

            <div className="space-y-3 border-t pt-4">
                <h4 className="flex items-center gap-2 font-semibold text-slate-900">
                    <FileText className="h-4 w-4" />
                    Participant Reports
                </h4>

                {!finished && (
                    <p className="rounded-lg bg-slate-50 p-4 text-sm text-slate-500">
                        Reports become available when the session is finished.
                    </p>
                )}

                {finished && !selected && (
                    <p className="text-sm text-slate-500">
                        Select a RED or BLUE participant to view reports.
                    </p>
                )}

                {canReadReports && selected && (
                    <>
                        <div className="flex flex-wrap items-center justify-between gap-2">
                            <div>
                                <p className="font-medium text-slate-900">
                                    {selected.fullName || selected.username}
                                </p>

                                <p className="text-xs text-slate-500">
                                    {selected.participantRole} · Actor #{selected.actorId}
                                </p>
                            </div>

                            <button
                                type="button"
                                disabled={loadingReports || assessment.busy}
                                onClick={() =>
                                    setReportRefresh(value => value + 1)
                                }
                                className="rounded-lg border px-3 py-2 text-xs disabled:opacity-50"
                            >
                                Refresh reports
                            </button>
                        </div>

                        {loadingReports && (
                            <p className="text-sm text-slate-500">
                                Loading reports...
                            </p>
                        )}

                        {reportError && (
                            <p role="alert" className="text-sm text-red-600">
                                {reportError}
                            </p>
                        )}

                        {reportReady && !reportError &&
                            selectedRole === 'RED' && (
                            <div className="space-y-3">
                                <p className="text-sm text-slate-500">
                                    Submitted reports: {redReports.length}
                                </p>

                                {redReports.map(report => (
                                    <article
                                        key={report.id}
                                        className="space-y-3 rounded-lg border p-4"
                                    >
                                        <div className="flex flex-wrap justify-between gap-2">
                                            <h5 className="font-semibold">
                                                {report.caseCode}
                                            </h5>

                                            <span className="rounded bg-slate-100 px-2 py-1 text-xs">
                                                {report.status}
                                            </span>
                                        </div>

                                        <p className="text-xs text-slate-500">
                                            Submitted: {formatDate(report.submittedAt)}
                                        </p>

                                        <div>
                                            <p className="text-sm font-medium">
                                                Findings
                                            </p>

                                            <p className="mt-1 whitespace-pre-wrap break-words text-sm text-slate-700">
                                                {report.findings ?? '—'}
                                            </p>
                                        </div>

                                        <div>
                                            <p className="text-sm font-medium">
                                                Defensive recommendation
                                            </p>

                                            <p className="mt-1 whitespace-pre-wrap break-words text-sm text-slate-700">
                                                {report.recommendation ?? '—'}
                                            </p>
                                        </div>
                                    </article>
                                ))}

                                {redReports.length === 0 && (
                                    <p className="text-sm text-slate-500">
                                        No submitted reports.
                                    </p>
                                )}
                            </div>
                        )}

                        {reportReady && !reportError &&
                            selected &&
                            (
                                selectedRole === 'RED' ||
                                selectedRole === 'BLUE'
                            ) && (
                            <ManagerResultControlPanel
                                key={`${sessionId}:${selected.actorId}:${selectedRole}`}
                                session={session}
                                actorId={selected.actorId}
                                participantRole={selectedRole}
                            />
                        )}

                        {reportReady && !reportError &&
                            selectedRole === 'RED' && (
                            <ManagerRedGradingPanel
                                key={`${sessionId}:${selected.actorId}`}
                                session={session}
                                actorId={selected.actorId}
                                reports={redReports}
                            />
                        )}

                        {reportReady && !reportError &&
                            selectedRole === 'BLUE' && (
                            <ManagerBlueResultPanel
                                key={`${sessionId}:${selected.actorId}`}
                                session={session}
                                actorId={selected.actorId}
                            />
                        )}

                        {reportReady && !reportError &&
                            selectedRole === 'BLUE' && (
                            <div className="space-y-3">
                                {blueReports.map(report => (
                                    <article
                                        key={report.id}
                                        className="space-y-3 rounded-lg border p-4"
                                    >
                                        <div className="flex flex-wrap justify-between gap-2">
                                            <h5 className="font-semibold text-blue-700">
                                                {report.classification.replace(/_/g, ' ')}
                                            </h5>

                                            <span className="text-xs text-slate-500">
                                                {formatDate(report.createdAt)}
                                            </span>
                                        </div>

                                        <p className="text-sm font-medium">
                                            Investigation reasoning
                                        </p>

                                        <p className="whitespace-pre-wrap break-words text-sm text-slate-700">
                                            {report.reasoning}
                                        </p>

                                        <details className="rounded-lg bg-slate-50 p-3">
                                            <summary className="cursor-pointer text-sm font-medium">
                                                Evidence references ({report.evidenceKeys.length})
                                            </summary>

                                            <div className="mt-2 space-y-1">
                                                {report.evidenceKeys.map(key => (
                                                    <p
                                                        key={key}
                                                        className="break-all font-mono text-xs text-slate-600"
                                                    >
                                                        {key}
                                                    </p>
                                                ))}
                                            </div>
                                        </details>
                                    </article>
                                ))}

                                {blueReports.length === 0 && (
                                    <p className="text-sm text-slate-500">
                                        No investigations on this page.
                                    </p>
                                )}

                                <div className="flex items-center justify-between">
                                    <button
                                        type="button"
                                        disabled={page === 0}
                                        onClick={() =>
                                            setPage(value => Math.max(0, value - 1))
                                        }
                                        className="flex items-center gap-1 rounded-lg border px-3 py-2 text-xs disabled:opacity-40"
                                    >
                                        <ChevronLeft className="h-4 w-4" />
                                        Previous
                                    </button>

                                    <span className="text-xs text-slate-500">
                                        Page {page + 1}
                                    </span>

                                    <button
                                        type="button"
                                        disabled={blueReports.length < PAGE_SIZE}
                                        onClick={() => setPage(value => value + 1)}
                                        className="flex items-center gap-1 rounded-lg border px-3 py-2 text-xs disabled:opacity-40"
                                    >
                                        Next
                                        <ChevronRight className="h-4 w-4" />
                                    </button>
                                </div>
                            </div>
                        )}
                    </>
                )}
            </div>
        </section>
    )
}
