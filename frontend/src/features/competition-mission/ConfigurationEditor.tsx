import { useState } from 'react'
import {
    workstationService,
    type WorkstationSnapshot,
} from './workstationService'

interface Props {
    matchId: number
    snapshot: WorkstationSnapshot
    onUpdate: (snapshot: WorkstationSnapshot) => void
}

const fields = [
    'auditLogging',
    'documentReview',
    'backupVerification',
] as const

function getConfiguration(snapshot: WorkstationSnapshot) {
    return snapshot.state.securityPolicy.configuration
}

export default function ConfigurationEditor({
    matchId,
    snapshot,
    onUpdate,
}: Props) {
    const [document, setDocument] = useState(
        JSON.stringify(getConfiguration(snapshot) ?? {}, null, 2),
    )

    const [revision, setRevision] = useState(snapshot.revision)
    const [busy, setBusy] = useState(false)
    const [notice, setNotice] = useState('')

    const verified =
        snapshot.state.securityPolicy.practicalVerified === true

    async function saveConfiguration() {
        setBusy(true)
        setNotice('')

        try {
            if (revision !== snapshot.revision) {
                throw new Error(
                    'State changed. Reload configuration before editing.',
                )
            }

            const parsed: unknown = JSON.parse(document)

            if (
                typeof parsed !== 'object'
                || parsed === null
                || Array.isArray(parsed)
            ) {
                throw new Error('Configuration must be a JSON object.')
            }

            const values = parsed as Record<string, unknown>

            if (
                Object.keys(values).length !== fields.length
                || fields.some(field => typeof values[field] !== 'boolean')
            ) {
                throw new Error(
                    'Use exactly the three supported boolean fields.',
                )
            }

            const payload = {
                auditLogging: values.auditLogging,
                documentReview: values.documentReview,
                backupVerification: values.backupVerification,
            }

            const current = await workstationService.execute(
                matchId,
                'SAVE_CONFIGURATION',
                JSON.stringify(payload),
                snapshot.revision,
            )

            onUpdate(current)
            setRevision(current.revision)

            setNotice('Configuration saved. Run validation next.')
        } catch (error) {
            setNotice(
                error instanceof Error
                    ? error.message
                    : 'Configuration update failed.',
            )
        } finally {
            setBusy(false)
        }
    }

    async function validateConfiguration() {
        setBusy(true)
        setNotice('')

        try {
            const result = await workstationService.execute(
                matchId,
                'VALIDATE_CONFIGURATION',
                'CHECK',
                snapshot.revision,
            )

            onUpdate(result)
            setRevision(result.revision)

            setNotice(
                result.state.securityPolicy.practicalVerified === true
                    ? 'Configuration satisfies the security baseline.'
                    : 'Configuration does not satisfy the security baseline.',
            )
        } catch (error) {
            setNotice(
                error instanceof Error
                    ? error.message
                    : 'Validation failed.',
            )
        } finally {
            setBusy(false)
        }
    }

    const buttonClass =
        'rounded-lg bg-slate-800 px-4 py-2 text-sm disabled:opacity-40'

    return (
        <section className="space-y-4 rounded-xl border border-blue-800 bg-slate-950 p-5">

            <header>
                <h3 className="text-lg font-bold text-blue-300">
                    Enterprise Configuration Integrity
                </h3>

                <p className="mt-1 text-xs text-slate-400">
                    Practical security configuration challenge
                </p>
            </header>

            <div className="grid gap-4 xl:grid-cols-2">

                <article className="space-y-3 rounded-lg border border-slate-700 bg-slate-900 p-4">

                    <h4 className="font-semibold">
                        Security Policy Document
                    </h4>

                    <p className="text-xs text-slate-400">
                        Nexus Enterprise / Configuration Baseline
                    </p>

                    <p className="text-sm text-slate-300">
                        Review the current configuration and restore
                        compliance with the enterprise policy.
                    </p>

                    <div className="space-y-3 text-sm">

                        <div className="rounded-lg bg-slate-800 p-3">
                            <strong>POL-001: Auditability</strong>
                            <p className="mt-1 text-slate-300">
                                Security-related activity must be recorded
                                for subsequent review.
                            </p>
                        </div>

                        <div className="rounded-lg bg-slate-800 p-3">
                            <strong>POL-002: Documentation</strong>
                            <p className="mt-1 text-slate-300">
                                Configuration documentation must undergo
                                an established review process.
                            </p>
                        </div>

                        <div className="rounded-lg bg-slate-800 p-3">
                            <strong>POL-003: Recoverability</strong>
                            <p className="mt-1 text-slate-300">
                                Backup integrity must be verified before
                                recovery readiness is established.
                            </p>
                        </div>

                    </div>
                </article>

                <div className="space-y-3 rounded-lg border border-slate-700 bg-slate-900 p-4">

                    <div className="flex justify-between gap-2">
                        <h4 className="font-semibold">
                            enterprise-policy.json
                        </h4>

                        <span className="text-xs text-slate-400">
                            JSON
                        </span>
                    </div>

                    <textarea
                        aria-label="Enterprise configuration JSON"
                        spellCheck={false}
                        disabled={busy}
                        value={document}
                        onChange={event =>
                            setDocument(event.target.value)}
                        rows={12}
                        className="w-full resize-y rounded-lg border border-slate-700 bg-black p-4 font-mono text-sm leading-7 text-emerald-300"
                    />

                    <div className="flex flex-wrap gap-2">

                        <button
                            type="button"
                            className={buttonClass}
                            disabled={busy}
                            onClick={() => {
                                setDocument(
                                    JSON.stringify(
                                        getConfiguration(snapshot) ?? {},
                                        null,
                                        2,
                                    ),
                                )
                                setRevision(snapshot.revision)
                                setNotice('Configuration reloaded.')
                            }}
                        >
                            Reload Configuration
                        </button>

                        <button
                            type="button"
                            disabled={busy}
                            className={`${buttonClass} bg-blue-700`}
                            onClick={() => void saveConfiguration()}
                        >
                            Save Configuration
                        </button>

                        <button
                            type="button"
                            disabled={
                                busy
                                || revision !== snapshot.revision
                            }
                            className={`${buttonClass} bg-emerald-800`}
                            onClick={() => void validateConfiguration()}
                        >
                            Validate Baseline
                        </button>

                    </div>
                </div>
            </div>

            <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

                <h4 className="font-semibold">
                    Server Validation
                </h4>

                <p className={
                    verified
                        ? 'mt-2 text-sm text-emerald-400'
                        : 'mt-2 text-sm text-amber-300'
                }>
                    {verified ? 'VERIFIED' : 'NOT VERIFIED'}
                </p>

                {notice && (
                    <p role="status" className="mt-2 text-sm text-slate-300">
                        {notice}
                    </p>
                )}

                <p className="mt-2 text-xs text-slate-500">
                    Validation applies to the persisted configuration,
                    not unsaved editor content.
                    Mission scoring is not connected yet.
                </p>
            </div>
        </section>
    )
}