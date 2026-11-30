import { useMemo } from 'react'

import {
    Activity,
    Monitor,
    Network,
    ShieldAlert,
    Clock,
    Database,
    ChevronRight,
    Info,
} from 'lucide-react'

import type {
    NetWatchResponse,
} from '../netwatch.types'

import {
    buildNetworkOverviewStatistics,
    formatBytes,
    formatDuration,
    formatUtcTimestamp,
    formatUtcTime,
    type TrafficTimelinePoint,
    type ProtocolStatistic,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface NetworkOverviewProps {
    challenge: NetWatchResponse

    onViewProtocol: (protocol: string) => void

    onViewEndpoint: (ipAddress: string) => void

    onViewAlert: (alertId: string) => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5'

const protocolColors = [
    '#38bdf8',
    '#818cf8',
    '#2dd4bf',
    '#fbbf24',
    '#f472b6',
    '#a78bfa',
    '#4ade80',
    '#fb923c',
    '#94a3b8',
]

function getSeverityStyle(
    severity: string
): string {

    switch (severity.toUpperCase()) {

        case 'CRITICAL':
        case 'HIGH':
            return 'bg-red-500/10 text-red-400'

        case 'MEDIUM':
            return 'bg-amber-500/10 text-amber-400'

        case 'LOW':
            return 'bg-sky-500/10 text-sky-400'

        default:
            return 'bg-slate-700 text-slate-300'
    }
}

// ==================================================
// TRAFFIC TIMELINE
// ==================================================

function TrafficTimeline({
                             timeline,
                         }: {
    timeline: TrafficTimelinePoint[]
}) {

    if (timeline.length === 0) {
        return (
            <p className="py-10 text-center text-sm text-slate-500">
                No timeline data available.
            </p>
        )
    }

    const width = 640
    const height = 220

    const left = 38
    const right = 16
    const top = 18
    const bottom = 36

    const chartWidth =
        width - left - right

    const chartHeight =
        height - top - bottom

    const maximum = Math.max(
        1,
        ...timeline.map(
            point => point.packetCount
        )
    )

    const tickStep = Math.max(
        1,
        Math.ceil(maximum / 4)
    )

    const yMaximum = tickStep * 4

    const slotWidth =
        chartWidth / timeline.length

    const barWidth =
        Math.max(1, slotWidth * 0.72)

    const labelInterval = Math.max(
        1,
        Math.ceil(timeline.length / 6)
    )

    return (
        <div className="mt-5 overflow-x-auto">

            <svg
                viewBox={`0 0 ${width} ${height}`}
                className="w-full min-w-[320px]"
                role="img"
                aria-label="Captured packets per minute"
            >

                {/* Horizontal grid */}

                {Array.from(
                    { length: 5 },
                    (_, index) => {

                        const value =
                            tickStep * index

                        const y =
                            top + chartHeight -
                            value / yMaximum *
                            chartHeight

                        return (
                            <g key={value}>

                                <line
                                    x1={left}
                                    x2={width - right}
                                    y1={y}
                                    y2={y}
                                    stroke="#334155"
                                    strokeDasharray="4 4"
                                />

                                <text
                                    x={left - 8}
                                    y={y + 4}
                                    fill="#94a3b8"
                                    fontSize="11"
                                    textAnchor="end"
                                >
                                    {value}
                                </text>

                            </g>
                        )
                    }
                )}

                {/* Packet count bars */}

                {timeline.map((point, index) => {

                    const barHeight =
                        point.packetCount /
                        yMaximum *
                        chartHeight

                    const x =
                        left +
                        index * slotWidth +
                        (slotWidth - barWidth) / 2

                    const y =
                        top + chartHeight -
                        barHeight

                    return (
                        <g key={point.timestamp}>

                            <rect
                                x={x}
                                y={y}
                                width={barWidth}
                                height={barHeight}
                                rx={2}
                                fill="#38bdf8"
                                opacity={0.85}
                            >
                                <title>
                                    {`${point.label} UTC — ${point.packetCount} packets — ${formatBytes(point.bytes)}`}
                                </title>
                            </rect>

                            {index % labelInterval === 0 && (
                                <text
                                    x={x + barWidth / 2}
                                    y={height - 12}
                                    textAnchor="middle"
                                    fill="#94a3b8"
                                    fontSize="10"
                                >
                                    {point.label}
                                </text>
                            )}

                        </g>
                    )
                })}

            </svg>

            <div className="mt-2 flex flex-wrap items-center justify-between gap-2 text-xs text-slate-400">

                <span>
                    Interval: 1 minute
                </span>

                <span>
                    Time zone: UTC
                </span>

            </div>

        </div>
    )
}

// ==================================================
// PROTOCOL DISTRIBUTION
// ==================================================

function ProtocolDistribution({
                                  protocols,
                                  totalPackets,
                                  onViewProtocol,
                              }: {
    protocols: ProtocolStatistic[]
    totalPackets: number
    onViewProtocol: (protocol: string) => void
}) {

    const radius = 62

    const circumference =
        2 * Math.PI * radius

    const segments = protocols.map(
        (item, index) => {

            const previousPercentage =
                protocols
                    .slice(0, index)
                    .reduce(
                        (sum, protocol) =>
                            sum + protocol.percentage,
                        0
                    )

            return {
                ...item,

                color: protocolColors[
                index % protocolColors.length
                    ],

                segmentLength:
                    item.percentage /
                    100 * circumference,

                offset:
                    previousPercentage /
                    100 * circumference,
            }
        }
    )

    if (protocols.length === 0) {
        return (
            <p className="py-10 text-center text-sm text-slate-500">
                No protocol data available.
            </p>
        )
    }

    return (
        <div className="mt-4">

            <div className="mx-auto max-w-[220px]">

                <svg
                    viewBox="0 0 180 180"
                    className="w-full"
                    role="img"
                    aria-label="Packet protocol distribution"
                >

                    <circle
                        cx="90"
                        cy="90"
                        r={radius}
                        fill="none"
                        stroke="#334155"
                        strokeWidth="20"
                    />

                    {segments.map(segment => (
                        <circle
                            key={segment.protocol}
                            cx="90"
                            cy="90"
                            r={radius}
                            fill="none"
                            stroke={segment.color}
                            strokeWidth="20"
                            strokeDasharray={
                                `${segment.segmentLength} ${circumference}`
                            }
                            strokeDashoffset={
                                -segment.offset
                            }
                            transform="rotate(-90 90 90)"
                        >
                            <title>
                                {`${segment.protocol}: ${segment.packetCount} packets (${segment.percentage.toFixed(1)}%)`}
                            </title>
                        </circle>
                    ))}

                    <text
                        x="90"
                        y="86"
                        textAnchor="middle"
                        fill="#f8fafc"
                        fontSize="27"
                        fontWeight="700"
                    >
                        {totalPackets}
                    </text>

                    <text
                        x="90"
                        y="105"
                        textAnchor="middle"
                        fill="#94a3b8"
                        fontSize="12"
                    >
                        Packets
                    </text>

                </svg>

            </div>

            {/* Interactive protocol legend */}

            <div className="mt-3 space-y-1">

                {segments.map(segment => (
                    <button
                        key={segment.protocol}
                        type="button"
                        onClick={() =>
                            onViewProtocol(
                                segment.protocol
                            )
                        }
                        className="flex w-full items-center gap-3 rounded-lg px-3 py-2 text-left text-sm transition-colors hover:bg-slate-800 focus-visible:outline-2 focus-visible:outline-sky-400"
                    >

                        <span
                            className="h-2.5 w-2.5 shrink-0 rounded-full"
                            style={{
                                backgroundColor:
                                segment.color,
                            }}
                        />

                        <span className="min-w-0 flex-1 truncate font-medium text-slate-200">
                            {segment.protocol}
                        </span>

                        <span className="tabular-nums text-slate-400">
                            {segment.packetCount}
                        </span>

                        <span className="w-14 text-right tabular-nums text-slate-300">
                            {segment.percentage.toFixed(1)}%
                        </span>

                        <ChevronRight
                            size={14}
                            className="shrink-0 text-slate-500"
                        />

                    </button>
                ))}

            </div>

        </div>
    )
}

// ==================================================
// NETWORK OVERVIEW
// ==================================================

function NetworkOverview({
                             challenge,
                             onViewProtocol,
                             onViewEndpoint,
                             onViewAlert,
                         }: NetworkOverviewProps) {

    const statistics = useMemo(
        () => buildNetworkOverviewStatistics(
            challenge
        ),
        [challenge]
    )

    const monitoringAsset =
        challenge.assets.find(
            asset =>
                asset.id ===
                challenge.capture.monitoringAssetId
        )

    const statisticCards = [
        {
            label: 'Captured Packets',
            value: statistics.totalPackets,
            icon: Activity,
            iconClass: 'text-sky-400',
        },
        {
            label: 'Network Assets',
            value: statistics.totalAssets,
            icon: Monitor,
            iconClass: 'text-indigo-400',
        },
        {
            label: 'Connections',
            value: statistics.totalConnections,
            icon: Network,
            iconClass: 'text-teal-400',
        },
        {
            label: 'Security Alerts',
            value: statistics.totalAlerts,
            icon: ShieldAlert,
            iconClass: 'text-amber-400',
        },
    ]

    const maximumTalkerBytes = Math.max(
        1,
        ...statistics.topTalkers.map(
            endpoint => endpoint.totalBytes
        )
    )

    return (
        <div className="min-w-0 space-y-5 text-slate-100">

            {/* ================================== */}
            {/* CAPTURE SUMMARY                    */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex items-start gap-3">

                        <div className="rounded-xl bg-sky-500/10 p-3">

                            <Activity
                                size={25}
                                className="text-sky-400"
                            />

                        </div>

                        <div className="min-w-0">

                            <h2 className="text-xl font-bold text-slate-100">
                                Network Overview
                            </h2>

                            <p className="mt-1 text-sm text-slate-400">
                                {challenge.capture.name}
                            </p>

                        </div>

                    </div>

                    {challenge.capture.simulated && (
                        <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-3 py-1.5 text-xs font-medium text-sky-400">
                            Simulated Capture
                        </span>
                    )}

                </div>

                <dl className="mt-5 grid gap-4 rounded-lg bg-slate-950/60 p-4 text-sm sm:grid-cols-2">

                    <div>
                        <dt className="text-xs text-slate-500">
                            Capture ID
                        </dt>

                        <dd className="mt-1 font-mono text-slate-200">
                            {challenge.capture.id}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Monitoring Asset
                        </dt>

                        <dd className="mt-1 break-words text-slate-200">
                            {monitoringAsset?.hostname ??
                                challenge.capture.monitoringAssetId}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Capture Start
                        </dt>

                        <dd className="mt-1 break-words font-mono text-xs text-slate-300">
                            {formatUtcTimestamp(
                                challenge.capture.startedAt
                            )}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Capture End
                        </dt>

                        <dd className="mt-1 break-words font-mono text-xs text-slate-300">
                            {formatUtcTimestamp(
                                challenge.capture.endedAt
                            )}
                        </dd>
                    </div>

                </dl>

                <p className="mt-4 text-sm leading-relaxed text-slate-400">
                    {challenge.capture.description}
                </p>

                <div className="mt-4 flex flex-wrap gap-3">

                    <div className="flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm">

                        <Clock
                            size={16}
                            className="text-sky-400"
                        />

                        <span className="text-slate-400">
                            Duration:
                        </span>

                        <span className="font-medium">
                            {formatDuration(
                                statistics.captureDurationMillis
                            )}
                        </span>

                    </div>

                    <div className="flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm">

                        <Database
                            size={16}
                            className="text-teal-400"
                        />

                        <span className="text-slate-400">
                            Observed Traffic:
                        </span>

                        <span className="font-medium">
                            {formatBytes(
                                statistics.totalBytes
                            )}
                        </span>

                    </div>

                </div>

            </section>

            {/* ================================== */}
            {/* SUMMARY CARDS                      */}
            {/* ================================== */}

            <section className="grid grid-cols-2 gap-3 2xl:grid-cols-4">

                {statisticCards.map(({
                                         label,
                                         value,
                                         icon: Icon,
                                         iconClass,
                                     }) => (
                    <div
                        key={label}
                        className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-4"
                    >

                        <div className="flex items-center justify-between gap-2">

                            <p className="text-xs font-medium text-slate-400">
                                {label}
                            </p>

                            <Icon
                                size={19}
                                className={`shrink-0 ${iconClass}`}
                            />

                        </div>

                        <p className="mt-3 text-3xl font-bold tabular-nums text-slate-100">
                            {value.toLocaleString('en-US')}
                        </p>

                    </div>
                ))}

            </section>

            {/* ================================== */}
            {/* TRAFFIC TIMELINE                   */}
            {/* ================================== */}

            <section className={panelClassName}>

                <h3 className="font-semibold text-slate-100">
                    Traffic Timeline
                </h3>

                <p className="mt-1 text-xs text-slate-400">
                    Observed packet count per minute.
                </p>

                <TrafficTimeline
                    timeline={statistics.timeline}
                />

            </section>

            {/* ================================== */}
            {/* PROTOCOLS & TOP TALKERS            */}
            {/* ================================== */}

            <div className="grid items-start gap-4 2xl:grid-cols-2">

                {/* Protocol distribution */}

                <section className={panelClassName}>

                    <h3 className="font-semibold text-slate-100">
                        Protocol Distribution
                    </h3>

                    <p className="mt-1 text-xs text-slate-400">
                        Select a protocol to inspect its packets.
                    </p>

                    <ProtocolDistribution
                        protocols={statistics.protocols}
                        totalPackets={
                            statistics.totalPackets
                        }
                        onViewProtocol={onViewProtocol}
                    />

                </section>

                {/* Top talkers */}

                <section className={panelClassName}>

                    <h3 className="font-semibold text-slate-100">
                        Top Talkers
                    </h3>

                    <p className="mt-1 text-xs text-slate-400">
                        Endpoints ranked by observed sent and received bytes.
                    </p>

                    <div className="mt-5 space-y-4">

                        {statistics.topTalkers.length === 0 && (
                            <p className="py-6 text-center text-sm text-slate-500">
                                No endpoint data available.
                            </p>
                        )}

                        {statistics.topTalkers.map(
                            endpoint => (
                                <button
                                    key={endpoint.ipAddress}
                                    type="button"
                                    onClick={() =>
                                        onViewEndpoint(
                                            endpoint.ipAddress
                                        )
                                    }
                                    className="w-full rounded-lg p-2 text-left transition-colors hover:bg-slate-800 focus-visible:outline-2 focus-visible:outline-sky-400"
                                >

                                    <div className="flex items-start justify-between gap-3">

                                        <div className="min-w-0">

                                            <p className="truncate text-sm font-medium text-slate-200">
                                                {endpoint.hostname}
                                            </p>

                                            {endpoint.hostname !==
                                                endpoint.ipAddress && (
                                                    <p className="mt-1 break-all font-mono text-xs text-slate-500">
                                                        {endpoint.ipAddress}
                                                    </p>
                                                )}

                                        </div>

                                        <span className="shrink-0 text-sm font-medium tabular-nums text-slate-300">
                                            {formatBytes(
                                                endpoint.totalBytes
                                            )}
                                        </span>

                                    </div>

                                    <div className="mt-3 h-2 overflow-hidden rounded-full bg-slate-800">

                                        <div
                                            className="h-full rounded-full bg-sky-500"
                                            style={{
                                                width:
                                                    `${endpoint.totalBytes /
                                                    maximumTalkerBytes *
                                                    100}%`,
                                            }}
                                        />

                                    </div>

                                    <div className="mt-2 flex flex-wrap justify-between gap-2 text-xs text-slate-500">

                                        <span>
                                            Sent: {formatBytes(
                                            endpoint.sentBytes
                                        )}
                                        </span>

                                        <span>
                                            Received: {formatBytes(
                                            endpoint.receivedBytes
                                        )}
                                        </span>

                                    </div>

                                </button>
                            )
                        )}

                    </div>

                    <p className="mt-4 border-t border-slate-800 pt-3 text-xs leading-relaxed text-slate-500">
                        Endpoint totals include both directions
                        and should not be added together to
                        calculate total captured traffic.
                    </p>

                </section>

            </div>

            {/* ================================== */}
            {/* NETWORK ZONE DISTRIBUTION          */}
            {/* ================================== */}

            <section className={panelClassName}>

                <h3 className="font-semibold text-slate-100">
                    Network Zones
                </h3>

                <p className="mt-1 text-xs text-slate-400">
                    Inventory assets grouped by network zone.
                </p>

                <div className="mt-4 grid gap-3 sm:grid-cols-2">

                    {statistics.zones.map(zone => (
                        <div
                            key={zone.id}
                            className="rounded-lg border border-slate-700 bg-slate-950/50 p-4"
                        >

                            <div className="flex items-start justify-between gap-3">

                                <div className="min-w-0">

                                    <div className="flex items-center gap-2">

                                        <Network
                                            size={17}
                                            className="shrink-0 text-teal-400"
                                        />

                                        <p className="text-sm font-semibold text-slate-200">
                                            {zone.name}
                                        </p>

                                    </div>

                                    <p className="mt-2 break-all font-mono text-xs text-slate-400">
                                        {zone.subnet}
                                    </p>

                                </div>

                                <div className="shrink-0 text-right">

                                    <p className="text-xl font-bold tabular-nums">
                                        {zone.assetCount}
                                    </p>

                                    <p className="text-xs text-slate-500">
                                        Assets
                                    </p>

                                </div>

                            </div>

                            <div className="mt-4 h-1.5 overflow-hidden rounded-full bg-slate-800">

                                <div
                                    className="h-full rounded-full bg-teal-500"
                                    style={{
                                        width:
                                            `${zone.percentage}%`,
                                    }}
                                />

                            </div>

                            <p className="mt-2 text-right text-xs text-slate-400">
                                {zone.percentage.toFixed(1)}%
                            </p>

                        </div>
                    ))}

                </div>

                {statistics.zones.length === 0 && (
                    <p className="mt-4 text-sm text-slate-500">
                        No network zones available.
                    </p>
                )}

                <p className="mt-4 text-xs leading-relaxed text-slate-500">
                    External endpoints may appear in captured
                    traffic without being registered inventory assets.
                </p>

            </section>

            {/* ================================== */}
            {/* RECENT SECURITY ALERTS             */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="flex items-center gap-2">

                    <ShieldAlert
                        size={20}
                        className="text-amber-400"
                    />

                    <h3 className="font-semibold text-slate-100">
                        Recent Security Alerts
                    </h3>

                </div>

                <p className="mt-1 text-xs text-slate-400">
                    Latest recorded alerts in chronological order,
                    newest first.
                </p>

                <div className="mt-4 divide-y divide-slate-800">

                    {statistics.recentAlerts.map(alert => (
                        <button
                            key={alert.id}
                            type="button"
                            onClick={() =>
                                onViewAlert(alert.id)
                            }
                            className="flex w-full items-center gap-3 rounded-lg px-2 py-4 text-left transition-colors hover:bg-slate-800 focus-visible:outline-2 focus-visible:outline-sky-400"
                        >

                            <div className="min-w-0 flex-1">

                                <div className="flex flex-wrap items-center gap-2">

                                    <span className="font-mono text-xs text-slate-500">
                                        {alert.id}
                                    </span>

                                    <span className={`rounded-md px-2 py-1 text-[10px] font-semibold ${getSeverityStyle(
                                        alert.severity
                                    )}`}>
                                        {alert.severity}
                                    </span>

                                </div>

                                <p className="mt-2 text-sm font-medium text-slate-200">
                                    {alert.title}
                                </p>

                                <p className="mt-1 text-xs text-slate-400">
                                    {formatUtcTime(
                                        alert.timestamp
                                    )} UTC
                                </p>

                            </div>

                            <ChevronRight
                                size={18}
                                className="shrink-0 text-slate-500"
                            />

                        </button>
                    ))}

                    {statistics.recentAlerts.length === 0 && (
                        <p className="py-8 text-center text-sm text-slate-500">
                            No security alerts available.
                        </p>
                    )}

                </div>

                <div className="mt-4 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                    <Info
                        size={17}
                        className="mt-0.5 shrink-0 text-sky-400"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">
                        Alert severity alone does not establish
                        an incident. Correlate packet records,
                        network connections, asset information
                        and applicable corporate policies before
                        submitting your investigation.
                    </p>

                </div>

            </section>

        </div>
    )
}

export default NetworkOverview