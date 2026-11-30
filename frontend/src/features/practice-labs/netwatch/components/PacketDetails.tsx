import {
    Layers,
    ChevronDown,
    ChevronRight,
    CheckCircle2,
    PlusCircle,
    ArrowRight,
    MousePointer2,
    Lock,
} from 'lucide-react'

import type {
    NetworkPacketResponse,
    NetworkAssetResponse,
} from '../netwatch.types'

import {
    formatUtcTimestamp,
    resolveEndpointHostname,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface PacketDetailsProps {
    packet: NetworkPacketResponse | null

    assets: NetworkAssetResponse[]

    selectedPacketId: string | null

    evidenceLocked: boolean

    onSelectEvidence: (packetId: string) => void
}

// ==================================================
// PACKET DETAILS COMPONENT
// ==================================================

function PacketDetails({
                           packet,
                           assets,
                           selectedPacketId,
                           evidenceLocked,
                           onSelectEvidence,
                       }: PacketDetailsProps) {

    // ==============================================
    // EMPTY STATE
    // ==============================================

    if (!packet) {

        return (
            <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Layers
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Packet Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect packet protocol layers
                        </p>

                    </div>

                </div>

                <div className="flex min-h-52 flex-col items-center justify-center px-4 py-8 text-center">

                    <div className="rounded-full bg-slate-800 p-4">

                        <MousePointer2
                            size={30}
                            className="text-slate-500"
                        />

                    </div>

                    <h4 className="mt-4 text-sm font-semibold text-slate-200">
                        No packet selected
                    </h4>

                    <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">
                        Select a packet from the Packet List
                        to inspect its protocol layers and
                        metadata.
                    </p>

                </div>

            </section>
        )
    }

    // ==============================================
    // EVIDENCE STATE
    // ==============================================

    const isSelectedEvidence =
        packet.id === selectedPacketId

    // ==============================================
    // RESOLVE ENDPOINTS
    // ==============================================

    const sourceHostname =
        resolveEndpointHostname(
            packet.sourceIp,
            assets
        )

    const destinationHostname =
        resolveEndpointHostname(
            packet.destinationIp,
            assets
        )

    // ==============================================
    // PACKET METADATA
    // ==============================================

    const metadata = [
        {
            label: 'Frame Number',
            value: String(packet.frameNumber),
        },
        {
            label: 'Connection ID',
            value: packet.connectionId,
        },
        {
            label: 'Protocol',
            value: packet.protocol,
        },
        {
            label: 'Transport Protocol',
            value: packet.transportProtocol,
        },
        {
            label: 'Observed Length',
            value: `${packet.length} bytes`,
        },
        {
            label: 'Source Port',
            value: packet.sourcePort != null
                ? String(packet.sourcePort)
                : '—',
        },
        {
            label: 'Destination Port',
            value: packet.destinationPort != null
                ? String(packet.destinationPort)
                : '—',
        },
    ]

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <Layers
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Packet Details
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect protocol layers and metadata
                        </p>

                    </div>

                </div>

                <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 font-mono text-xs font-medium text-sky-400">

                    {packet.id}

                </span>

            </div>

            {/* ================================== */}
            {/* PACKET METADATA                    */}
            {/* ================================== */}

            <div className="mt-5 grid grid-cols-2 gap-3 xl:grid-cols-3">

                {metadata.map(item => (

                    <div
                        key={item.label}
                        className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3"
                    >

                        <p className="text-xs text-slate-500">
                            {item.label}
                        </p>

                        <p className="mt-1.5 break-all font-mono text-sm font-medium text-slate-200">
                            {item.value}
                        </p>

                    </div>

                ))}

            </div>

            {/* ================================== */}
            {/* CAPTURE TIMESTAMP                  */}
            {/* ================================== */}

            <div className="mt-3 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                <p className="text-xs text-slate-500">
                    Capture Timestamp
                </p>

                <p className="mt-1.5 break-all font-mono text-xs text-slate-200">

                    {formatUtcTimestamp(
                        packet.timestamp
                    )}

                </p>

            </div>

            {/* ================================== */}
            {/* NETWORK ENDPOINTS                  */}
            {/* ================================== */}

            <div className="mt-5 rounded-lg border border-slate-800 bg-slate-950 p-4">

                <h4 className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                    Network Endpoints
                </h4>

                <div className="mt-4 grid grid-cols-[minmax(0,1fr)_auto_minmax(0,1fr)] items-center gap-3">

                    {/* SOURCE */}

                    <div className="min-w-0">

                        <p className="text-xs text-slate-500">
                            Source
                        </p>

                        <p className="mt-1 break-all text-sm font-semibold text-slate-200">
                            {sourceHostname}
                        </p>

                        {sourceHostname !== packet.sourceIp && (

                            <p className="mt-1 break-all font-mono text-xs text-slate-400">
                                {packet.sourceIp}
                            </p>

                        )}

                    </div>

                    <ArrowRight
                        size={20}
                        className="shrink-0 text-sky-400"
                    />

                    {/* DESTINATION */}

                    <div className="min-w-0 text-right">

                        <p className="text-xs text-slate-500">
                            Destination
                        </p>

                        <p className="mt-1 break-all text-sm font-semibold text-slate-200">
                            {destinationHostname}
                        </p>

                        {destinationHostname !== packet.destinationIp && (

                            <p className="mt-1 break-all font-mono text-xs text-slate-400">
                                {packet.destinationIp}
                            </p>

                        )}

                    </div>

                </div>

            </div>

            {/* ================================== */}
            {/* PACKET SUMMARY                     */}
            {/* ================================== */}

            <div className="mt-5">

                <h4 className="text-sm font-semibold text-slate-200">
                    Packet Summary
                </h4>

                <div className="mt-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                    <p className="break-words text-xs leading-relaxed text-slate-300">

                        {packet.info}

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* PROTOCOL LAYERS                    */}
            {/* ================================== */}

            <div className="mt-5">

                <div className="flex items-center justify-between gap-3">

                    <h4 className="text-sm font-semibold text-slate-200">
                        Protocol Layers
                    </h4>

                    <span className="text-xs text-slate-500">

                        {packet.protocolLayers.length}{' '}

                        {packet.protocolLayers.length === 1
                            ? 'layer'
                            : 'layers'}

                    </span>

                </div>

                {packet.protocolLayers.length === 0 ? (

                    <div className="mt-3 rounded-lg border border-slate-800 bg-slate-950/50 p-4 text-center text-xs text-slate-500">

                        No protocol layers available.

                    </div>

                ) : (

                    <div
                        key={packet.id}
                        className="mt-3 space-y-2"
                    >

                        {packet.protocolLayers.map(
                            (layer, layerIndex) => (

                                <details
                                    key={`${layerIndex}-${layer.name}`}
                                    open={layerIndex === 0}
                                    className="group overflow-hidden rounded-lg border border-slate-700 bg-slate-950/50"
                                >

                                    {/* LAYER HEADER */}

                                    <summary className="flex cursor-pointer list-none items-center gap-2 bg-slate-800/70 px-3 py-3 transition-colors hover:bg-slate-800 [&::-webkit-details-marker]:hidden">

                                        <ChevronRight
                                            size={15}
                                            className="shrink-0 text-slate-400 group-open:hidden"
                                        />

                                        <ChevronDown
                                            size={15}
                                            className="hidden shrink-0 text-slate-400 group-open:block"
                                        />

                                        <span className="min-w-0 flex-1 break-words text-xs font-medium text-slate-200">

                                            {layer.name}

                                        </span>

                                        <span className="shrink-0 text-[11px] text-slate-500">

                                            {layer.fields.length}{' '}

                                            {layer.fields.length === 1
                                                ? 'field'
                                                : 'fields'}

                                        </span>

                                    </summary>

                                    {/* LAYER FIELDS */}

                                    <div className="divide-y divide-slate-800 border-t border-slate-700 px-3">

                                        {layer.fields.length === 0 ? (

                                            <p className="py-3 text-xs text-slate-500">
                                                No fields available.
                                            </p>

                                        ) : (

                                            layer.fields.map(
                                                (field, fieldIndex) => (

                                                    <div
                                                        key={`${fieldIndex}-${field.name}`}
                                                        className="grid gap-1 py-2.5 sm:grid-cols-[minmax(0,2fr)_minmax(0,3fr)] sm:gap-3"
                                                    >

                                                        <span className="break-words text-xs text-slate-500">

                                                            {field.name}

                                                        </span>

                                                        <span className="whitespace-pre-wrap break-all font-mono text-xs leading-relaxed text-slate-300">

                                                            {field.value}

                                                        </span>

                                                    </div>

                                                )
                                            )

                                        )}

                                    </div>

                                </details>

                            )
                        )}

                    </div>

                )}

            </div>

            {/* ================================== */}
            {/* EVIDENCE SELECTION                 */}
            {/* ================================== */}

            <div className="mt-5 border-t border-slate-800 pt-5">

                <h4 className="text-sm font-semibold text-slate-200">
                    Investigation Evidence
                </h4>

                <p className="mt-2 text-xs leading-relaxed text-slate-400">

                    Select this packet if its recorded
                    information supports your investigation.

                </p>

                <button
                    type="button"
                    disabled={
                        evidenceLocked ||
                        isSelectedEvidence
                    }
                    onClick={() => {

                        if (
                            !evidenceLocked &&
                            !isSelectedEvidence
                        ) {

                            onSelectEvidence(packet.id)
                        }
                    }}
                    className={`
                        mt-4 flex w-full items-center
                        justify-center gap-2 rounded-lg
                        px-4 py-3 text-sm font-medium
                        transition-colors
                        ${
                        isSelectedEvidence
                            ? 'cursor-default border border-emerald-500/30 bg-emerald-500/10 text-emerald-400'
                            : evidenceLocked
                                ? 'cursor-not-allowed border border-slate-700 bg-slate-800 text-slate-500'
                                : 'bg-sky-600 text-white hover:bg-sky-500'
                    }
                    `}
                >

                    {isSelectedEvidence ? (

                        <>

                            <CheckCircle2 size={17} />

                            Selected as Evidence

                        </>

                    ) : evidenceLocked ? (

                        <>

                            <Lock size={17} />

                            Evidence Selection Locked

                        </>

                    ) : (

                        <>

                            <PlusCircle size={17} />

                            Select as Evidence

                        </>

                    )}

                </button>

                {evidenceLocked && (

                    <div className="mt-3 flex items-start gap-2 text-xs leading-relaxed text-slate-500">

                        <Lock
                            size={13}
                            className="mt-0.5 shrink-0"
                        />

                        <p>
                            Investigation evidence has been
                            verified and can no longer be changed.
                        </p>

                    </div>

                )}

            </div>

        </section>
    )
}

export default PacketDetails