
import {
    useEffect,
    useRef,
    useState,
} from 'react'

import type {
    FormEvent,
} from 'react'

import {
    Terminal,
    Send,
    Loader2,
} from 'lucide-react'

import type {
    RootQuestSessionResponse,
} from '../rootquest.types'

interface VirtualTerminalProps {
    session: RootQuestSessionResponse
    disabled: boolean
    isExecuting: boolean
    error: string | null
    onCommand: (command: string) => void
}

const supportedCommands = new Set([
    'whoami',
    'id',
    'hostname',
    'pwd',
    'ls',
    'cd',
    'cat',
    'help',
])

function VirtualTerminal({
                             session,
                             disabled,
                             isExecuting,
                             error,
                             onCommand,
                         }: VirtualTerminalProps) {

    const [command, setCommand] = useState('')

    const outputRef = useRef<HTMLDivElement>(null)

    const normalizedCommand = command.trim()

    const commandName =
        normalizedCommand.split(/\s+/)[0]

    const active =
        session.stage !== 'NOT_STARTED' &&
        session.stage !== 'COMPLETED'

    const canSubmit =
        active &&
        !disabled &&
        !isExecuting &&
        normalizedCommand.length > 0 &&
        supportedCommands.has(commandName)

    useEffect(() => {

        const output = outputRef.current

        if (output) {
            output.scrollTop = output.scrollHeight
        }

    }, [session.history])

    function handleSubmit(event: FormEvent<HTMLFormElement>) {

        event.preventDefault()

        if (!canSubmit) {
            return
        }

        onCommand(normalizedCommand)

        setCommand('')
    }

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-slate-700 bg-slate-950">

            <header className="flex items-center justify-between gap-3 border-b border-slate-700 bg-slate-900 px-4 py-3">

                <div className="flex items-center gap-2">

                    <Terminal
                        size={19}
                        className="text-emerald-400"
                    />

                    <h2 className="text-sm font-semibold text-slate-200">
                        Virtual Terminal
                    </h2>

                </div>

                <span className="font-mono text-xs text-slate-500">
                    SIMULATION
                </span>

            </header>

            <div
                ref={outputRef}
                role="log"
                aria-label="Virtual terminal history"
                aria-live="polite"
                className="h-[420px] overflow-y-auto p-4 font-mono text-sm leading-relaxed"
            >

                {session.history.length === 0 && (

                    <div className="space-y-2 text-slate-500">

                        <p>
                            RootQuest Virtual Terminal
                        </p>

                        <p>
                            {session.stage === 'NOT_STARTED'
                                ? 'Start the challenge to open a session.'
                                : 'Virtual session ready.'}
                        </p>

                    </div>

                )}

                {session.history.map(entry => (

                    <div
                        key={entry.sequence}
                        className="mb-4"
                    >

                        <div className="break-all">

                            <span className="font-semibold text-emerald-400">
                                {entry.prompt}
                            </span>

                            {' '}

                            <span className="text-slate-100">
                                {entry.command}
                            </span>

                        </div>

                        {entry.output && (

                            <pre className={`mt-1 whitespace-pre-wrap break-all ${
                                entry.successful
                                    ? 'text-slate-300'
                                    : 'text-amber-400'
                            }`}>
                                {entry.output}
                            </pre>

                        )}

                    </div>

                ))}

                {isExecuting && (

                    <div className="flex items-center gap-2 text-slate-500">

                        <Loader2
                            size={15}
                            className="animate-spin"
                        />

                        Processing...

                    </div>

                )}

            </div>

            {error && (

                <p
                    role="alert"
                    className="border-t border-red-500/20 bg-red-500/5 px-4 py-3 text-xs text-red-400"
                >
                    {error}
                </p>

            )}

            <form
                onSubmit={handleSubmit}
                className="flex flex-wrap items-center gap-3 border-t border-slate-700 p-4"
            >

                <span className="break-all font-mono text-sm font-semibold text-emerald-400">
                    {session.prompt}
                </span>

                <input
                    type="text"
                    aria-label="Virtual terminal command"
                    autoComplete="off"
                    spellCheck={false}
                    maxLength={256}
                    value={command}
                    disabled={!active || disabled || isExecuting}
                    onChange={event => setCommand(event.target.value)}
                    placeholder="Type help"
                    className="min-w-32 flex-1 bg-transparent font-mono text-sm text-slate-100 outline-none placeholder:text-slate-600 disabled:opacity-50"
                />

                <button
                    type="submit"
                    disabled={!canSubmit}
                    className="rounded-lg bg-emerald-700 p-2.5 text-white hover:bg-emerald-600 disabled:cursor-not-allowed disabled:opacity-40"
                    aria-label="Submit virtual command"
                >
                    <Send size={16} />
                </button>

            </form>

            <div className="border-t border-slate-800 px-4 py-3 text-xs leading-relaxed text-slate-500">

                Supported commands: whoami, id, hostname,
                pwd, ls, cd, cat, help.

            </div>

        </section>
    )
}

export default VirtualTerminal
