import { useEffect, useState } from 'react'

import {
    ShieldCheck,
    CheckCircle2,
    XCircle,
    Loader2,
    RefreshCw,
} from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultSessionResponse,
    EduVaultValidationResult,
} from '../eduvault.types'

interface ValidationPanelProps {
    missionNumber: number
    session: EduVaultSessionResponse
    busy: boolean
    onUpdate: (
        operation: () => Promise<EduVaultSessionResponse>
    ) => Promise<void>
}

export default function ValidationPanel({
                                            missionNumber,
                                            session,
                                            busy,
                                            onUpdate,
                                        }: ValidationPanelProps) {

    const [result, setResult] =
        useState<EduVaultValidationResult | null>(null)

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [retry, setRetry] = useState(0)

    const attemptId = session.attemptId
    const revision = session.revision

    const canValidate =
        session.active &&
        attemptId != null &&
        !busy &&
        !loading

    useEffect(() => {
        let active = true

        async function loadValidation() {
            setLoading(true)
            setError(null)
            setResult(null)

            try {
                const response =
                    await eduVaultService.getValidation(
                        missionNumber
                    )

                if (active) setResult(response)

            } catch {
                if (active) {
                    setError('Không thể tải kết quả kiểm tra.')
                }
            } finally {
                if (active) setLoading(false)
            }
        }

        void loadValidation()

        return () => {
            active = false
        }
    }, [missionNumber, attemptId, revision, retry])

    async function validateMission() {
        if (!canValidate || attemptId == null) return

        await onUpdate(() =>
            eduVaultService.validateMission(
                missionNumber,
                {
                    attemptId,
                    revision,
                }
            )
        )

        setRetry(value => value + 1)
    }

    const checks = result?.checks ?? []

    const passedChecks = checks.filter(
        check => check.passed
    ).length

    const failedChecks = checks.length - passedChecks

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center
                               justify-between gap-3">

                <div className="flex items-center gap-3">
                    <ShieldCheck className="text-blue-600" />

                    <div>
                        <h3 className="font-bold text-slate-900">
                            Security Validation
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
                    aria-label="Refresh validation"
                    className="rounded-lg border border-slate-200 p-2
                               disabled:opacity-50"
                >
                    <RefreshCw size={17} />
                </button>

            </header>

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

            {!loading && result && (
                <>
                    <div className="grid grid-cols-3 gap-3">

                        {[
                            ['Total Checks', checks.length],
                            ['Passed', passedChecks],
                            ['Failed', failedChecks],
                        ].map(([label, value]) => (
                            <div
                                key={label}
                                className="rounded-lg bg-slate-50 p-4"
                            >
                                <p className="text-xs text-slate-500">
                                    {label}
                                </p>

                                <p className="mt-2 text-xl font-bold">
                                    {value}
                                </p>
                            </div>
                        ))}
                    </div>

                    <div className="rounded-lg border
                                    border-slate-200 p-4 text-sm">
                        Investigation:
                        {' '}
                        <strong>
                            {result.investigationCompleted
                                ? 'Completed'
                                : 'Incomplete'}
                        </strong>
                    </div>

                    <div className="space-y-3">

                        {checks.map(check => (
                            <article
                                key={check.checkCode}
                                className="flex items-start gap-3
                                           rounded-lg border
                                           border-slate-200 p-4"
                            >
                                {check.passed ? (
                                    <CheckCircle2
                                        size={21}
                                        className="shrink-0 text-emerald-600"
                                    />
                                ) : (
                                    <XCircle
                                        size={21}
                                        className="shrink-0 text-red-500"
                                    />
                                )}

                                <div className="min-w-0">
                                    <p className="text-xs text-slate-500">
                                        {check.checkCode}
                                    </p>

                                    <h4 className="mt-1 font-semibold">
                                        {check.title}
                                    </h4>

                                    <p className="mt-2 text-sm text-slate-600">
                                        {check.message}
                                    </p>
                                </div>
                            </article>
                        ))}
                    </div>

                    <p className="text-xs text-slate-500">
                        Evaluated at:
                        {' '}
                        {new Date(result.evaluatedAt).toLocaleString()}
                    </p>
                </>
            )}

            <div className="flex justify-end border-t
                            border-slate-100 pt-4">

                <button
                    type="button"
                    disabled={!canValidate}
                    onClick={() => void validateMission()}
                    className="inline-flex items-center gap-2
                               rounded-lg bg-blue-600 px-4 py-2.5
                               text-sm font-medium text-white
                               disabled:opacity-50"
                >
                    {busy
                        ? <Loader2 size={17} className="animate-spin" />
                        : <ShieldCheck size={17} />
                    }

                    Validate Mission
                </button>

            </div>
        </section>
    )
}