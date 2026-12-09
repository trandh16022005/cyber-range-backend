import {
    ArrowLeft,
    RefreshCw,
    RotateCcw,
    Shield,
} from 'lucide-react'

import { Link } from 'react-router'

import type {
    OSIVaultWorkspace,
    OSIVaultSessionResponse,
} from '../osivault.types'

interface OSIVaultHeaderProps {

    workspace: OSIVaultWorkspace

    session: OSIVaultSessionResponse | null

    busy: boolean

    onRefresh: () => void

    onReset: () => void
}

export default function OSIVaultHeader({
                                           workspace,
                                           session,
                                           busy,
                                           onRefresh,
                                           onReset,
                                       }: OSIVaultHeaderProps) {

    const hasAttempt =
        session?.attemptId != null

    const statusLabel =
        session?.completed
            ? 'RECOVERY COMPLETE'
            : hasAttempt
                ? 'SESSION ACTIVE'
                : 'AWAITING INITIALIZATION'

    return (

        <header className="rounded-2xl border border-slate-800 bg-slate-950 p-5">

            <div className="flex flex-wrap items-center justify-between gap-4">

                <Link
                    to="/practice-labs"
                    className="inline-flex items-center gap-2 text-sm text-slate-400 transition hover:text-cyan-300"
                >
                    <ArrowLeft size={16} />

                    Practice Labs
                </Link>

                <div className="flex items-center gap-2">

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onRefresh}
                        className="inline-flex items-center gap-2 rounded-lg border border-slate-700 px-3 py-2 text-sm text-slate-300 transition hover:bg-slate-800 disabled:opacity-40"
                    >
                        <RefreshCw
                            size={15}
                            className={busy ? 'animate-spin' : ''}
                        />

                        Refresh
                    </button>

                    {hasAttempt && workspace.resetSupported && (

                        <button
                            type="button"
                            disabled={busy}
                            onClick={onReset}
                            className="inline-flex items-center gap-2 rounded-lg border border-red-900/60 bg-red-950/30 px-3 py-2 text-sm text-red-300 transition hover:bg-red-950 disabled:opacity-40"
                        >
                            <RotateCcw size={15} />

                            Reset
                        </button>
                    )}

                </div>

            </div>

            <div className="mt-6 flex flex-wrap items-center justify-between gap-5">

                <div className="flex items-center gap-4">

                    <div className="rounded-xl border border-cyan-500/30 bg-cyan-500/10 p-4 text-cyan-300">

                        <Shield size={34} />

                    </div>

                    <div>

                        <p className="font-mono text-xs tracking-widest text-cyan-400">
                            {workspace.operation.toUpperCase()}
                        </p>

                        <h1 className="mt-1 text-2xl font-bold text-white md:text-3xl">
                            {workspace.title}
                        </h1>

                        <p className="mt-1 text-sm text-slate-400">
                            {workspace.subtitle}
                        </p>

                    </div>

                </div>

                <div className="flex flex-col gap-2 md:items-end">

                    <div className="inline-flex items-center gap-2 rounded-full border border-emerald-500/20 bg-emerald-500/10 px-3 py-1.5">

                        <span className="h-2 w-2 rounded-full bg-emerald-400" />

                        <span className="font-mono text-xs text-emerald-300">
                            {statusLabel}
                        </span>

                    </div>

                    <p className="font-mono text-xs text-slate-500">
                        {workspace.station} / {workspace.year}
                    </p>

                </div>

            </div>

            <div className="mt-5 flex flex-wrap gap-2">

                {[
                    workspace.category,
                    workspace.difficulty,
                    'Interactive Simulation',
                    `V${workspace.workspaceVersion}.0`,
                ].map(item => (

                    <span
                        key={item}
                        className="rounded-md border border-slate-700 bg-slate-900 px-3 py-1 text-xs text-slate-300"
                    >
                        {item}
                    </span>
                ))}

            </div>

        </header>
    )
}
