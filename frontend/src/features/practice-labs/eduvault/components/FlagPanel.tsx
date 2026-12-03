import { useState } from 'react'

import {
    Flag,
    Loader2,
    CheckCircle2,
    AlertCircle,
    Copy,
} from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultSessionResponse,
} from '../eduvault.types'

interface FlagPanelProps {
    missionNumber: number
    session: EduVaultSessionResponse
    busy: boolean
    onUpdate: (
        operation: () => Promise<EduVaultSessionResponse>
    ) => Promise<void>
}

interface SubmissionFeedback {
    successful: boolean
    message: string
}

export default function FlagPanel({
                                      missionNumber,
                                      session,
                                      busy,
                                      onUpdate,
                                  }: FlagPanelProps) {

    const [issuedFlag, setIssuedFlag] = useState('')
    const [flagInput, setFlagInput] = useState('')

    const [feedback, setFeedback] =
        useState<SubmissionFeedback | null>(null)

    const [copied, setCopied] = useState(false)

    const verified = session.verifiedMissions.includes(
        missionNumber
    )

    const canSubmit =
        session.active &&
        session.attemptId != null &&
        !verified &&
        !busy

    async function issueFlag() {

        if (!canSubmit || session.attemptId == null) return

        setFeedback(null)
        setIssuedFlag('')
        setCopied(false)

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
        }

        await onUpdate(async () => {

            const response = await eduVaultService.issueFlag(
                missionNumber,
                request
            )

            setIssuedFlag(response.flag)

            return session
        })
    }

    async function submitFlag() {

        if (
            !canSubmit ||
            session.attemptId == null ||
            !flagInput.trim()
        ) return

        setFeedback(null)

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
            flag: flagInput.trim(),
        }

        await onUpdate(async () => {

            const response = await eduVaultService.submitFlag(
                missionNumber,
                request
            )

            setFeedback({
                successful: response.successful,
                message: response.message,
            })

            if (response.successful) {
                setFlagInput('')
                setIssuedFlag('')
                setCopied(false)
            }

            return response.session
        })
    }

    async function copyFlag() {

        if (!issuedFlag) return

        try {

            await navigator.clipboard.writeText(issuedFlag)
            setCopied(true)

        } catch {

            setCopied(false)

            setFeedback({
                successful: false,
                message: 'Không thể sao chép. Hãy sao chép thủ công.',
            })
        }
    }

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center gap-3">

                <Flag className="text-blue-600" />

                <div>
                    <h3 className="font-bold text-slate-900">
                        Mission Flag Submission
                    </h3>

                    <p className="text-xs text-slate-500">
                        Mission {missionNumber}
                    </p>
                </div>

            </header>

            <p className="rounded-lg border border-blue-100
                          bg-blue-50 p-4 text-sm text-blue-800">
                Hoàn thành điều tra, áp dụng biện pháp bảo vệ
                và xác minh nhiệm vụ trước khi yêu cầu Flag.
                Backend quyết định điều kiện cấp Flag.
            </p>

            {verified && (
                <div className="flex items-center gap-3 rounded-lg
                                border border-emerald-200
                                bg-emerald-50 p-4
                                text-sm text-emerald-700">

                    <CheckCircle2 size={22} />

                    Mission successfully verified.

                </div>
            )}

            {!session.started && (
                <p className="rounded-lg bg-slate-50 p-4
                              text-sm text-slate-600">
                    Start the practice session first.
                </p>
            )}

            {!verified && (
                <>
                    <div className="space-y-3 rounded-lg border
                                    border-slate-200 p-4">

                        <h4 className="font-semibold">
                            Request Mission Flag
                        </h4>

                        <button
                            type="button"
                            disabled={!canSubmit}
                            onClick={() => void issueFlag()}
                            className="inline-flex items-center gap-2
                                       rounded-lg bg-blue-600 px-4
                                       py-2.5 text-sm font-medium
                                       text-white hover:bg-blue-700
                                       disabled:opacity-50"
                        >
                            {busy
                                ? <Loader2
                                    size={16}
                                    className="animate-spin"
                                />
                                : <Flag size={16} />
                            }

                            Request Flag
                        </button>

                        {issuedFlag && (
                            <div className="flex flex-wrap items-center
                                            gap-3 rounded-lg
                                            border border-emerald-200
                                            bg-emerald-50 p-3">

                                <code className="min-w-0 flex-1
                                                 break-all text-sm
                                                 text-emerald-800">
                                    {issuedFlag}
                                </code>

                                <button
                                    type="button"
                                    onClick={() => void copyFlag()}
                                    className="inline-flex items-center
                                               gap-2 rounded-md
                                               border border-emerald-200
                                               bg-white px-3 py-2
                                               text-xs text-emerald-700"
                                >
                                    <Copy size={14} />

                                    {copied ? 'Copied' : 'Copy'}
                                </button>

                            </div>
                        )}

                    </div>

                    <form
                        className="space-y-4 rounded-lg border
                                   border-slate-200 p-4"
                        onSubmit={event => {
                            event.preventDefault()
                            void submitFlag()
                        }}
                    >

                        <label className="block text-sm font-medium">

                            Mission Flag

                            <input
                                type="text"
                                required
                                maxLength={200}
                                autoComplete="off"
                                spellCheck={false}
                                disabled={!canSubmit}
                                value={flagInput}
                                onChange={event =>
                                    setFlagInput(event.target.value)
                                }
                                placeholder="Enter your mission flag"
                                className="mt-2 w-full rounded-lg
                                           border border-slate-200
                                           bg-white p-3 font-mono
                                           text-sm disabled:bg-slate-50"
                            />

                        </label>

                        <button
                            type="submit"
                            disabled={
                                !canSubmit || !flagInput.trim()
                            }
                            className="rounded-lg bg-emerald-600
                                       px-4 py-2.5 text-sm
                                       font-medium text-white
                                       hover:bg-emerald-700
                                       disabled:opacity-50"
                        >
                            Submit Flag
                        </button>

                    </form>
                </>
            )}

            {feedback && (
                <div
                    role="status"
                    className={`flex items-start gap-3
                        rounded-lg border p-4 text-sm
                        ${feedback.successful
                        ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                        : 'border-red-200 bg-red-50 text-red-700'
                    }`}
                >
                    {feedback.successful
                        ? <CheckCircle2 size={20} />
                        : <AlertCircle size={20} />
                    }

                    {feedback.message}
                </div>
            )}

        </section>
    )
}
