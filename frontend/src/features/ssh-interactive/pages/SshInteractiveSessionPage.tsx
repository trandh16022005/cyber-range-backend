import {
    ClipboardCheck,
    Eye,
    LayoutDashboard,
    LoaderCircle,
    ShieldCheck,
} from 'lucide-react'

import { useParams } from 'react-router'

import type { SshAccessRole } from '../sshInteractive.types'

import { useSshInteractiveSession } from '../hooks/useSshInteractiveSession'

import SessionHeader from '../components/SessionHeader'
import SessionCountdown from '../components/SessionCountdown'
import SessionErrorState from '../components/SessionErrorState'
import SshRedWorkspacePage from './SshRedWorkspacePage'
import SshBlueWorkspacePage from './SshBlueWorkspacePage'
import SshManagerWorkspacePage from './SshManagerWorkspacePage'
import SshWhiteWorkspacePage from './SshWhiteWorkspacePage'

const roleContent = {
    RED: {
        title: 'RED Security Review',
        description:
            'Review educational security cases and submit findings and defensive recommendations.',
        icon: ClipboardCheck,
    },
    BLUE: {
        title: 'BLUE Investigation Workspace',
        description:
            'Review synthetic authentication observations and document defensive findings.',
        icon: ShieldCheck,
    },
    WHITE: {
        title: 'WHITE Observation Workspace',
        description:
            'Observe aggregate simulated session statistics.',
        icon: Eye,
    },
    MANAGER: {
        title: 'Manager Assessment Console',
        description:
            'Monitor session status and manage assessment results.',
        icon: LayoutDashboard,
    },
} satisfies Record<SshAccessRole, {
    title: string
    description: string
    icon: typeof ShieldCheck
}>

const SESSION_ID_PATTERN =
    /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

export default function SshInteractiveSessionPage() {
    const { sessionId = '' } = useParams<{
        sessionId: string
    }>()

    if (!SESSION_ID_PATTERN.test(sessionId)) {
        return (
            <section
                role="alert"
                className="rounded-xl border border-red-200 bg-red-50 p-6"
            >
                <h2 className="font-semibold text-red-800">
                    Invalid session identifier
                </h2>

                <p className="mt-2 text-sm text-red-700">
                    A valid session UUID is required.
                </p>
            </section>
        )
    }

    const normalizedSessionId = sessionId.toLowerCase()

    return (
        <SshInteractiveSessionContent
            key={normalizedSessionId}
            sessionId={normalizedSessionId}
        />
    )
}

function SshInteractiveSessionContent({
    sessionId,
}: {
    sessionId: string
}) {
    const {
        session,
        loading,
        error,
        synchronizedAt,
        refresh,
    } = useSshInteractiveSession(sessionId)

    if (loading) {
        return (
            <div className="flex min-h-64 items-center justify-center gap-3 text-slate-500">
                <LoaderCircle
                    size={22}
                    className="animate-spin"
                />
                Loading session...
            </div>
        )
    }

    if (error || !session) {
        return (
            <SessionErrorState
                message={error ?? 'Session not found.'}
                onRetry={refresh}
            />
        )
    }

    if (
        session.sessionId !== sessionId ||
        session.simulated !== true ||
        !Object.prototype.hasOwnProperty.call(
            roleContent,
            session.accessRole,
        )
    ) {
        return (
            <SessionErrorState
                message="Invalid or unsupported session response."
                onRetry={refresh}
            />
        )
    }

    const content = roleContent[session.accessRole]

    return (
        <main className="space-y-5 p-4 lg:p-6">
            <SessionHeader
                session={session}
                onRefresh={refresh}
            />

            <div className="grid gap-4 md:grid-cols-3">
                <SessionCountdown
                    session={session}
                    synchronizedAt={synchronizedAt}
                />

                <section className="rounded-xl border bg-white p-5">
                    <p className="text-sm text-slate-500">
                        Participant role
                    </p>

                    <p className="mt-3 text-2xl font-bold text-slate-900">
                        {session.accessRole}
                    </p>

                    <p className="mt-2 text-sm text-slate-500">
                        {content.title}
                    </p>
                </section>

                <section className="rounded-xl border bg-white p-5">
                    <p className="text-sm text-slate-500">
                        Environment
                    </p>

                    <p className="mt-3 text-xl font-bold text-slate-900">
                        {session.simulated
                            ? 'Simulation'
                            : 'Unavailable'}
                    </p>

                    <p className="mt-2 text-sm text-slate-500">
                        Session revision: {session.revision}
                    </p>
                </section>
            </div>

            {session.status === 'CANCELLED' ? (
                <section className="rounded-xl border bg-white p-6">
                    <h2 className="font-semibold text-slate-900">
                        Session cancelled
                    </h2>

                    <p className="mt-2 text-sm text-slate-500">
                        This session is no longer available.
                    </p>
                </section>
            ) : session.accessRole === 'RED' ? (
                <SshRedWorkspacePage
                    key={session.sessionId}
                    session={session}
                    synchronizedAt={synchronizedAt}
                />
            ) : session.accessRole === 'BLUE' ? (
                <SshBlueWorkspacePage
                    key={session.sessionId}
                    session={session}
                    synchronizedAt={synchronizedAt}
                />
            ) : session.accessRole === 'MANAGER' ? (
                <SshManagerWorkspacePage
                        session={session}
                        onSessionRefresh={refresh}
                    />
            ) : session.accessRole === 'WHITE' ? (
                <SshWhiteWorkspacePage
                    key={session.sessionId}
                    session={session}
                />
            ) : (
                <SessionErrorState
                    message="Unsupported workspace role."
                    onRetry={refresh}
                />
            )}
        </main>
    )
}
