import {
    Lightbulb,
    Lock,
    Unlock,
    Loader2,
} from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultSessionResponse,
} from '../eduvault.types'

interface HintPanelProps {
    totalHints: number
    session: EduVaultSessionResponse
    busy: boolean
    onUpdate: (
        operation: () => Promise<EduVaultSessionResponse>
    ) => Promise<void>
}

export default function HintPanel({
                                      totalHints,
                                      session,
                                      busy,
                                      onUpdate,
                                  }: HintPanelProps) {

    const canReveal =
        session.active &&
        session.attemptId != null &&
        !busy

    const hintNumbers = Array.from(
        { length: totalHints },
        (_, index) => index + 1
    )

    async function revealHint(hintNumber: number) {

        if (
            !canReveal ||
            session.attemptId == null ||
            session.revealedHints.includes(hintNumber)
        ) return

        if (!window.confirm(
            `Bạn có muốn mở Hint ${hintNumber} không?`
        )) return

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
        }

        await onUpdate(() =>
            eduVaultService.revealHint(
                hintNumber,
                request
            )
        )
    }

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center gap-3">

                <Lightbulb className="text-amber-500" />

                <div>
                    <h3 className="font-bold text-slate-900">
                        Mission Hints
                    </h3>

                    <p className="text-xs text-slate-500">
                        {session.revealedHintCount}/{totalHints}
                        {' '}hints unlocked
                    </p>
                </div>

            </header>

            <p className="rounded-lg border border-amber-100
                          bg-amber-50 p-4 text-sm text-amber-800">
                Hãy ưu tiên tự điều tra và phân tích dữ liệu
                trước khi sử dụng gợi ý.
            </p>

            <div className="space-y-4">

                {hintNumbers.map(hintNumber => {

                    const unlocked =
                        session.revealedHints.includes(hintNumber)

                    const hint = session.unlockedHints.find(
                        item => item.hintNumber === hintNumber
                    )

                    return (
                        <article
                            key={hintNumber}
                            className="space-y-4 rounded-lg border
                                       border-slate-200 p-4"
                        >

                            <div className="flex items-center
                                            justify-between gap-3">

                                <div className="flex items-center gap-3">

                                    <div className={`rounded-lg p-3
                                        ${unlocked
                                        ? 'bg-amber-50 text-amber-600'
                                        : 'bg-slate-100 text-slate-500'
                                    }`}
                                    >
                                        {unlocked
                                            ? <Unlock size={20} />
                                            : <Lock size={20} />
                                        }
                                    </div>

                                    <div>

                                        <h4 className="font-semibold">
                                            Hint {hintNumber}
                                        </h4>

                                        <p className="text-xs text-slate-500">
                                            {unlocked
                                                ? 'Unlocked'
                                                : 'Locked'
                                            }
                                        </p>

                                    </div>

                                </div>

                                {!unlocked && (
                                    <button
                                        type="button"
                                        disabled={!canReveal}
                                        onClick={() =>
                                            void revealHint(hintNumber)
                                        }
                                        className="inline-flex items-center
                                                   gap-2 rounded-lg
                                                   border border-amber-200
                                                   bg-amber-50 px-3 py-2
                                                   text-sm text-amber-800
                                                   disabled:opacity-50"
                                    >
                                        {busy
                                            ? <Loader2
                                                size={15}
                                                className="animate-spin"
                                            />
                                            : <Unlock size={15} />
                                        }

                                        Reveal Hint
                                    </button>
                                )}

                            </div>

                            {unlocked && hint && (
                                <div className="rounded-lg
                                                bg-amber-50 p-4">

                                    <p className="text-xs font-medium
                                                  text-amber-700">
                                        Mission {hint.missionNumber}
                                    </p>

                                    <h5 className="mt-2 font-semibold
                                                   text-slate-900">
                                        {hint.title}
                                    </h5>

                                    <p className="mt-2 whitespace-pre-wrap
                                                  text-sm leading-relaxed
                                                  text-slate-700">
                                        {hint.content}
                                    </p>

                                </div>
                            )}

                            {unlocked && !hint && (
                                <p className="text-sm text-slate-500">
                                    Hint content unavailable.
                                    Refresh the session.
                                </p>
                            )}

                        </article>
                    )
                })}

            </div>

        </section>
    )
}
