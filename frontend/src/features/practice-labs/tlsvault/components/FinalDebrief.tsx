import { useState } from 'react'

import {
    Trophy,
    KeyRound,
    Flag,
    CheckCircle2,
    Copy,
    RotateCcw,
} from 'lucide-react'

import { MISSION_INFO } from '../tlsvault.types'
import type { Session } from '../tlsvault.types'

interface Props {
    session: Session
    busy: boolean
    onReset: () => void
}

export function FinalDebrief({
    session,
    busy,
    onReset,
}: Props) {
    const [copyStatus, setCopyStatus] =
        useState('')

    if (!session.completed) {
        return null
    }

    const missions = session.missions ?? []

    const totalPenalty = missions.reduce(
        (sum, mission) => sum + mission.hintPenalty,
        0,
    )

    const totalAttempts = missions.reduce(
        (sum, mission) => sum + mission.attempts,
        0,
    )

    const recoveredKeys = missions.filter(
        mission => Boolean(mission.missionKey),
    )

    async function copyFlag() {
        if (!session.finalFlag) return

        try {
            if (!navigator.clipboard?.writeText) {
                throw new Error(
                    'Clipboard API unavailable.',
                )
            }

            await navigator.clipboard.writeText(
                session.finalFlag,
            )

            setCopyStatus('Flag copied.')
        } catch {
            setCopyStatus(
                'Automatic copy unavailable. Select and copy the flag manually.',
            )
        }
    }

    return (
        <section className="tls-debrief">
            <div className="tls-debrief-hero">
                <div className="tls-trophy-icon">
                    <Trophy size={40} />
                </div>

                <div className="tls-eyebrow">
                    INVESTIGATION COMPLETED
                </div>

                <h2>Trust Successfully Restored</h2>

                <p>
                    You have completed the NovaTrust Financial
                    educational cryptography investigation.
                </p>
            </div>

            <div className="tls-stats">
                <div className="tls-stat">
                    <Trophy size={20} />
                    <span>Final Score</span>
                    <strong>
                        {session.totalScore}
                        {' / '}
                        {session.maxScore}
                    </strong>
                </div>

                <div className="tls-stat">
                    <CheckCircle2 size={20} />
                    <span>Missions Completed</span>
                    <strong>
                        {session.completedMissions}
                        {' / '}
                        {session.totalMissions}
                    </strong>
                </div>

                <div className="tls-stat">
                    <KeyRound size={20} />
                    <span>Recovered Keys</span>
                    <strong>
                        {recoveredKeys.length} / 3
                    </strong>
                </div>
            </div>

            <section className="tls-crypto-tool">
                <div className="tls-tool-heading">
                    <Trophy size={22} />
                    <div>
                        <h3>Mission Performance</h3>
                        <p>Server-verified assessment results</p>
                    </div>
                </div>

                {missions.map(mission => {
                    const info =
                        MISSION_INFO[mission.mission]

                    const percentage = Math.min(
                        100,
                        Math.max(
                            0,
                            mission.awardedScore /
                                (mission.maxScore || 1) *
                                100,
                        ),
                    )

                    return (
                        <div
                            className="tls-debrief-mission"
                            key={mission.mission}
                        >
                            <div className="tls-debrief-row">
                                <div>
                                    <strong>{info.title}</strong>

                                    <small>
                                        Attempts: {mission.attempts}
                                        {' | '}
                                        Hint penalty: {mission.hintPenalty}
                                    </small>
                                </div>

                                <strong>
                                    {mission.awardedScore}
                                    {' / '}
                                    {mission.maxScore}
                                </strong>
                            </div>

                            <div
                                className="tls-progress tls-completion-progress"
                                role="progressbar"
                                aria-label={info.title}
                                aria-valuemin={0}
                                aria-valuemax={100}
                                aria-valuenow={percentage}
                            >
                                <div
                                    style={{
                                        width: `${percentage}%`,
                                    }}
                                />
                            </div>
                        </div>
                    )
                })}

                <div className="tls-divider" />

                <div className="tls-debrief-row">
                    <span>Total submissions</span>
                    <strong>{totalAttempts}</strong>
                </div>

                <div className="tls-debrief-row">
                    <span>Total hint deductions</span>
                    <strong className="tls-penalty">
                        -{totalPenalty} pts
                    </strong>
                </div>
            </section>

            <section className="tls-crypto-tool">
                <div className="tls-tool-heading">
                    <KeyRound size={22} />
                    <div>
                        <h3>Recovered Mission Keys</h3>
                        <p>Backend-issued completion rewards</p>
                    </div>
                </div>

                {recoveredKeys.map(mission => (
                    <div
                        className="tls-debrief-key"
                        key={mission.mission}
                    >
                        <KeyRound size={18} />
                        <code>{mission.missionKey}</code>
                        <CheckCircle2 size={18} />
                    </div>
                ))}
            </section>

            {session.finalFlag && (
                <section className="tls-final-flag">
                    <div className="tls-tool-heading">
                        <Flag size={24} />
                        <div>
                            <h3>Final Flag</h3>
                            <p>All mission objectives completed</p>
                        </div>
                    </div>

                    <code>{session.finalFlag}</code>

                    <button
                        type="button"
                        className="tls-button"
                        onClick={() => void copyFlag()}
                    >
                        <Copy size={16} />
                        Copy Final Flag
                    </button>

                    {copyStatus && (
                        <small role="status">
                            {copyStatus}
                        </small>
                    )}
                </section>
            )}

            <section className="tls-crypto-tool">
                <h3>Learning Outcomes</h3>

                <div className="tls-outcomes">
                    {[
                        'Identify insecure communication records.',
                        'Apply educational RSA mathematics.',
                        'Understand authenticated AES encryption.',
                        'Verify message integrity with SHA-256.',
                        'Evaluate certificate trust and communication policies.',
                    ].map(outcome => (
                        <div key={outcome}>
                            <CheckCircle2 size={17} />
                            <span>{outcome}</span>
                        </div>
                    ))}
                </div>
            </section>

            <button
                type="button"
                className="tls-button tls-primary"
                disabled={busy}
                onClick={onReset}
            >
                <RotateCcw size={17} />
                Start a New Investigation
            </button>
        </section>
    )
}
