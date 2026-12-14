import {
    Activity,
    CheckCircle2,
    XCircle,
    Users,
    Network,
    Shield,
    Unplug,
} from 'lucide-react'

import type {
    SshObservationStatistics,
} from '../sshInteractive.types'

interface Props {
    statistics: SshObservationStatistics | null
}

export default function BlueStatisticsCards({
    statistics,
}: Props) {
    const items = [
        {
            label: 'Total observations',
            value: statistics?.totalObservations,
            icon: Activity,
            style: 'bg-blue-50 text-blue-700',
        },
        {
            label: 'Accepted',
            value: statistics?.accepted,
            icon: CheckCircle2,
            style: 'bg-emerald-50 text-emerald-700',
        },
        {
            label: 'Failed',
            value: statistics?.failed,
            icon: XCircle,
            style: 'bg-red-50 text-red-700',
        },
        {
            label: 'Disconnected',
            value: statistics?.disconnected,
            icon: Unplug,
            style: 'bg-slate-100 text-slate-700',
        },
        {
            label: 'Denied',
            value: statistics?.denied,
            icon: Shield,
            style: 'bg-amber-50 text-amber-700',
        },
        {
            label: 'Distinct accounts',
            value: statistics?.distinctAccounts,
            icon: Users,
            style: 'bg-violet-50 text-violet-700',
        },
        {
            label: 'Distinct sources',
            value: statistics?.distinctSources,
            icon: Network,
            style: 'bg-cyan-50 text-cyan-700',
        },
    ]

    return (
        <div className="grid grid-cols-2 gap-3 md:grid-cols-3 xl:grid-cols-4">
            {items.map(item => {
                const Icon = item.icon

                return (
                    <section
                        key={item.label}
                        className="rounded-xl border bg-white p-4"
                    >
                        <div className="flex items-center gap-3">
                            <div className={
                                'rounded-lg p-2 ' +
                                item.style
                            }>
                                <Icon size={19} />
                            </div>

                            <p className="text-xs font-medium text-slate-500">
                                {item.label}
                            </p>
                        </div>

                        <p className="mt-4 text-2xl font-bold tabular-nums text-slate-900">
                            {item.value === undefined
                                ? '--'
                                : item.value.toLocaleString()}
                        </p>
                    </section>
                )
            })}
        </div>
    )
}
