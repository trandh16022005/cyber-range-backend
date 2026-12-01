import { useRef, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    AlertCircle,
    RefreshCw,
} from 'lucide-react'

import { practiceService } from '../../../../services/practiceService'

import RootQuestHeader from './RootQuestHeader'
import MissionBriefing from './MissionBriefing'
import SessionInformation from './SessionInformation'
import VirtualTerminal from './VirtualTerminal'
import ExecutionPanel from './ExecutionPanel'
import ChallengeHints from './ChallengeHints'
import FlagSubmission from './FlagSubmission'
import ChallengeWriteup from './ChallengeWriteup'

import type {
    PracticeLabDetail,
} from '../../practice.types'

import type {
    RootQuestResponse,
    RootQuestSessionResponse,
    RootQuestSessionRequest,
    FlagSubmissionResponse,
} from '../rootquest.types'

// ==================================================
// WORKSPACE PROPS
// ==================================================

interface RootQuestWorkspaceProps {
    lab: PracticeLabDetail
    challenge: RootQuestResponse
    initialSession: RootQuestSessionResponse
    onBack: () => void
}

// ==================================================
// REQUEST TYPES
// ==================================================

type RequestType =
    | 'START'
    | 'EXECUTE'
    | 'TERMINAL'
    | 'HINT'
    | 'SUBMIT'
    | 'RESET'
    | 'REFRESH'

// ==================================================
// ERROR HANDLING
// ==================================================

function getErrorMessage(error: unknown): string {

    if (isAxiosError(error)) {

        const status = error.response?.status

        if (status === 401) {
            return 'Phiên đăng nhập đã hết hạn.'
        }

        if (status === 403) {
            return 'Bạn không có quyền thực hiện thao tác này.'
        }

        if (!error.response) {
            return 'Không thể kết nối đến Backend.'
        }

        const message = error.response.data?.message

        if (
            typeof message === 'string' &&
            message.trim()
        ) {
            return message
        }
    }

    if (error instanceof Error && error.message.trim()) {
        return error.message
    }

    return 'Không thể thực hiện thao tác. Vui lòng thử lại.'
}

// ==================================================
// ROOTQUEST WORKSPACE
// ==================================================

