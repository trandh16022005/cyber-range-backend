
import { useMemo } from 'react'

import {
    Activity,
    ArrowRight,
    ArrowDownLeft,
    ArrowUpRight,
    CheckCircle2,
    Info,
    List,
    Lock,
    Monitor,
    MousePointer2,
    Network,
    PlusCircle,
    Server,
    Shield,
} from 'lucide-react'

import type {
    NetworkAssetResponse,
    NetworkZone,
    NetworkPacketResponse,
    NetworkConnectionResponse,
} from '../netwatch.types'

import {
    formatBytes,
    formatDuration,
    formatDeviceType,
    resolveNetworkZoneName,
    resolveEndpointHostname,
    getAssetPackets,
    getAssetConnections,
    getAssetTrafficStatistics,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface AssetDetailsProps {
    asset: NetworkAssetResponse | null

    assets: NetworkAssetResponse[]

    zones: NetworkZone[]

    packets: NetworkPacketResponse[]

    connections: NetworkConnectionResponse[]

    selectedAssetId: string | null

    evidenceLocked: boolean

    onSelectEvidence: (
        assetId: string
    ) => void

    onViewPackets: (
        ipAddress: string
    ) => void

    onViewConnections: (
        ipAddress: string
    ) => void

    onInspectConnection: (
        ipAddress: string,
        connectionId: string
    ) => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 space-y-6 rounded-xl border ' +
    'border-slate-700 bg-slate-900 p-5 text-slate-100'

const navigationButtonClassName =
    'flex min-w-0 items-center justify-center gap-2 ' +
    'rounded-lg border border-slate-600 bg-slate-800 ' +
    'px-4 py-3 text-sm font-medium text-slate-200 ' +
    'transition-colors hover:bg-slate-700 ' +
    'focus-visible:outline-none focus-visible:ring-2 ' +
    'focus-visible:ring-sky-500 ' +
    'disabled:cursor-not-allowed disabled:opacity-50'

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

            <p className="mt-1.5 break-words text-sm font-medium text-slate-200">
                {value}
            </p>

        </div>
    )
}

// ==================================================
// DEVICE ICON
// ==================================================

function getDeviceIcon(deviceType: string) {

    switch (deviceType) {

        case 'FIREWALL':
            return Shield

        case 'CORE_SWITCH':
            return Network

        case 'SERVER':
            return Server

        case 'MONITORING_SERVER':
            return Activity

        default:
            return Monitor
    }
}

// ==================================================
// DEVICE COLOR
// ==================================================

