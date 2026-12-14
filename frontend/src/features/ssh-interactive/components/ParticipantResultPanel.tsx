import { useEffect, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    ClipboardCheck,
    LoaderCircle,
    RefreshCw,
} from 'lucide-react'

import type {
    SshSession,
    SshInteractiveResult,
} from '../sshInteractive.types'

import {
    getSshMyResult,
} from '../sshInteractiveService'

interface Props {
    session: SshSession
}

type ResultState =
    | {
        requestKey: string
        status: 'AVAILABLE'
        result: SshInteractiveResult
    }
    | {
        requestKey: string
        status: 'NOT_AVAILABLE'
    }
    | {
        requestKey: string
        status: 'ERROR'
        message: string
    }

function validResult(
    result: SshInteractiveResult,
    sessionId: string,
    role: 'RED' | 'BLUE',
): boolean {
    if (
        !result ||
        result.sessionId !== sessionId ||
        result.participantRole !== role ||
        typeof result.id !== 'string' ||
        result.id.length === 0 ||
        !Number.isSafeInteger(result.actorId) ||
        result.actorId <= 0 ||
        !Number.isFinite(result.score) ||
        result.score < 0 ||
        !Number.isSafeInteger(result.revision) ||
        result.revision < 0 ||
        !Number.isSafeInteger(result.rubricVersion) ||
        result.rubricVersion <= 0 ||
        typeof result.evaluatedAt !== 'string' ||
        !Number.isFinite(Date.parse(result.evaluatedAt))
    ) {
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

    if (
        result.maxScore !== 100 ||
        result.score > result.maxScore
    ) {
        return false
    }

    if (result.status === 'FINALIZED') {
        return (
            typeof result.finalizedAt === 'string' &&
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
            result.status === 'PENDING_REVIEW' ||
            result.status === 'READY'
        ) &&
        result.finalizedAt === null &&
        result.finalizedBy === null
    )
}

function formatDate(value: string): string {
    return new Date(value).toLocaleString()
}

export default function ParticipantResultPanel({
    session,
}: Props) {
    const sessionId = session.sessionId
    const role = session.accessRole
    const revision = session.revision

    const allowed =
        (role === 'RED' || role === 'BLUE') &&
        session.status === 'FINISHED' &&
        session.simulated

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const [state, setState] =
        useState<ResultState | null>(null)

    const requestKey =
        `${sessionId}:${role}:${revision}:${refreshVersion}`

    useEffect(() => {
        if (
            !allowed ||
            (role !== 'RED' && role !== 'BLUE')
        ) {
            return
        }

        const controller = new AbortController()
        const participantRole = role

        async function load() {
            try {
                const result = await getSshMyResult(
                    sessionId,
                    controller.signal,
                )

                if (controller.signal.aborted) return

                if (!validResult(
                    result,
                    sessionId,
                    participantRole,
                )) {
                    throw new Error(
                        'Unexpected result contract.',
                    )
                }

                setState({
                    requestKey,
                    status: 'AVAILABLE',
                    result,
                })
            } catch (cause) {
                if (controller.signal.aborted) return

                if (
                    isAxiosError(cause) &&
                    cause.response?.status === 404
                ) {
                    setState({
                        requestKey,
                        status: 'NOT_AVAILABLE',
                    })

                    return
                }

                setState({
                    requestKey,
                    status: 'ERROR',
                    message:
                        'Unable to load or validate your assessment result.',
                })
            }
        }

        void load()

        return () => controller.abort()

    }, [
        allowed,
        sessionId,
        role,
        requestKey,
    ])

    if (!allowed) return null

    const current =
        state?.requestKey === requestKey
            ? state
            : null

    const loading = current === null

    const result =
        current?.status === 'AVAILABLE'
            ? current.result
            : null

    const finalized =
        result?.status === 'FINALIZED'

    const statusDescription =
        result?.status === 'FINALIZED'
            ? 'Official finalized assessment.'
            : result?.status === 'READY'
                ? 'Awaiting final confirmation.'
                : result?.status === 'PENDING_REVIEW'
                    ? 'Manual review is not complete.'
                    : 'Provisional result. Final score unavailable.'

    return (
        <section className="space-y-4 rounded-xl border bg-white p-5">
            <header className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                    <div className={
                        'rounded-xl p-3 ' +
                        (role === 'RED'
                            ? 'bg-red-50 text-red-700'
                            : 'bg-blue-50 text-blue-700')
                    }>
                        <ClipboardCheck size={24} />
                    </div>

                    <div>
                        <h2 className="font-bold text-slate-900">
                            My Assessment Result
                        </h2>

                        <p className="text-sm text-slate-500">
                            {role} participant assessment
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    disabled={loading}
                    onClick={() =>
                        setRefreshVersion(value => value + 1)
                    }
                    className="inline-flex items-center gap-2 rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                >
                    <RefreshCw size={15} />
                    Refresh result
                </button>
            </header>

            {loading && (
                <div
                    role="status"
                    className="flex items-center gap-2 rounded-lg bg-slate-50 p-5 text-sm text-slate-500"
                >
                    <LoaderCircle
                        size={18}
                        className="animate-spin"
                    />
                    Loading assessment result...
                </div>
            )}

            {current?.status === 'NOT_AVAILABLE' && (
                <div
                    role="status"
                    className="rounded-lg border border-dashed p-5"
                >
                    <h3 className="font-semibold text-slate-800">
                        Assessment result not available
                    </h3>

                    <p className="mt-2 text-sm text-slate-500">
                        The result may not have been generated
                        yet, or the resource is unavailable.
                        Refresh to check again.
                    </p>
                </div>
            )}

            {current?.status === 'ERROR' && (
                <div
                    role="alert"
                    className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700"
                >
                    {current.message}
                </div>
            )}

            {result && (
                <>
                    <div className="rounded-xl border bg-slate-50 p-5">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                            <p className="text-sm text-slate-500">
                                {role === 'BLUE'
                                    ? 'Provisional Normalized Score'
                                    : finalized
                                        ? 'Final Assessment Score'
                                        : 'Current Assessment Score'}
                            </p>

                            <span className={
                                'rounded-full px-3 py-1 text-xs font-medium ' +
                                (finalized
                                    ? 'bg-emerald-100 text-emerald-700'
                                    : 'bg-amber-100 text-amber-800')
                            }>
                                {result.status}
                            </span>
                        </div>

                        <div className="mt-4 flex items-baseline gap-2">
                            <span className="text-4xl font-bold text-slate-900">
                                {result.score.toFixed(2)}
                            </span>

                            <span className="text-sm text-slate-500">
                                {role === 'RED'
                                    ? '/ 100'
                                    : '/ 100 (provisional)'}
                            </span>
                        </div>

                        {role === 'RED' && (
                            <div
                                role="progressbar"
                                aria-label="Current assessment score"
                                aria-valuemin={0}
                                aria-valuemax={100}
                                aria-valuenow={result.score}
                                className="mt-4 h-2 overflow-hidden rounded-full bg-slate-200"
                            >
                                <div
                                    className={
                                        'h-full rounded-full ' +
                                        (finalized
                                            ? 'bg-emerald-600'
                                            : 'bg-amber-500')
                                    }
                                    style={{
                                        width: `${result.score}%`,
                                    }}
                                />
                            </div>
                        )}

                        <p className="mt-3 text-sm text-slate-600">
                            {statusDescription}
                        </p>

                        {role === 'BLUE' && (
                            <p className="mt-2 text-xs text-slate-500">
                                Score normalization and BLUE
                                finalization are not supported.
                            </p>
                        )}
                    </div>

                    <dl className="grid gap-3 sm:grid-cols-2">
                        <div className="rounded-lg border p-3">
                            <dt className="text-xs text-slate-500">
                                Rubric version
                            </dt>

                            <dd className="mt-1 font-semibold">
                                {result.rubricVersion}
                            </dd>
                        </div>

                        <div className="rounded-lg border p-3">
                            <dt className="text-xs text-slate-500">
                                Result revision
                            </dt>

                            <dd className="mt-1 font-semibold">
                                {result.revision}
                            </dd>
                        </div>

                        <div className="rounded-lg border p-3">
                            <dt className="text-xs text-slate-500">
                                Evaluated at
                            </dt>

                            <dd className="mt-1 text-sm">
                                {formatDate(result.evaluatedAt)}
                            </dd>
                        </div>

                        {finalized && result.finalizedAt && (
                            <div className="rounded-lg border p-3">
                                <dt className="text-xs text-slate-500">
                                    Finalized at
                                </dt>

                                <dd className="mt-1 text-sm">
                                    {formatDate(result.finalizedAt)}
                                </dd>
                            </div>
                        )}
                    </dl>
                </>
            )}

            <p className="text-xs text-slate-500">
                Read-only result from the educational
                simulation. Refreshing does not trigger
                scoring, aggregation or finalization.
            </p>
        </section>
    )
}