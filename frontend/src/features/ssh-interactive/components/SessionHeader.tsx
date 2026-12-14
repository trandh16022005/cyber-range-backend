import { RefreshCw, ShieldCheck } from 'lucide-react'

import type {
    SshAccessRole,
    SshSession,
} from '../sshInteractive.types'

import SessionStatusBadge from './SessionStatusBadge'

const roleLabels: Record<SshAccessRole, string> = {
    RED: 'Security Reviewer',
    BLUE: 'Defensive Analyst',
    WHITE: 'Exercise Observer',
    MANAGER: 'Exercise Manager',
}

interface Props {
    session: SshSession
    onRefresh: () => void
}

export default function SessionHeader({
    session,
    onRefresh,
}: Props) {
    return (
        <header className="rounded-xl border bg-white p-5">
            <div className="flex flex-wrap items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                    <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
                        <ShieldCheck size={28} />
                    </div>

                    <div>
                        <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                            Cyber Range / Interactive Exercise
                        </p>

                        <h1 className="text-xl font-bold text-slate-900">
                            SSH Security Incident Response
                        </h1>

                        <p className="mt-1 text-sm text-slate-500">
                            Exercise #{session.exerciseId}
                            {' · '}
                            {roleLabels[session.accessRole]}
                        </p>
                    </div>
                </div>

                <div className="flex items-center gap-3">
                    <SessionStatusBadge
                        status={session.status}
                    />

                    <button
                        type="button"
                        onClick={onRefresh}
                        className="rounded-lg border p-2 text-slate-600 hover:bg-slate-50"
                        aria-label="Refresh session"
                    >
                        <RefreshCw size={17} />
                    </button>
                </div>
            </div>
        </header>
    )
}
