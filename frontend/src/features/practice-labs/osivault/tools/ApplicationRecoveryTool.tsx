import { useState } from 'react'

import {
    AppWindow,
    FileText,
    ShieldCheck,
    Search,
    Info,
    ArrowUp,
    ArrowDown,
    RotateCcw,
    MessageSquare,
    Layers,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type ApplicationRecoveryToolProps = {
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
// CONCEPTUAL MESSAGE STRUCTURE
// ==================================================

function MessageStructure() {

    const [activeSection, setActiveSection] =
        useState<string | null>(null)

    const sections = [
        {
            id: 'protocol',
            title: 'Protocol Information',
            description:
                'Identifies the communication format used by an application.',
            style:
                'border-blue-500/30 bg-blue-500/10 text-blue-300',
        },
        {
            id: 'headers',
            title: 'Message Headers',
            description:
                'Contains metadata associated with an application message.',
            style:
                'border-violet-500/30 bg-violet-500/10 text-violet-300',
        },
        {
            id: 'body',
            title: 'Message Body',
            description:
                'Contains the application-level message content.',
            style:
                'border-cyan-500/30 bg-cyan-500/10 text-cyan-300',
        },
        {
            id: 'integrity',
            title: 'Integrity Information',
            description:
                'Provides information used to assess message consistency.',
            style:
                'border-slate-600 bg-slate-800 text-slate-300',
        },
    ]

    const selectedSection = sections.find(
        section => section.id === activeSection,
    )

    return (
        <div className="rounded-lg border
                        border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Layers size={18} />

                Conceptual Application Message

            </h4>

            <div className="mt-4 space-y-2">

                {sections.map(section => (

                    <button
                        key={section.id}
                        type="button"
                        aria-pressed={
                            activeSection === section.id
                        }
                        onClick={() =>
                            setActiveSection(section.id)
                        }
                        className={`w-full rounded-lg border
                                    px-4 py-4 text-left
                                    text-xs font-semibold
                                    transition-colors
                                    ${section.style}
                                    ${activeSection === section.id
                            ? 'ring-2 ring-cyan-400'
                            : 'hover:brightness-125'}`}
                    >

                        {section.title}

                    </button>

                ))}

            </div>

            <div className="mt-3 min-h-20 rounded-md
                            border border-slate-800
                            bg-slate-950 p-3">

                {selectedSection ? (

                    <>

                        <p className="text-xs font-semibold text-cyan-300">

                            {selectedSection.title}

                        </p>

                        <p className="mt-2 text-xs leading-relaxed text-slate-400">

                            {selectedSection.description}

                        </p>

                    </>

                ) : (

                    <p className="text-xs text-slate-500">

                        Select a message section to inspect
                        its conceptual purpose.

                    </p>

                )}

            </div>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Educational illustration for the fictional
                OSIVault application protocol.

                Actual message structures vary by protocol.

            </p>

        </div>
    )
}

// ==================================================
// PROTOCOL INSPECTOR
// ==================================================

function ProtocolInspector({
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

                <AppWindow size={18} />

                Application Protocol Inspector

            </h4>

            <MessageStructure />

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
                    aria-label="Search protocol records"
                    placeholder="Search application records..."
                    className="w-full rounded-lg border
                               border-slate-700 bg-slate-900
                               py-2.5 pl-10 pr-3 text-sm
                               text-slate-200 outline-none
                               focus:border-cyan-500"
                />

            </div>

            <p className="text-xs text-slate-500">

                Showing {filteredRecords.length} of {records.length} records

            </p>

            <div className="overflow-x-auto rounded-lg
                            border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Record ID</th>
                        <th className="p-3">Field</th>
                        <th className="p-3">Value</th>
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

                            <td className="p-3 text-slate-200">

                                {formatValue(
                                    record.field ??
                                    record.name ??
                                    record.header,
                                )}

                            </td>

                            <td className="p-3 break-all font-mono text-slate-300">

                                {formatValue(
                                    record.value ??
                                    record.content,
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

                    No matching application records.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Protocol Record"
                    record={selectedRecord}
                />

            )}

        </div>
    )
}

// ==================================================
// MESSAGE SCRATCHPAD
// ==================================================

function MessageScratchpad() {

    const [draft, setDraft] = useState('')

    const characterCount = Array.from(draft).length

    const byteCount =
        new TextEncoder().encode(draft).length

    const wordCount = draft.trim()
        ? draft.trim().split(/\s+/).length
        : 0

    return (
        <section className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <FileText size={18} />

                Message Reconstruction Scratchpad

            </h4>

            <label
                htmlFor="osivault-message-draft"
                className="mt-3 block text-xs text-slate-400"
            >

                Write your reconstructed message or investigation notes.

            </label>

            <textarea
                id="osivault-message-draft"
                value={draft}
                onChange={event =>
                    setDraft(event.target.value)
                }
                rows={6}
                maxLength={16384}
                spellCheck={false}
                placeholder="Enter your reconstructed message..."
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
                        label: 'Words',
                        value: wordCount,
                    },
                    {
                        label: 'UTF-8 Bytes',
                        value: byteCount,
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

                Scratchpad contents are local investigation
                notes and are not submitted automatically.

            </p>

        </section>
    )
}

// ==================================================
// MESSAGE BUILDER
// ==================================================

function MessageBuilder({
                            records,
                        }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [order, setOrder] = useState<number[]>(
        () => records.map((_, index) => index),
    )

    function moveFragment(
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

    function resetOrder() {

        setOrder(records.map((_, index) => index))
    }

    return (
        <div className="space-y-4">

            <div className="flex flex-wrap items-center
                            justify-between gap-3">

                <h4 className="flex items-center gap-2
                               text-sm font-semibold text-cyan-400">

                    <MessageSquare size={18} />

                    Message Reconstruction Workspace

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

                    Inspect the supplied message fragments
                    and arrange them manually.

                    The workspace does not determine
                    the correct order automatically.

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

                                        Recorded position: {
                                        formatValue(
                                            record.position ??
                                            record.sequence,
                                        )
                                    }

                                    </p>

                                </div>

                                <div className="flex shrink-0 gap-2">

                                    <button
                                        type="button"
                                        disabled={position === 0}
                                        aria-label={`Move fragment ${position + 1} up`}
                                        onClick={() =>
                                            moveFragment(position, -1)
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
                                        aria-label={`Move fragment ${position + 1} down`}
                                        onClick={() =>
                                            moveFragment(position, 1)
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

                            <div className="mt-3 rounded-md border
                                            border-slate-800
                                            bg-slate-950 p-3">

                                <p className="text-xs text-slate-500">

                                    Fragment Content

                                </p>

                                <pre className="mt-2 whitespace-pre-wrap
                                                break-all font-mono
                                                text-xs leading-relaxed
                                                text-slate-200">

                                    {formatValue(
                                        record.content ??
                                        record.text ??
                                        record.message,
                                    )}

                                </pre>

                            </div>

                            <details className="mt-3 rounded-md border
                                                border-slate-800
                                                bg-slate-950 p-3">

                                <summary className="cursor-pointer text-xs text-slate-400">

                                    Additional Record Information

                                </summary>

                                <pre className="mt-3 whitespace-pre-wrap
                                                break-all font-mono
                                                text-xs text-slate-300">

                                    {JSON.stringify(record, null, 2)}

                                </pre>

                            </details>

                        </div>
                    )
                })}

            </div>

            {order.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No message fragments available.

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

                    Submit your final fragment sequence
                    through the mission panel.

                </p>

            </div>

            <MessageScratchpad />

        </div>
    )
}

// ==================================================
// MESSAGE VERIFIER
// ==================================================

function MessageVerifier({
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

                Application Message Verification

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs leading-relaxed text-slate-400">

                    Compare the origin, integrity information
                    and reported state of each recovered
                    application message.

                    Inspect the supplied reference metadata
                    before submitting your conclusion.

                </p>

            </div>

            <div className="grid gap-3 lg:grid-cols-2">

                {records.map((record, index) => (

                    <button
                        key={`${String(record.id)}-${index}`}
                        type="button"
                        aria-pressed={
                            selectedIndex === index
                        }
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

                                <MessageSquare
                                    size={20}
                                    className="text-cyan-400"
                                />

                            </div>

                            <div className="min-w-0">

                                <p className="text-xs text-slate-500">

                                    Message Record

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
                                    label: 'Origin',
                                    value:
                                        record.origin ??
                                        record.originStation,
                                },
                                {
                                    label: 'Message ID',
                                    value: record.messageId,
                                },
                                {
                                    label: 'Integrity Label',
                                    value:
                                        record.integrityLabel ??
                                        record.integrity,
                                },
                                {
                                    label: 'Message Status',
                                    value:
                                        record.status ??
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

                    No message verification records available.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Message Record"
                    record={selectedRecord}
                />

            )}

            <div className="rounded-lg border border-cyan-900
                            bg-cyan-950/20 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    This workspace displays fictional message
                    verification records.

                    Selecting a record does not verify the
                    mission or authorize the Final Vault.

                    Verification is performed by the
                    backend validation engine.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// APPLICATION RECOVERY TOOL
// ==================================================

function ApplicationRecoveryTool({
                                     context,
                                 }: ApplicationRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 7) {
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

                {/* Protocol Inspector */}

                {context.toolId === 'protocol-inspector' && (

                    <ProtocolInspector
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {/* Message Builder */}

                {context.toolId === 'message-builder' && (

                    <MessageBuilder
                        key={JSON.stringify([
                            context.missionId,
                            context.records,
                        ])}
                        records={context.records}
                    />

                )}

                {/* Message Verifier */}

                {context.toolId === 'message-verifier' && (

                    <MessageVerifier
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

export default ApplicationRecoveryTool
