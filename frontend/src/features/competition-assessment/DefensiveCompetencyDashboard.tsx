import { useEffect, useState } from 'react'
import {
    getDefensiveCompetencies,
    getDefensiveMissionResults,
} from './defensiveCompetencyService'
import type {
    DefensiveCompetency,
    DefensiveMissionResult,
} from './defensiveCompetency.types'

interface Props {
    matchId: number
}

const competencyNames: Record<string, string> = {
    DETECTION: 'Phat hien',
    INVESTIGATION: 'Dieu tra',
    CONTAINMENT: 'Kiem soat su co',
    RECOVERY: 'Khoi phuc',
    REPORTING: 'Bao cao',
}

const competencyColors: Record<string, string> = {
    DETECTION: '#3b82f6',
    INVESTIGATION: '#8b5cf6',
    CONTAINMENT: '#f59e0b',
    RECOVERY: '#10b981',
    REPORTING: '#06b6d4',
}

const competencyOrder = [
    'DETECTION',
    'INVESTIGATION',
    'CONTAINMENT',
    'RECOVERY',
    'REPORTING',
]

function numberValue(value: unknown): number {
    const parsed = Number(value ?? 0)
    return Number.isFinite(parsed) ? parsed : 0
}

function formatScore(value: unknown): string {
    return numberValue(value).toFixed(2)
}

function formatDuration(value: number | null): string {
    if (value === null) return '--'

    const seconds = Math.max(
        0,
        Math.round(numberValue(value)),
    )

    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    const remaining = seconds % 60

    return [hours, minutes, remaining]
        .map((item) => String(item).padStart(2, '0'))
        .join(':')
}

