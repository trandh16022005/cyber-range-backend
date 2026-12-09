import { Info } from 'lucide-react'

import type {
    OSIVaultToolContext,
} from './osivault-tool.types'

import {
    resolveOSIVaultTool,
} from './osivault-tool.registry'

import PhysicalRecoveryTool from './PhysicalRecoveryTool'
import DataLinkRecoveryTool from './DataLinkRecoveryTool'
import NetworkRecoveryTool from './NetworkRecoveryTool'
import TransportRecoveryTool from './TransportRecoveryTool'
import SessionRecoveryTool from './SessionRecoveryTool'
import PresentationRecoveryTool from './PresentationRecoveryTool'
import ApplicationRecoveryTool from './ApplicationRecoveryTool'

// ==================================================
// PROPS
// ==================================================

type OSIVaultToolRendererProps = {
    context: OSIVaultToolContext
}

// ==================================================
// UNSUPPORTED TOOL
// ==================================================

function UnsupportedTool({
                             context,
                         }: OSIVaultToolRendererProps) {

    return (
        <div className="rounded-lg border
                        border-amber-700/40
                        bg-amber-950/20 p-4">

            <div className="flex items-start gap-3">

                <Info
                    size={20}
                    className="mt-0.5 shrink-0 text-amber-400"
                />

                <div className="min-w-0">

                    <p className="text-sm font-semibold text-amber-300">

                        Recovery Tool Unavailable

                    </p>

                    <p className="mt-2 text-xs leading-relaxed text-slate-400">

                        A specialized recovery tool is not
                        registered for this mission.

                        You can continue using the standard
                        mission investigation panel.

                    </p>

                    <div className="mt-3 grid gap-2 sm:grid-cols-2">

                        <div className="rounded-md border
                                        border-slate-700
                                        bg-slate-950 p-3">

                            <p className="text-xs text-slate-500">

                                Mission ID

                            </p>

                            <p className="mt-1 break-all
                                          font-mono text-xs
                                          text-slate-200">

                                {context.missionId}

                            </p>

                        </div>

                        <div className="rounded-md border
                                        border-slate-700
                                        bg-slate-950 p-3">

                            <p className="text-xs text-slate-500">

                                Tool ID

                            </p>

                            <p className="mt-1 break-all
                                          font-mono text-xs
                                          text-slate-200">

                                {context.toolId}

                            </p>

                        </div>

                    </div>

                </div>

            </div>

        </div>
    )
}

// ==================================================
// RECOVERY TOOL RENDERER
// ==================================================

function OSIVaultToolRenderer({
                                  context,
                              }: OSIVaultToolRendererProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    // Validate the layer and tool combination.

    if (!tool) {

        return (
            <UnsupportedTool context={context} />
        )
    }

    // Reset local tool state when switching missions.

    const componentKey =
        `${context.missionId}:${context.layerNumber}:${context.toolId}`

    // Dispatch to the corresponding recovery component.

    switch (tool.layer) {

        case 1:

            return (
                <PhysicalRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 2:

            return (
                <DataLinkRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 3:

            return (
                <NetworkRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 4:

            return (
                <TransportRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 5:

            return (
                <SessionRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 6:

            return (
                <PresentationRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        case 7:

            return (
                <ApplicationRecoveryTool
                    key={componentKey}
                    context={context}
                />
            )

        default:

            return (
                <UnsupportedTool context={context} />
            )
    }
}

export default OSIVaultToolRenderer
