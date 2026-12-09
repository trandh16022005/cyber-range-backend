import {
    useState,
} from 'react'

import {
    Trophy,
    ShieldCheck,
    CheckCircle2,
    LockKeyhole,
    Clock,
    Target,
    Layers,
    KeyRound,
    Lightbulb,
    FileText,
    Download,
    Copy,
    Save,
    RotateCcw,
    AlertCircle,
    Fingerprint,
    Flag,
    Database,
    ChevronDown,
} from 'lucide-react'

import type {
    OSIVaultSessionResponse,
    OSIVaultFinalArtifactCollection,
    OSIVaultFinalFlagSubmissionResult,
} from '../../osivault.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface OSIVaultFinalDebriefProps {
    session: OSIVaultSessionResponse

    finalArtifacts: OSIVaultFinalArtifactCollection | null

    result: OSIVaultFinalFlagSubmissionResult | null

    userScope: string

    busy: boolean
}

// ==================================================
// WRITE-UP MODEL
// ==================================================

interface OSIVaultWriteUp {
    executiveSummary: string
    investigationMethodology: string
    layerFindings: string
    crossLayerCorrelation: string
    messageRecovery: string
    integrityVerification: string
    lessonsLearned: string
    conclusion: string
}

type WriteUpField = keyof OSIVaultWriteUp

type FeedbackStatus =
    | 'IDLE'
    | 'SAVED'
    | 'COPIED'
    | 'EXPORTED'
    | 'CLEARED'
    | 'FAILED'

const MAX_SECTION_LENGTH = 20000

const writeUpSections: {
    field: WriteUpField
    title: string
    description: string
    placeholder: string
}[] = [
    {
        field: 'executiveSummary',
        title: 'Executive Summary',
        description:
            'Summarize Operation Last Signal and its outcome.',
        placeholder:
            'Provide a concise overview of the recovery operation...',
    },
    {
        field: 'investigationMethodology',
        title: 'Investigation Methodology',
        description:
            'Describe your approach to analyzing the simulated evidence.',
        placeholder:
            'Explain your investigation workflow and reasoning...',
    },
    {
        field: 'layerFindings',
        title: 'OSI Layer Findings',
        description:
            'Document the important findings from all seven OSI layers.',
        placeholder:
            'Physical Layer:\n\nData Link Layer:\n\nNetwork Layer:\n\nTransport Layer:\n\nSession Layer:\n\nPresentation Layer:\n\nApplication Layer:',
    },
    {
        field: 'crossLayerCorrelation',
        title: 'Cross-Layer Correlation',
        description:
            'Explain how evidence from one layer supported the next layer.',
        placeholder:
            'Describe the relationships between recovered artifacts...',
    },
    {
        field: 'messageRecovery',
        title: 'Message Recovery',
        description:
            'Explain how the fictional transmission was reconstructed.',
        placeholder:
            'Describe the message reconstruction process...',
    },
    {
        field: 'integrityVerification',
        title: 'Integrity Verification',
        description:
            'Explain the role of checksums, artifact integrity and recovery records.',
        placeholder:
            'Describe how the recovered information was verified...',
    },
    {
        field: 'lessonsLearned',
        title: 'Lessons Learned',
        description:
            'Reflect on difficulties, incorrect submissions and improvements.',
        placeholder:
            'What did you learn from this simulation?',
    },
    {
        field: 'conclusion',
        title: 'Conclusion',
        description:
            'Summarize the final outcome and your understanding of the OSI model.',
        placeholder:
            'Provide your final assessment of the operation...',
    },
]

// ==================================================
// WRITE-UP HELPERS
// ==================================================

function createEmptyWriteUp(): OSIVaultWriteUp {

    return {
        executiveSummary: '',
        investigationMethodology: '',
        layerFindings: '',
        crossLayerCorrelation: '',
        messageRecovery: '',
        integrityVerification: '',
        lessonsLearned: '',
        conclusion: '',
    }
}

function createStorageKey(
    userScope: string,
    attemptId: number,
): string {

    return [
        'cyber-range',
        'osivault',
        'write-up',
        'v1',
        encodeURIComponent(userScope),
        String(attemptId),
    ].join(':')
}

function readSavedWriteUp(
    storageKey: string,
): OSIVaultWriteUp {

    const empty = createEmptyWriteUp()

    try {

        const raw = localStorage.getItem(storageKey)

        if (!raw) {
            return empty
        }

        const parsed: unknown = JSON.parse(raw)

        if (
            typeof parsed !== 'object' ||
            parsed === null ||
            Array.isArray(parsed)
        ) {
            return empty
        }

        const record =
            parsed as Record<string, unknown>

        for (const section of writeUpSections) {

            const value = record[section.field]

            if (typeof value === 'string') {

                empty[section.field] =
                    value.slice(0, MAX_SECTION_LENGTH)
            }
        }

        return empty

    } catch {

        return empty
    }
}

// ==================================================
// FORMATTING HELPERS
// ==================================================

