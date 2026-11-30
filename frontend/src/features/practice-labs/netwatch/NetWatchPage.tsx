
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

import NetWatchWorkspace from './components/NetWatchWorkspace'

import type { PracticeLabDetail } from '../practice.types'
import type { NetWatchResponse } from './netwatch.types'

// ==================================================
// CONFIGURATION
// ==================================================

const NETWATCH_LAB_SLUG = 'network-traffic-netwatch'

const NETWORK_SECURITY_CATALOG_PATH =
    '/practice-labs/categories/network-security'

interface NetWatchPageData {
    lab: PracticeLabDetail
    challenge: NetWatchResponse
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
            return 'Bạn không có quyền truy cập bài thực hành này.'
        }

        if (status === 404) {
            return 'NetWatch Challenge không tồn tại hoặc chưa được công bố.'
        }

        if (!error.response) {
            return 'Không thể kết nối đến Backend. Vui lòng kiểm tra trạng thái hệ thống.'
        }

        const message = error.response.data?.message

        if (typeof message === 'string' && message.trim()) {
            return message
        }
    }

    if (error instanceof Error && error.message.trim()) {
        return error.message
    }

    return 'Không thể tải NetWatch Challenge. Vui lòng thử lại.'
}

// ==================================================
// RESPONSE VALIDATION
// ==================================================

function validateLab(lab: PracticeLabDetail): void {
    if (
        !lab ||
        lab.slug !== NETWATCH_LAB_SLUG ||
        lab.categorySlug !== 'network-security' ||
        lab.workspaceType !== 'NETWORK_TRAFFIC_ANALYSIS' ||
        lab.workspaceVersion !== 1 ||
        lab.status !== 'PUBLISHED' ||
        lab.labType !== 'SIMULATION' ||
        !Number.isFinite(lab.maxScore) ||
        lab.maxScore <= 0 ||
        !Number.isFinite(lab.estimatedMinutes) ||
        lab.estimatedMinutes <= 0
    ) {
        throw new Error(
            'Cấu hình NetWatch Challenge không hợp lệ.'
        )
    }
}

function validateChallenge(challenge: NetWatchResponse): void {
    if (
        !challenge ||
        typeof challenge.challengeName !== 'string' ||
        !challenge.challengeName.trim() ||
        typeof challenge.objective !== 'string' ||
        !challenge.objective.trim() ||
        typeof challenge.missionBriefing !== 'string' ||
        !challenge.missionBriefing.trim() ||
        !challenge.capture ||
        challenge.capture.simulated !== true ||
        !Array.isArray(challenge.networkZones) ||
        !Array.isArray(challenge.assets) ||
        !Array.isArray(challenge.packets) ||
        !Array.isArray(challenge.connections) ||
        !Array.isArray(challenge.securityAlerts) ||
        !Array.isArray(challenge.networkPolicies)
    ) {
        throw new Error(
            'Dữ liệu NetWatch Challenge không hợp lệ.'
        )
    }

    if (
        challenge.networkZones.length === 0 ||
        challenge.assets.length === 0 ||
        challenge.packets.length === 0 ||
        challenge.connections.length === 0 ||
        challenge.securityAlerts.length === 0 ||
        challenge.networkPolicies.length === 0
    ) {
        throw new Error(
            'NetWatch Challenge chưa có đầy đủ dữ liệu thực hành.'
        )
    }
}

// ==================================================
// NETWATCH PAGE
// ==================================================

