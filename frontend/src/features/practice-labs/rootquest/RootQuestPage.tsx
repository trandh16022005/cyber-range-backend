import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { isAxiosError } from 'axios'

import {
    ArrowLeft,
    Loader2,
    AlertCircle,
    RefreshCw,
} from 'lucide-react'

import { practiceService } from '../../../services/practiceService'

import RootQuestWorkspace from './components/RootQuestWorkspace'

import type {
    PracticeLabDetail,
} from '../practice.types'

import type {
    RootQuestResponse,
    RootQuestSessionResponse,
} from './rootquest.types'

// ==================================================
// CONFIGURATION
// ==================================================

const ROOTQUEST_LAB_SLUG =
    'linux-privilege-escalation-rootquest'

const LINUX_SECURITY_CATALOG_PATH =
    '/practice-labs/categories/linux-security'

interface RootQuestPageData {
    lab: PracticeLabDetail
    challenge: RootQuestResponse
    session: RootQuestSessionResponse
}

// ==================================================
// ERROR HANDLING
// ==================================================

function getLoadErrorMessage(error: unknown): string {

    if (isAxiosError(error)) {

        const status = error.response?.status

        if (status === 401) {
            return 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'
        }

        if (status === 403) {
            return 'Bạn không có quyền truy cập RootQuest.'
        }

        if (status === 404) {
            return 'Không tìm thấy bài thực hành RootQuest.'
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

    if (
        error instanceof Error &&
        error.message.trim()
    ) {
        return error.message
    }

    return 'Không thể tải RootQuest. Vui lòng thử lại.'
}

// ==================================================
// RESPONSE VALIDATION
// ==================================================

function validateLab(lab: PracticeLabDetail): void {

    if (
        !lab ||
        lab.slug !== ROOTQUEST_LAB_SLUG ||
        lab.categorySlug !== 'linux-security' ||
        lab.workspaceType !== 'LINUX_PRIVILEGE_ESCALATION' ||
        lab.workspaceVersion !== 1 ||
        lab.status !== 'PUBLISHED' ||
        lab.labType !== 'SIMULATION' ||
        !Number.isFinite(lab.maxScore) ||
        lab.maxScore <= 0 ||
        !Number.isFinite(lab.estimatedMinutes) ||
        lab.estimatedMinutes <= 0
    ) {
        throw new Error(
            'Cấu hình Practice Lab RootQuest không hợp lệ.'
        )
    }
}

function validateChallenge(
    challenge: RootQuestResponse
): void {

    if (
        !challenge ||
        !challenge.challengeName?.trim() ||
        !challenge.objective?.trim() ||
        !challenge.missionBriefing?.trim() ||
        !challenge.hostname?.trim() ||
        !challenge.operatingSystem?.trim() ||
        !challenge.vulnerabilityType?.trim() ||
        challenge.simulated !== true ||
        !Number.isSafeInteger(challenge.totalSteps) ||
        challenge.totalSteps <= 0 ||
        !Number.isSafeInteger(challenge.totalHints) ||
        challenge.totalHints < 0 ||
        !Number.isFinite(challenge.maxScore) ||
        challenge.maxScore <= 0
    ) {
        throw new Error(
            'Dữ liệu RootQuest Challenge không hợp lệ.'
        )
    }
}

function validateSession(
    session: RootQuestSessionResponse,
    challenge: RootQuestResponse
): void {

    const validStages = [
        'NOT_STARTED',
        'IN_PROGRESS',
        'ROOT_ACCESS',
        'FLAG_DISCOVERED',
        'COMPLETED',
    ]

    if (
        !session ||
        !validStages.includes(session.stage) ||
        !Number.isSafeInteger(session.revision) ||
        session.revision < 0 ||
        !Number.isSafeInteger(session.currentStep) ||
        session.currentStep < 0 ||
        session.currentStep > challenge.totalSteps ||
        session.totalSteps !== challenge.totalSteps ||
        !session.currentUser?.trim() ||
        !session.currentDirectory?.trim() ||
        !session.prompt?.trim() ||
        !Number.isSafeInteger(session.uid) ||
        session.uid < 0 ||
        !Array.isArray(session.availableActions) ||
        !Array.isArray(session.history) ||
        !Array.isArray(session.revealedHints) ||
        !Array.isArray(session.hintContents) ||
        typeof session.flagSubmissionEnabled !== 'boolean' ||
        !Number.isFinite(session.score) ||
        session.score < 0 ||
        session.score > session.maxScore ||
        session.maxScore !== challenge.maxScore
    ) {
        throw new Error(
            'Dữ liệu RootQuest Session không hợp lệ.'
        )
    }

    if (
        session.stage !== 'NOT_STARTED' &&
        (
            session.attemptId === null ||
            !Number.isSafeInteger(session.attemptId) ||
            session.attemptId <= 0
        )
    ) {
        throw new Error(
            'RootQuest Session không có Attempt ID hợp lệ.'
        )
    }
}

// ==================================================
// ROOTQUEST PAGE
// ==================================================

function RootQuestPage() {

    const navigate = useNavigate()

    const [pageData, setPageData] =
        useState<RootQuestPageData | null>(null)

    const [loading, setLoading] =
        useState(true)

    const [loadError, setLoadError] =
        useState<string | null>(null)

    const [retryVersion, setRetryVersion] =
        useState(0)

    // ==================================================
    // LOAD CHALLENGE AND SESSION
    // ==================================================

    useEffect(() => {

        let active = true

        async function loadRootQuest() {

            setLoading(true)
            setLoadError(null)
            setPageData(null)

            try {

                const [
                    lab,
                    challenge,
                    session,
                ] = await Promise.all([

                    practiceService.getLabBySlug(
                        ROOTQUEST_LAB_SLUG
                    ),

                    practiceService.getRootQuestChallenge(),

                    practiceService.getRootQuestSession(),

                ])

                validateLab(lab)
                validateChallenge(challenge)
                validateSession(session, challenge)

                if (lab.maxScore !== challenge.maxScore) {
                    throw new Error(
                        'Điểm tối đa của Lab và Challenge không đồng nhất.'
                    )
                }

                if (active) {

                    setPageData({
                        lab,
                        challenge,
                        session: {
                            ...session,
                            attemptId: session.attemptId ?? null,
                            stepTitle: session.stepTitle ?? null,
                            stepDescription: session.stepDescription ?? null,
                            writeup: session.writeup ?? null,
                        },
                    })
                }

            } catch (error) {

                if (active) {
                    setLoadError(
                        getLoadErrorMessage(error)
                    )
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadRootQuest()

        return () => {
            active = false
        }

    }, [retryVersion])

    // ==================================================
    // PAGE ACTIONS
    // ==================================================

    function handleBack(): void {

        navigate(
            LINUX_SECURITY_CATALOG_PATH
        )
    }

    function handleRetry(): void {

        if (loading) {
            return
        }

        setLoading(true)
        setLoadError(null)

        setRetryVersion(
            previous => previous + 1
        )
    }

    // ==================================================
    // READY STATE
    // ==================================================

    if (!loading && !loadError && pageData) {

        return (
            <RootQuestWorkspace
                key={`${pageData.lab.id}-${retryVersion}`}
                lab={pageData.lab}
                challenge={pageData.challenge}
                initialSession={pageData.session}
                onBack={handleBack}
            />
        )
    }

    // ==================================================
    // LOADING / ERROR STATE
    // ==================================================

    return (
        <div className="min-w-0 space-y-6">

            <Link
                to={LINUX_SECURITY_CATALOG_PATH}
                className="inline-flex items-center gap-2
                           text-sm font-medium text-slate-600
                           hover:text-slate-900"
            >
                <ArrowLeft size={18} />

                Quay lại Linux Security

            </Link>

            <section className="rounded-xl border
                                border-slate-700 bg-slate-900
                                p-8 text-slate-100">

                {loading ? (

                    <div
                        role="status"
                        className="flex flex-col items-center
                                   justify-center py-16 text-center"
                    >

                        <Loader2
                            size={36}
                            className="animate-spin text-emerald-400"
                        />

                        <h1 className="mt-5 text-xl font-bold">
                            Loading RootQuest
                        </h1>

                        <p className="mt-3 text-sm text-slate-400">
                            Đang tải bài thực hành và khôi phục session...
                        </p>

                    </div>

                ) : (

                    <div
                        role="alert"
                        className="flex flex-col items-center
                                   justify-center py-16 text-center"
                    >

                        <AlertCircle
                            size={38}
                            className="text-red-400"
                        />

                        <h1 className="mt-5 text-xl font-bold">
                            Unable to Load RootQuest
                        </h1>

                        <p className="mt-3 max-w-xl break-words
                                      text-sm leading-relaxed
                                      text-slate-400">

                            {loadError ??
                                'Không thể tải bài thực hành.'}

                        </p>

                        <button
                            type="button"
                            onClick={handleRetry}
                            className="mt-6 inline-flex items-center
                                       gap-2 rounded-lg bg-emerald-700
                                       px-5 py-3 text-sm font-semibold
                                       text-white hover:bg-emerald-600"
                        >

                            <RefreshCw size={17} />

                            Thử lại

                        </button>

                    </div>

                )}

            </section>

        </div>
    )
}

export default RootQuestPage