import ConfigurationEditor from './ConfigurationEditor'
import { useState } from 'react'
import {
    workstationService,
    type WorkstationSnapshot,
} from './workstationService'

interface Props {
    matchId: number
    isWhite: boolean
    side: 'RED' | 'BLUE' | 'WHITE'
}

const buttonClass =
    'rounded-lg border border-slate-600 bg-slate-800 px-4 py-2 text-sm text-slate-100 disabled:opacity-40'

const panelClass =
    'rounded-xl border border-slate-700 bg-slate-900/70 p-4'

function WorkbenchContent({ matchId, isWhite, side }: Props) {
    const [snapshot, setSnapshot] =
        useState<WorkstationSnapshot | null>(null)

    const [busy, setBusy] = useState(false)
    const [notice, setNotice] = useState('')
    const [action, setAction] = useState('RECORD_INVESTIGATION')
    const [value, setValue] = useState('')
    const [filter, setFilter] = useState('')

    const actions: Record<string, string[]> = {
        RECORD_INVESTIGATION: [
            'NORMAL_ACTIVITY',
            'REQUIRES_REVIEW',
            'INSUFFICIENT_EVIDENCE',
        ],
        RECORD_POLICY_REVIEW: [
            'COMPLIANT',
            'NEEDS_REVIEW',
        ],
        RECORD_RECOVERY_PLAN: [
            'BASELINE_REVIEW',
            'SERVICE_VALIDATION',
        ],
    }

    async function run(
        operation: () => Promise<WorkstationSnapshot>,
    ) {
        setBusy(true)
        setNotice('')

        try {
            const result = await operation()

            if (!result.state?.simulated) {
                throw new Error('Invalid workstation response')
            }

            setSnapshot(result)
            setNotice('Workstation synchronized')
        } catch (error) {
            setNotice(
                error instanceof Error
                    ? error.message
                    : 'Workstation request failed',
            )
        } finally {
            setBusy(false)
        }
    }

    const services = Object.entries(
        snapshot?.state.services ?? {},
    ).filter(([name, status]) =>
        `${name} ${status}`
            .toLowerCase()
            .includes(filter.toLowerCase()),
    )

    return (
        <section className="space-y-4 rounded-2xl border border-cyan-800 bg-slate-950 p-5 text-slate-100">

            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h2 className="text-xl font-semibold text-cyan-300">
                        Enterprise Security Workstation
                    </h2>

                    <p className="text-sm text-slate-400">
                        Isolated simulated environment
                    </p>
                </div>

                <div className="flex gap-2">
                    <button
                        type="button"
                        className={buttonClass}
                        disabled={busy}
                        onClick={() => void run(
                            () => workstationService.get(matchId),
                        )}
                    >
                        Refresh State
                    </button>

                    {isWhite && (
                        <button
                            type="button"
                            className={buttonClass}
                            disabled={busy}
                            onClick={() => void run(
                                () => workstationService.initialize(matchId),
                            )}
                        >
                            Initialize Workstation
                        </button>
                    )}
                </div>
            </div>

            {notice && (
                <p role="status" className="text-sm text-amber-300">
                    {notice}
                </p>
            )}

            {!snapshot && (
                <p className="text-sm text-slate-400">
                    Load the workstation state to begin.
                </p>
            )}

            {snapshot && (
                <>
                    <div className="flex flex-wrap gap-4 text-xs text-slate-400">
                        <span>Match #{matchId}</span>
                        <span>Revision: {snapshot.revision}</span>
                        <span>Mode: Simulation</span>
                    </div>

                    <div className="grid gap-4 xl:grid-cols-2">

                        <div className={panelClass}>
                            <h3 className="mb-3 font-semibold">
                                Asset Explorer
                            </h3>

                            <input
                                className="mb-3 w-full rounded-lg border border-slate-700 bg-slate-950 p-2 text-sm"
                                placeholder="Filter services..."
                                value={filter}
                                onChange={event =>
                                    setFilter(event.target.value)}
                            />

                            <div className="space-y-2">
                                {services.map(([name, status]) => (
                                    <div
                                        key={name}
                                        className="flex justify-between rounded-lg bg-slate-800 p-3 text-sm"
                                    >
                                        <span>{name}</span>
                                        <span className="text-cyan-300">
                                            {status}
                                        </span>
                                    </div>
                                ))}
                            </div>
                        </div>

                        {([
                            ['Configuration Inspector', snapshot.state.securityPolicy],
                            ['Investigation Notebook', snapshot.state.investigation],
                            ['Recovery Workspace', snapshot.state.recovery],
                        ] as const).map(([title, data]) => (
                            <div key={title} className={panelClass}>
                                <h3 className="mb-3 font-semibold">
                                    {title}
                                </h3>

                                <pre className="overflow-auto whitespace-pre-wrap rounded-lg bg-slate-950 p-3 text-xs text-cyan-200">
                                    {JSON.stringify(data, null, 2)}
                                </pre>
                            </div>
                        ))}
                    </div>

                    {side === 'BLUE'
                        && snapshot.state.securityPolicy.configuration !== undefined
                        && (
                            <ConfigurationEditor
                                matchId={matchId}
                                snapshot={snapshot}
                                onUpdate={setSnapshot}
                            />
                        )}

                    {!isWhite && (
                        <div className={panelClass}>
                            <h3 className="font-semibold">
                                Investigation & Review
                            </h3>

                            <p className="my-2 text-xs text-slate-400">
                                Recorded observations are not verified
                                mission results. No points are awarded here.
                            </p>

                            <div className="grid gap-3 md:grid-cols-2">

                                <select
                                    className="rounded-lg border border-slate-700 bg-slate-950 p-3 text-sm"
                                    value={action}
                                    onChange={event => {
                                        setAction(event.target.value)
                                        setValue('')
                                    }}
                                >
                                    {Object.keys(actions).filter(item =>
                                        side === 'BLUE'
                                        || item === 'RECORD_INVESTIGATION',
                                    ).map(item => (
                                        <option key={item} value={item}>
                                            {item.replace(/_/g, ' ')}
                                        </option>
                                    ))}
                                </select>

                                <select
                                    className="rounded-lg border border-slate-700 bg-slate-950 p-3 text-sm"
                                    value={value}
                                    onChange={event =>
                                        setValue(event.target.value)}
                                >
                                    <option value="">
                                        Select observation
                                    </option>

                                    {actions[action].map(item => (
                                        <option key={item} value={item}>
                                            {item.replace(/_/g, ' ')}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <button
                                type="button"
                                className={`${buttonClass} mt-3`}
                                disabled={busy || !value}
                                onClick={() => void run(
                                    () => workstationService.execute(
                                        matchId,
                                        action,
                                        value,
                                        snapshot.revision,
                                    ),
                                )}
                            >
                                Record Observation
                            </button>
                        </div>
                    )}
                </>
            )}
        </section>
    )
}

export default function SharedSecurityWorkbench(props: Props) {
    return (
        <WorkbenchContent
            key={`${props.matchId}:${props.isWhite}`}
            {...props}
        />
    )
}