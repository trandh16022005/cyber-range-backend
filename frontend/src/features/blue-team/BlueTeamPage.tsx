import MissionWorkspace from '../competition-mission/MissionWorkspace'
import ArenaWorkspace from '../competition-arena/ArenaWorkspace'
import { useEffect, useState } from 'react'
import { Activity, Clock3, Trophy, RefreshCw } from 'lucide-react'

import { blueTeamService } from './blueTeamService'
import { useBlueTeamSession } from './useBlueTeamSession'
import type { Match } from '../white-team/whiteTeam.types'

function formatClock(millis: number) {
    const seconds = Math.max(0, Math.floor(millis / 1000))
    return [
        Math.floor(seconds / 3600),
        Math.floor(seconds / 60) % 60,
        seconds % 60,
    ].map(value => String(value).padStart(2, '0')).join(':')
}

export default function BlueTeamPage() {
    const [matches, setMatches] = useState<Match[]>([])
    const [selected, setSelected] = useState<number | null>(null)
    const [loading, setLoading] = useState(true)
    const [listError, setListError] = useState<string | null>(null)
    const [refresh, setRefresh] = useState(0)

    const { data, error } = useBlueTeamSession(selected)

    useEffect(() => {
        const controller = new AbortController()

        setLoading(true)
        setListError(null)

        blueTeamService.getMatches(controller.signal)
            .then(items => {
                if (controller.signal.aborted) return

                setMatches(items)
                setSelected(current =>
                    items.some(item => item.id === current)
                        ? current
                        : items[0]?.id ?? null,
                )
            })
            .catch(() => {
                if (controller.signal.aborted) return
                setMatches([])
                setSelected(null)
                setListError('Unable to load assigned matches.')
            })
            .finally(() => {
                if (!controller.signal.aborted) setLoading(false)
            })

        return () => controller.abort()
    }, [refresh])

    return (
        <div className="space-y-5 rounded-2xl bg-slate-950 p-6 text-slate-100">
            <header className="flex flex-wrap items-center justify-between gap-4">
                <div>
                    <h1 className="flex items-center gap-3 text-2xl font-bold text-blue-400">
                        <Activity /> BLUE Team Workspace
                    </h1>
                    <p className="mt-2 text-sm text-slate-400">
                        Defensive competition console
                    </p>
                </div>

                <button
                    type="button"
                    onClick={() => setRefresh(value => value + 1)}
                    disabled={loading}
                    className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-2 disabled:opacity-50"
                >
                    <RefreshCw size={16} /> Refresh matches
                </button>
            </header>

            <section className="rounded-xl border border-slate-700 bg-slate-900 p-4">
                <label htmlFor="blue-match" className="mb-2 block text-sm text-slate-400">
                    Assigned match
                </label>

                <select
                    id="blue-match"
                    value={selected ?? ''}
                    disabled={loading}
                    onChange={event => setSelected(
                        event.target.value ? Number(event.target.value) : null,
                    )}
                    className="w-full rounded-lg border border-slate-600 bg-slate-800 p-3"
                >
                    <option value="">Select a match</option>
                    {matches.map(match => (
                        <option key={match.id} value={match.id}>
                            #{match.id} - {match.exerciseName}
                        </option>
                    ))}
                </select>
            </section>

            {loading && <p role="status">Loading assigned matches...</p>}

            {!loading && !listError && matches.length === 0 && (
                <p className="rounded-xl bg-slate-900 p-5 text-slate-400">
                    No BLUE Team matches assigned.
                </p>
            )}

            {(listError || error) && (
                <p role="alert" className="rounded-lg border border-amber-700 bg-amber-950 p-4 text-amber-200">
                    {listError || error}
                    {data && ' - Displayed information may be stale.'}
                </p>
            )}

            {selected !== null && !data && !error && (
                <p role="status">Loading match information...</p>
            )}

            {data && (
                <>
                    <section className="flex flex-wrap justify-between gap-3 rounded-xl border border-slate-700 bg-slate-900 p-5">
                        <div>
                            <h2 className="font-semibold">{data.match.exerciseName}</h2>
                            <p className="mt-1 text-sm text-slate-400">
                                Match #{data.match.id} / BLUE
                            </p>
                        </div>
                        <span className="font-bold text-blue-300">
                            {data.match.status}
                        </span>
                    </section>

                    <>
    <MissionWorkspace matchId={data.match.id} side="BLUE" />
    <ArenaWorkspace
                        matchId={data.match.id}
                        role="BLUE"
                    />
</>

                    <section className="grid gap-4 md:grid-cols-3">
                        <div className="rounded-xl border border-blue-800 bg-blue-950/40 p-5 text-center">
                            <p className="text-sm text-blue-300">BLUE SCORE</p>
                            <p className="mt-3 text-4xl font-bold text-blue-400">
                                {data.score?.blueScore ?? '--'}
                            </p>
                        </div>

                        <div className="rounded-xl border border-slate-700 bg-slate-900 p-5 text-center">
                            <p className="flex items-center justify-center gap-2 text-sm text-slate-400">
                                <Clock3 size={16} /> MATCH CLOCK
                            </p>
                            <p className="mt-3 font-mono text-3xl font-bold">
                                {formatClock(
                                    data.clock.remainingMillis ??
                                    data.clock.elapsedMillis,
                                )}
                            </p>
                            <p className="mt-2 text-xs text-slate-400">
                                {data.clock.remainingMillis === null
                                    ? 'Elapsed time'
                                    : 'Remaining time'}
                            </p>
                        </div>

                        <div className="rounded-xl border border-red-800 bg-red-950/40 p-5 text-center">
                            <p className="text-sm text-red-300">RED SCORE</p>
                            <p className="mt-3 text-4xl font-bold text-red-400">
                                {data.score?.redScore ?? '--'}
                            </p>
                        </div>
                    </section>

                    {data.score && (
                        <div className="flex h-3 overflow-hidden rounded-full bg-slate-800">
                            <div
                                className="bg-red-500"
                                style={{ width: `${data.score.redScore / 10}%` }}
                            />
                            <div
                                className="bg-blue-500"
                                style={{ width: `${data.score.blueScore / 10}%` }}
                            />
                        </div>
                    )}

                    <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                        <h2 className="mb-4 text-lg font-semibold">
                            Defensive Objective Progress
                        </h2>

                        <p className="mb-4 text-sm text-slate-400">
                            Progress reflects awards confirmed by WHITE Team.
                        </p>

                        {data.objectives.length === 0 && (
                            <p className="text-sm text-slate-400">
                                No initialized objectives available.
                            </p>
                        )}

                        <div className="grid gap-3 lg:grid-cols-2">
                            {data.objectives.map(objective => (
                                <article
                                    key={objective.id}
                                    className="rounded-lg border border-slate-700 bg-slate-800 p-4"
                                >
                                    <h3 className="font-semibold">{objective.name}</h3>
                                    <p className="mt-2 text-xs text-slate-400">
                                        {objective.points} points per award
                                    </p>
                                    <p className="mt-3 text-sm text-blue-300">
                                        Confirmed awards: {objective.approvedAwards}
                                        {' / '}
                                        {objective.maxAwards ?? 'Unlimited'}
                                    </p>

                                    {objective.maxAwards !== null && (
                                        <div className="mt-3 h-2 overflow-hidden rounded-full bg-slate-700">
                                            <div
                                                className="h-full bg-blue-500"
                                                style={{
                                                    width: `${Math.min(
                                                        100,
                                                        objective.approvedAwards /
                                                        objective.maxAwards * 100,
                                                    )}%`,
                                                }}
                                            />
                                        </div>
                                    )}
                                </article>
                            ))}
                        </div>
                    </section>

                    {data.result && (
                        <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">
                            <h2 className="flex items-center gap-2 text-lg font-semibold">
                                <Trophy size={20} /> Final Result
                            </h2>
                            <p className="mt-3 text-2xl font-bold">
                                {data.result.outcome}
                            </p>
                            <p className="mt-2 text-slate-300">
                                RED {data.result.redFinalScore}
                                {' - '}
                                {data.result.blueFinalScore} BLUE
                            </p>
                        </section>
                    )}

                    <p className="text-xs text-slate-500">
                        Last synchronized: {new Date(data.refreshedAt).toLocaleTimeString()}
                    </p>
                </>
            )}
        </div>
    )
}
