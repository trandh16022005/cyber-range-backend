import type { ReactNode } from 'react'

import {
    Wrench,
    ShieldCheck,
    Layers,
} from 'lucide-react'

import type {
    OSIVaultToolDefinition,
} from './osivault-tool.types'

type OSIVaultToolShellProps = {
    tool: OSIVaultToolDefinition
    children: ReactNode
    disabled?: boolean
}

function OSIVaultToolShell({
                               tool,
                               children,
                               disabled = false,
                           }: OSIVaultToolShellProps) {

    return (
        <section
            className="min-w-0 overflow-hidden rounded-xl
                       border border-slate-700 bg-slate-950"
        >
            {/* Tool header */}

            <header
                className="flex flex-wrap items-center
                           justify-between gap-3 border-b
                           border-slate-700 bg-slate-900 p-4"
            >
                <div className="flex min-w-0 items-center gap-3">

                    <div
                        className="shrink-0 rounded-lg
                                   bg-cyan-500/10 p-3"
                    >
                        <Wrench
                            size={20}
                            className="text-cyan-400"
                        />
                    </div>

                    <div className="min-w-0">

                        <p className="text-xs font-medium text-cyan-400">
                            OSIVAULT RECOVERY TOOL
                        </p>

                        <h3 className="mt-1 text-sm font-semibold text-slate-100">
                            {tool.title}
                        </h3>

                    </div>

                </div>

                <span
                    className="inline-flex items-center gap-2
                               rounded-md border border-slate-700
                               bg-slate-800 px-3 py-1.5
                               text-xs text-slate-300"
                >
                    <Layers size={14} />

                    Layer {tool.layer}
                </span>

            </header>

            {/* Tool description */}

            <div
                className="border-b border-slate-800
                           px-4 py-3 text-xs leading-relaxed
                           text-slate-400"
            >
                {tool.description}
            </div>

            {/* Tool workspace */}

            <fieldset
                disabled={disabled}
                className="min-w-0 space-y-4 p-4
                           disabled:opacity-70"
            >
                {children}
            </fieldset>

            {/* Simulation notice */}

            <footer
                className="flex items-center gap-2
                           border-t border-slate-800
                           bg-slate-900 px-4 py-3
                           text-xs text-slate-400"
            >
                <ShieldCheck
                    size={15}
                    className="shrink-0 text-emerald-400"
                />

                Synthetic Data · Controlled Simulation
            </footer>

        </section>
    )
}

export default OSIVaultToolShell
