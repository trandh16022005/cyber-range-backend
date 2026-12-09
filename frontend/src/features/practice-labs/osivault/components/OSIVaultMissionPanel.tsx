import {
    ArrowDown,
    ArrowRight,
    ArrowUp,
    CheckCircle2,
    CircleAlert,
    Lightbulb,
    Loader2,
    RotateCcw,
    Target,
} from 'lucide-react'

import {
    formatRecordValue,
    formatScore,
    getRecordId,
    missionStatusLabels,
    missionStatusStyles,
    missionTypeLabels,
} from '../osivault.utils'

import OSIVaultToolRenderer from '../tools/OSIVaultToolRenderer'

import type {
    OSIVaultMissionProgress,
    OSIVaultMissionContent,
    OSIVaultMissionAnswer,
    OSIVaultMissionSubmissionResult,
    OSIVaultHintResponse,
    OSIVaultHintLevel,
} from '../osivault.types'

interface OSIVaultMissionPanelProps {

    mission: OSIVaultMissionProgress | null
    content: OSIVaultMissionContent | null

    answer: OSIVaultMissionAnswer

    result: OSIVaultMissionSubmissionResult | null

    hints: OSIVaultHintResponse[]

    busy: boolean
    canSubmit: boolean
    canRevealHint: boolean

    onAnswerChange: (
        answer: OSIVaultMissionAnswer,
    ) => void

    onSubmit: () => void

    onRevealHint: (
        level: OSIVaultHintLevel,
    ) => void

    onResetAnswer: () => void

    onContinue: () => void
}

