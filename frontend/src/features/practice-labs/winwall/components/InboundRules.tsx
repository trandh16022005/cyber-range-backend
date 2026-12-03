import { useState } from 'react'

import {
    Plus,
    Search,
    Pencil,
    Trash2,
    CheckCircle2,
    Ban,
    Power,
    LockKeyhole,
} from 'lucide-react'

import type {
    FirewallRule,
    WinWallSession,
} from '../winwall.types'

interface Props {
    session: WinWallSession
    busy: boolean
    onCreate: () => void
    onEdit: (rule: FirewallRule) => void
    onToggle: (rule: FirewallRule) => Promise<void>
    onRemove: (rule: FirewallRule) => Promise<void>
}

export default function InboundRules({
    session,
    busy,
    onCreate,
    onEdit,
    onToggle,
    onRemove,
}: Props) {

    const [search, setSearch] = useState('')

    const disabled = busy || !session.active

    const filteredRules = session.rules.filter((rule) =>
        [
            rule.name,
            rule.protocol,
            rule.localPort,
            rule.action,
            ...rule.profiles,
        ]
            .join(' ')
            .toLowerCase()
            .includes(search.trim().toLowerCase()),
    )

    return (
        <div className="space-y-4">
            <div>
                <h2 className="text-xl font-semibold text-slate-800">
                    Inbound Rules
                </h2>

                <p className="mt-1 text-sm text-slate-500">
                    Manage incoming connections in the simulated environment.
                </p>
            </div>

            <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="relative">
                    <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />

                    <input
                        value={search}
                        onChange={(event) =>
                            setSearch(event.target.value)
                        }
                        placeholder="Search rules..."
                        className="w-full rounded border border-slate-300 py-2 pl-9 pr-3 text-sm outline-none focus:border-blue-500"
                    />
                </div>

                <button
                    type="button"
                    disabled={disabled || session.rules.length >= 30}
                    onClick={onCreate}
                    className="flex items-center gap-2 rounded bg-blue-600 px-3 py-2 text-sm font-medium text-white hover:bg-blue-700 disabled:opacity-50"
                >
                    <Plus className="h-4 w-4" />
                    New Rule
                </button>
            </div>

            <div className="overflow-x-auto rounded border border-slate-200">
                <table className="w-full min-w-[780px] text-left text-xs">
                    <thead className="border-b border-slate-200 bg-slate-100 text-slate-600">
                        <tr>
                            {[
                                'Name',
                                'Profile',
                                'Enabled',
                                'Action',
                                'Protocol',
                                'Local Port',
                                'Actions',
                            ].map((column) => (
                                <th
                                    key={column}
                                    className="whitespace-nowrap px-3 py-3 font-semibold"
                                >
                                    {column}
                                </th>
                            ))}
                        </tr>
                    </thead>

                    <tbody className="divide-y divide-slate-100">
                        {filteredRules.map((rule) => {
                            const userRule =
                                rule.id.startsWith('WW-USER-')

                            const coreRule =
                                rule.id.startsWith('WW-CORE-')

                            return (
                                <tr
                                    key={rule.id}
                                    className="hover:bg-blue-50/50"
                                >
                                    <td className="px-3 py-3">
                                        <div className="flex items-center gap-2">
                                            {rule.action === 'ALLOW' ? (
                                                <CheckCircle2 className="h-4 w-4 shrink-0 text-green-600" />
                                            ) : (
                                                <Ban className="h-4 w-4 shrink-0 text-red-600" />
                                            )}

                                            <span className="font-medium text-slate-800">
                                                {rule.name}
                                            </span>

                                            {!userRule && (
                                                <LockKeyhole className="h-3 w-3 text-slate-400" />
                                            )}
                                        </div>
                                    </td>

                                    <td className="px-3 py-3 text-slate-600">
                                        {rule.profiles.join(', ')}
                                    </td>

                                    <td className="px-3 py-3">
                                        <span className={
                                            rule.enabled
                                                ? 'text-green-700'
                                                : 'text-slate-400'
                                        }>
                                            {rule.enabled ? 'Yes' : 'No'}
                                        </span>
                                    </td>

                                    <td className="px-3 py-3">
                                        {rule.action}
                                    </td>

                                    <td className="px-3 py-3">
                                        {rule.protocol}
                                    </td>

                                    <td className="px-3 py-3 font-mono">
                                        {rule.localPort}
                                    </td>

                                    <td className="px-3 py-3">
                                        <div className="flex items-center gap-1">
                                            <button
                                                type="button"
                                                title="Enable or disable"
                                                aria-label={`Toggle ${rule.name}`}
                                                disabled={disabled || coreRule}
                                                onClick={() =>
                                                    void onToggle(rule)
                                                }
                                                className="rounded p-1.5 hover:bg-slate-200 disabled:opacity-30"
                                            >
                                                <Power className="h-4 w-4" />
                                            </button>

                                            <button
                                                type="button"
                                                title="Edit rule"
                                                aria-label={`Edit ${rule.name}`}
                                                disabled={disabled || !userRule}
                                                onClick={() => onEdit(rule)}
                                                className="rounded p-1.5 hover:bg-blue-100 disabled:opacity-30"
                                            >
                                                <Pencil className="h-4 w-4 text-blue-600" />
                                            </button>

                                            <button
                                                type="button"
                                                title="Delete rule"
                                                aria-label={`Delete ${rule.name}`}
                                                disabled={disabled || !userRule}
                                                onClick={() =>
                                                    void onRemove(rule)
                                                }
                                                className="rounded p-1.5 hover:bg-red-100 disabled:opacity-30"
                                            >
                                                <Trash2 className="h-4 w-4 text-red-600" />
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            )
                        })}

                        {filteredRules.length === 0 && (
                            <tr>
                                <td
                                    colSpan={7}
                                    className="p-8 text-center text-slate-500"
                                >
                                    No matching rules.
                                </td>
                            </tr>
                        )}
                    </tbody>
                </table>
            </div>

            <div className="flex justify-between text-xs text-slate-500">
                <span>
                    {filteredRules.length} rules displayed
                </span>

                <span>
                    {session.rules.length}/30 rules
                </span>
            </div>
        </div>
    )
}