function formatScore(value: number): string {

    return value.toLocaleString('en-US', {
        maximumFractionDigits: 2,
    })
}

function formatDate(value: string | null): string {

    if (!value) {
        return '—'
    }

    const date = new Date(value)

    if (Number.isNaN(date.getTime())) {
        return '—'
    }

    return date.toLocaleString()
}

function formatDuration(
    startedAt: string | null,
    completedAt: string | null,
): string {

    if (!startedAt || !completedAt) {
        return '—'
    }

    const start = new Date(startedAt).getTime()
    const end = new Date(completedAt).getTime()

    if (
        !Number.isFinite(start) ||
        !Number.isFinite(end) ||
        end < start
    ) {
        return '—'
    }

    const seconds = Math.floor(
        (end - start) / 1000,
    )

    const hours = Math.floor(seconds / 3600)

    const minutes = Math.floor(
        seconds % 3600 / 60,
    )

    const remainingSeconds = seconds % 60

    return [
        hours,
        minutes,
        remainingSeconds,
    ]
        .map(value =>
            String(value).padStart(2, '0'),
        )
        .join(':')
}

function percentage(
    value: number,
    maximum: number,
): number {

    if (
        !Number.isFinite(value) ||
        !Number.isFinite(maximum) ||
        maximum <= 0
    ) {
        return 0
    }

    return Math.min(
        100,
        Math.max(0, value / maximum * 100),
    )
}

function escapeMarkdownCell(
    value: string | number,
): string {

    return String(value)
        .replace(/\\/g, '\\\\')
        .replace(/\|/g, '\\|')
        .replace(/\r?\n/g, ' ')
}

// ==================================================
// REUSABLE PERFORMANCE BAR
// ==================================================

interface PerformanceBarProps {
    label: string
    score: number
    maximum: number
    variant: 'CYAN' | 'VIOLET' | 'EMERALD'
}

function PerformanceBar({
                            label,
                            score,
                            maximum,
                            variant,
                        }: PerformanceBarProps) {

    const styles = {
        CYAN: 'bg-cyan-500',
        VIOLET: 'bg-violet-500',
        EMERALD: 'bg-emerald-500',
    }

    return (
        <div className="space-y-2">

            <div className="flex flex-wrap items-center justify-between gap-2 text-sm">

                <span className="text-slate-300">
                    {label}
                </span>

                <span className="font-semibold text-slate-100">

                    {formatScore(score)}
                    {' / '}
                    {formatScore(maximum)}

                </span>

            </div>

            <div
                role="progressbar"
                aria-label={label}
                aria-valuemin={0}
                aria-valuemax={100}
                aria-valuenow={percentage(score, maximum)}
                className="h-2 overflow-hidden rounded-full bg-slate-800"
            >

                <div
                    className={`h-full rounded-full transition-all ${styles[variant]}`}
                    style={{
                        width: `${percentage(score, maximum)}%`,
                    }}
                />

            </div>

        </div>
    )
}

// ==================================================
// COMPLETED DEBRIEF WORKSPACE
// ==================================================

interface CompletedDebriefProps
    extends OSIVaultFinalDebriefProps {

    storageKey: string
}

