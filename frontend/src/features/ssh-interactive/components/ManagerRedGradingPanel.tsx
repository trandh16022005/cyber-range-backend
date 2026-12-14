import { useEffect, useState } from 'react'

import {
    ClipboardCheck,
    Lock,
    RefreshCw,
} from 'lucide-react'

import type {
    SshSession,
    SshRedReview,
    SshRedGrade,
    SshRedGradeRequest,
} from '../sshInteractive.types'

import {
    getSshManagerRedGrades,
    gradeSshRedReport,
} from '../sshInteractiveService'

import { useManagerAssessment } from './ManagerAssessmentContext'

interface Props {
    session: SshSession
    actorId: number
    reports: SshRedReview[]
}

interface GradeState {
    requestKey: string
    grades: SshRedGrade[]
    error: string | null
}

const RUBRIC = [
    {
        key: 'findingsPoints',
        label: 'Findings Quality',
        maximum: 30,
    },
    {
        key: 'riskPoints',
        label: 'Risk Analysis',
        maximum: 25,
    },
    {
        key: 'recommendationPoints',
        label: 'Defensive Recommendation',
        maximum: 25,
    },
] as const

const COMPLETION_POINTS = 20

const initialDraft: SshRedGradeRequest = {
    findingsPoints: 0,
    riskPoints: 0,
    recommendationPoints: 0,
    comment: '',
}

function validGrade(grade: SshRedGrade): boolean {
    const validPoints = (
        value: number,
        maximum: number,
    ) =>
        Number.isInteger(value) &&
        value >= 0 &&
        value <= maximum

    return (
        grade.rubricVersion === 1 &&
        grade.completionPoints === COMPLETION_POINTS &&
        validPoints(grade.findingsPoints, 30) &&
        validPoints(grade.riskPoints, 25) &&
        validPoints(grade.recommendationPoints, 25) &&
        grade.totalPoints ===
            grade.completionPoints +
            grade.findingsPoints +
            grade.riskPoints +
            grade.recommendationPoints
    )
}

// ==========================================
// INDIVIDUAL REPORT GRADING PREVIEW
// ==========================================

