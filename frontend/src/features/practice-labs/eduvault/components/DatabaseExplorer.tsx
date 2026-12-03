import { useEffect, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    Database,
    Table2,
    Search,
    Lock,
    Loader2,
    AlertCircle,
    ChevronLeft,
    ChevronRight,
    RefreshCw,
} from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultTableSchema,
    EduVaultTablePage,
    EduVaultDatabaseRecord,
} from '../eduvault.types'

function formatValue(value: unknown): string {
    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'object') {
        return JSON.stringify(value)
    }

    return String(value)
}

export default function DatabaseExplorer() {

    const [tables, setTables] =
        useState<EduVaultTableSchema[]>([])

    const [tableName, setTableName] = useState('')

    const [records, setRecords] =
        useState<EduVaultTablePage | null>(null)

    const [selectedRecord, setSelectedRecord] =
        useState<EduVaultDatabaseRecord | null>(null)

    const [view, setView] =
        useState<'records' | 'schema'>('records')

    const [searchInput, setSearchInput] = useState('')
    const [search, setSearch] = useState('')
    const [page, setPage] = useState(0)
    const [retry, setRetry] = useState(0)

    const [loadingTables, setLoadingTables] = useState(true)
    const [loadingRecords, setLoadingRecords] = useState(false)

    const [tableError, setTableError] =
        useState<string | null>(null)

    const [recordError, setRecordError] =
        useState<string | null>(null)

    const selectedTable = tables.find(
        table => table.tableName === tableName
    )

    useEffect(() => {
        let active = true

        async function loadTables() {
            setLoadingTables(true)
            setTableError(null)

            try {
                const result = await eduVaultService.getTables()

                if (!active) return

                setTables(result)

                setTableName(previous =>
                    result.some(table => table.tableName === previous)
                        ? previous
                        : result[0]?.tableName ?? ''
                )

            } catch {
                if (active) {
                    setTableError('Không thể tải danh sách bảng.')
                }
            } finally {
                if (active) setLoadingTables(false)
            }
        }

        void loadTables()

        return () => {
            active = false
        }
    }, [retry])

    useEffect(() => {
        if (!tableName || view !== 'records') return

        let active = true

        async function loadRecords() {
            setLoadingRecords(true)
            setRecordError(null)
            setRecords(null)
            setSelectedRecord(null)

            try {
                const result = await eduVaultService.getRecords(
                    tableName,
                    page,
                    20,
                    search
                )

                if (active) setRecords(result)

            } catch (error) {
                if (active) {
                    setRecordError(
                        isAxiosError(error) &&
                        error.response?.status === 429
                            ? 'Quá nhiều yêu cầu. Vui lòng thử lại sau.'
                            : 'Không thể tải bản ghi.'
                    )
                }
            } finally {
                if (active) setLoadingRecords(false)
            }
        }

        void loadRecords()

        return () => {
            active = false
        }
    }, [tableName, page, search, view, retry])

    function selectTable(name: string) {
        setTableName(name)
        setPage(0)
        setSearch('')
        setSearchInput('')
        setRecords(null)
        setSelectedRecord(null)
    }

    return (
        <section className="min-w-0 overflow-hidden rounded-xl
                            border border-slate-200 bg-white">

            <header className="flex flex-wrap items-center
                               justify-between gap-3 border-b
                               border-slate-200 p-5">

                <div className="flex items-center gap-3">
                    <Database size={25} className="text-blue-600" />

                    <div>
                        <h3 className="font-bold text-slate-900">
                            Database Explorer
                        </h3>

                        <p className="text-xs text-slate-500">
                            Virtual academic database
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    disabled={loadingTables || loadingRecords}
                    onClick={() => setRetry(value => value + 1)}
                    className="rounded-lg border border-slate-200
                               p-2 text-slate-600 disabled:opacity-50"
                    aria-label="Refresh database explorer"
                >
                    <RefreshCw size={17} />
                </button>
            </header>

            {tableError && (
                <div role="alert" className="p-4 text-sm text-red-700">
                    {tableError}
                </div>
            )}

            {loadingTables ? (
                <div className="flex justify-center p-12">
                    <Loader2 className="animate-spin text-blue-600" />
                </div>
            ) : (
                <div className="grid min-w-0
                                lg:grid-cols-[200px_minmax(0,1fr)]">

                    <aside className="border-b border-slate-200
                                      bg-slate-50 p-3 lg:border-b-0
                                      lg:border-r">

                        <p className="mb-3 px-2 text-xs font-semibold
                                      uppercase text-slate-500">
                            Tables ({tables.length})
                        </p>

                        <div className="space-y-1">
                            {tables.map(table => (
                                <button
                                    key={table.tableName}
                                    type="button"
                                    aria-pressed={tableName === table.tableName}
                                    onClick={() => selectTable(table.tableName)}
                                    className={`flex w-full items-center
                                        gap-2 rounded-lg px-3 py-2
                                        text-left text-xs
                                        ${tableName === table.tableName
                                        ? 'bg-blue-100 text-blue-800'
                                        : 'text-slate-600 hover:bg-slate-200'
                                    }`}
                                >
                                    <Table2 size={15} className="shrink-0" />

                                    <span className="break-all">
                                        {table.tableName}
                                    </span>
                                </button>
                            ))}
                        </div>
                    </aside>

                    <div className="min-w-0 space-y-4 p-4">

                        {!selectedTable ? (
                            <p className="text-sm text-slate-500">
                                Không có bảng khả dụng.
                            </p>
                        ) : (
                            <>
                                <div>
                                    <h4 className="font-semibold text-slate-900">
                                        {selectedTable.displayName}
                                    </h4>

                                    <p className="mt-1 text-xs text-slate-500">
                                        {selectedTable.description}
                                    </p>

                                    <p className="mt-2 flex items-center
                                                  gap-2 text-xs text-slate-500">
                                        <Lock size={13} />
                                        {selectedTable.recordCount} records
                                        {' · Read-only'}
                                    </p>
                                </div>

                                <div className="flex gap-2 border-b
                                                border-slate-200">
                                    {(['records', 'schema'] as const)
                                        .map(item => (
                                            <button
                                                key={item}
                                                type="button"
                                                aria-pressed={view === item}
                                                onClick={() => setView(item)}
                                                className={`border-b-2 px-4 py-2
                                                    text-sm font-medium capitalize
                                                    ${view === item
                                                    ? 'border-blue-600 text-blue-700'
                                                    : 'border-transparent text-slate-500'
                                                }`}
                                            >
                                                {item}
                                            </button>
                                        ))}
                                </div>

                                {view === 'schema' ? (
                                    <div className="overflow-x-auto">
                                        <table className="w-full text-left text-xs">
                                            <thead className="bg-slate-50">
                                            <tr>
                                                {['Column', 'Type', 'Primary Key', 'Classification']
                                                    .map(label => (
                                                        <th key={label} className="p-3">
                                                            {label}
                                                        </th>
                                                    ))}
                                            </tr>
                                            </thead>

                                            <tbody>
                                            {selectedTable.columns.map(column => (
                                                <tr
                                                    key={column.name}
                                                    className="border-b border-slate-100"
                                                >
                                                    <td className="p-3 font-mono">
                                                        {column.name}
                                                    </td>
                                                    <td className="p-3">
                                                        {column.dataType}
                                                    </td>
                                                    <td className="p-3">
                                                        {column.primaryKey ? 'Yes' : 'No'}
                                                    </td>
                                                    <td className="p-3">
                                                        {column.classification}
                                                    </td>
                                                </tr>
                                            ))}
                                            </tbody>
                                        </table>
                                    </div>
                                ) : (
                                    <>
                                        <form
                                            className="flex gap-2"
                                            onSubmit={event => {
                                                event.preventDefault()
                                                setPage(0)
                                                setSearch(searchInput.trim())
                                            }}
                                        >
                                            <input
                                                value={searchInput}
                                                onChange={event =>
                                                    setSearchInput(event.target.value)
                                                }
                                                maxLength={200}
                                                placeholder="Search records..."
                                                aria-label="Search records"
                                                className="min-w-0 flex-1 rounded-lg
                                                           border border-slate-200
                                                           px-3 py-2 text-sm"
                                            />

                                            <button
                                                type="submit"
                                                disabled={loadingRecords}
                                                className="flex items-center gap-2
                                                           rounded-lg bg-blue-600
                                                           px-3 py-2 text-sm text-white
                                                           disabled:opacity-50"
                                            >
                                                <Search size={16} />
                                                Search
                                            </button>
                                        </form>

                                        {recordError && (
                                            <div role="alert"
                                                 className="flex gap-2 text-sm text-red-700">
                                                <AlertCircle size={18} />
                                                {recordError}
                                            </div>
                                        )}

                                        {loadingRecords && (
                                            <div className="flex justify-center p-8">
                                                <Loader2 className="animate-spin text-blue-600" />
                                            </div>
                                        )}

                                        {!loadingRecords && records && (
                                            <>
                                                <div className="overflow-x-auto
                                                                rounded-lg border
                                                                border-slate-200">

                                                    <table className="w-full whitespace-nowrap
                                                                      text-left text-xs">
                                                        <thead className="bg-slate-50">
                                                        <tr>
                                                            {selectedTable.columns.map(column => (
                                                                <th key={column.name}
                                                                    className="p-3 font-medium">
                                                                    {column.name}
                                                                </th>
                                                            ))}
                                                            <th className="p-3">Details</th>
                                                        </tr>
                                                        </thead>

                                                        <tbody>
                                                        {records.records.map((record, index) => (
                                                            <tr
                                                                key={index}
                                                                className="border-t border-slate-100
                                                                               hover:bg-slate-50"
                                                            >
                                                                {selectedTable.columns.map(column => (
                                                                    <td
                                                                        key={column.name}
                                                                        className="max-w-56 truncate p-3"
                                                                    >
                                                                        {formatValue(record[column.name])}
                                                                    </td>
                                                                ))}

                                                                <td className="p-3">
                                                                    <button
                                                                        type="button"
                                                                        onClick={() => setSelectedRecord(record)}
                                                                        className="font-medium text-blue-700"
                                                                    >
                                                                        View
                                                                    </button>
                                                                </td>
                                                            </tr>
                                                        ))}
                                                        </tbody>
                                                    </table>

                                                    {records.records.length === 0 && (
                                                        <p className="p-8 text-center
                                                                      text-sm text-slate-500">
                                                            No records found.
                                                        </p>
                                                    )}
                                                </div>

                                                <div className="flex flex-wrap items-center
                                                                justify-between gap-3">
                                                    <p className="text-xs text-slate-500">
                                                        {records.totalElements} records
                                                        {' · Page '}
                                                        {records.totalPages === 0 ? 0 : page + 1}
                                                        /{records.totalPages}
                                                    </p>

                                                    <div className="flex gap-2">
                                                        <button
                                                            type="button"
                                                            aria-label="Previous page"
                                                            disabled={page === 0}
                                                            onClick={() => setPage(value => value - 1)}
                                                            className="rounded-lg border
                                                                       border-slate-200 p-2
                                                                       disabled:opacity-40"
                                                        >
                                                            <ChevronLeft size={16} />
                                                        </button>

                                                        <button
                                                            type="button"
                                                            aria-label="Next page"
                                                            disabled={page + 1 >= records.totalPages}
                                                            onClick={() => setPage(value => value + 1)}
                                                            className="rounded-lg border
                                                                       border-slate-200 p-2
                                                                       disabled:opacity-40"
                                                        >
                                                            <ChevronRight size={16} />
                                                        </button>
                                                    </div>
                                                </div>
                                            </>
                                        )}

                                        {selectedRecord && (
                                            <div className="rounded-lg border
                                                            border-blue-200 bg-blue-50 p-4">
                                                <div className="flex items-center
                                                                justify-between">
                                                    <h4 className="font-semibold text-blue-900">
                                                        Record Details
                                                    </h4>

                                                    <button
                                                        type="button"
                                                        onClick={() => setSelectedRecord(null)}
                                                        className="text-xs text-blue-700"
                                                    >
                                                        Close
                                                    </button>
                                                </div>

                                                <dl className="mt-3 space-y-2">
                                                    {Object.entries(selectedRecord)
                                                        .map(([key, value]) => (
                                                            <div
                                                                key={key}
                                                                className="grid gap-1 border-b
                                                                           border-blue-100 pb-2
                                                                           text-xs sm:grid-cols-2"
                                                            >
                                                                <dt className="font-mono text-slate-600">
                                                                    {key}
                                                                </dt>

                                                                <dd className="break-all text-slate-900">
                                                                    {formatValue(value)}
                                                                </dd>
                                                            </div>
                                                        ))}
                                                </dl>
                                            </div>
                                        )}
                                    </>
                                )}
                            </>
                        )}
                    </div>
                </div>
            )}
        </section>
    )
}
