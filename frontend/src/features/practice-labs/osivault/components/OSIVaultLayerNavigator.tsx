import {
    Activity,
    AppWindow,
    ArrowRight,
    CheckCircle2,
    ChevronDown,
    ChevronRight,
    FileCode2,
    Globe2,
    KeyRound,
    Layers,
    Lock,
    Network,
    Radio,
    ShieldCheck,
    Vault,
    Workflow,
} from 'lucide-react'

import { useState } from 'react'

import {
    formatScore,
    missionStatusLabels,
    isMissionAccessible,
} from '../osivault.utils'

import type {
    OSIVaultWorkspace,
    OSIVaultSessionResponse,
    OSIVaultLayerNumber,
    OSIVaultMissionStatus,
} from '../osivault.types'

interface OSIVaultLayerNavigatorProps {

    workspace: OSIVaultWorkspace

    session: OSIVaultSessionResponse | null

    selectedMissionId: string | null

    busy: boolean

    onSelectMission: (missionId: string) => void

    onOpenFinalVault: () => void
}

const layerIcons = {

    1: Radio,

    2: Network,

    3: Globe2,

    4: Activity,

    5: Workflow,

    6: FileCode2,

    7: AppWindow,
}

export default function OSIVaultLayerNavigator({
                                                   workspace,
                                                   session,
                                                   selectedMissionId,
                                                   busy,
                                                   onSelectMission,
                                                   onOpenFinalVault,
                                               }: OSIVaultLayerNavigatorProps) {

    const [expandedLayers, setExpandedLayers] =
        useState<OSIVaultLayerNumber[]>([])

    const [collapsedLayers, setCollapsedLayers] =
        useState<OSIVaultLayerNumber[]>([])

    function toggleLayer(
        layerNumber: OSIVaultLayerNumber,
        expanded: boolean,
    ) {

        if (expanded) {

            setExpandedLayers(previous =>
                previous.filter(
                    number => number !== layerNumber,
                ),
            )

            setCollapsedLayers(previous => [

                ...previous.filter(
                    number => number !== layerNumber,
                ),

                layerNumber,
            ])

        } else {

            setCollapsedLayers(previous =>
                previous.filter(
                    number => number !== layerNumber,
                ),
            )

            setExpandedLayers(previous => [

                ...previous.filter(
                    number => number !== layerNumber,
                ),

                layerNumber,
            ])
        }
    }

    const finalUnlocked =
        session?.finalChallengeUnlocked ?? false

    return (

        <aside className="rounded-2xl border border-slate-800 bg-slate-950 p-4">

            <div className="flex items-center gap-2">

                <Layers
                    size={19}
                    className="text-cyan-400"
                />

                <h2 className="font-semibold text-white">
                    OSI Recovery Chain
                </h2>

            </div>

            <p className="mt-2 text-xs leading-5 text-slate-500">
                Recover each layer to unlock the next stage.
            </p>

            <div className="mt-5 space-y-3">

                {workspace.layers.map(layer => {

                    const Icon =
                        layerIcons[layer.layerNumber]

                    const progress =
                        session?.layers.find(
                            item =>
                                item.layerNumber ===
                                layer.layerNumber,
                        )

                    const layerMissions =
                        session?.missions.filter(
                            mission =>
                                mission.layerNumber ===
                                layer.layerNumber,
                        ) ?? []

                    const accessible =
                        session?.attemptId != null &&
                        layerMissions.some(
                            mission =>
                                isMissionAccessible(
                                    mission.status,
                                ),
                        )

                    const completed =
                        progress?.completed ?? false

                    const containsSelectedMission =
                        layer.missions.some(
                            mission =>
                                mission.missionId ===
                                selectedMissionId,
                        )

                    const containsCurrentMission =
                        layer.missions.some(
                            mission =>
                                mission.missionId ===
                                session?.currentMissionId,
                        )

                    const expanded =
                        !collapsedLayers.includes(
                            layer.layerNumber,
                        ) &&
                        (
                            expandedLayers.includes(
                                layer.layerNumber,
                            ) ||
                            containsSelectedMission ||
                            containsCurrentMission
                        )

                    const borderStyle =
                        completed
                            ? 'border-emerald-500/30'
                            : containsSelectedMission
                                ? 'border-cyan-500/40'
                                : 'border-slate-800'

                    return (

                        <div
                            key={layer.layerNumber}
                            className={`overflow-hidden rounded-xl border bg-slate-900/60 ${borderStyle}`}
                        >

                            <button
                                type="button"
                                disabled={busy || !accessible}
                                aria-expanded={expanded}
                                onClick={() =>
                                    toggleLayer(
                                        layer.layerNumber,
                                        expanded,
                                    )
                                }
                                className="flex w-full items-center gap-3 p-3 text-left transition hover:bg-slate-800/70 disabled:cursor-not-allowed"
                            >

                                <div className={`rounded-lg p-2 ${
                                    completed
                                        ? 'bg-emerald-500/10 text-emerald-300'
                                        : accessible
                                            ? 'bg-cyan-500/10 text-cyan-300'
                                            : 'bg-slate-800 text-slate-500'
                                }`}>

                                    <Icon size={18} />

                                </div>

                                <div className="min-w-0 flex-1">

                                    <p className="font-mono text-[10px] tracking-widest text-slate-500">
                                        LAYER {layer.layerNumber}
                                    </p>

                                    <p className={`mt-1 text-sm font-semibold ${
                                        accessible
                                            ? 'text-slate-200'
                                            : 'text-slate-500'
                                    }`}>
                                        {layer.layerName}
                                    </p>

                                    <p className="mt-1 truncate text-[11px] text-slate-500">
                                        {layer.chapterName}
                                    </p>

                                </div>

                                {completed ? (

                                    <ShieldCheck
                                        size={17}
                                        className="text-emerald-400"
                                    />

                                ) : !accessible ? (

                                    <Lock
                                        size={15}
                                        className="text-slate-600"
                                    />

                                ) : expanded ? (

                                    <ChevronDown
                                        size={16}
                                        className="text-slate-400"
                                    />

                                ) : (

                                    <ChevronRight
                                        size={16}
                                        className="text-slate-400"
                                    />
                                )}

                            </button>

                            <div className="flex items-center justify-between px-3 pb-3 font-mono text-[11px] text-slate-500">

                                <span>
                                    {progress?.completedMissions ?? 0}
                                    /{layer.totalMissions} missions
                                </span>

                                <span>
                                    {formatScore(
                                        progress?.awardedScore ?? 0,
                                    )}
                                    /{layer.maxScore} pts
                                </span>

                            </div>

                            {expanded && accessible && (

                                <div className="space-y-1 border-t border-slate-800 bg-slate-950/60 p-2">

                                    {layer.missions.map(mission => {

                                        const missionProgress =
                                            session?.missions.find(
                                                item =>
                                                    item.missionId ===
                                                    mission.missionId,
                                            )

                                        const status:
                                            OSIVaultMissionStatus =
                                            missionProgress?.status ??
                                            'LOCKED'

                                        const selected =
                                            mission.missionId ===
                                            selectedMissionId

                                        const missionAccessible =
                                            isMissionAccessible(status)

                                        return (

                                            <button
                                                key={mission.missionId}
                                                type="button"
                                                disabled={
                                                    busy ||
                                                    !missionAccessible
                                                }
                                                onClick={() =>
                                                    onSelectMission(
                                                        mission.missionId,
                                                    )
                                                }
                                                className={`flex w-full items-start gap-2 rounded-lg border p-2.5 text-left transition ${
                                                    selected
                                                        ? 'border-cyan-500/30 bg-cyan-500/10'
                                                        : 'border-transparent hover:bg-slate-800'
                                                } disabled:cursor-not-allowed disabled:opacity-50`}
                                            >

                                                <div className="mt-0.5">

                                                    {status === 'COMPLETED' ? (

                                                        <CheckCircle2
                                                            size={15}
                                                            className="text-emerald-400"
                                                        />

                                                    ) : status === 'LOCKED' ? (

                                                        <Lock
                                                            size={14}
                                                            className="text-slate-600"
                                                        />

                                                    ) : (

                                                        <ArrowRight
                                                            size={15}
                                                            className="text-cyan-400"
                                                        />
                                                    )}

                                                </div>

                                                <div className="min-w-0 flex-1">

                                                    <p className="font-mono text-[10px] text-slate-500">
                                                        {mission.missionId}
                                                    </p>

                                                    <p className={`mt-1 text-xs font-medium ${
                                                        selected
                                                            ? 'text-cyan-200'
                                                            : 'text-slate-300'
                                                    }`}>
                                                        {mission.title}
                                                    </p>

                                                    <p className="mt-1 text-[10px] text-slate-500">
                                                        {missionStatusLabels[status]}
                                                        {' · '}
                                                        {mission.maxScore} pts
                                                    </p>

                                                </div>

                                            </button>
                                        )
                                    })}

                                </div>
                            )}

                            {progress?.keyRecovered && (

                                <div className="flex items-center gap-2 border-t border-emerald-900/40 bg-emerald-500/5 px-3 py-2 text-xs text-emerald-300">

                                    <KeyRound size={13} />

                                    Layer Key Recovered

                                </div>
                            )}

                        </div>
                    )
                })}

            </div>

            <div className="my-5 border-t border-slate-800" />

            <button
                type="button"
                disabled={busy || !finalUnlocked}
                onClick={onOpenFinalVault}
                className={`flex w-full items-center gap-3 rounded-xl border p-4 text-left transition ${
                    finalUnlocked
                        ? 'border-violet-500/40 bg-violet-500/10 hover:bg-violet-500/20'
                        : 'border-slate-800 bg-slate-900/50 opacity-60'
                } disabled:cursor-not-allowed`}
            >

                <Vault
                    size={24}
                    className={
                        finalUnlocked
                            ? 'text-violet-300'
                            : 'text-slate-600'
                    }
                />

                <div className="flex-1">

                    <p className="font-semibold text-slate-200">
                        Final Vault
                    </p>

                    <p className="mt-1 text-xs text-slate-500">
                        {workspace.finalVault.title}
                    </p>

                    <p className="mt-2 font-mono text-xs text-violet-300">
                        {workspace.finalVault.maxScore} pts
                    </p>

                </div>

                {finalUnlocked ? (

                    <ChevronRight
                        size={18}
                        className="text-violet-300"
                    />

                ) : (

                    <Lock
                        size={16}
                        className="text-slate-600"
                    />
                )}

            </button>

        </aside>
    )
}
