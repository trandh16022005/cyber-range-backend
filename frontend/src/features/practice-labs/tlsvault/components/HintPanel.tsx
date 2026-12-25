import {
    Lightbulb,
    LockKeyhole,
    CheckCircle2,
} from 'lucide-react'

import type {
    MissionProgress,
} from '../tlsvault.types'

interface Props {
    mission: MissionProgress
    busy: boolean
    onReveal: (level: number) => void
}

const levels = [
    {
        level: 1,
        title: 'Conceptual Guidance',
        penalty: 1,
    },
    {
        level: 2,
        title: 'Analytical Guidance',
        penalty: 2,
    },
    {
        level: 3,
        title: 'Detailed Guidance',
        penalty: 3,
    },
]

export function HintPanel({
    mission,
    busy,
    onReveal,
}: Props) {
    const hints = mission.revealedHints ?? []

    const completed =
        mission.status === 'COMPLETED'

    const availableScore = Math.max(
        0,
        mission.maxScore - mission.hintPenalty,
    )

    return (
        <section className="tls-crypto-tool tls-hint-panel">
            <div className="tls-tool-heading">
                <Lightbulb size={22} />
                <div>
                    <h3>Investigation Hints</h3>
                    <p>Progressive Assistance System</p>
                </div>
            </div>

            <div className="tls-hint-stats">
                <div className="tls-crypto-value">
                    <small>Hint Penalty</small>
                    <strong className="tls-penalty">
                        -{mission.hintPenalty} pts
                    </strong>
                </div>

                <div className="tls-crypto-value">
                    <small>
                        {completed
                            ? 'Awarded Score'
                            : 'Available Score'}
                    </small>
                    <strong>
                        {completed
                            ? mission.awardedScore
                            : availableScore}
                        {' / '}
                        {mission.maxScore}
                    </strong>
                </div>
            </div>

            <p className="tls-policy-footnote">
                Hints are optional. Revealing a new hint
                reduces the available mission score.
                Previously revealed hints remain available.
            </p>

            {levels.map(item => {
                const revealed = hints.find(
                    hint => hint.level === item.level,
                )

                const unlocked =
                    item.level === 1 ||
                    hints.some(
                        hint =>
                            hint.level === item.level - 1,
                    )

                return (
                    <div
                        className="tls-hint-card"
                        key={item.level}
                    >
                        <div className="tls-hint-heading">
                            <div>
                                <strong>
                                    Level {item.level}
                                    {' - '}
                                    {item.title}
                                </strong>

                                <small>
                                    Cost: {item.penalty}
                                    {' '}
                                    {item.penalty === 1
                                        ? 'point'
                                        : 'points'}
                                </small>
                            </div>

                            {revealed ? (
                                <CheckCircle2
                                    size={20}
                                    className="tls-positive"
                                />
                            ) : (
                                <button
                                    type="button"
                                    className="tls-button"
                                    disabled={
                                        busy ||
                                        completed ||
                                        !unlocked ||
                                        mission.status === 'LOCKED'
                                    }
                                    onClick={() =>
                                        onReveal(item.level)
                                    }
                                >
                                    {!unlocked && (
                                        <LockKeyhole size={14} />
                                    )}

                                    {completed
                                        ? 'Closed'
                                        : unlocked
                                            ? 'Reveal'
                                            : 'Locked'}
                                </button>
                            )}
                        </div>

                        {revealed && (
                            <div className="tls-hint-content">
                                {revealed.text}
                            </div>
                        )}
                    </div>
                )
            })}
        </section>
    )
}
