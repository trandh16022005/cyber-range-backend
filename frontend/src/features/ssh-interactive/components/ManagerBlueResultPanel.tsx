
import {
    ClipboardCheck,
    RefreshCw,
    ShieldCheck,
    Lock,
} from 'lucide-react'

import type {
    SshSession,
    SshInteractiveResult,
} from '../sshInteractive.types'

import {
    useManagerAssessment,
} from './ManagerAssessmentContext'

interface Props {
    session: SshSession
    actorId: number
}



function validBlueResult(
    result: SshInteractiveResult,
): boolean {
    return (
        result.participantRole === 'BLUE' &&
        result.status === 'PROVISIONAL' &&
        typeof result.score === 'number' &&
        Number.isFinite(result.score) &&
        result.score >= 0 &&
        result.maxScore === 100 &&
        result.score <= 100 &&
        Number.isSafeInteger(result.rubricVersion) &&
        result.rubricVersion > 0 &&
        Number.isSafeInteger(result.revision) &&
        result.revision >= 0 &&
        result.finalizedAt === null &&
        result.finalizedBy === null &&
        typeof result.evaluatedAt === 'string' &&
        Number.isFinite(Date.parse(result.evaluatedAt))
    )
}

export default function ManagerBlueResultPanel({
    session,
    actorId,
}: Props) {
    const { sessionId, revision } = session

    const allowed =
        session.accessRole === 'MANAGER' &&
        session.status === 'FINISHED' &&
        session.simulated &&
        Number.isSafeInteger(actorId) &&
        actorId > 0

    const assessment = useManagerAssessment()

    const scopeMatches =
        assessment.sessionId === sessionId &&
        assessment.sessionRevision === revision

    const ready =
        allowed &&
        scopeMatches &&
        !assessment.loading

    const current = ready
        ? assessment.results.find(
            item =>
                item.sessionId === sessionId &&
                item.actorId === actorId,
        ) ?? null
        : null

    const contractValid =
        current === null || validBlueResult(current)

    const error = ready
        ? assessment.error ||
            (!contractValid
                ? 'Invalid participant result contract.'
                : null)
        : null

    const result =
        ready && !error && contractValid
            ? current
            : null

    if (!allowed) {
        return null
    }

    // ======================================
    // READ-ONLY ASSESSMENT VIEWER
    // ======================================

    return (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h4 className="flex items-center gap-2 font-semibold text-slate-900">
                        <ClipboardCheck size={20} />
                        BLUE Assessment Result
                    </h4>

                    <p className="mt-1 text-xs text-slate-500">
                        Actor #{actorId}
                    </p>
                </div>

                <button
                    type="button"
                    disabled={!ready}
                    onClick={assessment.refresh}
                    className="flex items-center gap-2 rounded-lg border px-3 py-2 text-xs disabled:opacity-50"
                >
                    <RefreshCw size={14} />
                    Refresh result
                </button>
            </div>

            <div className="flex items-start gap-2 rounded-lg bg-blue-50 p-3 text-sm text-blue-800">
                <ShieldCheck
                    size={18}
                    className="mt-0.5 shrink-0"
                />

                <p>
                    This assessment uses simulated training data.
                    BLUE scores are provisional and are not
                    finalized participant grades.
                </p>
            </div>

            {!ready ? (
                <p
                    role="status"
                    className="text-sm text-slate-500"
                >
                    Loading assessment result...
                </p>
            ) : error ? (
                <p
                    role="alert"
                    className="rounded-lg bg-red-50 p-3 text-sm text-red-700"
                >
                    {error}
                </p>
            ) : !result ? (
                <div className="rounded-lg border border-dashed p-5">
                    <p className="font-medium text-slate-700">
                        No stored assessment result
                    </p>

                    <p className="mt-2 text-sm text-slate-500">
                        This participant does not have a stored
                        assessment result yet. An absent result
                        must not be interpreted as zero points.
                    </p>
                </div>
            ) : (
                <>
                    <div className="grid gap-3 sm:grid-cols-2">
                        <div className="rounded-xl border border-blue-200 bg-blue-50 p-4">
                            <p className="text-xs font-medium text-blue-700">
                                Provisional Normalized Score
                            </p>

                            <p className="mt-2 text-3xl font-bold text-blue-800">
                                {result.score.toLocaleString(
                                    undefined,
                                    {
                                        minimumFractionDigits: 2,
                                        maximumFractionDigits: 2,
                                    },
                                )}
                            </p>

                            <p className="mt-2 text-xs text-blue-700">
                                Normalized score · Maximum 100
                            </p>
                        </div>

                        <div className="rounded-xl border border-amber-200 bg-amber-50 p-4">
                            <p className="text-xs font-medium text-amber-700">
                                Assessment Status
                            </p>

                            <p className="mt-2 font-bold text-amber-800">
                                {result.status}
                            </p>

                            <p className="mt-2 text-xs text-amber-700">
                                Not an official final grade
                            </p>
                        </div>
                    </div>

                    <dl className="grid gap-3 rounded-lg border p-4 text-sm sm:grid-cols-2">
                        <div>
                            <dt className="text-xs text-slate-500">
                                Participant role
                            </dt>

                            <dd className="mt-1 font-medium">
                                {result.participantRole}
                            </dd>
                        </div>

                        <div>
                            <dt className="text-xs text-slate-500">
                                Maximum score
                            </dt>

                            <dd className="mt-1 font-medium">
                                {result.maxScore}
                            </dd>
                        </div>

                        <div>
                            <dt className="text-xs text-slate-500">
                                Rubric version
                            </dt>

                            <dd className="mt-1 font-medium">
                                v{result.rubricVersion}
                            </dd>
                        </div>

                        <div>
                            <dt className="text-xs text-slate-500">
                                Result revision
                            </dt>

                            <dd className="mt-1 font-medium">
                                {result.revision}
                            </dd>
                        </div>

                        <div className="sm:col-span-2">
                            <dt className="text-xs text-slate-500">
                                Evaluated at
                            </dt>

                            <dd className="mt-1 font-medium">
                                {new Date(
                                    result.evaluatedAt,
                                ).toLocaleString()}
                            </dd>
                        </div>

                        <div className="sm:col-span-2">
                            <dt className="text-xs text-slate-500">
                                Result ID
                            </dt>

                            <dd className="mt-1 break-all font-mono text-xs">
                                {result.id}
                            </dd>
                        </div>
                    </dl>
                </>
            )}

            <div className="flex items-start gap-2 rounded-lg border bg-slate-50 p-3 text-sm text-slate-600">
                <Lock
                    size={16}
                    className="mt-0.5 shrink-0"
                />

                <div>
                    <p className="font-medium">
                        BLUE finalization unavailable
                    </p>

                    <p className="mt-1 text-xs">
                        BLUE scores are normalized to 100
                        but remain provisional. Finalization
                        is not supported.
                    </p>
                </div>
            </div>

            <p className="text-xs text-slate-500">
                Read-only view. Refresh retrieves stored results
                without triggering evaluation or aggregation.
            </p>
        </section>
    )
}