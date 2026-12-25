import {
    CheckCircle2,
    CircleDot,
    LockKeyhole,
} from 'lucide-react'

import { MISSION_INFO } from '../tlsvault.types'

import type {
    MissionId,
    MissionProgress,
} from '../tlsvault.types'

interface Props {
    missions: MissionProgress[]
    selected: MissionId | null
    disabled: boolean
    onSelect: (mission: MissionId) => void
}

export function MissionNavigator({
    missions,
    selected,
    disabled,
    onSelect,
}: Props) {
    const ids =
        Object.keys(MISSION_INFO) as MissionId[]

    return (
        <aside className="tls-navigator">
            <div className="tls-eyebrow">
                MISSION CONTROL
            </div>

            {ids.map(id => {
                const info = MISSION_INFO[id]

                const progress = missions.find(
                    mission => mission.mission === id,
                )

                const locked =
                    !progress ||
                    progress.status === 'LOCKED'

                const completed =
                    progress?.status === 'COMPLETED'

                const Icon = completed
                    ? CheckCircle2
                    : locked
                        ? LockKeyhole
                        : CircleDot

                return (
                    <button
                        key={id}
                        type="button"
                        disabled={disabled || locked}
                        aria-pressed={selected === id}
                        className={
                            'tls-mission-card' +
                            (selected === id
                                ? ' is-selected'
                                : '')
                        }
                        onClick={() => onSelect(id)}
                    >
                        <div className="tls-mission-top">
                            <span>
                                MISSION {info.number}
                            </span>
                            <Icon size={16} />
                        </div>

                        <strong>{info.title}</strong>

                        <small>
                            {progress?.awardedScore ?? 0}
                            {' / '}
                            {info.maxScore} points
                        </small>

                        <small>
                            {completed
                                ? 'Completed'
                                : locked
                                    ? 'Locked'
                                    : 'Available'}
                        </small>
                    </button>
                )
            })}
        </aside>
    )
}