function ReportGradeEditor({
    report,
    grade,
    writable,
}: {
    report: SshRedReview
    grade: SshRedGrade | null
    writable: boolean
}) {
    const assessment = useManagerAssessment()
    const [draft, setDraft] =
        useState<SshRedGradeRequest>(initialDraft)

    const editable =
        report.status === 'SUBMITTED' &&
        grade === null &&
        writable

    const manualPoints =
        draft.findingsPoints +
        draft.riskPoints +
        draft.recommendationPoints

    const estimatedTotal =
        COMPLETION_POINTS + manualPoints

    const validDraft =
        RUBRIC.every(item =>
            Number.isInteger(draft[item.key]) &&
            draft[item.key] >= 0 &&
            draft[item.key] <= item.maximum,
        ) &&
        draft.comment.trim().length > 0 &&
        draft.comment.length <= 4000

    return (
        <article className="space-y-4 rounded-xl border border-slate-200 p-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
                <div>
                    <h5 className="font-semibold text-slate-900">
                        {report.caseCode}
                    </h5>

                    <p className="mt-1 text-xs text-slate-500">
                        Report revision: {report.revision}
                    </p>
                </div>

                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold">
                    {report.status}
                </span>
            </div>

            <details className="rounded-lg bg-slate-50 p-3">
                <summary className="cursor-pointer text-sm font-medium">
                    Read submitted report
                </summary>

                <div className="mt-3 space-y-3">
                    <div>
                        <p className="text-sm font-semibold">
                            Findings
                        </p>

                        <p className="mt-1 whitespace-pre-wrap break-words text-sm">
                            {report.findings ?? 'Not available'}
                        </p>
                    </div>

                    <div>
                        <p className="text-sm font-semibold">
                            Defensive Recommendation
                        </p>

                        <p className="mt-1 whitespace-pre-wrap break-words text-sm">
                            {report.recommendation ?? 'Not available'}
                        </p>
                    </div>
                </div>
            </details>

            {grade ? (
                <div className="space-y-3 rounded-lg border border-emerald-200 bg-emerald-50 p-4">
                    <div className="flex items-center justify-between">
                        <p className="font-semibold text-emerald-800">
                            Recorded report grade
                        </p>

                        <p className="text-xl font-bold text-emerald-700">
                            {grade.totalPoints} / 100
                        </p>
                    </div>

                    <dl className="space-y-2 text-sm">
                        <div className="flex justify-between">
                            <dt>Report Completion</dt>
                            <dd>{grade.completionPoints} / 20</dd>
                        </div>

                        {RUBRIC.map(item => (
                            <div
                                key={item.key}
                                className="flex justify-between gap-2"
                            >
                                <dt>{item.label}</dt>
                                <dd>
                                    {grade[item.key]} / {item.maximum}
                                </dd>
                            </div>
                        ))}
                    </dl>

                    <div className="border-t border-emerald-200 pt-3">
                        <p className="text-sm font-semibold">
                            Reviewer Comment
                        </p>

                        <p className="mt-1 whitespace-pre-wrap break-words text-sm">
                            {grade.comment}
                        </p>
                    </div>

                    <p className="text-xs text-slate-600">
                        Reviewer #{grade.reviewerId}
                        {' · '}
                        Rubric v{grade.rubricVersion}
                        {' · '}
                        {new Date(grade.reviewedAt).toLocaleString()}
                    </p>

                    <p className="text-xs text-slate-600">
                        This is an individual report grade,
                        not the finalized participant result.
                    </p>
                </div>
            ) : editable ? (
                <div className="space-y-4">
                    <div className="flex justify-between rounded-lg bg-slate-50 p-3 text-sm">
                        <span>Report Completion (automatic)</span>

                        <strong>20 / 20</strong>
                    </div>

                    {RUBRIC.map(item => (
                        <label
                            key={item.key}
                            className="block space-y-2"
                        >
                            <span className="flex justify-between gap-2 text-sm font-medium">
                                {item.label}

                                <span>
                                    {draft[item.key]} / {item.maximum}
                                </span>
                            </span>

                            <input
                                type="range"
                                min={0}
                                max={item.maximum}
                                step={1}
                                value={draft[item.key]}
                                onChange={event => {
                                    const value = Number(
                                        event.target.value,
                                    )

                                    setDraft(previous => ({
                                        ...previous,
                                        [item.key]: value,
                                    }))
                                }}
                                className="w-full accent-blue-600"
                            />
                        </label>
                    ))}

                    <label className="block space-y-2">
                        <span className="text-sm font-medium">
                            Reviewer Comment
                        </span>

                        <textarea
                            rows={4}
                            maxLength={4000}
                            value={draft.comment}
                            onChange={event =>
                                setDraft(previous => ({
                                    ...previous,
                                    comment: event.target.value,
                                }))
                            }
                            placeholder="Explain the assessment..."
                            className="w-full rounded-lg border p-3 text-sm"
                        />

                        <span className="block text-right text-xs text-slate-500">
                            {draft.comment.length} / 4000
                        </span>
                    </label>

                    <div className="flex flex-wrap items-center justify-between gap-3 rounded-lg bg-slate-50 p-4">
                        <div>
                            <p className="text-xs text-slate-500">
                                Estimated report score
                            </p>

                            <p className="text-2xl font-bold text-slate-900">
                                {estimatedTotal} / 100
                            </p>

                            <p className="text-xs text-slate-500">
                                Manual points: {manualPoints} / 80
                            </p>
                        </div>

                        <button
                            type="button"
                             disabled={
                                 !validDraft ||
                                 !editable ||
                                 assessment.busy ||
                                 assessment.loading ||
                                 !!assessment.error
                             }
                             onClick={() => {
                                 if (
                                     !validDraft ||
                                     !editable ||
                                     assessment.busy ||
                                     assessment.loading ||
                                     assessment.error
                                 ) return

                                 if (!window.confirm(
                                     'Submit this report grade? Recorded grades cannot be edited.',
                                 )) return

                                 void assessment.execute(async () => {
                                     const saved = await gradeSshRedReport(
                                         report.sessionId,
                                         report.id,
                                         {
                                             ...draft,
                                             comment: draft.comment.trim(),
                                         },
                                     )

                                     if (
                                         saved.sessionId !== report.sessionId ||
                                         saved.actorId !== report.actorId ||
                                         saved.reviewId !== report.id ||
                                         saved.caseCode !== report.caseCode ||
                                         !validGrade(saved)
                                     ) {
                                         throw new Error('Invalid grade response')
                                     }
                                 })
                             }}
                             className="flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm text-white disabled:cursor-not-allowed disabled:opacity-40"
                        >
                            <Lock size={15} />
                            Submit Grade
                        </button>
                    </div>

                    <p className="text-xs text-slate-500">
                        {validDraft
                            ? 'Grading input is valid.'
                            : 'Complete the rubric and reviewer comment.'}
                        {' '}
                        Grades are recorded only after server confirmation.
                    </p>
                </div>
            ) : (
                <p role="alert" className="rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
                    Recorded grade unavailable or inconsistent.
                    Refresh the report and grade data.
                </p>
            )}
        </article>
    )
}

// ==========================================
// MANAGER RED GRADING PANEL
// ==========================================

