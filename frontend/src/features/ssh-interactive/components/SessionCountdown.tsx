import { Clock3 } from 'lucide-react'

import type { SshSession } from '../sshInteractive.types'

import { useSessionCountdown } from '../hooks/useSessionCountdown'

interface Props {
    session: SshSession
    synchronizedAt: number | null
}

export default function SessionCountdown({
    session,
    synchronizedAt,
}: Props) {
    const countdown = useSessionCountdown(
        session,
        synchronizedAt,
    )

    const warning =
        session.status === 'RUNNING' &&
        countdown.totalSeconds <= 60

    return (
        <section className="rounded-xl border bg-white p-5">
            <div className="flex items-center gap-2 text-sm text-slate-500">
                <Clock3 size={17} />
                Remaining time
            </div>

            <div
                role="timer"
                className={
                    'mt-3 font-mono text-4xl font-bold ' +
                    (warning
                        ? 'text-red-600'
                        : 'text-slate-900')
                }
            >
                {countdown.formatted}
            </div>

            <div
                role="progressbar"
                aria-label="Remaining session time"
                aria-valuemin={0}
                aria-valuemax={100}
                aria-valuenow={Math.round(countdown.percentage)}
                className="mt-4 h-2 overflow-hidden rounded-full bg-slate-100"
            >
                <div
                    className={
                        'h-full rounded-full transition-all ' +
                        (warning
                            ? 'bg-red-500'
                            : 'bg-blue-600')
                    }
                    style={{
                        width: `${countdown.percentage}%`,
                    }}
                />
            </div>

            <p className="mt-3 text-xs text-slate-500">
                {countdown.expired
                    ? 'Waiting for server confirmation.'
                    : 'Synchronized with the session server.'}
            </p>
        </section>
    )
}
