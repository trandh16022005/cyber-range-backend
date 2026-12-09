import { useState } from 'react'

import {
    Network,
    Globe2,
    Package,
    Search,
    Info,
    MapPin,
    FileText,
    ArrowRight,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type NetworkRecoveryToolProps = {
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
// PACKET EXPLORER
// ==================================================

function PacketExplorer({
                            records,
                        }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [search, setSearch] = useState('')

    const normalizedSearch =
        search.trim().toLowerCase()

    const filteredRecords = records.filter(record =>
        JSON.stringify(record)
            .toLowerCase()
            .includes(normalizedSearch),
    )

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Globe2 size={18} />

                Network Investigation Records

            </h4>

            {/* Conceptual network layer */}

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs font-semibold text-cyan-400">
                    Network Layer Overview
                </p>

                <div className="mt-4 flex items-center gap-2">

                    <div className="flex-1 rounded-lg border
                                    border-blue-500/30 bg-blue-500/10
                                    p-4 text-center text-xs text-blue-300">

                        Source

                    </div>

                    <ArrowRight
                        size={16}
                        className="shrink-0 text-slate-500"
                    />

                    <div className="flex-1 rounded-lg border
                                    border-cyan-500/30 bg-cyan-500/10
                                    p-4 text-center text-xs text-cyan-300">

                        Network

                    </div>

                    <ArrowRight
                        size={16}
                        className="shrink-0 text-slate-500"
                    />

                    <div className="flex-1 rounded-lg border
                                    border-violet-500/30 bg-violet-500/10
                                    p-4 text-center text-xs text-violet-300">

                        Destination

                    </div>

                </div>

                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                    Conceptual illustration of communication
                    between network endpoints.

                    This diagram is not a live network map.

                </p>

            </div>

            {/* Record search */}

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
                    aria-label="Search network records"
                    placeholder="Search network records..."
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

                <p className="rounded-lg border border-slate-700
                              bg-slate-900 p-6 text-center
                              text-xs text-slate-500">

                    No matching network records.

                </p>

            )}

            {filteredRecords.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(
                        record.id ?? `Record ${index + 1}`,
                    )}
                    record={record}
                />

            ))}

        </div>
    )
}

// ==================================================
// NETWORK TOPOLOGY VIEWER
// ==================================================

