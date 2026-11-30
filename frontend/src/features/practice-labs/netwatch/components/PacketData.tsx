import {
    FileCode,
    FileText,
    Code,
    Info,
    MousePointer2,
} from 'lucide-react'

import type {
    NetworkPacketResponse,
} from '../netwatch.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface PacketDataProps {
    packet: NetworkPacketResponse | null
}

// ==================================================
// PACKET DATA COMPONENT
// ==================================================

function PacketData({
                        packet,
                    }: PacketDataProps) {

    // ==============================================
    // APPLICATION DATA
    // ==============================================

    const applicationData =
        packet?.applicationData ?? ''

    const hasApplicationData =
        applicationData.trim().length > 0

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            {/* ================================== */}
            {/* HEADER                             */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-sky-500/10 p-2.5">

                        <FileCode
                            size={22}
                            className="text-sky-400"
                        />

                    </div>

                    <div>

                        <h3 className="font-semibold">
                            Application Data
                        </h3>

                        <p className="mt-1 text-xs text-slate-400">
                            Inspect simulated application-layer records
                        </p>

                    </div>

                </div>

                {packet && (

                    <span className="rounded-md border border-sky-500/20 bg-sky-500/10 px-2.5 py-1 font-mono text-xs font-medium text-sky-400">

                        {packet.protocol}

                    </span>

                )}

            </div>

            {/* ================================== */}
            {/* NO PACKET SELECTED                 */}
            {/* ================================== */}

            {!packet ? (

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
                        to inspect its application data.

                    </p>

                </div>

            ) : (

                <>

                    {/* ========================== */}
                    {/* PACKET INFORMATION         */}
                    {/* ========================== */}

                    <div className="mt-5 grid grid-cols-2 gap-3">

                        <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                            <p className="text-xs text-slate-500">
                                Packet ID
                            </p>

                            <p className="mt-1.5 break-all font-mono text-sm font-medium text-slate-200">

                                {packet.id}

                            </p>

                        </div>

                        <div className="min-w-0 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                            <p className="text-xs text-slate-500">
                                Transport Protocol
                            </p>

                            <p className="mt-1.5 break-all font-mono text-sm font-medium text-slate-200">

                                {packet.transportProtocol}

                            </p>

                        </div>

                    </div>

                    {/* ========================== */}
                    {/* APPLICATION DATA VIEWER    */}
                    {/* ========================== */}

                    <div className="mt-5 overflow-hidden rounded-lg border border-slate-700">

                        {/* VIEWER HEADER */}

                        <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-700 bg-slate-800 px-4 py-3">

                            <div className="flex items-center gap-2">

                                <Code
                                    size={16}
                                    className="text-slate-400"
                                />

                                <span className="text-xs font-medium text-slate-300">

                                    Application Record

                                </span>

                            </div>

                            <span className="text-xs text-slate-500">

                                Read-only

                            </span>

                        </div>

                        {/* ====================== */}
                        {/* APPLICATION CONTENT    */}
                        {/* ====================== */}

                        {hasApplicationData ? (

                            <pre
                                key={packet.id}
                                tabIndex={0}
                                aria-label={`Application data for ${packet.id}`}
                                className="max-h-[360px] min-h-32 overflow-auto whitespace-pre-wrap break-all bg-slate-950 p-4 font-mono text-xs leading-relaxed text-sky-200 outline-none focus-visible:ring-1 focus-visible:ring-inset focus-visible:ring-sky-500"
                            >

                                {applicationData}

                            </pre>

                        ) : (

                            /* ================== */
                            /* NO APPLICATION DATA */
                            /* ================== */

                            <div className="flex min-h-40 flex-col items-center justify-center bg-slate-950 px-5 py-8 text-center">

                                <FileText
                                    size={28}
                                    className="text-slate-600"
                                />

                                <h4 className="mt-3 text-sm font-medium text-slate-300">

                                    No application data

                                </h4>

                                <p className="mt-2 max-w-sm text-xs leading-relaxed text-slate-500">

                                    No application-layer content
                                    is available for this packet
                                    in the captured dataset.

                                </p>

                            </div>

                        )}

                    </div>

                    {/* ========================== */}
                    {/* DATA AVAILABILITY NOTICE   */}
                    {/* ========================== */}

                    <div className="mt-4 flex items-start gap-2 rounded-lg border border-slate-800 bg-slate-950/50 p-3">

                        <Info
                            size={16}
                            className="mt-0.5 shrink-0 text-slate-500"
                        />

                        <div className="space-y-1">

                            <p className="text-xs font-medium text-slate-400">

                                Simulated Application Data

                            </p>

                            <p className="text-xs leading-relaxed text-slate-500">

                                This viewer displays application
                                records supplied by the simulated
                                network capture. It does not
                                display raw packet bytes or
                                decrypt encrypted traffic.

                            </p>

                        </div>

                    </div>

                </>

            )}

        </section>
    )
}

export default PacketData