
import {
    ArrowLeft,
    Network,
    RotateCcw,
    GraduationCap,
    Clock,
    Trophy,
    Circle,
    Activity,
    LockOpen,
    CheckCircle2,
} from 'lucide-react'

import type {
    PracticeLabDetail,
} from '../../practice.types'

import type {
    NetWatchResponse,
    ChallengeStatus,
} from '../netwatch.types'

import {
    formatChallengeStatus,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface ChallengeHeaderProps {
    challenge: NetWatchResponse
    lab: PracticeLabDetail
    challengeStatus: ChallengeStatus
    score: number
    maxScore: number
    resetDisabled: boolean

    onBack: () => void
    onReset: () => void
}

// ==================================================
// UI CONFIGURATION
// ==================================================

const panelClassName =
    'min-w-0 rounded-xl border border-slate-700 ' +
    'bg-slate-900 p-5'

const metadataCardClassName =
    'min-w-0 rounded-lg border border-slate-700 ' +
    'bg-slate-950/60 p-4'

const buttonClassName =
    'inline-flex items-center justify-center gap-2 ' +
    'rounded-lg px-3 py-2 text-sm font-medium ' +
    'transition-colors focus-visible:outline-2 ' +
    'focus-visible:outline-sky-400'

// ==================================================
// DISPLAY HELPERS
// ==================================================

function formatMetadataLabel(
    value: string
): string {

    return value
        .toLowerCase()
        .split('_')
        .filter(Boolean)
        .map(word =>
            word.charAt(0).toUpperCase() +
            word.slice(1)
        )
        .join(' ')
}

function getDifficultyStyle(
    difficulty: string
): string {

    switch (difficulty.toUpperCase()) {

        case 'BEGINNER':
            return 'text-emerald-400'

        case 'INTERMEDIATE':
            return 'text-amber-400'

        case 'ADVANCED':
            return 'text-red-400'

        default:
            return 'text-slate-300'
    }
}

function getStatusConfiguration(
    status: ChallengeStatus
) {

    switch (status) {

        case 'NOT_STARTED':
            return {
                icon: Circle,
                textClass: 'text-slate-400',
                backgroundClass:
                    'bg-slate-800',
            }

        case 'IN_PROGRESS':
            return {
                icon: Activity,
                textClass: 'text-sky-400',
                backgroundClass:
                    'bg-sky-500/10',
            }

        case 'FLAG_UNLOCKED':
            return {
                icon: LockOpen,
                textClass: 'text-amber-400',
                backgroundClass:
                    'bg-amber-500/10',
            }

        case 'COMPLETED':
            return {
                icon: CheckCircle2,
                textClass: 'text-emerald-400',
                backgroundClass:
                    'bg-emerald-500/10',
            }
    }
}

function formatScore(
    value: number
): string {

    return value.toLocaleString(
        'en-US',
        {
            minimumFractionDigits: 0,
            maximumFractionDigits: 2,
        }
    )
}

// ==================================================
// CHALLENGE HEADER
// ==================================================

function ChallengeHeader({
                             challenge,
                             lab,
                             challengeStatus,
                             score,
                             maxScore,
                             resetDisabled,
                             onBack,
                             onReset,
                         }: ChallengeHeaderProps) {

    const statusConfiguration =
        getStatusConfiguration(
            challengeStatus
        )

    const StatusIcon =
        statusConfiguration.icon

    const difficultyStyle =
        getDifficultyStyle(
            lab.difficulty
        )

    const isCompleted =
        challengeStatus === 'COMPLETED'

    const scoreStyle = isCompleted
        ? 'text-emerald-400'
        : 'text-slate-100'

    function handleReset() {

        if (resetDisabled) {
            return
        }

        onReset()
    }

    return (
        <header className={panelClassName}>

            {/* ================================== */}
            {/* NAVIGATION                         */}
            {/* ================================== */}

            <div className="flex flex-wrap items-center justify-between gap-3">

                <button
                    type="button"
                    onClick={onBack}
                    className={`${buttonClassName} text-slate-400 hover:bg-slate-800 hover:text-slate-100`}
                >

                    <ArrowLeft
                        size={17}
                        aria-hidden="true"
                        className="shrink-0"
                    />

                    <span>
                        Back to Network Security
                    </span>

                </button>

                <button
                    type="button"
                    onClick={handleReset}
                    disabled={resetDisabled}
                    title={
                        resetDisabled
                            ? 'Please wait until the current request finishes.'
                            : 'Reset the current challenge'
                    }
                    className={`${buttonClassName} border border-slate-700 text-slate-300 hover:border-red-500/40 hover:bg-red-500/10 hover:text-red-400 disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:border-slate-700 disabled:hover:bg-transparent disabled:hover:text-slate-300`}
                >

                    <RotateCcw
                        size={16}
                        aria-hidden="true"
                        className="shrink-0"
                    />

                    <span>
                        Reset Challenge
                    </span>

                </button>

            </div>

            {/* ================================== */}
            {/* CHALLENGE IDENTITY                 */}
            {/* ================================== */}

            <div className="mt-5 flex items-start gap-4">

                <div className="shrink-0 rounded-xl bg-sky-500/10 p-3">

                    <Network
                        size={28}
                        aria-hidden="true"
                        className="text-sky-400"
                    />

                </div>

                <div className="min-w-0 flex-1">

                    <h1 className="break-words text-xl font-bold text-slate-100 sm:text-2xl">

                        {challenge.challengeName}

                    </h1>

                    <div className="mt-2 flex flex-wrap items-center gap-x-2 gap-y-1 text-sm text-slate-400">

                        <span>
                            Network Security
                        </span>

                        <span
                            aria-hidden="true"
                            className="text-slate-600"
                        >
                            ·
                        </span>

                        <span>
                            {formatMetadataLabel(
                                lab.labType
                            )}
                        </span>

                    </div>

                </div>

            </div>

            {/* ================================== */}
            {/* CHALLENGE METADATA                 */}
            {/* ================================== */}

            <dl className="mt-5 grid grid-cols-1 gap-3 border-t border-slate-700 pt-5 sm:grid-cols-2 xl:grid-cols-4">

                {/* Difficulty */}

                <div className={metadataCardClassName}>

                    <dt className="flex items-center gap-2 text-xs font-medium text-slate-400">

                        <GraduationCap
                            size={18}
                            aria-hidden="true"
                            className={`shrink-0 ${difficultyStyle}`}
                        />

                        <span>
                            Difficulty
                        </span>

                    </dt>

                    <dd className={`mt-3 break-words text-lg font-semibold ${difficultyStyle}`}>

                        {formatMetadataLabel(
                            lab.difficulty
                        )}

                    </dd>

                    <p className="mt-1 text-xs text-slate-500">

                        Challenge difficulty

                    </p>

                </div>

                {/* Estimated Duration */}

                <div className={metadataCardClassName}>

                    <dt className="flex items-center gap-2 text-xs font-medium text-slate-400">

                        <Clock
                            size={18}
                            aria-hidden="true"
                            className="shrink-0 text-sky-400"
                        />

                        <span>
                            Estimated Duration
                        </span>

                    </dt>

                    <dd className="mt-3 text-lg font-semibold tabular-nums text-slate-100">

                        {lab.estimatedMinutes}

                        {' '}

                        {lab.estimatedMinutes === 1
                            ? 'minute'
                            : 'minutes'}

                    </dd>

                    <p className="mt-1 text-xs text-slate-500">

                        Recommended practice time

                    </p>

                </div>

                {/* Challenge Score */}

                <div className={metadataCardClassName}>

                    <dt className="flex items-center gap-2 text-xs font-medium text-slate-400">

                        <Trophy
                            size={18}
                            aria-hidden="true"
                            className="shrink-0 text-amber-400"
                        />

                        <span>
                            Challenge Score
                        </span>

                    </dt>

                    <dd
                        aria-live="polite"
                        className={`mt-3 break-words text-lg font-bold tabular-nums ${scoreStyle}`}
                    >

                        {formatScore(score)}

                        <span className="mx-1 text-slate-500">
                            /
                        </span>

                        {formatScore(maxScore)}

                    </dd>

                    <p className="mt-1 text-xs text-slate-500">

                        {isCompleted
                            ? 'Final challenge score'
                            : 'Points earned'}

                    </p>

                </div>

                {/* Challenge Status */}

                <div className={metadataCardClassName}>

                    <dt className="text-xs font-medium text-slate-400">

                        Challenge Status

                    </dt>

                    <dd
                        aria-live="polite"
                        className="mt-3"
                    >

                        <span className={`inline-flex max-w-full items-center gap-2 rounded-md px-2.5 py-1.5 text-sm font-semibold ${statusConfiguration.backgroundClass} ${statusConfiguration.textClass}`}>

                            <StatusIcon
                                size={17}
                                aria-hidden="true"
                                className="shrink-0"
                            />

                            <span className="break-words">

                                {formatChallengeStatus(
                                    challengeStatus
                                )}

                            </span>

                        </span>

                    </dd>

                    <p className="mt-2 text-xs text-slate-500">

                        Current challenge state

                    </p>

                </div>

            </dl>

        </header>
    )
}

export default ChallengeHeader
