import { useState } from 'react'

import {
    FileCode2,
    Binary,
    ShieldCheck,
    Info,
    Search,
    RotateCcw,
    ArrowLeftRight,
} from 'lucide-react'

import type {
    OSIVaultToolContext,
    OSIVaultToolRecord,
} from './osivault-tool.types'

import { resolveOSIVaultTool } from './osivault-tool.registry'

import OSIVaultToolShell from './OSIVaultToolShell'

type PresentationRecoveryToolProps = {
    context: OSIVaultToolContext
}

type EncodingFormat =
    | 'UTF8'
    | 'HEX'
    | 'BASE64'
    | 'BINARY'

const encodingFormats: {
    value: EncodingFormat
    label: string
}[] = [
    { value: 'UTF8', label: 'UTF-8 Text' },
    { value: 'HEX', label: 'Hexadecimal' },
    { value: 'BASE64', label: 'Base64' },
    { value: 'BINARY', label: 'Binary' },
]

function formatValue(value: unknown): string {

    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'object') {
        return JSON.stringify(value, null, 2)
    }

    return String(value)
}

// ==================================================
// SHARED RECORD DETAILS
// ==================================================

function RecordDetails({
                           title,
                           record,
                       }: {
    title: string
    record: OSIVaultToolRecord
}) {

    return (
        <section className="min-w-0 rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-slate-200">

                <Info size={16} className="text-cyan-400" />

                {title}

            </h4>

            <div className="mt-3 grid gap-3 sm:grid-cols-2">

                {Object.entries(record).map(([key, value]) => (

                    <div
                        key={key}
                        className="min-w-0 rounded-md border
                                   border-slate-800 bg-slate-950 p-3"
                    >

                        <p className="break-all text-xs text-slate-500">
                            {key}
                        </p>

                        <pre className="mt-2 whitespace-pre-wrap
                                        break-all font-mono text-xs
                                        leading-relaxed text-slate-300">

                            {formatValue(value)}

                        </pre>

                    </div>

                ))}

            </div>

        </section>
    )
}

// ==================================================
// FORMAT INSPECTOR
// ==================================================

function FormatInspector({
                             records,
                         }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [search, setSearch] = useState('')

    const filteredRecords = records.filter(record =>
        JSON.stringify(record)
            .toLowerCase()
            .includes(search.trim().toLowerCase()),
    )

    const concepts = [
        {
            title: 'Encoding',
            description:
                'Represents information using another data format.',
        },
        {
            title: 'Compression',
            description:
                'Reduces the size of a data representation.',
        },
        {
            title: 'Encryption',
            description:
                'Protects information confidentiality using cryptographic methods.',
        },
    ]

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <FileCode2 size={18} />

                Data Format Investigation

            </h4>

            <div className="grid gap-3 sm:grid-cols-3">

                {concepts.map(concept => (

                    <div
                        key={concept.title}
                        className="rounded-lg border
                                   border-slate-700 bg-slate-900 p-4"
                    >

                        <p className="text-sm font-semibold text-cyan-300">
                            {concept.title}
                        </p>

                        <p className="mt-2 text-xs leading-relaxed text-slate-400">
                            {concept.description}
                        </p>

                    </div>

                ))}

            </div>

            <div className="relative">

                <Search
                    size={16}
                    className="absolute left-3 top-3 text-slate-500"
                />

                <input
                    type="search"
                    value={search}
                    onChange={event =>
                        setSearch(event.target.value)
                    }
                    aria-label="Search format records"
                    placeholder="Search format records..."
                    className="w-full rounded-lg border
                               border-slate-700 bg-slate-900
                               py-2.5 pl-10 pr-3 text-sm
                               text-slate-200 outline-none
                               focus:border-cyan-500"
                />

            </div>

            <p className="text-xs text-slate-500">

                Showing {filteredRecords.length} of {records.length} records

            </p>

            {filteredRecords.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(
                        record.id ?? `Format Record ${index + 1}`,
                    )}
                    record={record}
                />

            ))}

            {filteredRecords.length === 0 && (

                <p className="rounded-lg border border-slate-700
                              bg-slate-900 p-6 text-center
                              text-xs text-slate-500">

                    No matching format records.

                </p>

            )}

        </div>
    )
}

// ==================================================
// EDUCATIONAL ENCODING SCRATCHPAD
// ==================================================