function CompletedDebrief({
                              session,
                              finalArtifacts,
                              result,
                              busy,
                              storageKey,
                          }: CompletedDebriefProps) {

    // ==============================================
    // WRITE-UP STATE
    // ==============================================

    const [writeUp, setWriteUp] =
        useState<OSIVaultWriteUp>(
            () => readSavedWriteUp(storageKey),
        )

    const [feedback, setFeedback] =
        useState<FeedbackStatus>('IDLE')

    const [dirty, setDirty] =
        useState(false)

    const [confirmClear, setConfirmClear] =
        useState(false)

    const vault = session.finalVault

    // ==============================================
    // AUTHORITATIVE RESULT
    // ==============================================

    const currentResult =
        result?.attemptId === session.attemptId &&
        result.revision === session.revision &&
        result.correct &&
        result.completed
            ? result
            : null

    // ==============================================
    // PERFORMANCE STATISTICS
    // ==============================================

    const orderedLayers = [...session.layers].sort(
        (first, second) =>
            first.layerNumber - second.layerNumber,
    )

    const orderedMissions = [...session.missions].sort(
        (first, second) =>
            first.layerNumber - second.layerNumber ||
            first.sequence - second.sequence,
    )

    const orderedPhases = [...vault.phases].sort(
        (first, second) =>
            first.sequence - second.sequence,
    )

    const missionAttempts =
        orderedMissions.reduce(
            (sum, mission) => sum + mission.attempts,
            0,
        )

    const missionHints =
        orderedMissions.reduce(
            (sum, mission) => sum + mission.hintsUsed,
            0,
        )

    const missionHintPenalty =
        orderedMissions.reduce(
            (sum, mission) => sum + mission.hintPenalty,
            0,
        )

    const totalAttempts =
        currentResult?.totalAttempts ??
        missionAttempts + vault.attempts

    const totalHints =
        currentResult?.totalHintsUsed ??
        missionHints + vault.hintsUsed

    const totalHintPenalty =
        currentResult?.totalHintPenalty ??
        missionHintPenalty + vault.hintPenalty

    const incorrectSubmissions = Math.max(
        0,
        totalAttempts -
        session.completedMissions -
        vault.completedPhases,
    )

    const missionScore =
        currentResult?.missionScore ??
        orderedLayers.reduce(
            (sum, layer) => sum + layer.awardedScore,
            0,
        )

    const missionMaxScore =
        currentResult?.missionMaxScore ??
        orderedLayers.reduce(
            (sum, layer) => sum + layer.maxScore,
            0,
        )

    const finalScore =
        currentResult?.finalScore ??
        vault.awardedScore

    const finalMaxScore =
        currentResult?.finalMaxScore ??
        vault.maxScore

    const scorePercentage = percentage(
        session.totalScore,
        session.maxScore,
    )

    const duration = formatDuration(
        session.startedAt,
        session.completedAt,
    )

    const artifactCollection =
        finalArtifacts?.attemptId === session.attemptId &&
        finalArtifacts.revision === session.revision
            ? finalArtifacts
            : null

    // ==============================================
    // WRITE-UP STATISTICS
    // ==============================================

    const completedSections =
        writeUpSections.filter(
            section =>
                writeUp[section.field].trim().length > 0,
        ).length

    const wordCount =
        Object.values(writeUp)
            .join(' ')
            .trim()
            .split(/\s+/)
            .filter(Boolean)
            .length

    // ==============================================
    // WRITE-UP ACTIONS
    // ==============================================

    function updateSection(
        field: WriteUpField,
        value: string,
    ) {

        if (busy) {
            return
        }

        setWriteUp(previous => ({
            ...previous,
            [field]: value.slice(0, MAX_SECTION_LENGTH),
        }))

        setDirty(true)
        setFeedback('IDLE')
        setConfirmClear(false)
    }

    function saveWriteUp() {

        if (busy) {
            return
        }

        try {

            localStorage.setItem(
                storageKey,
                JSON.stringify(writeUp),
            )

            setDirty(false)
            setFeedback('SAVED')

        } catch {

            setFeedback('FAILED')
        }
    }

    function clearWriteUp() {

        if (busy) {
            return
        }

        if (!confirmClear) {

            setConfirmClear(true)

            return
        }

        try {

            localStorage.removeItem(storageKey)

            setWriteUp(createEmptyWriteUp())
            setDirty(false)
            setFeedback('CLEARED')
            setConfirmClear(false)

        } catch {

            setFeedback('FAILED')
            setConfirmClear(false)
        }
    }

    // ==============================================
    // MARKDOWN REPORT GENERATION
    // ==============================================

    function buildReport(): string {

        const lines: string[] = [
            '# OSIVault — The Last Signal',
            '',
            '## Operation Last Signal — Final Debrief',
            '',
            '**Organization:** AETHER Research Corporation',
            '**Station:** NEXUS-07',
            '**Classification:** Educational Simulation',
            `**Attempt ID:** ${session.attemptId}`,
            '**Status:** COMPLETED',
            '',
            '## Operation Timeline',
            '',
            `- Started: ${formatDate(session.startedAt)}`,
            `- Completed: ${formatDate(session.completedAt)}`,
            `- Elapsed duration: ${duration}`,
            '',
            '## Performance Summary',
            '',
            `- Total score: ${formatScore(session.totalScore)} / ${formatScore(session.maxScore)}`,
            `- Score percentage: ${scorePercentage.toFixed(2)}%`,
            `- Mission score: ${formatScore(missionScore)} / ${formatScore(missionMaxScore)}`,
            `- Final Vault score: ${formatScore(finalScore)} / ${formatScore(finalMaxScore)}`,
            `- Completed missions: ${session.completedMissions}/${session.totalMissions}`,
            `- Recovered layer keys: ${session.recoveredLayerKeys}/${session.totalLayers}`,
            `- Completed final phases: ${vault.completedPhases}/${vault.totalPhases}`,
            `- Total mission and phase submissions: ${totalAttempts}`,
            `- Incorrect mission and phase submissions: ${incorrectSubmissions}`,
            `- Hints used: ${totalHints}`,
            `- Hint penalty: ${formatScore(totalHintPenalty)}`,
            '',
            '> Submission statistics exclude final flag submissions.',
            '> Duration includes time between sessions.',
            '',
            '## OSI Layer Performance',
            '',
            '| Layer | Missions | Score | Key recovered |',
            '|---|---:|---:|---|',
        ]

        for (const layer of orderedLayers) {

            lines.push(
                `| L${layer.layerNumber} — ${escapeMarkdownCell(layer.layerName)} | ${layer.completedMissions}/${layer.totalMissions} | ${formatScore(layer.awardedScore)}/${formatScore(layer.maxScore)} | ${layer.keyRecovered ? 'Yes' : 'No'} |`,
            )
        }

        lines.push(
            '',
            '## Mission Breakdown',
            '',
            '| Mission | Layer | Attempts | Hints | Penalty | Score |',
            '|---|---:|---:|---:|---:|---:|',
        )

        for (const mission of orderedMissions) {

            lines.push(
                `| ${escapeMarkdownCell(mission.title)} | ${mission.layerNumber} | ${mission.attempts} | ${mission.hintsUsed} | ${formatScore(mission.hintPenalty)} | ${formatScore(mission.awardedScore)}/${formatScore(mission.maxScore)} |`,
            )
        }

        lines.push(
            '',
            '## Final Vault Performance',
            '',
            '| Phase | Attempts | Hints | Penalty | Score |',
            '|---|---:|---:|---:|---:|',
        )

        for (const phase of orderedPhases) {

            lines.push(
                `| ${escapeMarkdownCell(phase.title)} | ${phase.attempts} | ${phase.hintsUsed} | ${formatScore(phase.hintPenalty)} | ${formatScore(phase.awardedScore)}/${formatScore(phase.maxScore)} |`,
            )
        }

        lines.push(
            '',
            '## Recovery Verification',
            '',
            `- Artifact chain verified: ${vault.integrityVerified ? 'Yes' : 'No'}`,
            `- Original message reconstructed: ${vault.messageReconstructed ? 'Yes' : 'No'}`,
            `- Recovery vault authorized: ${vault.vaultAuthorized ? 'Yes' : 'No'}`,
            `- Final flag verified: ${vault.finalFlagVerified ? 'Yes' : 'No'}`,
            `- Final artifacts recovered: ${vault.recoveredArtifacts}/${vault.totalArtifacts}`,
            '',
            '## Final Artifact Inventory',
            '',
        )

        if (artifactCollection) {

            for (const artifact of artifactCollection.artifacts) {

                lines.push(
                    `- ${artifact.artifactType}: ${artifact.verified ? 'Verified' : 'Unverified'}`,
                )
            }

        } else {

            lines.push(
                'Detailed artifact inventory unavailable.',
            )
        }

        lines.push(
            '',
            '## Student Write-up',
            '',
        )

        for (const section of writeUpSections) {

            lines.push(
                `### ${section.title}`,
                '',
                writeUp[section.field].trim() ||
                '_Not provided._',
                '',
            )
        }

        lines.push(
            '---',
            '',
            'Generated by OSIVault — Cyber Range Practice Labs.',
            '',
            'This report describes a fictional educational simulation.',
            'Student-authored write-up content is not automatically graded.',
        )

        return lines.join('\n')
    }

    // ==============================================
    // COPY REPORT
    // ==============================================

    async function copyReport() {

        if (busy) {
            return
        }

        try {

            await navigator.clipboard.writeText(
                buildReport(),
            )

            setFeedback('COPIED')

        } catch {

            setFeedback('FAILED')
        }
    }

    // ==============================================
    // EXPORT MARKDOWN REPORT
    // ==============================================

    function exportReport() {

        if (busy) {
            return
        }

        let url: string | null = null
        let anchor: HTMLAnchorElement | null = null

        try {

            const blob = new Blob(
                [buildReport()],
                {
                    type: 'text/markdown;charset=utf-8',
                },
            )

            url = URL.createObjectURL(blob)

            anchor = document.createElement('a')

            anchor.href = url

            anchor.download =
                `osivault-debrief-attempt-${session.attemptId}.md`

            document.body.appendChild(anchor)

            anchor.click()

            setFeedback('EXPORTED')

        } catch {

            setFeedback('FAILED')

        } finally {

            anchor?.remove()

            if (url) {

                const objectUrl = url

                window.setTimeout(
                    () => URL.revokeObjectURL(objectUrl),
                    1000,
                )
            }
        }
    }

    // ==============================================
    // METRICS
    // ==============================================

    const metrics = [
        {
            label: 'Completed Missions',
            value: `${session.completedMissions}/${session.totalMissions}`,
            icon: Target,
        },
        {
            label: 'Recovered Layer Keys',
            value: `${session.recoveredLayerKeys}/${session.totalLayers}`,
            icon: KeyRound,
        },
        {
            label: 'Final Phases',
            value: `${vault.completedPhases}/${vault.totalPhases}`,
            icon: ShieldCheck,
        },
        {
            label: 'Total Submissions',
            value: totalAttempts,
            icon: Fingerprint,
        },
        {
            label: 'Incorrect Submissions',
            value: incorrectSubmissions,
            icon: AlertCircle,
        },
        {
            label: 'Hints Used',
            value: totalHints,
            icon: Lightbulb,
        },
        {
            label: 'Hint Penalty',
            value: formatScore(totalHintPenalty),
            icon: Target,
        },
        {
            label: 'Elapsed Duration',
            value: duration,
            icon: Clock,
        },
    ]

    const feedbackMessages: Record<
        FeedbackStatus,
        string
    > = {
        IDLE: '',
        SAVED: 'Write-up draft saved in this browser.',
        COPIED: 'Report copied to clipboard.',
        EXPORTED: 'Report export requested.',
        CLEARED: 'Write-up draft cleared.',
        FAILED:
            'The operation could not be completed. Check browser permissions or storage availability.',
    }

    // ==============================================
    // RENDER
    // ==============================================

    return (
        <section className="space-y-6 rounded-2xl border border-slate-700 bg-slate-950 p-5 text-slate-100">

            {/* COMPLETION HERO */}

            <header className="space-y-4 rounded-2xl border border-emerald-500/30 bg-emerald-950/20 p-8 text-center">

                <div className="flex justify-center">

                    <Trophy className="h-16 w-16 text-amber-400" />

                </div>

                <p className="text-xs font-semibold uppercase tracking-widest text-emerald-400">
                    AETHER Research Corporation
                </p>

                <h2 className="text-3xl font-bold text-emerald-300">
                    OPERATION COMPLETED
                </h2>

                <h3 className="text-xl font-semibold">
                    OSIVault — The Last Signal
                </h3>

                <p className="text-sm text-slate-400">
                    Beyond the Seven Layers
                </p>

                <div className="flex flex-wrap justify-center gap-3 text-xs">

                    <span className="rounded-md bg-emerald-500/10 px-3 py-2 text-emerald-300">
                        NEXUS-07
                    </span>

                    <span className="rounded-md bg-slate-800 px-3 py-2 text-slate-300">
                        Attempt #{session.attemptId}
                    </span>

                    <span className="rounded-md bg-slate-800 px-3 py-2 text-slate-300">
                        Educational Simulation
                    </span>

                </div>

            </header>

            {/* TOTAL SCORE */}

            <article className="space-y-5 rounded-xl border border-slate-800 bg-slate-900 p-6">

                <div className="text-center">

                    <p className="text-xs font-semibold uppercase tracking-widest text-slate-400">
                        Final Performance Score
                    </p>

                    <p className="mt-3 text-5xl font-bold text-emerald-300">

                        {formatScore(session.totalScore)}

                        <span className="text-xl font-normal text-slate-500">
                            {' / '}
                            {formatScore(session.maxScore)}
                        </span>

                    </p>

                    <p className="mt-2 text-sm text-slate-400">
                        {scorePercentage.toFixed(2)}% of maximum score
                    </p>

                </div>

                <PerformanceBar
                    label="Total Challenge Score"
                    score={session.totalScore}
                    maximum={session.maxScore}
                    variant="EMERALD"
                />

                <div className="grid gap-3 sm:grid-cols-2">

                    <div className="rounded-lg border border-slate-800 bg-slate-950 p-4">

                        <PerformanceBar
                            label="OSI Mission Score"
                            score={missionScore}
                            maximum={missionMaxScore}
                            variant="CYAN"
                        />

                    </div>

                    <div className="rounded-lg border border-slate-800 bg-slate-950 p-4">

                        <PerformanceBar
                            label="Final Vault Score"
                            score={finalScore}
                            maximum={finalMaxScore}
                            variant="VIOLET"
                        />

                    </div>

                </div>

            </article>

            {/* METRICS */}

            <div className="grid grid-cols-2 gap-3 xl:grid-cols-4">

                {metrics.map(metric => {

                    const MetricIcon = metric.icon

                    return (

                        <article
                            key={metric.label}
                            className="space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4"
                        >

                            <MetricIcon className="h-5 w-5 text-cyan-400" />

                            <p className="text-xs text-slate-400">
                                {metric.label}
                            </p>

                            <p className="break-all text-2xl font-bold text-slate-100">
                                {metric.value}
                            </p>

                        </article>

                    )
                })}

            </div>

            <p className="text-xs leading-relaxed text-slate-500">
                Submission statistics include OSI missions and final
                phases, but exclude final flag submissions. Elapsed
                duration includes time between sessions.
            </p>

            {/* TIMELINE */}

            <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-2">

                    <Clock className="h-5 w-5 text-cyan-400" />

                    <h3 className="font-semibold">
                        Operation Timeline
                    </h3>

                </div>

                <div className="grid gap-4 md:grid-cols-3">

                    {[
                        {
                            label: 'Started At',
                            value: formatDate(session.startedAt),
                        },
                        {
                            label: 'Completed At',
                            value: formatDate(session.completedAt),
                        },
                        {
                            label: 'Elapsed Duration',
                            value: duration,
                        },
                    ].map(item => (

                        <div
                            key={item.label}
                            className="rounded-lg bg-slate-950 p-3"
                        >

                            <p className="text-xs text-slate-500">
                                {item.label}
                            </p>

                            <p className="mt-2 text-sm font-medium">
                                {item.value}
                            </p>

                        </div>

                    ))}

                </div>

            </article>

            {/* OSI LAYER PERFORMANCE */}

            <article className="space-y-5 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-2">

                    <Layers className="h-5 w-5 text-cyan-400" />

                    <h3 className="font-semibold">
                        OSI Layer Performance
                    </h3>

                </div>

                {orderedLayers.map(layer => (

                    <div
                        key={layer.layerNumber}
                        className="space-y-3 rounded-lg border border-slate-800 bg-slate-950 p-4"
                    >

                        <PerformanceBar
                            label={`L${layer.layerNumber} — ${layer.layerName}`}
                            score={layer.awardedScore}
                            maximum={layer.maxScore}
                            variant="CYAN"
                        />

                        <div className="flex flex-wrap justify-between gap-2 text-xs text-slate-500">

                            <span>
                                {layer.completedMissions}/{layer.totalMissions}
                                {' missions completed'}
                            </span>

                            <span className={
                                layer.keyRecovered
                                    ? 'text-emerald-400'
                                    : 'text-slate-500'
                            }>

                                {layer.keyRecovered
                                    ? 'Layer key recovered'
                                    : 'Layer key unavailable'}

                            </span>

                        </div>

                    </div>

                ))}

            </article>

            {/* MISSION BREAKDOWN */}

            <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-2">

                    <Target className="h-5 w-5 text-cyan-400" />

                    <h3 className="font-semibold">
                        Detailed Mission Breakdown
                    </h3>

                </div>

                {orderedLayers.map(layer => {

                    const missions = orderedMissions.filter(
                        mission =>
                            mission.layerNumber === layer.layerNumber,
                    )

                    return (

                        <details
                            key={layer.layerNumber}
                            className="rounded-xl border border-slate-800 bg-slate-950"
                        >

                            <summary className="flex cursor-pointer items-center gap-3 p-4">

                                <CheckCircle2 className="h-5 w-5 text-emerald-400" />

                                <div className="flex-1">

                                    <p className="font-semibold">
                                        L{layer.layerNumber} — {layer.layerName}
                                    </p>

                                    <p className="mt-1 text-xs text-slate-500">
                                        {layer.chapterName}
                                    </p>

                                </div>

                                <span className="text-sm text-cyan-300">

                                    {formatScore(layer.awardedScore)}
                                    {' / '}
                                    {formatScore(layer.maxScore)}

                                </span>

                                <ChevronDown className="h-4 w-4 text-slate-500" />

                            </summary>

                            <div className="space-y-3 border-t border-slate-800 p-4">

                                {missions.map(mission => (

                                    <div
                                        key={mission.missionId}
                                        className="space-y-3 rounded-lg border border-slate-800 bg-slate-900 p-4"
                                    >

                                        <div className="flex flex-wrap items-center justify-between gap-2">

                                            <p className="font-medium">
                                                {mission.title}
                                            </p>

                                            <span className="text-xs text-emerald-400">
                                                {mission.status}
                                            </span>

                                        </div>

                                        <div className="grid grid-cols-2 gap-3 text-sm md:grid-cols-4">

                                            {[
                                                {
                                                    label: 'Attempts',
                                                    value: mission.attempts,
                                                },
                                                {
                                                    label: 'Hints',
                                                    value: mission.hintsUsed,
                                                },
                                                {
                                                    label: 'Penalty',
                                                    value: formatScore(mission.hintPenalty),
                                                },
                                                {
                                                    label: 'Score',
                                                    value: `${formatScore(mission.awardedScore)}/${formatScore(mission.maxScore)}`,
                                                },
                                            ].map(item => (

                                                <div key={item.label}>

                                                    <p className="text-xs text-slate-500">
                                                        {item.label}
                                                    </p>

                                                    <p className="mt-1">
                                                        {item.value}
                                                    </p>

                                                </div>

                                            ))}

                                        </div>

                                    </div>

                                ))}

                            </div>

                        </details>

                    )
                })}

            </article>

            {/* FINAL VAULT PERFORMANCE */}

            <article className="space-y-5 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-2">

                    <ShieldCheck className="h-5 w-5 text-violet-400" />

                    <h3 className="font-semibold">
                        Final Vault Performance
                    </h3>

                </div>

                {orderedPhases.map(phase => (

                    <div
                        key={phase.phase}
                        className="space-y-4 rounded-lg border border-slate-800 bg-slate-950 p-4"
                    >

                        <p className="text-xs font-semibold uppercase tracking-widest text-violet-400">
                            Phase {phase.sequence}
                        </p>

                        <PerformanceBar
                            label={phase.title}
                            score={phase.awardedScore}
                            maximum={phase.maxScore}
                            variant="VIOLET"
                        />

                        <div className="grid grid-cols-3 gap-3 text-sm">

                            <div>

                                <p className="text-xs text-slate-500">
                                    Attempts
                                </p>

                                <p>{phase.attempts}</p>

                            </div>

                            <div>

                                <p className="text-xs text-slate-500">
                                    Hints
                                </p>

                                <p>{phase.hintsUsed}</p>

                            </div>

                            <div>

                                <p className="text-xs text-slate-500">
                                    Penalty
                                </p>

                                <p>
                                    {formatScore(phase.hintPenalty)}
                                </p>

                            </div>

                        </div>

                        <div className="flex items-center gap-2 text-xs text-emerald-400">

                            <CheckCircle2 className="h-4 w-4" />

                            {phase.artifactRecovered
                                ? 'Verified artifact recovered'
                                : 'Phase completed'}

                        </div>

                    </div>

                ))}

            </article>

            {/* FINAL VERIFICATION */}

            <article className="space-y-4 rounded-xl border border-emerald-500/20 bg-emerald-950/10 p-5">

                <div className="flex items-center gap-2">

                    <Flag className="h-5 w-5 text-emerald-400" />

                    <h3 className="font-semibold">
                        Recovery Verification
                    </h3>

                </div>

                {[
                    {
                        label: 'Cross-Layer Integrity',
                        verified: vault.integrityVerified,
                    },
                    {
                        label: 'Original Message Reconstruction',
                        verified: vault.messageReconstructed,
                    },
                    {
                        label: 'Recovery Vault Authorization',
                        verified: vault.vaultAuthorized,
                    },
                    {
                        label: 'Final Flag Verification',
                        verified: vault.finalFlagVerified,
                    },
                ].map(item => (

                    <div
                        key={item.label}
                        className="flex items-center justify-between gap-3 rounded-lg bg-slate-950 p-3"
                    >

                        <span className="text-sm">
                            {item.label}
                        </span>

                        {item.verified ? (

                            <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />

                        ) : (

                            <AlertCircle className="h-5 w-5 shrink-0 text-amber-400" />

                        )}

                    </div>

                ))}

            </article>

            {/* ARTIFACT INVENTORY */}

            <article className="space-y-4 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-2">

                    <Database className="h-5 w-5 text-violet-400" />

                    <h3 className="font-semibold">
                        Final Artifact Inventory
                    </h3>

                </div>

                <p className="text-sm text-slate-400">

                    Recovered artifacts:
                    {' '}
                    {vault.recoveredArtifacts}/{vault.totalArtifacts}

                </p>

                {artifactCollection ? (

                    artifactCollection.artifacts.map(artifact => (

                        <div
                            key={artifact.artifactId}
                            className="space-y-2 rounded-lg border border-slate-800 bg-slate-950 p-4"
                        >

                            <div className="flex items-center justify-between gap-3">

                                <p className="break-all text-sm font-semibold text-violet-300">
                                    {artifact.artifactType}
                                </p>

                                {artifact.verified && (

                                    <CheckCircle2 className="h-5 w-5 shrink-0 text-emerald-400" />

                                )}

                            </div>

                            <p className="text-xs text-slate-500">
                                {artifact.name}
                            </p>

                            <p className="break-all font-mono text-xs text-slate-400">
                                {artifact.checksum}
                            </p>

                        </div>

                    ))

                ) : (

                    <p className="text-xs text-slate-500">
                        Detailed artifact inventory is not currently available.
                    </p>

                )}

            </article>

            {/* WRITE-UP EDITOR */}

            <article className="space-y-5 rounded-xl border border-slate-800 bg-slate-900 p-5">

                <div className="flex items-center gap-3">

                    <div className="rounded-lg bg-cyan-500/10 p-3">

                        <FileText className="h-6 w-6 text-cyan-400" />

                    </div>

                    <div>

                        <h3 className="text-xl font-bold">
                            Recovery Operation Write-up
                        </h3>

                        <p className="mt-1 text-sm text-slate-400">
                            Document your investigation and learning outcomes.
                        </p>

                    </div>

                </div>

                <div className="grid grid-cols-2 gap-3">

                    <div className="rounded-lg bg-slate-950 p-4">

                        <p className="text-xs text-slate-500">
                            Completed Sections
                        </p>

                        <p className="mt-2 text-xl font-bold text-cyan-300">
                            {completedSections}/{writeUpSections.length}
                        </p>

                    </div>

                    <div className="rounded-lg bg-slate-950 p-4">

                        <p className="text-xs text-slate-500">
                            Word Count
                        </p>

                        <p className="mt-2 text-xl font-bold text-cyan-300">
                            {wordCount}
                        </p>

                    </div>

                </div>

                <div className="rounded-lg border border-cyan-500/20 bg-cyan-500/5 p-4 text-xs leading-relaxed text-slate-400">

                    Write-up drafts are stored locally in this browser.
                    They are not submitted to the server or graded.
                    Do not include passwords, access tokens, final flag
                    values or other private information in your report.

                </div>

                {writeUpSections.map((section, index) => (

                    <div
                        key={section.field}
                        className="space-y-3 rounded-xl border border-slate-800 bg-slate-950 p-4"
                    >

                        <label
                            htmlFor={`osivault-writeup-${section.field}`}
                            className="font-semibold"
                        >

                            {index + 1}. {section.title}

                        </label>

                        <p className="text-xs leading-relaxed text-slate-500">
                            {section.description}
                        </p>

                        <textarea
                            id={`osivault-writeup-${section.field}`}
                            value={writeUp[section.field]}
                            disabled={busy}
                            maxLength={MAX_SECTION_LENGTH}
                            rows={
                                section.field === 'layerFindings'
                                    ? 14
                                    : 6
                            }
                            onChange={event =>
                                updateSection(
                                    section.field,
                                    event.target.value,
                                )
                            }
                            placeholder={section.placeholder}
                            className="w-full resize-y rounded-lg border border-slate-700 bg-slate-900 p-4 text-sm leading-relaxed text-slate-100 outline-none placeholder:text-slate-600 focus:border-cyan-500 disabled:opacity-50"
                        />

                        <p className="text-right text-xs text-slate-500">

                            {writeUp[section.field].length}
                            /{MAX_SECTION_LENGTH}

                        </p>

                    </div>

                ))}

                {/* WRITE-UP ACTIONS */}

                <div className="flex flex-wrap gap-2">

                    <button
                        type="button"
                        disabled={busy}
                        onClick={saveWriteUp}
                        className="flex items-center gap-2 rounded-lg bg-cyan-600 px-4 py-3 text-sm font-semibold text-white hover:bg-cyan-500 disabled:opacity-50"
                    >

                        <Save className="h-4 w-4" />

                        Save Draft

                    </button>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => void copyReport()}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-3 text-sm hover:bg-slate-800 disabled:opacity-50"
                    >

                        <Copy className="h-4 w-4" />

                        Copy Report

                    </button>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={exportReport}
                        className="flex items-center gap-2 rounded-lg bg-emerald-600 px-4 py-3 text-sm font-semibold text-white hover:bg-emerald-500 disabled:opacity-50"
                    >

                        <Download className="h-4 w-4" />

                        Export Markdown

                    </button>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={clearWriteUp}
                        className="flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-3 text-sm text-slate-400 hover:text-red-400 disabled:opacity-50"
                    >

                        <RotateCcw className="h-4 w-4" />

                        {confirmClear
                            ? 'Confirm Clear Draft'
                            : 'Clear Draft'}

                    </button>

                    {confirmClear && (

                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => setConfirmClear(false)}
                            className="rounded-lg border border-slate-700 px-4 py-3 text-sm"
                        >
                            Cancel
                        </button>

                    )}

                </div>

                {dirty && (

                    <p className="text-xs text-amber-300">
                        Unsaved changes. Save your draft before leaving.
                    </p>

                )}

                {feedback !== 'IDLE' && (

                    <div
                        role="status"
                        className={`rounded-lg border p-3 text-sm ${
                            feedback === 'FAILED'
                                ? 'border-amber-500/30 bg-amber-500/10 text-amber-300'
                                : 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300'
                        }`}
                    >

                        {feedbackMessages[feedback]}

                    </div>

                )}

            </article>

            {/* OPERATION CLOSING */}

            <footer className="space-y-3 rounded-2xl border border-slate-800 bg-slate-900 p-6 text-center">

                <div className="flex justify-center">

                    <ShieldCheck className="h-10 w-10 text-emerald-400" />

                </div>

                <h3 className="text-lg font-bold text-emerald-300">
                    Beyond the Seven Layers
                </h3>

                <p className="text-sm leading-relaxed text-slate-400">
                    Seven layers. Twenty-one missions.
                    Three final recovery phases.
                    One completed operation.
                </p>

                <p className="text-xs text-slate-500">
                    OSIVault — Cyber Range Practice Labs
                </p>

            </footer>

        </section>
    )
}

