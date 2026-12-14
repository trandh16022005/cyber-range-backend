import { useRef, useState } from 'react'

import { isAxiosError } from 'axios'

import {
    CheckCircle2,
    Circle,
    Clock,
    Database,
    LoaderCircle,
    Play,
    Settings,
    XCircle,
} from 'lucide-react'

import type {
    SshSession,
    SshDatasetStatus,
} from '../sshInteractive.types'

import {
    initializeSshDataset,
    markSshSessionReady,
    startSshSession,
    cancelSshSession,
} from '../sshInteractiveService'

type LifecycleAction =
    | 'INITIALIZE'
    | 'READY'
    | 'START'
    | 'CANCEL'

interface Props {
    session: SshSession
    dataset: SshDatasetStatus | null
    loading: boolean
    onRefresh: () => void
}

function getErrorMessage(error: unknown): string {
    if (isAxiosError(error)) {
        switch (error.response?.status) {
            case 401:
                return 'Authentication expired. Please sign in again.'
            case 403:
                return 'You are not authorized to manage this session.'
            case 404:
                return 'Session or lifecycle endpoint is unavailable.'
            case 409:
                return 'Session state or revision has changed. Refresh before retrying.'
            case 400:
                return 'The lifecycle request was rejected.'
        }
    }

    return 'The operation could not be confirmed. Refresh before retrying.'
}

