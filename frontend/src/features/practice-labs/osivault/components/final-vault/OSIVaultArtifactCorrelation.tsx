import {
    Fingerprint,
    Link2,
    ArrowUp,
    ArrowDown,
    X,
    RotateCcw,
    ShieldCheck,
    CheckCircle2,
    AlertCircle,
} from 'lucide-react'

import type {
    OSIVaultFinalContentResponse,
    OSIVaultFinalAnswer,
    OSIVaultFinalSubmissionResult,
    OSIVaultRecord,
} from '../../osivault.types'

interface OSIVaultArtifactCorrelationProps {
    content: OSIVaultFinalContentResponse
    answer: OSIVaultFinalAnswer
    result: OSIVaultFinalSubmissionResult | null

    busy: boolean
    canSubmit: boolean

    onAnswerChange: (answer: OSIVaultFinalAnswer) => void
    onSubmit: () => void
    onReset: () => void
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

export default function OSIVaultArtifactCorrelation({
                                                        content,
                                                        answer,
                                                        result,
                                                        busy,
                                                        canSubmit,
                                                        onAnswerChange,
                                                        onSubmit,
                                                        onReset,
                                                    }: OSIVaultArtifactCorrelationProps) {

    const requiredCount =
        typeof content.metadata.requiredSelectionCount === 'number'
            ? content.metadata.requiredSelectionCount
            : 7

    const records = content.records.filter(
        record => readString(record, 'id') !== '',
    )

    const recordMap = new Map(
        records.map(record => [
            readString(record, 'id'),
            record,
        ]),
    )

    const orderedIds = answer.orderedIds

    const selectedRecords = orderedIds
        .map(id => recordMap.get(id))
        .filter(
            (record): record is OSIVaultRecord =>
                record !== undefined,
        )

    const validSelection =
        orderedIds.length === requiredCount &&
        selectedRecords.length === requiredCount &&
        new Set(orderedIds).size === requiredCount

    function updateOrder(ids: string[]) {

        if (busy) {
            return
        }

        onAnswerChange({
            selectedIds: [],
            orderedIds: ids,
            text: '',
            fields: {},
        })
    }

    function toggleRecord(id: string) {

        if (busy || !recordMap.has(id)) {
            return
        }

        if (orderedIds.includes(id)) {

            updateOrder(
                orderedIds.filter(item => item !== id),
            )

            return
        }

        if (orderedIds.length >= requiredCount) {
            return
        }

        updateOrder([
            ...orderedIds,
            id,
        ])
    }

    function removeRecord(index: number) {

        updateOrder(
            orderedIds.filter(
                (_, position) => position !== index,
            ),
        )
    }

    function moveRecord(
        index: number,
        direction: -1 | 1,
    ) {

        const target = index + direction

        if (
            busy ||
            index < 0 ||
            index >= orderedIds.length ||
            target < 0 ||
            target >= orderedIds.length
        ) {
            return
        }

        const next = [...orderedIds]

        const current = next[index]

        next[index] = next[target]
        next[target] = current

        updateOrder(next)
    }

    const referenceArtifacts =
        Array.isArray(content.metadata.referenceArtifacts)
            ? content.metadata.referenceArtifacts.filter(
                (value): value is OSIVaultRecord =>
                    typeof value === 'object' &&
                    value !== null &&
                    !Array.isArray(value),
            )
            : []

    return (
        <section className="space-y-5 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* HEADER */}

            <header className="flex flex-wrap items-center gap-4">

                <div className="rounded-xl border border-cyan-500/30 bg-cyan-500/10 p-3">

                    <Fingerprint className="h-8 w-8 text-cyan-400" />

                </div>

                <div className="flex-1">

                    <p className="text-xs font-semibold uppercase tracking-widest text-cyan-400">
                        Final Vault — Phase I
                    </p>

                    <h2 className="mt-1 text-xl font-bold">
                        Artifact Correlation Workspace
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

            <div className="grid grid-cols-3 gap-3">

                {[
                    {
                        label: 'Candidates',
                        value: records.length,
                    },
                    {
                        label: 'Required',
                        value: requiredCount,
                    },
                    {
                        label: 'Selected',
                        value: orderedIds.length,
                    },
                ].map(metric => (

                    <div
                        key={metric.label}
                        className="rounded-xl border border-slate-800 bg-slate-900 p-3"
                    >

                        <p className="text-xs text-slate-400">
                            {metric.label}
                        </p>

                        <p className="mt-1 text-2xl font-bold text-cyan-300">
                            {metric.value}
                        </p>

                    </div>

                ))}

            </div>

            {/* REFERENCE ARTIFACTS */}

            <details className="rounded-xl border border-slate-800 bg-slate-900 p-4">

                <summary className="cursor-pointer font-semibold text-slate-200">
                    Recovered Artifact References
                </summary>

                <div className="mt-4 space-y-3">

                    {referenceArtifacts.length === 0 && (

                        <p className="text-sm text-slate-500">
                            No reference records available.
                        </p>

                    )}

                    {referenceArtifacts.map((record, index) => {

                        const layer =
                            readNumber(record, 'layerNumber')

                        return (

                            <article
                                key={`${layer}-${index}`}
                                className="space-y-2 rounded-lg border border-slate-800 bg-slate-950 p-3"
                            >

                                <p className="font-semibold text-cyan-300">
                                    Layer {layer} — {layerNames[layer] ?? 'Unknown'}
                                </p>

                                {[
                                    'artifactId',
                                    'artifactType',
                                    'checksum',
                                    'evidenceReference',
                                ].map(field => (

                                    <div key={field}>

                                        <p className="text-xs text-slate-500">
                                            {field}
                                        </p>

                                        <p className="break-all font-mono text-xs text-slate-300">
                                            {readString(record, field) || '—'}
                                        </p>

                                    </div>

                                ))}

                            </article>

                        )
                    })}

                </div>

            </details>

            {/* MAIN WORKSPACE */}

            <div className="grid gap-5 xl:grid-cols-2">

                {/* CANDIDATES */}

                <div className="space-y-3">

                    <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-400">
                        Artifact Candidates
                    </h3>

                    <div className="max-h-[760px] space-y-3 overflow-y-auto pr-1">

                        {records.map(record => {

                            const id =
                                readString(record, 'id')

                            const layer =
                                readNumber(record, 'layerNumber')

                            const selected =
                                orderedIds.includes(id)

                            const disabled =
                                busy ||
                                (
                                    !selected &&
                                    orderedIds.length >= requiredCount
                                )

                            return (

                                <button
                                    key={id}
                                    type="button"
                                    disabled={disabled}
                                    aria-pressed={selected}
                                    onClick={() => toggleRecord(id)}
                                    className={`w-full space-y-3 rounded-xl border p-4 text-left transition ${
                                        selected
                                            ? 'border-cyan-500 bg-cyan-950/30'
                                            : 'border-slate-800 bg-slate-900 hover:border-slate-600'
                                    } disabled:cursor-not-allowed disabled:opacity-60`}
                                >

                                    <div className="flex items-center justify-between gap-2">

                                        <span className="font-mono text-sm font-semibold text-cyan-300">
                                            {id}
                                        </span>

                                        {selected && (

                                            <CheckCircle2 className="h-5 w-5 text-cyan-400" />

                                        )}

                                    </div>

                                    <p className="text-sm font-semibold">
                                        Layer {layer} — {layerNames[layer] ?? 'Unknown'}
                                    </p>

                                    {[
                                        'artifactId',
                                        'artifactType',
                                        'checksum',
                                        'evidenceReference',
                                    ].map(field => (

                                        <div key={field}>

                                            <p className="text-xs text-slate-500">
                                                {field}
                                            </p>

                                            <p className="break-all font-mono text-xs text-slate-300">
                                                {readString(record, field) || '—'}
                                            </p>

                                        </div>

                                    ))}

                                </button>

                            )
                        })}

                    </div>

                </div>

                {/* ORDERED CHAIN */}

                <div className="space-y-3">

                    <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-400">
                        Reconstructed Artifact Chain
                    </h3>

                    <p className="text-xs text-slate-500">
                        Arrange the selected records from Physical to Application.
                    </p>

                    {Array.from(
                        { length: requiredCount },
                        (_, index) => {

                            const id = orderedIds[index]

                            const record = id
                                ? recordMap.get(id)
                                : undefined

                            return (

                                <div key={index}>

                                    <article className={`rounded-xl border p-4 ${
                                        record
                                            ? 'border-cyan-500/30 bg-cyan-950/20'
                                            : 'border-dashed border-slate-700 bg-slate-900'
                                    }`}>

                                        <div className="flex items-center gap-3">

                                            <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-slate-800 font-bold text-cyan-300">
                                                {index + 1}
                                            </span>

                                            <div className="min-w-0 flex-1">

                                                <p className="text-xs text-slate-500">
                                                    {layerNames[index + 1]}
                                                </p>

                                                <p className="mt-1 break-all font-semibold">

                                                    {record
                                                        ? readString(record, 'id')
                                                        : 'Awaiting selection'}

                                                </p>

                                                {record && (

                                                    <p className="mt-1 break-all text-xs text-slate-400">
                                                        {readString(record, 'artifactType')}
                                                    </p>

                                                )}

                                            </div>

                                            {record && (

                                                <div className="flex gap-1">

                                                    <button
                                                        type="button"
                                                        title="Move up"
                                                        aria-label="Move artifact up"
                                                        disabled={busy || index === 0}
                                                        onClick={() => moveRecord(index, -1)}
                                                        className="rounded-md bg-slate-800 p-2 hover:bg-slate-700 disabled:opacity-30"
                                                    >
                                                        <ArrowUp className="h-4 w-4" />
                                                    </button>

                                                    <button
                                                        type="button"
                                                        title="Move down"
                                                        aria-label="Move artifact down"
                                                        disabled={
                                                            busy ||
                                                            index >= orderedIds.length - 1
                                                        }
                                                        onClick={() => moveRecord(index, 1)}
                                                        className="rounded-md bg-slate-800 p-2 hover:bg-slate-700 disabled:opacity-30"
                                                    >
                                                        <ArrowDown className="h-4 w-4" />
                                                    </button>

                                                    <button
                                                        type="button"
                                                        title="Remove"
                                                        aria-label="Remove artifact"
                                                        disabled={busy}
                                                        onClick={() => removeRecord(index)}
                                                        className="rounded-md bg-slate-800 p-2 text-slate-400 hover:text-red-400 disabled:opacity-30"
                                                    >
                                                        <X className="h-4 w-4" />
                                                    </button>

                                                </div>

                                            )}

                                        </div>

                                    </article>

                                    {index < requiredCount - 1 && (

                                        <div className="flex justify-center py-2">

                                            <Link2 className="h-4 w-4 text-slate-600" />

                                        </div>

                                    )}

                                </div>

                            )
                        },
                    )}

                </div>

            </div>

            {/* SUBMISSION RESULT */}

            {result?.phase === content.phase && (

                <div
                    role="status"
                    className={`flex items-start gap-3 rounded-xl border p-4 ${
                        result.correct
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                            : 'border-amber-500/30 bg-amber-500/10 text-amber-300'
                    }`}
                >

                    {result.correct
                        ? <CheckCircle2 className="h-5 w-5 shrink-0" />
                        : <AlertCircle className="h-5 w-5 shrink-0" />}

                    <div>

                        <p className="font-semibold">

                            {result.correct
                                ? 'Artifact Chain Verified'
                                : 'Verification Unsuccessful'}

                        </p>

                        <p className="mt-1 text-sm">
                            {result.message}
                        </p>

                    </div>

                </div>

            )}

            {/* ACTIONS */}

            <footer className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-800 pt-4">

                <p className="text-sm text-slate-400">

                    Selected:

                    <span className="ml-2 font-bold text-cyan-300">
                        {orderedIds.length}/{requiredCount}
                    </span>

                </p>

                <div className="flex flex-wrap gap-2">

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onReset}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
                    >

                        <RotateCcw className="h-4 w-4" />

                        Clear Selection

                    </button>

                    <button
                        type="button"
                        disabled={
                            busy ||
                            !canSubmit ||
                            !validSelection
                        }
                        onClick={onSubmit}
                        className="flex items-center gap-2 rounded-lg bg-cyan-600 px-4 py-2 text-sm font-semibold text-white hover:bg-cyan-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <ShieldCheck className="h-5 w-5" />

                        {busy
                            ? 'Processing...'
                            : 'Verify Artifact Chain'}

                    </button>

                </div>

            </footer>

        </section>
    )
}
