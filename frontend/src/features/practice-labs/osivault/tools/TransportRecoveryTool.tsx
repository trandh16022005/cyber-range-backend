import { useState } from 'react'

import {
    Activity,
    ArrowDownUp,
    ArrowUp,
    ArrowDown,
    FileText,
    Info,
    Search,
    Layers,
    RotateCcw,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type TransportRecoveryToolProps = {
    context: OSIVaultToolContext
}

function formatValue(value: unknown): string {

    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'object') {
        return JSON.stringify(value, null, 2)
    }

    return String(value)
}

// ==================================================
// SHARED RECORD DETAILS
// ==================================================

function RecordDetails({
                           title,
                           record,
                       }: {
    title: string
    record: OSIVaultToolRecord
}) {

    return (
        <section className="min-w-0 rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-slate-200">

                <Info size={16} className="text-cyan-400" />

                {title}

            </h4>

            <div className="mt-3 grid gap-3 sm:grid-cols-2">

                {Object.entries(record).map(([key, value]) => (

                    <div
                        key={key}
                        className="min-w-0 rounded-md border
                                   border-slate-800 bg-slate-950 p-3"
                    >

                        <p className="break-all text-xs text-slate-500">
                            {key}
                        </p>

                        <pre className="mt-2 whitespace-pre-wrap
                                        break-all font-mono text-xs
                                        leading-relaxed text-slate-300">

                            {formatValue(value)}

                        </pre>

                    </div>

                ))}

            </div>

        </section>
    )
}

// ==================================================
// SEGMENT INSPECTOR
// ==================================================

