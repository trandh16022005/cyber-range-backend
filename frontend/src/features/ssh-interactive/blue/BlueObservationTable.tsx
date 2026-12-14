import { useEffect, useState } from 'react'

import {
    ChevronLeft,
    ChevronRight,
    LoaderCircle,
    Search,
    RefreshCw,
} from 'lucide-react'

import type {
    SshAuthenticationOutcome,
    SshObservationPage,
    SshObservation,
    SshObservationQuery,
} from '../sshInteractive.types'

import {
    getSshObservations,
} from '../sshInteractiveService'

interface Props {
    sessionId: string
    enabled: boolean
    selectionEnabled: boolean
    selectedEvidence: SshObservation[]
    onToggleEvidence: (observation: SshObservation) => void
}

const outcomeStyles: Record<
    SshAuthenticationOutcome,
    string
> = {
    ACCEPTED: 'bg-emerald-50 text-emerald-700',
    FAILED: 'bg-red-50 text-red-700',
    DISCONNECTED: 'bg-slate-100 text-slate-700',
    DENIED: 'bg-amber-50 text-amber-700',
}

const outcomes: SshAuthenticationOutcome[] = [
    'ACCEPTED',
    'FAILED',
    'DISCONNECTED',
    'DENIED',
]

export default function BlueObservationTable({
    sessionId,
    enabled,
    selectionEnabled,
    selectedEvidence,
    onToggleEvidence,
}: Props) {
    const [account, setAccount] = useState('')
    const [source, setSource] = useState('')

    const [outcome, setOutcome] =
        useState<SshAuthenticationOutcome | ''>('')

    const [query, setQuery] =
        useState<SshObservationQuery>({
            page: 0,
            size: 50,
        })

    const [data, setData] =
        useState<SshObservationPage | null>(null)

    const [loading, setLoading] = useState(false)

    const [error, setError] =
        useState<string | null>(null)

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    useEffect(() => {
        const controller = new AbortController()

        if (!enabled) {
            setData(null)
            setLoading(false)
            setError(null)

            return () => controller.abort()
        }

        async function load() {
            setLoading(true)
            setError(null)
            setData(null)

            try {
                const result = await getSshObservations(
                    sessionId,
                    query,
                    controller.signal,
                )

                if (!controller.signal.aborted) {
                    setData(result)
                }
            } catch {
                if (!controller.signal.aborted) {
                    setError(
                        'Unable to load authentication observations.',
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

    }, [sessionId, enabled, query, refreshVersion])

    function search() {
        setQuery(previous => ({
            account: account.trim() || undefined,
            source: source.trim() || undefined,
            outcome: outcome || undefined,
            page: 0,
            size: previous.size ?? 50,
        }))
    }

    function reset() {
        setAccount('')
        setSource('')
        setOutcome('')

        setQuery({
            page: 0,
            size: 50,
        })
    }

    function changePage(page: number) {
        if (page < 0 || loading) return

        setQuery(previous => ({
            ...previous,
            page,
        }))
    }

    if (!enabled) {
        return (
            <section className="rounded-xl border bg-white p-6">
                <h3 className="font-semibold text-slate-900">
                    Authentication observations
                </h3>

                <p className="mt-2 text-sm text-slate-500">
                    Observation access is currently unavailable.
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
                            Authentication observations
                        </h3>

                        <p className="mt-1 text-xs text-slate-500">
                            Synthetic training records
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

                <form
                    onSubmit={event => {
                        event.preventDefault()
                        search()
                    }}
                    className="mt-5 grid gap-3 md:grid-cols-2 xl:grid-cols-4"
                >
                    <label className="space-y-1">
                        <span className="text-xs font-medium text-slate-600">
                            Account
                        </span>

                        <input
                            value={account}
                            maxLength={100}
                            onChange={event =>
                                setAccount(event.target.value)
                            }
                            placeholder="Account label"
                            className="w-full rounded-lg border px-3 py-2 text-sm"
                        />
                    </label>

                    <label className="space-y-1">
                        <span className="text-xs font-medium text-slate-600">
                            Source
                        </span>

                        <input
                            value={source}
                            maxLength={100}
                            onChange={event =>
                                setSource(event.target.value)
                            }
                            placeholder="Source label"
                            className="w-full rounded-lg border px-3 py-2 text-sm"
                        />
                    </label>

                    <label className="space-y-1">
                        <span className="text-xs font-medium text-slate-600">
                            Outcome
                        </span>

                        <select
                            value={outcome}
                            onChange={event =>
                                setOutcome(
                                    event.target.value as
                                        SshAuthenticationOutcome | '',
                                )
                            }
                            className="w-full rounded-lg border px-3 py-2 text-sm"
                        >
                            <option value="">
                                All outcomes
                            </option>

                            {outcomes.map(value => (
                                <option
                                    key={value}
                                    value={value}
                                >
                                    {value}
                                </option>
                            ))}
                        </select>
                    </label>

                    <div className="flex items-end gap-2">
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
                    </div>
                </form>
            </header>

            {loading && (
                <div className="flex items-center justify-center gap-2 p-10 text-sm text-slate-500">
                    <LoaderCircle
                        size={18}
                        className="animate-spin"
                    />
                    Loading observations...
                </div>
            )}

            {error && (
                <div
                    role="alert"
                    className="m-4 rounded-lg bg-red-50 p-4 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {!loading && !error && data && (
                <>
                    <div className="overflow-x-auto">
                        <table className="w-full text-left text-sm">
                            <thead className="bg-slate-50 text-xs text-slate-500">
                                <tr>
                                    <th className="px-4 py-3">
                                        Select
                                    </th>
                                    <th className="px-4 py-3">
                                        Observed at
                                    </th>

                                    <th className="px-4 py-3">
                                        Account
                                    </th>

                                    <th className="px-4 py-3">
                                        Source
                                    </th>

                                    <th className="px-4 py-3">
                                        Outcome
                                    </th>

                                    <th className="px-4 py-3">
                                        Evidence ID
                                    </th>
                                </tr>
                            </thead>

                            <tbody className="divide-y">
                                {data.observations.map(item => (
                                    <tr
                                        key={item.recordKey}
                                        className="hover:bg-slate-50"
                                    >
                                        <td className="px-4 py-3">
                                            <input
                                                type="checkbox"
                                                aria-label={`Select evidence ${item.recordKey}`}
                                                checked={selectedEvidence.some(
                                                    selected => selected.recordKey === item.recordKey,
                                                )}
                                                disabled={
                                                    !selectionEnabled ||
                                                    (
                                                        selectedEvidence.length >= 50 &&
                                                        !selectedEvidence.some(
                                                            selected => selected.recordKey === item.recordKey,
                                                        )
                                                    )
                                                }
                                                onChange={() =>
                                                    onToggleEvidence(item)
                                                }
                                                className="h-4 w-4 accent-blue-600"
                                            />
                                        </td>

                                        <td className="whitespace-nowrap px-4 py-3 text-slate-600">
                                            {new Date(
                                                item.observedAt,
                                            ).toLocaleString()}
                                        </td>

                                        <td className="px-4 py-3 font-medium text-slate-800">
                                            {item.accountLabel}
                                        </td>

                                        <td className="px-4 py-3 font-mono text-xs text-slate-600">
                                            {item.sourceLabel}
                                        </td>

                                        <td className="px-4 py-3">
                                            <span className={
                                                'rounded-full px-2 py-1 text-xs font-medium ' +
                                                outcomeStyles[item.outcome]
                                            }>
                                                {item.outcome}
                                            </span>
                                        </td>

                                        <td
                                            title={item.recordKey}
                                            className="px-4 py-3 font-mono text-xs text-slate-500"
                                        >
                                            {item.recordKey.slice(0, 8)}
                                        </td>
                                    </tr>
                                ))}

                                {data.observations.length === 0 && (
                                    <tr>
                                        <td
                                            colSpan={6}
                                            className="p-10 text-center text-slate-500"
                                        >
                                            No matching observations.
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                        </table>
                    </div>

                    <footer className="flex flex-wrap items-center justify-between gap-3 border-t p-4">
                        <p className="text-xs text-slate-500">
                            {data.totalElements.toLocaleString()}
                            {' matching records'}
                        </p>

                        <div className="flex items-center gap-3">
                            <select
                                aria-label="Page size"
                                value={query.size ?? 50}
                                onChange={event =>
                                    setQuery(previous => ({
                                        ...previous,
                                        page: 0,
                                        size: Number(
                                            event.target.value,
                                        ),
                                    }))
                                }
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
                                aria-label="Previous page"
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
                                aria-label="Next page"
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