function EncodingScratchpad() {

    const [input, setInput] = useState('')

    const [format, setFormat] =
        useState<EncodingFormat>('UTF8')

    const normalized = input.replace(/\s/g, '')

    const utf8Bytes = new TextEncoder().encode(input)

    let valid = true

    let estimatedBytes: number | null = null

    let validationMessage = ''

    switch (format) {

        case 'UTF8':

            estimatedBytes = utf8Bytes.length

            break

        case 'HEX':

            valid = /^[0-9a-fA-F]*$/.test(normalized)

            if (!valid) {

                validationMessage =
                    'Hexadecimal accepts characters 0–9 and A–F.'

            } else if (normalized.length % 2 !== 0) {

                valid = false

                validationMessage =
                    'A complete hexadecimal byte requires two digits.'

            } else {

                estimatedBytes = normalized.length / 2
            }

            break

        case 'BINARY':

            valid = /^[01]*$/.test(normalized)

            if (!valid) {

                validationMessage =
                    'Binary accepts digits 0 and 1 only.'

            } else if (normalized.length % 8 !== 0) {

                valid = false

                validationMessage =
                    'A complete byte requires eight binary digits.'

            } else {

                estimatedBytes = normalized.length / 8
            }

            break

        case 'BASE64':

            valid =
                /^(?:[A-Za-z0-9+/]{4})*(?:[A-Za-z0-9+/]{2}==|[A-Za-z0-9+/]{3}=)?$/
                    .test(normalized)

            if (!valid) {

                validationMessage =
                    'The input does not match padded standard Base64 syntax.'

            } else {

                const padding = normalized.endsWith('==')
                    ? 2
                    : normalized.endsWith('=')
                        ? 1
                        : 0

                estimatedBytes =
                    normalized.length / 4 * 3 - padding
            }

            break
    }

    const characterCount = Array.from(input).length

    const groupedInput =
        format === 'HEX'
            ? normalized.toUpperCase().match(/.{1,2}/g) ?? []
            : format === 'BINARY'
                ? normalized.match(/.{1,8}/g) ?? []
                : format === 'BASE64'
                    ? normalized.match(/.{1,4}/g) ?? []
                    : []

    function resetScratchpad() {

        setInput('')
        setFormat('UTF8')
    }

    return (
        <section className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

            <div className="flex flex-wrap items-center
                            justify-between gap-3">

                <h4 className="flex items-center gap-2
                               text-sm font-semibold text-cyan-400">

                    <ArrowLeftRight size={18} />

                    Encoding Investigation Scratchpad

                </h4>

                <button
                    type="button"
                    onClick={resetScratchpad}
                    className="inline-flex items-center gap-2
                               rounded-md border border-slate-700
                               px-3 py-2 text-xs text-slate-300
                               hover:bg-slate-800"
                >

                    <RotateCcw size={14} />

                    Reset

                </button>

            </div>

            <label
                htmlFor="osivault-encoding-format"
                className="mt-4 block text-xs text-slate-400"
            >

                Representation Format

            </label>

            <select
                id="osivault-encoding-format"
                value={format}
                onChange={event =>
                    setFormat(event.target.value as EncodingFormat)
                }
                className="mt-2 w-full rounded-lg border
                           border-slate-700 bg-slate-950
                           p-3 text-sm text-slate-200
                           outline-none focus:border-cyan-500"
            >

                {encodingFormats.map(option => (

                    <option
                        key={option.value}
                        value={option.value}
                    >

                        {option.label}

                    </option>

                ))}

            </select>

            <label
                htmlFor="osivault-encoding-input"
                className="mt-4 block text-xs text-slate-400"
            >

                Investigation Input

            </label>

            <textarea
                id="osivault-encoding-input"
                value={input}
                onChange={event =>
                    setInput(event.target.value)
                }
                rows={5}
                maxLength={16384}
                spellCheck={false}
                placeholder="Enter simulated data for inspection..."
                className="mt-2 w-full resize-y rounded-lg
                           border border-slate-700 bg-slate-950
                           p-3 font-mono text-sm text-cyan-300
                           outline-none focus:border-cyan-500"
            />

            <div className="mt-3 grid grid-cols-2 gap-2
                            sm:grid-cols-3">

                {[
                    {
                        label: 'Characters',
                        value: characterCount,
                    },
                    {
                        label: 'Input UTF-8 Bytes',
                        value: utf8Bytes.length,
                    },
                    {
                        label: 'Represented Bytes',
                        value: estimatedBytes ?? '—',
                    },
                ].map(item => (

                    <div
                        key={item.label}
                        className="rounded-md border
                                   border-slate-800 bg-slate-950 p-3"
                    >

                        <p className="text-xs text-slate-500">

                            {item.label}

                        </p>

                        <p className="mt-1 text-lg text-cyan-300">

                            {item.value}

                        </p>

                    </div>

                ))}

            </div>

            {input.length > 0 && (

                <div className={`mt-3 rounded-lg border p-3
                                ${valid
                    ? 'border-slate-700 bg-slate-950'
                    : 'border-amber-700/50 bg-amber-950/20'}`}>

                    <p className={`text-xs font-semibold
                                   ${valid
                        ? 'text-slate-300'
                        : 'text-amber-400'}`}>

                        {valid
                            ? 'Representation syntax accepted'
                            : 'Invalid or incomplete representation'}

                    </p>

                    {!valid && (

                        <p className="mt-2 text-xs leading-relaxed text-amber-300">

                            {validationMessage}

                        </p>

                    )}

                </div>

            )}

            {valid && groupedInput.length > 0 && (

                <div className="mt-4 rounded-lg border
                                border-slate-800 bg-slate-950 p-3">

                    <p className="flex items-center gap-2
                                  text-xs font-semibold text-slate-400">

                        <Binary size={14} />

                        Representation Groups

                    </p>

                    <div className="mt-3 flex max-h-48
                                    flex-wrap gap-2 overflow-y-auto">

                        {groupedInput.map((group, index) => (

                            <span
                                key={index}
                                className="rounded border
                                           border-slate-700 bg-slate-900
                                           px-2 py-1 font-mono
                                           text-xs text-cyan-300"
                            >

                                {group}

                            </span>

                        ))}

                    </div>

                </div>

            )}

            <p className="mt-4 text-xs leading-relaxed text-slate-500">

                This scratchpad inspects representation syntax
                and data size. It does not validate mission answers
                or automatically reconstruct the supplied records.

            </p>

        </section>
    )
}

