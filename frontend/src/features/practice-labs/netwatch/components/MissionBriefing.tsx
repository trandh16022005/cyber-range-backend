
import {
    BookOpen,
    Target,
    ChevronRight,
    ChevronDown,
    Info,
} from 'lucide-react'

import type {
    NetWatchResponse,
} from '../netwatch.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface MissionBriefingProps {
    challenge: NetWatchResponse
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5 text-slate-100'

// ==================================================
// MISSION BRIEFING COMPONENT
// ==================================================

function MissionBriefing({
                             challenge,
                         }: MissionBriefingProps) {

    return (
        <section className={panelClassName}>

            {/* ================================== */}
            {/* SECTION HEADER                     */}
            {/* ================================== */}

            <div className="flex items-start gap-3">

                <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                    <BookOpen
                        size={24}
                        aria-hidden="true"
                        className="text-sky-400"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h2 className="text-xl font-bold text-slate-100">

                        Mission Briefing

                    </h2>

                    <p className="mt-1 text-sm leading-relaxed text-slate-400">

                        Review your mission objectives and
                        investigation instructions before
                        analyzing the captured network traffic.

                    </p>

                </div>

            </div>

            {/* ================================== */}
            {/* MISSION OBJECTIVE                  */}
            {/* ================================== */}

            <div className="mt-5 rounded-lg border border-slate-700 bg-slate-950/60 p-4">

                <div className="flex items-center gap-2">

                    <Target
                        size={19}
                        aria-hidden="true"
                        className="shrink-0 text-sky-400"
                    />

                    <h3 className="text-sm font-semibold text-slate-100">

                        Mission Objective

                    </h3>

                </div>

                <p className="mt-3 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">

                    {challenge.objective}

                </p>

            </div>

            {/* ================================== */}
            {/* EXPANDABLE MISSION BRIEFING        */}
            {/* ================================== */}

            <details
                open
                className="group mt-4 overflow-hidden rounded-lg border border-slate-700 bg-slate-950/50"
            >

                <summary className="flex cursor-pointer list-none items-center gap-3 bg-slate-800/70 px-4 py-4 transition-colors hover:bg-slate-800 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-sky-400 [&::-webkit-details-marker]:hidden">

                    <ChevronRight
                        size={18}
                        aria-hidden="true"
                        className="shrink-0 text-slate-400 group-open:hidden"
                    />

                    <ChevronDown
                        size={18}
                        aria-hidden="true"
                        className="hidden shrink-0 text-slate-400 group-open:block"
                    />

                    <BookOpen
                        size={18}
                        aria-hidden="true"
                        className="shrink-0 text-sky-400"
                    />

                    <span className="min-w-0 flex-1 break-words text-sm font-semibold text-slate-200">

                        Full Mission Briefing

                    </span>

                    <span
                        aria-hidden="true"
                        className="hidden shrink-0 text-xs text-slate-500 sm:block"
                    >

                        <span className="group-open:hidden">

                            Expand

                        </span>

                        <span className="hidden group-open:inline">

                            Collapse

                        </span>

                    </span>

                </summary>

                {/* ============================== */}
                {/* BACKEND MISSION CONTENT        */}
                {/* ============================== */}

                <div className="border-t border-slate-700 p-4 sm:p-5">

                    <div className="whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">

                        {challenge.missionBriefing}

                    </div>

                </div>

            </details>

            {/* ================================== */}
            {/* SIMULATION NOTICE                  */}
            {/* ================================== */}

            {challenge.capture.simulated && (

                <div className="mt-4 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-4">

                    <Info
                        size={19}
                        aria-hidden="true"
                        className="mt-0.5 shrink-0 text-sky-400"
                    />

                    <div className="min-w-0">

                        <h3 className="text-sm font-semibold text-sky-400">

                            Simulated Training Environment

                        </h3>

                        <p className="mt-2 text-xs leading-relaxed text-slate-400">

                            This challenge uses simulated
                            historical network records for
                            educational investigation.

                            Analyze the provided evidence
                            within the NetWatch workspace.
                            No live network testing is required.

                        </p>

                    </div>

                </div>

            )}

        </section>
    )
}

export default MissionBriefing
