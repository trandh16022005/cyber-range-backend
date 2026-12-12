import { useEffect, useState } from 'react'

import {
    getCompetitionAssessment,
} from './competitionAssessmentService'

import type {
    CompetitionAssessmentSummary,
} from './competitionAssessment.types'

interface Props {
    matchId: number
}

function formatDuration(seconds: number | null): string {
    if (seconds === null) return 'Chưa có dữ liệu'

    const value = Math.max(0, Math.round(seconds))
    const hours = Math.floor(value / 3600)
    const minutes = Math.floor((value % 3600) / 60)
    const remainder = value % 60

    return `${hours}h ${minutes}m ${remainder}s`
}

function MetricCard({
    label,
    value,
}: {
    label: string
    value: string | number
}) {
    return (
        <div className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
            <p className="text-sm text-slate-500">
                {label}
            </p>
            <p className="mt-2 text-2xl font-bold text-slate-900">
                {value}
            </p>
        </div>
    )
}

function exportReport(data: CompetitionAssessmentSummary) {
    const rows = [
        ['Metric', 'Value'],
        ['Match ID', data.match_id],
        ['Exercise ID', data.exercise_id],
        ['Total missions', data.total_missions],
        ['Completed missions', data.completed_missions],
        [
            'Completion percentage',
            data.completion_percentage ?? 'N/A',
        ],
        [
            'Average completion seconds',
            data.average_completion_seconds ?? 'N/A',
        ],
        ['Report generated at', new Date().toISOString()],
    ]

    const csv = rows
        .map(row => row.join(','))
        .join('\r\n')

    const blob = new Blob(
        ['\uFEFF', csv],
        { type: 'text/csv;charset=utf-8;' },
    )

    const url = URL.createObjectURL(blob)
    const anchor = document.createElement('a')

    anchor.href = url
    anchor.download =
        `defensive-assessment-match-${data.match_id}.csv`

    document.body.appendChild(anchor)
    anchor.click()
    anchor.remove()

    window.setTimeout(
        () => URL.revokeObjectURL(url),
        1000,
    )
}

export default function CompetitionAssessmentDashboard({
    matchId,
}: Props) {
    const [data, setData] =
        useState<CompetitionAssessmentSummary | null>(null)

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [revision, setRevision] = useState(0)

    useEffect(() => {
        let active = true

        setLoading(true)
        setError('')
        setData(null)

        getCompetitionAssessment(matchId)
            .then(result => {
                if (active) setData(result)
            })
            .catch(() => {
                if (active) {
                    setError(
                        'Không thể tải báo cáo đánh giá phòng thủ.',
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

    const percentage = Math.min(
        100,
        Math.max(0, data?.completion_percentage ?? 0),
    )

    return (
        <section className="space-y-5 rounded-2xl border border-slate-200 bg-slate-50 p-6">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h2 className="text-xl font-bold text-slate-900">
                        Defensive Assessment
                    </h2>
                    <p className="mt-1 text-sm text-slate-500">
                        Báo cáo tiến độ phòng thủ - Match #{matchId}
                    </p>
                </div>

                <div className="flex gap-2">
                    <button
                        type="button"
                        disabled={loading}
                        onClick={() => setRevision(value => value + 1)}
                        className="rounded-lg border bg-white px-4 py-2 text-sm font-medium disabled:opacity-50"
                    >
                        Làm mới
                    </button>

                    <button
                        type="button"
                        disabled={!data || loading}
                        onClick={() => data && exportReport(data)}
                        className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-50"
                    >
                        Xuất CSV
                    </button>
                </div>
            </div>

            {loading && (
                <p className="text-sm text-slate-500">
                    Đang tải dữ liệu...
                </p>
            )}

            {error && (
                <div role="alert" className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">
                    {error}
                </div>
            )}

            {!loading && !error && !data && (
                <p className="text-sm text-slate-500">
                    Không tìm thấy báo cáo cho trận đấu này.
                </p>
            )}

            {!loading && data && (
                <>
                    <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                        <MetricCard
                            label="Tổng nhiệm vụ BLUE"
                            value={data.total_missions}
                        />

                        <MetricCard
                            label="Nhiệm vụ hoàn thành"
                            value={data.completed_missions}
                        />

                        <MetricCard
                            label="Tỷ lệ hoàn thành"
                            value={
                                data.completion_percentage === null
                                    ? 'N/A'
                                    : `${percentage.toFixed(2)}%`
                            }
                        />

                        <MetricCard
                            label="Thời gian hoàn thành trung bình"
                            value={formatDuration(
                                data.average_completion_seconds,
                            )}
                        />
                    </div>

                    <div className="rounded-xl border bg-white p-5">
                        <div className="flex justify-between text-sm font-medium">
                            <span>BLUE Team Progress</span>
                            <span>
                                {data.completed_missions}
                                {' / '}
                                {data.total_missions}
                            </span>
                        </div>

                        <div
                            role="progressbar"
                            aria-label="BLUE Team Progress"
                            aria-valuemin={0}
                            aria-valuemax={100}
                            aria-valuenow={percentage}
                            className="mt-3 h-3 overflow-hidden rounded-full bg-slate-200"
                        >
                            <div
                                className="h-full rounded-full bg-blue-600 transition-all"
                                style={{ width: `${percentage}%` }}
                            />
                        </div>
                    </div>

                    <div className="rounded-xl border bg-white p-5">
                        <h3 className="font-semibold text-slate-900">
                            Assessment Report
                        </h3>

                        <dl className="mt-4 grid gap-4 text-sm sm:grid-cols-2">
                            <div>
                                <dt className="text-slate-500">
                                    Match ID
                                </dt>
                                <dd className="font-medium">
                                    #{data.match_id}
                                </dd>
                            </div>

                            <div>
                                <dt className="text-slate-500">
                                    Exercise ID
                                </dt>
                                <dd className="font-medium">
                                    #{data.exercise_id}
                                </dd>
                            </div>

                            <div>
                                <dt className="text-slate-500">
                                    Nhiệm vụ còn lại
                                </dt>
                                <dd className="font-medium">
                                    {Math.max(
                                        0,
                                        data.total_missions -
                                            data.completed_missions,
                                    )}
                                </dd>
                            </div>

                            <div>
                                <dt className="text-slate-500">
                                    Trạng thái
                                </dt>
                                <dd className="font-medium">
                                    {data.total_missions === 0
                                        ? 'Chưa khởi tạo nhiệm vụ'
                                        : data.completed_missions ===
                                            data.total_missions
                                            ? 'Hoàn thành'
                                            : 'Chưa hoàn thành'}
                                </dd>
                            </div>
                        </dl>
                    </div>

                    <p className="text-xs text-slate-500">
                        Báo cáo sử dụng kết quả nhiệm vụ BLUE đã
                        được xác thực. Tỷ lệ hoàn thành không phải
                        điểm thi đấu hoặc điểm đánh giá năng lực.
                    </p>
                </>
            )}
        </section>
    )
}