function SegmentInspector({
                              records,
                          }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [search, setSearch] = useState('')

    const [selectedIndex, setSelectedIndex] =
        useState<number | null>(null)

    const normalizedSearch =
        search.trim().toLowerCase()

    const filteredRecords = records
        .map((record, index) => ({ record, index }))
        .filter(({ record }) =>
            JSON.stringify(record)
                .toLowerCase()
                .includes(normalizedSearch),
        )

    const selectedRecord =
        selectedIndex === null
            ? undefined
            : records[selectedIndex]

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Activity size={18} />

                Transport Segment Inspector

            </h4>

            <div className="grid grid-cols-2 gap-3">

                <div className="rounded-lg border
                                border-slate-700 bg-slate-900 p-4">

                    <p className="text-xs text-slate-500">
                        Total Records
                    </p>

                    <p className="mt-1 text-2xl font-semibold text-cyan-400">
                        {records.length}
                    </p>

                </div>

                <div className="rounded-lg border
                                border-slate-700 bg-slate-900 p-4">

                    <p className="text-xs text-slate-500">
                        Visible Records
                    </p>

                    <p className="mt-1 text-2xl font-semibold text-slate-200">
                        {filteredRecords.length}
                    </p>

                </div>

            </div>

            <div className="relative">

                <Search
                    size={16}
                    className="absolute left-3 top-3 text-slate-500"
                />

                <input
                    type="search"
                    value={search}
                    onChange={event =>
                        setSearch(event.target.value)
                    }
                    aria-label="Search segment records"
                    placeholder="Search segment records..."
                    className="w-full rounded-lg border
                               border-slate-700 bg-slate-900
                               py-2.5 pl-10 pr-3 text-sm
                               text-slate-200 outline-none
                               focus:border-cyan-500"
                />

            </div>

            <div className="overflow-x-auto rounded-lg
                            border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Segment ID</th>
                        <th className="p-3">Conversation</th>
                        <th className="p-3">Position</th>
                        <th className="p-3">Details</th>
                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-800">

                    {filteredRecords.map(({ record, index }) => (

                        <tr
                            key={index}
                            className="bg-slate-900 hover:bg-slate-800"
                        >

                            <td className="p-3 font-mono text-cyan-300">

                                {formatValue(record.id)}

                            </td>

                            <td className="p-3 font-mono text-slate-200">

                                {formatValue(
                                    record.conversationId ??
                                    record.conversation,
                                )}

                            </td>

                            <td className="p-3 text-slate-300">

                                {formatValue(
                                    record.position ??
                                    record.sequence,
                                )}

                            </td>

                            <td className="p-3">

                                <button
                                    type="button"
                                    aria-pressed={selectedIndex === index}
                                    onClick={() =>
                                        setSelectedIndex(index)
                                    }
                                    className="rounded-md border
                                                   border-slate-700
                                                   px-3 py-1.5
                                                   text-xs text-cyan-300
                                                   hover:bg-slate-800"
                                >

                                    Inspect

                                </button>

                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            {filteredRecords.length === 0 && (

                <p className="rounded-lg border border-slate-700
                              bg-slate-900 p-6 text-center
                              text-xs text-slate-500">

                    No matching segment records.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Segment"
                    record={selectedRecord}
                />

            )}

        </div>
    )
}

// ==================================================
// SEQUENCE WORKSPACE
// ==================================================

function SequenceWorkspace({
                               records,
                           }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [order, setOrder] = useState<number[]>(
        () => records.map((_, index) => index),
    )

    function moveRecord(
        currentIndex: number,
        direction: -1 | 1,
    ) {

        setOrder(previous => {

            const targetIndex = currentIndex + direction

            if (
                targetIndex < 0 ||
                targetIndex >= previous.length
            ) {
                return previous
            }

            const next = [...previous]

            const current = next[currentIndex]

            next[currentIndex] = next[targetIndex]
            next[targetIndex] = current

            return next
        })
    }

    function resetOrder() {

        setOrder(records.map((_, index) => index))
    }

    return (
        <div className="space-y-4">

            <div className="flex flex-wrap items-center
                            justify-between gap-3">

                <h4 className="flex items-center gap-2
                               text-sm font-semibold text-cyan-400">

                    <ArrowDownUp size={18} />

                    Manual Sequence Workspace

                </h4>

                <button
                    type="button"
                    onClick={resetOrder}
                    className="inline-flex items-center gap-2
                               rounded-md border border-slate-700
                               px-3 py-2 text-xs text-slate-300
                               hover:bg-slate-800"
                >

                    <RotateCcw size={14} />

                    Reset Order

                </button>

            </div>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    Arrange the supplied simulated records
                    using the up and down controls.

                    This workspace does not determine
                    the correct sequence automatically.

                </p>

            </div>

            <div className="space-y-3">

                {order.map((recordIndex, position) => {

                    const record = records[recordIndex]

                    if (!record) {
                        return null
                    }

                    return (
                        <div
                            key={recordIndex}
                            className="rounded-lg border
                                       border-slate-700 bg-slate-900 p-4"
                        >

                            <div className="flex items-center gap-3">

                                <div className="flex h-10 w-10 shrink-0
                                                items-center justify-center
                                                rounded-lg border
                                                border-cyan-500/30
                                                bg-cyan-500/10
                                                font-mono text-sm
                                                text-cyan-300">

                                    {position + 1}

                                </div>

                                <div className="min-w-0 flex-1">

                                    <p className="break-all font-mono
                                                  text-xs text-cyan-300">

                                        {formatValue(record.id)}

                                    </p>

                                    <p className="mt-1 text-xs text-slate-400">

                                        Recorded sequence: {
                                        formatValue(
                                            record.sequence ??
                                            record.position,
                                        )
                                    }

                                    </p>

                                </div>

                                <div className="flex shrink-0 gap-2">

                                    <button
                                        type="button"
                                        disabled={position === 0}
                                        aria-label={`Move record ${position + 1} up`}
                                        onClick={() =>
                                            moveRecord(position, -1)
                                        }
                                        className="rounded-md border
                                                   border-slate-700 p-2
                                                   text-slate-300
                                                   hover:bg-slate-800
                                                   disabled:cursor-not-allowed
                                                   disabled:opacity-30"
                                    >

                                        <ArrowUp size={16} />

                                    </button>

                                    <button
                                        type="button"
                                        disabled={
                                            position === order.length - 1
                                        }
                                        aria-label={`Move record ${position + 1} down`}
                                        onClick={() =>
                                            moveRecord(position, 1)
                                        }
                                        className="rounded-md border
                                                   border-slate-700 p-2
                                                   text-slate-300
                                                   hover:bg-slate-800
                                                   disabled:cursor-not-allowed
                                                   disabled:opacity-30"
                                    >

                                        <ArrowDown size={16} />

                                    </button>

                                </div>

                            </div>

                            <div className="mt-3 grid gap-2 sm:grid-cols-2">

                                {Object.entries(record).map(([key, value]) => (

                                    <div
                                        key={key}
                                        className="min-w-0 rounded-md
                                                   border border-slate-800
                                                   bg-slate-950 p-3"
                                    >

                                        <p className="break-all text-xs text-slate-500">
                                            {key}
                                        </p>

                                        <pre className="mt-1 whitespace-pre-wrap
                                                        break-all font-mono
                                                        text-xs text-slate-300">

                                            {formatValue(value)}

                                        </pre>

                                    </div>

                                ))}

                            </div>

                        </div>
                    )
                })}

            </div>

            {order.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No sequence records available.

                </p>

            )}

            <div className="rounded-lg border
                            border-slate-700 bg-slate-950 p-4">

                <p className="text-xs font-semibold text-cyan-400">

                    Current Draft Order

                </p>

                <div className="mt-3 flex flex-wrap gap-2">

                    {order.map((recordIndex, position) => (

                        <span
                            key={recordIndex}
                            className="rounded-md border
                                       border-slate-700 bg-slate-900
                                       px-3 py-2 font-mono
                                       text-xs text-slate-300"
                        >

                            {position + 1}. {
                            formatValue(records[recordIndex]?.id)
                        }

                        </span>

                    ))}

                </div>

                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                    Draft order is local.
                    Submit your final sequence through
                    the mission panel.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// STREAM SCRATCHPAD
// ==================================================

function StreamScratchpad() {

    const [draft, setDraft] = useState('')

    const characterCount = Array.from(draft).length

    const byteCount =
        new TextEncoder().encode(draft).length

    const lineCount =
        draft.length === 0
            ? 0
            : draft.split(/\r\n|\r|\n/).length

    return (
        <div className="rounded-lg border
                        border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <FileText size={18} />

                Stream Reconstruction Scratchpad

            </h4>

            <label
                htmlFor="osivault-stream-scratchpad"
                className="mt-3 block text-xs text-slate-400"
            >

                Enter your reconstructed text or investigation notes.

            </label>

            <textarea
                id="osivault-stream-scratchpad"
                value={draft}
                onChange={event =>
                    setDraft(event.target.value)
                }
                rows={6}
                maxLength={16384}
                spellCheck={false}
                placeholder="Reconstruct your simulated data stream..."
                className="mt-3 w-full resize-y rounded-lg
                           border border-slate-700 bg-slate-950
                           p-3 font-mono text-sm text-cyan-300
                           outline-none focus:border-cyan-500"
            />

            <div className="mt-3 grid grid-cols-3 gap-2">

                {[
                    {
                        label: 'Characters',
                        value: characterCount,
                    },
                    {
                        label: 'UTF-8 Bytes',
                        value: byteCount,
                    },
                    {
                        label: 'Lines',
                        value: lineCount,
                    },
                ].map(item => (

                    <div
                        key={item.label}
                        className="rounded-md border
                                   border-slate-800 bg-slate-950 p-3"
                    >

                        <p className="text-xs text-slate-500">
                            {item.label}
                        </p>

                        <p className="mt-1 text-lg text-cyan-300">
                            {item.value}
                        </p>

                    </div>

                ))}

            </div>

            {draft.length > 0 && (

                <div className="mt-4 rounded-lg border
                                border-slate-800 bg-slate-950 p-4">

                    <p className="text-xs font-semibold text-slate-400">

                        Text Preview

                    </p>

                    <pre className="mt-3 max-h-64 overflow-y-auto
                                    whitespace-pre-wrap break-all
                                    font-mono text-xs leading-relaxed
                                    text-slate-200">

                        {draft}

                    </pre>

                </div>

            )}

            <button
                type="button"
                onClick={() => setDraft('')}
                className="mt-4 inline-flex items-center gap-2
                           rounded-md border border-slate-700
                           px-3 py-2 text-xs text-slate-300
                           hover:bg-slate-800"
            >

                <RotateCcw size={14} />

                Clear Scratchpad

            </button>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Scratchpad contents are local and are not
                submitted automatically.

            </p>

        </div>
    )
}

// ==================================================
// STREAM VIEWER
// ==================================================

function StreamViewer({
                          records,
                      }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Layers size={18} />

                Stream Investigation Records

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs text-slate-500">

                    Available Source Records

                </p>

                <p className="mt-1 text-2xl font-semibold text-cyan-400">

                    {records.length}

                </p>

            </div>

            {records.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(
                        record.id ?? `Stream Record ${index + 1}`,
                    )}
                    record={record}
                />

            ))}

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No stream records available.

                </p>

            )}

            <StreamScratchpad />

        </div>
    )
}

