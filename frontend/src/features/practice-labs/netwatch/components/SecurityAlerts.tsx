
import { useMemo, type ReactNode } from 'react'

import {
    BellRing,
    ShieldAlert,
    ShieldCheck,
    AlertTriangle,
    Info,
    Search,
    SearchX,
    ListFilter,
    RotateCcw,
    MousePointer2,
    CheckCircle2,
    PlusCircle,
    Lock,
    Monitor,
    Network,
    Layers,
    ArrowRight,
} from 'lucide-react'

import type {
    NetWatchResponse,
    AlertFiltersState,
} from '../netwatch.types'

import {
    buildSecurityAlertStatistics,
    createDefaultAlertFilters,
    hasActiveAlertFilters,
    getAlertSeverities,
    filterSecurityAlerts,
    getAlertAssets,
    getAlertConnections,
    getAlertPackets,
    getAlertPolicies,
    formatUtcTimestamp,
    resolveEndpointHostname,
    formatDeviceType,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface SecurityAlertsProps {
    challenge: NetWatchResponse

    filters: AlertFiltersState

    activeAlertId: string | null

    selectedAlertId: string | null

    evidenceLocked: boolean

    onFiltersChange: (
        filters: AlertFiltersState
    ) => void

    onInspectAlert: (
        alertId: string
    ) => void

    onSelectAlert: (
        alertId: string
    ) => void

    onInspectAsset: (
        assetId: string
    ) => void

    onInspectConnection: (
        connectionId: string
    ) => void

    onInspectPacket: (
        packetId: string
    ) => void

    onInspectPolicy: (
        policyId: string
    ) => void
}

// ==================================================
// SHARED STYLES
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5'

const inputClassName =
    'w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2.5 text-sm text-slate-200 outline-none transition placeholder:text-slate-500 focus:border-sky-500 focus:ring-1 focus:ring-sky-500'

const tableHeaderClassName =
    'whitespace-nowrap px-4 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-400'

const tableCellClassName =
    'px-4 py-3 text-sm text-slate-300'

// ==================================================
// SEVERITY STYLE
// ==================================================

function getSeverityClassName(
    severity: string
): string {
    switch (severity) {
        case 'CRITICAL':
            return 'border-rose-500/30 bg-rose-500/10 text-rose-400'

        case 'HIGH':
            return 'border-red-500/30 bg-red-500/10 text-red-400'

        case 'MEDIUM':
            return 'border-amber-500/30 bg-amber-500/10 text-amber-400'

        case 'LOW':
            return 'border-sky-500/30 bg-sky-500/10 text-sky-400'

        default:
            return 'border-slate-600 bg-slate-800 text-slate-300'
    }
}

// ==================================================
// SEVERITY BADGE
// ==================================================

function SeverityBadge({
                           severity,
                       }: {
    severity: string
}) {
    return (
        <span
            className={`inline-flex rounded-full border px-2.5 py-1 text-xs font-semibold ${getSeverityClassName(severity)}`}
        >
            {severity}
        </span>
    )
}

// ==================================================
// RELATED RECORD SECTION
// ==================================================

interface RelatedRecordsSectionProps {
    title: string
    icon: ReactNode
    count: number
    referenceCount: number
    emptyMessage: string
    children: ReactNode
}

function RelatedRecordsSection({
                                   title,
                                   icon,
                                   count,
                                   referenceCount,
                                   emptyMessage,
                                   children,
                               }: RelatedRecordsSectionProps) {
    return (
        <div className="min-w-0 rounded-xl border border-slate-700 bg-slate-950/40 p-4">

            <div className="flex flex-wrap items-center gap-2">

                {icon}

                <h4 className="text-sm font-semibold text-slate-200">
                    {title}
                </h4>

                <span className="rounded-full bg-slate-800 px-2 py-0.5 text-xs tabular-nums text-slate-400">
                    {count}
                </span>

            </div>

            {count === 0 ? (

                <div className="mt-3 rounded-lg border border-dashed border-slate-700 p-4 text-xs leading-relaxed text-slate-500">
                    {emptyMessage}
                </div>

            ) : (

                <div className="mt-3 max-h-80 space-y-2 overflow-y-auto pr-1">
                    {children}
                </div>

            )}

            {count !== referenceCount && (

                <div className="mt-3 flex items-start gap-2 rounded-lg border border-amber-500/20 bg-amber-500/5 p-3">

                    <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-400" />

                    <p className="text-xs leading-relaxed text-amber-300">
                        Resolved {count} of {referenceCount} references.
                        Some references may be missing or duplicated.
                    </p>

                </div>

            )}

        </div>
    )
}

// ==================================================
// RELATED RECORD BUTTON
// ==================================================

interface RelatedRecordButtonProps {
    recordId: string
    title: string
    icon: ReactNode
    children: ReactNode
    onClick: () => void
}

function RelatedRecordButton({
                                 recordId,
                                 title,
                                 icon,
                                 children,
                                 onClick,
                             }: RelatedRecordButtonProps) {
    return (
        <button
            type="button"
            onClick={onClick}
            className="group w-full rounded-lg border border-slate-700 bg-slate-900/70 p-3 text-left transition hover:border-sky-500/50 hover:bg-sky-500/5 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
        >

            <div className="flex items-start gap-3">

                <div className="mt-0.5 shrink-0">
                    {icon}
                </div>

                <div className="min-w-0 flex-1">

                    <div className="font-mono text-xs font-semibold text-sky-400">
                        {recordId}
                    </div>

                    <div className="mt-1 break-words text-sm font-medium text-slate-200">
                        {title}
                    </div>

                    <div className="mt-2 space-y-1">
                        {children}
                    </div>

                </div>

                <ArrowRight className="mt-1 h-4 w-4 shrink-0 text-slate-500 transition group-hover:text-sky-400" />

            </div>

        </button>
    )
}

// ==================================================
// SECURITY ALERTS COMPONENT
// ==================================================

function SecurityAlerts({
                            challenge,
                            filters,
                            activeAlertId,
                            selectedAlertId,
                            evidenceLocked,
                            onFiltersChange,
                            onInspectAlert,
                            onSelectAlert,
                            onInspectAsset,
                            onInspectConnection,
                            onInspectPacket,
                            onInspectPolicy,
                        }: SecurityAlertsProps) {

    // ==============================================
    // ALERT STATISTICS
    // ==============================================

    const statistics = useMemo(
        () => buildSecurityAlertStatistics(
            challenge.securityAlerts
        ),
        [challenge.securityAlerts]
    )

    // ==============================================
    // SEVERITY OPTIONS
    // ==============================================

    const alertSeverities = useMemo(
        () => getAlertSeverities(
            challenge.securityAlerts
        ),
        [challenge.securityAlerts]
    )

    // ==============================================
    // POLICY OPTIONS
    // ==============================================

    const policyOptions = useMemo(
        () => [...challenge.networkPolicies].sort(
            (first, second) =>
                first.id.localeCompare(
                    second.id,
                    undefined,
                    { numeric: true }
                )
        ),
        [challenge.networkPolicies]
    )

    // ==============================================
    // FILTERED ALERTS
    // ==============================================

    const filteredAlerts = useMemo(
        () => filterSecurityAlerts(
            challenge.securityAlerts,
            filters
        ).sort(
            (first, second) =>
                first.id.localeCompare(
                    second.id,
                    undefined,
                    { numeric: true }
                )
        ),
        [challenge.securityAlerts, filters]
    )

    // ==============================================
    // ACTIVE ALERT
    // ==============================================

    const activeAlert = useMemo(
        () => filteredAlerts.find(
            alert => alert.id === activeAlertId
        ) ?? filteredAlerts[0] ?? null,
        [filteredAlerts, activeAlertId]
    )

    // ==============================================
    // SELECTED EVIDENCE
    // ==============================================

    const selectedAlert = useMemo(
        () => challenge.securityAlerts.find(
            alert => alert.id === selectedAlertId
        ) ?? null,
        [challenge.securityAlerts, selectedAlertId]
    )

    const selectedEvidenceHidden =
        selectedAlert !== null &&
        !filteredAlerts.some(
            alert => alert.id === selectedAlert.id
        )

    // ==============================================
    // RELATED ASSETS
    // ==============================================

    const relatedAssets = useMemo(
        () => activeAlert
            ? getAlertAssets(
                activeAlert,
                challenge.assets
            )
            : [],
        [activeAlert, challenge.assets]
    )

    // ==============================================
    // RELATED CONNECTIONS
    // ==============================================

    const relatedConnections = useMemo(
        () => activeAlert
            ? getAlertConnections(
                activeAlert,
                challenge.connections
            )
            : [],
        [activeAlert, challenge.connections]
    )

    // ==============================================
    // RELATED PACKETS
    // ==============================================

    const relatedPackets = useMemo(
        () => activeAlert
            ? getAlertPackets(
                activeAlert,
                challenge.packets
            )
            : [],
        [activeAlert, challenge.packets]
    )

    // ==============================================
    // RELATED POLICIES
    // ==============================================

    const relatedPolicies = useMemo(
        () => activeAlert
            ? getAlertPolicies(
                activeAlert,
                challenge.networkPolicies
            )
            : [],
        [activeAlert, challenge.networkPolicies]
    )

    // ==============================================
    // FILTER AND EVIDENCE STATE
    // ==============================================

    const filtersActive =
        hasActiveAlertFilters(filters)

    const activeAlertSelected =
        activeAlert !== null &&
        activeAlert.id === selectedAlertId

    const canSelectEvidence =
        activeAlert !== null &&
        !activeAlertSelected &&
        !evidenceLocked

    // ==============================================
    // FILTER HANDLERS
    // ==============================================

    function handleSearchChange(
        search: string
    ) {
        onFiltersChange({
            ...filters,
            search,
        })
    }

    function handleSeverityChange(
        severity: string
    ) {
        onFiltersChange({
            ...filters,
            severity,
        })
    }

    function handlePolicyChange(
        relatedPolicyId: string
    ) {
        onFiltersChange({
            ...filters,
            relatedPolicyId,
        })
    }

    function handleClearFilters() {
        onFiltersChange(
            createDefaultAlertFilters()
        )
    }

    // ==============================================
    // INSPECT ALERT
    // ==============================================

    function handleInspectAlert(
        alertId: string
    ) {
        if (!filteredAlerts.some(
            alert => alert.id === alertId
        )) {
            return
        }

        onInspectAlert(alertId)
    }

    // ==============================================
    // SELECT ALERT EVIDENCE
    // ==============================================

    function handleSelectEvidence() {
        if (!activeAlert || !canSelectEvidence) {
            return
        }

        onSelectAlert(activeAlert.id)
    }

    // ==============================================
    // RELATED RECORD NAVIGATION
    // ==============================================

    function handleInspectAsset(
        assetId: string
    ) {
        if (relatedAssets.some(
            asset => asset.id === assetId
        )) {
            onInspectAsset(assetId)
        }
    }

    function handleInspectConnection(
        connectionId: string
    ) {
        if (relatedConnections.some(
            connection => connection.id === connectionId
        )) {
            onInspectConnection(connectionId)
        }
    }

    function handleInspectPacket(
        packetId: string
    ) {
        if (relatedPackets.some(
            packet => packet.id === packetId
        )) {
            onInspectPacket(packetId)
        }
    }

    function handleInspectPolicy(
        policyId: string
    ) {
        if (relatedPolicies.some(
            policy => policy.id === policyId
        )) {
            onInspectPolicy(policyId)
        }
    }

    // ==============================================
    // SUMMARY CARDS
    // ==============================================

    const summaryCards = [
        {
            label: 'Total Alerts',
            value: statistics.totalAlerts,
            icon: BellRing,
            iconClassName: 'text-sky-400',
            backgroundClassName: 'bg-sky-500/10',
            valueClassName: 'text-slate-100',
        },
        {
            label: 'High Severity',
            value: statistics.highAlerts,
            icon: ShieldAlert,
            iconClassName: 'text-red-400',
            backgroundClassName: 'bg-red-500/10',
            valueClassName: 'text-red-400',
        },
        {
            label: 'Medium Severity',
            value: statistics.mediumAlerts,
            icon: AlertTriangle,
            iconClassName: 'text-amber-400',
            backgroundClassName: 'bg-amber-500/10',
            valueClassName: 'text-amber-400',
        },
        {
            label: 'Low Severity',
            value: statistics.lowAlerts,
            icon: Info,
            iconClassName: 'text-sky-400',
            backgroundClassName: 'bg-sky-500/10',
            valueClassName: 'text-sky-400',
        },
    ]

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5">

            {/* ======================================
                SECURITY ALERTS HEADER
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-start gap-3">

                    <div className="rounded-xl border border-amber-500/20 bg-amber-500/10 p-3">
                        <BellRing className="h-6 w-6 text-amber-400" />
                    </div>

                    <div className="min-w-0 flex-1">

                        <h2 className="text-lg font-semibold text-slate-100">
                            Security Alerts
                        </h2>

                        <p className="mt-1 text-sm leading-relaxed text-slate-400">
                            Investigate recorded security alerts
                            and correlate their associated assets,
                            connections, packets and network policies.
                        </p>

                    </div>

                </div>

                {/* SUMMARY STATISTICS */}

                <div className="mt-5 grid grid-cols-1 gap-3 sm:grid-cols-2 xl:grid-cols-4">

                    {summaryCards.map(card => {

                        const CardIcon = card.icon

                        return (
                            <div
                                key={card.label}
                                className="min-w-0 rounded-xl border border-slate-700 bg-slate-950/60 p-4"
                            >

                                <div className="flex items-center justify-between gap-2">

                                    <span className="text-xs font-medium text-slate-400">
                                        {card.label}
                                    </span>

                                    <div
                                        className={`shrink-0 rounded-lg p-2 ${card.backgroundClassName}`}
                                    >
                                        <CardIcon
                                            className={`h-4 w-4 ${card.iconClassName}`}
                                        />
                                    </div>

                                </div>

                                <div
                                    className={`mt-3 text-2xl font-bold tabular-nums ${card.valueClassName}`}
                                >
                                    {card.value}
                                </div>

                            </div>
                        )
                    })}

                </div>

                {/* ACTIVE ALERT AND SELECTED EVIDENCE */}

                <div className="mt-4 grid grid-cols-1 gap-3 lg:grid-cols-2">

                    <div className="min-w-0 rounded-lg border border-slate-700 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <MousePointer2 className="h-4 w-4 text-sky-400" />

                            <span className="text-xs font-medium text-slate-400">
                                Active Alert
                            </span>

                        </div>

                        {activeAlert ? (

                            <div className="mt-2 space-y-1">

                                <div className="font-mono text-xs font-semibold text-sky-400">
                                    {activeAlert.id}
                                </div>

                                <div className="break-words text-sm text-slate-200">
                                    {activeAlert.title}
                                </div>

                            </div>

                        ) : (

                            <p className="mt-2 text-sm text-slate-500">
                                No alert available
                            </p>

                        )}

                    </div>

                    <div
                        className={`min-w-0 rounded-lg border p-3 ${
                            selectedAlert
                                ? 'border-emerald-500/30 bg-emerald-500/5'
                                : 'border-slate-700 bg-slate-950/50'
                        }`}
                    >

                        <div className="flex items-center gap-2">

                            <CheckCircle2
                                className={`h-4 w-4 ${
                                    selectedAlert
                                        ? 'text-emerald-400'
                                        : 'text-slate-500'
                                }`}
                            />

                            <span className="text-xs font-medium text-slate-400">
                                Selected Evidence
                            </span>

                            {evidenceLocked && (
                                <Lock className="ml-auto h-3.5 w-3.5 text-emerald-400" />
                            )}

                        </div>

                        {selectedAlert ? (

                            <div className="mt-2 space-y-1">

                                <div className="font-mono text-xs font-semibold text-emerald-400">
                                    {selectedAlert.id}
                                </div>

                                <div className="break-words text-sm text-slate-200">
                                    {selectedAlert.title}
                                </div>

                            </div>

                        ) : (

                            <p className="mt-2 text-sm text-slate-500">
                                No alert selected
                            </p>

                        )}

                    </div>

                </div>

                {/* HISTORICAL DATA NOTICE */}

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                    <Info className="mt-0.5 h-4 w-4 shrink-0 text-sky-400" />

                    <p className="text-xs leading-relaxed text-slate-400">
                        These alerts belong to a historical simulated
                        capture. Alert severity indicates the recorded
                        priority, not a confirmed incident classification.
                    </p>

                </div>

            </section>

            {/* ======================================
                ALERT FILTERS
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <ListFilter className="h-5 w-5 text-sky-400" />

                        <h3 className="font-semibold text-slate-100">
                            Alert Filters
                        </h3>

                    </div>

                    <button
                        type="button"
                        disabled={!filtersActive}
                        onClick={handleClearFilters}
                        className="inline-flex items-center gap-2 rounded-lg border border-slate-700 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-300 transition hover:border-slate-500 hover:bg-slate-700 disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        <RotateCcw className="h-3.5 w-3.5" />
                        Clear Filters
                    </button>

                </div>

                <div className="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2 2xl:grid-cols-3">

                    {/* SEARCH */}

                    <div className="min-w-0">

                        <label
                            htmlFor="netwatch-alert-search"
                            className="mb-2 block text-xs font-medium text-slate-400"
                        >
                            Search Alerts
                        </label>

                        <div className="relative">

                            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />

                            <input
                                id="netwatch-alert-search"
                                type="search"
                                value={filters.search}
                                onChange={event =>
                                    handleSearchChange(
                                        event.target.value
                                    )
                                }
                                placeholder="Alert ID, title, related record..."
                                className={`${inputClassName} pl-10`}
                            />

                        </div>

                    </div>

                    {/* SEVERITY */}

                    <div className="min-w-0">

                        <label
                            htmlFor="netwatch-alert-severity"
                            className="mb-2 block text-xs font-medium text-slate-400"
                        >
                            Severity
                        </label>

                        <select
                            id="netwatch-alert-severity"
                            value={filters.severity}
                            onChange={event =>
                                handleSeverityChange(
                                    event.target.value
                                )
                            }
                            className={inputClassName}
                        >

                            <option value="ALL">
                                All Severities
                            </option>

                            {alertSeverities.map(severity => (
                                <option
                                    key={severity}
                                    value={severity}
                                >
                                    {severity}
                                </option>
                            ))}

                        </select>

                    </div>

                    {/* RELATED POLICY */}

                    <div className="min-w-0">

                        <label
                            htmlFor="netwatch-alert-policy"
                            className="mb-2 block text-xs font-medium text-slate-400"
                        >
                            Related Policy
                        </label>

                        <select
                            id="netwatch-alert-policy"
                            value={filters.relatedPolicyId}
                            onChange={event =>
                                handlePolicyChange(
                                    event.target.value
                                )
                            }
                            className={inputClassName}
                        >

                            <option value="ALL">
                                All Policies
                            </option>

                            <option value="NONE">
                                No Related Policy
                            </option>

                            {policyOptions.map(policy => (
                                <option
                                    key={policy.id}
                                    value={policy.id}
                                >
                                    {policy.id} - {policy.name}
                                </option>
                            ))}

                        </select>

                    </div>

                </div>

                {/* FILTER SUMMARY */}

                <div className="mt-4 flex flex-wrap items-center justify-between gap-2 border-t border-slate-800 pt-3">

                    <p
                        className="text-xs text-slate-400"
                        aria-live="polite"
                    >
                        Showing{' '}

                        <span className="font-semibold text-sky-400">
                            {filteredAlerts.length}
                        </span>

                        {' '}of{' '}

                        <span className="font-semibold text-slate-200">
                            {statistics.totalAlerts}
                        </span>

                        {' '}alerts
                    </p>

                    {filtersActive && (

                        <span className="rounded-full border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs text-sky-400">
                            Filters Active
                        </span>

                    )}

                </div>

                {/* HIDDEN EVIDENCE NOTICE */}

                {selectedEvidenceHidden && (

                    <div
                        role="status"
                        className="mt-4 flex flex-wrap items-start gap-3 rounded-lg border border-amber-500/30 bg-amber-500/5 p-3"
                    >

                        <AlertTriangle className="mt-0.5 h-4 w-4 shrink-0 text-amber-400" />

                        <div className="min-w-0 flex-1">

                            <p className="text-xs font-semibold text-amber-300">
                                Selected Evidence Hidden
                            </p>

                            <p className="mt-1 text-xs leading-relaxed text-slate-400">
                                Your selected alert is hidden by the
                                current filters. The evidence selection
                                has not been changed.
                            </p>

                        </div>

                        <button
                            type="button"
                            onClick={handleClearFilters}
                            className="rounded-lg border border-amber-500/30 px-3 py-2 text-xs font-medium text-amber-300 transition hover:bg-amber-500/10"
                        >
                            Clear Filters
                        </button>

                    </div>

                )}

            </section>

            {/* ======================================
                SECURITY ALERT LIST
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-center gap-2">

                    <BellRing className="h-5 w-5 text-amber-400" />

                    <h3 className="font-semibold text-slate-100">
                        Security Alert List
                    </h3>

                </div>

                <p className="mt-1 text-xs text-slate-400">
                    Inspect an alert to review its recorded details
                    and related network evidence.
                </p>

                {filteredAlerts.length === 0 ? (

                    <div className="mt-4 flex flex-col items-center rounded-xl border border-dashed border-slate-700 bg-slate-950/40 px-4 py-10 text-center">

                        <SearchX className="h-9 w-9 text-slate-600" />

                        <h4 className="mt-3 text-sm font-semibold text-slate-200">
                            No Matching Alerts
                        </h4>

                        <p className="mt-1 max-w-sm text-xs leading-relaxed text-slate-500">
                            No security alerts match the current filters.
                        </p>

                        {filtersActive && (

                            <button
                                type="button"
                                onClick={handleClearFilters}
                                className="mt-4 inline-flex items-center gap-2 rounded-lg border border-sky-500/30 bg-sky-500/10 px-3 py-2 text-xs font-medium text-sky-400 transition hover:bg-sky-500/20"
                            >
                                <RotateCcw className="h-3.5 w-3.5" />
                                Clear Filters
                            </button>

                        )}

                    </div>

                ) : (

                    <div className="mt-4 max-h-[480px] overflow-auto rounded-xl border border-slate-700">

                        <table className="w-full min-w-[1150px] border-collapse">

                            <thead className="sticky top-0 z-10 bg-slate-800">

                            <tr>

                                <th scope="col" className={tableHeaderClassName}>
                                    Alert ID
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Title
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Severity
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Timestamp (UTC)
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Assets
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Connections
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Packets
                                </th>

                                <th scope="col" className={tableHeaderClassName}>
                                    Policies
                                </th>

                            </tr>

                            </thead>

                            <tbody className="divide-y divide-slate-800">

                            {filteredAlerts.map(alert => {

                                const isActive =
                                    activeAlert?.id === alert.id

                                const isSelected =
                                    selectedAlertId === alert.id

                                return (
                                    <tr
                                        key={alert.id}
                                        onClick={() =>
                                            handleInspectAlert(alert.id)
                                        }
                                        className={`cursor-pointer transition ${
                                            isActive
                                                ? 'bg-sky-500/10'
                                                : isSelected
                                                    ? 'bg-emerald-500/5 hover:bg-emerald-500/10'
                                                    : 'bg-slate-950/40 hover:bg-slate-800/70'
                                        }`}
                                    >

                                        <td className={tableCellClassName}>

                                            <div className="flex items-center gap-2">

                                                {isSelected && (
                                                    <CheckCircle2
                                                        className="h-4 w-4 shrink-0 text-emerald-400"
                                                        aria-label="Selected evidence"
                                                    />
                                                )}

                                                <button
                                                    type="button"
                                                    aria-pressed={isActive}
                                                    onClick={event => {
                                                        event.stopPropagation()
                                                        handleInspectAlert(alert.id)
                                                    }}
                                                    className="whitespace-nowrap rounded font-mono text-xs font-semibold text-sky-400 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
                                                >
                                                    {alert.id}
                                                </button>

                                            </div>

                                        </td>

                                        <td className={tableCellClassName}>

                                                <span className="font-medium text-slate-200">
                                                    {alert.title}
                                                </span>

                                        </td>

                                        <td className={tableCellClassName}>

                                            <SeverityBadge
                                                severity={alert.severity}
                                            />

                                        </td>

                                        <td className={`${tableCellClassName} whitespace-nowrap font-mono text-xs`}>

                                            {formatUtcTimestamp(alert.timestamp)}

                                        </td>

                                        <td className={`${tableCellClassName} tabular-nums`}>
                                            {alert.relatedAssetIds.length}
                                        </td>

                                        <td className={`${tableCellClassName} tabular-nums`}>
                                            {alert.relatedConnectionIds.length}
                                        </td>

                                        <td className={`${tableCellClassName} tabular-nums`}>
                                            {alert.relatedPacketIds.length}
                                        </td>

                                        <td className={`${tableCellClassName} tabular-nums`}>
                                            {alert.relatedPolicyIds.length}
                                        </td>

                                    </tr>
                                )
                            })}

                            </tbody>

                        </table>

                    </div>

                )}

                <div className="mt-3 flex flex-wrap items-center gap-x-5 gap-y-2 text-xs text-slate-500">

                    <span className="inline-flex items-center gap-2">

                        <span className="h-2.5 w-2.5 rounded-sm bg-sky-500/40" />

                        Active Alert

                    </span>

                    <span className="inline-flex items-center gap-2">

                        <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />

                        Selected Evidence

                    </span>

                </div>

            </section>

            {/* ======================================
                ALERT DETAILS
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-center gap-2">

                    <ShieldAlert className="h-5 w-5 text-amber-400" />

                    <h3 className="font-semibold text-slate-100">
                        Alert Details
                    </h3>

                </div>

                {!activeAlert ? (

                    <div className="mt-4 flex flex-col items-center rounded-xl border border-dashed border-slate-700 bg-slate-950/40 px-4 py-10 text-center">

                        <MousePointer2 className="h-9 w-9 text-slate-600" />

                        <h4 className="mt-3 text-sm font-semibold text-slate-200">
                            No Alert Selected
                        </h4>

                        <p className="mt-1 text-xs text-slate-500">
                            Inspect an available alert to review its details.
                        </p>

                    </div>

                ) : (

                    <div className="mt-4 space-y-5">

                        {/* ALERT IDENTITY */}

                        <div className="rounded-xl border border-slate-700 bg-slate-950/50 p-4">

                            <div className="flex flex-wrap items-center justify-between gap-2">

                                <span className="font-mono text-xs font-semibold text-sky-400">
                                    {activeAlert.id}
                                </span>

                                <SeverityBadge
                                    severity={activeAlert.severity}
                                />

                            </div>

                            <h4 className="mt-3 break-words text-lg font-semibold text-slate-100">
                                {activeAlert.title}
                            </h4>

                            <div className="mt-2 font-mono text-xs text-slate-400">
                                {formatUtcTimestamp(activeAlert.timestamp)}
                            </div>

                            <div className="mt-4 border-t border-slate-800 pt-4">

                                <h5 className="text-xs font-medium uppercase tracking-wide text-slate-500">
                                    Alert Description
                                </h5>

                                <p className="mt-2 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">
                                    {activeAlert.description}
                                </p>

                            </div>

                        </div>

                        {/* RELATED RECORDS */}

                        <div>

                            <h4 className="text-sm font-semibold text-slate-200">
                                Related Network Records
                            </h4>

                            <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                Inspect associated records to establish
                                the context of this alert.
                            </p>

                            <div className="mt-3 grid grid-cols-1 gap-4 2xl:grid-cols-2">

                                {/* RELATED ASSETS */}

                                <RelatedRecordsSection
                                    title="Related Assets"
                                    icon={
                                        <Monitor className="h-4 w-4 text-sky-400" />
                                    }
                                    count={relatedAssets.length}
                                    referenceCount={
                                        activeAlert.relatedAssetIds.length
                                    }
                                    emptyMessage="No related assets available."
                                >

                                    {relatedAssets.map(asset => (

                                        <RelatedRecordButton
                                            key={asset.id}
                                            recordId={asset.id}
                                            title={asset.hostname}
                                            icon={
                                                <Monitor className="h-4 w-4 text-sky-400" />
                                            }
                                            onClick={() =>
                                                handleInspectAsset(asset.id)
                                            }
                                        >

                                            <div className="break-all font-mono text-xs text-slate-400">
                                                {asset.ipAddress}
                                            </div>

                                            <div className="text-xs text-slate-500">
                                                {formatDeviceType(asset.deviceType)}
                                            </div>

                                        </RelatedRecordButton>

                                    ))}

                                </RelatedRecordsSection>

                                {/* RELATED CONNECTIONS */}

                                <RelatedRecordsSection
                                    title="Related Connections"
                                    icon={
                                        <Network className="h-4 w-4 text-teal-400" />
                                    }
                                    count={relatedConnections.length}
                                    referenceCount={
                                        activeAlert.relatedConnectionIds.length
                                    }
                                    emptyMessage="No related connections available."
                                >

                                    {relatedConnections.map(connection => (

                                        <RelatedRecordButton
                                            key={connection.id}
                                            recordId={connection.id}
                                            title={connection.protocol}
                                            icon={
                                                <Network className="h-4 w-4 text-teal-400" />
                                            }
                                            onClick={() =>
                                                handleInspectConnection(
                                                    connection.id
                                                )
                                            }
                                        >

                                            <div className="break-words text-xs text-slate-400">
                                                {resolveEndpointHostname(
                                                    connection.sourceIp,
                                                    challenge.assets
                                                )}
                                            </div>

                                            <div className="break-all font-mono text-xs text-slate-500">
                                                {connection.sourceIp}
                                            </div>

                                            <div className="flex items-center gap-2 py-1 text-xs text-slate-500">

                                                <ArrowRight className="h-3.5 w-3.5" />

                                                Destination

                                            </div>

                                            <div className="break-words text-xs text-slate-400">
                                                {resolveEndpointHostname(
                                                    connection.destinationIp,
                                                    challenge.assets
                                                )}
                                            </div>

                                            <div className="break-all font-mono text-xs text-slate-500">
                                                {connection.destinationIp}
                                            </div>

                                            <div className="pt-1 text-xs text-slate-400">
                                                State: {connection.state}
                                            </div>

                                        </RelatedRecordButton>

                                    ))}

                                </RelatedRecordsSection>

                                {/* RELATED PACKETS */}

                                <RelatedRecordsSection
                                    title="Related Packets"
                                    icon={
                                        <Layers className="h-4 w-4 text-violet-400" />
                                    }
                                    count={relatedPackets.length}
                                    referenceCount={
                                        activeAlert.relatedPacketIds.length
                                    }
                                    emptyMessage="No related packets available."
                                >

                                    {relatedPackets.map(packet => (

                                        <RelatedRecordButton
                                            key={packet.id}
                                            recordId={packet.id}
                                            title={`Frame ${packet.frameNumber} - ${packet.protocol}`}
                                            icon={
                                                <Layers className="h-4 w-4 text-violet-400" />
                                            }
                                            onClick={() =>
                                                handleInspectPacket(packet.id)
                                            }
                                        >

                                            <div className="break-words font-mono text-xs text-slate-500">
                                                {formatUtcTimestamp(
                                                    packet.timestamp
                                                )}
                                            </div>

                                            <div className="whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-400">
                                                {packet.info}
                                            </div>

                                        </RelatedRecordButton>

                                    ))}

                                </RelatedRecordsSection>

                                {/* RELATED POLICIES */}

                                <RelatedRecordsSection
                                    title="Related Policies"
                                    icon={
                                        <ShieldCheck className="h-4 w-4 text-amber-400" />
                                    }
                                    count={relatedPolicies.length}
                                    referenceCount={
                                        activeAlert.relatedPolicyIds.length
                                    }
                                    emptyMessage="No network policies are associated with this alert."
                                >

                                    {relatedPolicies.map(policy => (

                                        <RelatedRecordButton
                                            key={policy.id}
                                            recordId={policy.id}
                                            title={policy.name}
                                            icon={
                                                <ShieldCheck className="h-4 w-4 text-amber-400" />
                                            }
                                            onClick={() =>
                                                handleInspectPolicy(policy.id)
                                            }
                                        >

                                            <div className="break-words text-xs leading-relaxed text-slate-400">
                                                {policy.scope}
                                            </div>

                                            <div
                                                className={`text-xs font-medium ${
                                                    policy.status === 'ACTIVE'
                                                        ? 'text-emerald-400'
                                                        : 'text-slate-400'
                                                }`}
                                            >
                                                {policy.status}
                                            </div>

                                        </RelatedRecordButton>

                                    ))}

                                </RelatedRecordsSection>

                            </div>

                        </div>

                        {/* ==================================
                            EVIDENCE SELECTION
                        ================================== */}

                        <div
                            className={`rounded-xl border p-4 ${
                                activeAlertSelected
                                    ? 'border-emerald-500/30 bg-emerald-500/5'
                                    : 'border-slate-700 bg-slate-950/50'
                            }`}
                        >

                            <div className="flex items-start gap-3">

                                {evidenceLocked ? (

                                    <Lock className="mt-0.5 h-5 w-5 shrink-0 text-emerald-400" />

                                ) : activeAlertSelected ? (

                                    <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0 text-emerald-400" />

                                ) : (

                                    <PlusCircle className="mt-0.5 h-5 w-5 shrink-0 text-sky-400" />

                                )}

                                <div className="min-w-0 flex-1">

                                    <h4 className="text-sm font-semibold text-slate-200">
                                        Alert Evidence
                                    </h4>

                                    <p className="mt-1 text-xs leading-relaxed text-slate-400">

                                        {evidenceLocked
                                            ? 'Evidence selection is locked. You may continue inspecting alerts and related records.'
                                            : activeAlertSelected
                                                ? 'This alert is currently selected as investigation evidence.'
                                                : 'Select this alert if it supports your investigation findings.'}

                                    </p>

                                </div>

                            </div>

                            <button
                                type="button"
                                disabled={!canSelectEvidence}
                                onClick={handleSelectEvidence}
                                className={`mt-4 inline-flex w-full items-center justify-center gap-2 rounded-lg border px-4 py-3 text-sm font-semibold transition ${
                                    activeAlertSelected
                                        ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
                                        : 'border-sky-500/30 bg-sky-500/10 text-sky-400 hover:bg-sky-500/20'
                                } disabled:cursor-not-allowed disabled:opacity-60`}
                            >

                                {evidenceLocked ? (

                                    <>
                                        <Lock className="h-4 w-4" />
                                        Evidence Locked
                                    </>

                                ) : activeAlertSelected ? (

                                    <>
                                        <CheckCircle2 className="h-4 w-4" />
                                        Selected as Evidence
                                    </>

                                ) : (

                                    <>
                                        <PlusCircle className="h-4 w-4" />
                                        Select as Evidence
                                    </>

                                )}

                            </button>

                        </div>

                        {/* INVESTIGATION NOTICE */}

                        <div className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                            <Info className="mt-0.5 h-5 w-5 shrink-0 text-slate-400" />

                            <div>

                                <h4 className="text-xs font-semibold text-slate-300">
                                    Investigation Reference
                                </h4>

                                <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                    Selecting an alert does not verify
                                    its relevance to the investigation.
                                    Correlate the available records
                                    before submitting your findings.
                                </p>

                            </div>

                        </div>

                    </div>

                )}

            </section>

        </div>
    )
}

export default SecurityAlerts
