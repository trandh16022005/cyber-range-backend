import { useMemo } from 'react'

import {
    Activity,
    Network,
    Layers,
    FileCode,
    Info,
    CheckCircle2,
    Lock,
} from 'lucide-react'

import type {
    NetWatchResponse,
    PacketFiltersState,
} from '../netwatch.types'

import {
    filterNetworkPackets,
    validatePacketFilters,
} from '../netwatch.utils'

import PacketFilters from './PacketFilters'
import PacketList from './PacketList'
import PacketDetails from './PacketDetails'
import PacketData from './PacketData'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface PacketAnalyzerProps {
    challenge: NetWatchResponse

    filters: PacketFiltersState

    activePacketId: string | null

    selectedPacketId: string | null

    evidenceLocked: boolean

    onFiltersChange: (
        filters: PacketFiltersState
    ) => void

    onInspectPacket: (
        packetId: string
    ) => void

    onSelectPacket: (
        packetId: string
    ) => void
}

// ==================================================
// PACKET ANALYZER COMPONENT
// ==================================================

function PacketAnalyzer({
                            challenge,
                            filters,
                            activePacketId,
                            selectedPacketId,
                            evidenceLocked,
                            onFiltersChange,
                            onInspectPacket,
                            onSelectPacket,
                        }: PacketAnalyzerProps) {

    // ==============================================
    // DATASET
    // ==============================================

    const packets = challenge.packets

    const assets = challenge.assets

    // ==============================================
    // FILTER VALIDATION
    // ==============================================

    const validationError =
        validatePacketFilters(filters)

    // ==============================================
    // FILTERED PACKETS
    // ==============================================

    const filteredPackets = useMemo(
        () => filterNetworkPackets(
            packets,
            assets,
            filters
        ),
        [packets, assets, filters]
    )

    // ==============================================
    // RESOLVE ACTIVE PACKET
    // ==============================================

    const activePacket = useMemo(() => {

        if (filteredPackets.length === 0) {
            return null
        }

        const requestedPacket =
            filteredPackets.find(
                packet =>
                    packet.id === activePacketId
            )

        if (requestedPacket) {
            return requestedPacket
        }

        return filteredPackets.reduce(
            (first, current) =>
                current.frameNumber < first.frameNumber
                    ? current
                    : first
        )

    }, [filteredPackets, activePacketId])

    // ==============================================
    // EFFECTIVE ACTIVE PACKET ID
    // ==============================================

    const effectiveActivePacketId =
        activePacket?.id ?? null

    // ==============================================
    // SELECTED EVIDENCE
    // ==============================================

    const selectedPacket = useMemo(
        () => packets.find(
            packet =>
                packet.id === selectedPacketId
        ) ?? null,
        [packets, selectedPacketId]
    )

    // ==============================================
    // EVIDENCE VISIBILITY
    // ==============================================

    const selectedEvidenceVisible =
        selectedPacket !== null &&
        filteredPackets.some(
            packet =>
                packet.id === selectedPacket.id
        )

    const selectedEvidenceHidden =
        selectedPacket !== null &&
        !selectedEvidenceVisible

    // ==============================================
    // INSPECT PACKET
    // ==============================================

    function handleInspectPacket(
        packetId: string
    ) {

        const exists =
            filteredPackets.some(
                packet =>
                    packet.id === packetId
            )

        if (!exists) {
            return
        }

        onInspectPacket(packetId)
    }

    // ==============================================
    // SELECT PACKET EVIDENCE
    // ==============================================

    function handleSelectPacket(
        packetId: string
    ) {

        if (evidenceLocked) {
            return
        }

        if (packetId === selectedPacketId) {
            return
        }

        if (packetId !== effectiveActivePacketId) {
            return
        }

        onSelectPacket(packetId)
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <div className="min-w-0 space-y-5 text-slate-100">

            {/* ================================== */}
            {/* MODULE HEADER                      */}
            {/* ================================== */}

            <section className="rounded-xl border border-slate-700 bg-slate-900 p-5">

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex min-w-0 items-start gap-3">

                        <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                            <Activity
                                size={25}
                                className="text-sky-400"
                            />

                        </div>

                        <div className="min-w-0">

                            <h2 className="text-lg font-semibold text-slate-100">

                                Packet Analyzer

                            </h2>

                            <p className="mt-1 text-sm leading-relaxed text-slate-400">

                                Inspect captured network traffic,
                                analyze protocol layers and
                                identify relevant investigation
                                evidence.

                            </p>

                        </div>

                    </div>

                    {challenge.capture.simulated && (

                        <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 text-xs font-medium text-sky-400">

                            Simulated Capture

                        </span>

                    )}

                </div>

                {/* ============================== */}
                {/* CAPTURE INFORMATION            */}
                {/* ============================== */}

                <div className="mt-5 flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                    <Info
                        size={16}
                        className="mt-0.5 shrink-0 text-slate-500"
                    />

                    <div className="min-w-0">

                        <p className="break-words text-xs font-medium text-slate-300">

                            {challenge.capture.name}

                        </p>

                        <p className="mt-1 text-xs leading-relaxed text-slate-500">

                            Packet timestamps are displayed in UTC.
                            Inspecting a packet does not automatically
                            select it as investigation evidence.

                        </p>

                    </div>

                </div>

                {/* ============================== */}
                {/* ANALYSIS SUMMARY               */}
                {/* ============================== */}

                <div className="mt-5 grid grid-cols-2 gap-3 xl:grid-cols-4">

                    {/* CAPTURED PACKETS */}

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <Network
                                size={15}
                                className="shrink-0 text-slate-500"
                            />

                            <p className="text-xs text-slate-500">

                                Captured Packets

                            </p>

                        </div>

                        <p className="mt-2 font-mono text-xl font-semibold text-slate-100">

                            {packets.length}

                        </p>

                    </div>

                    {/* MATCHING PACKETS */}

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <Activity
                                size={15}
                                className="shrink-0 text-sky-400"
                            />

                            <p className="text-xs text-slate-500">

                                Matching Packets

                            </p>

                        </div>

                        <p className="mt-2 font-mono text-xl font-semibold text-sky-400">

                            {filteredPackets.length}

                        </p>

                    </div>

                    {/* ACTIVE PACKET */}

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            <Layers
                                size={15}
                                className="shrink-0 text-slate-500"
                            />

                            <p className="text-xs text-slate-500">

                                Active Packet

                            </p>

                        </div>

                        <p className="mt-2 break-all font-mono text-sm font-semibold text-slate-200">

                            {effectiveActivePacketId ?? 'None'}

                        </p>

                    </div>

                    {/* SELECTED EVIDENCE */}

                    <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <div className="flex items-center gap-2">

                            {evidenceLocked ? (

                                <Lock
                                    size={15}
                                    className="shrink-0 text-slate-500"
                                />

                            ) : (

                                <CheckCircle2
                                    size={15}
                                    className={
                                        selectedPacket
                                            ? 'shrink-0 text-emerald-400'
                                            : 'shrink-0 text-slate-500'
                                    }
                                />

                            )}

                            <p className="text-xs text-slate-500">

                                Packet Evidence

                            </p>

                        </div>

                        <p className={`
                            mt-2 break-all font-mono
                            text-sm font-semibold
                            ${
                            selectedPacket
                                ? 'text-emerald-400'
                                : 'text-slate-500'
                        }
                        `}>

                            {selectedPacket?.id ?? 'Not selected'}

                        </p>

                    </div>

                </div>

            </section>

            {/* ================================== */}
            {/* PACKET FILTERS                     */}
            {/* ================================== */}

            <PacketFilters
                packets={packets}
                assets={assets}
                filters={filters}
                filteredCount={filteredPackets.length}
                onFiltersChange={onFiltersChange}
            />

            {/* ================================== */}
            {/* HIDDEN EVIDENCE NOTICE             */}
            {/* ================================== */}

            {selectedEvidenceHidden && (

                <div
                    role="status"
                    className="flex items-start gap-3 rounded-lg border border-slate-700 bg-slate-900 p-4"
                >

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-sky-400"
                    />

                    <div className="min-w-0">

                        <p className="text-sm font-medium text-slate-200">

                            Selected evidence is outside the
                            current filter results

                        </p>

                        <p className="mt-1 break-words text-xs leading-relaxed text-slate-400">

                            Packet{' '}

                            <span className="font-mono font-medium text-emerald-400">

                                {selectedPacket?.id}

                            </span>

                            {' '}remains selected as investigation
                            evidence. Changing packet filters
                            does not remove your selected evidence.

                        </p>

                    </div>

                </div>

            )}

            {/* ================================== */}
            {/* PACKET LIST                        */}
            {/* ================================== */}

            <PacketList
                packets={filteredPackets}
                assets={assets}
                activePacketId={effectiveActivePacketId}
                selectedPacketId={selectedPacketId}
                onPacketClick={handleInspectPacket}
            />

            {/* ================================== */}
            {/* PACKET INSPECTION WORKSPACE        */}
            {/* ================================== */}

            <section className="min-w-0 space-y-3">

                <div className="flex flex-wrap items-center justify-between gap-3 px-1">

                    <div className="flex items-center gap-2">

                        <FileCode
                            size={18}
                            className="text-slate-400"
                        />

                        <h3 className="text-sm font-semibold text-slate-200">

                            Packet Inspection Workspace

                        </h3>

                    </div>

                    {activePacket && (

                        <span className="font-mono text-xs text-sky-400">

                            {activePacket.id}

                        </span>

                    )}

                </div>

                {validationError && (

                    <p className="px-1 text-xs leading-relaxed text-slate-500">

                        Correct the invalid packet filters
                        to resume packet inspection.

                    </p>

                )}

                <div className="grid min-w-0 items-start gap-5 2xl:grid-cols-[minmax(0,3fr)_minmax(0,2fr)]">

                    {/* ========================== */}
                    {/* PACKET DETAILS             */}
                    {/* ========================== */}

                    <PacketDetails
                        packet={activePacket}
                        assets={assets}
                        selectedPacketId={selectedPacketId}
                        evidenceLocked={evidenceLocked}
                        onSelectEvidence={handleSelectPacket}
                    />

                    {/* ========================== */}
                    {/* APPLICATION DATA           */}
                    {/* ========================== */}

                    <PacketData
                        packet={activePacket}
                    />

                </div>

            </section>

        </div>
    )
}

export default PacketAnalyzer