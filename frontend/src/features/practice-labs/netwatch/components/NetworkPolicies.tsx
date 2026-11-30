
import { useMemo } from 'react'

import {
    ShieldCheck,
    Shield,
    Search,
    SearchX,
    ListFilter,
    RotateCcw,
    FileText,
    CheckCircle2,
    Network,
    BellRing,
    ArrowRight,
    MousePointer2,
    BookOpen,
    Server,
} from 'lucide-react'

import type {
    NetWatchResponse,
    PolicyFiltersState,
} from '../netwatch.types'

import {
    createDefaultPolicyFilters,
    hasActivePolicyFilters,
    getPolicyScopes,
    filterNetworkPolicies,
    getPolicyAlerts,
    buildNetworkPolicyStatistics,
    formatUtcTimestamp,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface NetworkPoliciesProps {
    challenge: NetWatchResponse

    filters: PolicyFiltersState

    activePolicyId: string | null

    onFiltersChange: (
        filters: PolicyFiltersState
    ) => void

    onInspectPolicy: (
        policyId: string
    ) => void

    onInspectAlert: (
        alertId: string
    ) => void
}

// ==================================================
// SHARED STYLES
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5'

const inputClassName =
    'w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2.5 text-sm text-slate-200 outline-none transition placeholder:text-slate-500 focus:border-sky-500 focus:ring-1 focus:ring-sky-500'

// ==================================================
// POLICY STATUS STYLE
// ==================================================

function getPolicyStatusClassName(
    status: string
): string {
    switch (status) {
        case 'ACTIVE':
            return 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400'

        case 'INACTIVE':
            return 'border-slate-600 bg-slate-800 text-slate-400'

        case 'ARCHIVED':
            return 'border-amber-500/30 bg-amber-500/10 text-amber-400'

        default:
            return 'border-slate-600 bg-slate-800 text-slate-300'
    }
}

// ==================================================
// ALERT SEVERITY STYLE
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
// NETWORK POLICIES COMPONENT
// ==================================================

function NetworkPolicies({
                             challenge,
                             filters,
                             activePolicyId,
                             onFiltersChange,
                             onInspectPolicy,
                             onInspectAlert,
                         }: NetworkPoliciesProps) {

    // ==============================================
    // POLICY STATISTICS
    // ==============================================

    const statistics = useMemo(
        () => buildNetworkPolicyStatistics(
            challenge.networkPolicies
        ),
        [challenge.networkPolicies]
    )

    // ==============================================
    // SCOPE OPTIONS
    // ==============================================

    const policyScopes = useMemo(
        () => getPolicyScopes(
            challenge.networkPolicies
        ),
        [challenge.networkPolicies]
    )

    // ==============================================
    // FILTERED POLICIES
    // ==============================================

    const filteredPolicies = useMemo(
        () => filterNetworkPolicies(
            challenge.networkPolicies,
            filters
        ).sort(
            (first, second) =>
                first.id.localeCompare(
                    second.id,
                    undefined,
                    { numeric: true }
                )
        ),
        [challenge.networkPolicies, filters]
    )

    // ==============================================
    // ACTIVE POLICY
    // ==============================================

    const activePolicy = useMemo(
        () => filteredPolicies.find(
            policy => policy.id === activePolicyId
        ) ?? filteredPolicies[0] ?? null,
        [filteredPolicies, activePolicyId]
    )

    // ==============================================
    // RELATED SECURITY ALERTS
    // ==============================================

    const relatedAlerts = useMemo(
        () => activePolicy
            ? getPolicyAlerts(
                activePolicy,
                challenge.securityAlerts
            )
            : [],
        [activePolicy, challenge.securityAlerts]
    )

    // ==============================================
    // FILTER STATE
    // ==============================================

    const filtersActive =
        hasActivePolicyFilters(filters)

    // ==============================================
    // SEARCH HANDLER
    // ==============================================

    function handleSearchChange(
        search: string
    ) {
        onFiltersChange({
            ...filters,
            search,
        })
    }

    // ==============================================
    // SCOPE HANDLER
    // ==============================================

    function handleScopeChange(
        scope: string
    ) {
        onFiltersChange({
            ...filters,
            scope,
        })
    }

    // ==============================================
    // CLEAR FILTERS
    // ==============================================

    function handleClearFilters() {
        onFiltersChange(
            createDefaultPolicyFilters()
        )
    }

    // ==============================================
    // INSPECT POLICY
    // ==============================================

    function handleInspectPolicy(
        policyId: string
    ) {
        const exists = filteredPolicies.some(
            policy => policy.id === policyId
        )

        if (!exists) {
            return
        }

        onInspectPolicy(policyId)
    }

    // ==============================================
    // INSPECT RELATED ALERT
    // ==============================================

    function handleInspectAlert(
        alertId: string
    ) {
        const exists = relatedAlerts.some(
            alert => alert.id === alertId
        )

        if (!exists) {
            return
        }

        onInspectAlert(alertId)
    }

    // ==============================================
    // SUMMARY CARDS
    // ==============================================

    const summaryCards = [
        {
            label: 'Total Policies',
            value: statistics.totalPolicies,
            icon: Shield,
            iconClassName: 'text-sky-400',
            backgroundClassName: 'bg-sky-500/10',
            valueClassName: 'text-slate-100',
        },
        {
            label: 'Active Policies',
            value: statistics.activePolicies,
            icon: ShieldCheck,
            iconClassName: 'text-emerald-400',
            backgroundClassName: 'bg-emerald-500/10',
            valueClassName: 'text-emerald-400',
        },
        {
            label: 'Policy Rules',
            value: statistics.totalRules,
            icon: FileText,
            iconClassName: 'text-violet-400',
            backgroundClassName: 'bg-violet-500/10',
            valueClassName: 'text-slate-100',
        },
        {
            label: 'Approved Services',
            value: statistics.totalApprovedServices,
            icon: Network,
            iconClassName: 'text-teal-400',
            backgroundClassName: 'bg-teal-500/10',
            valueClassName: 'text-slate-100',
        },
    ]

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5">

            {/* ======================================
                NETWORK POLICIES HEADER
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-start gap-3">

                    <div className="rounded-xl border border-sky-500/20 bg-sky-500/10 p-3">
                        <ShieldCheck className="h-6 w-6 text-sky-400" />
                    </div>

                    <div className="min-w-0 flex-1">

                        <h2 className="text-lg font-semibold text-slate-100">
                            Network Policies
                        </h2>

                        <p className="mt-1 text-sm leading-relaxed text-slate-400">
                            Review corporate network requirements,
                            approved services and related security
                            alerts during your investigation.
                        </p>

                    </div>

                </div>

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

                {/* ACTIVE POLICY SUMMARY */}

                <div className="mt-4 flex flex-wrap items-center gap-2 rounded-lg border border-slate-700 bg-slate-950/50 px-3 py-3">

                    <MousePointer2 className="h-4 w-4 shrink-0 text-sky-400" />

                    <span className="text-xs font-medium text-slate-400">
                        Active Policy:
                    </span>

                    {activePolicy ? (
                        <>
                            <span className="font-mono text-xs font-semibold text-sky-400">
                                {activePolicy.id}
                            </span>

                            <span className="break-words text-sm text-slate-200">
                                {activePolicy.name}
                            </span>
                        </>
                    ) : (
                        <span className="text-sm text-slate-500">
                            No policy available
                        </span>
                    )}

                </div>

                {/* REFERENCE NOTICE */}

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                    <BookOpen className="mt-0.5 h-4 w-4 shrink-0 text-sky-400" />

                    <p className="text-xs leading-relaxed text-slate-400">
                        Network policies are reference documents
                        for this simulated investigation. Review
                        their requirements together with observed
                        network records. Policies are not directly
                        selectable as investigation evidence.
                    </p>

                </div>

            </section>

            {/* ======================================
                POLICY FILTERS
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex flex-wrap items-center justify-between gap-3">

                    <div className="flex items-center gap-2">

                        <ListFilter className="h-5 w-5 text-sky-400" />

                        <h3 className="font-semibold text-slate-100">
                            Policy Filters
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

                <div className="mt-4 grid grid-cols-1 gap-4 lg:grid-cols-2">

                    {/* SEARCH */}

                    <div className="min-w-0">

                        <label
                            htmlFor="netwatch-policy-search"
                            className="mb-2 block text-xs font-medium text-slate-400"
                        >
                            Search Policies
                        </label>

                        <div className="relative">

                            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />

                            <input
                                id="netwatch-policy-search"
                                type="search"
                                value={filters.search}
                                onChange={event =>
                                    handleSearchChange(
                                        event.target.value
                                    )
                                }
                                placeholder="Policy ID, name, rule, service..."
                                className={`${inputClassName} pl-10`}
                            />

                        </div>

                    </div>

                    {/* SCOPE */}

                    <div className="min-w-0">

                        <label
                            htmlFor="netwatch-policy-scope"
                            className="mb-2 block text-xs font-medium text-slate-400"
                        >
                            Policy Scope
                        </label>

                        <select
                            id="netwatch-policy-scope"
                            value={filters.scope}
                            onChange={event =>
                                handleScopeChange(
                                    event.target.value
                                )
                            }
                            className={inputClassName}
                        >

                            <option value="ALL">
                                All Scopes
                            </option>

                            {policyScopes.map(scope => (
                                <option
                                    key={scope}
                                    value={scope}
                                >
                                    {scope}
                                </option>
                            ))}

                        </select>

                    </div>

                </div>

                <div className="mt-4 flex flex-wrap items-center justify-between gap-2 border-t border-slate-800 pt-3">

                    <p
                        className="text-xs text-slate-400"
                        aria-live="polite"
                    >
                        Showing{' '}

                        <span className="font-semibold text-sky-400">
                            {filteredPolicies.length}
                        </span>

                        {' '}of{' '}

                        <span className="font-semibold text-slate-200">
                            {statistics.totalPolicies}
                        </span>

                        {' '}policies
                    </p>

                    {filtersActive && (
                        <span className="rounded-full border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs text-sky-400">
                            Filters Active
                        </span>
                    )}

                </div>

            </section>

            {/* ======================================
                NETWORK POLICY LIST
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-center gap-2">

                    <Shield className="h-5 w-5 text-sky-400" />

                    <h3 className="font-semibold text-slate-100">
                        Network Policy List
                    </h3>

                </div>

                <p className="mt-1 text-xs text-slate-400">
                    Select a policy to inspect its scope,
                    rules and approved network services.
                </p>

                {filteredPolicies.length === 0 ? (

                    <div className="mt-4 flex flex-col items-center rounded-xl border border-dashed border-slate-700 bg-slate-950/40 px-4 py-10 text-center">

                        <SearchX className="h-9 w-9 text-slate-600" />

                        <h4 className="mt-3 text-sm font-semibold text-slate-200">
                            No Matching Policies
                        </h4>

                        <p className="mt-1 max-w-sm text-xs leading-relaxed text-slate-500">
                            No network policies match the current
                            search or scope filter.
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

                    <div className="mt-4 max-h-[480px] space-y-3 overflow-y-auto pr-1">

                        {filteredPolicies.map(policy => {

                            const isActive =
                                activePolicy?.id === policy.id

                            return (
                                <button
                                    key={policy.id}
                                    type="button"
                                    aria-pressed={isActive}
                                    onClick={() =>
                                        handleInspectPolicy(
                                            policy.id
                                        )
                                    }
                                    className={`w-full rounded-xl border p-4 text-left transition focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500 ${
                                        isActive
                                            ? 'border-sky-500/60 bg-sky-500/10'
                                            : 'border-slate-700 bg-slate-950/50 hover:border-slate-500 hover:bg-slate-800/60'
                                    }`}
                                >

                                    <div className="flex items-start gap-3">

                                        <div
                                            className={`shrink-0 rounded-lg p-2.5 ${
                                                isActive
                                                    ? 'bg-sky-500/15'
                                                    : 'bg-slate-800'
                                            }`}
                                        >
                                            <ShieldCheck
                                                className={`h-5 w-5 ${
                                                    isActive
                                                        ? 'text-sky-400'
                                                        : 'text-slate-400'
                                                }`}
                                            />
                                        </div>

                                        <div className="min-w-0 flex-1">

                                            <div className="flex flex-wrap items-center gap-2">

                                                <span className="font-mono text-xs font-medium text-sky-400">
                                                    {policy.id}
                                                </span>

                                                <span
                                                    className={`rounded-full border px-2 py-0.5 text-[10px] font-semibold ${getPolicyStatusClassName(policy.status)}`}
                                                >
                                                    {policy.status}
                                                </span>

                                            </div>

                                            <h4 className="mt-1.5 break-words text-sm font-semibold text-slate-100">
                                                {policy.name}
                                            </h4>

                                            <p className="mt-1 break-words text-xs leading-relaxed text-slate-400">
                                                {policy.scope}
                                            </p>

                                            <div className="mt-3 flex flex-wrap items-center gap-x-4 gap-y-2">

                                                <span className="inline-flex items-center gap-1.5 text-xs text-slate-400">

                                                    <FileText className="h-3.5 w-3.5" />

                                                    {policy.rules.length} Rules

                                                </span>

                                                <span className="inline-flex items-center gap-1.5 text-xs text-slate-400">

                                                    <Network className="h-3.5 w-3.5" />

                                                    {policy.approvedServices.length} Approved Services

                                                </span>

                                            </div>

                                        </div>

                                        <ArrowRight
                                            className={`mt-1 h-4 w-4 shrink-0 ${
                                                isActive
                                                    ? 'text-sky-400'
                                                    : 'text-slate-600'
                                            }`}
                                        />

                                    </div>

                                </button>
                            )
                        })}

                    </div>

                )}

            </section>

            {/* ======================================
                POLICY DETAILS
            ====================================== */}

            <section className={panelClassName}>

                <div className="flex items-center gap-2">

                    <BookOpen className="h-5 w-5 text-sky-400" />

                    <h3 className="font-semibold text-slate-100">
                        Policy Details
                    </h3>

                </div>

                {!activePolicy ? (

                    <div className="mt-4 flex flex-col items-center rounded-xl border border-dashed border-slate-700 bg-slate-950/40 px-4 py-10 text-center">

                        <MousePointer2 className="h-9 w-9 text-slate-600" />

                        <h4 className="mt-3 text-sm font-semibold text-slate-200">
                            No Policy Selected
                        </h4>

                        <p className="mt-1 text-xs text-slate-500">
                            Select an available network policy
                            to view its requirements.
                        </p>

                    </div>

                ) : (

                    <div className="mt-4 space-y-5">

                        {/* POLICY IDENTITY */}

                        <div className="rounded-xl border border-slate-700 bg-slate-950/50 p-4">

                            <div className="flex flex-wrap items-center justify-between gap-2">

                                <span className="font-mono text-xs font-semibold text-sky-400">
                                    {activePolicy.id}
                                </span>

                                <span
                                    className={`rounded-full border px-2.5 py-1 text-xs font-semibold ${getPolicyStatusClassName(activePolicy.status)}`}
                                >
                                    {activePolicy.status}
                                </span>

                            </div>

                            <h4 className="mt-3 break-words text-lg font-semibold text-slate-100">
                                {activePolicy.name}
                            </h4>

                            <p className="mt-2 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-400">
                                {activePolicy.description}
                            </p>

                            <div className="mt-4 border-t border-slate-800 pt-4">

                                <div className="text-xs font-medium uppercase tracking-wide text-slate-500">
                                    Policy Scope
                                </div>

                                <div className="mt-1.5 break-words text-sm font-medium text-slate-200">
                                    {activePolicy.scope}
                                </div>

                            </div>

                        </div>

                        {/* POLICY RULES */}

                        <div>

                            <div className="flex items-center gap-2">

                                <FileText className="h-4 w-4 text-violet-400" />

                                <h4 className="text-sm font-semibold text-slate-200">
                                    Policy Rules
                                </h4>

                                <span className="rounded-full bg-slate-800 px-2 py-0.5 text-xs text-slate-400">
                                    {activePolicy.rules.length}
                                </span>

                            </div>

                            {activePolicy.rules.length === 0 ? (

                                <div className="mt-3 rounded-lg border border-dashed border-slate-700 p-4 text-sm text-slate-500">
                                    No policy rules available.
                                </div>

                            ) : (

                                <ol className="mt-3 space-y-2">

                                    {activePolicy.rules.map(
                                        (rule, index) => (

                                            <li
                                                key={`${activePolicy.id}-rule-${index}`}
                                                className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-950/50 p-3"
                                            >

                                                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-md bg-violet-500/10 font-mono text-xs font-semibold text-violet-400">
                                                    {String(index + 1).padStart(2, '0')}
                                                </span>

                                                <p className="min-w-0 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">
                                                    {rule}
                                                </p>

                                            </li>

                                        )
                                    )}

                                </ol>

                            )}

                        </div>

                        {/* APPROVED SERVICES */}

                        <div>

                            <div className="flex items-center gap-2">

                                <Server className="h-4 w-4 text-teal-400" />

                                <h4 className="text-sm font-semibold text-slate-200">
                                    Approved Services
                                </h4>

                                <span className="rounded-full bg-slate-800 px-2 py-0.5 text-xs text-slate-400">
                                    {activePolicy.approvedServices.length}
                                </span>

                            </div>

                            <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                Approved service entries are displayed
                                as recorded in the policy.
                            </p>

                            {activePolicy.approvedServices.length === 0 ? (

                                <div className="mt-3 rounded-lg border border-dashed border-slate-700 p-4 text-sm text-slate-500">
                                    No approved services listed.
                                </div>

                            ) : (

                                <ul className="mt-3 space-y-2">

                                    {activePolicy.approvedServices.map(
                                        (service, index) => (

                                            <li
                                                key={`${activePolicy.id}-service-${index}`}
                                                className="flex items-start gap-3 rounded-lg border border-teal-500/20 bg-teal-500/5 p-3"
                                            >

                                                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-teal-400" />

                                                <span className="min-w-0 whitespace-pre-wrap break-words font-mono text-xs leading-relaxed text-teal-200">
                                                    {service}
                                                </span>

                                            </li>

                                        )
                                    )}

                                </ul>

                            )}

                        </div>

                        {/* RELATED SECURITY ALERTS */}

                        <div>

                            <div className="flex items-center gap-2">

                                <BellRing className="h-4 w-4 text-amber-400" />

                                <h4 className="text-sm font-semibold text-slate-200">
                                    Related Security Alerts
                                </h4>

                                <span className="rounded-full bg-slate-800 px-2 py-0.5 text-xs text-slate-400">
                                    {relatedAlerts.length}
                                </span>

                            </div>

                            <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                Alerts that reference this policy
                                in the simulated capture.
                            </p>

                            {relatedAlerts.length === 0 ? (

                                <div className="mt-3 flex items-start gap-3 rounded-lg border border-dashed border-slate-700 bg-slate-950/40 p-4">

                                    <BellRing className="mt-0.5 h-5 w-5 shrink-0 text-slate-600" />

                                    <div>

                                        <div className="text-sm font-medium text-slate-400">
                                            No Related Alerts
                                        </div>

                                        <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                            No security alerts in this
                                            dataset reference the
                                            selected policy.
                                        </p>

                                    </div>

                                </div>

                            ) : (

                                <div className="mt-3 max-h-80 space-y-2 overflow-y-auto pr-1">

                                    {relatedAlerts.map(alert => (

                                        <button
                                            key={alert.id}
                                            type="button"
                                            onClick={() =>
                                                handleInspectAlert(
                                                    alert.id
                                                )
                                            }
                                            className="group w-full rounded-lg border border-slate-700 bg-slate-950/50 p-3 text-left transition hover:border-sky-500/50 hover:bg-sky-500/5 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500"
                                        >

                                            <div className="flex items-start gap-3">

                                                <BellRing className="mt-1 h-4 w-4 shrink-0 text-amber-400" />

                                                <div className="min-w-0 flex-1">

                                                    <div className="flex flex-wrap items-center gap-2">

                                                        <span className="font-mono text-xs font-semibold text-sky-400">
                                                            {alert.id}
                                                        </span>

                                                        <span
                                                            className={`rounded-full border px-2 py-0.5 text-[10px] font-semibold ${getSeverityClassName(alert.severity)}`}
                                                        >
                                                            {alert.severity}
                                                        </span>

                                                    </div>

                                                    <div className="mt-1.5 break-words text-sm font-medium text-slate-200">
                                                        {alert.title}
                                                    </div>

                                                    <div className="mt-1 font-mono text-xs text-slate-500">
                                                        {formatUtcTimestamp(alert.timestamp)}
                                                    </div>

                                                </div>

                                                <ArrowRight className="mt-1 h-4 w-4 shrink-0 text-slate-500 transition group-hover:text-sky-400" />

                                            </div>

                                        </button>

                                    ))}

                                </div>

                            )}

                        </div>

                        {/* POLICY INTERPRETATION NOTICE */}

                        <div className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-950/50 p-4">

                            <Shield className="mt-0.5 h-5 w-5 shrink-0 text-slate-400" />

                            <div>

                                <h4 className="text-xs font-semibold text-slate-300">
                                    Investigation Reference
                                </h4>

                                <p className="mt-1 text-xs leading-relaxed text-slate-500">
                                    A policy reference or an alert
                                    severity alone does not establish
                                    an incident classification.
                                    Correlate policy requirements
                                    with the associated assets,
                                    connections and packet records.
                                </p>

                            </div>

                        </div>

                    </div>

                )}

            </section>

        </div>
    )
}

export default NetworkPolicies
