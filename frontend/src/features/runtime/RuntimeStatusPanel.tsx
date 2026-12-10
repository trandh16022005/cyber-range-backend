import {
    Activity,
    RefreshCw,
} from 'lucide-react'

import { useAuth } from '../auth/AuthContext'
import { useRuntimeStatus } from './useRuntimeStatus'

interface StatusIndicatorProps {
    label: string
    value: string
}

function StatusIndicator({
    label,
    value,
}: StatusIndicatorProps) {

    const color =
        value === 'READY' || value === 'AVAILABLE'
            ? 'text-emerald-400'
            : value === 'FAILED'
                ? 'text-red-400'
                : value === 'UNAVAILABLE' ||
                  value === 'DEGRADED' ||
                  value === 'CONNECTION ERROR'
                    ? 'text-amber-400'
                    : 'text-slate-400'

    return (
        <div>
            <p className="text-xs text-slate-400">
                {label}
            </p>

            <div className={`mt-1 flex items-center gap-2 text-xs font-semibold ${color}`}>
                <span
                    aria-hidden="true"
                    className="h-2 w-2 shrink-0 rounded-full bg-current"
                />
                <span>{value}</span>
            </div>
        </div>
    )
}

function formatCheckedAt(
    value?: string | null,
): string {

    if (!value) {
        return 'Not checked yet'
    }

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) {
        return 'Unknown'
    }

    return date.toLocaleString()
}

export default function RuntimeStatusPanel() {

    const { role, isAuthenticated } = useAuth()

    const {
        status,
        loading,
        refreshing,
        requestPending,
        error,
        refresh,
    } = useRuntimeStatus(isAuthenticated)

    const canRefresh =
        (role === 'ADMIN' || role === 'INSTRUCTOR') &&
        status?.managed === true &&
        status.manualRefreshAvailable

    const applicationStatus =
        loading
            ? 'LOADING'
            : error
                ? 'UNKNOWN'
                : status?.managed === false
                    ? 'UNMANAGED'
                    : status?.runtimeStatus ?? 'UNKNOWN'

    const environmentStatus =
        loading
            ? 'CHECKING'
            : error
                ? 'UNKNOWN'
                : status?.managed === false
                    ? 'NOT MONITORED'
                    : status?.trainingEnvironmentStatus ?? 'UNKNOWN'

    if (!isAuthenticated) {
        return null
    }

    return (
        <section
            aria-label="System Runtime"
            className="mx-4 mb-4 space-y-3 rounded-xl border border-slate-700 bg-slate-950/60 p-3"
        >
            <div className="flex items-center gap-2">
                <Activity
                    size={17}
                    className="shrink-0 text-cyan-400"
                    aria-hidden="true"
                />

                <h2 className="text-sm font-semibold text-slate-200">
                    System Runtime
                </h2>
            </div>

            <div
                aria-live="polite"
                className="space-y-3 border-t border-slate-700 pt-3"
            >
                <StatusIndicator
                    label="Application"
                    value={applicationStatus}
                />

                <StatusIndicator
                    label="Training Environment"
                    value={environmentStatus}
                />

                {error && (
                    <p
                        role="alert"
                        className="break-words rounded-md bg-amber-500/10 p-2 text-xs text-amber-300"
                    >
                        {error}
                    </p>
                )}

                {!error && status?.managed === false && (
                    <p className="text-xs leading-relaxed text-slate-400">
                        Managed runtime monitoring is disabled.
                    </p>
                )}

                {!error &&
                    status?.managed &&
                    status.trainingEnvironmentStatus === 'UNAVAILABLE' && (
                        <p className="rounded-md bg-amber-500/10 p-2 text-xs leading-relaxed text-amber-300">
                            Training environment is currently unavailable.
                            Independent Practice Labs are not disabled by this status.
                        </p>
                    )}

                {!error &&
                    status?.managed &&
                    status.trainingEnvironmentStatus === 'AVAILABLE' && (
                        <p className="text-xs leading-relaxed text-slate-400">
                            Environment prerequisites are available.
                        </p>
                    )}

                {!error && status?.managed && (
                    <div className="space-y-1 text-xs text-slate-500">
                        <p>
                            Last checked:
                        </p>

                        <p className="break-words text-slate-400">
                            {formatCheckedAt(
                                status.trainingEnvironmentCheckedAt,
                            )}
                        </p>

                        <p>
                            Monitoring: {status.monitoringIntervalSeconds}s
                        </p>
                    </div>
                )}
            </div>

            {canRefresh && (
                <button
                    type="button"
                    disabled={loading || refreshing || requestPending}
                    onClick={() => void refresh()}
                    className="flex w-full items-center justify-center gap-2 rounded-md border border-slate-600 px-2 py-2 text-xs font-medium text-slate-300 transition hover:bg-slate-800 hover:text-white disabled:cursor-not-allowed disabled:opacity-50"
                >
                    <RefreshCw
                        size={14}
                        aria-hidden="true"
                        className={refreshing ? 'animate-spin' : ''}
                    />

                    {refreshing ? 'Checking...' : 'Refresh Status'}
                </button>
            )}

            {role === 'STUDENT' && (
                <p className="text-xs text-slate-500">
                    Read-only monitoring
                </p>
            )}
        </section>
    )
}