import { useMemo } from 'react'

import {
    Network,
    Activity,
    Database,
    ListFilter,
    Search,
    SearchX,
    RotateCcw,
    CheckCircle2,
    Lock,
    Info,
    List,
} from 'lucide-react'

import type {
    NetWatchResponse,
    ConnectionFiltersState,
} from '../netwatch.types'

import {
    createDefaultConnectionFilters,
    hasActiveConnectionFilters,
    getConnectionProtocols,
    getConnectionStates,
    getConnectionEndpointIps,
    filterNetworkConnections,
    getConnectionPackets,
    formatBytes,
    formatDuration,
    formatPacketTime,
    resolveEndpointHostname,
} from '../netwatch.utils'

import ConnectionDetails from './ConnectionDetails'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface NetworkConnectionsProps {
    challenge: NetWatchResponse

    filters: ConnectionFiltersState

    activeConnectionId: string | null

    selectedConnectionId: string | null

    evidenceLocked: boolean

    onFiltersChange: (
        filters: ConnectionFiltersState
    ) => void

    onInspectConnection: (
        connectionId: string
    ) => void

    onSelectConnection: (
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
// SUMMARY CARD
// ==================================================

interface SummaryCardProps {
    label: string
    value: string | number
    highlighted?: boolean
}

function SummaryCard({
                         label,
                         value,
                         highlighted = false,
                     }: SummaryCardProps) {

    return (
        <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

            <p className="text-xs text-slate-500">
                {label}
            </p>

            <p className={`
                mt-2 break-all font-mono
                text-lg font-semibold
                ${
                highlighted
                    ? 'text-sky-400'
                    : 'text-slate-100'
            }
            `}>

                {value}

            </p>

        </div>
    )
}

// ==================================================
// NETWORK CONNECTIONS COMPONENT
// ==================================================

function NetworkConnections({
                                challenge,
                                filters,
                                activeConnectionId,
                                selectedConnectionId,
                                evidenceLocked,
                                onFiltersChange,
                                onInspectConnection,
                                onSelectConnection,
                                onViewPackets,
                                onInspectPacket,
                            }: NetworkConnectionsProps) {

    // ==============================================
    // DATASET
    // ==============================================

    const connections = challenge.connections

    const assets = challenge.assets

    const packets = challenge.packets

    // ==============================================
    // FILTER OPTIONS
    // ==============================================

    const protocols = useMemo(
        () => getConnectionProtocols(connections),
        [connections]
    )

    const states = useMemo(
        () => getConnectionStates(connections),
        [connections]
    )

    const endpointIps = useMemo(() => {

        const addresses = new Set([
            ...getConnectionEndpointIps(connections),
            ...assets.map(asset => asset.ipAddress),
        ])

        return Array.from(addresses).sort(
            (first, second) =>
                first.localeCompare(
                    second,
                    undefined,
                    { numeric: true }
                )
        )

    }, [connections, assets])

    // ==============================================
    // ENDPOINT HOSTNAME LOOKUP
    // ==============================================

    const hostnameByIp = useMemo(
        () => new Map(
            assets.map(asset => [
                asset.ipAddress,
                asset.hostname,
            ])
        ),
        [assets]
    )

    // ==============================================
    // FILTERED CONNECTIONS
    // ==============================================

    const filteredConnections = useMemo(
        () => filterNetworkConnections(
            connections,
            assets,
            filters
        ).sort(
            (first, second) =>
                first.id.localeCompare(
                    second.id,
                    undefined,
                    { numeric: true }
                )
        ),
        [connections, assets, filters]
    )

    // ==============================================
    // ACTIVE CONNECTION RESOLUTION
    // ==============================================

    const activeConnection = useMemo(
        () => filteredConnections.find(
            connection =>
                connection.id === activeConnectionId
        ) ?? filteredConnections[0] ?? null,
        [filteredConnections, activeConnectionId]
    )

    const effectiveActiveConnectionId =
        activeConnection?.id ?? null

    // ==============================================
    // SELECTED EVIDENCE
    // ==============================================

    const selectedConnection = useMemo(
        () => connections.find(
            connection =>
                connection.id === selectedConnectionId
        ) ?? null,
        [connections, selectedConnectionId]
    )

    const selectedEvidenceHidden =
        selectedConnection !== null &&
        !filteredConnections.some(
            connection =>
                connection.id === selectedConnection.id
        )

    // ==============================================
    // SUMMARY STATISTICS
    // ==============================================

    const statistics = useMemo(
        () => connections.reduce(
            (result, connection) => ({
                packetCount:
                    result.packetCount +
                    connection.packetCount,

                observedBytes:
                    result.observedBytes +
                    connection.bytesTransferred,
            }),
            {
                packetCount: 0,
                observedBytes: 0,
            }
        ),
        [connections]
    )

    // ==============================================
    // ACTIVE FILTER DETECTION
    // ==============================================

    const hasActiveFilters =
        hasActiveConnectionFilters(filters)

    // ==============================================
    // UPDATE FILTER
    // ==============================================

    function updateFilter<
        K extends keyof ConnectionFiltersState
    >(
        key: K,
        value: ConnectionFiltersState[K]
    ) {

        onFiltersChange({
            ...filters,
            [key]: value,
        })
    }

    // ==============================================
    // CLEAR FILTERS
    // ==============================================

    function handleClearFilters() {

        onFiltersChange(
            createDefaultConnectionFilters()
        )
    }

    // ==============================================
    // INSPECT CONNECTION
    // ==============================================

    function handleInspectConnection(
        connectionId: string
    ) {

        const exists =
            filteredConnections.some(
                connection =>
                    connection.id === connectionId
            )

        if (!exists) {
            return
        }

        onInspectConnection(connectionId)
    }

    // ==============================================
    // SELECT CONNECTION EVIDENCE
    // ==============================================

    function handleSelectConnection(
        connectionId: string
    ) {

        if (evidenceLocked) {
            return
        }

        if (connectionId === selectedConnectionId) {
            return
        }

        if (
            connectionId !==
            effectiveActiveConnectionId
        ) {
            return
        }

        onSelectConnection(connectionId)
    }

    // ==============================================
    // VIEW RELATED PACKETS
    // ==============================================

    function handleViewPackets(
        connectionId: string
    ) {

        if (
            !activeConnection ||
            activeConnection.id !== connectionId
        ) {
            return
        }

        const relatedPackets =
            getConnectionPackets(
                activeConnection,
                packets
            )

        if (relatedPackets.length === 0) {
            return
        }

        onViewPackets(connectionId)
    }

    // ==============================================
    // INSPECT RELATED PACKET
    // ==============================================

    function handleInspectPacket(
        connectionId: string,
        packetId: string
    ) {

        if (
            !activeConnection ||
            activeConnection.id !== connectionId
        ) {
            return
        }

        const relatedPackets =
            getConnectionPackets(
                activeConnection,
                packets
            )

        const exists = relatedPackets.some(
            packet => packet.id === packetId
        )

        if (!exists) {
            return
        }

        onInspectPacket(
            connectionId,
            packetId
        )
    }

    // ==============================================
    // SHARED FILTER STYLE
    // ==============================================

    const filterControlClassName =
        'w-full min-w-0 rounded-lg border border-slate-700 bg-slate-950 px-3 py-2.5 text-sm text-slate-200 outline-none transition-colors focus:border-sky-500 focus:ring-1 focus:ring-sky-500'

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5 text-slate-100">

            {/* ================================== */}
            {/* MODULE HEADER                      */}
            {/* ================================== */}

            <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex min-w-0 items-start gap-3">

                        <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                            <Network
                                size={25}
                                className="text-sky-400"
                            />

                        </div>

                        <div className="min-w-0">

                            <h2 className="text-lg font-semibold text-slate-100">

                                Network Connections

                            </h2>

                            <p className="mt-1 text-sm leading-relaxed text-slate-400">

                                Analyze observed communication
                                sessions, inspect network endpoints
                                and correlate related packet records.

                            </p>

                        </div>

                    </div>

                    {challenge.capture.simulated && (

                        <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs font-medium text-sky-400">

                            Simulated Capture

                        </span>

                    )}

                </div>

                {/* ============================== */}
                {/* SUMMARY STATISTICS             */}
                {/* ============================== */}

                <div className="mt-5 grid grid-cols-2 gap-3 xl:grid-cols-4">

                    <SummaryCard
                        label="Total Connections"
                        value={connections.length}
                    />

                    <SummaryCard
                        label="Matching Connections"
                        value={filteredConnections.length}
                        highlighted
                    />

                    <SummaryCard
                        label="Captured Packets"
                        value={statistics.packetCount}
                    />

                    <SummaryCard
                        label="Observed Bytes"
                        value={formatBytes(
                            statistics.observedBytes
                        )}
                    />

                </div>

                {/* ============================== */}
                {/* ACTIVE CONNECTION AND EVIDENCE */}
                {/* ============================== */}

                <div className="mt-3 grid grid-cols-2 gap-3">

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <Activity
                                size={15}
                                className="shrink-0 text-sky-400"
                            />

                            <p className="text-xs text-slate-500">

                                Active Connection

                            </p>

                        </div>

                        <p className="mt-2 break-all font-mono text-sm font-semibold text-sky-400">

                            {effectiveActiveConnectionId ?? 'None'}

                        </p>

                    </div>

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            {evidenceLocked ? (

                                <Lock
                                    size={15}
                                    className="shrink-0 text-slate-500"
                                />

                            ) : (

                                <CheckCircle2
                                    size={15}
                                    className={
                                        selectedConnection
                                            ? 'shrink-0 text-emerald-400'
                                            : 'shrink-0 text-slate-500'
                                    }
                                />

                            )}

                            <p className="text-xs text-slate-500">

                                Connection Evidence

                            </p>

                        </div>

                        <p className={`
                            mt-2 break-all font-mono
                            text-sm font-semibold
                            ${
                            selectedConnection
                                ? 'text-emerald-400'
                                : 'text-slate-500'
                        }
                        `}>

                            {selectedConnection?.id ?? 'Not selected'}

                        </p>

                    </div>

                </div>

                {/* ============================== */}
                {/* CAPTURE NOTICE                 */}
                {/* ============================== */}

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                    <Database
                        size={16}
                        className="mt-0.5 shrink-0 text-slate-500"
                    />

                    <div className="min-w-0">

                        <p className="break-words text-xs font-medium text-slate-300">

                            {challenge.capture.name}

                        </p>

                        <p className="mt-1 text-xs leading-relaxed text-slate-500">

                            Connection states and traffic
                            statistics describe historical
                            capture observations, not live
                            network activity.

                        </p>

                    </div>

                </div>

            </section>

            {/* ================================== */}
            {/* CONNECTION FILTERS                 */}
            {/* ================================== */}

            <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <ListFilter
                            size={20}
                            className="text-sky-400"
                        />

                        <h3 className="font-semibold">

                            Connection Filters

                        </h3>

                    </div>

                    <button
                        type="button"
                        disabled={!hasActiveFilters}
                        onClick={handleClearFilters}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-300 transition-colors hover:bg-slate-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <RotateCcw size={14}/>

                        Clear Filters

                    </button>

                </div>

                {/* ============================== */}
                {/* SEARCH                         */}
                {/* ============================== */}

                <label className="mt-5 block">

                    <span className="mb-2 block text-xs font-medium text-slate-400">

                        Search Connections

                    </span>

                    <div className="relative">

                        <Search
                            size={17}
                            className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-500"
                        />

                        <input
                            type="search"
                            value={filters.search}
                            onChange={event =>
                                updateFilter(
                                    'search',
                                    event.target.value
                                )
                            }
                            placeholder="Search connection ID, IP, hostname, protocol..."
                            className={`${filterControlClassName} pl-10`}
                        />

                    </div>

                </label>

                {/* ============================== */}
                {/* FILTER OPTIONS                 */}
                {/* ============================== */}

                <div className="mt-4 grid gap-3 lg:grid-cols-3">

                    {/* PROTOCOL */}

                    <label className="min-w-0">

                        <span className="mb-2 block text-xs font-medium text-slate-400">

                            Protocol

                        </span>

                        <select
                            value={filters.protocol}
                            onChange={event =>
                                updateFilter(
                                    'protocol',
                                    event.target.value
                                )
                            }
                            className={filterControlClassName}
                        >

                            <option value="ALL">
                                All Protocols
                            </option>

                            {protocols.map(protocol => (

                                <option
                                    key={protocol}
                                    value={protocol}
                                >
                                    {protocol}
                                </option>

                            ))}

                        </select>

                    </label>

                    {/* ENDPOINT */}

                    <label className="min-w-0">

                        <span className="mb-2 block text-xs font-medium text-slate-400">

                            Endpoint IP

                        </span>

                        <select
                            value={filters.endpointIp}
                            onChange={event =>
                                updateFilter(
                                    'endpointIp',
                                    event.target.value
                                )
                            }
                            className={filterControlClassName}
                        >

                            <option value="">
                                All Endpoints
                            </option>

                            {endpointIps.map(ipAddress => {

                                const hostname =
                                    resolveEndpointHostname(
                                        ipAddress,
                                        assets
                                    )

                                return (
                                    <option
                                        key={ipAddress}
                                        value={ipAddress}
                                    >

                                        {
                                            hostname === ipAddress
                                                ? ipAddress
                                                : `${hostname} (${ipAddress})`
                                        }

                                    </option>
                                )
                            })}

                        </select>

                    </label>

                    {/* CONNECTION STATE */}

                    <label className="min-w-0">

                        <span className="mb-2 block text-xs font-medium text-slate-400">

                            Connection State

                        </span>

                        <select
                            value={filters.state}
                            onChange={event =>
                                updateFilter(
                                    'state',
                                    event.target.value
                                )
                            }
                            className={filterControlClassName}
                        >

                            <option value="ALL">
                                All States
                            </option>

                            {states.map(state => (

                                <option
                                    key={state}
                                    value={state}
                                >
                                    {state}
                                </option>

                            ))}

                        </select>

                    </label>

                </div>

                {/* ============================== */}
                {/* FILTER SUMMARY                 */}
                {/* ============================== */}

                <div className="mt-4 flex flex-wrap items-center justify-between gap-2 border-t border-slate-800 pt-4">

                    <p
                        role="status"
                        className="text-xs text-slate-400"
                    >

                        Showing{' '}

                        <span className="font-semibold text-sky-400">

                            {filteredConnections.length}

                        </span>

                        {' '}of {connections.length} connections

                    </p>

                    {hasActiveFilters && (

                        <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2 py-1 text-xs text-sky-400">

                            Filters Active

                        </span>

                    )}

                </div>

            </section>

            {/* ================================== */}
            {/* HIDDEN EVIDENCE NOTICE             */}
            {/* ================================== */}

            {selectedEvidenceHidden && (

                <div
                    role="status"
                    className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-900 p-4"
                >

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-sky-400"
                    />

                    <div className="min-w-0">

                        <p className="text-sm font-medium text-slate-200">

                            Selected evidence is outside the
                            current filter results

                        </p>

                        <p className="mt-1 break-words text-xs leading-relaxed text-slate-400">

                            Connection{' '}

                            <span className="font-mono font-medium text-emerald-400">

                                {selectedConnection?.id}

                            </span>

                            {' '}remains selected as investigation
                            evidence. Changing connection filters
                            does not remove your selected evidence.

                        </p>

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* CONNECTION LIST                    */}
            {/* ================================== */}

            <section className="min-w-0 overflow-hidden rounded-xl border border-slate-700 bg-slate-900">

                <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-700 p-5">

                    <div className="flex items-center gap-2">

                        <List
                            size={20}
                            className="text-sky-400"
                        />

                        <h3 className="font-semibold">

                            Connection List

                        </h3>

                    </div>

                    <span className="text-xs text-slate-500">

                        {filteredConnections.length} records

                    </span>

                </div>

                {/* ============================== */}
                {/* EMPTY STATE                    */}
                {/* ============================== */}

                {filteredConnections.length === 0 ? (

                    <div className="flex min-h-64 flex-col items-center justify-center px-5 py-10 text-center">

                        <div className="rounded-full bg-slate-800 p-4">

                            <SearchX
                                size={32}
                                className="text-slate-500"
                            />

                        </div>

                        <h4 className="mt-4 text-sm font-semibold text-slate-200">

                            No matching connections

                        </h4>

                        <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">

                            No connection records match the
                            current filter conditions.

                        </p>

                        {hasActiveFilters && (

                            <button
                                type="button"
                                onClick={handleClearFilters}
                                className="mt-4 rounded-lg border border-slate-700 bg-slate-800 px-4 py-2 text-xs font-medium text-slate-300 transition-colors hover:bg-slate-700 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
                            >

                                Clear Filters

                            </button>

                        )}

                    </div>

                ) : (

                    /* ========================== */
                    /* CONNECTION TABLE           */
                    /* ========================== */

                    <div
                        tabIndex={0}
                        aria-label="Scrollable network connection list"
                        className="max-h-[480px] overflow-auto outline-none focus-visible:ring-1 focus-visible:ring-inset focus-visible:ring-sky-500"
                    >

                        <table className="w-full min-w-[1200px] border-collapse text-left text-xs">

                            <thead className="sticky top-0 z-10 bg-slate-800 text-slate-400">

                            <tr>

                                {[
                                    'Connection ID',
                                    'Source',
                                    'Destination',
                                    'Source Port',
                                    'Destination Port',
                                    'Protocol',
                                    'Start Time (UTC)',
                                    'Duration',
                                    'Packets',
                                    'Observed Bytes',
                                    'State',
                                ].map(column => (

                                    <th
                                        key={column}
                                        scope="col"
                                        className="whitespace-nowrap border-b border-slate-700 px-3 py-3 font-medium"
                                    >

                                        {column}

                                    </th>

                                ))}

                            </tr>

                            </thead>

                            <tbody>

                            {filteredConnections.map(connection => {

                                const isActive =
                                    connection.id ===
                                    effectiveActiveConnectionId

                                const isSelected =
                                    connection.id ===
                                    selectedConnectionId

                                const sourceHostname =
                                    hostnameByIp.get(
                                        connection.sourceIp
                                    )

                                const destinationHostname =
                                    hostnameByIp.get(
                                        connection.destinationIp
                                    )

                                return (
                                    <tr
                                        key={connection.id}
                                        onClick={() =>
                                            handleInspectConnection(
                                                connection.id
                                            )
                                        }
                                        className={`
                                                cursor-pointer
                                                border-b border-slate-800
                                                transition-colors
                                                ${
                                            isActive
                                                ? 'bg-sky-500/10'
                                                : 'bg-slate-950/30 hover:bg-slate-800/70'
                                        }
                                            `}
                                    >

                                        {/* CONNECTION ID */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                            <div className="flex items-center gap-2">

                                                <button
                                                    type="button"
                                                    aria-pressed={isActive}
                                                    onClick={event => {

                                                        event.stopPropagation()

                                                        handleInspectConnection(
                                                            connection.id
                                                        )
                                                    }}
                                                    className="rounded font-mono font-medium text-sky-400 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
                                                >

                                                    {connection.id}

                                                </button>

                                                {isSelected && (

                                                    <span title="Selected as investigation evidence">

                                                            <CheckCircle2
                                                                size={15}
                                                                aria-label="Selected as evidence"
                                                                className="text-emerald-400"
                                                            />

                                                        </span>

                                                )}

                                            </div>

                                        </td>

                                        {/* SOURCE */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                            {sourceHostname && (

                                                <p className="mb-1 font-medium text-slate-200">

                                                    {sourceHostname}

                                                </p>

                                            )}

                                            <p className="font-mono text-slate-400">

                                                {connection.sourceIp}

                                            </p>

                                        </td>

                                        {/* DESTINATION */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                            {destinationHostname && (

                                                <p className="mb-1 font-medium text-slate-200">

                                                    {destinationHostname}

                                                </p>

                                            )}

                                            <p className="font-mono text-slate-400">

                                                {connection.destinationIp}

                                            </p>

                                        </td>

                                        {/* SOURCE PORT */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {connection.sourcePort ?? '—'}

                                        </td>

                                        {/* DESTINATION PORT */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {connection.destinationPort ?? '—'}

                                        </td>

                                        {/* PROTOCOL */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                                <span className="rounded border border-slate-700 bg-slate-800 px-2 py-1 font-mono text-slate-200">

                                                    {connection.protocol}

                                                </span>

                                        </td>

                                        {/* START TIME */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-400">

                                            {formatPacketTime(
                                                connection.startedAt
                                            )}

                                        </td>

                                        {/* DURATION */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {formatDuration(
                                                connection.durationMillis
                                            )}

                                        </td>

                                        {/* PACKET COUNT */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {connection.packetCount}

                                        </td>

                                        {/* OBSERVED BYTES */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {formatBytes(
                                                connection.bytesTransferred
                                            )}

                                        </td>

                                        {/* CONNECTION STATE */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                                <span className={`
                                                    inline-block
                                                    rounded-md border
                                                    px-2 py-1
                                                    font-medium
                                                    ${getConnectionStateStyle(
                                                    connection.state
                                                )}
                                                `}>

                                                    {connection.state}

                                                </span>

                                        </td>

                                    </tr>
                                )
                            })}

                            </tbody>

                        </table>

                    </div>

                )}

                {/* ============================== */}
                {/* TABLE FOOTER                   */}
                {/* ============================== */}

                <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-700 px-5 py-3">

                    <p className="text-xs text-slate-500">

                        Select a connection to inspect
                        its details.

                    </p>

                    <div className="flex items-center gap-4">

                        <div className="flex items-center gap-1.5">

                            <span className="h-2 w-2 rounded-full bg-sky-400"/>

                            <span className="text-xs text-slate-400">

                                Active

                            </span>

                        </div>

                        <div className="flex items-center gap-1.5">

                            <CheckCircle2
                                size={13}
                                className="text-emerald-400"
                            />

                            <span className="text-xs text-slate-400">

                                Selected Evidence

                            </span>

                        </div>

                    </div>

                </div>

            </section>

            {/* ================================== */}
            {/* CONNECTION DETAILS                 */}
            {/* ================================== */}

            <ConnectionDetails
                connection={activeConnection}
                assets={assets}
                packets={packets}
                selectedConnectionId={selectedConnectionId}
                evidenceLocked={evidenceLocked}
                onSelectEvidence={handleSelectConnection}
                onViewPackets={handleViewPackets}
                onInspectPacket={handleInspectPacket}
            />

        </div>
    )
}

export default NetworkConnections