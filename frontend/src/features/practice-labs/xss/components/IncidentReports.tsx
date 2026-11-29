import { useMemo, useState } from 'react'

import {
    ShieldAlert,
    FileText,
    Search,
    Clock,
    AlertTriangle,
    CheckCircle2,
    MousePointer2,
    Link2,
    Info,
    ClipboardList,
    ChevronRight,
} from 'lucide-react'

import type { IncidentReport } from '../xss.types'

interface IncidentReportsProps {
    reports: IncidentReport[]
    selectedIncidentReportId: string
    onSelectIncidentReport: (incidentReportId: string) => void
}

// ==================================================
// SEVERITY STYLES
// ==================================================

function getSeverityStyle(severity: string): string {

    switch (severity.toUpperCase()) {

        case 'CRITICAL':
            return 'bg-red-100 text-red-800'

        case 'HIGH':
            return 'bg-orange-100 text-orange-700'

        case 'MEDIUM':
            return 'bg-amber-100 text-amber-700'

        case 'LOW':
            return 'bg-blue-100 text-blue-700'

        default:
            return 'bg-slate-100 text-slate-600'
    }
}

// ==================================================
// INCIDENT REPORTS
// ==================================================

function IncidentReports({
                             reports,
                             selectedIncidentReportId,
                             onSelectIncidentReport,
                         }: IncidentReportsProps) {

    const [search, setSearch] = useState('')

    const [severityFilter, setSeverityFilter] =
        useState('ALL')

    const [activeReportId, setActiveReportId] =
        useState<string | null>(null)

    // ==================================================
    // SEVERITY FILTER OPTIONS
    // ==================================================

    const severities = useMemo(
        () => Array.from(
            new Set(reports.map(report => report.severity))
        ).sort(),
        [reports]
    )

    // ==================================================
    // FILTER INCIDENT REPORTS
    // ==================================================

    const filteredReports = useMemo(() => {

        const keyword = search.trim().toLowerCase()

        return reports.filter(report => {

            const matchesSearch =
                !keyword ||
                report.id.toLowerCase().includes(keyword) ||
                report.title.toLowerCase().includes(keyword) ||
                report.description.toLowerCase().includes(keyword) ||
                report.relatedRecords.some(recordId =>
                    recordId.toLowerCase().includes(keyword)
                )

            const matchesSeverity =
                severityFilter === 'ALL' ||
                report.severity === severityFilter

            return matchesSearch && matchesSeverity
        })

    }, [reports, search, severityFilter])

    // ==================================================
    // ACTIVE INCIDENT REPORT
    // ==================================================

    const activeReport =
        filteredReports.find(
            report => report.id === activeReportId
        ) ??
        filteredReports[0] ??
        null

    function handleClearFilters() {
        setSearch('')
        setSeverityFilter('ALL')
    }

    return (
        <div className="space-y-5">

            {/* Incident Reports header */}
            <section
                className="rounded-xl border
                           border-slate-200 bg-white p-5"
            >

                <div className="flex items-start gap-4">

                    <div className="rounded-xl bg-blue-50 p-3">

                        <ShieldAlert
                            size={26}
                            className="text-blue-600"
                        />

                    </div>

                    <div className="min-w-0">

                        <h2
                            className="text-xl font-bold
                                       text-slate-800"
                        >
                            Incident Reports
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Review reported incidents from the
                            TechStore application. Examine their
                            descriptions, severity levels and
                            related HTTP records to support
                            your security investigation.
                        </p>

                    </div>

                </div>

                {/* Training notice */}
                <div
                    className="mt-4 flex items-start gap-3
                               rounded-lg bg-blue-50 p-3"
                >

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-blue-600"
                    />

                    <p
                        className="text-xs leading-relaxed
                                   text-blue-700"
                    >
                        These reports contain historical training
                        observations. Review each report and
                        compare its findings with the available
                        HTTP records and source files.
                    </p>

                </div>

            </section>

            {/* Incident statistics */}
            <section
                className="grid grid-cols-2 gap-3
                           lg:grid-cols-4"
            >

                {/* Total reports */}
                <div
                    className="rounded-xl border
                               border-slate-200 bg-white p-4"
                >

                    <div
                        className="flex items-center gap-2
                                   text-sm text-slate-500"
                    >

                        <ClipboardList size={18} />

                        Total Reports

                    </div>

                    <p
                        className="mt-3 text-2xl font-bold
                                   text-slate-800"
                    >
                        {reports.length}
                    </p>

                </div>

                {/* High and critical reports */}
                <div
                    className="rounded-xl border
                               border-slate-200 bg-white p-4"
                >

                    <div
                        className="flex items-center gap-2
                                   text-sm text-orange-600"
                    >

                        <AlertTriangle size={18} />

                        High / Critical

                    </div>

                    <p
                        className="mt-3 text-2xl font-bold
                                   text-orange-700"
                    >
                        {
                            reports.filter(report =>
                                ['HIGH', 'CRITICAL'].includes(
                                    report.severity.toUpperCase()
                                )
                            ).length
                        }
                    </p>

                </div>

                {/* Medium reports */}
                <div
                    className="rounded-xl border
                               border-slate-200 bg-white p-4"
                >

                    <div
                        className="flex items-center gap-2
                                   text-sm text-amber-600"
                    >

                        <AlertTriangle size={18} />

                        Medium Severity

                    </div>

                    <p
                        className="mt-3 text-2xl font-bold
                                   text-amber-700"
                    >
                        {
                            reports.filter(report =>
                                report.severity.toUpperCase() ===
                                'MEDIUM'
                            ).length
                        }
                    </p>

                </div>

                {/* Low reports */}
                <div
                    className="rounded-xl border
                               border-slate-200 bg-white p-4"
                >

                    <div
                        className="flex items-center gap-2
                                   text-sm text-blue-600"
                    >

                        <Info size={18} />

                        Low Severity

                    </div>

                    <p
                        className="mt-3 text-2xl font-bold
                                   text-blue-700"
                    >
                        {
                            reports.filter(report =>
                                report.severity.toUpperCase() ===
                                'LOW'
                            ).length
                        }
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
                               md:grid-cols-[minmax(0,1fr)_180px_auto]"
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
                            aria-label="Search incident reports"
                            value={search}
                            onChange={event =>
                                setSearch(event.target.value)
                            }
                            placeholder="Search incident reports..."
                            className="w-full rounded-lg border
                                       border-slate-200 py-2.5
                                       pl-10 pr-3 text-sm
                                       outline-none
                                       focus:border-blue-500
                                       focus:ring-1 focus:ring-blue-500"
                        />

                    </div>

                    {/* Severity filter */}
                    <select
                        aria-label="Filter incident severity"
                        value={severityFilter}
                        onChange={event =>
                            setSeverityFilter(event.target.value)
                        }
                        className="rounded-lg border
                                   border-slate-200 bg-white
                                   px-3 py-2.5 text-sm
                                   text-slate-700"
                    >

                        <option value="ALL">
                            All Severities
                        </option>

                        {severities.map(severity => (
                            <option
                                key={severity}
                                value={severity}
                            >
                                {severity}
                            </option>
                        ))}

                    </select>

                    <button
                        type="button"
                        onClick={handleClearFilters}
                        className="rounded-lg border
                                   border-slate-200 px-4 py-2.5
                                   text-sm font-medium
                                   text-slate-600
                                   hover:bg-slate-50"
                    >
                        Clear
                    </button>

                </div>

                <p
                    aria-live="polite"
                    className="mt-3 text-xs text-slate-500"
                >
                    Showing {filteredReports.length} of{' '}
                    {reports.length} incident reports
                </p>

            </section>

            {/* Incident workspace */}
            <section
                className="grid items-start gap-4
                           xl:grid-cols-[340px_minmax(0,1fr)]"
            >

                {/* Incident report list */}
                <aside
                    className="overflow-hidden rounded-xl
                               border border-slate-200
                               bg-white"
                >

                    <header
                        className="flex items-center gap-2
                                   border-b border-slate-200
                                   bg-slate-50 px-4 py-4"
                    >

                        <ClipboardList
                            size={20}
                            className="text-blue-600"
                        />

                        <h3
                            className="font-semibold
                                       text-slate-800"
                        >
                            Incident List
                        </h3>

                    </header>

                    <div
                        className="max-h-[560px] space-y-2
                                   overflow-y-auto p-3"
                    >

                        {filteredReports.map(report => {

                            const isActive =
                                activeReport?.id === report.id

                            const isEvidence =
                                selectedIncidentReportId ===
                                report.id

                            return (
                                <button
                                    key={report.id}
                                    type="button"
                                    aria-pressed={isActive}
                                    onClick={() =>
                                        setActiveReportId(report.id)
                                    }
                                    className={`w-full rounded-xl
                                        border p-4 text-left
                                        transition-colors
                                        ${
                                        isActive
                                            ? 'border-blue-300 bg-blue-50'
                                            : 'border-slate-200 bg-white hover:bg-slate-50'
                                    }`}
                                >

                                    {/* Report ID and severity */}
                                    <div
                                        className="flex items-center
                                                   justify-between
                                                   gap-2"
                                    >

                                        <span
                                            className="font-mono
                                                       text-xs
                                                       font-medium
                                                       text-slate-500"
                                        >
                                            {report.id}
                                        </span>

                                        <span
                                            className={`rounded-md
                                                px-2 py-1 text-xs
                                                font-semibold
                                                ${getSeverityStyle(
                                                report.severity
                                            )}`}
                                        >
                                            {report.severity}
                                        </span>

                                    </div>

                                    {/* Report title */}
                                    <div
                                        className="mt-3 flex
                                                   items-start
                                                   gap-2"
                                    >

                                        <FileText
                                            size={18}
                                            className="mt-0.5
                                                       shrink-0
                                                       text-blue-600"
                                        />

                                        <h4
                                            className="flex-1
                                                       break-words
                                                       text-sm
                                                       font-semibold
                                                       text-slate-800"
                                        >
                                            {report.title}
                                        </h4>

                                        <ChevronRight
                                            size={16}
                                            className="shrink-0
                                                       text-slate-400"
                                        />

                                    </div>

                                    {/* Timestamp */}
                                    <div
                                        className="mt-3 flex
                                                   items-center
                                                   gap-2 text-xs
                                                   text-slate-500"
                                    >

                                        <Clock size={14} />

                                        {report.timestamp}

                                    </div>

                                    {/* Related records count */}
                                    <div
                                        className="mt-3 flex
                                                   items-center
                                                   justify-between
                                                   gap-2"
                                    >

                                        <span
                                            className="flex
                                                       items-center
                                                       gap-2 text-xs
                                                       text-slate-500"
                                        >

                                            <Link2 size={14} />

                                            {report.relatedRecords.length}{' '}
                                            related records

                                        </span>

                                        {isEvidence && (
                                            <CheckCircle2
                                                size={18}
                                                aria-label="Selected evidence"
                                                className="text-green-600"
                                            />
                                        )}

                                    </div>

                                </button>
                            )
                        })}

                        {filteredReports.length === 0 && (
                            <div
                                className="px-4 py-10
                                           text-center text-sm
                                           text-slate-500"
                            >
                                No incident reports found.
                            </div>
                        )}

                    </div>

                </aside>

                {/* Incident report details */}
                <div className="min-w-0">

                    {activeReport ? (
                        <section
                            className="overflow-hidden
                                       rounded-xl border
                                       border-slate-200
                                       bg-white"
                        >

                            {/* Report header */}
                            <header
                                className="border-b
                                           border-slate-200
                                           bg-slate-50 p-5"
                            >

                                <div
                                    className="flex flex-wrap
                                               items-center
                                               justify-between
                                               gap-3"
                                >

                                    <div
                                        className="flex
                                                   items-center
                                                   gap-2"
                                    >

                                        <span
                                            className="font-mono
                                                       text-sm
                                                       font-semibold
                                                       text-slate-600"
                                        >
                                            {activeReport.id}
                                        </span>

                                        <span
                                            className={`rounded-md
                                                px-2.5 py-1
                                                text-xs font-semibold
                                                ${getSeverityStyle(
                                                activeReport.severity
                                            )}`}
                                        >
                                            {activeReport.severity}
                                        </span>

                                    </div>

                                    {/* Select evidence */}
                                    <button
                                        type="button"
                                        aria-pressed={
                                            selectedIncidentReportId ===
                                            activeReport.id
                                        }
                                        onClick={() =>
                                            onSelectIncidentReport(
                                                activeReport.id
                                            )
                                        }
                                        className={`inline-flex
                                            items-center gap-2
                                            rounded-lg px-4 py-2.5
                                            text-sm font-medium
                                            transition-colors
                                            ${
                                            selectedIncidentReportId ===
                                            activeReport.id
                                                ? 'bg-green-100 text-green-700'
                                                : 'bg-blue-600 text-white hover:bg-blue-700'
                                        }`}
                                    >

                                        {selectedIncidentReportId ===
                                        activeReport.id ? (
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

                                </div>

                                <h3
                                    className="mt-4 break-words
                                               text-xl font-bold
                                               text-slate-800"
                                >
                                    {activeReport.title}
                                </h3>

                                <div
                                    className="mt-3 flex
                                               items-center gap-2
                                               text-xs text-slate-500"
                                >

                                    <Clock size={15} />

                                    {activeReport.timestamp}

                                </div>

                            </header>

                            {/* Report content */}
                            <div className="space-y-6 p-5">

                                {/* Incident description */}
                                <section>

                                    <div
                                        className="flex items-center
                                                   gap-2"
                                    >

                                        <FileText
                                            size={19}
                                            className="text-blue-600"
                                        />

                                        <h4
                                            className="font-semibold
                                                       text-slate-800"
                                        >
                                            Incident Description
                                        </h4>

                                    </div>

                                    <div
                                        className="mt-3 rounded-xl
                                                   border
                                                   border-slate-200
                                                   bg-slate-50 p-4"
                                    >

                                        <p
                                            className="whitespace-pre-wrap
                                                       break-words
                                                       text-sm
                                                       leading-relaxed
                                                       text-slate-700"
                                        >
                                            {activeReport.description}
                                        </p>

                                    </div>

                                </section>

                                {/* Related HTTP records */}
                                <section>

                                    <div
                                        className="flex items-center
                                                   gap-2"
                                    >

                                        <Link2
                                            size={19}
                                            className="text-blue-600"
                                        />

                                        <h4
                                            className="font-semibold
                                                       text-slate-800"
                                        >
                                            Related HTTP Records
                                        </h4>

                                    </div>

                                    <p
                                        className="mt-2 text-sm
                                                   leading-relaxed
                                                   text-slate-500"
                                    >
                                        Review these record IDs
                                        in the HTTP Inspector
                                        to examine their request
                                        and response details.
                                    </p>

                                    <div className="mt-4 space-y-2">

                                        {activeReport.relatedRecords.map(
                                            recordId => (
                                                <div
                                                    key={recordId}
                                                    className="flex
                                                               items-center
                                                               gap-3
                                                               rounded-lg
                                                               border
                                                               border-slate-200
                                                               bg-white p-3"
                                                >

                                                    <div
                                                        className="rounded-lg
                                                                   bg-blue-50
                                                                   p-2"
                                                    >

                                                        <Link2
                                                            size={17}
                                                            className="text-blue-600"
                                                        />

                                                    </div>

                                                    <div className="min-w-0">

                                                        <p
                                                            className="break-all
                                                                       font-mono
                                                                       text-sm
                                                                       font-semibold
                                                                       text-slate-700"
                                                        >
                                                            {recordId}
                                                        </p>

                                                        <p
                                                            className="mt-1
                                                                       text-xs
                                                                       text-slate-500"
                                                        >
                                                            HTTP Record Reference
                                                        </p>

                                                    </div>

                                                </div>
                                            )
                                        )}

                                        {activeReport.relatedRecords.length ===
                                            0 && (
                                                <p
                                                    className="rounded-lg
                                                           bg-slate-50 p-4
                                                           text-sm
                                                           text-slate-500"
                                                >
                                                    No related HTTP records.
                                                </p>
                                            )}

                                    </div>

                                </section>

                                {/* Investigation reminder */}
                                <div
                                    className="flex items-start
                                               gap-3 rounded-lg
                                               border border-blue-100
                                               bg-blue-50 p-4"
                                >

                                    <Info
                                        size={18}
                                        className="mt-0.5 shrink-0
                                                   text-blue-600"
                                    />

                                    <p
                                        className="text-xs
                                                   leading-relaxed
                                                   text-blue-700"
                                    >
                                        An incident report is one
                                        part of the investigation.
                                        Compare its observations
                                        with HTTP records and
                                        source files before
                                        submitting your conclusion.
                                    </p>

                                </div>

                            </div>

                        </section>
                    ) : (
                        <section
                            className="flex min-h-80 flex-col
                                       items-center justify-center
                                       rounded-xl border
                                       border-slate-200
                                       bg-white p-8 text-center"
                        >

                            <ClipboardList
                                size={48}
                                className="text-slate-300"
                            />

                            <h3
                                className="mt-4 font-semibold
                                           text-slate-700"
                            >
                                No Incident Report Selected
                            </h3>

                            <p
                                className="mt-2 text-sm
                                           text-slate-500"
                            >
                                Select an incident report
                                to review its details.
                            </p>

                        </section>
                    )}

                </div>

            </section>

        </div>
    )
}

export default IncidentReports