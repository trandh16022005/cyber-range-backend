
import { useMemo } from 'react'

import {
    Monitor,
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
    AssetFiltersState,
} from '../netwatch.types'

import {
    createDefaultAssetFilters,
    hasActiveAssetFilters,
    getAssetDeviceTypes,
    formatDeviceType,
    resolveNetworkZoneName,
    filterNetworkAssets,
    getAssetPackets,
    getAssetConnections,
} from '../netwatch.utils'

import AssetDetails from './AssetDetails'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface AssetInventoryProps {
    challenge: NetWatchResponse

    filters: AssetFiltersState

    activeAssetId: string | null

    selectedAssetId: string | null

    evidenceLocked: boolean

    onFiltersChange: (
        filters: AssetFiltersState
    ) => void

    onInspectAsset: (
        assetId: string
    ) => void

    onSelectAsset: (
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
    'rounded-xl border border-slate-700 bg-slate-900 p-5'

const filterControlClassName =
    'w-full min-w-0 rounded-lg border border-slate-700 ' +
    'bg-slate-950 px-3 py-2.5 text-sm text-slate-200 ' +
    'outline-none transition-colors focus:border-sky-500 ' +
    'focus:ring-1 focus:ring-sky-500'

const clearButtonClassName =
    'flex items-center gap-2 rounded-lg border ' +
    'border-slate-700 bg-slate-800 px-3 py-2 ' +
    'text-xs font-medium text-slate-300 transition-colors ' +
    'hover:bg-slate-700 focus-visible:outline-none ' +
    'focus-visible:ring-2 focus-visible:ring-sky-500 ' +
    'disabled:cursor-not-allowed disabled:opacity-40'

// ==================================================
// ASSET TABLE COLUMNS
// ==================================================

const assetTableColumns = [
    'Asset ID',
    'Hostname',
    'IP Address',
    'MAC Address',
    'Device Type',
    'Operating System',
    'Network Zone',
    'Department',
    'Status',
]

// ==================================================
// ASSET STATUS STYLE
// ==================================================

function getAssetStatusStyle(
    status: string
): string {

    switch (status) {

        case 'ONLINE':
            return 'border-emerald-500/20 bg-emerald-500/10 text-emerald-400'

        case 'OFFLINE':
            return 'border-red-500/20 bg-red-500/10 text-red-400'

        case 'MAINTENANCE':
            return 'border-amber-500/20 bg-amber-500/10 text-amber-400'

        default:
            return 'border-slate-600 bg-slate-800 text-slate-400'
    }
}

// ==================================================
// DEVICE TYPE STYLE
// ==================================================

function getDeviceTypeStyle(
    deviceType: string
): string {

    switch (deviceType) {

        case 'FIREWALL':
            return 'border-amber-500/20 bg-amber-500/10 text-amber-400'

        case 'SERVER':
            return 'border-teal-500/20 bg-teal-500/10 text-teal-400'

        case 'MONITORING_SERVER':
        case 'ADMIN_WORKSTATION':
            return 'border-violet-500/20 bg-violet-500/10 text-violet-400'

        case 'WORKSTATION':
        case 'CORE_SWITCH':
            return 'border-sky-500/20 bg-sky-500/10 text-sky-400'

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
// ASSET INVENTORY COMPONENT
// ==================================================

function AssetInventory({
                            challenge,
                            filters,
                            activeAssetId,
                            selectedAssetId,
                            evidenceLocked,
                            onFiltersChange,
                            onInspectAsset,
                            onSelectAsset,
                            onViewPackets,
                            onViewConnections,
                            onInspectConnection,
                        }: AssetInventoryProps) {

    // ==============================================
    // DATASET
    // ==============================================

    const assets = challenge.assets

    const zones = challenge.networkZones

    const packets = challenge.packets

    const connections = challenge.connections

    // ==============================================
    // DEVICE TYPE OPTIONS
    // ==============================================

    const deviceTypes = useMemo(
        () => getAssetDeviceTypes(assets),
        [assets]
    )

    // ==============================================
    // FILTERED ASSETS
    // ==============================================

    const filteredAssets = useMemo(
        () => filterNetworkAssets(
            assets,
            zones,
            filters
        ).sort(
            (first, second) =>
                first.id.localeCompare(
                    second.id,
                    undefined,
                    { numeric: true }
                )
        ),
        [assets, zones, filters]
    )

    // ==============================================
    // ACTIVE ASSET RESOLUTION
    // ==============================================

    const activeAsset = useMemo(
        () => filteredAssets.find(
            asset => asset.id === activeAssetId
        ) ?? filteredAssets[0] ?? null,
        [filteredAssets, activeAssetId]
    )

    const effectiveActiveAssetId =
        activeAsset?.id ?? null

    // ==============================================
    // SELECTED EVIDENCE
    // ==============================================

    const selectedAsset = useMemo(
        () => assets.find(
            asset => asset.id === selectedAssetId
        ) ?? null,
        [assets, selectedAssetId]
    )

    const selectedEvidenceHidden =
        selectedAsset !== null &&
        !filteredAssets.some(
            asset => asset.id === selectedAsset.id
        )

    // ==============================================
    // SUMMARY STATISTICS
    // ==============================================

    const onlineAssetCount = useMemo(
        () => assets.filter(
            asset => asset.status === 'ONLINE'
        ).length,
        [assets]
    )

    // ==============================================
    // ACTIVE FILTER DETECTION
    // ==============================================

    const hasActiveFilters =
        hasActiveAssetFilters(filters)

    // ==============================================
    // UPDATE FILTER
    // ==============================================

    function updateFilter<
        K extends keyof AssetFiltersState
    >(
        key: K,
        value: AssetFiltersState[K]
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
            createDefaultAssetFilters()
        )
    }

    // ==============================================
    // INSPECT ASSET
    // ==============================================

    function handleInspectAsset(
        assetId: string
    ) {

        const exists = filteredAssets.some(
            asset => asset.id === assetId
        )

        if (!exists) {
            return
        }

        onInspectAsset(assetId)
    }

    // ==============================================
    // SELECT ASSET EVIDENCE
    // ==============================================

    function handleSelectAsset(
        assetId: string
    ) {

        if (evidenceLocked) {
            return
        }

        if (assetId === selectedAssetId) {
            return
        }

        if (
            assetId !==
            effectiveActiveAssetId
        ) {
            return
        }

        onSelectAsset(assetId)
    }

    // ==============================================
    // VIEW RELATED PACKETS
    // ==============================================

    function handleViewPackets(
        ipAddress: string
    ) {

        if (
            !activeAsset ||
            activeAsset.ipAddress !== ipAddress
        ) {
            return
        }

        const relatedPackets =
            getAssetPackets(
                activeAsset,
                packets
            )

        if (relatedPackets.length === 0) {
            return
        }

        onViewPackets(ipAddress)
    }

    // ==============================================
    // VIEW RELATED CONNECTIONS
    // ==============================================

    function handleViewConnections(
        ipAddress: string
    ) {

        if (
            !activeAsset ||
            activeAsset.ipAddress !== ipAddress
        ) {
            return
        }

        const relatedConnections =
            getAssetConnections(
                activeAsset,
                connections
            )

        if (relatedConnections.length === 0) {
            return
        }

        onViewConnections(ipAddress)
    }

    // ==============================================
    // INSPECT RELATED CONNECTION
    // ==============================================

    function handleInspectConnection(
        ipAddress: string,
        connectionId: string
    ) {

        if (
            !activeAsset ||
            activeAsset.ipAddress !== ipAddress
        ) {
            return
        }

        const relatedConnections =
            getAssetConnections(
                activeAsset,
                connections
            )

        const exists =
            relatedConnections.some(
                connection =>
                    connection.id === connectionId
            )

        if (!exists) {
            return
        }

        onInspectConnection(
            ipAddress,
            connectionId
        )
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5 text-slate-100">

            {/* ================================== */}
            {/* MODULE HEADER                      */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex min-w-0 items-start gap-3">

                        <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                            <Monitor
                                size={25}
                                className="text-sky-400"
                            />

                        </div>

                        <div className="min-w-0">

                            <h2 className="text-lg font-semibold text-slate-100">
                                Asset Inventory
                            </h2>

                            <p className="mt-1 text-sm leading-relaxed text-slate-400">

                                Explore network devices,
                                inspect inventory information
                                and correlate assets with
                                captured network traffic.

                            </p>

                        </div>

                    </div>

                    {challenge.capture.simulated && (

                        <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs font-medium text-sky-400">

                            Simulated Inventory

                        </span>

                    )}

                </div>

                {/* ============================== */}
                {/* SUMMARY STATISTICS             */}
                {/* ============================== */}

                <div className="mt-5 grid grid-cols-2 gap-3 xl:grid-cols-4">

                    <SummaryCard
                        label="Total Assets"
                        value={assets.length}
                    />

                    <SummaryCard
                        label="Matching Assets"
                        value={filteredAssets.length}
                        highlighted
                    />

                    <SummaryCard
                        label="Online Assets (Recorded)"
                        value={onlineAssetCount}
                    />

                    <SummaryCard
                        label="Device Types"
                        value={deviceTypes.length}
                    />

                </div>

                {/* ============================== */}
                {/* ACTIVE ASSET AND EVIDENCE      */}
                {/* ============================== */}

                <div className="mt-3 grid grid-cols-2 gap-3">

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <Activity
                                size={15}
                                className="shrink-0 text-sky-400"
                            />

                            <p className="text-xs text-slate-500">
                                Active Asset
                            </p>

                        </div>

                        <p className="mt-2 break-all font-mono text-sm font-semibold text-sky-400">

                            {effectiveActiveAssetId ?? 'None'}

                        </p>

                        {activeAsset && (

                            <p className="mt-1 break-words text-xs text-slate-400">

                                {activeAsset.hostname}

                            </p>

                        )}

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
                                        selectedAsset
                                            ? 'shrink-0 text-emerald-400'
                                            : 'shrink-0 text-slate-500'
                                    }
                                />

                            )}

                            <p className="text-xs text-slate-500">
                                Asset Evidence
                            </p>

                        </div>

                        <p className={`
                            mt-2 break-all font-mono
                            text-sm font-semibold
                            ${
                            selectedAsset
                                ? 'text-emerald-400'
                                : 'text-slate-500'
                        }
                        `}>

                            {selectedAsset?.id ?? 'Not selected'}

                        </p>

                        {selectedAsset && (

                            <p className="mt-1 break-words text-xs text-slate-400">

                                {selectedAsset.hostname}

                            </p>

                        )}

                    </div>

                </div>

                {/* ============================== */}
                {/* DATASET NOTICE                 */}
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

                            Asset information and device
                            status are recorded inventory
                            data, not live network discovery
                            or availability monitoring.

                        </p>

                    </div>

                </div>

            </section>

            {/* ================================== */}
            {/* ASSET FILTERS                      */}
            {/* ================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <ListFilter
                            size={20}
                            className="text-sky-400"
                        />

                        <h3 className="font-semibold">
                            Asset Filters
                        </h3>

                    </div>

                    <button
                        type="button"
                        disabled={!hasActiveFilters}
                        onClick={handleClearFilters}
                        className={clearButtonClassName}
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

                        Search Assets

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
                            placeholder="Search asset ID, hostname, IP, MAC, OS, services..."
                            className={`${filterControlClassName} pl-10`}
                        />

                    </div>

                </label>

                {/* ============================== */}
                {/* FILTER OPTIONS                 */}
                {/* ============================== */}

                <div className="mt-4 grid gap-3 sm:grid-cols-2">

                    {/* NETWORK ZONE */}

                    <label className="min-w-0">

                        <span className="mb-2 block text-xs font-medium text-slate-400">

                            Network Zone

                        </span>

                        <select
                            value={filters.networkZone}
                            onChange={event =>
                                updateFilter(
                                    'networkZone',
                                    event.target.value
                                )
                            }
                            className={filterControlClassName}
                        >

                            <option value="ALL">
                                All Network Zones
                            </option>

                            {zones.map(zone => (

                                <option
                                    key={zone.id}
                                    value={zone.id}
                                >

                                    {zone.name} ({zone.subnet})

                                </option>

                            ))}

                        </select>

                    </label>

                    {/* DEVICE TYPE */}

                    <label className="min-w-0">

                        <span className="mb-2 block text-xs font-medium text-slate-400">

                            Device Type

                        </span>

                        <select
                            value={filters.deviceType}
                            onChange={event =>
                                updateFilter(
                                    'deviceType',
                                    event.target.value
                                )
                            }
                            className={filterControlClassName}
                        >

                            <option value="ALL">
                                All Device Types
                            </option>

                            {deviceTypes.map(deviceType => (

                                <option
                                    key={deviceType}
                                    value={deviceType}
                                >

                                    {formatDeviceType(
                                        deviceType
                                    )}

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

                            {filteredAssets.length}

                        </span>

                        {' '}of {assets.length} assets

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

                            Selected evidence is outside
                            the current filter results

                        </p>

                        <p className="mt-1 break-words text-xs leading-relaxed text-slate-400">

                            Asset{' '}

                            <span className="font-mono font-medium text-emerald-400">

                                {selectedAsset?.id}

                            </span>

                            {' '}remains selected as investigation
                            evidence. Changing asset filters
                            does not remove your selected evidence.

                        </p>

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* ASSET INVENTORY TABLE              */}
            {/* ================================== */}

            <section className="min-w-0 overflow-hidden rounded-xl border border-slate-700 bg-slate-900">

                <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-700 p-5">

                    <div className="flex items-center gap-2">

                        <List
                            size={20}
                            className="text-sky-400"
                        />

                        <h3 className="font-semibold">
                            Asset List
                        </h3>

                    </div>

                    <span className="text-xs text-slate-500">

                        {filteredAssets.length} records

                    </span>

                </div>

                {/* ============================== */}
                {/* EMPTY STATE                    */}
                {/* ============================== */}

                {filteredAssets.length === 0 ? (

                    <div className="flex min-h-64 flex-col items-center justify-center px-5 py-10 text-center">

                        <div className="rounded-full bg-slate-800 p-4">

                            <SearchX
                                size={32}
                                className="text-slate-500"
                            />

                        </div>

                        <h4 className="mt-4 text-sm font-semibold text-slate-200">

                            No matching assets

                        </h4>

                        <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">

                            No asset records match the
                            current filter conditions.

                        </p>

                        {hasActiveFilters && (

                            <button
                                type="button"
                                onClick={handleClearFilters}
                                className={`mt-4 ${clearButtonClassName}`}
                            >

                                <RotateCcw size={14}/>

                                Clear Filters

                            </button>

                        )}

                    </div>

                ) : (

                    /* ========================== */
                    /* ASSET TABLE                */
                    /* ========================== */

                    <div
                        tabIndex={0}
                        aria-label="Scrollable network asset inventory"
                        className="max-h-[480px] overflow-auto outline-none focus-visible:ring-1 focus-visible:ring-inset focus-visible:ring-sky-500"
                    >

                        <table className="w-full min-w-[1350px] border-collapse text-left text-xs">

                            <thead className="sticky top-0 z-10 bg-slate-800 text-slate-400">

                            <tr>

                                {assetTableColumns.map(
                                    column => (

                                        <th
                                            key={column}
                                            scope="col"
                                            className="whitespace-nowrap border-b border-slate-700 px-3 py-3 font-medium"
                                        >

                                            {column}

                                        </th>

                                    )
                                )}

                            </tr>

                            </thead>

                            <tbody>

                            {filteredAssets.map(asset => {

                                const isActive =
                                    asset.id ===
                                    effectiveActiveAssetId

                                const isSelected =
                                    asset.id ===
                                    selectedAssetId

                                const zoneName =
                                    resolveNetworkZoneName(
                                        asset.networkZone,
                                        zones
                                    )

                                return (
                                    <tr
                                        key={asset.id}
                                        onClick={() =>
                                            handleInspectAsset(
                                                asset.id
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

                                        {/* ASSET ID */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                            <div className="flex items-center gap-2">

                                                <button
                                                    type="button"
                                                    aria-pressed={isActive}
                                                    aria-label={`Inspect asset ${asset.id}, ${asset.hostname}`}
                                                    onClick={event => {

                                                        event.stopPropagation()

                                                        handleInspectAsset(
                                                            asset.id
                                                        )
                                                    }}
                                                    className="rounded font-mono font-medium text-sky-400 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
                                                >

                                                    {asset.id}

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

                                        {/* HOSTNAME */}

                                        <td className="whitespace-nowrap px-3 py-3 font-medium text-slate-200">

                                            {asset.hostname}

                                        </td>

                                        {/* IP ADDRESS */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-300">

                                            {asset.ipAddress}

                                        </td>

                                        {/* MAC ADDRESS */}

                                        <td className="whitespace-nowrap px-3 py-3 font-mono text-slate-400">

                                            {asset.macAddress}

                                        </td>

                                        {/* DEVICE TYPE */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                                <span className={`
                                                    inline-block
                                                    rounded-md border
                                                    px-2 py-1
                                                    font-medium
                                                    ${getDeviceTypeStyle(
                                                    asset.deviceType
                                                )}
                                                `}>

                                                    {formatDeviceType(
                                                        asset.deviceType
                                                    )}

                                                </span>

                                        </td>

                                        {/* OPERATING SYSTEM */}

                                        <td className="whitespace-nowrap px-3 py-3 text-slate-300">

                                            {asset.operatingSystem}

                                        </td>

                                        {/* NETWORK ZONE */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                            <p className="font-medium text-slate-300">

                                                {zoneName}

                                            </p>

                                            <p className="mt-1 font-mono text-[10px] text-slate-500">

                                                {asset.networkZone}

                                            </p>

                                        </td>

                                        {/* DEPARTMENT */}

                                        <td className="whitespace-nowrap px-3 py-3 text-slate-300">

                                            {asset.department}

                                        </td>

                                        {/* STATUS */}

                                        <td className="whitespace-nowrap px-3 py-3">

                                                <span
                                                    title="Recorded inventory status"
                                                    className={`
                                                        inline-block
                                                        rounded-md border
                                                        px-2 py-1
                                                        font-medium
                                                        ${getAssetStatusStyle(
                                                        asset.status
                                                    )}
                                                    `}
                                                >

                                                    {asset.status}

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

                        Select an asset to inspect
                        its details.

                    </p>

                    <div className="flex flex-wrap items-center gap-4">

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
            {/* ASSET DETAILS                      */}
            {/* ================================== */}

            <AssetDetails
                asset={activeAsset}
                assets={assets}
                zones={zones}
                packets={packets}
                connections={connections}
                selectedAssetId={selectedAssetId}
                evidenceLocked={evidenceLocked}
                onSelectEvidence={handleSelectAsset}
                onViewPackets={handleViewPackets}
                onViewConnections={handleViewConnections}
                onInspectConnection={handleInspectConnection}
            />

        </div>
    )
}

export default AssetInventory
