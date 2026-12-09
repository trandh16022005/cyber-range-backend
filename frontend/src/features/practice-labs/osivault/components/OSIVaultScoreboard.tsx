import {
    CheckCircle2,
    FolderOpen,
    KeyRound,
    Trophy,
} from 'lucide-react'

import {
    calculateProgress,
    formatScore,
} from '../osivault.utils'

import type {
    OSIVaultWorkspace,
    OSIVaultSessionResponse,
    OSIVaultArtifactCollection,
} from '../osivault.types'

interface OSIVaultScoreboardProps {

    workspace: OSIVaultWorkspace

    session: OSIVaultSessionResponse | null

    artifacts: OSIVaultArtifactCollection | null
}

export default function OSIVaultScoreboard({
                                               workspace,
                                               session,
                                               artifacts,
                                           }: OSIVaultScoreboardProps) {

    const statistics = [

        {
            label: 'Total Score',

            value: session?.totalScore ?? 0,

            maximum: workspace.maxScore,

            icon: Trophy,

            color: 'text-amber-300',

            bar: 'bg-amber-400',
        },

        {
            label: 'Completed Missions',

            value: session?.completedMissions ?? 0,

            maximum: workspace.totalMissions,

            icon: CheckCircle2,

            color: 'text-cyan-300',

            bar: 'bg-cyan-400',
        },

        {
            label: 'Recovered Layer Keys',

            value: session?.recoveredLayerKeys ?? 0,

            maximum: workspace.totalLayers,

            icon: KeyRound,

            color: 'text-violet-300',

            bar: 'bg-violet-400',
        },

        {
            label: 'Verified Artifacts',

            value: artifacts?.collectedArtifacts ?? 0,

            maximum: workspace.totalMissions,

            icon: FolderOpen,

            color: 'text-emerald-300',

            bar: 'bg-emerald-400',
        },
    ]

    return (

        <section className="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:grid-cols-4">

            {statistics.map(item => {

                const Icon = item.icon

                const progress = calculateProgress(
                    item.value,
                    item.maximum,
                )

                return (

                    <div
                        key={item.label}
                        className="rounded-xl border border-slate-800 bg-slate-950 p-4"
                    >

                        <div className="flex items-center justify-between gap-3">

                            <p className="text-xs font-medium uppercase tracking-wide text-slate-400">
                                {item.label}
                            </p>

                            <Icon
                                size={19}
                                className={item.color}
                            />

                        </div>

                        <div className="mt-4 flex items-baseline gap-2">

                            <span className={`font-mono text-2xl font-bold ${item.color}`}>
                                {formatScore(item.value)}
                            </span>

                            <span className="font-mono text-sm text-slate-500">
                                / {formatScore(item.maximum)}
                            </span>

                        </div>

                        <div
                            role="progressbar"
                            aria-label={item.label}
                            aria-valuenow={progress}
                            aria-valuemin={0}
                            aria-valuemax={100}
                            className="mt-4 h-1.5 overflow-hidden rounded-full bg-slate-800"
                        >

                            <div
                                className={`h-full rounded-full transition-all duration-500 ${item.bar}`}
                                style={{
                                    width: `${progress}%`,
                                }}
                            />

                        </div>

                        <p className="mt-2 text-right font-mono text-xs text-slate-500">
                            {progress.toFixed(1)}%
                        </p>

                    </div>
                )
            })}

        </section>
    )
}
