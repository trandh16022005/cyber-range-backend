import { useState } from 'react'

import type { FormEvent } from 'react'

import {
    AlertCircle,
    CheckCircle2,
    Flag,
    Lightbulb,
    Loader2,
    LockKeyhole,
    Trophy,
} from 'lucide-react'

import {
    AESVAULT_LIMITS,
    AESVAULT_STATUS,
} from '../aesvault.types'

import type {
    AESVaultSession,
    SubmissionResponse,
} from '../aesvault.types'

interface ChallengePanelProps {
    session: AESVaultSession
    busy?: boolean
    submission: SubmissionResponse | null
    onRevealHint: () => Promise<void>
    onSubmitFlag: (flag: string) => Promise<void>
}

function ChallengePanel({
                            session,
                            busy = false,
                            submission,
                            onRevealHint,
                            onSubmitFlag,
                        }: ChallengePanelProps) {

    const [flag, setFlag] = useState('')

    const active =
        session.status === AESVAULT_STATUS.IN_PROGRESS

    const completed =
        session.status === AESVAULT_STATUS.COMPLETED

    const progress = session.maxScore > 0
        ? Math.min(
            100,
            Math.max(
                0,
                session.score / session.maxScore * 100,
            ),
        )
        : 0

    async function handleSubmit(
        event: FormEvent<HTMLFormElement>,
    ) {

        event.preventDefault()

        if (!active || busy || !flag.trim()) {
            return
        }

        await onSubmitFlag(flag.trim())
    }

    return (

        <div className="space-y-5">

            {/* CHALLENGE PROGRESS */}

            <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                <div className="mb-5 flex items-start gap-3">

                    <div className="rounded-lg bg-amber-50 p-2.5 text-amber-600">

                        <Trophy className="h-5 w-5" />

                    </div>

                    <div className="flex-1">

                        <h2 className="text-lg font-semibold text-slate-900">
                            Challenge Progress
                        </h2>

                        <p className="mt-1 text-sm text-slate-500">
                            Complete the challenge to earn points.
                        </p>

                    </div>

                </div>

                <div className="mb-3 flex flex-wrap items-center justify-between gap-2">

                    <div>

                        <span className="text-3xl font-bold text-blue-600">
                            {session.score}
                        </span>

                        <span className="ml-1 text-sm text-slate-500">
                            / {session.maxScore} points
                        </span>

                    </div>

                    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
                        completed
                            ? 'bg-green-100 text-green-700'
                            : active
                                ? 'bg-blue-100 text-blue-700'
                                : 'bg-slate-100 text-slate-600'
                    }`}>

                        {session.status.replace(/_/g, ' ')}

                    </span>

                </div>

                <div
                    role="progressbar"
                    aria-label="Challenge score"
                    aria-valuemin={0}
                    aria-valuemax={100}
                    aria-valuenow={progress}
                    className="h-2 overflow-hidden rounded-full bg-slate-100"
                >

                    <div
                        className={`h-full rounded-full transition-all ${
                            completed
                                ? 'bg-green-500'
                                : 'bg-blue-600'
                        }`}
                        style={{
                            width: `${progress}%`,
                        }}
                    />

                </div>

                <div className="mt-5 grid grid-cols-2 gap-3">

                    <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">

                        <p className="text-xs text-slate-500">
                            Decryption attempts
                        </p>

                        <p className="mt-1 text-xl font-semibold text-slate-800">
                            {session.decryptionAttempts}
                        </p>

                    </div>

                    <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">

                        <p className="text-xs text-slate-500">
                            Flag submissions
                        </p>

                        <p className="mt-1 text-xl font-semibold text-slate-800">
                            {session.flagAttempts}
                        </p>

                    </div>

                </div>

                <div className={`mt-4 flex items-center gap-2 rounded-lg p-3 text-sm ${
                    session.messageRecovered
                        ? 'bg-green-50 text-green-700'
                        : 'bg-slate-50 text-slate-500'
                }`}>

                    {session.messageRecovered ? (

                        <CheckCircle2 className="h-4 w-4 shrink-0" />

                    ) : (

                        <LockKeyhole className="h-4 w-4 shrink-0" />

                    )}

                    {session.messageRecovered
                        ? 'Encrypted message recovered.'
                        : 'Message not yet recovered using the integrated tool.'}

                </div>

            </section>

            {/* HINT */}

            <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                <div className="mb-4 flex items-center gap-3">

                    <div className="rounded-lg bg-amber-50 p-2.5 text-amber-600">

                        <Lightbulb className="h-5 w-5" />

                    </div>

                    <h2 className="flex-1 text-lg font-semibold text-slate-900">
                        Challenge Hint
                    </h2>

                    <span className="text-xs text-slate-500">
                        {session.hintRevealed ? 1 : 0} / 1
                    </span>

                </div>

                {session.hintRevealed ? (

                    <div className="whitespace-pre-wrap rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm leading-relaxed text-amber-900">

                        {session.hint?.content}

                    </div>

                ) : (

                    <>

                        <p className="mb-4 text-sm leading-relaxed text-slate-500">
                            Need additional guidance? Reveal the hint without losing points.
                        </p>

                        <button
                            type="button"
                            disabled={!active || busy}
                            onClick={() => void onRevealHint()}
                            className="inline-flex w-full items-center justify-center gap-2 rounded-lg border border-amber-300 bg-amber-50 px-4 py-2.5 text-sm font-medium text-amber-700 transition hover:bg-amber-100 disabled:cursor-not-allowed disabled:opacity-50"
                        >

                            <Lightbulb className="h-4 w-4" />

                            Reveal Hint

                        </button>

                    </>

                )}

            </section>

            {/* FLAG SUBMISSION */}

            <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

                <div className="mb-4 flex items-start gap-3">

                    <div className="rounded-lg bg-green-50 p-2.5 text-green-600">

                        <Flag className="h-5 w-5" />

                    </div>

                    <div>

                        <h2 className="text-lg font-semibold text-slate-900">
                            Flag Submission
                        </h2>

                        <p className="mt-1 text-sm text-slate-500">
                            Submit the flag recovered from the encrypted message.
                        </p>

                    </div>

                </div>

                {completed ? (

                    <div className="rounded-lg border border-green-200 bg-green-50 p-5 text-center">

                        <CheckCircle2 className="mx-auto mb-3 h-10 w-10 text-green-600" />

                        <h3 className="font-semibold text-green-800">
                            Challenge Completed!
                        </h3>

                        <p className="mt-2 text-sm text-green-700">
                            You earned {session.score} / {session.maxScore} points.
                        </p>

                    </div>

                ) : (

                    <form
                        onSubmit={handleSubmit}
                        className="space-y-3"
                    >

                        <label
                            htmlFor="aesvault-flag"
                            className="block text-sm font-medium text-slate-700"
                        >
                            Challenge Flag
                        </label>

                        <input
                            id="aesvault-flag"
                            type="text"
                            value={flag}
                            disabled={!active || busy}
                            maxLength={AESVAULT_LIMITS.MAX_FLAG_LENGTH}
                            onChange={event =>
                                setFlag(event.target.value)
                            }
                            autoComplete="off"
                            spellCheck={false}
                            placeholder="FLAG{...}"
                            className="w-full rounded-lg border border-slate-300 px-3 py-3 font-mono text-sm text-slate-800 outline-none transition focus:border-green-500 focus:ring-2 focus:ring-green-100 disabled:bg-slate-100"
                        />

                        <button
                            type="submit"
                            disabled={
                                !active ||
                                busy ||
                                !flag.trim()
                            }
                            className="inline-flex w-full items-center justify-center gap-2 rounded-lg bg-green-600 px-4 py-3 text-sm font-semibold text-white transition hover:bg-green-700 disabled:cursor-not-allowed disabled:opacity-50"
                        >

                            {busy ? (

                                <Loader2 className="h-4 w-4 animate-spin" />

                            ) : (

                                <Flag className="h-4 w-4" />

                            )}

                            Submit Flag

                        </button>

                    </form>

                )}

                {submission && !submission.correct && !completed && (

                    <div
                        role="alert"
                        className="mt-4 flex items-start gap-2 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700"
                    >

                        <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />

                        <span>
                            {submission.message}
                        </span>

                    </div>

                )}

            </section>

        </div>

    )
}

export default ChallengePanel