import { useEffect, useState } from 'react'

import { Link } from 'react-router'

import {
    ArrowLeft,
    Loader2,
    AlertCircle,
    ShieldCheck,
    Clock,
} from 'lucide-react'

import { isAxiosError } from 'axios'

import WinWallWorkspace from './components/WinWallWorkspace'

import { winwallService } from './winwallService'

import type {
    WinWallSession,
    WinWallWorkspaceInfo,
} from './winwall.types'

interface PageData {
    workspace: WinWallWorkspaceInfo
    session: WinWallSession
}

export default function WinWallPage() {

    const [data, setData] = useState<PageData | null>(null)

    const [error, setError] = useState('')

    const [reload, setReload] = useState(0)

    useEffect(() => {

        let cancelled = false

        async function load() {

            try {
                const [workspace, session] = await Promise.all([
                    winwallService.getWorkspace(),
                    winwallService.getSession(),
                ])

                if (
                    workspace.labSlug !== 'windows-security-winwall' ||
                    workspace.workspaceType !== 'WINDOWS_FIREWALL' ||
                    workspace.workspaceVersion !== 1 ||
                    !workspace.simulated
                ) {
                    throw new Error(
                        'Unsupported WinWall workspace configuration.',
                    )
                }

                if (!cancelled) {
                    setData({
                        workspace,
                        session: {
                            ...session,
                            attemptId: session.attemptId ?? null,
                        },
                    })
                }
            } catch (exception) {

                if (cancelled) {
                    return
                }

                setError(
                    isAxiosError(exception)
                        ? exception.response?.data?.message ??
                            'Unable to load WinWall.'
                        : exception instanceof Error
                            ? exception.message
                            : 'Unable to load WinWall.',
                )
            }
        }

        void load()

        return () => {
            cancelled = true
        }

    }, [reload])

    return (
        <div className="space-y-5">

            <Link
                to="/practice-labs/categories/windows-security"
                className="inline-flex items-center gap-2 text-sm font-medium text-slate-600 hover:text-blue-600"
            >
                <ArrowLeft className="h-4 w-4" />
                Back to Windows Security
            </Link>

            <div className="flex flex-wrap items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                    <div className="rounded-lg bg-blue-100 p-3">
                        <ShieldCheck className="h-7 w-7 text-blue-600" />
                    </div>

                    <div>
                        <h1 className="text-2xl font-bold text-slate-800">
                            WinWall
                        </h1>

                        <p className="text-sm text-slate-500">
                            Windows Firewall Challenge
                        </p>
                    </div>
                </div>

                <div className="flex items-center gap-3 text-xs">
                    <span className="rounded bg-green-100 px-3 py-1.5 font-medium text-green-700">
                        Beginner
                    </span>

                    <span className="flex items-center gap-1 text-slate-500">
                        <Clock className="h-4 w-4" />
                        {data?.workspace.estimatedMinutes ?? 10} min
                    </span>
                </div>
            </div>

            {error ? (
                <div className="rounded border border-red-200 bg-red-50 p-6">
                    <div className="flex items-center gap-2 text-red-700">
                        <AlertCircle className="h-5 w-5" />
                        <p>{error}</p>
                    </div>

                    <button
                        type="button"
                        onClick={() => {
                            setError('')
                            setData(null)
                            setReload((value) => value + 1)
                        }}
                        className="mt-4 rounded bg-red-600 px-4 py-2 text-sm text-white"
                    >
                        Retry
                    </button>
                </div>
            ) : data ? (
                <WinWallWorkspace
                    workspace={data.workspace}
                    initialSession={data.session}
                />
            ) : (
                <div className="flex min-h-64 items-center justify-center gap-3 text-slate-500">
                    <Loader2 className="h-6 w-6 animate-spin" />
                    Loading WinWall workspace...
                </div>
            )}

            <p className="text-xs text-slate-500">
                This is a simulated firewall environment.
                No actual operating system or network settings are modified.
            </p>
        </div>
    )
}