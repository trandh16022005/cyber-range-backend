import { useCallback, useEffect, useState } from 'react'

import { getSshSession } from '../sshInteractiveService'

import type { SshSession } from '../sshInteractive.types'

interface SessionState {
    session: SshSession | null
    loading: boolean
    error: string | null
    synchronizedAt: number | null
}

export function useSshInteractiveSession(
    sessionId: string,
    pollingInterval = 5000,
) {
    const [state, setState] = useState<SessionState>({
        session: null,
        loading: true,
        error: null,
        synchronizedAt: null,
    })

    const [refreshVersion, setRefreshVersion] = useState(0)

    const refresh = useCallback(() => {
        setRefreshVersion(value => value + 1)
    }, [])

    useEffect(() => {
        let disposed = false

        const controller = new AbortController()

        let timer: ReturnType<typeof setTimeout> | undefined

        setState({
            session: null,
            loading: true,
            error: null,
            synchronizedAt: null,
        })

        async function synchronize() {
            if (disposed) return

            if (!sessionId.trim()) {
                setState({
                    session: null,
                    loading: false,
                    error: 'Invalid session identifier.',
                    synchronizedAt: null,
                })
                return
            }

            try {
                const session = await getSshSession(
                    sessionId,
                    controller.signal,
                )

                if (disposed) return

                setState({
                    session,
                    loading: false,
                    error: null,
                    synchronizedAt: performance.now(),
                })

                const terminal =
                    session.status === 'FINISHED' ||
                    session.status === 'CANCELLED'

                if (!terminal) {
                    timer = setTimeout(
                        synchronize,
                        Math.max(1000, pollingInterval),
                    )
                }
            } catch {
                if (disposed || controller.signal.aborted) {
                    return
                }

                setState(previous => ({
                    ...previous,
                    loading: false,
                    error: 'Unable to synchronize the session.',
                }))
            }
        }

        void synchronize()

        return () => {
            disposed = true
            controller.abort()

            if (timer !== undefined) {
                clearTimeout(timer)
            }
        }
    }, [sessionId, pollingInterval, refreshVersion])

    return {
        ...state,
        refresh,
    }
}
