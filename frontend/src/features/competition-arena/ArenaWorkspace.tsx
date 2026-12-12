import ArenaEvidenceBrowser from './ArenaEvidenceBrowser'
import { useCallback, useEffect, useState } from 'react'
import { isAxiosError } from 'axios'

import { arenaService } from './arenaService'

import type {
    ArenaRole,
    ArenaStatusResponse,
    ArenaScenario,
    ArenaObjective,
    ArenaObjectiveOption,
    ArenaTelemetryReceipt,
} from './arena.types'

interface Props {
    matchId: number
    role: ArenaRole
}

const inputClass =
    'w-full rounded-lg border border-slate-600 bg-slate-950 p-3 text-sm text-white'

const buttonClass =
    'rounded-lg bg-indigo-600 px-4 py-2 text-sm font-semibold text-white disabled:opacity-40'

function errorMessage(error: unknown): string {
    if (isAxiosError(error)) {
        return error.response?.data?.message
            ?? error.message
    }

    return error instanceof Error
        ? error.message
        : 'Arena operation failed'
}

function ArenaContent({ matchId, role }: Props) {
    const [status, setStatus] =
        useState<ArenaStatusResponse | null>(null)

    const [scenarios, setScenarios] =
        useState<ArenaScenario[]>([])

    const [objectives, setObjectives] =
        useState<ArenaObjective[]>([])

    const [receipts, setReceipts] =
        useState<ArenaTelemetryReceipt[]>([])

    const [error, setError] = useState('')
    const [notice, setNotice] = useState('')
    const [busy, setBusy] = useState(false)

    const [scenarioCode, setScenarioCode] = useState('')
    const [sequence, setSequence] = useState('1')

    const [objectiveOptions, setObjectiveOptions] =
        useState<ArenaObjectiveOption[]>([])

    const [ruleId, setRuleId] = useState('')
    const [evidenceId, setEvidenceId] = useState('')
    const [report, setReport] = useState('')

    const [reviewId, setReviewId] = useState('')
    const [comment, setComment] = useState('')

    const refresh = useCallback(async (signal?: AbortSignal) => {
        try {
            const nextStatus =
                await arenaService.getStatus(matchId, signal)

            if (signal?.aborted) return

            setStatus(nextStatus)

            if (nextStatus.status === 'NOT_PREPARED') {
                setObjectives([])
                setObjectiveOptions([])
                setScenarios([])
                setError('')
                return
            }

            const [nextObjectives, nextScenarios, nextOptions] =
                await Promise.all([
                    arenaService.getObjectives(matchId, signal),
                    role === 'WHITE'
                        ? arenaService.getScenarios(matchId, signal)
                        : Promise.resolve([]),
                    role !== 'WHITE'
                        ? arenaService.getMyObjectiveOptions(
                            matchId, signal)
                        : Promise.resolve([]),
                ])

            if (signal?.aborted) return

            setObjectives(nextObjectives)
            setScenarios(nextScenarios)
            setObjectiveOptions(nextOptions)
            setError('')
        } catch (cause) {
            if (!signal?.aborted) {
                setError(errorMessage(cause))
            }
        }
    }, [matchId, role])

    useEffect(() => {
        const controller = new AbortController()
        let timer: ReturnType<typeof setTimeout>

        const poll = async () => {
            await refresh(controller.signal)

            if (!controller.signal.aborted) {
                timer = setTimeout(poll, 5000)
            }
        }

        void poll()

        return () => {
            controller.abort()
            clearTimeout(timer)
        }
    }, [refresh])

    async function execute(
        action: () => Promise<void>,
    ) {
        setBusy(true)
        setError('')
        setNotice('')

        try {
            await action()
            await refresh()
        } catch (cause) {
            setError(errorMessage(cause))
        } finally {
            setBusy(false)
        }
    }

    const ready = status?.ready === true

    const validId = (value: string) =>
        /^\d+$/.test(value)
        && Number.isSafeInteger(Number(value))
        && Number(value) > 0

    const validSequence =
        /^\d+$/.test(sequence)
        && Number.isSafeInteger(Number(sequence))

    return (
        <section className="space-y-5 rounded-xl border border-slate-700 bg-slate-900 p-5 text-slate-200">

            <header className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h2 className="text-xl font-bold text-white">
                        Enterprise Arena
                    </h2>
                    <p className="text-sm text-slate-400">
                        Match #{matchId} · {role} Team
                    </p>
                </div>

                <button
                    className={buttonClass}
                    disabled={busy}
                    onClick={() => void refresh()}
                >
                    Refresh
                </button>
            </header>

            {error && (
                <p role="alert" className="text-sm text-red-300">
                    {error}
                </p>
            )}

            {notice && (
                <p role="status" className="text-sm text-emerald-300">
                    {notice}
                </p>
            )}

            <div className="rounded-lg border border-slate-700 p-4">
                <p className="font-semibold">
                    Status: {status?.status ?? 'LOADING'}
                </p>

                <p className="text-sm text-slate-400">
                    {status?.message}
                </p>

                <p className={ready
                    ? 'text-emerald-300'
                    : 'text-amber-300'}>
                    {ready ? 'Arena ready' : 'Arena not ready'}
                </p>
            </div>

            {status?.components && status.components.length > 0 && (
                <div className="grid gap-3 md:grid-cols-3">
                    {status.components.map(component => (
                        <div
                            key={component.component}
                            className="rounded-lg border border-slate-700 p-3"
                        >
                            <p className="text-xs text-slate-400">
                                {component.component}
                            </p>

                            <p className={
                                component.status === 'AVAILABLE'
                                    ? 'font-bold text-emerald-300'
                                    : 'font-bold text-amber-300'
                            }>
                                {component.status}
                            </p>

                            <p className="text-xs text-slate-400">
                                {component.message}
                            </p>
                        </div>
                    ))}
                </div>
            )}

            {role === 'WHITE'
                && status?.status !== 'NOT_PREPARED' && (
                <div className="space-y-3 rounded-lg border border-slate-700 p-4">
                    <h3 className="font-semibold text-white">
                        Scenario Control
                    </h3>

                    <p className="text-sm text-slate-400">
                        Dispatch simulated defensive training events.
                    </p>

                    <select
                        className={inputClass}
                        value={scenarioCode}
                        onChange={event =>
                            setScenarioCode(event.target.value)}
                    >
                        <option value="">Select scenario</option>

                        {scenarios.map(scenario => (
                            <option
                                key={scenario.code}
                                value={scenario.code}
                            >
                                {scenario.name}
                            </option>
                        ))}
                    </select>

                    <input
                        className={inputClass}
                        type="number"
                        min={0}
                        step={1}
                        value={sequence}
                        onChange={event =>
                            setSequence(event.target.value)}
                        placeholder="Sequence"
                    />

                    <button
                        className={buttonClass}
                        disabled={
                            busy || !ready || !scenarioCode
                            || !validSequence
                        }
                        onClick={() => void execute(async () => {
                            const result =
                                await arenaService.dispatch(
                                    matchId,
                                    scenarioCode,
                                    Number(sequence),
                                )

                            setReceipts(result)
                            setSequence(String(Number(sequence) + 1))
                            setNotice('Scenario telemetry received')
                        })}
                    >
                        Dispatch simulated scenario
                    </button>

                    {receipts.map(receipt => (
                        <p
                            key={receipt.telemetryId}
                            className="text-sm text-slate-300"
                        >
                            Event #{receipt.eventId}
                            {' · Evidence '}
                            {receipt.evidenceId ?? 'N/A'}
                            {receipt.duplicate ? ' · Duplicate' : ''}
                        </p>
                    ))}
                </div>
            )}

            {role !== 'WHITE'
                && status?.status !== 'NOT_PREPARED' && (
                <div className="space-y-3 rounded-lg border border-slate-700 p-4">
                    <h3 className="font-semibold text-white">
                        Submit Objective Report
                    </h3>

                    <label className="block space-y-2">
                        <span className="text-sm text-slate-300">
                            Select objective
                        </span>

                        <select
                            className={inputClass}
                            value={ruleId}
                            onChange={event =>
                                setRuleId(event.target.value)}
                        >
                            <option value="">
                                Select objective
                            </option>

                            {objectiveOptions.map(option => (
                                <option
                                    key={option.id}
                                    value={option.id}
                                >
                                    {option.name}
                                    {' - '}
                                    {option.points} points
                                </option>
                            ))}
                        </select>
                    </label>

                    {objectiveOptions
                        .filter(option =>
                            String(option.id) === ruleId)
                        .map(option => (
                            <p
                                key={option.id}
                                className="text-sm text-slate-400"
                            >
                                {option.description}
                            </p>
                        ))}

                    <ArenaEvidenceBrowser
                        matchId={matchId}
                        role={role}
                        selectedId={evidenceId}
                        onSelect={setEvidenceId}
                    />

                    <textarea
                        className={inputClass}
                        rows={5}
                        maxLength={4000}
                        value={report}
                        onChange={event =>
                            setReport(event.target.value)}
                        placeholder="Investigation findings and results"
                    />

                    <button
                        className={buttonClass}
                        disabled={
                            busy || !ready || !validId(ruleId)
                            || !objectiveOptions.some(option =>
                                String(option.id) === ruleId)
                            || !validId(evidenceId) || !report.trim()
                        }
                        onClick={() => void execute(async () => {
                            await arenaService.submit(matchId, {
                                ruleId: Number(ruleId),
                                evidenceId: Number(evidenceId),
                                report: report.trim(),
                            })

                            setReport('')
                            setNotice('Objective submitted for review')
                        })}
                    >
                        Submit report
                    </button>
                </div>
            )}

            <div className="space-y-3">
                <h3 className="font-semibold text-white">
                    Objective Submissions
                </h3>

                {objectives.length === 0 && (
                    <p className="text-sm text-slate-400">
                        No submissions available.
                    </p>
                )}

                {role === 'WHITE' && (
                    <ArenaEvidenceBrowser
                        matchId={matchId}
                        role="WHITE"
                    />
                )}

                {objectives.map(objective => (
                    <article
                        key={objective.id}
                        className="space-y-2 rounded-lg border border-slate-700 p-4"
                    >
                        <div className="flex justify-between gap-2">
                            <span>
                                {objective.side} · Rule #{objective.ruleId}
                            </span>

                            <span className="font-semibold">
                                {objective.status}
                            </span>
                        </div>

                        <p className="text-sm text-slate-400">
                            Evidence #{objective.evidenceId}
                        </p>

                        <p className="whitespace-pre-wrap break-words text-sm">
                            {objective.report}
                        </p>

                        {objective.reviewComment && (
                            <p className="text-sm text-slate-400">
                                Review: {objective.reviewComment}
                            </p>
                        )}

                        {role === 'WHITE'
                            && objective.status === 'PENDING' && (
                            <button
                                className={buttonClass}
                                disabled={busy}
                                onClick={() => {
                                    setReviewId(objective.id)
                                    setComment('')
                                }}
                            >
                                Review submission
                            </button>
                        )}
                    </article>
                ))}
            </div>

            {role === 'WHITE' && reviewId && (
                <div className="space-y-3 rounded-lg border border-indigo-500 p-4">
                    <h3 className="font-semibold">
                        Staff Adjudication
                    </h3>

                    <textarea
                        className={inputClass}
                        rows={4}
                        maxLength={1000}
                        value={comment}
                        onChange={event =>
                            setComment(event.target.value)}
                        placeholder="Verification and review comment"
                    />

                    <div className="flex flex-wrap gap-3">
                        {[true, false].map(approved => (
                            <button
                                key={String(approved)}
                                className={buttonClass}
                                disabled={
                                    busy || !comment.trim()
                                    || (approved && !ready)
                                }
                                onClick={() => void execute(async () => {
                                    await arenaService.review(
                                        matchId,
                                        reviewId,
                                        {
                                            approved,
                                            comment: comment.trim(),
                                        },
                                    )

                                    setReviewId('')
                                    setComment('')
                                    setNotice('Review recorded')
                                })}
                            >
                                {approved ? 'Approve' : 'Reject'}
                            </button>
                        ))}

                        <button
                            className="px-3 text-sm text-slate-300"
                            onClick={() => setReviewId('')}
                        >
                            Cancel
                        </button>
                    </div>
                </div>
            )}
        </section>
    )
}

export default function ArenaWorkspace(props: Props) {
    return (
        <ArenaContent
            key={`${props.matchId}:${props.role}`}
            {...props}
        />
    )
}
