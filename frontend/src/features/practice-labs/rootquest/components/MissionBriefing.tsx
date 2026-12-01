
import {
    BookOpen,
    Target,
    Shield,
    Info,
    ChevronDown,
} from 'lucide-react'

import type {
    RootQuestResponse,
} from '../rootquest.types'

interface MissionBriefingProps {
    challenge: RootQuestResponse
}

function MissionBriefing({
                             challenge,
                         }: MissionBriefingProps) {

    return (
        <section className="rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            <div className="flex items-center gap-3">

                <div className="rounded-xl bg-emerald-500/10 p-3">
                    <BookOpen
                        size={24}
                        className="text-emerald-400"
                    />
                </div>

                <div>

                    <h2 className="text-lg font-bold">
                        Mission Briefing
                    </h2>

                    <p className="mt-1 text-sm text-slate-400">
                        NovaTech Linux Training Environment
                    </p>

                </div>

            </div>

            <div className="mt-5 rounded-lg border border-slate-700 bg-slate-950/60 p-4">

                <h3 className="flex items-center gap-2 text-sm font-semibold">
                    <Target
                        size={18}
                        className="text-emerald-400"
                    />
                    Mission Objective
                </h3>

                <p className="mt-3 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-300">
                    {challenge.objective}
                </p>

            </div>

            <div className="mt-3 rounded-lg border border-amber-500/20 bg-amber-500/5 p-4">

                <h3 className="flex items-center gap-2 text-sm font-semibold text-amber-400">
                    <Shield size={18} />
                    Scenario Configuration
                </h3>

                <p className="mt-2 text-sm text-slate-200">
                    {challenge.vulnerabilityType}
                </p>

            </div>

            <details
                open
                className="group mt-4 overflow-hidden rounded-lg border border-slate-700"
            >

                <summary className="flex cursor-pointer list-none items-center justify-between bg-slate-800/70 p-4 text-sm font-semibold">

                    Full Mission Briefing

                    <ChevronDown
                        size={18}
                        className="transition-transform group-open:rotate-180"
                    />

                </summary>

                <p className="whitespace-pre-wrap break-words p-4 text-sm leading-relaxed text-slate-300">
                    {challenge.missionBriefing}
                </p>

            </details>

            {challenge.simulated && (

                <div className="mt-4 flex items-start gap-3 rounded-lg border border-sky-500/20 bg-sky-500/5 p-3">

                    <Info
                        size={18}
                        className="shrink-0 text-sky-400"
                    />

                    <p className="text-xs leading-relaxed text-slate-400">
                        All interactions use isolated application state
                        and a virtual file system. No commands are
                        executed on the host operating system.
                    </p>

                </div>

            )}

        </section>
    )
}

export default MissionBriefing