// ==================================================
// PUBLIC COMPONENT
// ==================================================

export default function OSIVaultFinalDebrief(
    props: OSIVaultFinalDebriefProps,
) {

    const {
        session,
        userScope,
    } = props

    const completed =
        session.attemptId !== null &&
        session.completed &&
        session.finalVault.completed &&
        session.finalVault.integrityVerified &&
        session.finalVault.messageReconstructed &&
        session.finalVault.vaultAuthorized &&
        session.finalVault.finalFlagVerified

    if (
        !completed ||
        session.attemptId === null
    ) {

        return (

            <section className="space-y-4 rounded-2xl border border-slate-700 bg-slate-950 p-8 text-center text-slate-100">

                <div className="flex justify-center">

                    <LockKeyhole className="h-12 w-12 text-slate-500" />

                </div>

                <h2 className="text-xl font-bold">
                    Final Debrief Locked
                </h2>

                <p className="text-sm text-slate-400">
                    Complete Operation Last Signal and verify
                    the final simulation flag to unlock the
                    operation debrief.
                </p>

            </section>

        )
    }

    if (!userScope.trim()) {

        return (

            <section className="rounded-xl border border-amber-500/30 bg-slate-950 p-5 text-amber-300">

                <p className="font-semibold">
                    User context unavailable
                </p>

                <p className="mt-2 text-sm">
                    Refresh the authenticated session before
                    accessing the operation write-up.
                </p>

            </section>

        )
    }

    const storageKey = createStorageKey(
        userScope,
        session.attemptId,
    )

    return (

        <CompletedDebrief
            key={storageKey}
            {...props}
            storageKey={storageKey}
        />

    )
}
