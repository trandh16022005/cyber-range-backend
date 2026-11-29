import { useMemo, useState } from 'react'

import {
    Activity,
    Search,
    ArrowUpRight,
    ArrowDownLeft,
    CheckCircle2,
    FileText,
    Clock,
    Info,
    ListFilter,
    MousePointer2,
} from 'lucide-react'

import type { HttpRecord } from '../xss.types'

interface HttpInspectorProps {
    records: HttpRecord[]
    selectedRecordId: string
    onSelectRecord: (recordId: string) => void
}

// ==================================================
// HTTP STATUS STYLES
// ==================================================

function getStatusStyle(statusCode: number): string {

    if (statusCode >= 200 && statusCode < 300) {
        return 'bg-green-100 text-green-700'
    }

    if (statusCode >= 300 && statusCode < 400) {
        return 'bg-blue-100 text-blue-700'
    }

    if (statusCode >= 400 && statusCode < 500) {
        return 'bg-amber-100 text-amber-700'
    }

    if (statusCode >= 500) {
        return 'bg-red-100 text-red-700'
    }

    return 'bg-slate-100 text-slate-600'
}

// ==================================================
// HTTP METHOD STYLES
// ==================================================

function getMethodStyle(method: string): string {

    switch (method.toUpperCase()) {

        case 'GET':
            return 'bg-blue-50 text-blue-700'

        case 'POST':
            return 'bg-green-50 text-green-700'

        case 'PUT':
        case 'PATCH':
            return 'bg-amber-50 text-amber-700'

        case 'DELETE':
            return 'bg-red-50 text-red-700'

        default:
            return 'bg-slate-100 text-slate-600'
    }
}

// ==================================================
// HTTP INSPECTOR
// ==================================================

