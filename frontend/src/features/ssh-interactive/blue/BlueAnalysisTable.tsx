import { useEffect, useState } from 'react'

import {
    Users,
    Network,
    Search,
    RefreshCw,
    ChevronLeft,
    ChevronRight,
    LoaderCircle,
} from 'lucide-react'

import type {
    SshAnalysisDimension,
    SshAnalysisQuery,
    SshAnalysisResponse,
} from '../sshInteractive.types'

import {
    getSshAccountAnalysis,
    getSshSourceAnalysis,
} from '../sshInteractiveService'

interface Props {
    sessionId: string
    enabled: boolean
}

function formatDate(value: string | null): string {
    if (!value) return '--'

    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? '--'
        : date.toLocaleString()
}

function formatNumber(value: number): string {
    return value.toLocaleString()
}

export default function BlueAnalysisTable({
    sessionId,
    enabled,
}: Props) {
    const [dimension, setDimension] =
        useState<SshAnalysisDimension>('ACCOUNT')

    const [searchText, setSearchText] =
        useState('')

    const [query, setQuery] =
        useState<SshAnalysisQuery>({
            page: 0,
            size: 25,
        })

    const [data, setData] =
        useState<SshAnalysisResponse | null>(null)

    const [loading, setLoading] =
        useState(false)

    const [error, setError] =
        useState<string | null>(null)

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const accountMode = dimension === 'ACCOUNT'

    useEffect(() => {
        const controller = new AbortController()

        if (!enabled) {
            setData(null)
            setError(null)
            setLoading(false)

            return () => controller.abort()
        }

        async function load() {
            setLoading(true)
            setError(null)
            setData(null)

            try {
                const fetchAnalysis =
                    dimension === 'ACCOUNT'
                        ? getSshAccountAnalysis
                        : getSshSourceAnalysis

                const result = await fetchAnalysis(
                    sessionId,
                    query,
                    controller.signal,
                )

                if (controller.signal.aborted) {
                    return
                }

                if (
                    result.sessionId !== sessionId ||
                    result.dimension !== dimension ||
                    !result.simulated
                ) {
                    throw new Error(
                        'Unexpected analysis response.',
                    )
                }

                setData(result)

            } catch {
                if (!controller.signal.aborted) {
                    setError(
                        'Unable to load analysis data.',
                    )
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()

    }, [
        sessionId,
        enabled,
        dimension,
        query,
        refreshVersion,
    ])

    function changeDimension(
        next: SshAnalysisDimension,
    ) {
        if (next === dimension) return

        setData(null)
        setError(null)
        setDimension(next)
        setSearchText('')

        setQuery(previous => ({
            page: 0,
            size: previous.size ?? 25,
        }))
    }

    function search() {
        setData(null)

        setQuery(previous => ({
            ...previous,
            search: searchText.trim() || undefined,
            page: 0,
        }))
    }

    function reset() {
        setData(null)
        setSearchText('')

        setQuery({
            page: 0,
            size: 25,
        })
    }

    function changePage(page: number) {
        if (page < 0 || loading) return

        setData(null)

        setQuery(previous => ({
            ...previous,
            page,
        }))
    }

    if (!enabled) {
        return (
            <section className="rounded-xl border bg-white p-5">
                <h3 className="font-semibold text-slate-900">
                    Account and source analysis
                </h3>

                <p className="mt-2 text-sm text-slate-500">
                    Analysis access is currently unavailable.
                </p>
            </section>
        )
    }

    return (
        <section className="overflow-hidden rounded-xl border bg-white">
            <header className="border-b p-5">
                <div className="flex flex-wrap items-center justify-between gap-3">
                    <div>
                        <h3 className="text-lg font-semibold text-slate-900">
                            Account and Source Analysis
                        </h3>

                        <p className="mt-1 text-xs text-slate-500">
                            Aggregated synthetic authentication observations
                        </p>
                    </div>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={() =>
                            setRefreshVersion(value => value + 1)
                        }
                        className="inline-flex items-center gap-2 rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                    >
                        <RefreshCw size={15} />
                        Refresh
                    </button>
                </div>

                {/* ANALYSIS DIMENSION */}

                <div
                    role="group"
                    aria-label="Analysis dimension"
                    className="mt-5 flex flex-wrap gap-2"
                >
                    <button
                        type="button"
                        aria-pressed={accountMode}
                        onClick={() =>
                            changeDimension('ACCOUNT')
                        }
                        className={
                            'inline-flex items-center gap-2 rounded-lg border px-4 py-2 text-sm font-medium ' +
                            (accountMode
                                ? 'border-blue-600 bg-blue-600 text-white'
                                : 'text-slate-600 hover:bg-slate-50')
                        }
                    >
                        <Users size={17} />
                        Accounts
                    </button>

                    <button
                        type="button"
                        aria-pressed={!accountMode}
                        onClick={() =>
                            changeDimension('SOURCE')
                        }
                        className={
                            'inline-flex items-center gap-2 rounded-lg border px-4 py-2 text-sm font-medium ' +
                            (!accountMode
                                ? 'border-blue-600 bg-blue-600 text-white'
                                : 'text-slate-600 hover:bg-slate-50')
                        }
                    >
                        <Network size={17} />
                        Sources
                    </button>
                </div>

                {/* SEARCH */}

                <form
                    onSubmit={event => {
                        event.preventDefault()
                        search()
                    }}
                    className="mt-4 flex flex-wrap items-center gap-2"
                >
                    <input
                        aria-label={
                            accountMode
                                ? 'Search account'
                                : 'Search source'
                        }
                        value={searchText}
                        maxLength={100}
                        onChange={event =>
                            setSearchText(event.target.value)
                        }
                        placeholder={
                            accountMode
                                ? 'Search account label'
                                : 'Search source label'
                        }
                        className="min-w-48 flex-1 rounded-lg border px-3 py-2 text-sm"
                    />

                    <button
                        type="submit"
                        disabled={loading}
                        className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white disabled:opacity-40"
                    >
                        <Search size={15} />
                        Search
                    </button>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={reset}
                        className="rounded-lg border px-4 py-2 text-sm disabled:opacity-40"
                    >
                        Reset
                    </button>
                </form>

                <p className="mt-4 rounded-lg bg-slate-50 p-3 text-xs leading-5 text-slate-600">
                    Authentication counts are descriptive
                    statistics. They do not independently establish
                    whether an incident has occurred.
                </p>
            </header>

            {/* LOADING STATE */}

            {loading && (
                <div className="flex items-center justify-center gap-2 p-10 text-sm text-slate-500">
                    <LoaderCircle
                        size={18}
                        className="animate-spin"
                    />
                    Loading analysis...
                </div>
            )}

            {/* ERROR STATE */}

            {error && (
                <div
                    role="alert"
                    className="m-4 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700"
                >
                    <p>{error}</p>

                    <button
                        type="button"
                        onClick={() =>
                            setRefreshVersion(value => value + 1)
                        }
                        className="mt-3 rounded-lg border border-red-200 bg-white px-3 py-2 text-xs"
                    >
                        Retry
                    </button>
                </div>
            )}

            {/* ANALYSIS TABLE */}

            {!loading && !error && data && (
                <>
                    <div className="overflow-x-auto">
                        <table className="w-full whitespace-nowrap text-left text-sm">
                            <thead className="bg-slate-50 text-xs text-slate-500">
                                <tr>
                                    <th className="px-4 py-3">
                                        {accountMode
                                            ? 'Account'
                                            : 'Source'}
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        Total
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        Accepted
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        Failed
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        Disconnected
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        Denied
                                    </th>

                                    <th className="px-4 py-3 text-right">
                                        {accountMode
                                            ? 'Distinct sources'
                                            : 'Distinct accounts'}
                                    </th>

                                    <th className="px-4 py-3">
                                        First observed
                                    </th>

                                    <th className="px-4 py-3">
                                        Last observed
                                    </th>
                                </tr>
                            </thead>

                            <tbody className="divide-y">
                                {data.items.map(item => (
                                    <tr
                                        key={item.label}
                                        className="hover:bg-slate-50"
                                    >
                                        <td className="px-4 py-3 font-medium text-slate-800">
                                            {item.label}
                                        </td>

                                        <td className="px-4 py-3 text-right font-semibold tabular-nums">
                                            {formatNumber(
                                                item.totalObservations,
                                            )}
                                        </td>

                                        <td className="px-4 py-3 text-right tabular-nums text-slate-700">
                                            {formatNumber(item.accepted)}
                                        </td>

                                        <td className="px-4 py-3 text-right tabular-nums text-slate-700">
                                            {formatNumber(item.failed)}
                                        </td>

                                        <td className="px-4 py-3 text-right tabular-nums text-slate-700">
                                            {formatNumber(item.disconnected)}
                                        </td>

                                        <td className="px-4 py-3 text-right tabular-nums text-slate-700">
                                            {formatNumber(item.denied)}
                                        </td>

                                        <td className="px-4 py-3 text-right tabular-nums text-slate-700">
                                            {formatNumber(
                                                item.distinctRelatedIdentities,
                                            )}
                                        </td>

                                        <td className="px-4 py-3 text-xs text-slate-500">
                                            {formatDate(
                                                item.firstObservedAt,
                                            )}
                                        </td>

                                        <td className="px-4 py-3 text-xs text-slate-500">
                                            {formatDate(
                                                item.lastObservedAt,
                                            )}
                                        </td>
                                    </tr>
                                ))}

                                {data.items.length === 0 && (
                                    <tr>
                                        <td
                                            colSpan={9}
                                            className="p-10 text-center text-slate-500"
                                        >
                                            No matching records.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>

                    {/* PAGINATION */}

                    <footer className="flex flex-wrap items-center justify-between gap-3 border-t p-4">
                        <div>
                            <p className="text-xs text-slate-600">
                                {formatNumber(data.totalElements)}
                                {' '}
                                {accountMode
                                    ? 'matching accounts'
                                    : 'matching sources'}
                            </p>

                            <p className="mt-1 text-xs text-slate-400">
                                Updated: {formatDate(data.serverTime)}
                            </p>
                        </div>

                        <div className="flex items-center gap-3">
                            <select
                                aria-label="Analysis page size"
                                value={query.size ?? 25}
                                onChange={event => {
                                    setData(null)

                                    setQuery(previous => ({
                                        ...previous,
                                        page: 0,
                                        size: Number(
                                            event.target.value,
                                        ),
                                    }))
                                }}
                                className="rounded-lg border px-2 py-1 text-sm"
                            >
                                {[25, 50, 100, 200].map(size => (
                                    <option
                                        key={size}
                                        value={size}
                                    >
                                        {size} / page
                                    </option>
                                ))}
                            </select>

                            <button
                                type="button"
                                aria-label="Previous analysis page"
                                disabled={loading || data.page === 0}
                                onClick={() =>
                                    changePage(data.page - 1)
                                }
                                className="rounded-lg border p-2 disabled:opacity-30"
                            >
                                <ChevronLeft size={16} />
                            </button>

                            <span className="text-xs text-slate-600">
                                Page
                                {' '}
                                {data.totalPages === 0
                                    ? 0
                                    : data.page + 1}
                                {' / '}
                                {data.totalPages}
                            </span>

                            <button
                                type="button"
                                aria-label="Next analysis page"
                                disabled={loading || !data.hasNext}
                                onClick={() =>
                                    changePage(data.page + 1)
                                }
                                className="rounded-lg border p-2 disabled:opacity-30"
                            >
                                <ChevronRight size={16} />
                            </button>
                        </div>
                    </footer>
                </>
            )}
        </section>
    )
}
