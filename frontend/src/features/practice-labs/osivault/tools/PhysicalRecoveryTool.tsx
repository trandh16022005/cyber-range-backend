import { useState } from 'react'

import {
    Activity,
    Radio,
    Binary,
    SlidersHorizontal,
    Info,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type PhysicalRecoveryToolProps = {
    context: OSIVaultToolContext
}

type SignalPoint = {
    id: string
    position: number
    amplitude: number
}

function formatValue(value: unknown): string {

    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'object') {
        return JSON.stringify(value, null, 2)
    }

    return String(value)
}

function getNumericValue(value: unknown): number | null {

    return typeof value === 'number' &&
    Number.isFinite(value)
        ? value
        : null
}

function getSignalPoints(
    records: readonly OSIVaultToolRecord[],
): SignalPoint[] {

    return records.flatMap((record, index) => {

        const amplitude = getNumericValue(record.amplitude)

        if (amplitude === null) {
            return []
        }

        return [{
            id: String(record.id ?? `sample-${index}`),
            position:
                getNumericValue(record.position) ?? index + 1,
            amplitude,
        }]

    }).sort((first, second) =>
        first.position - second.position,
    )
}

// ==================================================
// SHARED INFORMATION PANEL
// ==================================================

function InformationPanel({
                              title,
                              data,
                          }: {
    title: string
    data: Record<string, unknown>
}) {

    return (
        <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2 text-sm font-semibold text-slate-200">

                <Info size={16} className="text-cyan-400" />

                {title}

            </h4>

            <div className="mt-3 grid gap-3 sm:grid-cols-2">

                {Object.entries(data).map(([key, value]) => (

                    <div
                        key={key}
                        className="min-w-0 rounded-md border border-slate-800 bg-slate-950 p-3"
                    >

                        <p className="break-all text-xs text-slate-500">
                            {key}
                        </p>

                        <pre className="mt-1 whitespace-pre-wrap break-all font-mono text-xs text-slate-300">
                            {formatValue(value)}
                        </pre>

                    </div>

                ))}

            </div>

        </div>
    )
}

// ==================================================
// SIGNAL ANALYZER
// ==================================================

