
import {
    Shield,
    ShieldCheck,
    BellRing,
    Info,
} from 'lucide-react'

import type {
    NetWatchResponse,
    SecurityCenterTab,
    AlertFiltersState,
    PolicyFiltersState,
} from '../netwatch.types'

import SecurityAlerts from './SecurityAlerts'
import NetworkPolicies from './NetworkPolicies'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface SecurityCenterProps {
    challenge: NetWatchResponse

    activeTab: SecurityCenterTab

    alertFilters: AlertFiltersState

    policyFilters: PolicyFiltersState

    activeAlertId: string | null

    activePolicyId: string | null

    selectedAlertId: string | null

    evidenceLocked: boolean

    onTabChange: (
        tab: SecurityCenterTab
    ) => void

    onAlertFiltersChange: (
        filters: AlertFiltersState
    ) => void

    onPolicyFiltersChange: (
        filters: PolicyFiltersState
    ) => void

    onInspectAlert: (
        alertId: string
    ) => void

    onSelectAlert: (
        alertId: string
    ) => void

    onInspectPolicy: (
        policyId: string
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
}

// ==================================================
// SECURITY CENTER COMPONENT
// ==================================================

function SecurityCenter({
                            challenge,
                            activeTab,
                            alertFilters,
                            policyFilters,
                            activeAlertId,
                            activePolicyId,
                            selectedAlertId,
                            evidenceLocked,
                            onTabChange,
                            onAlertFiltersChange,
                            onPolicyFiltersChange,
                            onInspectAlert,
                            onSelectAlert,
                            onInspectPolicy,
                            onInspectAsset,
                            onInspectConnection,
                            onInspectPacket,
                        }: SecurityCenterProps) {

    // ==============================================
    // SECURITY CENTER TABS
    // ==============================================

    const tabs = [
        {
            id: 'ALERTS' as const,
            label: 'Security Alerts',
            description: 'Investigate recorded security alerts',
            count: challenge.securityAlerts.length,
            icon: BellRing,
            iconClassName: 'text-amber-400',
        },
        {
            id: 'POLICIES' as const,
            label: 'Network Policies',
            description: 'Review corporate network requirements',
            count: challenge.networkPolicies.length,
            icon: ShieldCheck,
            iconClassName: 'text-teal-400',
        },
    ]

    // ==============================================
    // TAB NAVIGATION
    // ==============================================

    function handleTabChange(
        tab: SecurityCenterTab
    ) {
        if (tab === activeTab) {
            return
        }

        onTabChange(tab)
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5">

            {/* ======================================
                SECURITY CENTER HEADER
            ====================================== */}

            <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5">

                <div className="flex items-start gap-3">

                    <div className="shrink-0 rounded-xl border border-sky-500/20 bg-sky-500/10 p-3">

                        <Shield className="h-6 w-6 text-sky-400" />

                    </div>

                    <div className="min-w-0 flex-1">

                        <h2 className="text-lg font-semibold text-slate-100">
                            Security Center
                        </h2>

                        <p className="mt-1 text-sm leading-relaxed text-slate-400">
                            Correlate security alerts with corporate
                            network policies and supporting network
                            records during your investigation.
                        </p>

                    </div>

                </div>

                {/* ==================================
                    SECURITY CENTER NAVIGATION
                ================================== */}

                <nav
                    aria-label="Security Center navigation"
                    className="mt-5 grid grid-cols-1 gap-3 sm:grid-cols-2"
                >

                    {tabs.map(tab => {

                        const TabIcon = tab.icon

                        const isActive =
                            activeTab === tab.id

                        return (
                            <button
                                key={tab.id}
                                type="button"
                                aria-pressed={isActive}
                                onClick={() =>
                                    handleTabChange(tab.id)
                                }
                                className={`min-w-0 rounded-xl border p-4 text-left transition focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-sky-500 ${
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

                                        <TabIcon
                                            className={`h-5 w-5 ${tab.iconClassName}`}
                                        />

                                    </div>

                                    <div className="min-w-0 flex-1">

                                        <div className="flex flex-wrap items-center gap-2">

                                            <span
                                                className={`text-sm font-semibold ${
                                                    isActive
                                                        ? 'text-sky-300'
                                                        : 'text-slate-200'
                                                }`}
                                            >
                                                {tab.label}
                                            </span>

                                            <span
                                                className={`rounded-full px-2 py-0.5 text-xs font-semibold tabular-nums ${
                                                    isActive
                                                        ? 'bg-sky-500/20 text-sky-300'
                                                        : 'bg-slate-800 text-slate-400'
                                                }`}
                                            >
                                                {tab.count}
                                            </span>

                                        </div>

                                        <p className="mt-1.5 text-xs leading-relaxed text-slate-400">
                                            {tab.description}
                                        </p>

                                    </div>

                                </div>

                            </button>
                        )
                    })}

                </nav>

                {/* ==================================
                    INVESTIGATION NOTICE
                ================================== */}

                <div className="mt-4 flex items-start gap-2 rounded-lg border border-slate-700 bg-slate-950/50 p-3">

                    <Info className="mt-0.5 h-4 w-4 shrink-0 text-sky-400" />

                    <p className="text-xs leading-relaxed text-slate-400">
                        Security alerts and network policies provide
                        investigation context. Review the supporting
                        records before determining whether an alert
                        represents the reported incident.
                    </p>

                </div>

            </section>

            {/* ======================================
                SECURITY ALERTS
            ====================================== */}

            {activeTab === 'ALERTS' && (

                <SecurityAlerts
                    challenge={challenge}
                    filters={alertFilters}
                    activeAlertId={activeAlertId}
                    selectedAlertId={selectedAlertId}
                    evidenceLocked={evidenceLocked}
                    onFiltersChange={onAlertFiltersChange}
                    onInspectAlert={onInspectAlert}
                    onSelectAlert={onSelectAlert}
                    onInspectAsset={onInspectAsset}
                    onInspectConnection={onInspectConnection}
                    onInspectPacket={onInspectPacket}
                    onInspectPolicy={onInspectPolicy}
                />

            )}

            {/* ======================================
                NETWORK POLICIES
            ====================================== */}

            {activeTab === 'POLICIES' && (

                <NetworkPolicies
                    challenge={challenge}
                    filters={policyFilters}
                    activePolicyId={activePolicyId}
                    onFiltersChange={onPolicyFiltersChange}
                    onInspectPolicy={onInspectPolicy}
                    onInspectAlert={onInspectAlert}
                />

            )}

        </div>
    )
}

export default SecurityCenter
