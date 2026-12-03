import { useState } from 'react'
import type { FormEvent } from 'react'

import { Shield, X } from 'lucide-react'

import { FIREWALL_PROFILES } from '../winwall.types'

import type {
    FirewallRule,
    FirewallProfile,
    FirewallProtocol,
    FirewallAction,
    RuleFormData,
} from '../winwall.types'

interface Props {
    rule: FirewallRule | null
    busy: boolean
    onClose: () => void
    onSave: (data: RuleFormData) => Promise<void>
}

const fieldClass =
    'w-full rounded border border-slate-300 bg-white px-3 py-2 text-sm outline-none focus:border-blue-500'

export default function RuleDialog({
    rule,
    busy,
    onClose,
    onSave,
}: Props) {

    const [name, setName] = useState(rule?.name ?? '')

    const [protocol, setProtocol] =
        useState<FirewallProtocol>(rule?.protocol ?? 'TCP')

    const [port, setPort] =
        useState(rule ? String(rule.localPort) : '')

    const [action, setAction] =
        useState<FirewallAction>(rule?.action ?? 'ALLOW')

    const [profiles, setProfiles] =
        useState<FirewallProfile[]>(rule?.profiles ?? [])

    const [enabled, setEnabled] =
        useState(rule?.enabled ?? true)

    const [error, setError] = useState('')

    function toggleProfile(profile: FirewallProfile) {

        setProfiles((current) =>
            current.includes(profile)
                ? current.filter((value) => value !== profile)
                : [...current, profile],
        )
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {

        event.preventDefault()

        const localPort = Number(port)

        if (!name.trim() || name.trim().length > 100) {
            setError('Enter a valid rule name.')
            return
        }

        if (
            !Number.isInteger(localPort) ||
            localPort < 1 ||
            localPort > 65535
        ) {
            setError('Port must be between 1 and 65535.')
            return
        }

        if (profiles.length === 0) {
            setError('Select at least one firewall profile.')
            return
        }

        setError('')

        await onSave({
            name: name.trim(),
            protocol,
            localPort,
            action,
            profiles,
            enabled,
        })
    }

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4">
            <section
                role="dialog"
                aria-modal="true"
                aria-labelledby="winwall-rule-title"
                className="max-h-[90vh] w-full max-w-lg overflow-y-auto rounded-md border border-slate-300 bg-white shadow-xl"
            >
                <header className="flex items-center justify-between border-b border-slate-200 bg-slate-100 px-4 py-3">
                    <div className="flex items-center gap-2">
                        <Shield className="h-5 w-5 text-blue-600" />

                        <h2
                            id="winwall-rule-title"
                            className="font-semibold text-slate-800"
                        >
                            {rule
                                ? 'Edit Inbound Rule'
                                : 'New Inbound Rule Wizard'}
                        </h2>
                    </div>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onClose}
                        aria-label="Close dialog"
                    >
                        <X className="h-5 w-5" />
                    </button>
                </header>

                <form
                    onSubmit={(event) => void handleSubmit(event)}
                    className="space-y-4 p-5"
                >
                    <label className="block space-y-1">
                        <span className="text-sm font-medium">
                            Rule name
                        </span>

                        <input
                            required
                            maxLength={100}
                            value={name}
                            disabled={busy}
                            onChange={(event) =>
                                setName(event.target.value)
                            }
                            className={fieldClass}
                        />
                    </label>

                    <div className="grid grid-cols-2 gap-4">
                        <label className="space-y-1">
                            <span className="text-sm font-medium">
                                Protocol
                            </span>

                            <select
                                value={protocol}
                                disabled={busy}
                                onChange={(event) =>
                                    setProtocol(
                                        event.target.value as FirewallProtocol,
                                    )
                                }
                                className={fieldClass}
                            >
                                <option value="TCP">TCP</option>
                                <option value="UDP">UDP</option>
                            </select>
                        </label>

                        <label className="space-y-1">
                            <span className="text-sm font-medium">
                                Local port
                            </span>

                            <input
                                type="number"
                                required
                                min={1}
                                max={65535}
                                value={port}
                                disabled={busy}
                                onChange={(event) =>
                                    setPort(event.target.value)
                                }
                                className={fieldClass}
                            />
                        </label>
                    </div>

                    <fieldset className="space-y-2">
                        <legend className="text-sm font-medium">
                            Action
                        </legend>

                        {(['ALLOW', 'BLOCK'] as const).map((value) => (
                            <label
                                key={value}
                                className="flex items-center gap-2 text-sm"
                            >
                                <input
                                    type="radio"
                                    name="winwall-action"
                                    checked={action === value}
                                    disabled={busy}
                                    onChange={() => setAction(value)}
                                />

                                {value === 'ALLOW'
                                    ? 'Allow the connection'
                                    : 'Block the connection'}
                            </label>
                        ))}
                    </fieldset>

                    <fieldset className="space-y-2">
                        <legend className="text-sm font-medium">
                            Profiles
                        </legend>

                        {FIREWALL_PROFILES.map((profile) => (
                            <label
                                key={profile}
                                className="flex items-center gap-2 text-sm"
                            >
                                <input
                                    type="checkbox"
                                    checked={profiles.includes(profile)}
                                    disabled={busy}
                                    onChange={() => toggleProfile(profile)}
                                />

                                {profile}
                            </label>
                        ))}
                    </fieldset>

                    <label className="flex items-center gap-2 text-sm">
                        <input
                            type="checkbox"
                            checked={enabled}
                            disabled={busy}
                            onChange={(event) =>
                                setEnabled(event.target.checked)
                            }
                        />

                        Enable this rule
                    </label>

                    {error && (
                        <p role="alert" className="text-sm text-red-600">
                            {error}
                        </p>
                    )}

                    <footer className="flex justify-end gap-2 border-t border-slate-200 pt-4">
                        <button
                            type="button"
                            disabled={busy}
                            onClick={onClose}
                            className="rounded border border-slate-300 px-4 py-2 text-sm"
                        >
                            Cancel
                        </button>

                        <button
                            type="submit"
                            disabled={busy}
                            className="rounded bg-blue-600 px-4 py-2 text-sm text-white disabled:opacity-50"
                        >
                            {busy ? 'Saving...' : 'Finish'}
                        </button>
                    </footer>
                </form>
            </section>
        </div>
    )
}