// ==================================================
// ENCODING CONVERTER WORKSPACE
// ==================================================

function EncodingConverter({
                               records,
                           }: {
    records: readonly OSIVaultToolRecord[]
}) {

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <Binary size={18} />

                Encoded Data Investigation

            </h4>

            {records.map((record, index) => (

                <RecordDetails
                    key={`${String(record.id)}-${index}`}
                    title={formatValue(
                        record.id ?? `Encoded Record ${index + 1}`,
                    )}
                    record={record}
                />

            ))}

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No encoded records available.

                </p>

            )}

            <EncodingScratchpad />

        </div>
    )
}

// ==================================================
// DATA INTEGRITY CHECKER
// ==================================================

function DataIntegrityChecker({
                                  records,
                              }: {
    records: readonly OSIVaultToolRecord[]
}) {

    const [selectedIndex, setSelectedIndex] =
        useState<number | null>(null)

    const selectedRecord =
        selectedIndex === null
            ? undefined
            : records[selectedIndex]

    return (
        <div className="space-y-4">

            <h4 className="flex items-center gap-2
                           text-sm font-semibold text-cyan-400">

                <ShieldCheck size={18} />

                Recovered Data Integrity Records

            </h4>

            <div className="rounded-lg border
                            border-slate-700 bg-slate-900 p-4">

                <p className="text-xs leading-relaxed text-slate-400">

                    Inspect the format and integrity information
                    associated with each simulated data block.

                    Compare these observations with the
                    supplied reference metadata.

                </p>

            </div>

            <div className="overflow-x-auto rounded-lg
                            border border-slate-700">

                <table className="w-full text-left text-xs">

                    <thead className="bg-slate-800 text-slate-400">

                    <tr>
                        <th className="p-3">Block ID</th>
                        <th className="p-3">Format</th>
                        <th className="p-3">Integrity Label</th>
                        <th className="p-3">Details</th>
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

                                {formatValue(
                                    record.format ??
                                    record.contentFormat,
                                )}

                            </td>

                            <td className="p-3 font-mono text-slate-300">

                                {formatValue(
                                    record.observedLabel ??
                                    record.integrityLabel,
                                )}

                            </td>

                            <td className="p-3">

                                <button
                                    type="button"
                                    aria-pressed={
                                        selectedIndex === index
                                    }
                                    onClick={() =>
                                        setSelectedIndex(index)
                                    }
                                    className="rounded-md border
                                                   border-slate-700
                                                   px-3 py-1.5
                                                   text-xs text-cyan-300
                                                   hover:bg-slate-800"
                                >

                                    Inspect

                                </button>

                            </td>

                        </tr>

                    ))}

                    </tbody>

                </table>

            </div>

            {records.length === 0 && (

                <p className="text-center text-xs text-slate-500">

                    No integrity records available.

                </p>

            )}

            {selectedRecord && (

                <RecordDetails
                    title="Selected Data Block"
                    record={selectedRecord}
                />

            )}

            <div className="rounded-lg border border-cyan-900
                            bg-cyan-950/20 p-3">

                <p className="text-xs leading-relaxed text-slate-400">

                    Integrity labels belong to the fictional
                    OSIVault dataset. They are not necessarily
                    cryptographic hashes.

                    Mission verification is performed by
                    the backend validation engine.

                </p>

            </div>

        </div>
    )
}

// ==================================================
// PRESENTATION RECOVERY TOOL
// ==================================================

function PresentationRecoveryTool({
                                      context,
                                  }: PresentationRecoveryToolProps) {

    const tool = resolveOSIVaultTool(
        context.layerNumber,
        context.toolId,
    )

    if (!tool || tool.layer !== 6) {
        return null
    }

    return (
        <OSIVaultToolShell
            tool={tool}
            disabled={context.disabled}
        >

            <div className="space-y-4">

                <div className="flex items-start gap-3
                                rounded-lg border border-cyan-900
                                bg-cyan-950/30 p-3">

                    <Info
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

                {context.toolId === 'format-inspector' && (

                    <FormatInspector
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'encoding-converter' && (

                    <EncodingConverter
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {context.toolId === 'integrity-checker' && (

                    <DataIntegrityChecker
                        key={context.missionId}
                        records={context.records}
                    />

                )}

                {Object.keys(context.metadata).length > 0 && (

                    <RecordDetails
                        title="Reference Metadata"
                        record={context.metadata}
                    />

                )}

            </div>

        </OSIVaultToolShell>
    )
}

export default PresentationRecoveryTool
