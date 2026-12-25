import {
    ShieldCheck,
    Trophy,
    KeyRound,
    ListChecks,
} from 'lucide-react'

import type { Session } from '../tlsvault.types'

interface Props {
    session: Session | null
}

export function TLSVaultHeader({ session }: Props) {
    const score = session?.totalScore ?? 0
    const maximum = session?.maxScore ?? 100

    const percent = Math.min(
        100,
        Math.max(0, score / (maximum || 100) * 100),
    )

    return (
        <header className="tls-header">
            <div className="tls-brand">
                <div className="tls-brand-icon">
                    <ShieldCheck size={30} />
                </div>

                <div>
                    <div className="tls-eyebrow">
                        CRYPTOGRAPHY PRACTICE LAB
                    </div>
                    <h1>TLSVault</h1>
                    <p>The Broken Handshake</p>
                </div>
            </div>

            <div className="tls-incident">
                <span>NovaTrust Financial</span>
                <span className="tls-simulation">
                    Educational Simulation
                </span>
            </div>

            <div className="tls-stats">
                <div className="tls-stat">
                    <Trophy size={20} />
                    <span>Total Score</span>
                    <strong>{score} / {maximum}</strong>
                </div>

                <div className="tls-stat">
                    <ListChecks size={20} />
                    <span>Missions Completed</span>
                    <strong>
                        {session?.completedMissions ?? 0} / 3
                    </strong>
                </div>

                <div className="tls-stat">
                    <KeyRound size={20} />
                    <span>Mission Keys</span>
                    <strong>
                        {session?.recoveredMissionKeys ?? 0} / 3
                    </strong>
                </div>
            </div>

            <div
                className="tls-progress"
                role="progressbar"
                aria-label="Total score"
                aria-valuemin={0}
                aria-valuemax={100}
                aria-valuenow={percent}
            >
                <div style={{ width: `${percent}%` }} />
            </div>
        </header>
    )
}