function SignalAnalyzer({
                            records,
                        }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Radio size={18} />

                Signal Spectrum Records

            </div>

            <div className="overflow-x-auto rounded-lg border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Signal ID</th>
                        <th className="p-3">Frequency</th>
                        <th className="p-3">Samples</th>
                        <th className="p-3">Quality</th>
                    </tr>

                    </thead>

                    <tbody className="divide-y divide-slate-800">

                    {records.map((record, index) => (

                        <tr
                            key={`${String(record.id)}-${index}`}
                            className="bg-slate-900 hover:bg-slate-800"
                        >

                            <td className="p-3 font-mono text-cyan-300">
                                {formatValue(record.id)}
                            </td>

                            <td className="p-3 text-slate-200">
                                {formatValue(record.frequency)}
                            </td>

                            <td className="p-3 text-slate-300">
                                {formatValue(record.sampleCount)}
                            </td>

                            <td className="p-3 text-slate-300">
                                {formatValue(record.quality)}
                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            <div className="rounded-lg border border-slate-700 bg-slate-900 p-3 text-xs text-slate-400">

                Available signal records: {records.length}

            </div>

        </div>
    )
}

// ==================================================
// SIGNAL FILTER
// ==================================================

function SignalFilter({
                          records,
                      }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [showGrid, setShowGrid] = useState(true)

    const points = getSignalPoints(records)

    const width = 760
    const height = 260
    const padding = 35

    const plotWidth = width - padding * 2
    const plotHeight = height - padding * 2

    const minimum = Math.min(
        0,
        ...points.map(point => point.amplitude),
    )

    const maximum = Math.max(
        100,
        ...points.map(point => point.amplitude),
    )

    const range = maximum - minimum || 1

    const coordinates = points.map((point, index) => ({

        ...point,

        x: padding +
            index * plotWidth /
            Math.max(points.length - 1, 1),

        y: padding +
            (maximum - point.amplitude) /
            range * plotHeight,

    }))

    const polyline = coordinates
        .map(point => `${point.x},${point.y}`)
        .join(' ')

    return (
        <div className="space-y-4">

            <div className="flex flex-wrap items-center justify-between gap-3">

                <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                    <Activity size={18} />

                    Signal Sample Visualization

                </div>

                <label className="flex items-center gap-2 text-xs text-slate-400">

                    <input
                        type="checkbox"
                        checked={showGrid}
                        onChange={event =>
                            setShowGrid(event.target.checked)
                        }
                        className="accent-cyan-500"
                    />

                    Show grid

                </label>

            </div>

            <div className="overflow-hidden rounded-lg border border-slate-700 bg-slate-950 p-2">

                {points.length === 0 ? (

                    <p className="p-6 text-center text-sm text-slate-500">
                        No numeric sample data available.
                    </p>

                ) : (

                    <svg
                        viewBox={`0 0 ${width} ${height}`}
                        className="h-auto w-full"
                        role="img"
                        aria-label="Simulated signal amplitude chart"
                    >

                        {showGrid && Array.from(
                            { length: 6 },
                            (_, index) => {

                                const y =
                                    padding + index * plotHeight / 5

                                const value =
                                    maximum - index * range / 5

                                return (
                                    <g key={index}>

                                        <line
                                            x1={padding}
                                            x2={width - padding}
                                            y1={y}
                                            y2={y}
                                            stroke="#1e293b"
                                            strokeDasharray="4 4"
                                        />

                                        <text
                                            x={padding - 8}
                                            y={y + 4}
                                            textAnchor="end"
                                            fontSize="10"
                                            fill="#94a3b8"
                                        >
                                            {value.toFixed(0)}
                                        </text>

                                    </g>
                                )
                            },
                        )}

                        <line
                            x1={padding}
                            x2={padding}
                            y1={padding}
                            y2={height - padding}
                            stroke="#475569"
                        />

                        <line
                            x1={padding}
                            x2={width - padding}
                            y1={height - padding}
                            y2={height - padding}
                            stroke="#475569"
                        />

                        <polyline
                            points={polyline}
                            fill="none"
                            stroke="#22d3ee"
                            strokeWidth="2"
                            strokeLinejoin="round"
                        />

                        {coordinates.map((point, index) => (

                            <g key={`${point.id}-${index}`}>

                                <circle
                                    cx={point.x}
                                    cy={point.y}
                                    r="4"
                                    fill="#22d3ee"
                                >
                                    <title>
                                        {point.id}: {point.amplitude}
                                    </title>
                                </circle>

                                <text
                                    x={point.x}
                                    y={height - padding + 17}
                                    textAnchor="middle"
                                    fontSize="9"
                                    fill="#64748b"
                                >
                                    {point.position}
                                </text>

                            </g>

                        ))}

                    </svg>

                )}

            </div>

            <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">

                <div className="rounded-lg border border-slate-700 bg-slate-900 p-3">

                    <p className="text-xs text-slate-500">
                        Total Samples
                    </p>

                    <p className="mt-1 text-xl font-semibold text-cyan-400">
                        {points.length}
                    </p>

                </div>

                <div className="rounded-lg border border-slate-700 bg-slate-900 p-3">

                    <p className="text-xs text-slate-500">
                        Minimum Amplitude
                    </p>

                    <p className="mt-1 text-xl font-semibold text-slate-200">
                        {points.length
                            ? Math.min(...points.map(point => point.amplitude))
                            : '—'}
                    </p>

                </div>

                <div className="rounded-lg border border-slate-700 bg-slate-900 p-3">

                    <p className="text-xs text-slate-500">
                        Maximum Amplitude
                    </p>

                    <p className="mt-1 text-xl font-semibold text-slate-200">
                        {points.length
                            ? Math.max(...points.map(point => point.amplitude))
                            : '—'}
                    </p>

                </div>

            </div>

            <div className="grid grid-cols-3 gap-2 sm:grid-cols-4 lg:grid-cols-6">

                {points.map((point, index) => (

                    <div
                        key={`${point.id}-${index}`}
                        className="rounded-lg border border-slate-700 bg-slate-900 p-3"
                    >

                        <p className="break-all font-mono text-xs text-slate-500">
                            {point.id}
                        </p>

                        <p className="mt-2 font-mono text-lg text-cyan-300">
                            {point.amplitude}
                        </p>

                    </div>

                ))}

            </div>

        </div>
    )
}

// ==================================================
// BINARY WORKSPACE
// ==================================================

function BinaryWorkspace({
                             records,
                         }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [scratchpad, setScratchpad] = useState('')

    const binary = scratchpad.replace(/\s/g, '')

    const valid = /^[01]*$/.test(binary)

    return (
        <div className="space-y-4">

            <div className="flex items-center gap-2 text-sm font-semibold text-cyan-400">

                <Binary size={18} />

                Binary Reconstruction Workspace

            </div>

            {records.map((record, index) => (

                <InformationPanel
                    key={`${String(record.id)}-${index}`}
                    title={`Source Record ${index + 1}`}
                    data={record}
                />

            ))}

            <div className="rounded-lg border border-slate-700 bg-slate-900 p-4">

                <label
                    htmlFor="osivault-binary-scratchpad"
                    className="text-sm font-medium text-slate-200"
                >
                    Binary Scratchpad
                </label>

                <textarea
                    id="osivault-binary-scratchpad"
                    value={scratchpad}
                    onChange={event =>
                        setScratchpad(event.target.value)
                    }
                    rows={4}
                    maxLength={16384}
                    spellCheck={false}
                    placeholder="Enter your reconstructed binary sequence..."
                    className="mt-3 w-full resize-y rounded-lg
                               border border-slate-700 bg-slate-950
                               p-3 font-mono text-sm text-cyan-300
                               outline-none focus:border-cyan-500"
                />

                <div className="mt-3 flex flex-wrap gap-4 text-xs text-slate-400">

                    <span>Bits: {valid ? binary.length : '—'}</span>

                    <span>
                        Full bytes: {valid
                        ? Math.floor(binary.length / 8)
                        : '—'}
                    </span>

                    <span>
                        Remaining bits: {valid
                        ? binary.length % 8
                        : '—'}
                    </span>

                </div>

                {!valid && (

                    <p className="mt-3 text-xs text-amber-400">
                        Use binary digits 0 and 1 only.
                        Whitespace is allowed.
                    </p>

                )}

                {valid && binary.length > 0 && (

                    <div className="mt-4 flex flex-wrap gap-2">

                        {binary.match(/.{1,8}/g)?.map((group, index) => (

                            <span
                                key={index}
                                className="rounded border border-slate-700
                                           bg-slate-950 px-3 py-2
                                           font-mono text-xs text-cyan-300"
                            >
                                {group}
                            </span>

                        ))}

                    </div>

                )}

                <button
                    type="button"
                    onClick={() => setScratchpad('')}
                    className="mt-4 rounded-md border border-slate-700
                               px-3 py-2 text-xs text-slate-300
                               hover:bg-slate-800"
                >
                    Clear Scratchpad
                </button>

                <p className="mt-3 text-xs leading-relaxed text-slate-500">

                    This scratchpad is for investigation only.
                    Submit your final answer through the mission panel.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// PHYSICAL RECOVERY TOOL
// ==================================================

function PhysicalRecoveryTool({
                                  context,
                              }: PhysicalRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 1) {
        return null
    }

    return (
        <OSIVaultToolShell
            tool={tool}
            disabled={context.disabled}
        >

            <div className="space-y-4">

                <div className="flex items-start gap-3 rounded-lg border border-cyan-900 bg-cyan-950/30 p-3">

                    <SlidersHorizontal
                        size={18}
                        className="mt-0.5 shrink-0 text-cyan-400"
                    />

                    <div>

                        <p className="text-xs font-semibold text-cyan-400">
                            Mission Instruction
                        </p>

                        <p className="mt-1 text-xs leading-relaxed text-slate-300">
                            {context.instruction}
                        </p>

                    </div>

                </div>

                {context.toolId === 'signal-analyzer' && (

                    <SignalAnalyzer
                        records={context.records}
                    />

                )}

                {context.toolId === 'signal-filter' && (

                    <SignalFilter
                        records={context.records}
                    />

                )}

                {context.toolId === 'binary-workspace' && (

                    <BinaryWorkspace
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {Object.keys(context.metadata).length > 0 && (

                    <InformationPanel
                        title="Reference Metadata"
                        data={context.metadata}
                    />

                )}

            </div>

        </OSIVaultToolShell>
    )
}

export default PhysicalRecoveryTool