function csvCell(value: unknown): string {
    let content = String(value ?? '')

    if (/^[=+@\-\t\r]/.test(content)) {
        content = "'" + content
    }

    return '"' + content.replace(/"/g, '""') + '"'
}

export default function DefensiveCompetencyDashboard({
    matchId,
}: Props) {
    const [competencies, setCompetencies] =
        useState<DefensiveCompetency[]>([])

    const [missions, setMissions] =
        useState<DefensiveMissionResult[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [revision, setRevision] = useState(0)

    useEffect(() => {
        let active = true

        setLoading(true)
        setError('')
        setCompetencies([])
        setMissions([])

        Promise.all([
            getDefensiveCompetencies(matchId),
            getDefensiveMissionResults(matchId),
        ])
            .then(([competencyData, missionData]) => {
                if (!active) return

                setCompetencies(competencyData)
                setMissions(missionData)
            })
            .catch(() => {
                if (active) {
                    setError(
                        'Khong the tai ket qua danh gia nang luc.',
                    )
                }
            })
            .finally(() => {
                if (active) setLoading(false)
            })

        return () => {
            active = false
        }
    }, [matchId, revision])

    const totalScore = competencies.reduce(
        (sum, item) =>
            sum + numberValue(item.awarded_score),
        0,
    )

    const maxScore = competencies.reduce(
        (sum, item) =>
            sum + numberValue(item.max_score),
        0,
    )

    const percentage =
        maxScore > 0
            ? (totalScore / maxScore) * 100
            : 0

    const approvedMissions = missions.filter(
        (item) =>
            item.status === 'COMPLETED' &&
            numberValue(item.max_score) > 0 &&
            numberValue(item.awarded_score) >=
                numberValue(item.max_score),
    ).length

    function exportReport() {
        const rows: unknown[][] = [
            ['DEFENSIVE COMPETENCY REPORT'],
            ['Match ID', matchId],
            ['Total Score', totalScore],
            ['Maximum Score', maxScore],
            ['Percentage', percentage.toFixed(2)],
            [],
            [
                'Competency',
                'Missions',
                'Awarded Score',
                'Maximum Score',
                'Percentage',
                'Average Completion Seconds',
            ],
            ...competencies.map((item) => [
                item.competency,
                item.total_missions,
                item.awarded_score,
                item.max_score,
                item.score_percentage,
                item.average_completion_seconds,
            ]),
            [],
            [
                'Mission',
                'Competency',
                'Status',
                'Awarded Score',
                'Maximum Score',
                'Completion Seconds',
            ],
            ...missions.map((item) => [
                item.mission_code,
                item.competency,
                item.status,
                item.awarded_score,
                item.max_score,
                item.completion_seconds,
            ]),
        ]

        const csv = rows
            .map((row) => row.map(csvCell).join(','))
            .join('\r\n')

        const blob = new Blob(
            ['\uFEFF', csv],
            { type: 'text/csv;charset=utf-8;' },
        )

        const url = URL.createObjectURL(blob)
        const link = document.createElement('a')

        link.href = url
        link.download =
            `defensive-competency-match-${matchId}.csv`

        document.body.appendChild(link)
        link.click()
        link.remove()

        window.setTimeout(
            () => URL.revokeObjectURL(url),
            1000,
        )
    }

    return (
        <section className="mt-6 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">
            <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h2 className="text-xl font-bold">
                        Defensive Competency Assessment
                    </h2>

                    <p className="mt-1 text-sm text-slate-400">
                        BLUE Team - Match #{matchId}
                    </p>
                </div>

                <div className="flex gap-2">
                    <button
                        type="button"
                        onClick={() =>
                            setRevision((value) => value + 1)
                        }
                        disabled={loading}
                        className="rounded-lg border border-slate-600 px-4 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
                    >
                        Refresh
                    </button>

                    <button
                        type="button"
                        onClick={exportReport}
                        disabled={
                            loading ||
                            Boolean(error) ||
                            competencies.length === 0
                        }
                        className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold hover:bg-blue-500 disabled:opacity-50"
                    >
                        Export CSV
                    </button>
                </div>
            </div>

            {loading ? (
                <div className="py-8 text-center text-slate-400">
                    Loading assessment...
                </div>
            ) : error ? (
                <div className="rounded-lg border border-red-800 bg-red-950 p-4 text-red-300">
                    {error}
                </div>
            ) : competencies.length === 0 ? (
                <div className="rounded-lg bg-slate-800 p-5 text-slate-400">
                    No competency data available.
                    Initialize match missions first.
                </div>
            ) : (
                <>
                    <div className="mb-6 grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
                        {[
                            [
                                'Competency Score',
                                `${formatScore(totalScore)} / ${formatScore(maxScore)}`,
                            ],
                            [
                                'Achievement',
                                `${percentage.toFixed(2)}%`,
                            ],
                            [
                                'Approved Missions',
                                `${approvedMissions} / ${missions.length}`,
                            ],
                            [
                                'Competencies',
                                `${competencies.length} / 5`,
                            ],
                        ].map(([label, value]) => (
                            <div
                                key={label}
                                className="rounded-xl border border-slate-700 bg-slate-800 p-4"
                            >
                                <p className="text-sm text-slate-400">
                                    {label}
                                </p>

                                <p className="mt-2 text-2xl font-bold">
                                    {value}
                                </p>
                            </div>
                        ))}
                    </div>

                    <div className="mb-6 rounded-xl border border-slate-700 p-5">
                        <h3 className="mb-5 font-semibold">
                            Defensive Competency Profile
                        </h3>

                        <div className="space-y-5">
                            {competencyOrder.map((key) => {
                                const item = competencies.find(
                                    (entry) =>
                                        entry.competency === key,
                                )

                                const score = numberValue(
                                    item?.score_percentage,
                                )

                                const width = Math.min(
                                    100,
                                    Math.max(0, score),
                                )

                                return (
                                    <div key={key}>
                                        <div className="mb-2 flex flex-wrap justify-between gap-2 text-sm">
                                            <span>
                                                {key}
                                                {' - '}
                                                {competencyNames[key]}
                                            </span>

                                            <span className="font-semibold">
                                                {item
                                                    ? `${formatScore(item.awarded_score)} / ${formatScore(item.max_score)}`
                                                    : 'N/A'}
                                            </span>
                                        </div>

                                        <div className="h-3 overflow-hidden rounded-full bg-slate-700">
                                            <div
                                                className="h-full rounded-full transition-all"
                                                style={{
                                                    width: `${width}%`,
                                                    backgroundColor:
                                                        competencyColors[key],
                                                }}
                                            />
                                        </div>

                                        <div className="mt-1 flex justify-between text-xs text-slate-400">
                                            <span>
                                                {item
                                                    ? `${score.toFixed(2)}%`
                                                    : 'Not available'}
                                            </span>

                                            <span>
                                                Avg. completion:{' '}
                                                {formatDuration(
                                                    item?.average_completion_seconds ??
                                                        null,
                                                )}
                                            </span>
                                        </div>
                                    </div>
                                )
                            })}
                        </div>
                    </div>

                    <div className="overflow-x-auto rounded-xl border border-slate-700">
                        <table className="w-full text-left text-sm">
                            <thead className="bg-slate-800 text-slate-300">
                                <tr>
                                    {[
                                        'Mission',
                                        'Competency',
                                        'Status',
                                        'Score',
                                        'Completion Time',
                                    ].map((header) => (
                                        <th
                                            key={header}
                                            className="whitespace-nowrap px-4 py-3"
                                        >
                                            {header}
                                        </th>
                                    ))}
                                </tr>
                            </thead>

                            <tbody>
                                {missions.map((mission) => (
                                    <tr
                                        key={mission.match_mission_id}
                                        className="border-t border-slate-700"
                                    >
                                        <td className="px-4 py-3 font-semibold">
                                            {mission.mission_code}
                                        </td>

                                        <td className="px-4 py-3">
                                            {mission.competency}
                                        </td>

                                        <td className="px-4 py-3">
                                            <span
                                                className={
                                                    mission.status ===
                                                    'COMPLETED'
                                                        ? 'text-emerald-400'
                                                        : 'text-slate-400'
                                                }
                                            >
                                                {mission.status ??
                                                    'NOT INITIALIZED'}
                                            </span>
                                        </td>

                                        <td className="whitespace-nowrap px-4 py-3">
                                            {formatScore(
                                                mission.awarded_score,
                                            )}
                                            {' / '}
                                            {formatScore(
                                                mission.max_score,
                                            )}
                                        </td>

                                        <td className="px-4 py-3">
                                            {formatDuration(
                                                mission.completion_seconds,
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    <p className="mt-4 text-xs text-slate-400">
                        Scores reflect approved mission completion.
                        They are independent of competition scores.
                        Completion time is not MTTD or MTTR.
                    </p>
                </>
            )}
        </section>
    )
}