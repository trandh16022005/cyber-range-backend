import { useEffect, useState } from 'react'

import { Link } from 'react-router'

import { isAxiosError } from 'axios'

import {
    ArrowLeft,
    Loader2,
    AlertCircle,
    RefreshCw,
} from 'lucide-react'

import EduVaultWorkspace from './components/EduVaultWorkspace'

import { eduVaultService } from './eduvaultService'

import type {
    EduVaultWorkspaceResponse,
    EduVaultSessionResponse,
    EduVaultMissionResponse,
} from './eduvault.types'

interface EduVaultPageData {
    workspace: EduVaultWorkspaceResponse
    session: EduVaultSessionResponse
    missions: EduVaultMissionResponse[]
}

function validatePageData(data: EduVaultPageData): void {

    const { workspace, session, missions } = data

    if (
        !workspace ||
        workspace.workspaceType !== 'ACADEMIC_DATABASE_SECURITY' ||
        workspace.workspaceVersion !== 1 ||
        workspace.labSlug !== 'database-security-eduvault' ||
        workspace.categorySlug !== 'database-security' ||
        workspace.simulated !== true
    ) {
        throw new Error('Cấu hình EduVault Workspace không hợp lệ.')
    }

    if (
        !Array.isArray(missions) ||
        missions.length !== workspace.totalMissions ||
        new Set(missions.map(item => item.missionNumber)).size
        !== missions.length
    ) {
        throw new Error('Danh sách nhiệm vụ EduVault không hợp lệ.')
    }

    if (
        !session ||
        !['NOT_STARTED', 'IN_PROGRESS', 'COMPLETED']
            .includes(session.stage) ||
        !Number.isSafeInteger(session.revision) ||
        session.revision < 0 ||
        !Array.isArray(session.evidence) ||
        !Array.isArray(session.remediationStates) ||
        !Array.isArray(session.verifiedMissions) ||
        !Array.isArray(session.revealedHints) ||
        !session.score ||
        !Array.isArray(session.score.missionScores) ||
        !Number.isFinite(session.score.totalScore) ||
        session.score.totalScore < 0 ||
        session.score.totalScore > workspace.maxScore ||
        session.score.maxScore !== workspace.maxScore
    ) {
        throw new Error('Dữ liệu EduVault Session không hợp lệ.')
    }

    if (
        session.started &&
        (
            typeof session.attemptId !== 'number' ||
            !Number.isSafeInteger(session.attemptId) ||
            session.attemptId <= 0
        )
    ) {
        throw new Error('EduVault Attempt ID không hợp lệ.')
    }
}

function getLoadError(error: unknown): string {

    if (isAxiosError(error)) {

        const status = error.response?.status

        if (status === 401) {
            return 'Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.'
        }

        if (status === 403) {
            return 'Bạn không có quyền truy cập EduVault.'
        }

        if (status === 404) {
            return 'Không tìm thấy bài thực hành EduVault.'
        }

        if (status === 429) {
            return 'Quá nhiều yêu cầu. Vui lòng thử lại sau.'
        }

        if (!error.response) {
            return 'Không thể kết nối đến Backend.'
        }

        const message = error.response.data?.message

        if (typeof message === 'string' && message.trim()) {
            return message
        }
    }

    if (error instanceof Error) {
        return error.message
    }

    return 'Không thể tải EduVault Workspace.'
}

export default function EduVaultPage() {

    const [data, setData] =
        useState<EduVaultPageData | null>(null)

    const [loading, setLoading] = useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [retryVersion, setRetryVersion] = useState(0)

    useEffect(() => {

        let active = true

        async function loadWorkspace() {

            setLoading(true)
            setError(null)
            setData(null)

            try {

                const [workspace, session, missions] =
                    await Promise.all([
                        eduVaultService.getWorkspace(),
                        eduVaultService.getSession(),
                        eduVaultService.getMissions(),
                    ])

                const result: EduVaultPageData = {
                    workspace,
                    session: {
                        ...session,
                        attemptId: session.attemptId ?? null,
                    },
                    missions: [...missions].sort(
                        (a, b) => a.missionNumber - b.missionNumber
                    ),
                }

                validatePageData(result)

                if (active) {
                    setData(result)
                }

            } catch (err) {

                if (active) {
                    setError(getLoadError(err))
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadWorkspace()

        return () => {
            active = false
        }

    }, [retryVersion])

    if (!loading && !error && data) {

        return (
            <EduVaultWorkspace
                key={retryVersion}
                workspace={data.workspace}
                initialSession={data.session}
                missions={data.missions}
            />
        )
    }

    return (
        <div className="space-y-5">

            <Link
                to="/practice-labs/categories/database-security"
                className="inline-flex items-center gap-2 text-sm
                           font-medium text-slate-600
                           hover:text-blue-700"
            >
                <ArrowLeft size={17} />
                Quay lại Database Security
            </Link>

            <section className="rounded-xl border border-slate-200
                                bg-white p-8 text-center">

                {loading ? (

                    <div
                        role="status"
                        className="flex flex-col items-center py-16"
                    >

                        <Loader2
                            size={36}
                            className="animate-spin text-blue-600"
                        />

                        <h1 className="mt-5 text-xl font-bold
                                       text-slate-900">
                            Loading EduVault
                        </h1>

                        <p className="mt-3 text-sm text-slate-500">
                            Đang tải môi trường và khôi phục phiên thực hành...
                        </p>

                    </div>

                ) : (

                    <div
                        role="alert"
                        className="flex flex-col items-center py-16"
                    >

                        <AlertCircle
                            size={38}
                            className="text-red-500"
                        />

                        <h1 className="mt-5 text-xl font-bold
                                       text-slate-900">
                            Unable to Load EduVault
                        </h1>

                        <p className="mt-3 max-w-xl break-words
                                      text-sm text-slate-600">
                            {error ?? 'Không thể tải EduVault.'}
                        </p>

                        <button
                            type="button"
                            onClick={() => setRetryVersion(
                                previous => previous + 1
                            )}
                            className="mt-6 inline-flex items-center
                                       gap-2 rounded-lg bg-blue-600
                                       px-5 py-3 text-sm font-medium
                                       text-white hover:bg-blue-700"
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