// ==================================================
// TRANSPORT RECOVERY TOOL
// ==================================================

function TransportRecoveryTool({
                                   context,
                               }: TransportRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 4) {
        return null
    }

    return (
        <OSIVaultToolShell
            tool={tool}
            disabled={context.disabled}
        >

            <div className="space-y-4">

                <div className="flex items-start gap-3
                                rounded-lg border border-cyan-900
                                bg-cyan-950/30 p-3">

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-cyan-400"
                    />

                    <div>

                        <p className="text-xs font-semibold text-cyan-400">

                            Mission Instruction

                        </p>

                        <p className="mt-1 text-xs leading-relaxed text-slate-300">

                            {context.instruction}

                        </p>

                    </div>

                </div>

                {context.toolId === 'segment-inspector' && (

                    <SegmentInspector
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'sequence-workspace' && (

                    <SequenceWorkspace
                        key={JSON.stringify([
                            context.missionId,
                            context.records,
                        ])}
                        records={context.records}
                    />

                )}

                {context.toolId === 'stream-viewer' && (

                    <StreamViewer
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {Object.keys(context.metadata).length > 0 && (

                    <RecordDetails
                        title="Reference Metadata"
                        record={context.metadata}
                    />

                )}

            </div>

        </OSIVaultToolShell>
    )
}

export default TransportRecoveryTool
