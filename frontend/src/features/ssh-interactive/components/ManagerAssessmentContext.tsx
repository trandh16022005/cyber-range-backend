import { createContext, useContext, useRef, useState } from 'react'
import type { ReactNode } from 'react'

import type {
    SshInteractiveResult,
} from '../sshInteractive.types'

export interface ManagerAssessmentState {
    sessionId: string
    sessionRevision: number
    results: readonly SshInteractiveResult[]
    loading: boolean
    error: string | null
    refresh: () => void
}

interface ManagerOperationState {
    busy: boolean
    operationVersion: number
    operationError: string | null
    execute: (action: () => Promise<void>) => Promise<void>
}

const ManagerAssessmentContext =
    createContext<(ManagerAssessmentState & ManagerOperationState) | null>(null)

export function ManagerAssessmentProvider({
    value,
    children,
}: {
    value: ManagerAssessmentState
    children: ReactNode
}) {
    const lock = useRef(false)
    const [busy, setBusy] = useState(false)
    const [operationVersion, setOperationVersion] = useState(0)
    const [operationError, setOperationError] =
        useState<string | null>(null)

    async function execute(action: () => Promise<void>) {
        if (lock.current || value.loading || value.error) {
            return
        }

        lock.current = true
        setBusy(true)
        setOperationError(null)

        try {
            await action()
        } catch {
            setOperationError(
                'Operation could not be confirmed. Refresh and inspect the stored result before retrying.',
            )
        } finally {
            setOperationVersion(previous => previous + 1)
            value.refresh()
            lock.current = false
            setBusy(false)
        }
    }

    return (
        <ManagerAssessmentContext.Provider value={{
            ...value,
            busy,
            operationVersion,
            operationError,
            execute,
        }}>
            {children}
        </ManagerAssessmentContext.Provider>
    )
}

export function useManagerAssessment() {
    const state = useContext(ManagerAssessmentContext)

    if (!state) {
        throw new Error(
            'Manager assessment provider is missing.',
        )
    }

    return state
}

export function validateManagerResults(
    items: SshInteractiveResult[],
    sessionId: string,
): boolean {
    if (!Array.isArray(items)) {
        return false
    }

    const uniqueActors = new Set<number>()
    const uniqueIds = new Set<string>()

    for (const item of items) {
        if (
            !item ||
            item.sessionId !== sessionId ||
            !Number.isSafeInteger(item.actorId) ||
            item.actorId <= 0 ||
            typeof item.id !== 'string' ||
            item.id.length === 0 ||
            uniqueActors.has(item.actorId) ||
            uniqueIds.has(item.id) ||
            !Number.isFinite(item.score) ||
            item.score < 0 ||
            !Number.isSafeInteger(item.revision) ||
            item.revision < 0 ||
            !Number.isSafeInteger(item.rubricVersion) ||
            item.rubricVersion <= 0 ||
            !Number.isFinite(Date.parse(item.evaluatedAt))
        ) {
            return false
        }

        uniqueActors.add(item.actorId)
        uniqueIds.add(item.id)

        if (item.participantRole === 'BLUE') {
            if (
                item.status !== 'PROVISIONAL' ||
                item.maxScore !== 100 ||
                item.score > 100 ||
                item.finalizedAt !== null ||
                item.finalizedBy !== null
            ) {
                return false
            }

            continue
        }

        if (
            item.participantRole !== 'RED' ||
            item.maxScore !== 100 ||
            item.score > 100
        ) {
            return false
        }

        if (item.status === 'FINALIZED') {
            if (
                item.finalizedAt === null ||
                !Number.isFinite(Date.parse(item.finalizedAt)) ||
                Date.parse(item.finalizedAt) <
                    Date.parse(item.evaluatedAt) ||
                item.finalizedBy === null ||
                !Number.isSafeInteger(item.finalizedBy) ||
                item.finalizedBy <= 0
            ) {
                return false
            }
        } else if (
            (
                item.status !== 'READY' &&
                item.status !== 'PENDING_REVIEW'
            ) ||
            item.finalizedAt !== null ||
            item.finalizedBy !== null
        ) {
            return false
        }
    }

    return true
}