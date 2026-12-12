import DefensiveCompetencyDashboard from '../competition-assessment/DefensiveCompetencyDashboard'
import CompetitionAssessmentDashboard from '../competition-assessment/CompetitionAssessmentDashboard'
import MissionWorkspace from '../competition-mission/MissionWorkspace'
import ArenaWorkspace from '../competition-arena/ArenaWorkspace'
import {
    useCallback,
    useEffect,
    useState,
} from 'react'

import type { ReactNode } from 'react'

import {
    Activity,
    Clock3,
    RefreshCw,
    ShieldCheck,
    Trophy,
    Plus,
} from 'lucide-react'

import { whiteTeamService } from './whiteTeamService'
import ExerciseParticipants from './components/ExerciseParticipants'
import EventMonitor from './components/EventMonitor'
import EventAdjudication from './components/EventAdjudication'
import { getExercises } from '../exercises/exerciseService'
import type { Exercise } from '../exercises/exercise.types'

import {
    getWhiteTeamError,
    useWhiteTeamSession,
} from './useWhiteTeamSession'

import type {
    Match,
    MatchAction,
    MatchStatus,
    MatchDurationMode,
} from './whiteTeam.types'

const buttonClass =
    'rounded-lg border border-slate-600 px-4 py-2 text-sm ' +
    'font-medium transition hover:bg-slate-700 ' +
    'disabled:cursor-not-allowed disabled:opacity-40'

const inputClass =
    'w-full rounded-lg border border-slate-600 ' +
    'bg-slate-950 px-3 py-2 text-slate-100'

function Panel({
    title,
    children,
}: {
    title: string
    children: ReactNode
}) {
    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-800/70 p-5">
            <h2 className="mb-4 text-base font-semibold text-slate-100">
                {title}
            </h2>

            {children}
        </section>
    )
}

function formatClock(value: number | null | undefined) {
    if (value == null || !Number.isFinite(value)) {
        return '--:--:--'
    }

    const seconds = Math.max(0, Math.floor(value / 1000))

    return [
        Math.floor(seconds / 3600),
        Math.floor((seconds % 3600) / 60),
        seconds % 60,
    ]
        .map(part => String(part).padStart(2, '0'))
        .join(':')
}

function formatDate(value: string | null | undefined) {
    if (!value) return '-'

    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? '-'
        : date.toLocaleString('vi-VN')
}

const allowedActions: Record<MatchStatus, MatchAction[]> = {
    CREATED: ['PREPARE', 'CANCEL'],
    PREPARING: ['CANCEL'],
    READY: ['START', 'CANCEL'],
    RUNNING: ['PAUSE', 'FINISH'],
    PAUSED: ['RESUME', 'FINISH'],
    FINISHED: ['REVIEW'],
    REVIEWED: [],
    CANCELLED: [],
}

