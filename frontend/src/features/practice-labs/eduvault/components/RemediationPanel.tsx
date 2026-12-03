import { useEffect, useState } from 'react'
import { Shield, Loader2, RefreshCw } from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultSessionResponse,
    EduVaultRemediationAction,
    EduVaultRemediationStatus,
} from '../eduvault.types'

interface RemediationPanelProps {
    missionNumber: number
    session: EduVaultSessionResponse
    busy: boolean
    onUpdate: (
        operation: () => Promise<EduVaultSessionResponse>
    ) => Promise<void>
}

const statusStyles: Record<EduVaultRemediationStatus, string> = {
    NOT_APPLIED: 'bg-slate-100 text-slate-600',
    APPLIED: 'bg-blue-50 text-blue-700',
    VALIDATED: 'bg-emerald-50 text-emerald-700',
    VALIDATION_FAILED: 'bg-red-50 text-red-700',
}

export default function RemediationPanel({
                                             missionNumber,
                                             session,
                                             busy,
                                             onUpdate,
                                         }: RemediationPanelProps) {

    const [actions, setActions] =
        useState<EduVaultRemediationAction[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [retry, setRetry] = useState(0)

    const canEdit =
        session.active &&
        session.attemptId != null &&
        !busy &&
        !loading

    useEffect(() => {
        let active = true

        async function loadActions() {
            setLoading(true)
            setError(null)
            setActions([])

            try {
                const result =
                    await eduVaultService.getRemediation(
                        missionNumber
                    )

                if (active) setActions(result)

            } catch {
                if (active) {
                    setError('Không thể tải danh sách biện pháp bảo vệ.')
                }
            } finally {
                if (active) setLoading(false)
            }
        }

        void loadActions()

        return () => {
            active = false
        }
    }, [missionNumber, retry])

    async function changeRemediation(
        actionCode: string,
        revert: boolean
    ) {
        if (!canEdit || session.attemptId == null) return

        if (revert && !window.confirm(
            'Bạn có muốn hoàn tác biện pháp bảo vệ này không?'
        )) return

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
            actionCode,
        }

        await onUpdate(() =>
            revert
                ? eduVaultService.revertRemediation(request)
                : eduVaultService.applyRemediation(request)
        )
    }

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center
                               justify-between gap-3">

                <div className="flex items-center gap-3">
                    <Shield className="text-blue-600" />

                    <div>
                        <h3 className="font-bold text-slate-900">
                            Security Remediation
                        </h3>

                        <p className="text-xs text-slate-500">
                            Mission {missionNumber}
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    disabled={loading || busy}
                    onClick={() => setRetry(value => value + 1)}
                    aria-label="Refresh remediation"
                    className="rounded-lg border border-slate-200 p-2
                               disabled:opacity-50"
                >
                    <RefreshCw size={17} />
                </button>

            </header>

            <p className="rounded-lg border border-blue-100
                          bg-blue-50 p-4 text-sm text-blue-800">
                Các biện pháp bảo vệ chỉ tác động lên trạng thái
                mô phỏng của EduVault, không thay đổi cơ sở dữ liệu thật.
            </p>

            {error && (
                <p role="alert" className="text-sm text-red-700">
                    {error}
                </p>
            )}

            {loading && (
                <div className="flex justify-center p-8">
                    <Loader2 className="animate-spin text-blue-600" />
                </div>
            )}

            {!loading && actions.map(action => {

                const state = session.remediationStates.find(
                    item => item.actionCode === action.actionCode
                )

                const status = state?.status

                return (
                    <article
                        key={action.actionCode}
                        className="space-y-4 rounded-lg border
                                   border-slate-200 p-4"
                    >
                        <div className="flex flex-wrap items-start
                                        justify-between gap-3">

                            <div>
                                <p className="text-xs font-medium
                                              text-blue-600">
                                    {action.actionCode}
                                </p>

                                <h4 className="mt-1 font-semibold">
                                    {action.title}
                                </h4>
                            </div>

                            <span className={`rounded-full px-3 py-1
                                text-xs font-medium
                                ${status
                                ? statusStyles[status]
                                : 'bg-slate-100 text-slate-600'
                            }`}>
                                {status ?? 'Unavailable'}
                            </span>
                        </div>

                        <p className="text-sm leading-relaxed
                                      text-slate-600">
                            {action.description}
                        </p>

                        <div className="flex flex-wrap gap-2">
                            {action.affectedTables.map(table => (
                                <span
                                    key={table}
                                    className="rounded-md bg-slate-100
                                               px-2 py-1 font-mono text-xs"
                                >
                                    {table}
                                </span>
                            ))}
                        </div>

                        <div className="flex justify-end">
                            {status === 'NOT_APPLIED' ? (
                                <button
                                    type="button"
                                    disabled={!canEdit}
                                    onClick={() =>
                                        void changeRemediation(
                                            action.actionCode,
                                            false
                                        )
                                    }
                                    className="rounded-lg bg-blue-600
                                               px-4 py-2 text-sm text-white
                                               disabled:opacity-50"
                                >
                                    Apply Control
                                </button>
                            ) : (
                                <button
                                    type="button"
                                    disabled={!canEdit || !status}
                                    onClick={() =>
                                        void changeRemediation(
                                            action.actionCode,
                                            true
                                        )
                                    }
                                    className="rounded-lg border
                                               border-slate-200 px-4 py-2
                                               text-sm text-slate-700
                                               disabled:opacity-50"
                                >
                                    Revert Control
                                </button>
                            )}
                        </div>
                    </article>
                )
            })}
        </section>
    )
}