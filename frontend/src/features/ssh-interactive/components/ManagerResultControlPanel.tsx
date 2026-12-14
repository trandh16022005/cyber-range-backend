
import {
    Calculator,
    ClipboardCheck,
    Lock,
    RefreshCw,
} from 'lucide-react'

import type {
    SshSession,
    SshInteractiveResult,
} from '../sshInteractive.types'

import {
    useManagerAssessment,
} from './ManagerAssessmentContext'

import {
    aggregateSshParticipantResult,
    finalizeSshParticipantResult,
} from '../sshInteractiveService'

interface Props {
    session: SshSession
    actorId: number
    participantRole: 'RED' | 'BLUE'
}



function validResult(
    result: SshInteractiveResult,
    role: 'RED' | 'BLUE',
): boolean {
    const commonValid =
        result.participantRole === role &&
        typeof result.id === 'string' &&
        result.id.length > 0 &&
        Number.isFinite(result.score) &&
        result.score >= 0 &&
        Number.isSafeInteger(result.revision) &&
        result.revision >= 0 &&
        Number.isSafeInteger(result.rubricVersion) &&
        result.rubricVersion > 0 &&
        Number.isFinite(Date.parse(result.evaluatedAt))

    if (!commonValid) {
        return false
    }

    if (role === 'BLUE') {
        return (
            result.status === 'PROVISIONAL' &&
            result.maxScore === 100 &&
            result.score <= 100 &&
            result.finalizedAt === null &&
            result.finalizedBy === null
        )
    }

    const validRedScore =
        result.maxScore === 100 &&
        result.score <= result.maxScore

    if (!validRedScore) {
        return false
    }

    if (result.status === 'FINALIZED') {
        return (
            result.finalizedAt !== null &&
            Number.isFinite(Date.parse(result.finalizedAt)) &&
            Date.parse(result.finalizedAt) >=
                Date.parse(result.evaluatedAt) &&
            result.finalizedBy !== null &&
            Number.isSafeInteger(result.finalizedBy) &&
            result.finalizedBy > 0
        )
    }

    return (
        (
            result.status === 'READY' ||
            result.status === 'PENDING_REVIEW'
        ) &&
        result.finalizedAt === null &&
        result.finalizedBy === null
    )
}

