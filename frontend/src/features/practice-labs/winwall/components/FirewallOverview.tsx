import {
    ShieldCheck,
    ShieldAlert,
    Building2,
    Home,
    Globe,
} from 'lucide-react'

import type {
    FirewallProfile,
    WinWallSession,
} from '../winwall.types'

interface Props {
    session: WinWallSession
    busy: boolean
    onToggle: (
        profile: FirewallProfile,
        enabled: boolean,
    ) => Promise<void>
}

const profileItems = [
    {
        id: 'DOMAIN',
        title: 'Domain Profile',
        description: 'Managed organizational networks.',
        icon: Building2,
    },
    {
        id: 'PRIVATE',
        title: 'Private Profile',
        description: 'Trusted internal and private networks.',
        icon: Home,
    },
    {
        id: 'PUBLIC',
        title: 'Public Profile',
        description: 'Public and untrusted networks.',
        icon: Globe,
    },
] as const

export default function FirewallOverview({
    session,
    busy,
    onToggle,
}: Props) {

    const enabledCount = Object.values(
        session.profiles,
    ).filter(Boolean).length

    return (
        <div className="space-y-5">
            <div>
                <h2 className="text-xl font-semibold text-slate-800">
                    Firewall Overview
                </h2>

                <p className="mt-1 text-sm text-slate-500">
                    Review and manage simulated firewall profiles.
                </p>
            </div>

            <div className="rounded border border-slate-200 bg-slate-50 p-4">
                <div className="flex items-center gap-3">
                    <ShieldCheck className="h-8 w-8 text-blue-600" />

                    <div>
                        <p className="font-medium text-slate-800">
                            Windows Firewall
                        </p>

                        <p className="text-sm text-slate-500">
                            {enabledCount} of 3 profiles enabled
                        </p>
                    </div>
                </div>
            </div>

            {profileItems.map((item) => {
                const enabled = session.profiles[item.id]
                const ProfileIcon = item.icon

                return (
                    <div
                        key={item.id}
                        className="rounded border border-slate-200 bg-white"
                    >
                        <div className="flex items-center gap-2 border-b border-slate-200 bg-slate-50 px-4 py-3">
                            <ProfileIcon className="h-4 w-4 text-slate-600" />

                            <h3 className="text-sm font-semibold">
                                {item.title}
                            </h3>
                        </div>

                        <div className="flex items-center justify-between gap-4 p-4">
                            <div className="flex items-start gap-3">
                                {enabled ? (
                                    <ShieldCheck className="h-8 w-8 shrink-0 text-green-600" />
                                ) : (
                                    <ShieldAlert className="h-8 w-8 shrink-0 text-red-600" />
                                )}

                                <div>
                                    <p className={
                                        enabled
                                            ? 'font-medium text-green-700'
                                            : 'font-medium text-red-700'
                                    }>
                                        Firewall is {enabled ? 'on' : 'off'}
                                    </p>

                                    <p className="mt-1 text-xs text-slate-500">
                                        {item.description}
                                    </p>
                                </div>
                            </div>

                            <button
                                type="button"
                                role="switch"
                                aria-label={item.title}
                                aria-checked={enabled}
                                disabled={busy || !session.active}
                                onClick={() =>
                                    void onToggle(item.id, !enabled)
                                }
                                className={
                                    'relative h-6 w-11 shrink-0 rounded-full transition-colors disabled:opacity-50 ' +
                                    (enabled
                                        ? 'bg-green-600'
                                        : 'bg-slate-300')
                                }
                            >
                                <span className={
                                    'absolute top-1 h-4 w-4 rounded-full bg-white transition-transform ' +
                                    (enabled
                                        ? 'left-6'
                                        : 'left-1')
                                } />
                            </button>
                        </div>
                    </div>
                )
            })}
        </div>
    )
}