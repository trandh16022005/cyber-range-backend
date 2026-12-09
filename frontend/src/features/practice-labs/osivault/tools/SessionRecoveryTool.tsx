import { useState } from 'react'

import {
    Workflow,
    History,
    ShieldCheck,
    Search,
    Info,
    Clock,
    ArrowUp,
    ArrowDown,
    RotateCcw,
    FileText,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type SessionRecoveryToolProps = {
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
// SESSION ANALYZER
// ==================================================

function SessionAnalyzer({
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

                <Workflow size={18} />

                Session Investigation Records

            </h4>

            {/* Session overview */}

            <div className="grid grid-cols-2 gap-3">

                {[
                    {
                        label: 'Total Session Records',
                        value: records.length,
                    },
                    {
                        label: 'Visible Records',
                        value: filteredRecords.length,
                    },
                ].map(item => (

                    <div
                        key={item.label}
                        className="rounded-lg border
                                   border-slate-700 bg-slate-900 p-4"
                    >

                        <p className="text-xs text-slate-500">
                            {item.label}
                        </p>

                        <p className="mt-1 text-2xl font-semibold text-cyan-400">
                            {item.value}
                        </p>

                    </div>

                ))}

            </div>

            {/* Search */}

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
                    aria-label="Search session records"
                    placeholder="Search session records..."
                    className="w-full rounded-lg border
                               border-slate-700 bg-slate-900
                               py-2.5 pl-10 pr-3 text-sm
                               text-slate-200 outline-none
                               focus:border-cyan-500"
                />

            </div>

            {/* Session records */}

            <div className="overflow-x-auto rounded-lg
                            border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Record ID</th>
                        <th className="p-3">Session Reference</th>
                        <th className="p-3">Station</th>
                        <th className="p-3">State</th>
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
                                    record.sessionReference ??
                                    record.sessionId ??
                                    record.session,
                                )}

                            </td>

                            <td className="p-3 text-slate-300">

                                {formatValue(record.station)}

                            </td>

                            <td className="p-3 text-slate-300">

                                {formatValue(
                                    record.state ??
                                    record.status,
                                )}

                            </td>

                            <td className="p-3">

                                <button
                                    type="button"
                                    aria-pressed={
                                        selectedIndex === index
                                    }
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

                    No matching session records.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Session Record"
                    record={selectedRecord}
                />

            )}

        </div>
    )
}

// ==================================================
// TIMELINE EXPLORER
// ==================================================