export default function ManagerResultControlPanel({
    session,
    actorId,
    participantRole,
}: Props) {
    const { sessionId, revision } = session

    const allowed =
        session.accessRole === 'MANAGER' &&
        session.status === 'FINISHED' &&
        session.simulated &&
        Number.isSafeInteger(actorId) &&
        actorId > 0 &&
        (
            participantRole === 'RED' ||
            participantRole === 'BLUE'
        )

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
        current === null || validResult(current, participantRole)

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
    // CONTRACT ELIGIBILITY PREVIEW
    // ======================================

    const finalized =
        result?.status === 'FINALIZED'

    const aggregationEligible =
        ready &&
        !error &&
        !assessment.busy &&
        !finalized

    const finalizationEligible =
        ready &&
        !error &&
        !assessment.busy &&
        participantRole === 'RED' &&
        result?.status === 'READY' &&
        result.maxScore === 100

    // This is the result revision, not session revision.
    const expectedRevision =
        finalizationEligible
            ? result.revision
            : null

    let aggregationReason: string

    if (!ready || error) {
        aggregationReason =
            'A valid result query is required.'
    } else if (finalized) {
        aggregationReason =
            'Finalized results cannot be aggregated again.'
    } else if (participantRole === 'BLUE') {
        aggregationReason =
            'BLUE aggregation produces a provisional normalized score out of 100.'
    } else {
        aggregationReason =
            'RED aggregation combines completion and recorded grades.'
    }

    let finalizationReason: string

    if (participantRole === 'BLUE') {
        finalizationReason =
            'BLUE finalization is unsupported.'
    } else if (!ready || error) {
        finalizationReason =
            'A valid result query is required.'
    } else if (!result) {
        finalizationReason =
            'Aggregate the participant result first.'
    } else if (finalized) {
        finalizationReason =
            'The participant result has already been finalized.'
    } else if (result.status === 'PENDING_REVIEW') {
        finalizationReason =
            'Complete pending report reviews and aggregate again.'
    } else if (finalizationEligible) {
        finalizationReason =
            'The stored result satisfies the current READY contract.'
    } else {
        finalizationReason =
            'The result is not ready for finalization.'
    }

    // ======================================
    // READ-ONLY CONTROL PREVIEW
    // ======================================

    return (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h4 className="flex items-center gap-2 font-semibold text-slate-900">
                        <ClipboardCheck size={20} />
                        Result Aggregation &amp; Finalization
                    </h4>

                    <p className="mt-1 text-xs text-slate-500">
                        {participantRole} participant
                        {' · '}
                        Actor #{actorId}
                    </p>
                </div>

                <button
                    type="button"
                    disabled={!ready || assessment.busy}
                    onClick={assessment.refresh}
                    className="flex items-center gap-2 rounded-lg border px-3 py-2 text-xs disabled:opacity-50"
                >
                    <RefreshCw size={14} />
                    Refresh assessment
                </button>
            </div>

            <div className="flex items-start gap-2 rounded-lg bg-amber-50 p-3 text-sm text-amber-800">
                <Lock size={16} className="mt-0.5 shrink-0" />

                <p>
                    Assessment changes require server authorization.
                    Finalized results cannot be modified.
                </p>
            </div>

            {!ready ? (
                <p role="status" className="text-sm text-slate-500">
                    Loading assessment state...
                </p>
            ) : error ? (
                <p role="alert" className="text-sm text-red-600">
                    {error}
                </p>
            ) : (
                <>
                    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                        <div className="rounded-lg bg-slate-50 p-3">
                            <p className="text-xs text-slate-500">
                                Stored score
                            </p>

                            <p className="mt-2 text-xl font-bold">
                                {result
                                    ? result.score.toFixed(2)
                                    : 'Not evaluated'}
                            </p>

                            {result && (
                                <p className="mt-1 text-xs text-slate-500">
                                    {result.maxScore === null
                                        ? 'Raw points'
                                        : `Maximum: ${result.maxScore}`}
                                </p>
                            )}
                        </div>

                        <div className="rounded-lg bg-slate-50 p-3">
                            <p className="text-xs text-slate-500">
                                Result status
                            </p>

                            <p className="mt-2 font-semibold">
                                {result?.status ?? 'NOT EVALUATED'}
                            </p>
                        </div>

                        <div className="rounded-lg bg-slate-50 p-3">
                            <p className="text-xs text-slate-500">
                                Rubric version
                            </p>

                            <p className="mt-2 font-semibold">
                                {result
                                    ? `v${result.rubricVersion}`
                                    : 'Not available'}
                            </p>
                        </div>

                        <div className="rounded-lg bg-slate-50 p-3">
                            <p className="text-xs text-slate-500">
                                Result revision
                            </p>

                            <p className="mt-2 font-semibold">
                                {result?.revision ?? 'Not available'}
                            </p>
                        </div>
                    </div>

                    {result && (
                        <dl className="grid gap-3 rounded-lg border p-3 text-sm sm:grid-cols-2">
                            <div>
                                <dt className="text-xs text-slate-500">
                                    Evaluated at
                                </dt>

                                <dd className="mt-1">
                                    {new Date(
                                        result.evaluatedAt,
                                    ).toLocaleString()}
                                </dd>
                            </div>

                            <div>
                                <dt className="text-xs text-slate-500">
                                    Result ID
                                </dt>

                                <dd className="mt-1 break-all font-mono text-xs">
                                    {result.id}
                                </dd>
                            </div>
                        </dl>
                    )}

                    {finalized && result && (
                        <div className="rounded-lg border border-emerald-200 bg-emerald-50 p-4">
                            <p className="flex items-center gap-2 font-semibold text-emerald-800">
                                <Lock size={16} />
                                Finalized assessment
                            </p>

                            <p className="mt-2 text-sm text-emerald-700">
                                Finalized by actor #{result.finalizedBy}
                            </p>

                            <p className="mt-1 text-xs text-emerald-700">
                                {result.finalizedAt
                                    ? new Date(
                                        result.finalizedAt,
                                    ).toLocaleString()
                                    : 'Not available'}
                            </p>
                        </div>
                    )}
                </>
            )}

            <div className="grid gap-4 lg:grid-cols-2">
                <article className="space-y-3 rounded-lg border p-4">
                    <h5 className="flex items-center gap-2 font-semibold">
                        <Calculator size={18} />
                        Result Aggregation
                    </h5>

                    <p className="text-sm text-slate-600">
                        {aggregationReason}
                    </p>

                    <p className="text-xs font-medium text-slate-500">
                        Contract eligibility:
                        {' '}
                        {aggregationEligible
                            ? 'Eligible'
                            : 'Not eligible'}
                    </p>

                    <button
                        type="button"
                        disabled={!aggregationEligible}
                        onClick={() => {
                            if (!aggregationEligible) return

                            if (!window.confirm(
                                'Calculate and store this participant result?',
                            )) return

                            void assessment.execute(async () => {
                                const saved =
                                    await aggregateSshParticipantResult(
                                        sessionId,
                                        actorId,
                                    )

                                if (
                                    saved.sessionId !== sessionId ||
                                    saved.actorId !== actorId ||
                                    !validResult(saved, participantRole) ||
                                    saved.status === 'FINALIZED'
                                ) {
                                    throw new Error('Invalid aggregate response')
                                }
                            })
                        }}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm text-white disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        <Calculator size={15} />
                        {result
                            ? 'Recalculate Result'
                            : 'Aggregate Result'}
                    </button>
                </article>

                <article className="space-y-3 rounded-lg border p-4">
                    <h5 className="flex items-center gap-2 font-semibold">
                        <ClipboardCheck size={18} />
                        Result Finalization
                    </h5>

                    <p className="text-sm text-slate-600">
                        {finalizationReason}
                    </p>

                    <p className="text-xs font-medium text-slate-500">
                        Contract eligibility:
                        {' '}
                        {finalizationEligible
                            ? 'Eligible'
                            : 'Not eligible'}
                    </p>

                    {expectedRevision !== null && (
                        <p className="text-xs text-slate-500">
                            Expected result revision:
                            {' '}
                            {expectedRevision}
                        </p>
                    )}

                    <button
                        type="button"
                        disabled={!finalizationEligible}
                        onClick={() => {
                            if (
                                !finalizationEligible ||
                                expectedRevision === null
                            ) return

                            if (!window.confirm(
                                'Finalize this RED result permanently?',
                            )) return

                            void assessment.execute(async () => {
                                const saved =
                                    await finalizeSshParticipantResult(
                                        sessionId,
                                        actorId,
                                        { expectedRevision },
                                    )

                                if (
                                    saved.sessionId !== sessionId ||
                                    saved.actorId !== actorId ||
                                    saved.status !== 'FINALIZED' ||
                                    !validResult(saved, 'RED') ||
                                    saved.revision !== expectedRevision + 1
                                ) {
                                    throw new Error('Invalid finalized response')
                                }
                            })
                        }}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-600 px-4 py-2 text-sm text-white disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        <Lock size={15} />
                        Finalize Result
                    </button>
                </article>
            </div>

            <p className="text-xs text-slate-500">
                Results are refreshed after each operation.
                BLUE finalization remains unavailable.
            </p>
        </section>
    )
}