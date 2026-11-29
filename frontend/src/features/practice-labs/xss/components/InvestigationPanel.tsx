import {
    ShieldCheck,
    ClipboardCheck,
    FileText,
    Activity,
    FileCode,
    CheckCircle2,
    Circle,
    AlertCircle,
    Search,
    Loader2,
    LockKeyhole,
    UnlockKeyhole,
    Flag,
    Copy,
    Info,
} from 'lucide-react'

import type {
    IncidentReport,
    HttpRecord,
    SourceFile,
    InvestigationRequest,
    InvestigationResponse,
} from '../xss.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface InvestigationPanelProps {
    reports: IncidentReport[]
    httpRecords: HttpRecord[]
    sourceFiles: SourceFile[]

    selectedIncidentReportId: string
    selectedHttpRecordId: string
    selectedSourceFileId: string

    rootCause: string

    investigationResult: InvestigationResponse | null

    isSubmitting: boolean
    isCompleted: boolean
    error: string | null

    onRootCauseChange: (rootCause: string) => void

    onInvestigate: (
        request: InvestigationRequest
    ) => void
}

// ==================================================
// ROOT CAUSE OPTIONS
// ==================================================

const rootCauseOptions = [
    {
        value: 'REFLECTED_XSS',
        label: 'Reflected Cross-Site Scripting (XSS)',
    },
    {
        value: 'STORED_XSS',
        label: 'Stored Cross-Site Scripting (XSS)',
    },
    {
        value: 'DOM_XSS',
        label: 'DOM-based Cross-Site Scripting (XSS)',
    },
    {
        value: 'INPUT_VALIDATION',
        label: 'Input Validation Error',
    },
    {
        value: 'BUSINESS_LOGIC',
        label: 'Business Logic Error',
    },
    {
        value: 'NO_SECURITY_ISSUE',
        label: 'No Security Issue',
    },
]

// ==================================================
// INVESTIGATION PANEL
// ==================================================