function TimelineExplorer({
                              records,
                          }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [order, setOrder] = useState<number[]>(
        () => records.map((_, index) => index),
    )

    function moveEvent(
        position: number,
        direction: -1 | 1,
    ) {

        setOrder(previous => {

            const target = position + direction

            if (
                position < 0 ||
                position >= previous.length ||
                target < 0 ||
                target >= previous.length
            ) {
                return previous
            }

            const next = [...previous]

            const current = next[position]

            next[position] = next[target]
            next[target] = current

            return next
        })
    }

    function resetTimeline() {

        setOrder(records.map((_, index) => index))
    }

    return (
        <div className="space-y-4">

            <div className="flex flex-wrap items-center
                            justify-between gap-3">

                <h4 className="flex items-center gap-2
                               text-sm font-semibold text-cyan-400">

                    <History size={18} />

                    Session Timeline Explorer

                </h4>

                <button
                    type="button"
                    onClick={resetTimeline}
                    className="inline-flex items-center gap-2
                               rounded-md border border-slate-700
                               px-3 py-2 text-xs text-slate-300
                               hover:bg-slate-800"
                >

                    <RotateCcw size={14} />

                    Reset Timeline

                </button>

            </div>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    Inspect the supplied session events and
                    manually arrange your draft timeline.

                    The workspace does not automatically
                    determine the correct event sequence.

                </p>

            </div>

            {/* Interactive timeline */}

            <div className="space-y-4">

                {order.map((recordIndex, position) => {

                    const record = records[recordIndex]

                    if (!record) {
                        return null
                    }

                    return (
                        <div
                            key={recordIndex}
                            className="relative flex gap-3"
                        >

                            {/* Timeline connector */}

                            <div className="relative flex w-10
                                            shrink-0 justify-center">

                                {position < order.length - 1 && (

                                    <div className="absolute
                                                    bottom-[-16px]
                                                    top-10 w-px
                                                    bg-slate-700"
                                    />

                                )}

                                <div className="z-10 flex h-10 w-10
                                                items-center justify-center
                                                rounded-full border
                                                border-cyan-500/30
                                                bg-slate-900 font-mono
                                                text-sm text-cyan-300">

                                    {position + 1}

                                </div>

                            </div>

                            {/* Event card */}

                            <div className="min-w-0 flex-1 rounded-lg
                                            border border-slate-700
                                            bg-slate-900 p-4">

                                <div className="flex items-start
                                                justify-between gap-3">

                                    <div className="min-w-0">

                                        <p className="break-all font-mono
                                                      text-xs text-slate-500">

                                            {formatValue(record.id)}

                                        </p>

                                        <p className="mt-1 break-all
                                                      text-sm font-semibold
                                                      text-cyan-300">

                                            {formatValue(
                                                record.event ??
                                                record.eventType ??
                                                record.name,
                                            )}

                                        </p>

                                    </div>

                                    <div className="flex shrink-0 gap-2">

                                        <button
                                            type="button"
                                            disabled={position === 0}
                                            aria-label={`Move event ${position + 1} up`}
                                            onClick={() =>
                                                moveEvent(position, -1)
                                            }
                                            className="rounded-md border
                                                       border-slate-700 p-2
                                                       text-slate-300
                                                       hover:bg-slate-800
                                                       disabled:opacity-30"
                                        >

                                            <ArrowUp size={16} />

                                        </button>

                                        <button
                                            type="button"
                                            disabled={
                                                position === order.length - 1
                                            }
                                            aria-label={`Move event ${position + 1} down`}
                                            onClick={() =>
                                                moveEvent(position, 1)
                                            }
                                            className="rounded-md border
                                                       border-slate-700 p-2
                                                       text-slate-300
                                                       hover:bg-slate-800
                                                       disabled:opacity-30"
                                        >

                                            <ArrowDown size={16} />

                                        </button>

                                    </div>

                                </div>

                                <div className="mt-3 flex items-center
                                                gap-2 text-xs text-slate-400">

                                    <Clock size={15} />

                                    Elapsed seconds: {
                                    formatValue(
                                        record.elapsedSeconds,
                                    )
                                }

                                </div>

                                <div className="mt-3 grid gap-2
                                                sm:grid-cols-2">

                                    {Object.entries(record).map(
                                        ([key, value]) => (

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

                                        ),
                                    )}

                                </div>

                            </div>

                        </div>
                    )
                })}

            </div>

            {order.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No timeline events available.

                </p>

            )}

            {/* Draft timeline */}

            <div className="rounded-lg border
                            border-slate-700 bg-slate-950 p-4">

                <p className="text-xs font-semibold text-cyan-400">

                    Current Draft Timeline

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

                    This timeline is a local investigation draft.
                    Submit your final event order through
                    the mission panel.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// SESSION STATE VIEWER
// ==================================================

function SessionStateViewer({
                                records,
                            }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [selectedIndex, setSelectedIndex] =
        useState<number | null>(null)

    const selectedRecord =
        selectedIndex === null
            ? undefined
            : records[selectedIndex]

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <ShieldCheck size={18} />

                Session Recovery State Viewer

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs leading-relaxed text-slate-400">

                    Compare the checkpoint, integrity and
                    recovery-state information associated
                    with each simulated session record.

                </p>

            </div>

            <div className="grid gap-3 lg:grid-cols-2">

                {records.map((record, index) => (

                    <button
                        key={`${String(record.id)}-${index}`}
                        type="button"
                        aria-pressed={selectedIndex === index}
                        onClick={() =>
                            setSelectedIndex(index)
                        }
                        className={`min-w-0 rounded-lg border
                                    p-4 text-left transition-colors
                                    ${selectedIndex === index
                            ? 'border-cyan-400 bg-cyan-950/30'
                            : 'border-slate-700 bg-slate-900 hover:border-slate-500'}`}
                    >

                        <div className="flex items-center gap-3">

                            <div className="shrink-0 rounded-lg
                                            bg-cyan-500/10 p-3">

                                <Workflow
                                    size={20}
                                    className="text-cyan-400"
                                />

                            </div>

                            <div className="min-w-0">

                                <p className="text-xs text-slate-500">

                                    Recovery Record

                                </p>

                                <p className="mt-1 break-all font-mono
                                              text-sm font-semibold
                                              text-cyan-300">

                                    {formatValue(record.id)}

                                </p>

                            </div>

                        </div>

                        <div className="mt-4 space-y-2">

                            {[
                                {
                                    label: 'Checkpoint',
                                    value: record.checkpoint,
                                },
                                {
                                    label: 'Integrity',
                                    value: record.integrity,
                                },
                                {
                                    label: 'Recovery State',
                                    value:
                                        record.recoveryState ??
                                        record.state,
                                },
                            ].map(item => (

                                <div
                                    key={item.label}
                                    className="flex flex-wrap items-center
                                               justify-between gap-2
                                               rounded-md border
                                               border-slate-800
                                               bg-slate-950 p-3"
                                >

                                    <span className="text-xs text-slate-500">

                                        {item.label}

                                    </span>

                                    <span className="break-all font-mono
                                                     text-xs text-slate-200">

                                        {formatValue(item.value)}

                                    </span>

                                </div>

                            ))}

                        </div>

                    </button>

                ))}

            </div>

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No session recovery records available.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Recovery State"
                    record={selectedRecord}
                />

            )}

            <SessionNotes />

        </div>
    )
}