export default function WhiteTeamPage() {
    const [matches, setMatches] = useState<Match[]>([])
    const [selectedId, setSelectedId] = useState<number | null>(null)

    const [listLoading, setListLoading] = useState(true)
    const [listError, setListError] = useState<string | null>(null)

    const [busy, setBusy] = useState(false)
    const [actionError, setActionError] = useState<string | null>(null)
    const [notice, setNotice] = useState<string | null>(null)

    const [showCreate, setShowCreate] = useState(false)
    const [exercises, setExercises] = useState<Exercise[]>([])
    const [exerciseLoading, setExerciseLoading] = useState(false)
    const [exerciseError, setExerciseError] = useState<string | null>(null)

    useEffect(() => {
        if (!showCreate) return

        let active = true

        setExerciseLoading(true)
        setExerciseError(null)

        async function loadExercises() {
            try {
                const response = await getExercises({
                    page: 0,
                    size: 100,
                    status: 'CREATED',
                })

                if (active) {
                    setExercises(response.content)
                }
            } catch (error) {
                if (active) {
                    setExerciseError(getWhiteTeamError(error))
                }
            } finally {
                if (active) {
                    setExerciseLoading(false)
                }
            }
        }

        void loadExercises()

        return () => {
            active = false
        }
    }, [showCreate])
    const [exerciseId, setExerciseId] = useState('')
    const [durationMode, setDurationMode] =
        useState<MatchDurationMode>('FIXED')

    const [durationMinutes, setDurationMinutes] = useState('60')
    const [reason, setReason] = useState('')

    const session = useWhiteTeamSession(selectedId)

    const data = session.data
    const match = data?.match
    const score = data?.score

    const loadMatches = useCallback(async (
        signal?: AbortSignal,
    ) => {
        setListLoading(true)

        try {
            const response = await whiteTeamService.getMatches(
                { page: 0, size: 100 },
                signal,
            )

            if (signal?.aborted) return

            setMatches(response.content)

            setSelectedId(current => {
                if (
                    current !== null &&
                    response.content.some(item => item.id === current)
                ) {
                    return current
                }

                return response.content[0]?.id ?? null
            })

            setListError(null)
        } catch (error) {
            if (!signal?.aborted) {
                setListError(getWhiteTeamError(error))
            }
        } finally {
            if (!signal?.aborted) {
                setListLoading(false)
            }
        }
    }, [])

    useEffect(() => {
        const controller = new AbortController()

        void loadMatches(controller.signal)

        return () => controller.abort()
    }, [loadMatches])

    async function createMatch() {
        if (busy) return

        const id = Number(exerciseId)
        const minutes = Number(durationMinutes)

        if (!Number.isSafeInteger(id) || id <= 0) {
            setActionError('Exercise ID khong hop le.')
            return
        }

        if (
            durationMode === 'FIXED' &&
            (
                !Number.isSafeInteger(minutes) ||
                minutes <= 0 ||
                !Number.isSafeInteger(minutes * 60)
            )
        ) {
            setActionError('Thoi luong khong hop le.')
            return
        }

        if (!window.confirm(`Create match for Exercise #${id}?`)) {
            return
        }

        setBusy(true)
        setActionError(null)
        setNotice(null)

        try {
            const created = await whiteTeamService.createMatch({
                exerciseId: id,
                durationMode,
                durationSeconds:
                    durationMode === 'FIXED'
                        ? minutes * 60
                        : null,
            })

            setShowCreate(false)

            await loadMatches()

            setSelectedId(created.id)
            setNotice(`Match #${created.id} created successfully.`)
        } catch (error) {
            setActionError(getWhiteTeamError(error))
        } finally {
            setBusy(false)
        }
    }

    async function changeLifecycle(action: MatchAction) {
        if (!match || busy || session.error || match.archived) {
            return
        }

        if (!allowedActions[match.status]?.includes(action)) {
            return
        }

        if (!window.confirm(`${action} Match #${match.id}?`)) {
            return
        }

        setBusy(true)
        setActionError(null)
        setNotice(null)

        try {
            await whiteTeamService.changeLifecycle(match.id, {
                action,
                expectedRevision: match.revision,
                reason: reason.trim() || undefined,
            })

            setReason('')
            setNotice(`${action}: request completed.`)

            session.refresh()

            await loadMatches()
        } catch (error) {
            setActionError(getWhiteTeamError(error))
            session.refresh()
        } finally {
            setBusy(false)
        }
    }

    async function confirmArena(ready: boolean) {
        if (!match || busy || session.error || match.archived) {
            return
        }

        if (!match.arenaReserved) return

        if (ready && match.status !== 'PREPARING') return

        if (
            !ready &&
            !['FINISHED', 'CANCELLED'].includes(match.status)
        ) return

        const explanation = reason.trim()

        if (!explanation || explanation.length > 700) {
            setActionError(
                'Arena confirmation requires a reason of 1-700 characters.',
            )
            return
        }

        const message = ready
            ? 'Confirm that you have independently verified this arena is ready?'
            : 'Confirm that the arena has been stopped and cleaned up?'

        if (!window.confirm(message)) return

        setBusy(true)
        setActionError(null)
        setNotice(null)

        try {
            await whiteTeamService.confirmArena(
                match.id,
                ready,
                match.revision,
                explanation,
            )

            setReason('')

            setNotice(
                ready
                    ? 'Arena readiness confirmed.'
                    : 'Arena release confirmed.',
            )

            session.refresh()
            await loadMatches()
        } catch (error) {
            setActionError(getWhiteTeamError(error))
            session.refresh()
        } finally {
            setBusy(false)
        }
    }

    const stale = Boolean(session.error)

    return (
        <div className="space-y-5 rounded-2xl bg-slate-950 p-5 text-slate-200">

            <header className="flex flex-wrap items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                    <ShieldCheck className="h-9 w-9 text-violet-400" />

                    <div>
                        <h1 className="text-2xl font-bold text-white">
                            WHITE Team Control Center
                        </h1>

                        <p className="text-sm text-slate-400">
                            Competition management and supervision
                        </p>
                    </div>
                </div>

                <div className="flex gap-2">
                    <button
                        className={buttonClass}
                        disabled={busy || listLoading}
                        onClick={() => {
                            void loadMatches()
                            session.refresh()
                        }}
                    >
                        <RefreshCw className="mr-2 inline h-4 w-4" />
                        Refresh
                    </button>

                    <button
                        className={buttonClass}
                        disabled={busy}
                        onClick={() => setShowCreate(value => !value)}
                    >
                        <Plus className="mr-2 inline h-4 w-4" />
                        Create Match
                    </button>
                </div>
            </header>

            {listError && (
                <div role="alert" className="rounded-lg bg-red-950 p-3 text-red-200">
                    {listError}
                </div>
            )}

            {actionError && (
                <div role="alert" className="rounded-lg bg-red-950 p-3 text-red-200">
                    {actionError}
                </div>
            )}

            {notice && (
                <div role="status" className="rounded-lg bg-emerald-950 p-3 text-emerald-200">
                    {notice}
                </div>
            )}

            {showCreate && (
                <Panel title="Create Competition Match">
                    <div className="grid gap-4 md:grid-cols-3">
                        <label className="space-y-2 text-sm">
                            <span>Exercise</span>
                            <select
                                className={inputClass}
                                value={exerciseId}
                                disabled={exerciseLoading || busy}
                                onChange={event =>
                                    setExerciseId(event.target.value)
                                }
                            >
                                <option value="">
                                    {exerciseLoading
                                        ? 'Loading exercises...'
                                        : 'Select an exercise'}
                                </option>

                                {exercises.map(exercise => (
                                    <option
                                        key={exercise.id}
                                        value={exercise.id}
                                    >
                                        #{exercise.id} - {exercise.name}
                                    </option>
                                ))}
                            </select>

                            {exerciseError && (
                                <span className="text-xs text-red-300">
                                    {exerciseError}
                                </span>
                            )}
                        </label>

                        <label className="space-y-2 text-sm">
                            <span>Duration mode</span>
                            <select
                                className={inputClass}
                                value={durationMode}
                                onChange={event =>
                                    setDurationMode(
                                        event.target.value as MatchDurationMode,
                                    )
                                }
                            >
                                <option value="FIXED">Fixed</option>
                                <option value="UNLIMITED">Unlimited</option>
                            </select>
                        </label>

                        <label className="space-y-2 text-sm">
                            <span>Duration (minutes)</span>
                            <input
                                className={inputClass}
                                type="number"
                                min="1"
                                disabled={durationMode !== 'FIXED'}
                                value={durationMinutes}
                                onChange={event =>
                                    setDurationMinutes(event.target.value)
                                }
                            />
                        </label>
                    </div>

                    <button
                        className={`${buttonClass} mt-4`}
                        disabled={busy}
                        onClick={() => void createMatch()}
                    >
                        Confirm creation
                    </button>
                </Panel>
            )}

            <Panel title="Match Selection">
                <select
                    aria-label="Select match"
                    className={inputClass}
                    disabled={busy || listLoading}
                    value={selectedId ?? ''}
                    onChange={event => {
                        setSelectedId(
                            event.target.value
                                ? Number(event.target.value)
                                : null,
                        )
                        setActionError(null)
                        setNotice(null)
                        setReason('')
                    }}
                >
                    <option value="">Select a match</option>

                    {matches.map(item => (
                        <option key={item.id} value={item.id}>
                            #{item.id} - {item.exerciseName}
                        </option>
                    ))}
                </select>

                <p className="mt-2 text-xs text-slate-400">
                    {listLoading
                        ? 'Loading matches...'
                        : `${matches.length} matches loaded`}
                </p>
            </Panel>

            {session.error && (
                <div role="alert" className="rounded-lg bg-amber-950 p-3 text-amber-200">
                    Data refresh failed: {session.error}.
                    Controls are disabled until synchronization succeeds.
                </div>
            )}

            {!data && (
                <div className="rounded-xl border border-dashed border-slate-700 p-12 text-center">
                    <Activity className="mx-auto mb-4 h-10 w-10 text-slate-500" />

                    <h2 className="font-semibold text-white">
                        {selectedId === null
                            ? 'No match selected'
                            : 'Waiting for match data'}
                    </h2>

                    <p className="mt-2 text-sm text-slate-400">
                        Select an existing match or create an official match.
                    </p>
                </div>
            )}

            {data && match && (
                <>
                    <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-slate-700 bg-slate-900 p-4">
                        <div>
                            <h2 className="font-semibold text-white">
                                {match.exerciseName}
                            </h2>

                            <p className="text-xs text-slate-400">
                                Match #{match.id} / Exercise #{match.exerciseId}
                            </p>
                        </div>

                        <div className="rounded-lg bg-slate-700 px-3 py-2 text-sm">
                            {match.status}
                        </div>
                    </div>

                    <div className="grid gap-4 xl:grid-cols-3">
                        <div className="rounded-xl border border-red-800 bg-red-950/60 p-6 text-center">
                            <p className="font-semibold text-red-300">
                                RED TEAM
                            </p>

                            <div className="my-4 text-5xl font-bold tabular-nums text-red-100">
                                {score?.redScore ?? '-'}
                            </div>
                        </div>

                        <div className="rounded-xl border border-slate-700 bg-slate-900 p-6 text-center">
                            <Clock3 className="mx-auto mb-2 h-6 w-6 text-cyan-400" />

                            <p className="text-xs text-slate-400">
                                {data.clock.remainingMillis == null
                                    ? 'ELAPSED TIME'
                                    : 'REMAINING TIME'}
                            </p>

                            <div className="my-4 text-4xl font-bold tabular-nums text-white">
                                {formatClock(
                                    data.clock.remainingMillis
                                        ?? data.clock.elapsedMillis,
                                )}
                            </div>

                            <p className="text-xs text-slate-400">
                                {stale
                                    ? 'STALE DATA'
                                    : `Server sync: ${new Date(data.refreshedAt).toLocaleTimeString()}`}
                            </p>
                        </div>

                        <div className="rounded-xl border border-blue-800 bg-blue-950/60 p-6 text-center">
                            <p className="font-semibold text-blue-300">
                                BLUE TEAM
                            </p>

                            <div className="my-4 text-5xl font-bold tabular-nums text-blue-100">
                                {score?.blueScore ?? '-'}
                            </div>
                        </div>
                    </div>

                    {score && (
                        <div>
                            <div className="flex h-3 overflow-hidden rounded-full bg-slate-800">
                                <div
                                    className="bg-red-500"
                                    style={{
                                        width: `${score.redScore / 10}%`,
                                    }}
                                />

                                <div
                                    className="bg-blue-500"
                                    style={{
                                        width: `${score.blueScore / 10}%`,
                                    }}
                                />
                            </div>

                            <p className="mt-2 text-center text-xs text-slate-400">
                                Total: {score.redScore + score.blueScore}
                                {score.frozenAt ? ' / FROZEN' : ''}
                            </p>
                        </div>
                    )}

                    <Panel title="Exercise Participants">
                        <ExerciseParticipants
                            key={match.exerciseId}
                            exerciseId={match.exerciseId}
                        />
                    </Panel>

                    <Panel title="Event Monitor">
                        <EventMonitor
                            key={match.id}
                            exerciseId={match.exerciseId}
                            startedAt={match.startedAt}
                            finishedAt={match.finishedAt}
                        />
                    </Panel>

                    <Panel title="Match Control">
                        <input
                            className={`${inputClass} mb-4`}
                            placeholder="Action reason"
                            maxLength={1000}
                            value={reason}
                            onChange={event => setReason(event.target.value)}
                        />

                        <div className="flex flex-wrap gap-2">
                            {(
                                [
                                    'PREPARE',
                                    'START',
                                    'PAUSE',
                                    'RESUME',
                                    'FINISH',
                                    'REVIEW',
                                    'CANCEL',
                                ] as MatchAction[]
                            ).map(action => (
                                <button
                                    key={action}
                                    className={buttonClass}
                                    disabled={
                                        busy ||
                                        stale ||
                                        match.archived ||
                                        (action === 'REVIEW' && match.arenaReserved) ||
                                        !(allowedActions[match.status] ?? [])
                                            .includes(action)
                                    }
                                    onClick={() =>
                                        void changeLifecycle(action)
                                    }
                                >
                                    {action}
                                </button>
                            ))}
                        </div>

                        <div className="mt-5 space-y-3 rounded-xl border border-slate-600 bg-slate-900 p-4">
                            <h3 className="font-semibold">
                                Hybrid Arena Management
                            </h3>

                            <p className="text-sm text-slate-300">
                                Reservation: {match.arenaReserved
                                    ? 'RESERVED'
                                    : 'RELEASED'}
                            </p>

                            <p className="text-xs text-slate-400">
                                Ready confirmation requires a successful
                                general runtime preflight and independent
                                instructor verification of this arena.
                                Release requires manual cleanup verification.
                            </p>

                            <div className="flex flex-wrap gap-2">
                                <button
                                    className={buttonClass}
                                    disabled={
                                        busy ||
                                        stale ||
                                        match.archived ||
                                        !match.arenaReserved ||
                                        match.status !== 'PREPARING'
                                    }
                                    onClick={() => void confirmArena(true)}
                                >
                                    Confirm Arena Ready
                                </button>

                                <button
                                    className={buttonClass}
                                    disabled={
                                        busy ||
                                        stale ||
                                        match.archived ||
                                        !match.arenaReserved ||
                                        !['FINISHED', 'CANCELLED']
                                            .includes(match.status)
                                    }
                                    onClick={() => void confirmArena(false)}
                                >
                                    Confirm Arena Release
                                </button>
                            </div>

                            <p className="text-xs text-amber-300">
                                Enter the verification details in the
                                Action reason field before confirming.
                            </p>
                        </div>

                        {match.status === 'PREPARING' && (
                            <p className="mt-3 text-sm text-amber-300">
                                Waiting for arena readiness confirmation.
                            </p>
                        )}
                    </Panel>

                    {data.warnings.length > 0 && (
                        <Panel title="Synchronization notices">
                            {data.warnings.map((warning, index) => (
                                <p key={index} className="text-sm text-amber-300">
                                    {warning}
                                </p>
                            ))}
                        </Panel>
                    )}

                    <div className="grid gap-4 xl:grid-cols-2">
                        <Panel title="Scoring Rules">
                            {data.rules.length === 0 && (
                                <p className="text-sm text-slate-400">
                                    No rule snapshots available.
                                </p>
                            )}

                            <div className="max-h-80 space-y-2 overflow-auto">
                                {data.rules.map(rule => (
                                    <div
                                        key={rule.id}
                                        className="rounded-lg border border-slate-700 p-3"
                                    >
                                        <div className="flex justify-between gap-2">
                                            <span className="text-sm font-medium">
                                                {rule.name}
                                            </span>

                                            <span className={
                                                rule.beneficiarySide === 'RED'
                                                    ? 'text-red-300'
                                                    : 'text-blue-300'
                                            }>
                                                {rule.points} pts
                                            </span>
                                        </div>

                                        <p className="mt-1 text-xs text-slate-400">
                                            {rule.ruleCode}
                                            {' / '}
                                            {rule.beneficiarySide}
                                            {' / Max: '}
                                            {rule.maxAwards ?? 'Unlimited'}
                                        </p>
                                    </div>
                                ))}
                            </div>
                        </Panel>

                        <Panel title="Match History">
                            <div className="max-h-80 space-y-2 overflow-auto">
                                {data.history.content.map(item => (
                                    <div
                                        key={item.id}
                                        className="rounded-lg border border-slate-700 p-3"
                                    >
                                        <p className="text-sm font-medium">
                                            {item.action}
                                        </p>

                                        <p className="text-xs text-slate-400">
                                            {item.previousStatus ?? '-'}
                                            {' -> '}
                                            {item.newStatus}
                                        </p>

                                        <p className="text-xs text-slate-500">
                                            {formatDate(item.createdAt)}
                                        </p>
                                    </div>
                                ))}
                            </div>

                            <p className="mt-2 text-xs text-slate-400">
                                Loaded: {data.history.content.length}
                                {' / '}
                                {data.history.totalElements}
                            </p>
                        </Panel>
                    </div>

                    <Panel title="Defensive Event Adjudication">
                        <EventAdjudication
                            key={match.id}
                            match={match}
                            rules={data.rules}
                            score={data.score}
                            ledger={data.ledger?.content ?? []}
                            disabled={busy || stale || session.loading}
                            onApplied={session.refresh}
                        />
                    </Panel>

                    <Panel title="Score Ledger">
                        <div className="overflow-x-auto">
                            <table className="w-full text-left text-sm">
                                <thead className="text-slate-400">
                                    <tr>
                                        <th className="p-2">Seq.</th>
                                        <th className="p-2">Side</th>
                                        <th className="p-2">Transfer</th>
                                        <th className="p-2">RED</th>
                                        <th className="p-2">BLUE</th>
                                        <th className="p-2">Time</th>
                                    </tr>
                                </thead>

                                <tbody>
                                    {(data.ledger?.content ?? []).map(item => (
                                        <tr
                                            key={item.id}
                                            className="border-t border-slate-700"
                                        >
                                            <td className="p-2">
                                                {item.sequenceNumber}
                                            </td>

                                            <td className="p-2">
                                                {item.beneficiarySide}
                                            </td>

                                            <td className="p-2">
                                                {item.transferredPoints}
                                            </td>

                                            <td className="p-2 text-red-300">
                                                {item.redScoreAfter}
                                            </td>

                                            <td className="p-2 text-blue-300">
                                                {item.blueScoreAfter}
                                            </td>

                                            <td className="p-2">
                                                {formatClock(item.matchElapsedMillis)}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>

                        <p className="mt-3 text-xs text-slate-400">
                            {data.ledger
                                ? `Loaded: ${data.ledger.content.length} / ${data.ledger.totalElements}`
                                : 'No ledger available'}
                        </p>
                    </Panel>

                    <>
    <MissionWorkspace matchId={match.id} side="WHITE" />
                    <CompetitionAssessmentDashboard matchId={match.id} />
                    <DefensiveCompetencyDashboard matchId={match.id} />
    <ArenaWorkspace
                        matchId={match.id}
                        role="WHITE"
                    />
</>

                    <Panel title="Final Result">
                        {data.result ? (
                            <div className="space-y-3 text-center">
                                <Trophy className="mx-auto h-9 w-9 text-amber-400" />

                                <h3 className="text-2xl font-bold text-white">
                                    {data.result.outcome}
                                </h3>

                                <p className="text-3xl font-bold">
                                    <span className="text-red-300">
                                        {data.result.redFinalScore}
                                    </span>

                                    {' : '}

                                    <span className="text-blue-300">
                                        {data.result.blueFinalScore}
                                    </span>
                                </p>

                                <p className="text-sm text-slate-400">
                                    {data.result.finishReason}
                                    {' / '}
                                    {formatDate(data.result.finalizedAt)}
                                </p>
                            </div>
                        ) : (
                            <p className="text-sm text-slate-400">
                                No finalized competition result.
                            </p>
                        )}
                    </Panel>
                </>
            )}
        </div>
    )
}
