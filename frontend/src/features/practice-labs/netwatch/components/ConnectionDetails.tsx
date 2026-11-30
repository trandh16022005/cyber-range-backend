import { useMemo } from 'react'

import {
    Activity,
    ArrowRight,
    ArrowLeftRight,
    Clock,
    Network,
    List,
    Info,
    AlertTriangle,
    CheckCircle2,
    PlusCircle,
    MousePointer2,
    Lock,
} from 'lucide-react'

import type {
    NetworkConnectionResponse,
    NetworkAssetResponse,
    NetworkPacketResponse,
} from '../netwatch.types'

import {
    formatBytes,
    formatDuration,
    formatUtcTimestamp,
    formatPacketTime,
    resolveEndpointHostname,
    getConnectionPackets,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ConnectionDetailsProps {
    connection: NetworkConnectionResponse | null

    assets: NetworkAssetResponse[]

    packets: NetworkPacketResponse[]

    selectedConnectionId: string | null

    evidenceLocked: boolean

    onSelectEvidence: (
        connectionId: string
    ) => void

    onViewPackets: (
        connectionId: string
    ) => void

    onInspectPacket: (
        connectionId: string,
        packetId: string
    ) => void
}

// ==================================================
// INFORMATION ITEM
// ==================================================

interface InformationItemProps {
    label: string
    value: string | number
}

function InformationItem({
                             label,
                             value,
                         }: InformationItemProps) {

    return (
        <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

            <p className="text-xs text-slate-500">
                {label}
            </p>

            <p className="mt-1.5 break-words font-mono text-sm font-medium text-slate-200">
                {value}
            </p>

        </div>
    )
}

// ==================================================
// CONNECTION STATE STYLE
// ==================================================

function getConnectionStateStyle(
    state: string
): string {

    switch (state) {

        case 'ESTABLISHED':
            return 'border-emerald-500/20 bg-emerald-500/10 text-emerald-400'

        case 'COMPLETED':
            return 'border-sky-500/20 bg-sky-500/10 text-sky-400'

        case 'REFUSED':
            return 'border-red-500/20 bg-red-500/10 text-red-400'

        case 'DNS_FAILED':
            return 'border-amber-500/20 bg-amber-500/10 text-amber-400'

        default:
            return 'border-slate-600 bg-slate-800 text-slate-400'
    }
}

// ==================================================
// CONNECTION STATE DESCRIPTION
// ==================================================

function getConnectionStateDescription(
    state: string
): string {

    switch (state) {

        case 'ESTABLISHED':
            return 'Connection establishment was observed in the captured traffic.'

        case 'COMPLETED':
            return 'A corresponding response was observed in the captured traffic.'

        case 'REFUSED':
            return 'A connection refusal was observed in the captured traffic.'

        case 'DNS_FAILED':
            return 'A DNS resolution failure was observed in the captured traffic.'

        case 'OBSERVED':
            return 'Network traffic was observed without a more specific connection state.'

        default:
            return 'Connection state supplied by the captured dataset.'
    }
}

// ==================================================
// CONNECTION DETAILS COMPONENT
// ==================================================

function ConnectionDetails({
                               connection,
                               assets,
                               packets,
                               selectedConnectionId,
                               evidenceLocked,
                               onSelectEvidence,
                               onViewPackets,
                               onInspectPacket,
                           }: ConnectionDetailsProps) {

    // ==============================================
    // RELATED PACKETS
    // ==============================================

    const relatedPackets = useMemo(
        () => connection
            ? getConnectionPackets(
                connection,
                packets
            )
            : [],
        [connection, packets]
    )

    // ==============================================
    // EMPTY STATE
    // ==============================================

    if (!connection) {

        return (
            <section className="rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Activity
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Connection Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect observed network sessions
                        </p>

                    </div>

                </div>

                <div className="flex min-h-64 flex-col items-center justify-center px-4 py-8 text-center">

                    <div className="rounded-full bg-slate-800 p-4">

                        <MousePointer2
                            size={30}
                            className="text-slate-500"
                        />

                    </div>

                    <h4 className="mt-4 text-sm font-semibold text-slate-200">
                        No connection selected
                    </h4>

                    <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">

                        Select a connection from the
                        Connection List to inspect its
                        network communication details.

                    </p>

                </div>

            </section>
        )
    }

    // ==============================================
    // CONNECTION INFORMATION
    // ==============================================

    const sourceHostname =
        resolveEndpointHostname(
            connection.sourceIp,
            assets
        )

    const destinationHostname =
        resolveEndpointHostname(
            connection.destinationIp,
            assets
        )

    const isSelected =
        selectedConnectionId === connection.id

    const canSelectEvidence =
        !isSelected && !evidenceLocked

    const hasPacketMismatch =
        relatedPackets.length !== connection.packetCount ||
        relatedPackets.length !== connection.packetIds.length

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 space-y-6 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-start justify-between gap-3">

                <div className="flex items-start gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Activity
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Connection Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect observed network sessions
                        </p>

                    </div>

                </div>

                <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 font-mono text-xs font-medium text-sky-400">

                    {connection.id}

                </span>

            </div>

            {/* ================================== */}
            {/* CONNECTION METADATA                */}
            {/* ================================== */}

            <div className="space-y-3">

                <h4 className="text-sm font-semibold text-slate-200">
                    Connection Metadata
                </h4>

                <div className="grid grid-cols-2 gap-3">

                    <InformationItem
                        label="Connection ID"
                        value={connection.id}
                    />

                    <InformationItem
                        label="Protocol"
                        value={connection.protocol}
                    />

                    <InformationItem
                        label="Transport Protocol"
                        value={connection.transportProtocol}
                    />

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <p className="text-xs text-slate-500">
                            Observed State
                        </p>

                        <span className={`
                            mt-2 inline-block max-w-full
                            break-all rounded-md border
                            px-2 py-1 text-xs font-medium
                            ${getConnectionStateStyle(
                            connection.state
                        )}
                        `}>

                            {connection.state}

                        </span>

                    </div>

                </div>

                <div className="flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                    <Info
                        size={16}
                        className="mt-0.5 shrink-0 text-slate-500"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">

                        {getConnectionStateDescription(
                            connection.state
                        )}

                        {' '}This state describes historical
                        observations, not the current live
                        connection status.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* NETWORK ENDPOINTS                  */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex items-center gap-2">

                    <Network
                        size={17}
                        className="text-slate-400"
                    />

                    <h4 className="text-sm font-semibold text-slate-200">
                        Network Endpoints
                    </h4>

                </div>

                <div className="grid min-w-0 items-center gap-3 sm:grid-cols-[minmax(0,1fr)_auto_minmax(0,1fr)]">

                    {/* SOURCE */}

                    <div className="min-w-0 rounded-lg border border-slate-700 bg-slate-950 p-4">

                        <p className="text-xs font-medium text-sky-400">
                            Source
                        </p>

                        <p className="mt-2 break-all text-sm font-semibold text-slate-100">
                            {sourceHostname}
                        </p>

                        <p className="mt-1 break-all font-mono text-xs text-slate-400">
                            {connection.sourceIp}
                        </p>

                        <div className="mt-3 border-t border-slate-800 pt-3">

                            <p className="text-xs text-slate-500">
                                Source Port
                            </p>

                            <p className="mt-1 font-mono text-sm text-slate-200">
                                {connection.sourcePort ?? '—'}
                            </p>

                        </div>

                    </div>

                    {/* DIRECTION */}

                    <div className="flex justify-center">

                        <ArrowLeftRight
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    {/* DESTINATION */}

                    <div className="min-w-0 rounded-lg border border-slate-700 bg-slate-950 p-4">

                        <p className="text-xs font-medium text-sky-400">
                            Destination
                        </p>

                        <p className="mt-2 break-all text-sm font-semibold text-slate-100">
                            {destinationHostname}
                        </p>

                        <p className="mt-1 break-all font-mono text-xs text-slate-400">
                            {connection.destinationIp}
                        </p>

                        <div className="mt-3 border-t border-slate-800 pt-3">

                            <p className="text-xs text-slate-500">
                                Destination Port
                            </p>

                            <p className="mt-1 font-mono text-sm text-slate-200">
                                {connection.destinationPort ?? '—'}
                            </p>

                        </div>

                    </div>

                </div>

                <p className="text-xs leading-relaxed text-slate-500">

                    Source and destination are based on
                    the first observed packet. Related
                    packets may travel in either direction.

                </p>

            </div>

            {/* ================================== */}
            {/* TIMING INFORMATION                 */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex items-center gap-2">

                    <Clock
                        size={17}
                        className="text-slate-400"
                    />

                    <h4 className="text-sm font-semibold text-slate-200">
                        Timing Information
                    </h4>

                </div>

                <div className="grid gap-3 lg:grid-cols-2">

                    <InformationItem
                        label="Started At"
                        value={formatUtcTimestamp(
                            connection.startedAt
                        )}
                    />

                    <InformationItem
                        label="Ended At"
                        value={formatUtcTimestamp(
                            connection.endedAt
                        )}
                    />

                </div>

                <InformationItem
                    label="Observed Duration"
                    value={formatDuration(
                        connection.durationMillis
                    )}
                />

                <p className="text-xs leading-relaxed text-slate-500">

                    Duration represents the interval between
                    the first and last observed packets.

                </p>

            </div>

            {/* ================================== */}
            {/* TRAFFIC STATISTICS                 */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex items-center gap-2">

                    <Activity
                        size={17}
                        className="text-slate-400"
                    />

                    <h4 className="text-sm font-semibold text-slate-200">
                        Traffic Statistics
                    </h4>

                </div>

                <div className="grid grid-cols-2 gap-3">

                    <InformationItem
                        label="Packet Count"
                        value={connection.packetCount}
                    />

                    <InformationItem
                        label="Observed Bytes"
                        value={formatBytes(
                            connection.bytesTransferred
                        )}
                    />

                </div>

                <p className="text-xs leading-relaxed text-slate-500">

                    Observed bytes represent the combined
                    lengths of captured packets, not the
                    application payload size.

                </p>

            </div>

            {/* ================================== */}
            {/* RELATED PACKETS                    */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <List
                            size={17}
                            className="text-slate-400"
                        />

                        <h4 className="text-sm font-semibold text-slate-200">
                            Related Packets
                        </h4>

                    </div>

                    <span className="text-xs text-slate-500">

                        {relatedPackets.length} of{' '}
                        {connection.packetCount} packets

                    </span>

                </div>

                {/* DATA CONSISTENCY WARNING */}

                {hasPacketMismatch && (

                    <div
                        role="status"
                        className="flex items-start gap-2 rounded-lg border border-amber-500/20 bg-amber-500/5 p-3"
                    >

                        <AlertTriangle
                            size={17}
                            className="mt-0.5 shrink-0 text-amber-400"
                        />

                        <div>

                            <p className="text-xs font-medium text-amber-400">
                                Incomplete packet references
                            </p>

                            <p className="mt-1 text-xs leading-relaxed text-slate-400">

                                Some packet references are
                                missing, duplicated or do not
                                belong to this connection.

                            </p>

                        </div>

                    </div>

                )}

                {/* RELATED PACKET LIST */}

                <div className="overflow-hidden rounded-lg border border-slate-700">

                    {relatedPackets.length === 0 ? (

                        <div className="flex min-h-28 items-center justify-center bg-slate-950 p-4 text-center">

                            <p className="text-xs text-slate-500">
                                No related packet records available.
                            </p>

                        </div>

                    ) : (

                        <div className="max-h-80 overflow-y-auto divide-y divide-slate-800">

                            {relatedPackets.map(packet => (

                                <button
                                    key={packet.id}
                                    type="button"
                                    onClick={() =>
                                        onInspectPacket(
                                            connection.id,
                                            packet.id
                                        )
                                    }
                                    className="flex w-full min-w-0 items-center gap-3 bg-slate-950/50 p-3 text-left transition-colors hover:bg-slate-800 focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-inset focus-visible:ring-sky-500"
                                >

                                    <div className="min-w-0 flex-1">

                                        <div className="flex flex-wrap items-center gap-x-3 gap-y-1">

                                            <span className="font-mono text-xs font-medium text-sky-400">
                                                {packet.id}
                                            </span>

                                            <span className="text-xs text-slate-500">
                                                Frame {packet.frameNumber}
                                            </span>

                                            <span className="font-mono text-xs text-slate-400">
                                                {formatPacketTime(
                                                    packet.timestamp
                                                )} UTC
                                            </span>

                                        </div>

                                        <p
                                            title={packet.info}
                                            className="mt-1.5 truncate text-xs text-slate-300"
                                        >
                                            {packet.info}
                                        </p>

                                        <div className="mt-2 flex flex-wrap items-center gap-3">

                                            <span className="rounded bg-slate-800 px-2 py-0.5 font-mono text-xs text-slate-300">
                                                {packet.protocol}
                                            </span>

                                            <span className="text-xs text-slate-500">
                                                {formatBytes(
                                                    packet.length
                                                )}
                                            </span>

                                        </div>

                                    </div>

                                    <ArrowRight
                                        size={16}
                                        className="shrink-0 text-slate-500"
                                    />

                                </button>

                            ))}

                        </div>

                    )}

                </div>

                {/* VIEW ALL RELATED PACKETS */}

                <button
                    type="button"
                    disabled={relatedPackets.length === 0}
                    onClick={() => {

                        if (relatedPackets.length > 0) {
                            onViewPackets(connection.id)
                        }
                    }}
                    className="flex w-full items-center justify-center gap-2 rounded-lg border border-slate-600 bg-slate-800 px-4 py-3 text-sm font-medium text-slate-200 transition-colors hover:bg-slate-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500 disabled:cursor-not-allowed disabled:opacity-50"
                >

                    <List size={17}/>

                    View Related Packets

                    <ArrowRight size={16}/>

                </button>

            </div>

            {/* ================================== */}
            {/* INVESTIGATION EVIDENCE             */}
            {/* ================================== */}

            <div className="space-y-3 border-t border-slate-700 pt-5">

                <h4 className="text-sm font-semibold text-slate-200">
                    Investigation Evidence
                </h4>

                <p className="text-xs leading-relaxed text-slate-400">

                    Select this connection if it supports
                    your incident investigation. Selecting
                    evidence does not verify its correctness.

                </p>

                <button
                    type="button"
                    disabled={!canSelectEvidence}
                    onClick={() => {

                        if (canSelectEvidence) {
                            onSelectEvidence(connection.id)
                        }
                    }}
                    className={`
                        flex w-full items-center
                        justify-center gap-2
                        rounded-lg border px-4 py-3
                        text-sm font-medium
                        transition-colors
                        focus-visible:outline-none
                        focus-visible:ring-2
                        focus-visible:ring-sky-500
                        disabled:cursor-not-allowed
                        ${
                        isSelected
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
                            : evidenceLocked
                                ? 'border-slate-700 bg-slate-800 text-slate-500'
                                : 'border-sky-600 bg-sky-600 text-white hover:bg-sky-500'
                    }
                    `}
                >

                    {isSelected ? (

                        <>
                            <CheckCircle2 size={18}/>
                            Selected as Evidence
                        </>

                    ) : evidenceLocked ? (

                        <>
                            <Lock size={18}/>
                            Evidence Locked
                        </>

                    ) : (

                        <>
                            <PlusCircle size={18}/>
                            Select as Evidence
                        </>

                    )}

                </button>

                {evidenceLocked && (

                    <div className="flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <Lock
                            size={15}
                            className="mt-0.5 shrink-0 text-slate-500"
                        />

                        <p className="text-xs leading-relaxed text-slate-400">

                            Evidence selection is locked.
                            You can still inspect connections
                            and their related packets.

                        </p>

                    </div>

                )}

            </div>

        </section>
    )
}

export default ConnectionDetails