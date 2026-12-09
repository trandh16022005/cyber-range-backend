import {
    FileCheck,
    FileText,
    Database,
    Layers,
    RotateCcw,
    ShieldCheck,
    CheckCircle2,
    AlertCircle,
    Fingerprint,
    Terminal,
} from 'lucide-react'

import type {
    OSIVaultFinalContentResponse,
    OSIVaultFinalAnswer,
    OSIVaultFinalSubmissionResult,
    OSIVaultRecord,
} from '../../osivault.types'

interface OSIVaultRecoveryManifestProps {
    content: OSIVaultFinalContentResponse
    answer: OSIVaultFinalAnswer
    result: OSIVaultFinalSubmissionResult | null

    busy: boolean
    canSubmit: boolean

    onAnswerChange: (answer: OSIVaultFinalAnswer) => void
    onSubmit: () => void
    onReset: () => void
}

interface ManifestFieldDefinition {
    field: string
    label: string
    sourceLayer: number
    description: string
}

const layerNames: Record<number, string> = {
    1: 'Physical',
    2: 'Data Link',
    3: 'Network',
    4: 'Transport',
    5: 'Session',
    6: 'Presentation',
    7: 'Application',
}

const manifestFields: ManifestFieldDefinition[] = [
    {
        field: 'originStation',
        label: 'Origin Station',
        sourceLayer: 3,
        description:
            'Identify the originating station from the recovered network evidence.',
    },
    {
        field: 'transmissionId',
        label: 'Transmission Identifier',
        sourceLayer: 4,
        description:
            'Identify the transmission associated with the reconstructed stream.',
    },
    {
        field: 'sessionReference',
        label: 'Session Reference',
        sourceLayer: 5,
        description:
            'Recover the reference associated with the restored session.',
    },
    {
        field: 'contentFormat',
        label: 'Content Format',
        sourceLayer: 6,
        description:
            'Determine the format of the recovered message content.',
    },
    {
        field: 'messageId',
        label: 'Message Identifier',
        sourceLayer: 7,
        description:
            'Identify the original application-layer message.',
    },
    {
        field: 'messageIntegrity',
        label: 'Message Integrity',
        sourceLayer: 7,
        description:
            'Recover the integrity value associated with the original message.',
    },
]

function readString(
    record: OSIVaultRecord,
    key: string,
): string {

    const value = record[key]

    return typeof value === 'string'
        ? value
        : ''
}

function readNumber(
    record: OSIVaultRecord,
    key: string,
): number {

    const value = record[key]

    return typeof value === 'number' &&
    Number.isFinite(value)
        ? value
        : 0
}

function isRecord(
    value: unknown,
): value is OSIVaultRecord {

    return typeof value === 'object' &&
        value !== null &&
        !Array.isArray(value)
}

function formatValue(value: unknown): string {

    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'string') {
        return value
    }

    if (
        typeof value === 'number' ||
        typeof value === 'boolean'
    ) {
        return String(value)
    }

    try {

        return JSON.stringify(value, null, 2) ?? '—'

    } catch {

        return '—'
    }
}