export default function OSIVaultMissionPanel({
                                                 mission,
                                                 content,
                                                 answer,
                                                 result,
                                                 hints,
                                                 busy,
                                                 canSubmit,
                                                 canRevealHint,
                                                 onAnswerChange,
                                                 onSubmit,
                                                 onRevealHint,
                                                 onResetAnswer,
                                                 onContinue,
                                             }: OSIVaultMissionPanelProps) {

    if (!mission) {
        return (
            <section className="rounded-xl border border-slate-800 bg-slate-950 p-10 text-center">

                <Target
                    size={36}
                    className="mx-auto text-slate-600"
                />

                <h2 className="mt-4 font-semibold text-white">
                    Select a Recovery Mission
                </h2>

                <p className="mt-2 text-sm text-slate-400">
                    Choose an available mission from
                    the OSI Recovery Chain.
                </p>

                <button
                    type="button"
                    disabled={busy}
                    onClick={onContinue}
                    className="mt-5 rounded-lg bg-cyan-700 px-4 py-2 text-sm text-white disabled:opacity-40"
                >
                    Continue Recovery
                </button>

            </section>
        )
    }

    const completed =
        mission.status === 'COMPLETED'

    const readOnly =
        busy || completed || !canSubmit

    const interaction =
        content?.interactionType

    const selectionMode =
        interaction === 'SINGLE_SELECTION' ||
        interaction === 'MULTIPLE_SELECTION' ||
        interaction === 'INTEGRITY_VERIFICATION'

    const multipleSelection =
        interaction === 'MULTIPLE_SELECTION'

    const orderingMode =
        interaction === 'ORDERING'

    const textMode =
        interaction === 'TEXT_RECONSTRUCTION' ||
        interaction === 'BINARY_RECONSTRUCTION'

    const supported =
        selectionMode || orderingMode || textMode

    const nextHintLevel =
        mission.hintsUsed + 1

    const hintPenaltyPercent =
        [10, 20, 30][mission.hintsUsed] ?? 0

    const records =
        content?.records ?? []

    const orderedRecords =
        answer.orderedIds.map(id =>
            records.find(record =>
                getRecordId(record) === id,
            ),
        ).filter(record => record !== undefined)

    function selectRecord(id: string) {

        if (readOnly || !id) {
            return
        }

        if (multipleSelection) {

            const exists =
                answer.selectedIds.includes(id)

            onAnswerChange({
                ...answer,
                selectedIds: exists
                    ? answer.selectedIds.filter(
                        item => item !== id,
                    )
                    : [...answer.selectedIds, id],
            })

            return
        }

        onAnswerChange({
            ...answer,
            selectedIds: [id],
        })
    }

    function appendRecord(id: string) {

        if (
            readOnly ||
            !id ||
            answer.orderedIds.includes(id)
        ) {
            return
        }

        onAnswerChange({
            ...answer,
            orderedIds: [...answer.orderedIds, id],
        })
    }

    function moveRecord(
        index: number,
        direction: -1 | 1,
    ) {

        if (readOnly) {
            return
        }

        const target = index + direction

        if (
            target < 0 ||
            target >= answer.orderedIds.length
        ) {
            return
        }

        const updated = [...answer.orderedIds]

        const current = updated[index]!

        updated[index] = updated[target]!

        updated[target] = current

        onAnswerChange({
            ...answer,
            orderedIds: updated,
        })
    }

    function removeRecord(id: string) {

        if (readOnly) {
            return
        }

        onAnswerChange({
            ...answer,
            orderedIds: answer.orderedIds.filter(
                item => item !== id,
            ),
        })
    }

    const answerReady =
        selectionMode
            ? answer.selectedIds.length > 0
            : orderingMode
                ? records.length > 0 &&
                answer.orderedIds.length === records.length
                : textMode
                    ? answer.text.trim().length > 0
                    : false

    return (
        <section className="space-y-5 rounded-2xl border border-slate-800 bg-slate-950 p-5">

            {/* MISSION HEADER */}

            <div className="flex flex-wrap items-start justify-between gap-4">

                <div>
                    <p className="font-mono text-xs tracking-widest text-cyan-400">
                        {mission.missionId}
                        {' / '}
                        {missionTypeLabels[mission.type]}
                    </p>

                    <h2 className="mt-2 text-xl font-bold text-white">
                        {mission.title}
                    </h2>

                    {content && (
                        <p className="mt-2 font-mono text-xs text-slate-500">
                            TOOL: {content.toolId}
                        </p>
                    )}
                </div>

                <span className={`rounded-md border px-3 py-1 text-xs ${missionStatusStyles[mission.status]}`}>
                    {missionStatusLabels[mission.status]}
                </span>

            </div>

            {/* MISSION STATISTICS */}

            <div className="grid grid-cols-2 gap-2 lg:grid-cols-4">

                {[
                    ['Maximum', mission.maxScore],
                    ['Available', mission.availableScore],
                    ['Awarded', mission.awardedScore],
                    ['Attempts', mission.attempts],
                ].map(([label, value]) => (
                    <div
                        key={label}
                        className="rounded-lg border border-slate-800 bg-slate-900 p-3"
                    >
                        <p className="text-xs text-slate-500">
                            {label}
                        </p>

                        <p className="mt-2 font-mono text-lg font-semibold text-slate-200">
                            {formatScore(Number(value))}
                        </p>
                    </div>
                ))}

            </div>

            {/* CONTENT */}

            {!content ? (

                <div className="flex items-center justify-center gap-3 rounded-xl border border-slate-800 p-8 text-sm text-slate-400">

                    {busy && (
                        <Loader2
                            size={18}
                            className="animate-spin"
                        />
                    )}

                    {busy
                        ? 'Loading mission records...'
                        : 'Mission content is unavailable. Refresh the workspace.'}

                </div>

            ) : (

                <>
                    <div className="rounded-xl border border-cyan-900/50 bg-cyan-950/20 p-4">

                        <h3 className="text-sm font-semibold text-cyan-300">
                            Mission Instructions
                        </h3>

                        <p className="mt-2 whitespace-pre-line text-sm leading-7 text-slate-300">
                            {content.instruction}
                        </p>

                    </div>

                    <OSIVaultToolRenderer
                        context={{
                            missionId: mission.missionId,
                            layerNumber: mission.layerNumber,
                            toolId: content.toolId,
                            instruction: content.instruction,
                            records: content.records,
                            metadata: content.metadata,
                            disabled: readOnly,
                        }}
                    />

                    {/* REFERENCE INFORMATION */}

                    {Object.keys(content.metadata).length > 0 && (

                        <div className="rounded-xl border border-slate-800 bg-slate-900/50 p-4">

                            <h3 className="text-sm font-semibold text-white">
                                Reference Information
                            </h3>

                            <dl className="mt-3 space-y-3">

                                {Object.entries(content.metadata).map(
                                    ([key, value]) => (

                                        <div key={key}>

                                            <dt className="font-mono text-xs text-slate-500">
                                                {key}
                                            </dt>

                                            <dd className="mt-1 whitespace-pre-wrap break-all font-mono text-xs leading-5 text-cyan-200">
                                                {formatRecordValue(value)}
                                            </dd>

                                        </div>
                                    ),
                                )}

                            </dl>

                        </div>
                    )}

                    {/* RECORD COLLECTION */}

                    <div>

                        <h3 className="text-sm font-semibold text-white">
                            Investigation Records
                        </h3>

                        <div className="mt-3 grid gap-3 lg:grid-cols-2">

                            {records.map((record, index) => {

                                const id = getRecordId(record)

                                const selected =
                                    answer.selectedIds.includes(id)

                                const ordered =
                                    answer.orderedIds.includes(id)

                                return (
                                    <div
                                        key={`${id}-${index}`}
                                        className={`rounded-xl border p-4 ${
                                            selected || ordered
                                                ? 'border-cyan-500/50 bg-cyan-500/5'
                                                : 'border-slate-800 bg-slate-900/50'
                                        }`}
                                    >

                                        <p className="font-mono text-xs font-semibold text-cyan-300">
                                            {id || `Record ${index + 1}`}
                                        </p>

                                        <dl className="mt-3 space-y-2">

                                            {Object.entries(record)
                                                .filter(([key]) => key !== 'id')
                                                .map(([key, value]) => (

                                                    <div key={key}>

                                                        <dt className="text-xs text-slate-500">
                                                            {key}
                                                        </dt>

                                                        <dd className="mt-1 whitespace-pre-wrap break-all font-mono text-xs leading-5 text-slate-200">
                                                            {formatRecordValue(value)}
                                                        </dd>

                                                    </div>
                                                ))}

                                        </dl>

                                        {selectionMode && (

                                            <label className="mt-4 flex cursor-pointer items-center gap-2 text-xs text-slate-300">

                                                <input
                                                    type={
                                                        multipleSelection
                                                            ? 'checkbox'
                                                            : 'radio'
                                                    }
                                                    name={`mission-${mission.missionId}`}
                                                    checked={selected}
                                                    disabled={readOnly || !id}
                                                    onChange={() => selectRecord(id)}
                                                    className="accent-cyan-500"
                                                />

                                                Select Record

                                            </label>
                                        )}

                                        {orderingMode && (

                                            <button
                                                type="button"
                                                disabled={readOnly || ordered || !id}
                                                onClick={() => appendRecord(id)}
                                                className="mt-4 rounded-lg border border-cyan-800 px-3 py-2 text-xs text-cyan-300 hover:bg-cyan-950 disabled:opacity-40"
                                            >
                                                {ordered
                                                    ? 'Added to Sequence'
                                                    : 'Add to Sequence'}
                                            </button>
                                        )}

                                    </div>
                                )
                            })}

                        </div>

                    </div>

                    {/* ORDERING WORKSPACE */}

                    {orderingMode && (

                        <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">

                            <h3 className="font-semibold text-white">
                                Reconstruction Sequence
                            </h3>

                            <p className="mt-2 text-xs text-slate-400">
                                Add records and arrange them in the required order.
                            </p>

                            <div className="mt-4 space-y-2">

                                {orderedRecords.map((record, index) => {

                                    const id = getRecordId(record)

                                    return (
                                        <div
                                            key={id}
                                            className="flex flex-wrap items-center gap-2 rounded-lg border border-slate-700 bg-slate-950 p-3"
                                        >

                                            <span className="font-mono text-xs text-slate-500">
                                                {index + 1}.
                                            </span>

                                            <span className="flex-1 font-mono text-xs text-cyan-300">
                                                {id}
                                            </span>

                                            <button
                                                type="button"
                                                aria-label={`Move ${id} up`}
                                                disabled={readOnly || index === 0}
                                                onClick={() => moveRecord(index, -1)}
                                                className="rounded p-2 text-slate-300 hover:bg-slate-800 disabled:opacity-30"
                                            >
                                                <ArrowUp size={15} />
                                            </button>

                                            <button
                                                type="button"
                                                aria-label={`Move ${id} down`}
                                                disabled={
                                                    readOnly ||
                                                    index === orderedRecords.length - 1
                                                }
                                                onClick={() => moveRecord(index, 1)}
                                                className="rounded p-2 text-slate-300 hover:bg-slate-800 disabled:opacity-30"
                                            >
                                                <ArrowDown size={15} />
                                            </button>

                                            <button
                                                type="button"
                                                disabled={readOnly}
                                                onClick={() => removeRecord(id)}
                                                className="px-2 text-xs text-red-300 disabled:opacity-30"
                                            >
                                                Remove
                                            </button>

                                        </div>
                                    )
                                })}

                                {orderedRecords.length === 0 && (
                                    <p className="py-4 text-center text-sm text-slate-500">
                                        No records added.
                                    </p>
                                )}

                            </div>

                        </div>
                    )}

                    {/* TEXT RECONSTRUCTION */}

                    {textMode && (

                        <div className="rounded-xl border border-slate-800 bg-slate-900 p-4">

                            <label
                                htmlFor="osivault-reconstructed-answer"
                                className="text-sm font-semibold text-white"
                            >
                                {interaction === 'BINARY_RECONSTRUCTION'
                                    ? 'Recovered Bitstream'
                                    : 'Reconstructed Content'}
                            </label>

                            <textarea
                                id="osivault-reconstructed-answer"
                                value={answer.text}
                                disabled={readOnly}
                                maxLength={16384}
                                spellCheck={false}
                                autoComplete="off"
                                onChange={event =>
                                    onAnswerChange({
                                        ...answer,
                                        text: event.target.value,
                                    })
                                }
                                placeholder="Enter reconstructed content..."
                                className="mt-3 min-h-36 w-full resize-y rounded-lg border border-slate-700 bg-slate-950 p-3 font-mono text-sm text-cyan-200 outline-none focus:border-cyan-500 disabled:opacity-60"
                            />

                        </div>
                    )}

                    {!supported && (

                        <div className="rounded-xl border border-amber-500/20 bg-amber-500/5 p-4 text-sm text-amber-200">

                            This answer format is not supported by the current
                            submission panel.

                        </div>
                    )}

                </>
            )}

            {/* HINT WORKSPACE */}

            <div className="rounded-xl border border-amber-500/20 bg-amber-500/5 p-4">

                <div className="flex items-center gap-2">

                    <Lightbulb
                        size={18}
                        className="text-amber-300"
                    />

                    <h3 className="font-semibold text-amber-200">
                        Recovery Assistance
                    </h3>

                </div>

                <p className="mt-2 text-xs text-slate-400">
                    Revealed hints: {mission.hintsUsed}/3
                    {' · '}
                    Score penalty: {formatScore(mission.hintPenalty)} pts
                </p>

                <div className="mt-4 space-y-3">

                    {hints.map(hint => (

                        <div
                            key={hint.level}
                            className="rounded-lg border border-amber-500/10 bg-slate-950/70 p-3"
                        >

                            <p className="text-xs font-semibold text-amber-300">
                                Level {hint.level}: {hint.title}
                            </p>

                            <p className="mt-2 text-sm leading-6 text-slate-300">
                                {hint.content}
                            </p>

                        </div>
                    ))}

                </div>

                {nextHintLevel <= 3 && !completed && (

                    <button
                        type="button"
                        disabled={!canRevealHint || busy}
                        onClick={() =>
                            onRevealHint(
                                nextHintLevel as OSIVaultHintLevel,
                            )
                        }
                        className="mt-4 rounded-lg border border-amber-500/30 px-3 py-2 text-xs text-amber-300 hover:bg-amber-500/10 disabled:opacity-40"
                    >
                        Reveal Hint {nextHintLevel}
                        {' · '}
                        Additional {hintPenaltyPercent}% penalty
                    </button>
                )}

            </div>

            {/* SUBMISSION FEEDBACK */}

            {result && (

                <div
                    role="status"
                    className={`flex items-start gap-3 rounded-xl border p-4 ${
                        result.correct
                            ? 'border-emerald-500/30 bg-emerald-500/10 text-emerald-200'
                            : 'border-red-500/30 bg-red-500/10 text-red-200'
                    }`}
                >

                    {result.correct
                        ? <CheckCircle2 size={20} />
                        : <CircleAlert size={20} />}

                    <div>

                        <p className="font-semibold">
                            {result.correct
                                ? 'Recovery Verified'
                                : 'Analysis Not Verified'}
                        </p>

                        <p className="mt-1 text-sm">
                            {result.message}
                        </p>

                    </div>

                </div>
            )}

            {/* ACTIONS */}

            <div className="flex flex-wrap justify-end gap-3 border-t border-slate-800 pt-5">

                {completed || result?.correct ? (

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onContinue}
                        className="inline-flex items-center gap-2 rounded-lg bg-emerald-700 px-5 py-3 text-sm font-semibold text-white hover:bg-emerald-600 disabled:opacity-40"
                    >
                        Continue Recovery

                        <ArrowRight size={17} />
                    </button>

                ) : (

                    <>
                        <button
                            type="button"
                            disabled={busy}
                            onClick={onResetAnswer}
                            className="inline-flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-3 text-sm text-slate-300 hover:bg-slate-800 disabled:opacity-40"
                        >
                            <RotateCcw size={15} />

                            Clear Answer
                        </button>

                        <button
                            type="button"
                            disabled={
                                !canSubmit ||
                                !answerReady ||
                                !supported ||
                                busy
                            }
                            onClick={onSubmit}
                            className="inline-flex items-center gap-2 rounded-lg bg-cyan-700 px-5 py-3 text-sm font-semibold text-white hover:bg-cyan-600 disabled:cursor-not-allowed disabled:opacity-40"
                        >
                            Submit Analysis

                            <ArrowRight size={17} />
                        </button>
                    </>
                )}

            </div>

        </section>
    )
}
