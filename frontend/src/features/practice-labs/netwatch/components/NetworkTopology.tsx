import { useMemo } from 'react'

import {
    Network,
    Monitor,
    Server,
    Shield,
    Globe,
    Activity,
    CheckCircle,
    ChevronRight,
    Info,
    Lock,
} from 'lucide-react'

import type {
    NetWatchResponse,
    NetworkAssetResponse,
} from '../netwatch.types'

import {
    buildEndpointStatistics,
    formatBytes,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface NetworkTopologyProps {
    challenge: NetWatchResponse

    activeAssetId: string | null

    selectedAssetId: string | null

    evidenceLocked: boolean

    onInspectAsset: (assetId: string) => void

    onSelectAsset: (assetId: string) => void

    onViewPackets: (ipAddress: string) => void

    onViewConnections: (ipAddress: string) => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5'

const zoneColors: Record<string, string> = {
    'ZONE-001': '#38bdf8',
    'ZONE-002': '#2dd4bf',
    'ZONE-003': '#a78bfa',
    'ZONE-004': '#94a3b8',
}

function getDeviceColor(deviceType: string): string {

    switch (deviceType) {

        case 'FIREWALL':
            return '#fbbf24'

        case 'CORE_SWITCH':
            return '#38bdf8'

        case 'SERVER':
            return '#2dd4bf'

        case 'MONITORING_SERVER':
        case 'ADMIN_WORKSTATION':
            return '#a78bfa'

        default:
            return '#38bdf8'
    }
}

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

function formatDeviceType(deviceType: string): string {

    return deviceType
        .toLowerCase()
        .split('_')
        .map(word =>
            word.charAt(0).toUpperCase() +
            word.slice(1)
        )
        .join(' ')
}

// ==================================================
// TOPOLOGY DEVICE NODE
// ==================================================

interface DeviceNodeProps {
    asset: NetworkAssetResponse

    x: number

    y: number

    width: number

    height: number

    active: boolean

    selected: boolean

    onInspect: (assetId: string) => void
}

function DeviceNode({
                        asset,
                        x,
                        y,
                        width,
                        height,
                        active,
                        selected,
                        onInspect,
                    }: DeviceNodeProps) {

    const color = getDeviceColor(asset.deviceType)

    const Icon = getDeviceIcon(asset.deviceType)

    return (
        <g
            role="button"
            tabIndex={0}
            aria-label={`Inspect ${asset.hostname}`}
            aria-pressed={active}
            className="cursor-pointer outline-none"
            onClick={() => onInspect(asset.id)}
            onKeyDown={event => {

                if (
                    event.key === 'Enter' ||
                    event.key === ' '
                ) {
                    event.preventDefault()
                    onInspect(asset.id)
                }
            }}
        >

            <title>
                {`${asset.hostname} — ${asset.ipAddress}`}
            </title>

            <rect
                x={x}
                y={y}
                width={width}
                height={height}
                rx={8}
                fill={active ? '#1e3a5f' : '#0f172a'}
                stroke={
                    active
                        ? '#38bdf8'
                        : selected
                            ? '#34d399'
                            : '#475569'
                }
                strokeWidth={active || selected ? 2 : 1}
            />

            <Icon
                x={x + 12}
                y={y + 15}
                width={23}
                height={23}
                color={color}
                strokeWidth={1.7}
            />

            <text
                x={x + 46}
                y={y + 22}
                fill="#f1f5f9"
                fontSize={12}
                fontWeight={600}
            >
                {asset.hostname}
            </text>

            <text
                x={x + 46}
                y={y + 39}
                fill="#94a3b8"
                fontSize={10}
                fontFamily="monospace"
            >
                {asset.ipAddress}
            </text>

            <circle
                cx={x + width - 13}
                cy={y + 13}
                r={3.5}
                fill={
                    asset.status === 'ONLINE'
                        ? '#4ade80'
                        : '#94a3b8'
                }
            />

            {selected && (
                <CheckCircle
                    x={x + width - 22}
                    y={y + height - 22}
                    width={14}
                    height={14}
                    color="#34d399"
                />
            )}

        </g>
    )
}

// ==================================================
// NETWORK TOPOLOGY
// ==================================================

function NetworkTopology({
                             challenge,
                             activeAssetId,
                             selectedAssetId,
                             evidenceLocked,
                             onInspectAsset,
                             onSelectAsset,
                             onViewPackets,
                             onViewConnections,
                         }: NetworkTopologyProps) {

    const firewall = challenge.assets.find(
        asset => asset.deviceType === 'FIREWALL'
    )

    const coreSwitch = challenge.assets.find(
        asset => asset.deviceType === 'CORE_SWITCH'
    )

    const externalZone = challenge.networkZones.find(
        zone => zone.id === 'ZONE-004'
    )

    const internalZones = challenge.networkZones.filter(
        zone => zone.id !== 'ZONE-004'
    )

    const activeAsset = challenge.assets.find(
        asset => asset.id === activeAssetId
    )

    const activeZone = challenge.networkZones.find(
        zone => zone.id === activeAsset?.networkZone
    )

    const endpointStatistics = useMemo(
        () => buildEndpointStatistics(
            challenge.packets,
            challenge.assets
        ),
        [challenge.packets, challenge.assets]
    )

    const activeStatistics = endpointStatistics.find(
        endpoint =>
            endpoint.ipAddress === activeAsset?.ipAddress
    )

    const relatedConnectionCount = activeAsset
        ? challenge.connections.filter(
            connection =>
                connection.sourceIp === activeAsset.ipAddress ||
                connection.destinationIp === activeAsset.ipAddress
        ).length
        : 0

    const relatedPacketCount = activeAsset
        ? challenge.packets.filter(
            packet =>
                packet.sourceIp === activeAsset.ipAddress ||
                packet.destinationIp === activeAsset.ipAddress
        ).length
        : 0

    // ==================================================
    // TOPOLOGY LAYOUT
    // ==================================================

    const zoneWidth = 252

    const zoneGap = 18

    const horizontalPadding = 18

    const svgWidth =
        horizontalPadding * 2 +
        internalZones.length * zoneWidth +
        Math.max(0, internalZones.length - 1) * zoneGap

    const centerX = svgWidth / 2

    const zoneTop = 320

    const nodeHeight = 58

    const nodeGap = 12

    const zoneGroups = internalZones.map(
        (zone, index) => {

            const assets = challenge.assets.filter(
                asset =>
                    asset.networkZone === zone.id &&
                    asset.id !== firewall?.id &&
                    asset.id !== coreSwitch?.id
            )

            return {
                zone,
                assets,
                x:
                    horizontalPadding +
                    index * (zoneWidth + zoneGap),
                color:
                    zoneColors[zone.id] ?? '#94a3b8',
            }
        }
    )

    const maximumZoneAssets = Math.max(
        1,
        ...zoneGroups.map(group => group.assets.length)
    )

    const zoneHeight =
        76 +
        maximumZoneAssets * (nodeHeight + nodeGap)

    const svgHeight =
        zoneTop + zoneHeight + 18

    const isActiveAssetSelected =
        activeAsset?.id === selectedAssetId

    return (
        <div className="min-w-0 space-y-5 text-slate-100">

            {/* ================================== */}
            {/* TOPOLOGY HEADER                    */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex items-start gap-3">

                        <div className="rounded-xl bg-sky-500/10 p-3">

                            <Network
                                size={25}
                                className="text-sky-400"
                            />

                        </div>

                        <div>

                            <h2 className="text-xl font-bold">
                                Network Topology
                            </h2>

                            <p className="mt-1 text-sm text-slate-400">
                                NovaTech Enterprise Network
                            </p>

                        </div>

                    </div>

                    <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-3 py-1.5 text-xs font-medium text-sky-400">
                        Logical Topology
                    </span>

                </div>

                <p className="mt-4 text-sm leading-relaxed text-slate-400">
                    Explore network zones and select a device
                    to inspect its inventory information,
                    services and related traffic records.
                </p>

                <div className="mt-4 flex flex-wrap gap-4 text-xs text-slate-400">

                    <span>
                        {challenge.networkZones.length} Network Zones
                    </span>

                    <span>
                        {challenge.assets.length} Inventory Assets
                    </span>

                </div>

            </section>

            {/* ================================== */}
            {/* INTERACTIVE TOPOLOGY               */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="overflow-x-auto rounded-lg border border-slate-800 bg-slate-950">

                    <svg
                        viewBox={`0 0 ${svgWidth} ${svgHeight}`}
                        className="w-full min-w-[720px]"
                        role="group"
                        aria-label="Interactive simulated network topology"
                    >

                        {/* Background grid */}

                        <defs>

                            <pattern
                                id="netwatch-topology-grid"
                                width="24"
                                height="24"
                                patternUnits="userSpaceOnUse"
                            >

                                <path
                                    d="M 24 0 L 0 0 0 24"
                                    fill="none"
                                    stroke="#1e293b"
                                    strokeWidth="0.7"
                                />

                            </pattern>

                        </defs>

                        <rect
                            width={svgWidth}
                            height={svgHeight}
                            fill="url(#netwatch-topology-grid)"
                        />

                        {/* Logical infrastructure links */}

                        <g
                            fill="none"
                            stroke="#64748b"
                            strokeWidth={1.5}
                        >

                            <path
                                d={`M ${centerX} 92 V 120`}
                            />

                            <path
                                d={`M ${centerX} 178 V 206`}
                            />

                            <path
                                d={`M ${centerX} 264 V 292`}
                            />

                            {zoneGroups.map(group => {

                                const zoneCenter =
                                    group.x + zoneWidth / 2

                                return (
                                    <path
                                        key={group.zone.id}
                                        d={`M ${centerX} 292 H ${zoneCenter} V ${zoneTop}`}
                                    />
                                )
                            })}

                        </g>

                        {/* External network */}

                        {externalZone && (
                            <g>

                                <rect
                                    x={centerX - 140}
                                    y={18}
                                    width={280}
                                    height={74}
                                    rx={10}
                                    fill="#1e293b"
                                    stroke="#64748b"
                                />

                                <Globe
                                    x={centerX - 123}
                                    y={39}
                                    width={28}
                                    height={28}
                                    color="#94a3b8"
                                />

                                <text
                                    x={centerX - 80}
                                    y={47}
                                    fill="#f1f5f9"
                                    fontSize={14}
                                    fontWeight={600}
                                >
                                    {externalZone.name}
                                </text>

                                <text
                                    x={centerX - 80}
                                    y={66}
                                    fill="#94a3b8"
                                    fontSize={11}
                                    fontFamily="monospace"
                                >
                                    {externalZone.subnet}
                                </text>

                            </g>
                        )}

                        {/* Firewall */}

                        {firewall && (
                            <DeviceNode
                                asset={firewall}
                                x={centerX - 115}
                                y={120}
                                width={230}
                                height={58}
                                active={
                                    activeAssetId === firewall.id
                                }
                                selected={
                                    selectedAssetId === firewall.id
                                }
                                onInspect={onInspectAsset}
                            />
                        )}

                        {/* Core switch */}

                        {coreSwitch && (
                            <DeviceNode
                                asset={coreSwitch}
                                x={centerX - 115}
                                y={206}
                                width={230}
                                height={58}
                                active={
                                    activeAssetId === coreSwitch.id
                                }
                                selected={
                                    selectedAssetId === coreSwitch.id
                                }
                                onInspect={onInspectAsset}
                            />
                        )}

                        {/* Internal network zones */}

                        {zoneGroups.map(group => (
                            <g key={group.zone.id}>

                                <rect
                                    x={group.x}
                                    y={zoneTop}
                                    width={zoneWidth}
                                    height={zoneHeight}
                                    rx={10}
                                    fill="#1e293b"
                                    fillOpacity={0.65}
                                    stroke={group.color}
                                    strokeOpacity={0.6}
                                />

                                <text
                                    x={group.x + zoneWidth / 2}
                                    y={zoneTop + 24}
                                    fill={group.color}
                                    fontSize={14}
                                    fontWeight={600}
                                    textAnchor="middle"
                                >
                                    {group.zone.name}
                                </text>

                                <text
                                    x={group.x + zoneWidth / 2}
                                    y={zoneTop + 43}
                                    fill="#94a3b8"
                                    fontSize={11}
                                    textAnchor="middle"
                                    fontFamily="monospace"
                                >
                                    {group.zone.subnet}
                                </text>

                                {group.assets.map(
                                    (asset, index) => (
                                        <DeviceNode
                                            key={asset.id}
                                            asset={asset}
                                            x={group.x + 12}
                                            y={
                                                zoneTop +
                                                62 +
                                                index *
                                                (nodeHeight + nodeGap)
                                            }
                                            width={zoneWidth - 24}
                                            height={nodeHeight}
                                            active={
                                                activeAssetId === asset.id
                                            }
                                            selected={
                                                selectedAssetId === asset.id
                                            }
                                            onInspect={onInspectAsset}
                                        />
                                    )
                                )}

                            </g>
                        ))}

                    </svg>

                </div>

                {/* Topology legend */}

                <div className="mt-4 flex flex-wrap gap-x-5 gap-y-3 text-xs text-slate-400">

                    <span className="flex items-center gap-2">

                        <span className="h-2.5 w-2.5 rounded-full bg-green-400" />

                        Online

                    </span>

                    <span className="flex items-center gap-2">

                        <span className="h-3 w-3 rounded-sm border-2 border-sky-400" />

                        Inspecting

                    </span>

                    <span className="flex items-center gap-2">

                        <CheckCircle
                            size={14}
                            className="text-emerald-400"
                        />

                        Selected Evidence

                    </span>

                    <span className="flex items-center gap-2">

                        <span className="h-px w-5 bg-slate-500" />

                        Logical Link

                    </span>

                </div>

                <div className="mt-4 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                    <Info
                        size={17}
                        className="mt-0.5 shrink-0 text-sky-400"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">
                        This diagram represents the simulated
                        logical network architecture, not physical
                        cabling or live traffic paths. Infrastructure
                        devices are displayed separately while
                        remaining members of the Management Zone.
                    </p>

                </div>

            </section>

            {/* ================================== */}
            {/* DEVICE DETAILS                     */}
            {/* ================================== */}

            <section className={panelClassName}>

                <h3 className="font-semibold text-slate-100">
                    Device Details
                </h3>

                {!activeAsset ? (

                    <div className="flex flex-col items-center justify-center py-12 text-center">

                        <Monitor
                            size={36}
                            className="text-slate-600"
                        />

                        <p className="mt-4 text-sm font-medium text-slate-300">
                            No device selected
                        </p>

                        <p className="mt-1 text-xs text-slate-500">
                            Select a device in the topology to inspect its details.
                        </p>

                    </div>

                ) : (

                    <div className="mt-4 space-y-5">

                        {/* Device identity */}

                        <div className="flex flex-wrap items-start justify-between gap-3 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                            <div className="flex items-center gap-3">

                                <div className="rounded-lg bg-slate-800 p-3">

                                    <Network
                                        size={24}
                                        style={{
                                            color: getDeviceColor(
                                                activeAsset.deviceType
                                            ),
                                        }}
                                    />

                                </div>

                                <div>

                                    <p className="text-lg font-bold">
                                        {activeAsset.hostname}
                                    </p>

                                    <p className="mt-1 font-mono text-xs text-slate-400">
                                        {activeAsset.id}
                                    </p>

                                </div>

                            </div>

                            <span className={`rounded-md px-3 py-1 text-xs font-semibold ${
                                activeAsset.status === 'ONLINE'
                                    ? 'bg-green-500/10 text-green-400'
                                    : 'bg-slate-800 text-slate-400'
                            }`}>
                                {activeAsset.status}
                            </span>

                        </div>

                        {/* Inventory information */}

                        <dl className="grid gap-4 sm:grid-cols-2">

                            {[
                                {
                                    label: 'IP Address',
                                    value: activeAsset.ipAddress,
                                },
                                {
                                    label: 'MAC Address',
                                    value: activeAsset.macAddress,
                                },
                                {
                                    label: 'Device Type',
                                    value: formatDeviceType(
                                        activeAsset.deviceType
                                    ),
                                },
                                {
                                    label: 'Operating System',
                                    value: activeAsset.operatingSystem,
                                },
                                {
                                    label: 'Network Zone',
                                    value:
                                        activeZone?.name ??
                                        activeAsset.networkZone,
                                },
                                {
                                    label: 'Department',
                                    value: activeAsset.department,
                                },
                            ].map(field => (
                                <div
                                    key={field.label}
                                    className="rounded-lg bg-slate-950/50 p-3"
                                >

                                    <dt className="text-xs text-slate-500">
                                        {field.label}
                                    </dt>

                                    <dd className="mt-1 break-words text-sm font-medium text-slate-200">
                                        {field.value}
                                    </dd>

                                </div>
                            ))}

                        </dl>

                        <div>

                            <h4 className="text-sm font-semibold">
                                Description
                            </h4>

                            <p className="mt-2 text-sm leading-relaxed text-slate-400">
                                {activeAsset.description}
                            </p>

                        </div>

                        {/* Services */}

                        <div>

                            <h4 className="text-sm font-semibold">
                                Services & Capabilities
                            </h4>

                            <div className="mt-3 flex flex-wrap gap-2">

                                {activeAsset.services.map(service => (
                                    <span
                                        key={service}
                                        className="rounded-md border border-slate-700 bg-slate-800 px-3 py-1.5 text-xs text-slate-300"
                                    >
                                        {service}
                                    </span>
                                ))}

                                {activeAsset.services.length === 0 && (
                                    <p className="text-sm text-slate-500">
                                        No services recorded.
                                    </p>
                                )}

                            </div>

                        </div>

                        {/* Observed endpoint traffic */}

                        <div>

                            <h4 className="text-sm font-semibold">
                                Observed Endpoint Traffic
                            </h4>

                            <div className="mt-3 grid grid-cols-2 gap-3">

                                {[
                                    {
                                        label: 'Related Packets',
                                        value: relatedPacketCount,
                                    },
                                    {
                                        label: 'Related Connections',
                                        value: relatedConnectionCount,
                                    },
                                    {
                                        label: 'Sent Traffic',
                                        value: formatBytes(
                                            activeStatistics?.sentBytes ?? 0
                                        ),
                                    },
                                    {
                                        label: 'Received Traffic',
                                        value: formatBytes(
                                            activeStatistics?.receivedBytes ?? 0
                                        ),
                                    },
                                ].map(item => (
                                    <div
                                        key={item.label}
                                        className="rounded-lg border border-slate-700 bg-slate-950/50 p-3"
                                    >

                                        <p className="text-xs text-slate-400">
                                            {item.label}
                                        </p>

                                        <p className="mt-2 text-lg font-bold tabular-nums">
                                            {item.value}
                                        </p>

                                    </div>
                                ))}

                            </div>

                            <p className="mt-3 text-xs leading-relaxed text-slate-500">
                                Statistics refer to the recorded IP
                                address as a source or destination.
                                They do not represent all traffic
                                forwarded through infrastructure devices.
                            </p>

                        </div>

                        {/* Cross-navigation */}

                        <div className="grid gap-3 sm:grid-cols-2">

                            <button
                                type="button"
                                onClick={() =>
                                    onViewPackets(activeAsset.ipAddress)
                                }
                                className="flex items-center justify-between gap-2 rounded-lg border border-slate-700 bg-slate-800 px-4 py-3 text-sm font-medium text-slate-200 transition-colors hover:bg-slate-700"
                            >

                                <span>
                                    View Related Packets
                                </span>

                                <ChevronRight size={17} />

                            </button>

                            <button
                                type="button"
                                onClick={() =>
                                    onViewConnections(activeAsset.ipAddress)
                                }
                                className="flex items-center justify-between gap-2 rounded-lg border border-slate-700 bg-slate-800 px-4 py-3 text-sm font-medium text-slate-200 transition-colors hover:bg-slate-700"
                            >

                                <span>
                                    View Related Connections
                                </span>

                                <ChevronRight size={17} />

                            </button>

                        </div>

                        {/* Investigation evidence */}

                        <button
                            type="button"
                            disabled={
                                evidenceLocked ||
                                isActiveAssetSelected
                            }
                            onClick={() =>
                                onSelectAsset(activeAsset.id)
                            }
                            className={`flex w-full items-center justify-center gap-2 rounded-lg px-4 py-3 text-sm font-semibold transition-colors ${
                                isActiveAssetSelected
                                    ? 'border border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
                                    : evidenceLocked
                                        ? 'cursor-not-allowed bg-slate-800 text-slate-500'
                                        : 'bg-sky-600 text-white hover:bg-sky-500'
                            }`}
                        >

                            {isActiveAssetSelected ? (

                                <>
                                    <CheckCircle size={17} />
                                    Selected as Evidence
                                </>

                            ) : evidenceLocked ? (

                                <>
                                    <Lock size={17} />
                                    Investigation Evidence Locked
                                </>

                            ) : (

                                <>
                                    <CheckCircle size={17} />
                                    Select as Evidence
                                </>

                            )}

                        </button>

                    </div>

                )}

            </section>

        </div>
    )
}

export default NetworkTopology