function HttpInspector({
                           records,
                           selectedRecordId,
                           onSelectRecord,
                       }: HttpInspectorProps) {

    const [search, setSearch] = useState('')

    const [methodFilter, setMethodFilter] =
        useState('ALL')

    const [statusFilter, setStatusFilter] =
        useState('ALL')

    const [activeRecordId, setActiveRecordId] =
        useState<string | null>(null)

    // ==================================================
    // FILTER OPTIONS
    // ==================================================

    const methods = useMemo(
        () => Array.from(
            new Set(records.map(record => record.method))
        ).sort(),
        [records]
    )

    const statusCodes = useMemo(
        () => Array.from(
            new Set(records.map(record => record.statusCode))
        ).sort((a, b) => a - b),
        [records]
    )

    // ==================================================
    // FILTER HTTP RECORDS
    // ==================================================

    const filteredRecords = useMemo(() => {

        const keyword = search.trim().toLowerCase()

        return records.filter(record => {

            const matchesSearch =
                !keyword ||
                record.id.toLowerCase().includes(keyword) ||
                record.path.toLowerCase().includes(keyword) ||
                record.method.toLowerCase().includes(keyword) ||
                record.request.toLowerCase().includes(keyword) ||
                record.response.toLowerCase().includes(keyword)

            const matchesMethod =
                methodFilter === 'ALL' ||
                record.method === methodFilter

            const matchesStatus =
                statusFilter === 'ALL' ||
                String(record.statusCode) === statusFilter

            return (
                matchesSearch &&
                matchesMethod &&
                matchesStatus
            )
        })

    }, [
        records,
        search,
        methodFilter,
        statusFilter,
    ])

    const activeRecord =
        filteredRecords.find(
            record => record.id === activeRecordId
        ) ??
        filteredRecords[0] ??
        null

    function handleClearFilters() {
        setSearch('')
        setMethodFilter('ALL')
        setStatusFilter('ALL')
    }

    return (
        <div className="space-y-5">

            {/* Inspector header */}
            <section
                className="rounded-xl border
                           border-slate-200 bg-white p-5"
            >
                <div className="flex items-start gap-4">

                    <div className="rounded-xl bg-blue-50 p-3">
                        <Activity
                            size={26}
                            className="text-blue-600"
                        />
                    </div>

                    <div className="min-w-0">

                        <h2
                            className="text-xl font-bold
                                       text-slate-800"
                        >
                            HTTP Inspector
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Examine recorded HTTP requests and
                            responses from the TechStore application.
                            Identify relevant evidence for your
                            security investigation.
                        </p>

                    </div>

                </div>

                <div
                    className="mt-4 flex items-start gap-3
                               rounded-lg bg-blue-50 p-3"
                >
                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-blue-600"
                    />

                    <p className="text-xs leading-relaxed text-blue-700">
                        These are historical training records.
                        Inspecting a record does not send a new
                        HTTP request to the application.
                    </p>
                </div>

            </section>

            {/* Search and filters */}
            <section
                className="rounded-xl border
                           border-slate-200 bg-white p-4"
            >
                <div
                    className="grid gap-3
                               lg:grid-cols-[minmax(0,1fr)_150px_150px_auto]"
                >

                    <div className="relative">

                        <Search
                            size={18}
                            className="pointer-events-none
                                       absolute left-3 top-1/2
                                       -translate-y-1/2
                                       text-slate-400"
                        />

                        <input
                            type="search"
                            aria-label="Search HTTP records"
                            value={search}
                            onChange={event =>
                                setSearch(event.target.value)
                            }
                            placeholder="Search HTTP records..."
                            className="w-full rounded-lg border
                                       border-slate-200 py-2.5
                                       pl-10 pr-3 text-sm
                                       outline-none
                                       focus:border-blue-500
                                       focus:ring-1 focus:ring-blue-500"
                        />

                    </div>

                    {/* Method filter */}
                    <select
                        aria-label="Filter HTTP method"
                        value={methodFilter}
                        onChange={event =>
                            setMethodFilter(event.target.value)
                        }
                        className="rounded-lg border
                                   border-slate-200 bg-white
                                   px-3 py-2.5 text-sm
                                   text-slate-700"
                    >
                        <option value="ALL">
                            All Methods
                        </option>

                        {methods.map(method => (
                            <option
                                key={method}
                                value={method}
                            >
                                {method}
                            </option>
                        ))}
                    </select>

                    {/* Status filter */}
                    <select
                        aria-label="Filter HTTP status"
                        value={statusFilter}
                        onChange={event =>
                            setStatusFilter(event.target.value)
                        }
                        className="rounded-lg border
                                   border-slate-200 bg-white
                                   px-3 py-2.5 text-sm
                                   text-slate-700"
                    >
                        <option value="ALL">
                            All Status
                        </option>

                        {statusCodes.map(statusCode => (
                            <option
                                key={statusCode}
                                value={String(statusCode)}
                            >
                                {statusCode}
                            </option>
                        ))}
                    </select>

                    <button
                        type="button"
                        onClick={handleClearFilters}
                        className="inline-flex items-center
                                   justify-center gap-2
                                   rounded-lg border
                                   border-slate-200 px-4 py-2.5
                                   text-sm font-medium
                                   text-slate-600
                                   hover:bg-slate-50"
                    >
                        <ListFilter size={16} />

                        Clear
                    </button>

                </div>

                <p
                    aria-live="polite"
                    className="mt-3 text-xs text-slate-500"
                >
                    Showing {filteredRecords.length} of{' '}
                    {records.length} HTTP records
                </p>

            </section>

            {/* HTTP history table */}
            <section
                className="overflow-hidden rounded-xl
                           border border-slate-200 bg-white"
            >

                <header
                    className="flex items-center gap-2
                               border-b border-slate-200
                               bg-slate-50 px-5 py-4"
                >
                    <FileText
                        size={19}
                        className="text-slate-500"
                    />

                    <h3 className="font-semibold text-slate-800">
                        HTTP History
                    </h3>
                </header>

                <div className="max-h-96 overflow-auto">

                    <table className="w-full text-left text-sm">

                        <thead
                            className="sticky top-0 z-10
                                       bg-slate-100
                                       text-xs uppercase
                                       text-slate-500"
                        >
                        <tr>
                            <th className="px-4 py-3">
                                ID
                            </th>

                            <th className="px-4 py-3">
                                Method
                            </th>

                            <th className="px-4 py-3">
                                Path
                            </th>

                            <th className="px-4 py-3">
                                Status
                            </th>

                            <th className="px-4 py-3">
                                Timestamp
                            </th>
                        </tr>
                        </thead>

                        <tbody
                            className="divide-y divide-slate-100"
                        >

                        {filteredRecords.map(record => {

                            const isActive =
                                activeRecord?.id === record.id

                            const isEvidence =
                                selectedRecordId === record.id

                            return (
                                <tr
                                    key={record.id}
                                    className={`transition-colors
                                            ${
                                        isActive
                                            ? 'bg-blue-50'
                                            : 'hover:bg-slate-50'
                                    }`}
                                >

                                    <td className="px-4 py-3">

                                        <button
                                            type="button"
                                            aria-pressed={isActive}
                                            onClick={() =>
                                                setActiveRecordId(
                                                    record.id
                                                )
                                            }
                                            className="inline-flex
                                                           items-center
                                                           gap-2 font-mono
                                                           text-xs font-medium
                                                           text-blue-700
                                                           hover:underline"
                                        >
                                            {record.id}

                                            {isEvidence && (
                                                <CheckCircle2
                                                    size={15}
                                                    className="text-green-600"
                                                    aria-label="Selected evidence"
                                                />
                                            )}
                                        </button>

                                    </td>

                                    <td className="px-4 py-3">

                                            <span
                                                className={`rounded-md
                                                    px-2 py-1
                                                    font-mono text-xs
                                                    font-semibold
                                                    ${getMethodStyle(record.method)}`}
                                            >
                                                {record.method}
                                            </span>

                                    </td>

                                    <td
                                        className="max-w-sm
                                                       break-all px-4
                                                       py-3 font-mono
                                                       text-xs
                                                       text-slate-700"
                                    >
                                        {record.path}
                                    </td>

                                    <td className="px-4 py-3">

                                            <span
                                                className={`rounded-md
                                                    px-2 py-1
                                                    font-mono text-xs
                                                    font-semibold
                                                    ${getStatusStyle(record.statusCode)}`}
                                            >
                                                {record.statusCode}
                                            </span>

                                    </td>

                                    <td
                                        className="whitespace-nowrap
                                                       px-4 py-3
                                                       text-xs
                                                       text-slate-500"
                                    >
                                        {record.timestamp}
                                    </td>

                                </tr>
                            )
                        })}

                        {filteredRecords.length === 0 && (
                            <tr>
                                <td
                                    colSpan={5}
                                    className="px-5 py-12
                                                   text-center
                                                   text-slate-500"
                                >
                                    No HTTP records found.
                                </td>
                            </tr>
                        )}

                        </tbody>

                    </table>

                </div>

            </section>

            {/* Selected HTTP record */}
            {activeRecord && (
                <section
                    className="overflow-hidden rounded-xl
                               border border-slate-200 bg-white"
                >

                    {/* Record metadata */}
                    <header
                        className="flex flex-wrap items-center
                                   justify-between gap-4
                                   border-b border-slate-200
                                   bg-slate-50 p-5"
                    >

                        <div className="min-w-0">

                            <div
                                className="flex flex-wrap
                                           items-center gap-2"
                            >
                                <span
                                    className="font-mono text-sm
                                               font-semibold
                                               text-slate-800"
                                >
                                    {activeRecord.id}
                                </span>

                                <span
                                    className={`rounded-md px-2 py-1
                                        text-xs font-semibold
                                        ${getMethodStyle(activeRecord.method)}`}
                                >
                                    {activeRecord.method}
                                </span>

                                <span
                                    className={`rounded-md px-2 py-1
                                        text-xs font-semibold
                                        ${getStatusStyle(activeRecord.statusCode)}`}
                                >
                                    {activeRecord.statusCode}
                                </span>
                            </div>

                            <p
                                className="mt-2 break-all
                                           font-mono text-sm
                                           text-slate-600"
                            >
                                {activeRecord.path}
                            </p>

                            <div
                                className="mt-2 flex items-center
                                           gap-2 text-xs
                                           text-slate-500"
                            >
                                <Clock size={14} />

                                {activeRecord.timestamp}
                            </div>

                        </div>

                        {/* Select investigation evidence */}
                        <button
                            type="button"
                            aria-pressed={
                                selectedRecordId === activeRecord.id
                            }
                            onClick={() =>
                                onSelectRecord(activeRecord.id)
                            }
                            className={`inline-flex items-center
                                gap-2 rounded-lg px-4 py-2.5
                                text-sm font-medium
                                transition-colors
                                ${
                                selectedRecordId === activeRecord.id
                                    ? 'bg-green-100 text-green-700'
                                    : 'bg-blue-600 text-white hover:bg-blue-700'
                            }`}
                        >
                            {selectedRecordId === activeRecord.id ? (
                                <>
                                    <CheckCircle2 size={17} />

                                    Evidence Selected
                                </>
                            ) : (
                                <>
                                    <MousePointer2 size={17} />

                                    Select as Evidence
                                </>
                            )}
                        </button>

                    </header>

                    {/* Request and response panels */}
                    <div
                        className="grid gap-4 p-5
                                   xl:grid-cols-2"
                    >

                        {/* HTTP Request */}
                        <div
                            className="min-w-0 overflow-hidden
                                       rounded-xl border
                                       border-slate-700
                                       bg-slate-900"
                        >

                            <div
                                className="flex items-center
                                           gap-2 border-b
                                           border-slate-700
                                           bg-slate-800 px-4 py-3"
                            >
                                <ArrowUpRight
                                    size={18}
                                    className="text-blue-400"
                                />

                                <h4
                                    className="text-sm
                                               font-semibold
                                               text-white"
                                >
                                    HTTP Request
                                </h4>
                            </div>

                            <pre
                                className="min-h-64 max-h-[480px]
                                           overflow-auto
                                           whitespace-pre-wrap
                                           break-all p-4
                                           font-mono text-xs
                                           leading-relaxed
                                           text-slate-200"
                            >
                                {activeRecord.request}
                            </pre>

                        </div>

                        {/* HTTP Response */}
                        <div
                            className="min-w-0 overflow-hidden
                                       rounded-xl border
                                       border-slate-700
                                       bg-slate-900"
                        >

                            <div
                                className="flex items-center
                                           gap-2 border-b
                                           border-slate-700
                                           bg-slate-800 px-4 py-3"
                            >
                                <ArrowDownLeft
                                    size={18}
                                    className="text-green-400"
                                />

                                <h4
                                    className="text-sm
                                               font-semibold
                                               text-white"
                                >
                                    HTTP Response
                                </h4>
                            </div>

                            <pre
                                className="min-h-64 max-h-[480px]
                                           overflow-auto
                                           whitespace-pre-wrap
                                           break-all p-4
                                           font-mono text-xs
                                           leading-relaxed
                                           text-slate-200"
                            >
                                {activeRecord.response}
                            </pre>

                        </div>

                    </div>

                </section>
            )}

        </div>
    )
}

export default HttpInspector