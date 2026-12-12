import { useEffect, useState } from 'react'
import { isAxiosError } from 'axios'
import { blueTeamService } from './blueTeamService'

import type {
    Match,
    MatchClock,
    CompetitionScore,
    MatchResult,
} from '../white-team/whiteTeam.types'

import type { TeamObjective } from './blueTeam.types'

interface Session {
    match: Match
    clock: MatchClock
    score: CompetitionScore | null
    objectives: TeamObjective[]
    result: MatchResult | null
    refreshedAt: number
}

export function useBlueTeamSession(matchId: number | null) {
    const [data, setData] = useState<Session | null>(null)
    const [error, setError] = useState<string | null>(null)

    useEffect(() => {
        setData(null)
        setError(null)

        if (matchId === null) return

        const controller = new AbortController()
        let timer: ReturnType<typeof setTimeout>

        async function refresh() {
            if (matchId === null) return

            try {
                const match = await blueTeamService.getMatch(
                    matchId, controller.signal,
                )

                if (match.accessRole !== 'BLUE' || match.archived) {
                    throw new Error('BLUE Team access unavailable.')
                }

                const clock = await blueTeamService.getClock(
                    matchId, controller.signal,
                )

                let score: CompetitionScore | null = null
                let objectives: TeamObjective[] = []
                let result: MatchResult | null = null

                if (match.startedAt !== null) {
                    [score, objectives] = await Promise.all([
                        blueTeamService.getScore(
                            matchId, controller.signal,
                        ),
                        blueTeamService.getObjectives(
                            matchId, controller.signal,
                        ),
                    ])

                    if (['FINISHED', 'REVIEWED'].includes(match.status)) {
                        result = await blueTeamService.getResult(
                            matchId, controller.signal,
                        )
                    }
                }

                if (controller.signal.aborted) return

                if (match.revision !== clock.revision) {
                    throw new Error('Match state changed. Refreshing...')
                }

                setData({
                    match,
                    clock,
                    score,
                    objectives,
                    result,
                    refreshedAt: Date.now(),
                })
                setError(null)
            } catch (cause) {
                if (controller.signal.aborted) return

                if (isAxiosError(cause) &&
                    [401, 403, 404].includes(cause.response?.status ?? 0)) {
                    setData(null)
                }

                setError(
                    cause instanceof Error
                        ? cause.message
                        : 'Unable to refresh match.',
                )
            } finally {
                if (!controller.signal.aborted) {
                    timer = setTimeout(() => void refresh(), 3000)
                }
            }
        }

        void refresh()

        return () => {
            controller.abort()
            clearTimeout(timer)
        }
    }, [matchId])

    return {
        data: data?.match.id === matchId ? data : null,
        error,
    }
}