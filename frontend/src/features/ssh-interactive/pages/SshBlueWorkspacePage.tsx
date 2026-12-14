import { useEffect, useState } from 'react'

import {
    ShieldCheck,
    RefreshCw,
    LoaderCircle,
} from 'lucide-react'

import type {
    SshSession,
    SshBlueWorkspace,
    SshObservation,
} from '../sshInteractive.types'

import {
    getSshBlueWorkspace,
} from '../sshInteractiveService'

import {
    useSessionCountdown,
} from '../hooks/useSessionCountdown'

import BlueStatisticsCards from '../blue/BlueStatisticsCards'
import BlueObservationTable from '../blue/BlueObservationTable'
import BlueAnalysisTable from '../blue/BlueAnalysisTable'
import BlueInvestigationPanel from '../blue/BlueInvestigationPanel'
import ParticipantResultPanel from '../components/ParticipantResultPanel'

interface Props {
    session: SshSession
    synchronizedAt: number | null
}

export default function SshBlueWorkspacePage({
    session,
    synchronizedAt,
}: Props) {
    const sessionId = session.sessionId

    const [selectedEvidence, setSelectedEvidence] =
        useState<SshObservation[]>([])

    const countdown = useSessionCountdown(
        session,
        synchronizedAt,
    )

    const [workspace, setWorkspace] =
        useState<SshBlueWorkspace | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    useEffect(() => {
        const controller = new AbortController()

        async function load() {
            setLoading(true)
            setError(null)

            try {
                const result = await getSshBlueWorkspace(
                    sessionId,
                    controller.signal,
                )

                if (!controller.signal.aborted) {
                    setWorkspace(result)
                }
            } catch {
                if (!controller.signal.aborted) {
                    setWorkspace(null)

                    setError(
                        'Unable to load BLUE workspace.',
                    )
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()

    }, [
        sessionId,
        session.status,
        refreshVersion,
    ])

    const readableStatus =
        session.status === 'FINISHED' ||
        (
            session.status === 'RUNNING' &&
            countdown.remainingMillis > 0
        )

    const canViewObservations =
        session.accessRole === 'BLUE' &&
        readableStatus &&
        workspace?.capabilities.canViewObservations === true &&
        !loading &&
        !error

    const canViewStatistics =
        session.accessRole === 'BLUE' &&
        readableStatus &&
        workspace?.capabilities.canViewStatistics === true &&
        !loading &&
        !error

    const canSubmitInvestigation =
        canViewObservations &&
        session.status === 'RUNNING' &&
        countdown.remainingMillis > 0 &&
        workspace?.capabilities.canSubmitReview === true

    function toggleEvidence(observation: SshObservation) {
        if (
            !canSubmitInvestigation ||
            observation.sessionId !== sessionId
        ) return

        setSelectedEvidence(previous => {
            if (previous.some(
                item => item.recordKey === observation.recordKey,
            )) {
                return previous.filter(
                    item => item.recordKey !== observation.recordKey,
                )
            }

            if (previous.length >= 50) return previous

            return [...previous, observation]
        })
    }

    if (session.accessRole !== 'BLUE') {
        return (
            <p
                role="alert"
                className="text-sm text-red-700"
            >
                BLUE participant access required.
            </p>
        )
    }

    return (
        <section className="space-y-5">
            <header className="rounded-xl border bg-white p-5">
                <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                        <div className="rounded-xl bg-blue-50 p-3 text-blue-700">
                            <ShieldCheck size={28} />
                        </div>

                        <div>
                            <h2 className="text-lg font-bold text-slate-900">
                                BLUE Investigation Center
                            </h2>

                            <p className="mt-1 text-sm text-slate-500">
                                Defensive analysis of synthetic authentication records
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
                        Refresh workspace
                    </button>
                </div>

                <div className="mt-4 rounded-lg bg-blue-50 p-3 text-xs text-blue-800">
                    Training simulation. Authentication outcomes
                    are observations, not automatic incident verdicts.
                </div>
            </header>

            {session.accessRole === 'BLUE' &&
                session.status === 'FINISHED' &&
                session.simulated && (
                <ParticipantResultPanel
                    key={`${sessionId}:BLUE`}
                    session={session}
                />
            )}

            {loading && (
                <div className="flex items-center justify-center gap-2 rounded-xl border bg-white p-8 text-sm text-slate-500">
                    <LoaderCircle
                        size={20}
                        className="animate-spin"
                    />
                    Loading workspace...
                </div>
            )}

            {error && (
                <div
                    role="alert"
                    className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {session.status === 'FINISHED' && (
                <div className="rounded-lg border bg-slate-50 p-4 text-sm text-slate-600">
                    Session finished. Observations are available
                    for read-only review.
                </div>
            )}

            {!readableStatus && (
                <div className="rounded-lg border bg-slate-50 p-4 text-sm text-slate-600">
                    {session.status === 'RUNNING'
                        ? 'Waiting for server confirmation.'
                        : 'Waiting for the session to start.'}
                </div>
            )}

            <BlueStatisticsCards
                statistics={
                    canViewStatistics
                        ? workspace?.statistics ?? null
                        : null
                }
            />

            <BlueObservationTable
                key={`observations-${sessionId}`}
                sessionId={sessionId}
                enabled={canViewObservations}
                selectionEnabled={canSubmitInvestigation}
                selectedEvidence={selectedEvidence}
                onToggleEvidence={toggleEvidence}
            />

            <BlueAnalysisTable
                key={`analysis-${sessionId}`}
                sessionId={sessionId}
                enabled={
                    canViewObservations &&
                    workspace?.capabilities.canInvestigate === true
                }
            />

            <BlueInvestigationPanel
                key={`investigation-${sessionId}`}
                sessionId={sessionId}
                canRead={canViewObservations}
                canSubmit={canSubmitInvestigation}
                selectedEvidence={selectedEvidence}
                onRemoveEvidence={recordKey =>
                    setSelectedEvidence(previous =>
                        previous.filter(
                            item => item.recordKey !== recordKey,
                        ),
                    )
                }
                onClearEvidence={() =>
                    setSelectedEvidence([])
                }
            />
        </section>
    )
}
