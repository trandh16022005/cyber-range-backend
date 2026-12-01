
import {
    Server,
    Monitor,
    User,
    Shield,
    Folder,
    Hash,
} from 'lucide-react'

import type {
    RootQuestResponse,
    RootQuestSessionResponse,
} from '../rootquest.types'

interface SessionInformationProps {
    challenge: RootQuestResponse
    session: RootQuestSessionResponse
}

function SessionInformation({
                                challenge,
                                session,
                            }: SessionInformationProps) {

    const fields = [
        {
            label: 'Hostname',
            value: challenge.hostname,
            icon: Server,
        },
        {
            label: 'Operating System',
            value: challenge.operatingSystem,
            icon: Monitor,
        },
        {
            label: 'Virtual User',
            value: session.currentUser,
            icon: User,
        },
        {
            label: 'Virtual UID',
            value: String(session.uid),
            icon: Hash,
        },
        {
            label: 'Virtual Privilege',
            value: session.privilege,
            icon: Shield,
        },
        {
            label: 'Working Directory',
            value: session.currentDirectory,
            icon: Folder,
        },
    ]

    return (
        <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">

            <h2 className="flex items-center gap-2 text-lg font-bold text-slate-100">

                <Server
                    size={21}
                    className="text-emerald-400"
                />

                Session Information

            </h2>

            <dl className="mt-4 grid gap-3 sm:grid-cols-2 xl:grid-cols-3">

                {fields.map(field => {

                    const Icon = field.icon

                    return (
                        <div
                            key={field.label}
                            className="min-w-0 rounded-lg border border-slate-700 bg-slate-950/60 p-3"
                        >

                            <dt className="flex items-center gap-2 text-xs text-slate-400">

                                <Icon
                                    size={15}
                                    className="shrink-0"
                                />

                                {field.label}

                            </dt>

                            <dd className="mt-2 break-all font-mono text-sm text-slate-200">
                                {field.value}
                            </dd>

                        </div>
                    )
                })}

            </dl>

        </section>
    )
}

export default SessionInformation
