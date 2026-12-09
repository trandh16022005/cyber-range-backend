import {
    KeyRound,
    ShieldCheck,
    LockKeyhole,
    CheckCircle2,
    AlertCircle,
    RotateCcw,
    Layers,
    Fingerprint,
} from 'lucide-react'

import type {
    OSIVaultFinalContentResponse,
    OSIVaultFinalAnswer,
    OSIVaultFinalSubmissionResult,
    OSIVaultRecord,
} from '../../osivault.types'

interface OSIVaultVaultAuthorizationProps {
    content: OSIVaultFinalContentResponse
    answer: OSIVaultFinalAnswer
    result: OSIVaultFinalSubmissionResult | null

    layerKeys: Record<string, string>

    busy: boolean
    canSubmit: boolean

    onAnswerChange: (answer: OSIVaultFinalAnswer) => void
    onSubmit: () => void
    onReset: () => void
}

const layerNames: Record<number, string> = {
    1: 'Physical',
    2: 'Data Link',
    3: 'Network',
    4: 'Transport',
    5: 'Session',
    6: 'Presentation',
    7: 'Application',
}

function readString(
    record: OSIVaultRecord,
    field: string,
): string {
    const value = record[field]

    return typeof value === 'string'
        ? value
        : ''
}

export default function OSIVaultVaultAuthorization({
                                                       content,
                                                       answer,
                                                       result,
                                                       layerKeys,
                                                       busy,
                                                       canSubmit,
                                                       onAnswerChange,
                                                       onSubmit,
                                                       onReset,
                                                   }: OSIVaultVaultAuthorizationProps) {

    const requiredCount = 7

    const records = content.records.filter(
        record => readString(record, 'id') !== '',
    )

    const recordIds = new Set(
        records.map(record => readString(record, 'id')),
    )

    const recoveredKeys = Object.entries(layerKeys)
        .map(([layer, key]) => ({
            layerNumber: Number(layer),
            key,
        }))
        .filter(
            item =>
                Number.isInteger(item.layerNumber) &&
                item.layerNumber >= 1 &&
                item.layerNumber <= 7 &&
                typeof item.key === 'string' &&
                item.key.length > 0,
        )
        .sort(
            (first, second) =>
                first.layerNumber - second.layerNumber,
        )

    const availableKeys = new Set(
        recoveredKeys.map(item => item.key),
    )

    const assignedValues = records
        .map(record => {
            const id = readString(record, 'id')

            return answer.fields[id] ?? ''
        })
        .filter(value => value.length > 0)

    const assignedCount = assignedValues.length

    const uniqueAssignments =
        new Set(assignedValues).size === assignedCount

    const hasUnexpectedFields =
        Object.keys(answer.fields).some(
            field => !recordIds.has(field),
        )

    const validRecords =
        records.length === requiredCount &&
        recordIds.size === requiredCount

    const validKeys =
        recoveredKeys.length === requiredCount &&
        availableKeys.size === requiredCount

    const validAnswer =
        validRecords &&
        validKeys &&
        assignedCount === requiredCount &&
        uniqueAssignments &&
        !hasUnexpectedFields &&
        assignedValues.every(
            value => availableKeys.has(value),
        ) &&
        answer.selectedIds.length === 0 &&
        answer.orderedIds.length === 0 &&
        answer.text === ''

    const progress = Math.min(
        100,
        assignedCount / requiredCount * 100,
    )

    const currentResult =
        result?.phase === content.phase
            ? result
            : null

    const completed =
        currentResult?.correct === true

    const readOnly = busy || completed

    function isAssignedElsewhere(
        recordId: string,
        key: string,
    ): boolean {

        return Object.entries(answer.fields).some(
            ([id, value]) =>
                id !== recordId &&
                value === key,
        )
    }

    function updateAssignment(
        recordId: string,
        key: string,
    ) {

        if (
            readOnly ||
            !recordIds.has(recordId)
        ) {
            return
        }

        if (
            key !== '' &&
            (
                !availableKeys.has(key) ||
                isAssignedElsewhere(recordId, key)
            )
        ) {
            return
        }

        const nextFields = {
            ...answer.fields,
        }

        if (key === '') {

            delete nextFields[recordId]

        } else {

            nextFields[recordId] = key

        }

        onAnswerChange({
            selectedIds: [],
            orderedIds: [],
            text: '',
            fields: nextFields,
        })
    }

    return (
        <section className="space-y-6 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* HEADER */}

            <header className="flex flex-wrap items-center gap-4">

                <div className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-3">

                    <KeyRound className="h-8 w-8 text-amber-400" />

                </div>

                <div className="min-w-0 flex-1">

                    <p className="text-xs font-semibold uppercase tracking-widest text-amber-400">
                        Final Vault — Phase III
                    </p>

                    <h2 className="mt-1 text-xl font-bold">
                        Vault Authorization Workspace
                    </h2>

                    <p className="mt-1 text-sm text-slate-400">
                        {content.title}
                    </p>

                </div>

            </header>

            {/* INSTRUCTION */}

            <div className="whitespace-pre-wrap rounded-xl border border-slate-800 bg-slate-900 p-4 text-sm leading-relaxed text-slate-300">

                {content.instruction}

            </div>

            {/* SIMULATION NOTICE */}

            <div className="flex items-start gap-3 rounded-xl border border-amber-500/20 bg-amber-500/5 p-4">

                <Fingerprint className="h-5 w-5 shrink-0 text-amber-400" />

                <p className="text-sm leading-relaxed text-slate-400">
                    Match the recovered simulation keys to the
                    fictional authorization records. Each key
                    may be assigned only once.
                </p>

            </div>

            {/* METRICS */}

            <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">

                {[
                    {
                        label: 'Recovered Keys',
                        value: `${recoveredKeys.length}/${requiredCount}`,
                    },
                    {
                        label: 'Authorization Records',
                        value: records.length,
                    },
                    {
                        label: 'Assigned Keys',
                        value: `${assignedCount}/${requiredCount}`,
                    },
                    {
                        label: 'Unused Keys',
                        value: recoveredKeys.filter(
                            item =>
                                !assignedValues.includes(item.key),
                        ).length,
                    },
                ].map(metric => (

                    <article
                        key={metric.label}
                        className="rounded-xl border border-slate-800 bg-slate-900 p-4"
                    >

                        <p className="text-xs text-slate-400">
                            {metric.label}
                        </p>

                        <p className="mt-2 text-2xl font-bold text-amber-300">
                            {metric.value}
                        </p>

                    </article>

                ))}

            </div>

            {/* DATA VALIDATION */}

            {(!validRecords || !validKeys) && (

                <div
                    role="alert"
                    className="flex items-start gap-3 rounded-xl border border-amber-500/30 bg-amber-500/10 p-4 text-amber-300"
                >

                    <AlertCircle className="h-5 w-5 shrink-0" />

                    <div>

                        <p className="font-semibold">
                            Workspace data incomplete
                        </p>

                        <p className="mt-1 text-sm">
                            Seven unique records and seven recovered
                            simulation keys are required. Refresh the
                            session before continuing.
                        </p>

                    </div>

                </div>

            )}

            {/* MAIN WORKSPACE */}

            <div className="grid items-start gap-5 xl:grid-cols-2">

                {/* RECOVERED KEY COLLECTION */}

                <div className="space-y-3">

                    <div className="flex items-center gap-2">

                        <Layers className="h-5 w-5 text-amber-400" />

                        <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-300">
                            Recovered Layer Keys
                        </h3>

                    </div>

                    <p className="text-xs leading-relaxed text-slate-500">
                        Review the seven simulation keys recovered
                        during the previous OSI missions.
                    </p>

                    {recoveredKeys.map(item => {

                        const assigned =
                            assignedValues.includes(item.key)

                        return (

                            <article
                                key={item.layerNumber}
                                className={`space-y-3 rounded-xl border p-4 ${
                                    assigned
                                        ? 'border-amber-500/30 bg-amber-950/20'
                                        : 'border-slate-800 bg-slate-900'
                                }`}
                            >

                                <div className="flex items-center gap-3">

                                    <div className="rounded-lg bg-slate-800 p-2">

                                        <KeyRound className="h-5 w-5 text-amber-400" />

                                    </div>

                                    <div className="min-w-0 flex-1">

                                        <p className="text-xs text-slate-500">
                                            LAYER {item.layerNumber}
                                        </p>

                                        <p className="font-semibold">
                                            {layerNames[item.layerNumber]}
                                        </p>

                                    </div>

                                    <span className={`rounded-md px-2 py-1 text-xs font-semibold ${
                                        assigned
                                            ? 'bg-amber-500/10 text-amber-300'
                                            : 'bg-slate-800 text-slate-400'
                                    }`}>

                                        {assigned
                                            ? 'ASSIGNED'
                                            : 'AVAILABLE'}

                                    </span>

                                </div>

                                <div className="rounded-lg border border-slate-800 bg-slate-950 p-3">

                                    <p className="break-all font-mono text-xs text-amber-200">
                                        {item.key}
                                    </p>

                                </div>

                            </article>

                        )
                    })}

                </div>

                {/* AUTHORIZATION RECORDS */}

                <div className="space-y-3">

                    <div className="flex items-center gap-2">

                        <LockKeyhole className="h-5 w-5 text-amber-400" />

                        <h3 className="text-sm font-semibold uppercase tracking-widest text-slate-300">
                            Recovery Authorization Records
                        </h3>

                    </div>

                    <p className="text-xs leading-relaxed text-slate-500">
                        Associate each fictional record with one
                        recovered layer key.
                    </p>

                    {records.map(record => {

                        const id =
                            readString(record, 'id')

                        const purpose =
                            readString(record, 'purpose')

                        const description =
                            readString(record, 'description')

                        const selectedKey =
                            answer.fields[id] ?? ''

                        const assigned =
                            selectedKey.length > 0

                        return (

                            <article
                                key={id}
                                className={`space-y-4 rounded-xl border p-4 ${
                                    assigned
                                        ? 'border-amber-500/30 bg-amber-950/20'
                                        : 'border-slate-800 bg-slate-900'
                                }`}
                            >

                                <div className="flex items-center justify-between gap-2">

                                    <span className="font-mono text-sm font-semibold text-amber-300">
                                        {id}
                                    </span>

                                    <span className={`rounded-md px-2 py-1 text-xs ${
                                        assigned
                                            ? 'bg-amber-500/10 text-amber-300'
                                            : 'bg-slate-800 text-slate-500'
                                    }`}>

                                        {assigned
                                            ? 'ASSIGNED'
                                            : 'UNASSIGNED'}

                                    </span>

                                </div>

                                <h4 className="font-semibold">
                                    {purpose || 'Recovery Record'}
                                </h4>

                                <p className="text-sm leading-relaxed text-slate-400">
                                    {description}
                                </p>

                                <div className="space-y-2">

                                    <label
                                        htmlFor={`authorization-${id}`}
                                        className="text-xs font-semibold text-slate-400"
                                    >
                                        Recovered Layer Key
                                    </label>

                                    <select
                                        id={`authorization-${id}`}
                                        value={selectedKey}
                                        disabled={readOnly}
                                        onChange={event =>
                                            updateAssignment(
                                                id,
                                                event.target.value,
                                            )
                                        }
                                        className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-3 text-sm text-slate-100 outline-none focus:border-amber-500 disabled:opacity-50"
                                    >

                                        <option value="">
                                            Select recovered key...
                                        </option>

                                        {recoveredKeys.map(item => {

                                            const unavailable =
                                                isAssignedElsewhere(
                                                    id,
                                                    item.key,
                                                )

                                            return (

                                                <option
                                                    key={item.layerNumber}
                                                    value={item.key}
                                                    disabled={unavailable}
                                                >

                                                    L{item.layerNumber}
                                                    {' — '}
                                                    {layerNames[item.layerNumber]}
                                                    {unavailable
                                                        ? ' (Assigned)'
                                                        : ''}

                                                </option>

                                            )
                                        })}

                                    </select>

                                    {assigned && (

                                        <p className="break-all rounded-lg bg-slate-950 p-2 font-mono text-xs text-amber-200">
                                            {selectedKey}
                                        </p>

                                    )}

                                </div>

                            </article>

                        )
                    })}

                </div>

            </div>

            {/* ASSIGNMENT PROGRESS */}

            <div className="space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4">

                <div className="flex items-center justify-between">

                    <h3 className="text-sm font-semibold">
                        Authorization Progress
                    </h3>

                    <span className="font-bold text-amber-300">
                        {assignedCount}/{requiredCount}
                    </span>

                </div>

                <div
                    role="progressbar"
                    aria-label="Authorization assignments"
                    aria-valuemin={0}
                    aria-valuemax={requiredCount}
                    aria-valuenow={Math.min(
                        assignedCount,
                        requiredCount,
                    )}
                    className="h-2 overflow-hidden rounded-full bg-slate-800"
                >

                    <div
                        className="h-full rounded-full bg-amber-500 transition-all"
                        style={{
                            width: `${progress}%`,
                        }}
                    />

                </div>

                <div className="flex items-center gap-2 text-xs text-slate-400">

                    {uniqueAssignments
                        ? <CheckCircle2 className="h-4 w-4" />
                        : <AlertCircle className="h-4 w-4 text-amber-400" />}

                    {uniqueAssignments
                        ? 'No duplicate key assignments'
                        : 'Duplicate key assignments detected'}

                </div>

                <p className="text-xs text-slate-500">

                    {validAnswer
                        ? 'All required assignments are provided.'
                        : 'Complete all seven unique assignments.'}

                </p>

            </div>

            {/* SUBMISSION RESULT */}

            {currentResult && (

                <div
                    role="status"
                    className={`flex items-start gap-3 rounded-xl border p-4 ${
                        currentResult.correct
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                            : 'border-amber-500/30 bg-amber-500/10 text-amber-300'
                    }`}
                >

                    {currentResult.correct
                        ? <CheckCircle2 className="h-5 w-5 shrink-0" />
                        : <AlertCircle className="h-5 w-5 shrink-0" />}

                    <div className="min-w-0 flex-1">

                        <p className="font-semibold">

                            {currentResult.correct
                                ? 'Vault Authorization Verified'
                                : 'Authorization Verification Unsuccessful'}

                        </p>

                        <p className="mt-1 text-sm">
                            {currentResult.message}
                        </p>

                        {currentResult.correct && (

                            <p className="mt-2 text-sm font-semibold">

                                Awarded Score:
                                {' '}
                                {currentResult.awardedScore}
                                {' / '}
                                {currentResult.phaseMaxScore}

                            </p>

                        )}

                    </div>

                </div>

            )}

            {/* ACTIONS */}

            <footer className="flex flex-wrap items-center justify-between gap-4 border-t border-slate-800 pt-4">

                <div>

                    <p className="text-sm text-slate-400">

                        Assigned Keys:
                        {' '}

                        <span className="font-bold text-amber-300">
                            {assignedCount}/{requiredCount}
                        </span>

                    </p>

                    <p className="mt-1 text-xs text-slate-500">
                        Final verification is handled by the simulation backend.
                    </p>

                </div>

                <div className="flex flex-wrap gap-2">

                    <button
                        type="button"
                        disabled={readOnly}
                        onClick={onReset}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-2 text-sm hover:bg-slate-800 disabled:opacity-50"
                    >

                        <RotateCcw className="h-4 w-4" />

                        Clear Assignments

                    </button>

                    <button
                        type="button"
                        disabled={
                            readOnly ||
                            !canSubmit ||
                            !validAnswer
                        }
                        onClick={onSubmit}
                        className="flex items-center gap-2 rounded-lg bg-amber-600 px-4 py-2 text-sm font-semibold text-white hover:bg-amber-500 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        <ShieldCheck className="h-5 w-5" />

                        {busy
                            ? 'Processing...'
                            : completed
                                ? 'Authorization Verified'
                                : 'Authorize Recovery Vault'}

                    </button>

                </div>

            </footer>

        </section>
    )
}
