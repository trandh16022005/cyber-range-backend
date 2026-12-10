import {
    useCallback,
    useEffect,
    useRef,
    useState,
} from 'react'

import { runtimeService } from './runtimeService'

import type {
    RuntimeStatusResponse,
} from './runtime.types'

const POLLING_INTERVAL_MS = 15000

export function useRuntimeStatus(enabled: boolean) {

    const [status, setStatus] =
        useState<RuntimeStatusResponse | null>(null)

    const [loading, setLoading] = useState(true)
    const [refreshing, setRefreshing] = useState(false)
    const [requestPending, setRequestPending] = useState(false)
    const [error, setError] = useState<string | null>(null)

    const activeRequest = useRef<AbortController | null>(null)
    const mounted = useRef(false)

    const load = useCallback(async (manual: boolean) => {

        if (!mounted.current || activeRequest.current) {
            return
        }

        const controller = new AbortController()

        activeRequest.current = controller
        setRequestPending(true)

        if (manual) {
            setRefreshing(true)
        }

        try {
            const result = manual
                ? await runtimeService.refresh(controller.signal)
                : await runtimeService.getStatus(controller.signal)

            if (mounted.current && !controller.signal.aborted) {
                setStatus(result)
                setError(null)
            }

        } catch {
            if (mounted.current && !controller.signal.aborted) {
                setError(
                    manual
                        ? 'Unable to refresh the training environment.'
                        : 'Unable to retrieve runtime status.',
                )
            }

        } finally {

            if (activeRequest.current === controller) {
                activeRequest.current = null

                if (mounted.current) {
                    setLoading(false)
                    setRefreshing(false)
                    setRequestPending(false)
                }
            }
        }
    }, [])

    useEffect(() => {

        if (!enabled) {
            return
        }

        mounted.current = true

        void load(false)

        const timer = window.setInterval(() => {
            void load(false)
        }, POLLING_INTERVAL_MS)

        return () => {
            mounted.current = false

            window.clearInterval(timer)

            activeRequest.current?.abort()
            activeRequest.current = null
        }

    }, [enabled, load])

    const refresh = useCallback(async () => {

        if (!enabled || !status?.manualRefreshAvailable) {
            return
        }

        await load(true)

    }, [enabled, status, load])

    return {
        status,
        loading,
        refreshing,
        requestPending,
        error,
        refresh,
    }
}