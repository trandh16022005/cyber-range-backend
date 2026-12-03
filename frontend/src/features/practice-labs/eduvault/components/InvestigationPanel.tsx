import { useEffect, useState } from 'react'

import {
    Search,
    CheckCircle2,
    Circle,
    Loader2,
    AlertCircle,
    RefreshCw,
} from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultInvestigationResult,
} from '../eduvault.types'

interface InvestigationPanelProps {
    missionNumber: number
    revision: number
    attemptId: number | null
}

export default function InvestigationPanel({
                                               missionNumber,
                                               revision,
                                               attemptId,
                                           }: InvestigationPanelProps) {

    const [result, setResult] =
        useState<EduVaultInvestigationResult | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [retry, setRetry] = useState(0)

    useEffect(() => {
        let active = true

        async function loadInvestigation() {
            setLoading(true)
            setError(null)
            setResult(null)

            try {
                const response =
                    await eduVaultService.getInvestigation(
                        missionNumber
                    )

                if (active) setResult(response)

            } catch {
                if (active) {
                    setError(
                        'Không thể tải kết quả kiểm tra nhiệm vụ.'
                    )
                }
            } finally {
                if (active) setLoading(false)
            }
        }

        void loadInvestigation()

        return () => {
            active = false
        }
    }, [missionNumber, revision, attemptId, retry])

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center justify-between gap-3">

                <div className="flex items-center gap-3">
                    <Search size={23} className="text-blue-600" />

                    <div>
                        <h3 className="font-bold text-slate-900">
                            Investigation Review
                        </h3>

                        <p className="text-xs text-slate-500">
                            Mission {missionNumber}
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    disabled={loading}
                    onClick={() => setRetry(value => value + 1)}
                    aria-label="Refresh investigation"
                    className="rounded-lg border border-slate-200
                               p-2 disabled:opacity-50"
                >
                    <RefreshCw size={17} />
                </button>

            </header>

            {loading && (
                <div className="flex justify-center p-8">
                    <Loader2 className="animate-spin text-blue-600" />
                </div>
            )}

            {error && (
                <div role="alert"
                     className="flex items-center gap-2 rounded-lg
                                bg-red-50 p-4 text-sm text-red-700">
                    <AlertCircle size={18} />
                    {error}
                </div>
            )}

            {!loading && result && (
                <>
                    <div className="grid grid-cols-2 gap-3 md:grid-cols-3">
                        {[
                            ['Total Checks', result.totalChecks],
                            ['Passed Checks', result.passedChecks],
                            ['Evidence', result.evidenceCount],
                        ].map(([label, value]) => (
                            <div key={label}
                                 className="rounded-lg bg-slate-50 p-4">
                                <p className="text-xs text-slate-500">
                                    {label}
                                </p>

                                <p className="mt-2 text-xl font-bold">
                                    {value}
                                </p>
                            </div>
                        ))}
                    </div>

                    <div className={`rounded-lg border p-4 text-sm
                        ${result.investigationCompleted
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                        : 'border-slate-200 bg-slate-50 text-slate-600'
                    }`}>
                        {result.investigationCompleted
                            ? 'Investigation completed.'
                            : 'Investigation in progress.'}
                    </div>

                    <div className="space-y-3">
                        {result.findings.map(finding => (
                            <article
                                key={finding.findingCode}
                                className="rounded-lg border
                                           border-slate-200 p-4"
                            >
                                <div className="flex items-start gap-3">
                                    {finding.satisfied
                                        ? <CheckCircle2 size={20}
                                                        className="shrink-0 text-emerald-600" />
                                        : <Circle size={20}
                                                  className="shrink-0 text-slate-400" />
                                    }

                                    <div className="min-w-0">
                                        <p className="text-xs text-slate-500">
                                            {finding.findingCode}
                                        </p>

                                        <h4 className="mt-1 text-sm
                                                       font-semibold text-slate-900">
                                            {finding.title}
                                        </h4>

                                        <p className="mt-2 text-xs text-slate-500">
                                            {finding.satisfied
                                                ? 'Satisfied'
                                                : 'Pending review'}
                                        </p>
                                    </div>
                                </div>
                            </article>
                        ))}
                    </div>
                </>
            )}
        </section>
    )
}
