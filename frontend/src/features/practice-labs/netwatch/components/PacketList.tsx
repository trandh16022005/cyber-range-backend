import { useMemo } from 'react'

import {
    List,
    CheckCircle2,
    SearchX,
    MousePointer2,
} from 'lucide-react'

import type {
    NetworkPacketResponse,
    NetworkAssetResponse,
} from '../netwatch.types'

import {
    formatPacketTime,
    resolveEndpointHostname,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface PacketListProps {
    packets: NetworkPacketResponse[]

    assets: NetworkAssetResponse[]

    activePacketId: string | null

    selectedPacketId: string | null

    onPacketClick: (packetId: string) => void
}

// ==================================================
// PROTOCOL COLORS
// ==================================================

const protocolColors: Record<string, string> = {
    DNS: 'bg-cyan-500/10 text-cyan-300',
    TCP: 'bg-slate-700 text-slate-300',
    UDP: 'bg-blue-500/10 text-blue-300',
    HTTP: 'bg-sky-500/10 text-sky-300',
    HTTPS: 'bg-indigo-500/10 text-indigo-300',
    TLS: 'bg-indigo-500/10 text-indigo-300',
    ICMP: 'bg-amber-500/10 text-amber-300',
    SMB: 'bg-violet-500/10 text-violet-300',
    SMTP: 'bg-teal-500/10 text-teal-300',
    IMAPS: 'bg-teal-500/10 text-teal-300',
    SSH: 'bg-purple-500/10 text-purple-300',
}

// ==================================================
// TABLE CONFIGURATION
// ==================================================

const headerClassName =
    'whitespace-nowrap px-3 py-3 text-left ' +
    'text-xs font-semibold text-slate-400'

const cellClassName =
    'whitespace-nowrap px-3 py-2.5 text-xs'

// ==================================================
// PACKET LIST COMPONENT
// ==================================================

function PacketList({
                        packets,
                        assets,
                        activePacketId,
                        selectedPacketId,
                        onPacketClick,
                    }: PacketListProps) {

    // ==============================================
    // SORT PACKETS BY FRAME NUMBER
    // ==============================================

    const sortedPackets = useMemo(
        () => [...packets].sort(
            (first, second) =>
                first.frameNumber - second.frameNumber
        ),
        [packets]
    )

    // ==============================================
    // RESOLVE ENDPOINT HOSTNAMES
    // ==============================================

    const endpointLabels = useMemo(() => {

        const labels = new Map<string, string>()

        for (const packet of packets) {

            for (const ipAddress of [
                packet.sourceIp,
                packet.destinationIp,
            ]) {

                if (!labels.has(ipAddress)) {

                    labels.set(
                        ipAddress,
                        resolveEndpointHostname(
                            ipAddress,
                            assets
                        )
                    )
                }
            }
        }

        return labels

    }, [packets, assets])

    // ==============================================
    // GET PROTOCOL COLOR
    // ==============================================

    function getProtocolColor(
        protocol: string
    ): string {

        return protocolColors[
            protocol.toUpperCase()
            ] ?? 'bg-slate-700 text-slate-300'
    }

    // ==============================================
    // RENDER ENDPOINT
    // ==============================================

    function renderEndpoint(
        ipAddress: string
    ) {

        const hostname =
            endpointLabels.get(ipAddress) ??
            ipAddress

        return (
            <div className="space-y-0.5">

                <div className="font-mono text-slate-200">
                    {ipAddress}
                </div>

                {hostname !== ipAddress && (

                    <div className="text-[11px] text-slate-500">
                        {hostname}
                    </div>

                )}

            </div>
        )
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-700 bg-slate-900 text-slate-100">

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-800 p-5">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <List
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Packet List
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Select a packet to inspect its details
                        </p>

                    </div>

                </div>

                <span className="rounded-md border border-slate-700 bg-slate-800 px-2.5 py-1 text-xs font-medium text-slate-300">

                    {packets.length}{' '}

                    {packets.length === 1
                        ? 'packet'
                        : 'packets'}

                </span>

            </div>

            {/* ================================== */}
            {/* EMPTY STATE                        */}
            {/* ================================== */}

            {sortedPackets.length === 0 ? (

                <div className="flex min-h-64 flex-col items-center justify-center px-6 py-12 text-center">

                    <div className="rounded-full bg-slate-800 p-4">

                        <SearchX
                            size={32}
                            className="text-slate-500"
                        />

                    </div>

                    <h4 className="mt-4 text-sm font-semibold text-slate-200">
                        No matching packets
                    </h4>

                    <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">
                        Try changing or clearing the packet
                        filters to display more records.
                    </p>

                </div>

            ) : (

                /* ============================== */
                /* PACKET TABLE                   */
                /* ============================== */

                <div className="max-h-[460px] overflow-auto">

                    <table className="w-full min-w-[900px] border-collapse">

                        {/* TABLE HEADER */}

                        <thead className="sticky top-0 z-10 bg-slate-800">

                        <tr>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                No.
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Time (UTC)
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Source
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Destination
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Protocol
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Length
                            </th>

                            <th
                                scope="col"
                                className={headerClassName}
                            >
                                Info
                            </th>

                        </tr>

                        </thead>

                        {/* TABLE BODY */}

                        <tbody>

                        {sortedPackets.map(packet => {

                            const isActive =
                                packet.id === activePacketId

                            const isEvidence =
                                packet.id === selectedPacketId

                            return (
                                <tr
                                    key={packet.id}
                                    onClick={() =>
                                        onPacketClick(packet.id)
                                    }
                                    className={`
                                            cursor-pointer
                                            border-b border-slate-800
                                            transition-colors
                                            ${
                                        isActive
                                            ? 'bg-sky-500/15'
                                            : 'hover:bg-slate-800/70'
                                    }
                                        `}
                                >

                                    {/* FRAME NUMBER */}

                                    <td className={cellClassName}>

                                        <div className="flex items-center gap-2">

                                            <button
                                                type="button"
                                                aria-label={`Inspect packet ${packet.id}`}
                                                aria-pressed={isActive}
                                                onClick={event => {

                                                    event.stopPropagation()

                                                    onPacketClick(packet.id)
                                                }}
                                                className={`
                                                        rounded px-1 py-0.5
                                                        font-mono font-medium
                                                        outline-none
                                                        focus-visible:ring-2
                                                        focus-visible:ring-sky-400
                                                        ${
                                                    isActive
                                                        ? 'text-sky-300'
                                                        : 'text-slate-400'
                                                }
                                                    `}
                                            >
                                                {packet.frameNumber}
                                            </button>

                                            {isEvidence && (

                                                <span title="Selected evidence">

                                                        <CheckCircle2
                                                            size={14}
                                                            className="shrink-0 text-emerald-400"
                                                            aria-label="Selected evidence"
                                                        />

                                                    </span>

                                            )}

                                        </div>

                                    </td>

                                    {/* TIME */}

                                    <td className={`${cellClassName} font-mono text-slate-400`}>

                                        {formatPacketTime(
                                            packet.timestamp
                                        )}

                                    </td>

                                    {/* SOURCE */}

                                    <td className={cellClassName}>

                                        {renderEndpoint(
                                            packet.sourceIp
                                        )}

                                    </td>

                                    {/* DESTINATION */}

                                    <td className={cellClassName}>

                                        {renderEndpoint(
                                            packet.destinationIp
                                        )}

                                    </td>

                                    {/* PROTOCOL */}

                                    <td className={cellClassName}>

                                            <span className={`
                                                inline-flex rounded-md
                                                px-2 py-1
                                                font-mono font-medium
                                                ${getProtocolColor(
                                                packet.protocol
                                            )}
                                            `}>

                                                {packet.protocol}

                                            </span>

                                    </td>

                                    {/* LENGTH */}

                                    <td className={`${cellClassName} font-mono text-slate-300`}>

                                        {packet.length} B

                                    </td>

                                    {/* INFO */}

                                    <td className={`${cellClassName} text-slate-300`}>

                                        <div
                                            title={packet.info}
                                            className="max-w-[360px] truncate"
                                        >

                                            {packet.info}

                                        </div>

                                    </td>

                                </tr>
                            )
                        })}

                        </tbody>

                    </table>

                </div>

            )}

            {/* ================================== */}
            {/* FOOTER LEGEND                      */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-800 px-5 py-3">

                <div className="flex flex-wrap items-center gap-4">

                    <div className="flex items-center gap-2">

                        <span className="h-3 w-3 rounded-sm border border-sky-500/40 bg-sky-500/20" />

                        <span className="text-xs text-slate-400">
                            Active Packet
                        </span>

                    </div>

                    <div className="flex items-center gap-2">

                        <CheckCircle2
                            size={14}
                            className="text-emerald-400"
                        />

                        <span className="text-xs text-slate-400">
                            Selected Evidence
                        </span>

                    </div>

                </div>

                <div className="flex items-center gap-2 text-xs text-slate-500">

                    <MousePointer2 size={13} />

                    Click a row to inspect

                </div>

            </div>

        </section>
    )
}

export default PacketList