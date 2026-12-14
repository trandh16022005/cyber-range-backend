import type { SshSessionStatus } from '../sshInteractive.types'

const styles: Record<SshSessionStatus, string> = {
    CREATED: 'bg-slate-100 text-slate-700',
    READY: 'bg-blue-100 text-blue-700',
    RUNNING: 'bg-emerald-100 text-emerald-700',
    FINISHED: 'bg-violet-100 text-violet-700',
    CANCELLED: 'bg-red-100 text-red-700',
}

interface Props {
    status: SshSessionStatus
}

export default function SessionStatusBadge({
    status,
}: Props) {
    return (
        <span
            className={
                'inline-flex rounded-full px-3 py-1 ' +
                'text-xs font-semibold ' +
                styles[status]
            }
        >
            {status}
        </span>
    )
}