function InvestigationPanel({
                                reports,
                                httpRecords,
                                sourceFiles,

                                selectedIncidentReportId,
                                selectedHttpRecordId,
                                selectedSourceFileId,

                                rootCause,
                                investigationResult,

                                isSubmitting,
                                isCompleted,
                                error,

                                onRootCauseChange,
                                onInvestigate,
                            }: InvestigationPanelProps) {

    // ==================================================
    // RESOLVE SELECTED EVIDENCE
    // ==================================================

    const selectedIncident = reports.find(
        report => report.id === selectedIncidentReportId
    )

    const selectedHttpRecord = httpRecords.find(
        record => record.id === selectedHttpRecordId
    )

    const selectedSourceFile = sourceFiles.find(
        file => file.id === selectedSourceFileId
    )

    const isFlagUnlocked =
        investigationResult?.correct === true &&
        investigationResult.status === 'FLAG_UNLOCKED'

    const isLocked =
        isSubmitting ||
        isFlagUnlocked ||
        isCompleted

    // ==================================================
    // EVIDENCE SUMMARY
    // ==================================================

    const evidenceItems = [
        {
            label: 'Incident Report',
            icon: FileText,
            id: selectedIncident?.id,
            description: selectedIncident?.title,
            placeholder: 'Select an incident report',
        },
        {
            label: 'HTTP Record',
            icon: Activity,
            id: selectedHttpRecord?.id,
            description: selectedHttpRecord
                ? `${selectedHttpRecord.method} ${selectedHttpRecord.path}`
                : undefined,
            placeholder: 'Select an HTTP record',
        },
        {
            label: 'Source File',
            icon: FileCode,
            id: selectedSourceFile?.id,
            description: selectedSourceFile?.fileName,
            placeholder: 'Select a source file',
        },
    ]

    const selectedEvidenceCount =
        evidenceItems.filter(item => Boolean(item.id)).length

    const hasValidRootCause = rootCauseOptions.some(
        option => option.value === rootCause
    )

    const canInvestigate =
        selectedEvidenceCount === 3 &&
        hasValidRootCause &&
        !isLocked

    // ==================================================
    // SUBMIT INVESTIGATION
    // ==================================================

    function handleInvestigate() {

        if (!canInvestigate) {
            return
        }

        const request: InvestigationRequest = {
            incidentReportId: selectedIncidentReportId,
            httpRecordId: selectedHttpRecordId,
            sourceFileId: selectedSourceFileId,
            rootCause,
        }

        onInvestigate(request)
    }

    // ==================================================
    // COPY FLAG
    // ==================================================

    async function handleCopyFlag() {

        if (!investigationResult?.flag) {
            return
        }

        try {
            await navigator.clipboard.writeText(
                investigationResult.flag
            )
        } catch {
            window.alert(
                'Unable to copy the flag automatically. ' +
                'Please select and copy it manually.'
            )
        }
    }

    return (
        <section
            className="overflow-hidden rounded-xl
                       border border-slate-200 bg-white"
        >

            {/* Panel header */}
            <header
                className="border-b border-slate-200
                           bg-slate-50 p-5"
            >

                <div className="flex items-start gap-3">

                    <div className="rounded-xl bg-blue-100 p-3">

                        <ShieldCheck
                            size={25}
                            className="text-blue-600"
                        />

                    </div>

                    <div className="min-w-0">

                        <h2
                            className="text-lg font-bold
                                       text-slate-800"
                        >
                            Investigation Panel
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Collect relevant evidence and identify
                            the root cause of the reported
                            security incident.
                        </p>

                    </div>

                </div>

            </header>

            <div className="space-y-6 p-5">

                {/* Investigation evidence */}
                <section>

                    <div
                        className="flex flex-wrap items-center
                                   justify-between gap-3"
                    >

                        <div className="flex items-center gap-2">

                            <ClipboardCheck
                                size={19}
                                className="text-blue-600"
                            />

                            <h3
                                className="font-semibold
                                           text-slate-800"
                            >
                                Collected Evidence
                            </h3>

                        </div>

                        <span
                            className="rounded-full bg-slate-100
                                       px-3 py-1 text-xs
                                       font-medium text-slate-600"
                        >
                            {selectedEvidenceCount}/3 selected
                        </span>

                    </div>

                    <div className="mt-4 space-y-3">

                        {evidenceItems.map(item => {

                            const EvidenceIcon = item.icon

                            const isSelected = Boolean(item.id)

                            return (
                                <div
                                    key={item.label}
                                    className={`flex items-start
                                        gap-3 rounded-xl border p-4
                                        ${
                                        isSelected
                                            ? 'border-green-200 bg-green-50'
                                            : 'border-slate-200 bg-slate-50'
                                    }`}
                                >

                                    {/* Evidence icon */}
                                    <div
                                        className={`rounded-lg p-2
                                            ${
                                            isSelected
                                                ? 'bg-green-100'
                                                : 'bg-white'
                                        }`}
                                    >

                                        <EvidenceIcon
                                            size={20}
                                            className={
                                                isSelected
                                                    ? 'text-green-700'
                                                    : 'text-slate-400'
                                            }
                                        />

                                    </div>

                                    {/* Evidence details */}
                                    <div className="min-w-0 flex-1">

                                        <p
                                            className="text-xs
                                                       font-medium
                                                       text-slate-500"
                                        >
                                            {item.label}
                                        </p>

                                        {isSelected ? (
                                            <>

                                                <p
                                                    className="mt-1
                                                               font-mono
                                                               text-sm
                                                               font-semibold
                                                               text-slate-800"
                                                >
                                                    {item.id}
                                                </p>

                                                <p
                                                    className="mt-1
                                                               break-all
                                                               text-xs
                                                               text-slate-600"
                                                >
                                                    {item.description}
                                                </p>

                                            </>
                                        ) : (
                                            <p
                                                className="mt-1
                                                           text-sm
                                                           text-slate-400"
                                            >
                                                {item.placeholder}
                                            </p>
                                        )}

                                    </div>

                                    {/* Selection status */}
                                    {isSelected ? (
                                        <CheckCircle2
                                            size={20}
                                            aria-label="Evidence selected"
                                            className="shrink-0
                                                       text-green-600"
                                        />
                                    ) : (
                                        <Circle
                                            size={20}
                                            aria-label="Evidence not selected"
                                            className="shrink-0
                                                       text-slate-300"
                                        />
                                    )}

                                </div>
                            )
                        })}

                    </div>

                </section>

                {/* Root cause selection */}
                <section
                    className="border-t border-slate-200 pt-5"
                >

                    <div className="flex items-center gap-2">

                        <Search
                            size={19}
                            className="text-blue-600"
                        />

                        <h3
                            className="font-semibold
                                       text-slate-800"
                        >
                            Root Cause Analysis
                        </h3>

                    </div>

                    <p
                        className="mt-2 text-sm leading-relaxed
                                   text-slate-500"
                    >
                        Based on the collected evidence, identify
                        the most appropriate root cause of the
                        reported incident.
                    </p>

                    <label
                        htmlFor="techstore-root-cause"
                        className="mt-4 block text-sm
                                   font-medium text-slate-700"
                    >
                        Select Root Cause
                    </label>

                    <select
                        id="techstore-root-cause"
                        value={rootCause}
                        disabled={isLocked}
                        onChange={event =>
                            onRootCauseChange(event.target.value)
                        }
                        className="mt-2 w-full rounded-lg
                                   border border-slate-200
                                   bg-white px-3 py-3
                                   text-sm text-slate-700
                                   outline-none
                                   focus:border-blue-500
                                   focus:ring-1 focus:ring-blue-500
                                   disabled:cursor-not-allowed
                                   disabled:bg-slate-100"
                    >

                        <option value="">
                            Select a root cause...
                        </option>

                        {rootCauseOptions.map(option => (
                            <option
                                key={option.value}
                                value={option.value}
                            >
                                {option.label}
                            </option>
                        ))}

                    </select>

                </section>

                {/* Investigation requirements */}
                {!isFlagUnlocked && !isCompleted && (
                    <div
                        className="flex items-start gap-3
                                   rounded-lg border
                                   border-blue-100
                                   bg-blue-50 p-4"
                    >

                        <Info
                            size={18}
                            className="mt-0.5 shrink-0
                                       text-blue-600"
                        />

                        <p
                            className="text-xs leading-relaxed
                                       text-blue-700"
                        >
                            Select one incident report, one HTTP
                            record, one source file and a root
                            cause before verifying your
                            investigation.
                        </p>

                    </div>
                )}

                {/* Investigation button */}
                {!isFlagUnlocked && !isCompleted && (
                    <button
                        type="button"
                        disabled={!canInvestigate}
                        onClick={handleInvestigate}
                        className="inline-flex w-full
                                   items-center justify-center
                                   gap-2 rounded-lg
                                   bg-blue-600 px-4 py-3
                                   text-sm font-semibold
                                   text-white transition-colors
                                   hover:bg-blue-700
                                   disabled:cursor-not-allowed
                                   disabled:bg-slate-300"
                    >

                        {isSubmitting ? (
                            <>
                                <Loader2
                                    size={18}
                                    className="animate-spin"
                                />

                                Verifying Investigation...
                            </>
                        ) : (
                            <>
                                <ShieldCheck size={18} />

                                Verify Investigation
                            </>
                        )}

                    </button>
                )}

                {/* API error */}
                {error && (
                    <div
                        role="alert"
                        className="flex items-start gap-3
                                   rounded-xl border
                                   border-red-200 bg-red-50 p-4"
                    >

                        <AlertCircle
                            size={20}
                            className="shrink-0 text-red-600"
                        />

                        <div>

                            <h4
                                className="text-sm font-semibold
                                           text-red-800"
                            >
                                Request Failed
                            </h4>

                            <p
                                className="mt-1 break-words
                                           text-sm text-red-700"
                            >
                                {error}
                            </p>

                        </div>

                    </div>
                )}

                {/* Incorrect investigation */}
                {investigationResult?.status === 'INCORRECT' && (
                    <div
                        role="status"
                        className="flex items-start gap-3
                                   rounded-xl border
                                   border-amber-200
                                   bg-amber-50 p-4"
                    >

                        <AlertCircle
                            size={22}
                            className="shrink-0 text-amber-600"
                        />

                        <div>

                            <h4
                                className="font-semibold
                                           text-amber-800"
                            >
                                Investigation Incorrect
                            </h4>

                            <p
                                className="mt-2 text-sm
                                           leading-relaxed
                                           text-amber-700"
                            >
                                {investigationResult.message}
                            </p>

                            <p
                                className="mt-2 text-xs
                                           text-amber-700"
                            >
                                Review your selected evidence
                                and try again.
                            </p>

                        </div>

                    </div>
                )}

                {/* Flag locked */}
                {!isFlagUnlocked && !isCompleted && (
                    <section
                        className="rounded-xl border
                                   border-dashed border-slate-300
                                   bg-slate-50 p-5 text-center"
                    >

                        <div
                            className="mx-auto flex h-12 w-12
                                       items-center justify-center
                                       rounded-full bg-slate-200"
                        >

                            <LockKeyhole
                                size={23}
                                className="text-slate-500"
                            />

                        </div>

                        <h4
                            className="mt-3 font-semibold
                                       text-slate-700"
                        >
                            Flag Locked
                        </h4>

                        <p
                            className="mt-2 text-xs
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Successfully verify your investigation
                            to unlock the challenge flag.
                        </p>

                    </section>
                )}

                {/* Successful investigation */}
                {isFlagUnlocked && (
                    <section
                        aria-live="polite"
                        className="rounded-xl border
                                   border-green-200
                                   bg-green-50 p-5"
                    >

                        <div className="flex items-start gap-3">

                            <div
                                className="rounded-xl
                                           bg-green-100 p-3"
                            >

                                <UnlockKeyhole
                                    size={24}
                                    className="text-green-700"
                                />

                            </div>

                            <div className="min-w-0 flex-1">

                                <h4
                                    className="font-bold
                                               text-green-800"
                                >
                                    Investigation Successful
                                </h4>

                                <p
                                    className="mt-2 text-sm
                                               leading-relaxed
                                               text-green-700"
                                >
                                    {investigationResult?.message}
                                </p>

                            </div>

                        </div>

                        {/* Unlocked flag */}
                        {investigationResult?.flag && (
                            <div className="mt-5">

                                <div
                                    className="flex items-center
                                               gap-2 text-sm
                                               font-semibold
                                               text-green-800"
                                >

                                    <Flag size={17} />

                                    Challenge Flag

                                </div>

                                <div
                                    className="mt-3 flex
                                               items-center gap-3
                                               rounded-lg border
                                               border-green-200
                                               bg-white p-3"
                                >

                                    <code
                                        className="min-w-0 flex-1
                                                   select-all
                                                   break-all
                                                   font-mono
                                                   text-sm
                                                   font-semibold
                                                   text-green-800"
                                    >
                                        {investigationResult.flag}
                                    </code>

                                    <button
                                        type="button"
                                        aria-label="Copy challenge flag"
                                        title="Copy flag"
                                        onClick={handleCopyFlag}
                                        className="shrink-0
                                                   rounded-md p-2
                                                   text-green-700
                                                   hover:bg-green-50"
                                    >

                                        <Copy size={18} />

                                    </button>

                                </div>

                                <p
                                    className="mt-3 text-xs
                                               leading-relaxed
                                               text-green-700"
                                >
                                    Copy the flag and submit it
                                    in the Flag Submission panel
                                    to complete the challenge.
                                </p>

                            </div>
                        )}

                    </section>
                )}

            </div>

        </section>
    )
}

export default InvestigationPanel