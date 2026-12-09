import { useState } from 'react'

import {
    Layers,
    ShieldCheck,
    Package,
    Binary,
    Info,
    Search,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type DataLinkRecoveryToolProps = {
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
        <section
            className="min-w-0 rounded-lg border
                       border-slate-700 bg-slate-900 p-4"
        >

            <h4 className="flex items-center gap-2 text-sm font-semibold text-slate-200">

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

                        <pre
                            className="mt-2 whitespace-pre-wrap
                                       break-all font-mono text-xs
                                       leading-relaxed text-slate-300"
                        >
                            {formatValue(value)}
                        </pre>

                    </div>

                ))}

            </div>

        </section>
    )
}

// ==================================================
// CONCEPTUAL FRAME STRUCTURE
// ==================================================

function FrameStructure() {

    const [activeSection, setActiveSection] =
        useState<string | null>(null)

    const sections = [

        {
            id: 'header',
            title: 'Header',
            description:
                'Contains addressing and control information associated with the frame.',
            style:
                'border-blue-500/40 bg-blue-500/10 text-blue-300',
        },
        {
            id: 'payload',
            title: 'Payload',
            description:
                'Contains the data carried by the frame.',
            style:
                'border-cyan-500/40 bg-cyan-500/10 text-cyan-300',
        },
        {
            id: 'trailer',
            title: 'Trailer',
            description:
                'May contain integrity-checking information, depending on the frame format.',
            style:
                'border-violet-500/40 bg-violet-500/10 text-violet-300',
        },
    ]

    const selectedSection = sections.find(
        section => section.id === activeSection,
    )

    return (
        <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Layers size={18} />

                Conceptual Frame Structure

            </h4>

            <div className="mt-4 grid grid-cols-[1fr_2fr_1fr] gap-2">

                {sections.map(section => (

                    <button
                        key={section.id}
                        type="button"
                        aria-pressed={activeSection === section.id}
                        onClick={() =>
                            setActiveSection(section.id)
                        }
                        className={`min-w-0 rounded-lg border
                                    px-2 py-6 text-xs font-semibold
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

            <div className="mt-3 min-h-16 rounded-md border border-slate-800 bg-slate-950 p-3">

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
                        Select a frame section to inspect its conceptual role.
                    </p>

                )}

            </div>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Educational illustration only.
                Actual frame layouts vary by protocol.
                Sections are not drawn to byte scale.

            </p>

        </div>
    )
}

// ==================================================
// FRAME INSPECTOR
// ==================================================

function FrameInspector({
                            records,
                        }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [search, setSearch] = useState('')

    const normalizedSearch = search.trim().toLowerCase()

    const filteredRecords = records.filter(record =>
        JSON.stringify(record)
            .toLowerCase()
            .includes(normalizedSearch),
    )

    return (
        <div className="space-y-4">

            <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Layers size={18} />

                Frame Investigation Records

            </div>

            <FrameStructure />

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
                    placeholder="Search frame records..."
                    aria-label="Search frame records"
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

            {filteredRecords.length === 0 && (

                <div className="rounded-lg border border-slate-700 bg-slate-900 p-6 text-center text-xs text-slate-500">

                    No matching records.

                </div>

            )}

            {filteredRecords.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(record.id ?? `Record ${index + 1}`)}
                    record={record}
                />

            ))}

        </div>
    )
}

// ==================================================
// FRAME INTEGRITY CHECKER
// ==================================================

function FrameIntegrityChecker({
                                   records,
                               }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <ShieldCheck size={18} />

                Frame Integrity Records

            </div>

            <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

                <p className="text-xs leading-relaxed text-slate-400">

                    Examine the expected and observed integrity
                    information provided for each simulated frame.

                    Record your conclusions in the mission panel.

                </p>

            </div>

            <div className="overflow-x-auto rounded-lg border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>

                        <th className="p-3">Frame ID</th>

                        <th className="p-3">Expected</th>

                        <th className="p-3">Observed</th>

                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-800">

                    {records.map((record, index) => (

                        <tr
                            key={`${String(record.id)}-${index}`}
                            className="bg-slate-900 hover:bg-slate-800"
                        >

                            <td className="p-3 font-mono text-cyan-300">

                                {formatValue(record.id)}

                            </td>

                            <td className="p-3 font-mono text-slate-200">

                                {formatValue(record.expected)}

                            </td>

                            <td className="p-3 font-mono text-slate-200">

                                {formatValue(record.observed)}

                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No integrity records available.

                </p>

            )}

            <div className="rounded-lg border border-slate-700 bg-slate-900 p-3">

                <p className="text-xs text-slate-500">

                    Available Frame Records

                </p>

                <p className="mt-1 text-2xl font-semibold text-cyan-400">

                    {records.length}

                </p>

            </div>

            <div className="rounded-lg border border-cyan-900 bg-cyan-950/20 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    Integrity values are supplied by the simulated dataset.
                    This workspace does not calculate a real Ethernet FCS
                    or capture network traffic.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// EDUCATIONAL HEX SCRATCHPAD
// ==================================================

function HexScratchpad() {

    const [input, setInput] = useState('')

    const normalized = input.replace(/\s/g, '')

    const valid = /^[0-9a-fA-F]*$/.test(normalized)

    const completeBytes = Math.floor(normalized.length / 2)

    const groups = valid
        ? normalized.toUpperCase().match(/.{1,2}/g) ?? []
        : []

    return (
        <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Binary size={18} />

                Hex Scratchpad

            </h4>

            <label
                htmlFor="osivault-hex-scratchpad"
                className="mt-3 block text-xs text-slate-400"
            >

                Enter hexadecimal data for manual inspection.

            </label>

            <textarea
                id="osivault-hex-scratchpad"
                value={input}
                onChange={event =>
                    setInput(event.target.value)
                }
                rows={4}
                maxLength={4096}
                spellCheck={false}
                placeholder="00 01 02 03..."
                className="mt-3 w-full resize-y rounded-lg
                           border border-slate-700 bg-slate-950
                           p-3 font-mono text-sm text-cyan-300
                           outline-none focus:border-cyan-500"
            />

            {!valid && (

                <p className="mt-3 text-xs text-amber-400">

                    Use hexadecimal characters 0–9 and A–F only.

                </p>

            )}

            {valid && (

                <>

                    <div className="mt-3 grid grid-cols-3 gap-2">

                        <div className="rounded-md border border-slate-800 bg-slate-950 p-3">

                            <p className="text-xs text-slate-500">
                                Hex Digits
                            </p>

                            <p className="mt-1 text-lg text-cyan-300">
                                {normalized.length}
                            </p>

                        </div>

                        <div className="rounded-md border border-slate-800 bg-slate-950 p-3">

                            <p className="text-xs text-slate-500">
                                Full Bytes
                            </p>

                            <p className="mt-1 text-lg text-cyan-300">
                                {completeBytes}
                            </p>

                        </div>

                        <div className="rounded-md border border-slate-800 bg-slate-950 p-3">

                            <p className="text-xs text-slate-500">
                                Full Byte Bits
                            </p>

                            <p className="mt-1 text-lg text-cyan-300">
                                {completeBytes * 8}
                            </p>

                        </div>

                    </div>

                    {normalized.length % 2 !== 0 && (

                        <p className="mt-3 text-xs text-amber-400">

                            The final hexadecimal digit is an incomplete byte.

                        </p>

                    )}

                    {groups.length > 0 && (

                        <div className="mt-4 flex max-h-48 flex-wrap gap-2 overflow-y-auto">

                            {groups.map((group, index) => (

                                <span
                                    key={index}
                                    className={`rounded border px-2 py-1
                                                font-mono text-xs
                                                ${group.length === 2
                                        ? 'border-slate-700 bg-slate-950 text-cyan-300'
                                        : 'border-amber-700 text-amber-400'}`}
                                >

                                    {group}

                                </span>

                            ))}

                        </div>

                    )}

                </>

            )}

            <button
                type="button"
                onClick={() => setInput('')}
                className="mt-4 rounded-md border border-slate-700
                           px-3 py-2 text-xs text-slate-300
                           hover:bg-slate-800"
            >

                Clear Scratchpad

            </button>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Local investigation only.
                Scratchpad contents are not submitted automatically.

            </p>

        </div>
    )
}

// ==================================================
// PAYLOAD WORKSPACE
// ==================================================

function PayloadWorkspace({
                              records,
                          }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Package size={18} />

                Frame Payload Workspace

            </div>

            <FrameStructure />

            {records.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(record.id ?? `Record ${index + 1}`)}
                    record={record}
                />

            ))}

            <HexScratchpad />

        </div>
    )
}

// ==================================================
// DATA LINK RECOVERY TOOL
// ==================================================

function DataLinkRecoveryTool({
                                  context,
                              }: DataLinkRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 2) {
        return null
    }

    return (
        <OSIVaultToolShell
            tool={tool}
            disabled={context.disabled}
        >

            <div className="space-y-4">

                <div className="flex items-start gap-3 rounded-lg border border-cyan-900 bg-cyan-950/30 p-3">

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

                {context.toolId === 'frame-inspector' && (

                    <FrameInspector
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'integrity-checker' && (

                    <FrameIntegrityChecker
                        records={context.records}
                    />

                )}

                {context.toolId === 'payload-workspace' && (

                    <PayloadWorkspace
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

export default DataLinkRecoveryTool
