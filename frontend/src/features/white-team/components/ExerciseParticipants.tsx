import { useEffect, useState } from 'react'
import { RefreshCw, Users } from 'lucide-react'
import { Link } from 'react-router'

import {
    getExerciseParticipants,
} from '../../exercises/exerciseService'

import type {
    ExerciseParticipant,
} from '../../exercises/exercise.types'

import {
    getWhiteTeamError,
} from '../useWhiteTeamSession'

interface Props {
    exerciseId: number
}

const sides = [
    {
        role: 'RED',
        title: 'RED TEAM',
        style: 'border-red-800 bg-red-950/40 text-red-200',
    },
    {
        role: 'BLUE',
        title: 'BLUE TEAM',
        style: 'border-blue-800 bg-blue-950/40 text-blue-200',
    },
    {
        role: 'WHITE',
        title: 'WHITE TEAM',
        style: 'border-slate-600 bg-slate-900 text-slate-200',
    },
] as const

export default function ExerciseParticipants({
    exerciseId,
}: Props) {
    const [participants, setParticipants] =
        useState<ExerciseParticipant[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [version, setVersion] = useState(0)

    useEffect(() => {
        let active = true

        setLoading(true)
        setError(null)

        async function load() {
            try {
                const response =
                    await getExerciseParticipants(exerciseId)

                if (active) {
                    setParticipants(response)
                }
            } catch (cause) {
                if (active) {
                    setError(getWhiteTeamError(cause))
                }
            } finally {
                if (active) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => {
            active = false
        }
    }, [exerciseId, version])

    return (
        <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-2 text-sm">
                    <Users className="h-4 w-4" />

                    {loading
                        ? 'Loading participants...'
                        : `${participants.length} participants`}
                </div>

                <div className="flex items-center gap-3">
                    <Link
                        to={`/exercises/${exerciseId}`}
                        className="text-sm text-cyan-300 hover:underline"
                    >
                        Manage exercise
                    </Link>

                    <button
                        type="button"
                        disabled={loading}
                        className="rounded-lg border border-slate-600 p-2 disabled:opacity-40"
                        onClick={() => setVersion(value => value + 1)}
                        aria-label="Refresh participants"
                    >
                        <RefreshCw className="h-4 w-4" />
                    </button>
                </div>
            </div>

            {error && (
                <p role="alert" className="text-sm text-red-300">
                    {error}
                </p>
            )}

            {!loading && !error && (
                <div className="grid gap-3 xl:grid-cols-3">
                    {sides.map(side => {
                        const members = participants.filter(
                            participant => participant.role === side.role,
                        )

                        return (
                            <section
                                key={side.role}
                                className={`rounded-xl border p-4 ${side.style}`}
                            >
                                <div className="mb-3 flex justify-between gap-2">
                                    <h3 className="text-sm font-semibold">
                                        {side.title}
                                    </h3>

                                    <span className="text-sm">
                                        {members.length}
                                    </span>
                                </div>

                                {members.length === 0 && (
                                    <p className="text-xs opacity-70">
                                        No participants assigned
                                    </p>
                                )}

                                <div className="space-y-2">
                                    {members.map(member => (
                                        <div
                                            key={member.userId}
                                            className="rounded-lg bg-slate-950/40 p-3"
                                        >
                                            <p className="text-sm font-medium">
                                                {member.username}
                                            </p>

                                            <p className="text-xs opacity-70">
                                                User #{member.userId}
                                            </p>

                                            <p className="text-xs opacity-70">
                                                {member.teamId == null
                                                    ? 'Independent observer'
                                                    : `Team #${member.teamId}`}
                                            </p>
                                        </div>
                                    ))}
                                </div>
                            </section>
                        )
                    })}
                </div>
            )}
        </div>
    )
}