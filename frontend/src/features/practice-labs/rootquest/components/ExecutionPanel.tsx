
import {
    useId,
    useState,
} from 'react'

import {
    Play,
    Terminal,
    Loader2,
    CheckCircle2,
    AlertCircle,
} from 'lucide-react'

import type {
    RootQuestSessionResponse,
} from '../rootquest.types'

interface ExecutionPanelProps {
    session: RootQuestSessionResponse
    disabled: boolean
    isStarting: boolean
    isExecuting: boolean
    error: string | null
    onStart: () => void
    onExecute: (actionId: string) => void
}

function ExecutionPanel({
                            session,
                            disabled,
                            isStarting,
                            isExecuting,
                            error,
                            onStart,
                            onExecute,
                        }: ExecutionPanelProps) {

    const radioGroupName = useId()

    const [selection, setSelection] = useState<{
        attemptId: number | null
        revision: number
        actionId: string
    } | null>(null)

    const selectedActionId =
        selection?.attemptId === session.attemptId &&
        selection?.revision === session.revision
            ? selection.actionId
            : null

    const active =
        session.stage === 'IN_PROGRESS'

    const busy =
        disabled || isStarting || isExecuting

    const canExecute =
        active &&
        !busy &&
        selectedActionId !== null &&
        session.availableActions.some(
            action => action.id === selectedActionId
        )

    function handleExecute() {

        if (!canExecute || selectedActionId === null) {
            return
        }

        onExecute(selectedActionId)
    }

    return (
        <section className="min-w-0 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-100">

            <div className="flex items-center gap-3">

                <div className="rounded-xl bg-emerald-500/10 p-3">

                    <Terminal
                        size={23}
                        className="text-emerald-400"
                    />

                </div>

                <div>

                    <h2 className="text-lg font-bold">
                        Execution Panel
                    </h2>

                    <p className="mt-1 text-xs text-slate-400">
                        Guided simulation checkpoints
                    </p>

                </div>

            </div>

            {session.stage === 'NOT_STARTED' && (

                <div className="mt-5 space-y-4">

                    <p className="text-sm leading-relaxed text-slate-400">
                        Initialize your virtual training session
                        to begin the challenge.
                    </p>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onStart}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-700 px-4 py-3 text-sm font-semibold text-white hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-50"
                    >

                        {isStarting ? (

                            <Loader2
                                size={18}
                                className="animate-spin"
                            />

                        ) : (

                            <Play size={18} />

                        )}

                        {isStarting
                            ? 'Starting...'
                            : 'Start Challenge'}

                    </button>

                </div>

            )}

            {active && (

                <div className="mt-5">

                    <div className="rounded-lg border border-slate-700 bg-slate-950/60 p-4">

                        <p className="text-xs font-medium text-emerald-400">

                            Checkpoint {session.currentStep}
                            {' / '}
                            {session.totalSteps}

                        </p>

                        <h3 className="mt-2 font-semibold text-slate-100">
                            {session.stepTitle}
                        </h3>

                        <p className="mt-2 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-400">
                            {session.stepDescription}
                        </p>

                    </div>

                    <fieldset
                        disabled={busy}
                        className="mt-5"
                    >

                        <legend className="text-sm font-semibold text-slate-200">
                            Available Actions
                        </legend>

                        <div className="mt-3 space-y-2">

                            {session.availableActions.map(action => {

                                const selected =
                                    action.id === selectedActionId

                                return (
                                    <label
                                        key={action.id}
                                        className={`flex items-start gap-3 rounded-lg border p-3 ${
                                            selected
                                                ? 'border-emerald-500/40 bg-emerald-500/5'
                                                : 'border-slate-700 bg-slate-950/50'
                                        } ${
                                            busy
                                                ? 'cursor-not-allowed opacity-60'
                                                : 'cursor-pointer hover:border-emerald-500/40'
                                        }`}
                                    >

                                        <input
                                            type="radio"
                                            name={radioGroupName}
                                            value={action.id}
                                            checked={selected}
                                            onChange={() => {

                                                setSelection({
                                                    attemptId: session.attemptId,
                                                    revision: session.revision,
                                                    actionId: action.id,
                                                })

                                            }}
                                            className="mt-0.5 h-4 w-4 shrink-0 accent-emerald-500"
                                        />

                                        <span className="min-w-0 break-all font-mono text-xs leading-relaxed text-slate-200">
                                            {action.label}
                                        </span>

                                    </label>
                                )
                            })}

                        </div>

                    </fieldset>

                    <button
                        type="button"
                        disabled={!canExecute}
                        aria-busy={isExecuting}
                        onClick={handleExecute}
                        className="mt-5 flex w-full items-center justify-center gap-2 rounded-lg bg-emerald-700 px-4 py-3 text-sm font-semibold text-white hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-40"
                    >

                        {isExecuting ? (

                            <Loader2
                                size={18}
                                className="animate-spin"
                            />

                        ) : (

                            <Play size={17} />

                        )}

                        {isExecuting
                            ? 'Executing...'
                            : 'Execute Action'}

                    </button>

                </div>

            )}

            {!active && session.stage !== 'NOT_STARTED' && (

                <div className="mt-5 rounded-lg border border-emerald-500/20 bg-emerald-500/5 p-4">

                    <div className="flex items-center gap-2 text-sm font-semibold text-emerald-400">

                        <CheckCircle2 size={19} />

                        Simulation Checkpoints Completed

                    </div>

                    <p className="mt-3 text-sm leading-relaxed text-slate-400">

                        {session.stage === 'COMPLETED'
                            ? 'Challenge completed successfully.'
                            : 'Continue with the virtual workspace to complete your challenge.'}

                    </p>

                </div>

            )}

            {error && (

                <div
                    role="alert"
                    className="mt-4 flex items-start gap-2 rounded-lg border border-red-500/20 bg-red-500/5 p-3 text-sm text-red-400"
                >

                    <AlertCircle
                        size={18}
                        className="shrink-0"
                    />

                    <p className="break-words">
                        {error}
                    </p>

                </div>

            )}

        </section>
    )
}

export default ExecutionPanel
