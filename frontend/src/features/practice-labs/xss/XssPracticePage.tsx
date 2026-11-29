import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { isAxiosError } from 'axios'

import {
    ArrowLeft,
    Loader2,
    AlertCircle,
    RefreshCw,
    ShieldCheck,
} from 'lucide-react'

import { practiceService } from '../../../services/practiceService'

import TechStoreWorkspace from './components/TechStoreWorkspace'

import type { PracticeLabDetail } from '../practice.types'
import type { TechStoreResponse } from './xss.types'

// ==================================================
// CHALLENGE CONFIGURATION
// ==================================================

const TECHSTORE_LAB_SLUG = 'xss-techstore'

const WEB_SECURITY_CATALOG_PATH =
    '/practice-labs/categories/web-security'

// ==================================================
// PAGE DATA
// ==================================================

interface TechStorePageData {
    lab: PracticeLabDetail
    challenge: TechStoreResponse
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
            return 'TechStore Challenge không tồn tại hoặc chưa được công bố.'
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

    return 'Không thể tải TechStore Challenge. Vui lòng thử lại.'
}

// ==================================================
// XSS PRACTICE PAGE
// ==================================================

function XssPracticePage() {

    const [pageData, setPageData] =
        useState<TechStorePageData | null>(null)

    const [loading, setLoading] =
        useState(true)

    const [loadError, setLoadError] =
        useState<string | null>(null)

    const [retryVersion, setRetryVersion] =
        useState(0)

    // ==================================================
    // LOAD TECHSTORE CHALLENGE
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
                        TECHSTORE_LAB_SLUG
                    ),
                    practiceService.getTechStoreChallenge(),
                ])

                // Validate Practice Lab metadata.
                if (
                    lab.slug !== TECHSTORE_LAB_SLUG ||
                    lab.workspaceType !== 'XSS' ||
                    lab.categorySlug !== 'web-security' ||
                    lab.status !== 'PUBLISHED'
                ) {
                    throw new Error(
                        'Cấu hình TechStore Challenge không hợp lệ.'
                    )
                }

                // Validate challenge response.
                if (
                    !challenge ||
                    typeof challenge.challengeName !== 'string' ||
                    !challenge.challengeName.trim() ||
                    typeof challenge.objective !== 'string' ||
                    !Array.isArray(challenge.products) ||
                    !Array.isArray(challenge.httpRecords) ||
                    !Array.isArray(challenge.sourceFiles) ||
                    !Array.isArray(challenge.incidentReports)
                ) {
                    throw new Error(
                        'Dữ liệu TechStore Challenge không hợp lệ.'
                    )
                }

                // Validate required challenge resources.
                if (
                    challenge.products.length === 0 ||
                    challenge.httpRecords.length === 0 ||
                    challenge.sourceFiles.length === 0 ||
                    challenge.incidentReports.length === 0
                ) {
                    throw new Error(
                        'TechStore Challenge chưa có đầy đủ dữ liệu thực hành.'
                    )
                }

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
    // RETRY
    // ==================================================

    function handleRetry() {

        if (loading) {
            return
        }

        setLoading(true)
        setLoadError(null)
        setPageData(null)

        setRetryVersion(previous => previous + 1)
    }

    return (
        <div className="space-y-6">

            {/* ====================================== */}
            {/* BACK NAVIGATION                        */}
            {/* ====================================== */}

            <Link
                to={WEB_SECURITY_CATALOG_PATH}
                className="inline-flex items-center gap-2
                           text-sm font-medium text-slate-600
                           transition-colors hover:text-blue-700"
            >
                <ArrowLeft size={18} />

                Quay lại Web Security
            </Link>

            {/* ====================================== */}
            {/* LOADING STATE                          */}
            {/* ====================================== */}

            {loading && (
                <section
                    role="status"
                    aria-live="polite"
                    className="flex min-h-[360px] flex-col
                               items-center justify-center
                               rounded-2xl border
                               border-slate-200 bg-white p-8"
                >

                    <div className="rounded-2xl bg-blue-50 p-5">

                        <Loader2
                            size={36}
                            className="animate-spin text-blue-600"
                        />

                    </div>

                    <h2 className="mt-5 text-lg font-semibold
                                   text-slate-800">
                        Đang tải TechStore Challenge
                    </h2>

                    <p className="mt-2 max-w-md text-center
                                  text-sm leading-relaxed
                                  text-slate-500">
                        Hệ thống đang tải dữ liệu sản phẩm,
                        HTTP Records, Source Files và Incident
                        Reports từ Backend.
                    </p>

                </section>
            )}

            {/* ====================================== */}
            {/* ERROR STATE                            */}
            {/* ====================================== */}

            {!loading && loadError && (
                <section
                    role="alert"
                    className="flex min-h-[360px] flex-col
                               items-center justify-center
                               rounded-2xl border
                               border-slate-200 bg-white p-8"
                >

                    <div className="rounded-2xl bg-red-50 p-5">

                        <AlertCircle
                            size={36}
                            className="text-red-600"
                        />

                    </div>

                    <h2 className="mt-5 text-lg font-semibold
                                   text-slate-800">
                        Không thể tải Challenge
                    </h2>

                    <p className="mt-3 max-w-lg break-words
                                  text-center text-sm
                                  leading-relaxed text-slate-500">
                        {loadError}
                    </p>

                    <div className="mt-6 flex flex-wrap
                                    justify-center gap-3">

                        <button
                            type="button"
                            onClick={handleRetry}
                            className="inline-flex items-center
                                       justify-center gap-2
                                       rounded-lg bg-blue-600
                                       px-5 py-2.5 text-sm
                                       font-semibold text-white
                                       transition-colors
                                       hover:bg-blue-700"
                        >
                            <RefreshCw size={17} />

                            Thử lại
                        </button>

                        <Link
                            to={WEB_SECURITY_CATALOG_PATH}
                            className="inline-flex items-center
                                       justify-center gap-2
                                       rounded-lg border
                                       border-slate-200 bg-white
                                       px-5 py-2.5 text-sm
                                       font-medium text-slate-600
                                       transition-colors
                                       hover:bg-slate-50"
                        >
                            <ArrowLeft size={17} />

                            Quay lại danh mục
                        </Link>

                    </div>

                </section>
            )}

            {/* ====================================== */}
            {/* TECHSTORE CHALLENGE                    */}
            {/* ====================================== */}

            {!loading && !loadError && pageData && (
                <>

                    {/* Practice environment information */}
                    <div className="flex items-start gap-3
                                    rounded-xl border
                                    border-blue-100
                                    bg-blue-50 p-4">

                        <ShieldCheck
                            size={22}
                            className="shrink-0 text-blue-600"
                        />

                        <div className="min-w-0">

                            <h2 className="text-sm font-semibold
                                           text-blue-800">
                                Cyber Range Practice Environment
                            </h2>

                            <p className="mt-1 text-xs
                                          leading-relaxed
                                          text-blue-700">
                                TechStore là môi trường thực hành
                                mô phỏng, sử dụng dữ liệu điều tra
                                được cung cấp bởi hệ thống Cyber
                                Range.
                            </p>

                        </div>

                    </div>

                    {/* Main challenge workspace */}
                    <TechStoreWorkspace
                        key={`${pageData.lab.id}-${retryVersion}`}
                        challenge={pageData.challenge}
                        maxScore={pageData.lab.maxScore}
                        estimatedMinutes={
                            pageData.lab.estimatedMinutes
                        }
                    />

                </>
            )}

        </div>
    )
}

export default XssPracticePage