export default function ManagerLifecyclePanel({
    session,
    dataset,
    loading,
    onRefresh,
}: Props) {
    const operationLock = useRef(false)

    const [operation, setOperation] =
        useState<LifecycleAction | null>(null)

    const [requiresRefresh, setRequiresRefresh] =
        useState(false)

    const [error, setError] = useState('')

    const allowed =
        session.accessRole === 'MANAGER' &&
        session.simulated === true

    if (!allowed) return null

    const status = session.status

    const validRevision =
        Number.isSafeInteger(session.revision) &&
        session.revision >= 0 &&
        session.revision < Number.MAX_SAFE_INTEGER

    const datasetMatches =
        dataset?.sessionId === session.sessionId &&
        dataset.simulated === true &&
        dataset.revision === session.revision &&
        dataset.sessionStatus === status

    const baselineConfirmed =
        datasetMatches &&
        dataset?.initialized === true &&
        dataset.expectedObservationCount === 10000 &&
        dataset.observationCount >=
            dataset.expectedObservationCount

    const busy =
        loading ||
        operation !== null ||
        requiresRefresh ||
        !validRevision

    const canInitialize =
        !busy &&
        status === 'CREATED' &&
        datasetMatches &&
        dataset?.initialized === false &&
        dataset.observationCount === 0

    const canReady =
        !busy &&
        status === 'CREATED' &&
        baselineConfirmed

    const canStart =
        !busy &&
        status === 'READY' &&
        baselineConfirmed

    const canCancel =
        !busy &&
        (status === 'CREATED' || status === 'READY')

    const eligibility: Record<LifecycleAction, boolean> = {
        INITIALIZE: canInitialize,
        READY: canReady,
        START: canStart,
        CANCEL: canCancel,
    }

    async function execute(action: LifecycleAction) {
        if (
            operationLock.current ||
            !allowed ||
            !eligibility[action]
        ) {
            return
        }

        if (
            action === 'START' &&
            !window.confirm(
                'Start the 20-minute simulated training session?',
            )
        ) {
            return
        }

        if (
            action === 'CANCEL' &&
            !window.confirm(
                'Cancel this training session? This action cannot be undone.',
            )
        ) {
            return
        }

        operationLock.current = true
        setOperation(action)
        setError('')

        const request = {
            expectedRevision: session.revision,
        }

        let completed = false

        try {
            if (action === 'INITIALIZE') {
                const response =
                    await initializeSshDataset(session.sessionId)

                if (
                    !response ||
                    response.sessionId !== session.sessionId ||
                    response.simulated !== true ||
                    response.sessionStatus !== 'CREATED' ||
                    response.revision !== session.revision ||
                    response.initialized !== true ||
                    response.expectedObservationCount !== 10000 ||
                    response.observationCount !== 10000
                ) {
                    throw new Error(
                        'Unexpected dataset initialization response.',
                    )
                }
            } else {
                let response: SshSession

                if (action === 'READY') {
                    response = await markSshSessionReady(
                        session.sessionId,
                        request,
                    )
                } else if (action === 'START') {
                    response = await startSshSession(
                        session.sessionId,
                        request,
                    )
                } else {
                    response = await cancelSshSession(
                        session.sessionId,
                        request,
                    )
                }

                const expectedStatus =
                    action === 'READY'
                        ? 'READY'
                        : action === 'START'
                            ? 'RUNNING'
                            : 'CANCELLED'

                if (
                    !response ||
                    response.sessionId !== session.sessionId ||
                    response.exerciseId !== session.exerciseId ||
                    response.accessRole !== 'MANAGER' ||
                    response.simulated !== true ||
                    response.status !== expectedStatus ||
                    response.revision !== session.revision + 1
                ) {
                    throw new Error(
                        'Unexpected lifecycle response scope.',
                    )
                }
            }

            completed = true
        } catch (cause) {
            setError(getErrorMessage(cause))
        } finally {
            setRequiresRefresh(true)
            operationLock.current = false
            setOperation(null)
        }

        if (completed) {
            onRefresh()
        }
    }

    const steps = [
        {
            title: 'Initialize Dataset',
            description: 'Prepare synthetic learning observations.',
            completed: baselineConfirmed,
            current: status === 'CREATED' && !baselineConfirmed,
        },
        {
            title: 'Mark Ready',
            description: 'Validate session preparation.',
            completed:
                status === 'READY' ||
                status === 'RUNNING' ||
                status === 'FINISHED',
            current: status === 'CREATED' && baselineConfirmed,
        },
        {
            title: 'Start Training Session',
            description: `${session.durationSeconds / 60} minutes.`,
            completed:
                status === 'RUNNING' ||
                status === 'FINISHED',
            current: status === 'READY',
        },
        {
            title: 'Complete Session',
            description: 'Completion is managed by the server.',
            completed: status === 'FINISHED',
            current: status === 'RUNNING',
        },
    ]

    return (
        <section className="space-y-5 rounded-xl border bg-white p-5">
            <div className="flex items-center gap-3">
                <Settings size={22} className="text-blue-600" />
                <div>
                    <h3 className="font-semibold text-slate-900">
                        Session Lifecycle Controls
                    </h3>
                    <p className="text-sm text-slate-500">
                        Manage the simulated training session.
                    </p>
                </div>
            </div>

            <div className="grid gap-3 md:grid-cols-2">
                {steps.map(step => (
                    <div
                        key={step.title}
                        className="flex gap-3 rounded-lg border p-3"
                    >
                        {step.completed ? (
                            <CheckCircle2
                                size={20}
                                className="shrink-0 text-emerald-600"
                            />
                        ) : step.current ? (
                            <Clock
                                size={20}
                                className="shrink-0 text-blue-600"
                            />
                        ) : (
                            <Circle
                                size={20}
                                className="shrink-0 text-slate-400"
                            />
                        )}

                        <div>
                            <p className="text-sm font-medium">
                                {step.title}
                            </p>
                            <p className="mt-1 text-xs text-slate-500">
                                {step.description}
                            </p>
                        </div>
                    </div>
                ))}
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
                <button
                    type="button"
                    disabled={!canInitialize}
                    onClick={() => void execute('INITIALIZE')}
                    className="flex items-center justify-center gap-2 rounded-lg border px-4 py-3 text-sm font-medium hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
                >
                    <Database size={16} />
                    Initialize Dataset
                </button>

                <button
                    type="button"
                    disabled={!canReady}
                    onClick={() => void execute('READY')}
                    className="flex items-center justify-center gap-2 rounded-lg border px-4 py-3 text-sm font-medium hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-40"
                >
                    <CheckCircle2 size={16} />
                    Mark Ready
                </button>

                <button
                    type="button"
                    disabled={!canStart}
                    onClick={() => void execute('START')}
                    className="flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-3 text-sm font-medium text-white disabled:cursor-not-allowed disabled:opacity-40"
                >
                    <Play size={16} />
                    Start Session
                </button>

                <button
                    type="button"
                    disabled={!canCancel}
                    onClick={() => void execute('CANCEL')}
                    className="flex items-center justify-center gap-2 rounded-lg border border-red-200 px-4 py-3 text-sm font-medium text-red-700 disabled:cursor-not-allowed disabled:opacity-40"
                >
                    <XCircle size={16} />
                    Cancel Session
                </button>
            </div>

            {operation && (
                <div
                    role="status"
                    className="flex items-center gap-2 text-sm text-blue-700"
                >
                    <LoaderCircle
                        size={16}
                        className="animate-spin"
                    />
                    Processing {operation.toLowerCase()}...
                </div>
            )}

            {error && (
                <div
                    role="alert"
                    className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {requiresRefresh && !operation && (
                <button
                    type="button"
                    disabled={loading}
                    onClick={onRefresh}
                    className="rounded-lg border px-4 py-2 text-sm font-medium disabled:cursor-not-allowed disabled:opacity-40"
                >
                    Refresh session state
                </button>
            )}

            {!baselineConfirmed &&
                datasetMatches &&
                dataset &&
                dataset.observationCount > 0 && (
                    <p className="text-sm text-amber-700">
                        Dataset integrity is not confirmed.
                        Ready and Start remain unavailable.
                    </p>
                )}

            <p className="text-xs text-slate-500">
                Session transitions are validated by the backend.
                All operations are limited to simulated training data.
            </p>
        </section>
    )
}