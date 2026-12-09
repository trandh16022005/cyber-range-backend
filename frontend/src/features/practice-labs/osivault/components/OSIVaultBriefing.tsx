import {
    ArrowRight,
    Clock,
    Database,
    KeyRound,
    Layers,
    Radio,
    Target,
} from 'lucide-react'

import type {
    OSIVaultWorkspace,
} from '../osivault.types'

interface OSIVaultBriefingProps {

    workspace: OSIVaultWorkspace

    busy: boolean

    onStart: () => void
}

export default function OSIVaultBriefing({
                                             workspace,
                                             busy,
                                             onStart,
                                         }: OSIVaultBriefingProps) {

    const statistics = [

        {
            label: 'OSI Layers',
            value: workspace.totalLayers,
            icon: Layers,
        },

        {
            label: 'Recovery Missions',
            value: workspace.totalMissions,
            icon: Target,
        },

        {
            label: 'Layer Keys',
            value: workspace.totalLayers,
            icon: KeyRound,
        },

        {
            label: 'Maximum Score',
            value: workspace.maxScore,
            icon: Database,
        },
    ]

    return (

        <section className="overflow-hidden rounded-2xl border border-slate-800 bg-slate-950">

            <div className="border-b border-cyan-900/50 bg-gradient-to-br from-cyan-950/60 via-slate-950 to-slate-950 p-6 md:p-10">

                <div className="inline-flex items-center gap-2 rounded-full border border-cyan-500/30 bg-cyan-500/10 px-3 py-1.5 text-xs text-cyan-300">

                    <Radio size={14} />

                    INCOMING TRANSMISSION

                </div>

                <p className="mt-6 font-mono text-xs tracking-widest text-slate-400">
                    {workspace.organization}
                </p>

                <h2 className="mt-3 text-3xl font-bold text-white md:text-4xl">
                    {workspace.operation}
                </h2>

                <p className="mt-3 font-mono text-sm text-cyan-400">
                    STATION: {workspace.station} / YEAR: {workspace.year}
                </p>

                <div className="mt-6 whitespace-pre-line text-sm leading-8 text-slate-300 md:text-base">

                    {workspace.briefing}

                </div>

            </div>

            <div className="grid gap-3 p-6 sm:grid-cols-2 xl:grid-cols-4">

                {statistics.map(item => {

                    const Icon = item.icon

                    return (

                        <div
                            key={item.label}
                            className="rounded-xl border border-slate-800 bg-slate-900/70 p-4"
                        >

                            <Icon
                                size={22}
                                className="text-cyan-400"
                            />

                            <p className="mt-4 font-mono text-2xl font-bold text-white">
                                {item.value}
                            </p>

                            <p className="mt-1 text-xs text-slate-400">
                                {item.label}
                            </p>

                        </div>
                    )
                })}

            </div>

            <div className="px-6 pb-6">

                <div className="rounded-xl border border-slate-800 bg-slate-900/50 p-5">

                    <h3 className="flex items-center gap-2 font-semibold text-white">

                        <Target
                            size={18}
                            className="text-cyan-400"
                        />

                        Mission Objectives

                    </h3>

                    <div className="mt-4 space-y-3">

                        {workspace.objectives.map((objective, index) => (

                            <div
                                key={`${index}-${objective}`}
                                className="flex items-start gap-3"
                            >

                                <span className="font-mono text-sm text-cyan-400">
                                    {String(index + 1).padStart(2, '0')}
                                </span>

                                <p className="text-sm leading-6 text-slate-300">
                                    {objective}
                                </p>

                            </div>
                        ))}

                    </div>

                </div>

                <div className="mt-5 flex flex-wrap items-center gap-5 text-sm text-slate-400">

                    <span className="inline-flex items-center gap-2">

                        <Clock size={16} />

                        Estimated: {workspace.estimatedMinutes} minutes

                    </span>

                    {!workspace.timeLimitEnabled && (

                        <span className="text-emerald-400">
                            No time limit
                        </span>
                    )}

                </div>

                <div className="mt-6 rounded-xl border border-amber-500/20 bg-amber-500/5 p-4 text-sm leading-6 text-amber-200">

                    This workstation uses simulated records and fictional
                    recovery artifacts. All missions are performed inside
                    the OSIVault environment.

                </div>

                <button
                    type="button"
                    disabled={busy}
                    onClick={onStart}
                    className="mt-6 inline-flex w-full items-center justify-center gap-3 rounded-xl bg-cyan-600 px-6 py-4 font-semibold text-white transition hover:bg-cyan-500 disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto"
                >

                    {busy
                        ? 'Initializing...'
                        : 'Initialize Recovery Operation'}

                    <ArrowRight size={18} />

                </button>

            </div>

        </section>
    )
}