// ==================================================
// SESSION INVESTIGATION NOTES
// ==================================================

function SessionNotes() {

    const [notes, setNotes] = useState('')

    return (
        <div className="rounded-lg border
                        border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <FileText size={18} />

                Session Investigation Notes

            </h4>

            <label
                htmlFor="osivault-session-notes"
                className="mt-3 block text-xs text-slate-400"
            >

                Record your observations and recovery conclusions.

            </label>

            <textarea
                id="osivault-session-notes"
                value={notes}
                onChange={event =>
                    setNotes(event.target.value)
                }
                rows={5}
                maxLength={16384}
                placeholder="Enter your session investigation notes..."
                className="mt-3 w-full resize-y rounded-lg
                           border border-slate-700 bg-slate-950
                           p-3 font-mono text-sm text-cyan-300
                           outline-none focus:border-cyan-500"
            />

            <div className="mt-3 flex flex-wrap items-center
                            justify-between gap-3">

                <span className="text-xs text-slate-500">

                    {notes.length} / 16384 code units

                </span>

                <button
                    type="button"
                    onClick={() => setNotes('')}
                    className="inline-flex items-center gap-2
                               rounded-md border border-slate-700
                               px-3 py-2 text-xs text-slate-300
                               hover:bg-slate-800"
                >

                    <RotateCcw size={14} />

                    Clear Notes

                </button>

            </div>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Notes are stored locally in this component
                and are not submitted automatically.

            </p>

        </div>
    )
}

// ==================================================
// SESSION RECOVERY TOOL
// ==================================================

function SessionRecoveryTool({
                                 context,
                             }: SessionRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 5) {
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

                {/* Session Analyzer */}

                {context.toolId === 'session-analyzer' && (

                    <SessionAnalyzer
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {/* Timeline Explorer */}

                {context.toolId === 'timeline-explorer' && (

                    <TimelineExplorer
                        key={JSON.stringify([
                            context.missionId,
                            context.records,
                        ])}
                        records={context.records}
                    />

                )}

                {/* Session State Viewer */}

                {context.toolId === 'session-state-viewer' && (

                    <SessionStateViewer
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {/* Reference Metadata */}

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

export default SessionRecoveryTool
