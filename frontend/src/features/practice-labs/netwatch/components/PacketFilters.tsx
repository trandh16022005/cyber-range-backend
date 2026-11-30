import { useMemo, useState } from 'react'

import {
    Search,
    ListFilter,
    RotateCcw,
    ChevronDown,
    ChevronUp,
    Settings2,
    AlertCircle,
    Clock,
} from 'lucide-react'

import type {
    NetworkPacketResponse,
    NetworkAssetResponse,
    PacketFiltersState,
} from '../netwatch.types'

import {
    createDefaultPacketFilters,
    hasActivePacketFilters,
    getPacketProtocols,
    getPacketConnectionIds,
    getPacketEndpointIps,
    resolveEndpointHostname,
    validatePacketFilters,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface PacketFiltersProps {
    packets: NetworkPacketResponse[]

    assets: NetworkAssetResponse[]

    filters: PacketFiltersState

    filteredCount: number

    onFiltersChange: (
        filters: PacketFiltersState
    ) => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const inputClassName =
    'w-full min-w-0 rounded-lg border border-slate-700 ' +
    'bg-slate-950 px-3 py-2.5 text-sm text-slate-200 ' +
    'placeholder:text-slate-500 outline-none ' +
    'transition-colors focus:border-sky-500 ' +
    'focus:ring-1 focus:ring-sky-500/30'

const labelClassName =
    'mb-1.5 block text-xs font-medium text-slate-400'

// ==================================================
// PACKET FILTERS COMPONENT
// ==================================================

function PacketFilters({
                           packets,
                           assets,
                           filters,
                           filteredCount,
                           onFiltersChange,
                       }: PacketFiltersProps) {

    const [advancedOpen, setAdvancedOpen] =
        useState(true)

    // ==============================================
    // FILTER OPTIONS
    // ==============================================

    const protocols = useMemo(
        () => getPacketProtocols(packets),
        [packets]
    )

    const connectionIds = useMemo(
        () => getPacketConnectionIds(packets),
        [packets]
    )

    const endpointIps = useMemo(
        () => Array.from(
            new Set([
                ...getPacketEndpointIps(packets),
                ...assets.map(asset => asset.ipAddress),
            ])
        ).sort((first, second) =>
            first.localeCompare(
                second,
                undefined,
                { numeric: true }
            )
        ),
        [packets, assets]
    )

    // ==============================================
    // FILTER VALIDATION
    // ==============================================

    const validationError =
        validatePacketFilters(filters)

    const hasActiveFilters =
        hasActivePacketFilters(filters)

    const activeFilterCount =
        Object.entries(filters).filter(
            ([key, value]) =>
                key === 'protocol'
                    ? value !== 'ALL'
                    : value.trim() !== ''
        ).length

    // ==============================================
    // FILTER ACTIONS
    // ==============================================

    function updateFilter(
        key: keyof PacketFiltersState,
        value: string
    ) {

        onFiltersChange({
            ...filters,
            [key]: value,
        })
    }

    function clearFilters() {

        onFiltersChange(
            createDefaultPacketFilters()
        )
    }

    function getEndpointLabel(
        ipAddress: string
    ): string {

        const hostname =
            resolveEndpointHostname(
                ipAddress,
                assets
            )

        return hostname === ipAddress
            ? ipAddress
            : `${hostname} (${ipAddress})`
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <ListFilter
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Packet Filters
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Filter captured network traffic
                        </p>

                    </div>

                </div>

                <button
                    type="button"
                    disabled={!hasActiveFilters}
                    onClick={clearFilters}
                    className="flex items-center gap-2 rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-300 transition-colors hover:bg-slate-700 disabled:cursor-not-allowed disabled:opacity-40"
                >

                    <RotateCcw size={14} />

                    Clear Filters

                </button>

            </div>

            {/* ================================== */}
            {/* SEARCH                             */}
            {/* ================================== */}

            <div className="relative mt-5">

                <Search
                    size={17}
                    className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-slate-500"
                />

                <input
                    type="search"
                    aria-label="Search packets"
                    value={filters.search}
                    onChange={event =>
                        updateFilter(
                            'search',
                            event.target.value
                        )
                    }
                    placeholder="Search packet ID, hostname, IP, info..."
                    className={`${inputClassName} pl-10`}
                />

            </div>

            {/* ================================== */}
            {/* PRIMARY FILTERS                    */}
            {/* ================================== */}

            <div className="mt-4 grid gap-4 sm:grid-cols-2">

                {/* Protocol */}

                <label>

                    <span className={labelClassName}>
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
                        className={inputClassName}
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

                {/* Connection ID */}

                <label>

                    <span className={labelClassName}>
                        Connection ID
                    </span>

                    <select
                        value={filters.connectionId}
                        onChange={event =>
                            updateFilter(
                                'connectionId',
                                event.target.value
                            )
                        }
                        className={inputClassName}
                    >

                        <option value="">
                            All Connections
                        </option>

                        {connectionIds.map(connectionId => (
                            <option
                                key={connectionId}
                                value={connectionId}
                            >
                                {connectionId}
                            </option>
                        ))}

                    </select>

                </label>

            </div>

            {/* ================================== */}
            {/* ADVANCED FILTER TOGGLE             */}
            {/* ================================== */}

            <div className="mt-5 border-t border-slate-800 pt-4">

                <button
                    type="button"
                    aria-expanded={advancedOpen}
                    onClick={() =>
                        setAdvancedOpen(previous => !previous)
                    }
                    className="flex w-full items-center justify-between gap-3 text-sm font-medium text-slate-300 transition-colors hover:text-slate-100"
                >

                    <span className="flex items-center gap-2">

                        <Settings2
                            size={17}
                            className="text-slate-400"
                        />

                        Advanced Filters

                    </span>

                    {advancedOpen ? (

                        <ChevronUp size={17} />

                    ) : (

                        <ChevronDown size={17} />

                    )}

                </button>

            </div>

            {/* ================================== */}
            {/* ADVANCED FILTERS                   */}
            {/* ================================== */}

            {advancedOpen && (

                <div className="mt-4 space-y-4">

                    {/* Endpoint IP */}

                    <label className="block">

                        <span className={labelClassName}>
                            Endpoint IP (Source or Destination)
                        </span>

                        <select
                            value={filters.endpointIp}
                            onChange={event =>
                                updateFilter(
                                    'endpointIp',
                                    event.target.value
                                )
                            }
                            className={inputClassName}
                        >

                            <option value="">
                                All Endpoints
                            </option>

                            {endpointIps.map(ipAddress => (
                                <option
                                    key={ipAddress}
                                    value={ipAddress}
                                >
                                    {getEndpointLabel(ipAddress)}
                                </option>
                            ))}

                        </select>

                    </label>

                    {/* Source / Destination IP */}

                    <div className="grid gap-4 sm:grid-cols-2">

                        <label>

                            <span className={labelClassName}>
                                Source IP
                            </span>

                            <select
                                value={filters.sourceIp}
                                onChange={event =>
                                    updateFilter(
                                        'sourceIp',
                                        event.target.value
                                    )
                                }
                                className={inputClassName}
                            >

                                <option value="">
                                    All Source IPs
                                </option>

                                {endpointIps.map(ipAddress => (
                                    <option
                                        key={ipAddress}
                                        value={ipAddress}
                                    >
                                        {getEndpointLabel(ipAddress)}
                                    </option>
                                ))}

                            </select>

                        </label>

                        <label>

                            <span className={labelClassName}>
                                Destination IP
                            </span>

                            <select
                                value={filters.destinationIp}
                                onChange={event =>
                                    updateFilter(
                                        'destinationIp',
                                        event.target.value
                                    )
                                }
                                className={inputClassName}
                            >

                                <option value="">
                                    All Destination IPs
                                </option>

                                {endpointIps.map(ipAddress => (
                                    <option
                                        key={ipAddress}
                                        value={ipAddress}
                                    >
                                        {getEndpointLabel(ipAddress)}
                                    </option>
                                ))}

                            </select>

                        </label>

                    </div>

                    {/* Source / Destination Port */}

                    <div className="grid gap-4 sm:grid-cols-2">

                        <label>

                            <span className={labelClassName}>
                                Source Port
                            </span>

                            <input
                                type="text"
                                inputMode="numeric"
                                value={filters.sourcePort}
                                onChange={event =>
                                    updateFilter(
                                        'sourcePort',
                                        event.target.value
                                    )
                                }
                                placeholder="0–65535"
                                className={inputClassName}
                            />

                        </label>

                        <label>

                            <span className={labelClassName}>
                                Destination Port
                            </span>

                            <input
                                type="text"
                                inputMode="numeric"
                                value={filters.destinationPort}
                                onChange={event =>
                                    updateFilter(
                                        'destinationPort',
                                        event.target.value
                                    )
                                }
                                placeholder="0–65535"
                                className={inputClassName}
                            />

                        </label>

                    </div>

                    {/* UTC Time Range */}

                    <div className="grid gap-4 sm:grid-cols-2">

                        <label>

                            <span className={labelClassName}>
                                Start Time (UTC)
                            </span>

                            <input
                                type="datetime-local"
                                step={0.001}
                                value={filters.startTime}
                                onChange={event =>
                                    updateFilter(
                                        'startTime',
                                        event.target.value
                                    )
                                }
                                className={`${inputClassName} [color-scheme:dark]`}
                            />

                        </label>

                        <label>

                            <span className={labelClassName}>
                                End Time (UTC)
                            </span>

                            <input
                                type="datetime-local"
                                step={0.001}
                                value={filters.endTime}
                                onChange={event =>
                                    updateFilter(
                                        'endTime',
                                        event.target.value
                                    )
                                }
                                className={`${inputClassName} [color-scheme:dark]`}
                            />

                        </label>

                    </div>

                    <div className="flex items-start gap-2 text-xs leading-relaxed text-slate-500">

                        <Clock
                            size={14}
                            className="mt-0.5 shrink-0"
                        />

                        <p>
                            All date and time values are interpreted
                            as UTC. Filter conditions are combined
                            using AND.
                        </p>

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* VALIDATION ERROR                   */}
            {/* ================================== */}

            {validationError && (

                <div
                    role="alert"
                    className="mt-4 flex items-start gap-2 rounded-lg border border-red-500/20 bg-red-500/10 p-3"
                >

                    <AlertCircle
                        size={17}
                        className="mt-0.5 shrink-0 text-red-400"
                    />

                    <p className="text-xs leading-relaxed text-red-300">
                        {validationError}
                    </p>

                </div>

            )}

            {/* ================================== */}
            {/* FILTER SUMMARY                     */}
            {/* ================================== */}

            <div
                aria-live="polite"
                className="mt-5 flex flex-wrap items-center justify-between gap-3 border-t border-slate-800 pt-4"
            >

                <p className="text-xs text-slate-400">

                    Showing{' '}

                    <span className="font-semibold text-sky-400">
                        {filteredCount}
                    </span>

                    {' '}of{' '}

                    <span className="font-semibold text-slate-200">
                        {packets.length}
                    </span>

                    {' '}packets

                </p>

                {hasActiveFilters ? (

                    <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs font-medium text-sky-400">

                        {activeFilterCount}{' '}

                        {activeFilterCount === 1
                            ? 'active filter'
                            : 'active filters'}

                    </span>

                ) : (

                    <span className="text-xs text-slate-500">
                        No active filters
                    </span>

                )}

            </div>

        </section>
    )
}

export default PacketFilters