function NetworkTopologyViewer({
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

                <Network size={18} />

                Network Observation Workspace

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs font-semibold text-slate-200">

                    Observed Stations

                </p>

                <p className="mt-2 text-xs leading-relaxed text-slate-400">

                    Select an observation to inspect its
                    associated station and recorded information.

                    Stations are displayed in dataset order,
                    not reconstructed route order.

                </p>

                <div className="mt-4 grid gap-3 sm:grid-cols-2">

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
                                ? 'border-cyan-400 bg-cyan-950/40'
                                : 'border-slate-700 bg-slate-950 hover:border-slate-500'}`}
                        >

                            <div className="flex items-center gap-3">

                                <div className="shrink-0 rounded-lg
                                                bg-cyan-500/10 p-3">

                                    <MapPin
                                        size={20}
                                        className="text-cyan-400"
                                    />

                                </div>

                                <div className="min-w-0">

                                    <p className="break-all font-mono
                                                  text-xs text-slate-500">

                                        {formatValue(record.id)}

                                    </p>

                                    <p className="mt-1 break-all
                                                  text-sm font-semibold
                                                  text-slate-200">

                                        {formatValue(
                                            record.station ??
                                            record.node ??
                                            record.id,
                                        )}

                                    </p>

                                </div>

                            </div>

                        </button>

                    ))}

                </div>

                {records.length === 0 && (

                    <p className="mt-4 text-xs text-slate-500">

                        No station observations available.

                    </p>

                )}

            </div>

            {selectedRecord && (

                <RecordDetails
                    title="Selected Observation"
                    record={selectedRecord}
                />

            )}

            {/* Observation table */}

            <div className="overflow-x-auto rounded-lg
                            border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Observation ID</th>
                        <th className="p-3">Station</th>
                        <th className="p-3">Recorded Time</th>
                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-800">

                    {records.map((record, index) => (

                        <tr
                            key={`${String(record.id)}-${index}`}
                            className="bg-slate-900"
                        >

                            <td className="p-3 font-mono text-cyan-300">

                                {formatValue(record.id)}

                            </td>

                            <td className="p-3 text-slate-200">

                                {formatValue(
                                    record.station ?? record.node,
                                )}

                            </td>

                            <td className="p-3 font-mono text-slate-300">

                                {formatValue(
                                    record.timestamp ??
                                    record.time ??
                                    record.observedAt,
                                )}

                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            <div className="rounded-lg border border-cyan-900
                            bg-cyan-950/20 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    All observations belong to the fictional
                    OSIVault environment.

                    This workspace does not discover hosts,
                    probe networks or determine live routes.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// RECONSTRUCTION SCRATCHPAD
// ==================================================

function ReconstructionScratchpad() {

    const [draft, setDraft] = useState('')

    const characterCount = Array.from(draft).length

    const wordCount = draft.trim()
        ? draft.trim().split(/\s+/).length
        : 0

    const byteCount =
        new TextEncoder().encode(draft).length

    return (
        <div className="rounded-lg border
                        border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <FileText size={18} />

                Reconstruction Scratchpad

            </h4>

            <label
                htmlFor="osivault-network-scratchpad"
                className="mt-3 block text-xs text-slate-400"
            >

                Write your reconstruction notes.

            </label>

            <textarea
                id="osivault-network-scratchpad"
                value={draft}
                onChange={event =>
                    setDraft(event.target.value)
                }
                rows={5}
                maxLength={16384}
                spellCheck={false}
                placeholder="Enter your investigation notes..."
                className="mt-3 w-full resize-y rounded-lg
                           border border-slate-700 bg-slate-950
                           p-3 font-mono text-sm text-cyan-300
                           outline-none focus:border-cyan-500"
            />

            <div className="mt-3 grid grid-cols-3 gap-2">

                <div className="rounded-md border
                                border-slate-800 bg-slate-950 p-3">

                    <p className="text-xs text-slate-500">
                        Characters
                    </p>

                    <p className="mt-1 text-lg text-cyan-300">
                        {characterCount}
                    </p>

                </div>

                <div className="rounded-md border
                                border-slate-800 bg-slate-950 p-3">

                    <p className="text-xs text-slate-500">
                        Words
                    </p>

                    <p className="mt-1 text-lg text-cyan-300">
                        {wordCount}
                    </p>

                </div>

                <div className="rounded-md border
                                border-slate-800 bg-slate-950 p-3">

                    <p className="text-xs text-slate-500">
                        UTF-8 Bytes
                    </p>

                    <p className="mt-1 text-lg text-cyan-300">
                        {byteCount}
                    </p>

                </div>

            </div>

            <button
                type="button"
                onClick={() => setDraft('')}
                className="mt-4 rounded-md border
                           border-slate-700 px-3 py-2
                           text-xs text-slate-300
                           hover:bg-slate-800"
            >

                Clear Scratchpad

            </button>

            <p className="mt-3 text-xs leading-relaxed text-slate-500">

                Investigation notes are local and are not
                submitted automatically.

            </p>

        </div>
    )
}

// ==================================================
// FRAGMENT WORKSPACE
// ==================================================

function FragmentWorkspace({
                               records,
                           }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Package size={18} />

                Fragment Investigation Workspace

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs text-slate-500">

                    Available Fragments

                </p>

                <p className="mt-1 text-2xl font-semibold text-cyan-400">

                    {records.length}

                </p>

            </div>

            <div className="grid gap-3 sm:grid-cols-2">

                {records.map((record, index) => (

                    <RecordDetails
                        key={`${String(record.id)}-${index}`}
                        title={formatValue(
                            record.id ?? `Fragment ${index + 1}`,
                        )}
                        record={record}
                    />

                ))}

            </div>

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No fragment records available.

                </p>

            )}

            <ReconstructionScratchpad />

        </div>
    )
}

// ==================================================
// NETWORK RECOVERY TOOL
// ==================================================

function NetworkRecoveryTool({
                                 context,
                             }: NetworkRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 3) {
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

                {context.toolId === 'packet-explorer' && (

                    <PacketExplorer
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'topology-viewer' && (

                    <NetworkTopologyViewer
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'fragment-workspace' && (

                    <FragmentWorkspace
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

export default NetworkRecoveryTool