function getDeviceColor(deviceType: string): string {

    switch (deviceType) {

        case 'FIREWALL':
            return 'text-amber-400'

        case 'SERVER':
            return 'text-teal-400'

        case 'MONITORING_SERVER':
        case 'ADMIN_WORKSTATION':
            return 'text-violet-400'

        default:
            return 'text-sky-400'
    }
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
// ASSET DETAILS COMPONENT
// ==================================================

function AssetDetails({
                          asset,
                          assets,
                          zones,
                          packets,
                          connections,
                          selectedAssetId,
                          evidenceLocked,
                          onSelectEvidence,
                          onViewPackets,
                          onViewConnections,
                          onInspectConnection,
                      }: AssetDetailsProps) {

    // ==============================================
    // RELATED PACKETS
    // ==============================================

    const relatedPackets = useMemo(
        () => asset
            ? getAssetPackets(asset, packets)
            : [],
        [asset, packets]
    )

    // ==============================================
    // RELATED CONNECTIONS
    // ==============================================

    const relatedConnections = useMemo(
        () => asset
            ? getAssetConnections(
                asset,
                connections
            ).sort(
                (first, second) =>
                    first.id.localeCompare(
                        second.id,
                        undefined,
                        { numeric: true }
                    )
            )
            : [],
        [asset, connections]
    )

    // ==============================================
    // TRAFFIC STATISTICS
    // ==============================================

    const trafficStatistics = useMemo(
        () => asset
            ? getAssetTrafficStatistics(
                asset,
                relatedPackets
            )
            : null,
        [asset, relatedPackets]
    )

    // ==============================================
    // EMPTY STATE
    // ==============================================

    if (!asset || !trafficStatistics) {

        return (
            <section className={panelClassName}>

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Monitor
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Asset Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect network inventory assets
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
                        No asset selected
                    </h4>

                    <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">
                        Select a device from the Asset
                        Inventory to inspect its information,
                        services and related traffic.
                    </p>

                </div>

            </section>
        )
    }

    // ==============================================
    // ASSET INFORMATION
    // ==============================================

    const DeviceIcon =
        getDeviceIcon(asset.deviceType)

    const deviceColor =
        getDeviceColor(asset.deviceType)

    const zoneName =
        resolveNetworkZoneName(
            asset.networkZone,
            zones
        )

    const networkZone = zones.find(
        zone => zone.id === asset.networkZone
    )

    const isSelected =
        selectedAssetId === asset.id

    const canSelectEvidence =
        !isSelected && !evidenceLocked

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className={panelClassName}>

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-start justify-between gap-3">

                <div className="flex items-start gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Monitor
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Asset Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect network inventory assets
                        </p>

                    </div>

                </div>

                <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 font-mono text-xs font-medium text-sky-400">

                    {asset.id}

                </span>

            </div>

            {/* ================================== */}
            {/* DEVICE IDENTITY                    */}
            {/* ================================== */}

            <div className="flex flex-wrap items-start justify-between gap-4 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                <div className="flex min-w-0 items-center gap-3">

                    <div className="shrink-0 rounded-lg bg-slate-800 p-3">

                        <DeviceIcon
                            size={28}
                            className={deviceColor}
                        />

                    </div>

                    <div className="min-w-0">

                        <h4 className="break-words text-lg font-bold text-slate-100">
                            {asset.hostname}
                        </h4>

                        <p className="mt-1 break-all font-mono text-xs text-slate-400">
                            {asset.ipAddress}
                        </p>

                        <p className="mt-1 text-xs text-slate-500">
                            {formatDeviceType(
                                asset.deviceType
                            )}
                        </p>

                    </div>

                </div>

                <div className="space-y-2">

                    <span className={`
                        inline-flex items-center gap-2
                        rounded-md border px-2.5 py-1
                        text-xs font-medium
                        ${
                        asset.status === 'ONLINE'
                            ? 'border-emerald-500/20 bg-emerald-500/10 text-emerald-400'
                            : 'border-slate-600 bg-slate-800 text-slate-400'
                    }
                    `}>

                        <span className={`
                            h-2 w-2 rounded-full
                            ${
                            asset.status === 'ONLINE'
                                ? 'bg-emerald-400'
                                : 'bg-slate-500'
                        }
                        `}/>

                        {asset.status}

                    </span>

                    <p className="text-xs text-slate-500">
                        Recorded status
                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* INVENTORY INFORMATION              */}
            {/* ================================== */}

            <div className="space-y-3">

                <h4 className="text-sm font-semibold text-slate-200">
                    Inventory Information
                </h4>

                <div className="grid gap-3 sm:grid-cols-2">

                    <InformationItem
                        label="Asset ID"
                        value={asset.id}
                    />

                    <InformationItem
                        label="Hostname"
                        value={asset.hostname}
                    />

                    <InformationItem
                        label="IP Address"
                        value={asset.ipAddress}
                    />

                    <InformationItem
                        label="MAC Address"
                        value={asset.macAddress}
                    />

                    <InformationItem
                        label="Device Type"
                        value={formatDeviceType(
                            asset.deviceType
                        )}
                    />

                    <InformationItem
                        label="Operating System"
                        value={asset.operatingSystem}
                    />

                    <InformationItem
                        label="Network Zone"
                        value={zoneName}
                    />

                    <InformationItem
                        label="Department"
                        value={asset.department}
                    />

                    <InformationItem
                        label="Zone ID"
                        value={asset.networkZone}
                    />

                    <InformationItem
                        label="Network Subnet"
                        value={networkZone?.subnet ?? 'Unknown'}
                    />

                </div>

            </div>

            {/* ================================== */}
            {/* DESCRIPTION                        */}
            {/* ================================== */}

            <div className="space-y-3">

                <h4 className="text-sm font-semibold text-slate-200">
                    Description
                </h4>

                <div className="rounded-lg border border-slate-800 bg-slate-950/50 p-4">

                    <p className="break-words text-sm leading-relaxed text-slate-400">

                        {asset.description.trim() ||
                            'No description recorded.'}

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* SERVICES AND CAPABILITIES          */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex flex-wrap items-center justify-between gap-2">

                    <h4 className="text-sm font-semibold text-slate-200">
                        Services &amp; Capabilities
                    </h4>

                    <span className="text-xs text-slate-500">
                        {asset.services.length} recorded
                    </span>

                </div>

                <div className="flex flex-wrap gap-2">

                    {asset.services.map(
                        (service, index) => (

                            <span
                                key={`${service}-${index}`}
                                className="max-w-full break-words rounded-md border border-slate-700 bg-slate-800 px-3 py-1.5 text-xs text-slate-300"
                            >

                                {service}

                            </span>

                        )
                    )}

                    {asset.services.length === 0 && (

                        <p className="text-xs text-slate-500">
                            No services recorded.
                        </p>

                    )}

                </div>

                <p className="text-xs leading-relaxed text-slate-500">
                    Services describe recorded inventory
                    capabilities, not live service availability.
                </p>

            </div>

            {/* ================================== */}
            {/* OBSERVED ENDPOINT TRAFFIC          */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex items-center gap-2">

                    <Activity
                        size={17}
                        className="text-slate-400"
                    />

                    <h4 className="text-sm font-semibold text-slate-200">
                        Observed Endpoint Traffic
                    </h4>

                </div>

                <div className="grid grid-cols-2 gap-3">

                    <InformationItem
                        label="Related Packets"
                        value={relatedPackets.length}
                    />

                    <InformationItem
                        label="Related Connections"
                        value={relatedConnections.length}
                    />

                </div>

                <div className="grid gap-3 sm:grid-cols-2">

                    {/* SENT TRAFFIC */}

                    <div className="min-w-0 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                        <div className="flex items-center gap-2">

                            <ArrowUpRight
                                size={18}
                                className="text-sky-400"
                            />

                            <h5 className="text-xs font-semibold text-slate-300">
                                Sent Traffic
                            </h5>

                        </div>

                        <p className="mt-3 break-words text-xl font-bold tabular-nums text-slate-100">

                            {formatBytes(
                                trafficStatistics.sentBytes
                            )}

                        </p>

                        <p className="mt-1 text-xs text-slate-500">

                            {trafficStatistics.sentPackets}
                            {' '}packets

                        </p>

                    </div>

                    {/* RECEIVED TRAFFIC */}

                    <div className="min-w-0 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                        <div className="flex items-center gap-2">

                            <ArrowDownLeft
                                size={18}
                                className="text-teal-400"
                            />

                            <h5 className="text-xs font-semibold text-slate-300">
                                Received Traffic
                            </h5>

                        </div>

                        <p className="mt-3 break-words text-xl font-bold tabular-nums text-slate-100">

                            {formatBytes(
                                trafficStatistics.receivedBytes
                            )}

                        </p>

                        <p className="mt-1 text-xs text-slate-500">

                            {trafficStatistics.receivedPackets}
                            {' '}packets

                        </p>

                    </div>

                </div>

                <div className="flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                    <Info
                        size={16}
                        className="mt-0.5 shrink-0 text-slate-500"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">

                        Statistics are derived from captured
                        packets where this asset's IP address
                        appears as the source or destination.
                        They do not represent all traffic
                        forwarded through infrastructure
                        devices or application payload sizes.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* RELATED CONNECTIONS                */}
            {/* ================================== */}

            <div className="space-y-3">

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <Network
                            size={17}
                            className="text-slate-400"
                        />

                        <h4 className="text-sm font-semibold text-slate-200">
                            Related Connections
                        </h4>

                    </div>

                    <span className="text-xs text-slate-500">

                        {relatedConnections.length}
                        {' '}connections

                    </span>

                </div>

                <div className="overflow-hidden rounded-lg border border-slate-700">

                    {relatedConnections.length === 0 ? (

                        <div className="flex min-h-28 items-center justify-center bg-slate-950 p-4 text-center">

                            <p className="text-xs text-slate-500">
                                No related connection records available.
                            </p>

                        </div>

                    ) : (

                        <div className="max-h-80 divide-y divide-slate-800 overflow-y-auto">

                            {relatedConnections.map(
                                connection => {

                                    const peerIp =
                                        connection.sourceIp ===
                                        asset.ipAddress
                                            ? connection.destinationIp
                                            : connection.sourceIp

                                    const peerHostname =
                                        resolveEndpointHostname(
                                            peerIp,
                                            assets
                                        )

                                    return (
                                        <button
                                            key={connection.id}
                                            type="button"
                                            onClick={() =>
                                                onInspectConnection(
                                                    asset.ipAddress,
                                                    connection.id
                                                )
                                            }
                                            aria-label={`Inspect connection ${connection.id} with ${peerHostname}`}
                                            className="flex w-full min-w-0 items-center gap-3 bg-slate-950/50 p-3 text-left transition-colors hover:bg-slate-800 focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-inset focus-visible:ring-sky-500"
                                        >

                                            <div className="min-w-0 flex-1">

                                                <div className="flex flex-wrap items-center gap-x-3 gap-y-2">

                                                    <span className="font-mono text-xs font-medium text-sky-400">

                                                        {connection.id}

                                                    </span>

                                                    <span className="rounded bg-slate-800 px-2 py-0.5 font-mono text-xs text-slate-300">

                                                        {connection.protocol}

                                                    </span>

                                                    <span className={`
                                                        max-w-full break-all
                                                        rounded-md border
                                                        px-2 py-0.5
                                                        text-xs font-medium
                                                        ${getConnectionStateStyle(
                                                        connection.state
                                                    )}
                                                    `}>

                                                        {connection.state}

                                                    </span>

                                                </div>

                                                <p className="mt-2 break-words text-sm font-medium text-slate-200">

                                                    {peerHostname}

                                                </p>

                                                {peerHostname !== peerIp && (

                                                    <p className="mt-1 break-all font-mono text-xs text-slate-400">

                                                        {peerIp}

                                                    </p>

                                                )}

                                                <div className="mt-2 flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-slate-500">

                                                    <span>

                                                        Duration:{' '}
                                                        {formatDuration(
                                                            connection.durationMillis
                                                        )}

                                                    </span>

                                                    <span>

                                                        {connection.packetCount}
                                                        {' '}packets

                                                    </span>

                                                    <span>

                                                        {formatBytes(
                                                            connection.bytesTransferred
                                                        )}

                                                    </span>

                                                </div>

                                            </div>

                                            <ArrowRight
                                                size={16}
                                                className="shrink-0 text-slate-500"
                                            />

                                        </button>
                                    )
                                }
                            )}

                        </div>

                    )}

                </div>

                <p className="text-xs leading-relaxed text-slate-500">

                    Connection states and durations describe
                    historical observations in the simulated
                    capture, not current live sessions.

                </p>

            </div>

            {/* ================================== */}
            {/* CROSS-NAVIGATION                   */}
            {/* ================================== */}

            <div className="grid gap-3 lg:grid-cols-2">

                <button
                    type="button"
                    disabled={relatedPackets.length === 0}
                    onClick={() => {

                        if (relatedPackets.length > 0) {
                            onViewPackets(asset.ipAddress)
                        }
                    }}
                    className={navigationButtonClassName}
                >

                    <List
                        size={17}
                        className="shrink-0"
                    />

                    <span>
                        View Related Packets
                    </span>

                    <ArrowRight
                        size={16}
                        className="shrink-0"
                    />

                </button>

                <button
                    type="button"
                    disabled={relatedConnections.length === 0}
                    onClick={() => {

                        if (relatedConnections.length > 0) {
                            onViewConnections(asset.ipAddress)
                        }
                    }}
                    className={navigationButtonClassName}
                >

                    <Network
                        size={17}
                        className="shrink-0"
                    />

                    <span>
                        View Related Connections
                    </span>

                    <ArrowRight
                        size={16}
                        className="shrink-0"
                    />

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

                    Select this asset if it supports your
                    incident investigation. Selecting
                    evidence does not verify its correctness.

                </p>

                <button
                    type="button"
                    disabled={!canSelectEvidence}
                    onClick={() => {

                        if (canSelectEvidence) {
                            onSelectEvidence(asset.id)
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
                            You can still inspect assets
                            and their related network traffic.

                        </p>

                    </div>

                )}

            </div>

        </section>
    )
}

export default AssetDetails
