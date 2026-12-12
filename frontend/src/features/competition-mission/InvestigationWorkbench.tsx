import { useMemo, useState } from 'react'
import type { MissionDataset } from './mission.types'

interface Props {
    dataset: MissionDataset
}

function display(value: unknown): string {
    if (value === null || value === undefined) return '-'
    if (typeof value === 'object') return JSON.stringify(value)
    return String(value)
}

export default function InvestigationWorkbench({
    dataset,
}: Props) {
    const [query, setQuery] = useState('')
    const [field, setField] = useState('')
    const [mode, setMode] = useState<'LOG' | 'TABLE' | 'STATS'>('LOG')

    const columns = useMemo(
        () => Array.from(new Set(
            dataset.records.flatMap(record => Object.keys(record)),
        )),
        [dataset.records],
    )

    const filtered = useMemo(() => {
        const term = query.trim().toLowerCase()

        return dataset.records.filter(record => {
            if (!term) return true

            if (field) {
                return display(record[field])
                    .toLowerCase().includes(term)
            }

            return Object.values(record).some(value =>
                display(value).toLowerCase().includes(term),
            )
        })
    }, [dataset.records, query, field])

    const stats = useMemo(() => {
        const counts = new Map<string, number>()

        if (!field) return []

        for (const record of filtered) {
            const value = display(record[field])
            counts.set(value, (counts.get(value) ?? 0) + 1)
        }

        return Array.from(counts.entries())
            .sort((a, b) => b[1] - a[1])
    }, [filtered, field])

    function exportDataset() {
        const blob = new Blob(
            [JSON.stringify(filtered, null, 2)],
            { type: 'application/json' },
        )

        const url = URL.createObjectURL(blob)
        const anchor = document.createElement('a')

        anchor.href = url
        anchor.download = `${dataset.missionCode}-dataset.json`
        anchor.click()

        URL.revokeObjectURL(url)
    }

    const inputClass =
        'rounded-lg border border-slate-700 bg-slate-950 p-3 text-sm'

    return (
        <section className="space-y-4 rounded-xl border
            border-sky-800 bg-slate-950 p-4">

            <header>
                <h3 className="font-bold text-sky-300">
                    Security Investigation Workbench
                </h3>

                <p className="mt-1 text-xs text-slate-400">
                    Isolated simulated enterprise dataset
                </p>
            </header>

            <div className="grid gap-3 md:grid-cols-3">
                <div className="rounded-lg bg-slate-900 p-3">
                    <p className="text-xs text-slate-400">
                        TOTAL RECORDS
                    </p>
                    <strong>{dataset.records.length}</strong>
                </div>

                <div className="rounded-lg bg-slate-900 p-3">
                    <p className="text-xs text-slate-400">
                        MATCHING RECORDS
                    </p>
                    <strong>{filtered.length}</strong>
                </div>

                <div className="rounded-lg bg-slate-900 p-3">
                    <p className="text-xs text-slate-400">
                        DATA FIELDS
                    </p>
                    <strong>{columns.length}</strong>
                </div>
            </div>

            <div className="grid gap-2 md:grid-cols-2">
                <select
                    className={inputClass}
                    value={field}
                    onChange={event => setField(event.target.value)}
                >
                    <option value="">All fields</option>

                    {columns.map(column => (
                        <option key={column} value={column}>
                            {column}
                        </option>
                    ))}
                </select>

                <input
                    className={inputClass}
                    value={query}
                    onChange={event => setQuery(event.target.value)}
                    placeholder="Search records, values or identifiers"
                />
            </div>

            <div className="flex flex-wrap gap-2">
                {(['LOG', 'TABLE', 'STATS'] as const).map(item => (
                    <button
                        type="button"
                        key={item}
                        onClick={() => setMode(item)}
                        className={`rounded-lg px-4 py-2 text-sm ${
                            mode === item
                                ? 'bg-sky-700'
                                : 'bg-slate-800'
                        }`}
                    >
                        {item}
                    </button>
                ))}

                <button
                    type="button"
                    className="rounded-lg bg-slate-800 px-4 py-2 text-sm"
                    onClick={() => {
                        setQuery('')
                        setField('')
                    }}
                >
                    Clear filters
                </button>

                <button
                    type="button"
                    className="rounded-lg bg-slate-800 px-4 py-2 text-sm"
                    onClick={exportDataset}
                >
                    Export JSON
                </button>
            </div>

            {mode === 'LOG' && (
                <pre className="max-h-96 overflow-auto
                    whitespace-pre-wrap break-all rounded-lg
                    bg-black p-4 font-mono text-xs text-emerald-300">
                    {filtered.map(record =>
                        Object.entries(record)
                            .map(([key, value]) =>
                                `${key}=${display(value)}`,
                            ).join('  '),
                    ).join('\n\n') || 'No matching records'}
                </pre>
            )}

            {mode === 'TABLE' && (
                <div className="max-h-96 overflow-auto">
                    <table className="w-full text-left text-xs">
                        <thead className="bg-slate-800">
                            <tr>
                                {columns.map(column => (
                                    <th key={column} className="p-3">
                                        {column}
                                    </th>
                                ))}
                            </tr>
                        </thead>

                        <tbody>
                            {filtered.map((record, index) => (
                                <tr key={index}
                                    className="border-b border-slate-800">
                                    {columns.map(column => (
                                        <td key={column} className="p-3">
                                            {display(record[column])}
                                        </td>
                                    ))}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}

            {mode === 'STATS' && (
                <div className="space-y-3">
                    {!field && (
                        <p className="text-sm text-slate-400">
                            Select a field to calculate frequency.
                        </p>
                    )}

                    {stats.map(([value, count]) => (
                        <div key={value}>
                            <div className="flex justify-between
                                gap-3 text-xs">
                                <span className="break-all">{value}</span>
                                <strong>{count}</strong>
                            </div>

                            <div className="mt-1 h-2 rounded bg-slate-800">
                                <div
                                    className="h-full rounded bg-sky-500"
                                    style={{
                                        width: `${count /
                                            Math.max(filtered.length, 1)
                                            * 100}%`,
                                    }}
                                />
                            </div>
                        </div>
                    ))}
                </div>
            )}
        </section>
    )
}