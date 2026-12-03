import { useState } from 'react'

import {
    CheckCircle2,
    Circle,
    XCircle,
    Flag,
    Lightbulb,
    Trophy,
    ClipboardCheck,
    Copy,
} from 'lucide-react'

import type {
    ConfigurationCheck,
    WinWallSession,
    WinWallWorkspaceInfo,
} from '../winwall.types'

interface Props {
    workspace: WinWallWorkspaceInfo
    session: WinWallSession
    checks: ConfigurationCheck[]
    issuedFlag: string
    busy: boolean
    onCheck: () => Promise<void>
    onIssueFlag: () => Promise<void>
    onSubmitFlag: (flag: string) => Promise<void>
    onRevealHint: () => Promise<void>
}

export default function ChallengePanel({
    workspace,
    session,
    checks,
    issuedFlag,
    busy,
    onCheck,
    onIssueFlag,
    onSubmitFlag,
    onRevealHint,
}: Props) {

    const [flagInput, setFlagInput] = useState('')

    const [copyMessage, setCopyMessage] = useState('')

    const disabled = busy || !session.active

    async function copyFlag() {
        try {
            await navigator.clipboard.writeText(issuedFlag)
            setCopyMessage('Copied')
        } catch {
            setCopyMessage('Select and copy the flag manually.')
        }
    }

    return (
        <div className="space-y-5">
            <div>
                <h2 className="text-xl font-semibold text-slate-800">
                    Challenge
                </h2>

                <p className="mt-1 text-sm text-slate-500">
                    Complete the objectives and submit the flag.
                </p>
            </div>

            {session.completed && (
                <div className="flex items-center gap-4 rounded border border-green-200 bg-green-50 p-4">
                    <Trophy className="h-9 w-9 text-green-600" />

                    <div>
                        <h3 className="font-semibold text-green-800">
                            Challenge completed
                        </h3>

                        <p className="text-sm text-green-700">
                            Final score: {session.score}/{session.maxScore}
                        </p>
                    </div>
                </div>
            )}

            <section className="rounded border border-slate-200 p-4">
                <h3 className="mb-4 font-semibold text-slate-800">
                    Objectives
                </h3>

                <div className="space-y-3">
                    {workspace.objectives.map((objective, index) => (
                        <div
                            key={objective}
                            className="flex items-start gap-3 text-sm"
                        >
                            {session.completed ||
                            session.configurationChecked ? (
                                <CheckCircle2 className="h-5 w-5 shrink-0 text-green-600" />
                            ) : (
                                <Circle className="h-5 w-5 shrink-0 text-slate-400" />
                            )}

                            <span>
                                {index + 1}. {objective}
                            </span>
                        </div>
                    ))}
                </div>
            </section>

            <section className="space-y-3 rounded border border-slate-200 p-4">
                <div className="flex items-center gap-2">
                    <ClipboardCheck className="h-5 w-5 text-blue-600" />

                    <h3 className="font-semibold">
                        Configuration validation
                    </h3>
                </div>

                {checks.map((check) => (
                    <div
                        key={check.code}
                        className="flex items-center gap-2 text-sm"
                    >
                        {check.passed ? (
                            <CheckCircle2 className="h-4 w-4 text-green-600" />
                        ) : (
                            <XCircle className="h-4 w-4 text-red-600" />
                        )}

                        <span>{check.title}</span>

                        <span className={
                            'ml-auto font-medium ' +
                            (check.passed
                                ? 'text-green-700'
                                : 'text-red-700')
                        }>
                            {check.passed ? 'PASS' : 'FAIL'}
                        </span>
                    </div>
                ))}

                {session.configurationChecked && (
                    <p className="text-sm font-medium text-green-700">
                        Configuration validated successfully.
                    </p>
                )}

                <button
                    type="button"
                    disabled={disabled}
                    onClick={() => void onCheck()}
                    className="rounded bg-blue-600 px-4 py-2 text-sm text-white disabled:opacity-50"
                >
                    Check Configuration
                </button>
            </section>

            <section className="space-y-3 rounded border border-slate-200 p-4">
                <div className="flex items-center gap-2">
                    <Flag className="h-5 w-5 text-blue-600" />

                    <h3 className="font-semibold">
                        Challenge Flag
                    </h3>
                </div>

                <button
                    type="button"
                    disabled={disabled || !session.configurationChecked}
                    onClick={() => {
                        setCopyMessage('')
                        void onIssueFlag()
                    }}
                    className="rounded border border-blue-300 px-4 py-2 text-sm font-medium text-blue-700 disabled:opacity-50"
                >
                    Get Flag
                </button>

                {issuedFlag && (
                    <div className="space-y-2 rounded bg-slate-100 p-3">
                        <code className="block break-all text-xs">
                            {issuedFlag}
                        </code>

                        <button
                            type="button"
                            onClick={() => void copyFlag()}
                            className="flex items-center gap-1 text-xs text-blue-700"
                        >
                            <Copy className="h-3 w-3" />
                            Copy Flag
                        </button>

                        {copyMessage && (
                            <p className="text-xs text-slate-500">
                                {copyMessage}
                            </p>
                        )}
                    </div>
                )}

                <form
                    className="flex flex-wrap gap-2"
                    onSubmit={(event) => {
                        event.preventDefault()
                        void onSubmitFlag(flagInput.trim())
                    }}
                >
                    <input
                        required
                        maxLength={200}
                        value={flagInput}
                        disabled={disabled}
                        onChange={(event) =>
                            setFlagInput(event.target.value)
                        }
                        placeholder="FLAG{...}"
                        className="min-w-0 flex-1 rounded border border-slate-300 px-3 py-2 font-mono text-sm"
                    />

                    <button
                        type="submit"
                        disabled={
                            disabled ||
                            !session.configurationChecked ||
                            !flagInput.trim()
                        }
                        className="rounded bg-blue-600 px-4 py-2 text-sm text-white disabled:opacity-50"
                    >
                        Submit Flag
                    </button>
                </form>
            </section>

            <section className="space-y-3 rounded border border-slate-200 p-4">
                <div className="flex items-center gap-2">
                    <Lightbulb className="h-5 w-5 text-amber-500" />

                    <h3 className="font-semibold">Hint</h3>
                </div>

                {session.hintRevealed ? (
                    <p className="rounded bg-amber-50 p-3 text-sm text-amber-900">
                        {session.hint}
                    </p>
                ) : (
                    <button
                        type="button"
                        disabled={disabled}
                        onClick={() => void onRevealHint()}
                        className="rounded border border-slate-300 px-4 py-2 text-sm disabled:opacity-50"
                    >
                        Reveal Hint
                    </button>
                )}
            </section>
        </div>
    )
}