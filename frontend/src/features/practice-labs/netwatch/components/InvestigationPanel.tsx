
import type {
    ReactNode,
} from 'react'

import {
    ClipboardList,
    Monitor,
    Network,
    Layers,
    ShieldAlert,
    CheckCircle2,
    Circle,
    ArrowRight,
    X,
    Lock,
    Send,
    Loader2,
    AlertCircle,
    Info,
    Target,
} from 'lucide-react'

import type {
    NetWatchResponse,
    IncidentClassification,
    InvestigationResponse,
} from '../netwatch.types'

import {
    INCIDENT_CLASSIFICATION_OPTIONS,
    resolveInvestigationEvidence,
    resolveEndpointHostname,
    formatIncidentClassification,
    formatDeviceType,
    isValidIncidentClassification,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface InvestigationPanelProps {
    challenge: NetWatchResponse

    selectedAssetId: string | null
    selectedConnectionId: string | null
    selectedPacketId: string | null
    selectedAlertId: string | null

    incidentClassification: IncidentClassification | null

    evidenceLocked: boolean
    isSubmitting: boolean
    submissionDisabled: boolean

    investigationResult: InvestigationResponse | null
    error: string | null

    onInspectAsset: (assetId: string) => void
    onInspectConnection: (connectionId: string) => void
    onInspectPacket: (packetId: string) => void
    onInspectAlert: (alertId: string) => void

    onRemoveAsset: () => void
    onRemoveConnection: () => void
    onRemovePacket: () => void
    onRemoveAlert: () => void

    onClassificationChange: (
        classification: IncidentClassification | null
    ) => void

    onSubmit: () => void
}

// ==================================================
// EVIDENCE CARD PROPS
// ==================================================

interface EvidenceCardProps {
    title: string
    icon: ReactNode

    recordId: string | null
    invalidSelection: boolean

    emptyDescription: string
    canEdit: boolean

    children?: ReactNode

    onInspect: () => void
    onRemove: () => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5 text-slate-100'

const focusClassName =
    'focus-visible:outline-2 ' +
    'focus-visible:outline-sky-400'

const actionButtonClassName =
    'inline-flex items-center justify-center gap-1.5 ' +
    'rounded-md px-2.5 py-2 text-xs font-medium ' +
    'transition-colors ' + focusClassName

// ==================================================
// EVIDENCE FIELD
// ==================================================

function EvidenceField({
                           label,
                           children,
                       }: {
    label: string
    children: ReactNode
}) {

    return (
        <div className="min-w-0">

            <dt className="text-xs text-slate-500">
                {label}
            </dt>

            <dd className="mt-1 break-words text-xs leading-relaxed text-slate-300">
                {children}
            </dd>

        </div>
    )
}

// ==================================================
// EVIDENCE CARD
// ==================================================

function EvidenceCard({
                          title,
                          icon,
                          recordId,
                          invalidSelection,
                          emptyDescription,
                          canEdit,
                          children,
                          onInspect,
                          onRemove,
                      }: EvidenceCardProps) {

    const isSelected = recordId !== null

    const canRemove =
        canEdit &&
        (isSelected || invalidSelection)

    const cardStyle = isSelected
        ? 'border-emerald-500/30 bg-emerald-500/5'
        : invalidSelection
            ? 'border-amber-500/30 bg-amber-500/5'
            : 'border-slate-700 bg-slate-950/50'

    function handleInspect() {

        if (isSelected) {
            onInspect()
        }
    }

    function handleRemove() {

        if (canRemove) {
            onRemove()
        }
    }

    return (
        <section className={`min-w-0 rounded-lg border p-4 ${cardStyle}`}>

            {/* CARD HEADER */}

            <div className="flex items-center gap-2">

                <span className={
                    isSelected
                        ? 'shrink-0 text-emerald-400'
                        : 'shrink-0 text-slate-400'
                }>
                    {icon}
                </span>

                <h4 className="min-w-0 flex-1 break-words text-sm font-semibold text-slate-200">
                    {title}
                </h4>

                {isSelected ? (

                    <CheckCircle2
                        size={17}
                        aria-hidden="true"
                        className="shrink-0 text-emerald-400"
                    />

                ) : invalidSelection ? (

                    <AlertCircle
                        size={17}
                        aria-hidden="true"
                        className="shrink-0 text-amber-400"
                    />

                ) : (

                    <Circle
                        size={17}
                        aria-hidden="true"
                        className="shrink-0 text-slate-600"
                    />

                )}

            </div>

            {/* SELECTED EVIDENCE */}

            {isSelected ? (

                <>

                    <div className="mt-3 flex flex-wrap items-center gap-2">

                        <span className="break-all rounded-md border border-emerald-500/20 bg-emerald-500/10 px-2 py-1 font-mono text-xs font-medium text-emerald-400">
                            {recordId}
                        </span>

                        <span className="text-xs text-emerald-400">
                            Selected
                        </span>

                    </div>

                    <dl className="mt-3 space-y-3">
                        {children}
                    </dl>

                </>

            ) : invalidSelection ? (

                <div className="mt-3">

                    <p className="text-xs font-medium text-amber-400">
                        Evidence unavailable
                    </p>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">
                        The selected record is not available
                        in the current challenge dataset.
                    </p>

                </div>

            ) : (

                <div className="mt-3">

                    <p className="text-xs font-medium text-slate-500">
                        Not selected
                    </p>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">
                        {emptyDescription}
                    </p>

                </div>

            )}

            {/* EVIDENCE ACTIONS */}

            {(isSelected || invalidSelection) && (

                <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-slate-700/60 pt-3">

                    {isSelected && (

                        <button
                            type="button"
                            onClick={handleInspect}
                            aria-label={`Inspect ${title}`}
                            className={`${actionButtonClassName} border border-sky-500/20 bg-sky-500/10 text-sky-400 hover:bg-sky-500/20`}
                        >

                            <ArrowRight
                                size={14}
                                aria-hidden="true"
                            />

                            Inspect

                        </button>

                    )}

                    <button
                        type="button"
                        disabled={!canRemove}
                        onClick={handleRemove}
                        aria-label={`Remove ${title}`}
                        className={`${actionButtonClassName} border border-slate-700 text-slate-400 hover:border-red-500/30 hover:bg-red-500/10 hover:text-red-400 disabled:cursor-not-allowed disabled:opacity-40`}
                    >

                        <X
                            size={14}
                            aria-hidden="true"
                        />

                        Remove

                    </button>

                </div>

            )}

        </section>
    )
}

// ==================================================
// INVESTIGATION PANEL
// ==================================================

function InvestigationPanel({
                                challenge,

                                selectedAssetId,
                                selectedConnectionId,
                                selectedPacketId,
                                selectedAlertId,

                                incidentClassification,

                                evidenceLocked,
                                isSubmitting,
                                submissionDisabled,

                                investigationResult,
                                error,

                                onInspectAsset,
                                onInspectConnection,
                                onInspectPacket,
                                onInspectAlert,

                                onRemoveAsset,
                                onRemoveConnection,
                                onRemovePacket,
                                onRemoveAlert,

                                onClassificationChange,
                                onSubmit,
                            }: InvestigationPanelProps) {

    // ==============================================
    // RESOLVE INVESTIGATION EVIDENCE
    // ==============================================

    const evidence = resolveInvestigationEvidence(
        challenge,
        {
            selectedAssetId,
            selectedConnectionId,
            selectedPacketId,
            selectedAlertId,
            incidentClassification,
        }
    )

    const {
        asset,
        connection,
        packet,
        alert,
        selectedFieldCount,
        isReady,
    } = evidence

    const classification =
        evidence.incidentClassification

    // ==============================================
    // DERIVED BUSINESS STATE
    // ==============================================

    const canEditEvidence =
        !evidenceLocked &&
        !isSubmitting

    const canSubmit =
        isReady &&
        !evidenceLocked &&
        !isSubmitting &&
        !submissionDisabled

    const isInvestigationVerified =
        investigationResult?.correct === true &&
        investigationResult.status === 'FLAG_UNLOCKED'

    // ==============================================
    // EVENT HANDLERS
    // ==============================================

    function handleClassificationChange(
        value: IncidentClassification | null
    ) {

        if (!canEditEvidence) {
            return
        }

        if (
            value !== null &&
            !isValidIncidentClassification(value)
        ) {
            return
        }

        if (value !== incidentClassification) {
            onClassificationChange(value)
        }
    }

    function handleSubmit() {

        if (!canSubmit) {
            return
        }

        onSubmit()
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className={panelClassName}>

            {/* ================================== */}
            {/* PANEL HEADER                       */}
            {/* ================================== */}

            <div className="flex items-start gap-3">

                <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                    <ClipboardList
                        size={24}
                        aria-hidden="true"
                        className="text-sky-400"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-lg font-bold text-slate-100">
                        Investigation Panel
                    </h2>

                    <p className="mt-1 text-xs leading-relaxed text-slate-400">
                        Collect evidence and classify
                        the observed security incident.
                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* EVIDENCE COMPLETENESS              */}
            {/* ================================== */}

            <div className="mt-5 rounded-lg border border-slate-700 bg-slate-950/60 p-4">

                <div className="flex flex-wrap items-center justify-between gap-2">

                    <span className="text-sm font-medium text-slate-300">
                        Evidence Completeness
                    </span>

                    <span
                        aria-live="polite"
                        className={`text-lg font-bold tabular-nums ${
                            isReady
                                ? 'text-emerald-400'
                                : 'text-sky-400'
                        }`}
                    >

                        {selectedFieldCount} / 5

                    </span>

                </div>

                <div
                    role="progressbar"
                    aria-label="Investigation fields selected"
                    aria-valuemin={0}
                    aria-valuemax={5}
                    aria-valuenow={selectedFieldCount}
                    className="mt-3 h-2 overflow-hidden rounded-full bg-slate-800"
                >

                    <div
                        className={`h-full rounded-full transition-all ${
                            isReady
                                ? 'bg-emerald-500'
                                : 'bg-sky-500'
                        }`}
                        style={{
                            width: `${selectedFieldCount / 5 * 100}%`,
                        }}
                    />

                </div>

                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                    {isReady
                        ? 'All required investigation fields are selected.'
                        : 'Select four evidence records and one incident classification.'}

                </p>

            </div>

            {/* ================================== */}
            {/* EVIDENCE LOCK NOTICE               */}
            {/* ================================== */}

            {evidenceLocked && (

                <div className="mt-4 flex items-start gap-3 rounded-lg border border-emerald-500/20 bg-emerald-500/5 p-3">

                    <Lock
                        size={17}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-emerald-400"
                    />

                    <div className="min-w-0">

                        <p className="text-xs font-semibold text-emerald-400">
                            Investigation Evidence Locked
                        </p>

                        <p className="mt-1.5 text-xs leading-relaxed text-slate-400">
                            Evidence has been verified.
                            You may inspect selected records,
                            but cannot change the investigation.
                        </p>

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* EVIDENCE SELECTION                 */}
            {/* ================================== */}

            <div className="mt-5 space-y-3">

                {/* ASSET EVIDENCE */}

                <EvidenceCard
                    title="Asset Evidence"
                    icon={<Monitor size={18} aria-hidden="true" />}
                    recordId={asset?.id ?? null}
                    invalidSelection={
                        selectedAssetId !== null &&
                        asset === null
                    }
                    emptyDescription="Select a relevant asset from Network Topology or Asset Inventory."
                    canEdit={canEditEvidence}
                    onInspect={() => {
                        if (asset) {
                            onInspectAsset(asset.id)
                        }
                    }}
                    onRemove={onRemoveAsset}
                >

                    {asset && (

                        <>

                            <EvidenceField label="Hostname">
                                {asset.hostname}
                            </EvidenceField>

                            <EvidenceField label="IP Address">

                                <span className="font-mono">
                                    {asset.ipAddress}
                                </span>

                            </EvidenceField>

                            <EvidenceField label="Device Type">
                                {formatDeviceType(asset.deviceType)}
                            </EvidenceField>

                        </>

                    )}

                </EvidenceCard>

                {/* CONNECTION EVIDENCE */}

                <EvidenceCard
                    title="Connection Evidence"
                    icon={<Network size={18} aria-hidden="true" />}
                    recordId={connection?.id ?? null}
                    invalidSelection={
                        selectedConnectionId !== null &&
                        connection === null
                    }
                    emptyDescription="Select a relevant connection from Network Connections."
                    canEdit={canEditEvidence}
                    onInspect={() => {
                        if (connection) {
                            onInspectConnection(connection.id)
                        }
                    }}
                    onRemove={onRemoveConnection}
                >

                    {connection && (

                        <>

                            <EvidenceField label="Source">

                                <span className="block">
                                    {resolveEndpointHostname(
                                        connection.sourceIp,
                                        challenge.assets
                                    )}
                                </span>

                                <span className="mt-1 block break-all font-mono text-slate-400">
                                    {connection.sourceIp}
                                </span>

                            </EvidenceField>

                            <EvidenceField label="Destination">

                                <span className="block">
                                    {resolveEndpointHostname(
                                        connection.destinationIp,
                                        challenge.assets
                                    )}
                                </span>

                                <span className="mt-1 block break-all font-mono text-slate-400">
                                    {connection.destinationIp}
                                </span>

                            </EvidenceField>

                            <EvidenceField label="Protocol">
                                {connection.protocol}
                            </EvidenceField>

                        </>

                    )}

                </EvidenceCard>

                {/* PACKET EVIDENCE */}

                <EvidenceCard
                    title="Packet Evidence"
                    icon={<Layers size={18} aria-hidden="true" />}
                    recordId={packet?.id ?? null}
                    invalidSelection={
                        selectedPacketId !== null &&
                        packet === null
                    }
                    emptyDescription="Select a relevant packet from Packet Analyzer."
                    canEdit={canEditEvidence}
                    onInspect={() => {
                        if (packet) {
                            onInspectPacket(packet.id)
                        }
                    }}
                    onRemove={onRemovePacket}
                >

                    {packet && (

                        <>

                            <EvidenceField label="Frame Number">
                                {packet.frameNumber}
                            </EvidenceField>

                            <EvidenceField label="Protocol">
                                {packet.protocol}
                            </EvidenceField>

                            <EvidenceField label="Packet Summary">

                                <span className="whitespace-pre-wrap">
                                    {packet.info}
                                </span>

                            </EvidenceField>

                        </>

                    )}

                </EvidenceCard>

                {/* ALERT EVIDENCE */}

                <EvidenceCard
                    title="Alert Evidence"
                    icon={<ShieldAlert size={18} aria-hidden="true" />}
                    recordId={alert?.id ?? null}
                    invalidSelection={
                        selectedAlertId !== null &&
                        alert === null
                    }
                    emptyDescription="Select a relevant recorded alert from Security Center."
                    canEdit={canEditEvidence}
                    onInspect={() => {
                        if (alert) {
                            onInspectAlert(alert.id)
                        }
                    }}
                    onRemove={onRemoveAlert}
                >

                    {alert && (

                        <>

                            <EvidenceField label="Alert Title">
                                {alert.title}
                            </EvidenceField>

                            <EvidenceField label="Recorded Severity">
                                {alert.severity}
                            </EvidenceField>

                        </>

                    )}

                </EvidenceCard>

            </div>

            {/* ================================== */}
            {/* INCIDENT CLASSIFICATION            */}
            {/* ================================== */}

            <div className="mt-5 border-t border-slate-700 pt-5">

                <fieldset disabled={!canEditEvidence}>

                    <legend className="flex items-center gap-2 text-sm font-semibold text-slate-200">

                        <Target
                            size={18}
                            aria-hidden="true"
                            className="text-sky-400"
                        />

                        Incident Classification

                    </legend>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">
                        Select the classification that best
                        explains your collected evidence.
                    </p>

                    <div className="mt-4 space-y-2">

                        {INCIDENT_CLASSIFICATION_OPTIONS.map(option => {

                            const isSelected =
                                classification === option.value

                            return (

                                <label
                                    key={option.value}
                                    className={`flex items-start gap-3 rounded-lg border p-3 transition-colors ${
                                        isSelected
                                            ? 'border-emerald-500/30 bg-emerald-500/5'
                                            : 'border-slate-700 bg-slate-950/50'
                                    } ${
                                        canEditEvidence
                                            ? 'cursor-pointer hover:border-sky-500/40'
                                            : 'cursor-not-allowed'
                                    }`}
                                >

                                    <input
                                        type="radio"
                                        name="netwatch-incident-classification"
                                        value={option.value}
                                        checked={isSelected}
                                        disabled={!canEditEvidence}
                                        onChange={() =>
                                            handleClassificationChange(
                                                option.value
                                            )
                                        }
                                        className={`mt-0.5 h-4 w-4 shrink-0 accent-emerald-500 ${focusClassName}`}
                                    />

                                    <span className={`min-w-0 break-words text-xs leading-relaxed ${
                                        isSelected
                                            ? 'font-medium text-emerald-400'
                                            : 'text-slate-300'
                                    }`}>

                                        {option.label}

                                    </span>

                                </label>

                            )
                        })}

                    </div>

                </fieldset>

                {/* CLASSIFICATION SUMMARY */}

                <div className="mt-3 flex flex-wrap items-center justify-between gap-2">

                    <p className="min-w-0 break-words text-xs text-slate-400">

                        Selected: {' '}

                        <span className={
                            classification
                                ? 'font-medium text-emerald-400'
                                : 'text-slate-500'
                        }>

                            {formatIncidentClassification(
                                classification
                            )}

                        </span>

                    </p>

                    {incidentClassification !== null && (

                        <button
                            type="button"
                            disabled={!canEditEvidence}
                            onClick={() =>
                                handleClassificationChange(null)
                            }
                            className={`${actionButtonClassName} text-slate-400 hover:bg-slate-800 hover:text-slate-200 disabled:cursor-not-allowed disabled:opacity-40`}
                        >

                            <X
                                size={14}
                                aria-hidden="true"
                            />

                            Clear

                        </button>

                    )}

                </div>

            </div>

            {/* ================================== */}
            {/* INVESTIGATION GUIDANCE             */}
            {/* ================================== */}

            <div className="mt-4 flex items-start gap-2 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                <Info
                    size={16}
                    aria-hidden="true"
                    className="mt-0.5 shrink-0 text-sky-400"
                />

                <p className="text-xs leading-relaxed text-slate-400">
                    Selected records are not automatically
                    considered correct. Correlate the evidence
                    before submitting your investigation.
                </p>

            </div>

            {/* ================================== */}
            {/* INVESTIGATION FEEDBACK             */}
            {/* ================================== */}

            {error ? (

                <div
                    role="alert"
                    className="mt-4 flex items-start gap-3 rounded-lg border border-red-500/30 bg-red-500/10 p-3"
                >

                    <AlertCircle
                        size={18}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-red-400"
                    />

                    <div className="min-w-0">

                        <p className="text-xs font-semibold text-red-400">
                            Investigation Request Failed
                        </p>

                        <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">
                            {error}
                        </p>

                    </div>

                </div>

            ) : investigationResult && !isSubmitting ? (

                <div
                    role="status"
                    className={`mt-4 flex items-start gap-3 rounded-lg border p-3 ${
                        isInvestigationVerified
                            ? 'border-emerald-500/30 bg-emerald-500/10'
                            : 'border-amber-500/30 bg-amber-500/10'
                    }`}
                >

                    {isInvestigationVerified ? (

                        <CheckCircle2
                            size={18}
                            aria-hidden="true"
                            className="mt-0.5 shrink-0 text-emerald-400"
                        />

                    ) : (

                        <AlertCircle
                            size={18}
                            aria-hidden="true"
                            className="mt-0.5 shrink-0 text-amber-400"
                        />

                    )}

                    <div className="min-w-0">

                        <p className={`text-xs font-semibold ${
                            isInvestigationVerified
                                ? 'text-emerald-400'
                                : 'text-amber-400'
                        }`}>

                            {isInvestigationVerified
                                ? 'Investigation Verified'
                                : 'Investigation Not Verified'}

                        </p>

                        <p className="mt-2 whitespace-pre-wrap break-words text-xs leading-relaxed text-slate-300">

                            {investigationResult.message}

                        </p>

                    </div>

                </div>

            ) : null}

            {/* ================================== */}
            {/* SUBMIT INVESTIGATION               */}
            {/* ================================== */}

            <div className="mt-5 border-t border-slate-700 pt-5">

                <button
                    type="button"
                    disabled={!canSubmit}
                    aria-busy={isSubmitting}
                    onClick={handleSubmit}
                    className={`flex w-full items-center justify-center gap-2 rounded-lg px-4 py-3 text-sm font-semibold transition-colors ${focusClassName} ${
                        evidenceLocked
                            ? 'cursor-default border border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
                            : canSubmit
                                ? 'bg-sky-600 text-white hover:bg-sky-500'
                                : 'cursor-not-allowed border border-slate-700 bg-slate-800 text-slate-500'
                    }`}
                >

                    {isSubmitting ? (

                        <>

                            <Loader2
                                size={18}
                                aria-hidden="true"
                                className="animate-spin"
                            />

                            Submitting Investigation...

                        </>

                    ) : evidenceLocked ? (

                        <>

                            <CheckCircle2
                                size={18}
                                aria-hidden="true"
                            />

                            Investigation Verified

                        </>

                    ) : (

                        <>

                            <Send
                                size={17}
                                aria-hidden="true"
                            />

                            Submit Investigation

                        </>

                    )}

                </button>

                <p className="mt-3 text-center text-xs leading-relaxed text-slate-500">

                    {isSubmitting
                        ? 'Waiting for investigation verification.'
                        : evidenceLocked
                            ? 'Your verified investigation is locked.'
                            : !isReady
                                ? 'Complete all five investigation fields before submitting.'
                                : submissionDisabled
                                    ? 'Investigation submission is temporarily unavailable.'
                                    : 'Submit your collected evidence for verification.'}

                </p>

            </div>

        </section>
    )
}

export default InvestigationPanel