function RootQuestWorkspace({
                                lab,
                                challenge,
                                initialSession,
                                onBack,
                            }: RootQuestWorkspaceProps) {

    // ==================================================
    // SESSION STATE
    // ==================================================

    const [session, setSession] =
        useState<RootQuestSessionResponse>(initialSession)

    const sessionRef = useRef(initialSession)

    // ==================================================
    // REQUEST STATE
    // ==================================================

    const requestLock = useRef(false)

    const [activeRequest, setActiveRequest] =
        useState<RequestType | null>(null)

    const [requiresRefresh, setRequiresRefresh] =
        useState(false)

    // ==================================================
    // ERROR STATE
    // ==================================================

    const [executionError, setExecutionError] =
        useState<string | null>(null)

    const [terminalError, setTerminalError] =
        useState<string | null>(null)

    const [hintError, setHintError] =
        useState<string | null>(null)

    const [submissionError, setSubmissionError] =
        useState<string | null>(null)

    const [workspaceError, setWorkspaceError] =
        useState<string | null>(null)

    // ==================================================
    // HINT STATE
    // ==================================================

    const [loadingHintNumber, setLoadingHintNumber] =
        useState<number | null>(null)

    // ==================================================
    // FLAG SUBMISSION STATE
    // ==================================================

    const [flagInput, setFlagInput] =
        useState('')

    const [submissionResult, setSubmissionResult] =
        useState<FlagSubmissionResponse | null>(null)

    // ==================================================
    // DERIVED STATE
    // ==================================================

    const isBusy = activeRequest !== null

    const isCompleted =
        session.stage === 'COMPLETED'

    const hasAttempt =
        session.attemptId !== null

    const interactionDisabled =
        isBusy || requiresRefresh

    // ==================================================
    // SESSION SYNCHRONIZATION
    // ==================================================

    function updateSession(
        nextSession: RootQuestSessionResponse
    ): void {

        if (
            sessionRef.current.attemptId !==
            nextSession.attemptId
        ) {
            setFlagInput('')
            setSubmissionResult(null)
        }

        sessionRef.current = nextSession
        setSession(nextSession)
    }

    function getSessionRequest(): RootQuestSessionRequest {

        const currentSession = sessionRef.current

        if (currentSession.attemptId === null) {
            throw new Error(
                'Phiên thực hành chưa được khởi tạo.'
            )
        }

        return {
            attemptId: currentSession.attemptId,
            revision: currentSession.revision,
        }
    }

    async function synchronizeSession(): Promise<void> {

        const latestSession =
            await practiceService.getRootQuestSession()

        updateSession(latestSession)

        setRequiresRefresh(false)
    }

    // ==================================================
    // CLEAR ERRORS
    // ==================================================

    function clearErrors(): void {

        setExecutionError(null)
        setTerminalError(null)
        setHintError(null)
        setSubmissionError(null)
        setWorkspaceError(null)
    }

    // ==================================================
    // SHARED REQUEST HANDLER
    // ==================================================

    async function runRequest(
        requestType: RequestType,
        operation: () => Promise<void>,
        onError: (message: string) => void
    ): Promise<void> {

        if (requestLock.current) {
            return
        }

        if (
            requiresRefresh &&
            requestType !== 'REFRESH'
        ) {
            return
        }

        requestLock.current = true

        setActiveRequest(requestType)

        clearErrors()

        try {

            await operation()

        } catch (error) {

            onError(getErrorMessage(error))

            const needsSynchronization =
                isAxiosError(error) &&
                (
                    error.response?.status === 409 ||
                    !error.response ||
                    (error.response.status >= 500)
                )

            if (needsSynchronization) {

                try {

                    await synchronizeSession()

                    setWorkspaceError(
                        'Phiên thực hành đã được đồng bộ lại. ' +
                        'Vui lòng kiểm tra trạng thái hiện tại.'
                    )

                } catch {

                    setRequiresRefresh(true)

                    setWorkspaceError(
                        'Không thể đồng bộ phiên thực hành. ' +
                        'Hãy tải lại session trước khi tiếp tục.'
                    )
                }
            }

        } finally {

            requestLock.current = false

            setActiveRequest(null)
            setLoadingHintNumber(null)
        }
    }

    // ==================================================
    // START SESSION
    // ==================================================

    function handleStart(): void {

        if (
            sessionRef.current.stage !== 'NOT_STARTED'
        ) {
            return
        }

        void runRequest(
            'START',
            async () => {

                const nextSession =
                    await practiceService.startRootQuest()

                updateSession(nextSession)
            },
            setExecutionError
        )
    }

    // ==================================================
    // EXECUTE SIMULATION ACTION
    // ==================================================

    function handleExecute(
        actionId: string
    ): void {

        const currentSession = sessionRef.current

        if (currentSession.stage !== 'IN_PROGRESS') {
            return
        }

        if (
            !currentSession.availableActions.some(
                action => action.id === actionId
            )
        ) {
            return
        }

        void runRequest(
            'EXECUTE',
            async () => {

                const response =
                    await practiceService.executeRootQuestAction({
                        ...getSessionRequest(),
                        actionId,
                    })

                updateSession(response.session)

                if (!response.successful) {
                    setExecutionError(response.message)
                }
            },
            setExecutionError
        )
    }

    // ==================================================
    // VIRTUAL TERMINAL
    // ==================================================

    function handleTerminalCommand(
        command: string
    ): void {

        const currentSession = sessionRef.current

        if (
            currentSession.stage === 'NOT_STARTED' ||
            currentSession.stage === 'COMPLETED'
        ) {
            return
        }

        if (
            !command.trim() ||
            command.length > 256
        ) {
            return
        }

        void runRequest(
            'TERMINAL',
            async () => {

                const response =
                    await practiceService.executeRootQuestTerminal({
                        ...getSessionRequest(),
                        command,
                    })

                updateSession(response.session)
            },
            setTerminalError
        )
    }

    // ==================================================
    // REVEAL HINT
    // ==================================================

    function handleRevealHint(
        hintNumber: number
    ): void {

        const currentSession = sessionRef.current

        if (
            currentSession.stage === 'NOT_STARTED' ||
            currentSession.stage === 'COMPLETED'
        ) {
            return
        }

        if (
            !Number.isSafeInteger(hintNumber) ||
            hintNumber < 1 ||
            hintNumber > challenge.totalHints
        ) {
            return
        }

        if (
            currentSession.revealedHints.includes(hintNumber)
        ) {
            return
        }

        void runRequest(
            'HINT',
            async () => {

                setLoadingHintNumber(hintNumber)

                const response =
                    await practiceService.revealRootQuestHint(
                        hintNumber,
                        getSessionRequest()
                    )

                updateSession(response.session)
            },
            setHintError
        )
    }

    // ==================================================
    // FLAG INPUT
    // ==================================================

    function handleFlagInputChange(
        flag: string
    ): void {

        if (
            requestLock.current ||
            sessionRef.current.stage === 'COMPLETED'
        ) {
            return
        }

        setFlagInput(flag)
        setSubmissionError(null)
        setSubmissionResult(null)
    }

    // ==================================================
    // FLAG SUBMISSION
    // ==================================================

    function handleSubmitFlag(): void {

        const currentSession = sessionRef.current

        if (
            currentSession.stage !== 'FLAG_DISCOVERED' ||
            !currentSession.flagSubmissionEnabled
        ) {
            return
        }

        if (
            !flagInput.trim() ||
            flagInput.length > 200
        ) {
            setSubmissionError(
                'Vui lòng nhập flag hợp lệ.'
            )

            return
        }

        void runRequest(
            'SUBMIT',
            async () => {

                setSubmissionResult(null)

                const response =
                    await practiceService.submitRootQuestFlag({
                        ...getSessionRequest(),
                        flag: flagInput,
                    })

                setSubmissionResult(response)

                if (response.correct) {

                    try {

                        await synchronizeSession()

                        setFlagInput('')

                    } catch {

                        setRequiresRefresh(true)

                        setWorkspaceError(
                            'Backend đã chấp nhận flag nhưng ' +
                            'chưa thể tải trạng thái hoàn thành. ' +
                            'Vui lòng đồng bộ lại session.'
                        )
                    }
                }
            },
            setSubmissionError
        )
    }

    // ==================================================
    // RESET SESSION
    // ==================================================

    function handleReset(): void {

        if (
            requestLock.current ||
            requiresRefresh ||
            sessionRef.current.attemptId === null
        ) {
            return
        }

        const confirmed = window.confirm(
            'Bạn có muốn bắt đầu lượt thực hành mới không?\n\n' +
            'Tiến trình của lượt hiện tại sẽ được đặt lại. ' +
            'Lịch sử và điểm cao nhất vẫn được lưu.'
        )

        if (!confirmed) {
            return
        }

        void runRequest(
            'RESET',
            async () => {

                const nextSession =
                    await practiceService.resetRootQuest(
                        getSessionRequest()
                    )

                updateSession(nextSession)

                setFlagInput('')
                setSubmissionResult(null)

                clearErrors()
            },
            setWorkspaceError
        )
    }

    // ==================================================
    // REFRESH SESSION
    // ==================================================

    function handleRefreshSession(): void {

        void runRequest(
            'REFRESH',
            async () => {

                await synchronizeSession()
            },
            setWorkspaceError
        )
    }

    // ==================================================
    // WORKSPACE RENDERING
    // ==================================================

    return (
        <div className="min-w-0 space-y-5 rounded-xl
                        border border-slate-800 bg-slate-950
                        p-3 text-slate-100 sm:p-4 lg:p-6">

            {/* HEADER */}

            <RootQuestHeader
                challenge={challenge}
                lab={lab}
                session={session}
                resetDisabled={
                    interactionDisabled || !hasAttempt
                }
                onBack={onBack}
                onReset={handleReset}
            />

            {/* WORKSPACE ERROR */}

            {workspaceError && (
                <section
                    role="alert"
                    className="flex flex-wrap items-center
                               justify-between gap-3 rounded-lg
                               border border-amber-500/30
                               bg-amber-500/10 p-4"
                >
                    <div className="flex min-w-0 items-start gap-3">

                        <AlertCircle
                            size={20}
                            className="shrink-0 text-amber-400"
                        />

                        <p className="break-words text-sm
                                      leading-relaxed text-amber-200">
                            {workspaceError}
                        </p>

                    </div>

                    <button
                        type="button"
                        disabled={isBusy}
                        onClick={handleRefreshSession}
                        className="inline-flex items-center gap-2
                                   rounded-lg border border-slate-600
                                   bg-slate-800 px-4 py-2 text-sm
                                   text-slate-200 hover:bg-slate-700
                                   disabled:cursor-not-allowed
                                   disabled:opacity-50"
                    >
                        <RefreshCw
                            size={16}
                            className={
                                activeRequest === 'REFRESH'
                                    ? 'animate-spin'
                                    : ''
                            }
                        />

                        Đồng bộ session
                    </button>

                </section>
            )}

            {/* MISSION BRIEFING */}

            <MissionBriefing
                challenge={challenge}
            />

            {/* MAIN WORKSPACE */}

            <div className="grid min-w-0 items-start gap-5
                            2xl:grid-cols-[minmax(0,7fr)_minmax(0,3fr)]">

                {/* MAIN COLUMN */}

                <div className="min-w-0 space-y-5">

                    <SessionInformation
                        challenge={challenge}
                        session={session}
                    />

                    <VirtualTerminal
                        key={session.attemptId ?? 'initial'}
                        session={session}
                        disabled={
                            interactionDisabled ||
                            !hasAttempt ||
                            isCompleted
                        }
                        isExecuting={
                            activeRequest === 'TERMINAL'
                        }
                        error={terminalError}
                        onCommand={handleTerminalCommand}
                    />

                    <ExecutionPanel
                        session={session}
                        disabled={
                            interactionDisabled ||
                            isCompleted
                        }
                        isStarting={
                            activeRequest === 'START'
                        }
                        isExecuting={
                            activeRequest === 'EXECUTE'
                        }
                        error={executionError}
                        onStart={handleStart}
                        onExecute={handleExecute}
                    />

                </div>

                {/* SIDEBAR */}

                <aside className="min-w-0 space-y-5">

                    <ChallengeHints
                        totalHints={challenge.totalHints}
                        revealedHints={session.hintContents}
                        loadingHintNumber={loadingHintNumber}
                        revealDisabled={
                            interactionDisabled ||
                            !hasAttempt ||
                            isCompleted
                        }
                        error={hintError}
                        onRevealHint={handleRevealHint}
                    />

                    <FlagSubmission
                        session={session}
                        flagInput={flagInput}
                        isSubmitting={
                            activeRequest === 'SUBMIT'
                        }
                        submissionDisabled={
                            interactionDisabled ||
                            !session.flagSubmissionEnabled ||
                            isCompleted
                        }
                        submissionResult={submissionResult}
                        error={submissionError}
                        onFlagInputChange={handleFlagInputChange}
                        onSubmit={handleSubmitFlag}
                    />

                </aside>

            </div>

            {/* CHALLENGE WRITEUP */}

            <ChallengeWriteup
                session={session}
            />

        </div>
    )
}

export default RootQuestWorkspace