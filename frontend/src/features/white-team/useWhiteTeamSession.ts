import {
    useCallback,
    useEffect,
    useState,
} from 'react'

import { isAxiosError } from 'axios'

import { whiteTeamService } from './whiteTeamService'

import type {
    Match,
    MatchClock,
    CompetitionScore,
    CompetitionRule,
    MatchResult,
    MatchHistory,
    ScoreTransaction,
} from './whiteTeam.types'

import type {
    PageResponse,
} from '../exercises/exercise.types'

interface SessionData {
    match: Match
    clock: MatchClock
    score: CompetitionScore | null
    rules: CompetitionRule[]
    ledger: PageResponse<ScoreTransaction> | null
    history: PageResponse<MatchHistory>
    result: MatchResult | null
    warnings: string[]
    refreshedAt: number
}

export function getWhiteTeamError(error: unknown): string {
    if (isAxiosError(error)) {
        return error.response?.data?.message
            ?? error.message
    }

    return error instanceof Error
        ? error.message
        : 'Unexpected request error'
}

export function useWhiteTeamSession(
    matchId: number | null,
    pollingInterval = 3000,
) {
    const [data, setData] = useState<SessionData | null>(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState<string | null>(null)
    const [refreshVersion, setRefreshVersion] = useState(0)

    const refresh = useCallback(() => {
        setRefreshVersion(value => value + 1)
    }, [])

    useEffect(() => {
        if (matchId === null) {
            return
        }

        const controller = new AbortController()
        const signal = controller.signal

        let active = true
        let timer: ReturnType<typeof setTimeout> | undefined

        async function load() {
            if (!active || matchId === null) return

            try {
                setLoading(true)

                const [match, clock, history] =
                    await Promise.all([
                        whiteTeamService.getMatch(matchId, signal),
                        whiteTeamService.getClock(matchId, signal),
                        whiteTeamService.getHistory(
                            matchId, 0, 100, signal,
                        ),
                    ])

                let score: CompetitionScore | null = null
                let rules: CompetitionRule[] = []
                let ledger: PageResponse<ScoreTransaction> | null = null
                let result: MatchResult | null = null

                const warnings: string[] = []

                if (match.startedAt !== null) {
                    const responses = await Promise.allSettled([
                        whiteTeamService.getScore(matchId, signal),
                        whiteTeamService.getRules(matchId, signal),
                        whiteTeamService.getLedger(
                            matchId, 0, 100, signal,
                        ),
                    ] as const)

                    const [scoreResponse, rulesResponse, ledgerResponse] =
                        responses

                    if (scoreResponse.status === 'fulfilled') {
                        score = scoreResponse.value
                    } else {
                        warnings.push(
                            `Score: ${getWhiteTeamError(scoreResponse.reason)}`,
                        )
                    }

                    if (rulesResponse.status === 'fulfilled') {
                        rules = rulesResponse.value
                    } else {
                        warnings.push(
                            `Rules: ${getWhiteTeamError(rulesResponse.reason)}`,
                        )
                    }

                    if (ledgerResponse.status === 'fulfilled') {
                        ledger = ledgerResponse.value
                    } else {
                        warnings.push(
                            `Ledger: ${getWhiteTeamError(ledgerResponse.reason)}`,
                        )
                    }
                }

                if (
                    match.startedAt !== null &&
                    ['FINISHED', 'REVIEWED'].includes(match.status)
                ) {
                    try {
                        result = await whiteTeamService.getResult(
                            matchId, signal,
                        )
                    } catch (cause) {
                        warnings.push(
                            `Result: ${getWhiteTeamError(cause)}`,
                        )
                    }
                }

                if (!active) return

                setData({
                    match,
                    clock,
                    score,
                    rules,
                    ledger,
                    history,
                    result,
                    warnings,
                    refreshedAt: Date.now(),
                })

                setError(null)
            } catch (cause) {
                if (active) {
                    setError(getWhiteTeamError(cause))
                }
            } finally {
                if (active) {
                    setLoading(false)

                    timer = setTimeout(
                        () => void load(),
                        Math.max(1000, pollingInterval),
                    )
                }
            }
        }

        void load()

        return () => {
            active = false
            controller.abort()

            if (timer !== undefined) {
                clearTimeout(timer)
            }
        }
    }, [matchId, pollingInterval, refreshVersion])

    const currentData =
        data?.match.id === matchId ? data : null

    return {
        data: currentData,
        loading: matchId !== null && loading,
        error: matchId !== null ? error : null,
        refresh,
    }
}