export default function ManagerRedGradingPanel({
    session,
    actorId,
    reports,
}: Props) {
    const { sessionId, revision } = session
    const assessment = useManagerAssessment()

    const writable =
        assessment.sessionId === sessionId &&
        assessment.sessionRevision === revision &&
        !assessment.loading &&
        !assessment.error &&
        !assessment.results.some(item =>
            item.actorId === actorId &&
            item.status === 'FINALIZED',
        )

    const allowed =
        session.accessRole === 'MANAGER' &&
        session.status === 'FINISHED' &&
        session.simulated &&
        Number.isSafeInteger(actorId) &&
        actorId > 0

    const reportsValid = reports.every(report =>
        report.sessionId === sessionId &&
        report.actorId === actorId &&
        (
            report.status === 'SUBMITTED' ||
            report.status === 'REVIEWED'
        ),
    ) &&
        new Set(reports.map(report => report.id)).size ===
            reports.length

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const [state, setState] =
        useState<GradeState | null>(null)

    const requestKey =
        `${sessionId}:${actorId}:${revision}:${refreshVersion}:${assessment.operationVersion}`

    const ready =
        allowed &&
        reportsValid &&
        state?.requestKey === requestKey

    const grades = ready ? state.grades : []
    const error = ready ? state.error : null

    useEffect(() => {
        if (!allowed || !reportsValid) {
            return
        }

        const controller = new AbortController()

        getSshManagerRedGrades(
            sessionId,
            actorId,
            controller.signal,
        )
            .then(items => {
                if (controller.signal.aborted) return

                const valid = items.every(item =>
                    item.sessionId === sessionId &&
                    item.actorId === actorId &&
                    validGrade(item),
                )

                const uniqueReviews =
                    new Set(items.map(item => item.reviewId))

                if (
                    !valid ||
                    uniqueReviews.size !== items.length
                ) {
                    throw new Error('Invalid grade response')
                }

                setState({
                    requestKey,
                    grades: items,
                    error: null,
                })
            })
            .catch(() => {
                if (!controller.signal.aborted) {
                    setState({
                        requestKey,
                        grades: [],
                        error: 'Unable to load recorded grades.',
                    })
                }
            })

        return () => controller.abort()
    }, [
        allowed,
        reportsValid,
        sessionId,
        actorId,
        requestKey,
    ])

    if (!allowed) return null

    const gradeByReview = new Map(
        grades.map(grade => [grade.reviewId, grade]),
    )

    const consistent =
        reportsValid &&
        grades.every(grade =>
            reports.some(report =>
                report.id === grade.reviewId &&
                report.caseCode === grade.caseCode &&
                report.status === 'REVIEWED',
            ),
        ) &&
        reports.every(report =>
            report.status !== 'REVIEWED' ||
            gradeByReview.has(report.id),
        )

    return (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h4 className="flex items-center gap-2 font-semibold text-slate-900">
                        <ClipboardCheck size={20} />
                        RED Report Grading
                    </h4>

                    <p className="mt-1 text-xs text-slate-500">
                        Actor #{actorId} · Rubric v1
                    </p>
                </div>

                <button
                    type="button"
                    disabled={assessment.busy || (!ready && reportsValid)}
                    onClick={() =>
                        setRefreshVersion(value => value + 1)
                    }
                    className="flex items-center gap-2 rounded-lg border px-3 py-2 text-xs disabled:opacity-50"
                >
                    <RefreshCw size={14} />
                    Refresh grades
                </button>
            </div>

            <p className="flex items-start gap-2 rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
                <Lock size={16} className="mt-0.5 shrink-0" />
                Grade submitted reports using the approved rubric.
                Recorded grades cannot be edited.
            </p>

            {!reportsValid ? (
                <p role="alert" className="text-sm text-red-600">
                    Report scope mismatch.
                </p>
            ) : !ready ? (
                <p className="text-sm text-slate-500">
                    Loading recorded grades...
                </p>
            ) : error ? (
                <p role="alert" className="text-sm text-red-600">
                    {error}
                </p>
            ) : !consistent ? (
                <p role="alert" className="text-sm text-amber-700">
                    Reports and grades are out of sync.
                    Refresh participant reports before continuing.
                </p>
            ) : (
                <>
                    <div className="grid gap-3 sm:grid-cols-3">
                        {[
                            ['Submitted reports', reports.length],
                            ['Recorded grades', grades.length],
                            ['Awaiting grading', reports.filter(
                                report => report.status === 'SUBMITTED',
                            ).length],
                        ].map(([label, value]) => (
                            <div
                                key={label}
                                className="rounded-lg bg-slate-50 p-3"
                            >
                                <p className="text-xs text-slate-500">
                                    {label}
                                </p>

                                <p className="mt-1 text-xl font-bold">
                                    {value}
                                </p>
                            </div>
                        ))}
                    </div>

                    {reports.map(report => (
                        <ReportGradeEditor
                            key={`${sessionId}:${actorId}:${report.id}:${report.revision}`}
                            report={report}
                            writable={writable}
                            grade={gradeByReview.get(report.id) ?? null}
                        />
                    ))}

                    {reports.length === 0 && (
                        <p className="text-sm text-slate-500">
                            No submitted reports available for grading.
                        </p>
                    )}
                </>
            )}
        </section>
    )
}