export default function OSIVaultRecoveryManifest({
                                                     content,
                                                     answer,
                                                     result,
                                                     busy,
                                                     canSubmit,
                                                     onAnswerChange,
                                                     onSubmit,
                                                     onReset,
                                                 }: OSIVaultRecoveryManifestProps) {

    // ==============================================
    // RECOVERED EVIDENCE
    // ==============================================

    const recoveredEvidence =
        Array.isArray(content.metadata.recoveredEvidence)
            ? content.metadata.recoveredEvidence.filter(isRecord)
            : []

    const orderedEvidence = [...recoveredEvidence].sort(
        (first, second) =>
            readNumber(first, 'layerNumber') -
            readNumber(second, 'layerNumber'),
    )

    // ==============================================
    // MANIFEST DEFINITIONS
    // ==============================================

    const fields = manifestFields.map(definition => {

        const record = content.records.find(
            item =>
                item.field === definition.field ||
                item.id === definition.field,
        )

        if (!record) {
            return definition
        }

        return {
            ...definition,

            label:
                readString(record, 'label') ||
                definition.label,

            description:
                readString(record, 'description') ||
                definition.description,
        }
    })

    // ==============================================
    // ANSWER STATE
    // ==============================================

    const completedFields = fields.filter(
        definition =>
            (answer.fields[definition.field] ?? '')
                .trim().length > 0,
    ).length

    const messageProvided =
        answer.text.trim().length > 0

    const messageByteCount =
        new TextEncoder().encode(answer.text).length

    const requiredFieldNames = new Set(
        fields.map(definition => definition.field),
    )

    const hasUnexpectedFields =
        Object.keys(answer.fields).some(
            field => !requiredFieldNames.has(field),
        )

    const validManifest =
        completedFields === fields.length &&
        messageProvided &&
        !hasUnexpectedFields &&
        answer.selectedIds.length === 0 &&
        answer.orderedIds.length === 0 &&
        answer.text.length <= 16384 &&
        fields.every(
            definition =>
                (answer.fields[definition.field] ?? '')
                    .length <= 16384,
        )

    const manifestProgress =
        fields.length > 0
            ? completedFields / fields.length * 100
            : 0

    const currentResult =
        result?.phase === content.phase
            ? result
            : null

    // ==============================================
    // UPDATE MANIFEST FIELD
    // ==============================================

    function updateField(
        field: string,
        value: string,
    ) {

        if (
            busy ||
            !requiredFieldNames.has(field)
        ) {
            return
        }

        const nextFields = {
            ...answer.fields,
            [field]: value,
        }

        onAnswerChange({
            selectedIds: [],
            orderedIds: [],
            text: answer.text,
            fields: nextFields,
        })
    }

    // ==============================================
    // UPDATE ORIGINAL MESSAGE
    // ==============================================

    function updateMessage(value: string) {

        if (busy) {
            return
        }

        onAnswerChange({
            selectedIds: [],
            orderedIds: [],
            text: value,
            fields: {
                ...answer.fields,
            },
        })
    }

    // ==============================================
    // RENDER WORKSPACE
    // ==============================================

    return (
        <section className="space-y-6 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* HEADER */}

            <header className="flex flex-wrap items-center gap-4">

                <div className="rounded-xl border border-violet-500/30 bg-violet-500/10 p-3">

                    <FileCheck className="h-8 w-8 text-violet-400" />

                </div>

                <div className="min-w-0 flex-1">

                    <p className="text-xs font-semibold uppercase tracking-widest text-violet-400">
                        Final Vault — Phase II
                    </p>

                    <h2 className="mt-1 text-xl font-bold">
                        Recovery Manifest Workspace
                    </h2>

                    <p className="mt-1 text-sm text-slate-400">
                        {content.title}
                    </p>

                </div>

            </header>

            {/* INSTRUCTION */}

            <div className="whitespace-pre-wrap rounded-xl border border-slate-800 bg-slate-900 p-4 text-sm leading-relaxed text-slate-300">

                {content.instruction}

            </div>

            {/* METRICS */}

            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">

                {[
                    {
                        label: 'Evidence Sources',
                        value: recoveredEvidence.length,
                    },
                    {
                        label: 'Manifest Fields',
                        value: `${completedFields}/${fields.length}`,
                    },
                    {
                        label: 'Message Status',
                        value: messageProvided
                            ? 'Provided'
                            : 'Pending',
                    },
                    {
                        label: 'Message Bytes',
                        value: messageByteCount,
                    },
                ].map(metric => (

                    <article
                        key={metric.label}
                        className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                    >

                        <p className="text-xs text-slate-400">
                            {metric.label}
                        </p>

                        <p className="mt-2 break-words text-xl font-bold text-violet-300">
                            {metric.value}
                        </p>

                    </article>

                ))}

            </div>

            {/* MAIN WORKSPACE */}

            <div className="grid items-start gap-5 xl:grid-cols-2">

                {/* RECOVERED EVIDENCE PANEL */}

                <div className="space-y-4">

                    <div className="flex items-center gap-2">

                        <Database className="h-5 w-5 text-violet-400" />

                        <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-300">
                            Recovered Evidence
                        </h3>

                    </div>

                    <p className="text-xs leading-relaxed text-slate-500">
                        Inspect the recovered evidence from previous OSI layers
                        and correlate the relevant information with the
                        recovery manifest.
                    </p>

                    {orderedEvidence.length === 0 && (

                        <div className="flex items-start gap-3 rounded-xl border border-amber-500/30 bg-amber-500/10 p-4 text-amber-300">

                            <AlertCircle className="h-5 w-5 shrink-0" />

                            <div>

                                <p className="font-semibold">
                                    Evidence unavailable
                                </p>

                                <p className="mt-1 text-sm">
                                    Refresh the workspace to retrieve
                                    the recovered evidence.
                                </p>

                            </div>

                        </div>

                    )}

                    {orderedEvidence.map((record, index) => {

                        const layer =
                            readNumber(record, 'layerNumber')

                        const artifactId =
                            readString(record, 'artifactId')

                        const artifactType =
                            readString(record, 'artifactType')

                        const checksum =
                            readString(record, 'checksum')

                        const evidenceFields =
                            isRecord(record.fields)
                                ? record.fields
                                : {}

                        const layerName =
                            readString(record, 'layerName') ||
                            layerNames[layer] ||
                            'Unknown Layer'

                        return (

                            <details
                                key={`${artifactId}-${index}`}
                                className="rounded-xl border border-slate-800 bg-slate-900"
                            >

                                <summary className="flex cursor-pointer items-center gap-3 p-4">

                                    <div className="rounded-lg bg-violet-500/10 p-2">

                                        <Layers className="h-5 w-5 text-violet-400" />

                                    </div>

                                    <div className="min-w-0 flex-1">

                                        <p className="font-semibold text-violet-300">
                                            Layer {layer} — {layerName}
                                        </p>

                                        <p className="mt-1 break-all text-xs text-slate-500">
                                            {artifactType || 'Recovered Evidence'}
                                        </p>

                                    </div>

                                </summary>

                                <div className="space-y-4 border-t border-slate-800 p-4">

                                    {/* ARTIFACT METADATA */}

                                    <div className="space-y-3 rounded-lg border border-slate-800 bg-slate-950 p-3">

                                        <div>

                                            <p className="text-xs text-slate-500">
                                                Artifact ID
                                            </p>

                                            <p className="mt-1 break-all font-mono text-xs text-slate-300">
                                                {artifactId || '—'}
                                            </p>

                                        </div>

                                        <div>

                                            <p className="text-xs text-slate-500">
                                                Artifact Checksum
                                            </p>

                                            <p className="mt-1 break-all font-mono text-xs text-slate-300">
                                                {checksum || '—'}
                                            </p>

                                        </div>

                                    </div>

                                    {/* EVIDENCE FIELDS */}

                                    <div className="space-y-3">

                                        <h4 className="text-xs font-semibold uppercase tracking-widest text-slate-500">
                                            Recovered Fields
                                        </h4>

                                        {Object.entries(evidenceFields).map(
                                            ([field, value]) => (

                                                <div
                                                    key={field}
                                                    className="rounded-lg border border-slate-800 bg-slate-950 p-3"
                                                >

                                                    <p className="break-all font-mono text-xs font-semibold text-violet-300">
                                                        {field}
                                                    </p>

                                                    <pre className="mt-2 whitespace-pre-wrap break-all font-mono text-xs leading-relaxed text-slate-300">
                                                        {formatValue(value)}
                                                    </pre>

                                                </div>

                                            ),
                                        )}

                                        {Object.keys(evidenceFields).length === 0 && (

                                            <p className="text-xs text-slate-500">
                                                No recovered fields available.
                                            </p>

                                        )}

                                    </div>

                                </div>

                            </details>

                        )
                    })}

                </div>

                {/* MANIFEST EDITOR */}

                <div className="space-y-4">

                    <div className="flex items-center gap-2">

                        <FileText className="h-5 w-5 text-violet-400" />

                        <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-300">
                            Recovery Manifest
                        </h3>

                    </div>

                    {/* MANIFEST PROGRESS */}

                    <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4">

                        <div className="flex justify-between text-sm">

                            <span className="text-slate-400">
                                Fields completed
                            </span>

                            <span className="font-bold text-violet-300">
                                {completedFields}/{fields.length}
                            </span>

                        </div>

                        <div
                            role="progressbar"
                            aria-label="Manifest fields completed"
                            aria-valuemin={0}
                            aria-valuemax={fields.length}
                            aria-valuenow={completedFields}
                            className="h-2 overflow-hidden rounded-full bg-slate-800"
                        >

                            <div
                                className="h-full rounded-full bg-violet-500 transition-all"
                                style={{
                                    width: `${manifestProgress}%`,
                                }}
                            />

                        </div>

                    </div>

                    {/* MANIFEST FIELDS */}

                    {fields.map(definition => {

                        const value =
                            answer.fields[definition.field] ?? ''

                        const filled =
                            value.trim().length > 0

                        return (

                            <article
                                key={definition.field}
                                className="space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4"
                            >

                                <div className="flex flex-wrap items-center justify-between gap-2">

                                    <label
                                        htmlFor={`manifest-${definition.field}`}
                                        className="text-sm font-semibold"
                                    >
                                        {definition.label}
                                    </label>

                                    <div className="flex items-center gap-2">

                                        <span className="rounded-md bg-violet-500/10 px-2 py-1 text-xs text-violet-300">

                                            L{definition.sourceLayer}
                                            {' — '}
                                            {layerNames[definition.sourceLayer]}

                                        </span>

                                        {filled && (

                                            <CheckCircle2 className="h-4 w-4 text-slate-400" />

                                        )}

                                    </div>

                                </div>

                                <p className="text-xs leading-relaxed text-slate-500">
                                    {definition.description}
                                </p>

                                <input
                                    id={`manifest-${definition.field}`}
                                    type="text"
                                    value={value}
                                    disabled={busy}
                                    maxLength={16384}
                                    autoComplete="off"
                                    spellCheck={false}
                                    onChange={event =>
                                        updateField(
                                            definition.field,
                                            event.target.value,
                                        )
                                    }
                                    placeholder="Enter recovered value..."
                                    className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-3 font-mono text-sm text-slate-100 outline-none placeholder:text-slate-600 focus:border-violet-500 disabled:opacity-50"
                                />

                                <p className="font-mono text-[11px] text-slate-600">
                                    {definition.field}
                                </p>

                            </article>

                        )
                    })}

                </div>

            </div>

            {/* ORIGINAL MESSAGE RECONSTRUCTION */}

            <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-4">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-violet-500/10 p-2">

                        <Terminal className="h-5 w-5 text-violet-400" />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Original Message Reconstruction
                        </h3>

                        <p className="mt-1 text-xs text-slate-500">
                            Reconstruct the original recovered transmission.
                        </p>

                    </div>

                </div>

                <div className="flex flex-wrap gap-2">

                    <span className="rounded-md border border-slate-700 px-2 py-1 font-mono text-xs text-slate-400">
                        UTF-8
                    </span>

                    <span className="rounded-md border border-slate-700 px-2 py-1 font-mono text-xs text-slate-400">
                        SHA-256
                    </span>

                    <span className="rounded-md border border-slate-700 px-2 py-1 text-xs text-slate-400">
                        Whitespace sensitive
                    </span>

                </div>

                <label
                    htmlFor="osivault-original-message"
                    className="text-sm font-medium text-slate-300"
                >
                    Reconstructed Message
                </label>

                <textarea
                    id="osivault-original-message"
                    value={answer.text}
                    disabled={busy}
                    maxLength={16384}
                    spellCheck={false}
                    autoComplete="off"
                    rows={12}
                    onChange={event =>
                        updateMessage(event.target.value)
                    }
                    placeholder="Reconstruct the original transmission here..."
                    className="w-full resize-y rounded-xl border border-slate-700 bg-slate-950 p-4 font-mono text-sm leading-relaxed text-slate-100 outline-none placeholder:text-slate-600 focus:border-violet-500 disabled:opacity-50"
                />

                <div className="flex flex-wrap justify-between gap-2 text-xs text-slate-500">

                    <span>
                        Characters: {answer.text.length}
                    </span>

                    <span>
                        UTF-8 bytes: {messageByteCount}
                    </span>

                </div>

                <div className="flex items-start gap-3 rounded-lg border border-violet-500/20 bg-violet-500/5 p-3">

                    <Fingerprint className="h-5 w-5 shrink-0 text-violet-400" />

                    <p className="text-xs leading-relaxed text-slate-400">
                        Preserve the original message content, capitalization,
                        punctuation and whitespace. Message integrity is
                        verified by the recovery engine.
                    </p>

                </div>

            </article>

            {/* SUBMISSION RESULT */}

            {currentResult && (

                <div
                    role="status"
                    className={`flex items-start gap-3 rounded-xl border p-4 ${
                        currentResult.correct
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                            : 'border-amber-500/30 bg-amber-500/10 text-amber-300'
                    }`}
                >

                    {currentResult.correct
                        ? <CheckCircle2 className="h-5 w-5 shrink-0" />
                        : <AlertCircle className="h-5 w-5 shrink-0" />}

                    <div className="min-w-0 flex-1">

                        <p className="font-semibold">

                            {currentResult.correct
                                ? 'Recovery Manifest Verified'
                                : 'Manifest Verification Unsuccessful'}

                        </p>

                        <p className="mt-1 text-sm">
                            {currentResult.message}
                        </p>

                        {currentResult.correct && (

                            <p className="mt-2 text-sm font-semibold">

                                Awarded Score:
                                {' '}
                                {currentResult.awardedScore}
                                {' / '}
                                {currentResult.phaseMaxScore}

                            </p>

                        )}

                    </div>

                </div>

            )}

            {/* ACTIONS */}

            <footer className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-800 pt-4">

                <div>

                    <p className="text-sm text-slate-400">

                        Manifest:
                        {' '}

                        <span className="font-semibold text-violet-300">
                            {completedFields}/{fields.length}
                        </span>

                    </p>

                    <p className="mt-1 text-xs text-slate-500">

                        {validManifest
                            ? 'Ready for verification'
                            : 'Complete all required fields and the original message'}

                    </p>

                </div>

                <div className="flex flex-wrap gap-2">

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onReset}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
                    >

                        <RotateCcw className="h-4 w-4" />

                        Clear Manifest

                    </button>

                    <button
                        type="button"
                        disabled={
                            busy ||
                            !canSubmit ||
                            !validManifest
                        }
                        onClick={onSubmit}
                        className="flex items-center gap-2 rounded-lg bg-violet-600 px-4 py-2 text-sm font-semibold text-white hover:bg-violet-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <ShieldCheck className="h-5 w-5" />

                        {busy
                            ? 'Processing...'
                            : 'Verify Recovery Manifest'}

                    </button>

                </div>

            </footer>

        </section>
    )
}