function NetWatchPage() {
    const navigate = useNavigate()

    const [pageData, setPageData] =
        useState<NetWatchPageData | null>(null)

    const [loading, setLoading] =
        useState(true)

    const [loadError, setLoadError] =
        useState<string | null>(null)

    const [retryVersion, setRetryVersion] =
        useState(0)

    // ==================================================
    // LOAD CHALLENGE
    // ==================================================

    useEffect(() => {
        let active = true

        async function loadChallenge() {
            setLoading(true)
            setLoadError(null)
            setPageData(null)

            try {
                const [lab, challenge] = await Promise.all([
                    practiceService.getLabBySlug(
                        NETWATCH_LAB_SLUG
                    ),
                    practiceService.getNetWatchChallenge(),
                ])

                validateLab(lab)
                validateChallenge(challenge)

                if (active) {
                    setPageData({
                        lab,
                        challenge,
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

        void loadChallenge()

        return () => {
            active = false
        }
    }, [retryVersion])

    // ==================================================
    // PAGE ACTIONS
    // ==================================================

    function handleRetry(): void {
        if (loading) {
            return
        }

        setLoading(true)
        setLoadError(null)
        setPageData(null)

        setRetryVersion(previous => previous + 1)
    }

    function handleBack(): void {
        navigate(NETWORK_SECURITY_CATALOG_PATH)
    }

    // ==================================================
    // READY STATE
    // ==================================================

    if (!loading && !loadError && pageData) {
        return (
            <NetWatchWorkspace
                key={`${pageData.lab.id}-${retryVersion}`}
                challenge={pageData.challenge}
                lab={pageData.lab}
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
                to={NETWORK_SECURITY_CATALOG_PATH}
                className="inline-flex items-center gap-2
                           text-sm font-medium text-slate-600
                           transition-colors hover:text-cyan-700"
            >
                <ArrowLeft size={18} />

                Quay lại Network Security
            </Link>

            {loading ? (
                <section
                    role="status"
                    aria-live="polite"
                    className="flex min-h-[360px] flex-col
                               items-center justify-center
                               rounded-xl border border-slate-700
                               bg-slate-950 p-8 text-slate-100"
                >
                    <div className="rounded-xl bg-sky-500/10 p-5">
                        <Loader2
                            size={36}
                            className="animate-spin text-sky-400"
                        />
                    </div>

                    <h2 className="mt-5 text-lg font-semibold">
                        Đang tải NetWatch Challenge
                    </h2>

                    <p className="mt-2 max-w-md text-center
                                  text-sm leading-relaxed
                                  text-slate-400">
                        Hệ thống đang tải Network Assets,
                        Packets, Connections, Security Alerts
                        và Network Policies từ Backend.
                    </p>
                </section>
            ) : (
                <section
                    role="alert"
                    className="flex min-h-[360px] flex-col
                               items-center justify-center
                               rounded-xl border border-slate-700
                               bg-slate-950 p-8 text-slate-100"
                >
                    <div className="rounded-xl bg-red-500/10 p-5">
                        <AlertCircle
                            size={36}
                            className="text-red-400"
                        />
                    </div>

                    <h2 className="mt-5 text-lg font-semibold">
                        Không thể tải NetWatch Challenge
                    </h2>

                    <p className="mt-3 max-w-lg break-words
                                  text-center text-sm
                                  leading-relaxed text-slate-400">
                        {loadError ??
                            'Không nhận được dữ liệu bài thực hành.'}
                    </p>

                    <div className="mt-6 flex flex-wrap
                                    justify-center gap-3">
                        <button
                            type="button"
                            onClick={handleRetry}
                            className="inline-flex items-center
                                       justify-center gap-2
                                       rounded-lg bg-sky-600
                                       px-5 py-2.5 text-sm
                                       font-semibold text-white
                                       hover:bg-sky-700
                                       focus-visible:outline-2
                                       focus-visible:outline-sky-400"
                        >
                            <RefreshCw size={17} />

                            Thử lại
                        </button>

                        <Link
                            to={NETWORK_SECURITY_CATALOG_PATH}
                            className="inline-flex items-center
                                       justify-center gap-2
                                       rounded-lg border
                                       border-slate-700 bg-slate-800
                                       px-5 py-2.5 text-sm
                                       font-medium text-slate-300
                                       hover:bg-slate-700"
                        >
                            <ArrowLeft size={17} />

                            Quay lại danh mục
                        </Link>
                    </div>
                </section>
            )}
        </div>
    )
}

export default NetWatchPage
