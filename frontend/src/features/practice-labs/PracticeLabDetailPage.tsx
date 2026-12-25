import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { isAxiosError } from 'axios'

import {
    ArrowLeft,
    BookOpen,
    Clock,
    Trophy,
    Layers,
    Target,
    ListChecks,
    Loader2,
    AlertCircle,
    RefreshCw,
    Play,
    Terminal,
    Database,
    Shield,
    LockKeyhole,
} from 'lucide-react'

import { practiceService } from '../../services/practiceService'

import type {
    PracticeLabDetail,
    PracticeLabDifficulty,
    PracticeLabType,
} from './practice.types'

// ==================================================
// TECHSTORE CONFIGURATION
// ==================================================

const TECHSTORE_LAB_SLUG = 'xss-techstore'

const TECHSTORE_CHALLENGE_PATH =
    '/practice-labs/web-security/xss'

// ==================================================
// NETWATCH CONFIGURATION
// ==================================================

const NETWATCH_LAB_SLUG = 'network-traffic-netwatch'

const NETWATCH_CHALLENGE_PATH =
    '/practice-labs/network-security/netwatch'

// ==================================================
// ROOTQUEST CONFIGURATION
// ==================================================

const ROOTQUEST_LAB_SLUG =
    'linux-privilege-escalation-rootquest'

const ROOTQUEST_CHALLENGE_PATH =
    '/practice-labs/linux-security/rootquest'

// ==================================================
// EDUVAULT CONFIGURATION
// ==================================================

const EDUVAULT_LAB_SLUG = 'database-security-eduvault'

const EDUVAULT_CHALLENGE_PATH =
    '/practice-labs/database-security/eduvault'

// ==================================================
// WINWALL CONFIGURATION
// ==================================================

const WINWALL_LAB_SLUG = 'windows-security-winwall'

const WINWALL_CHALLENGE_PATH =
    '/practice-labs/windows-security/winwall'

// ==================================================
// AESVAULT CONFIGURATION
// ==================================================

const AESVAULT_LAB_SLUG = 'cryptography-aesvault'

const AESVAULT_CHALLENGE_PATH =
    '/practice-labs/cryptography/aesvault'

// ==================================================
// OSIVAULT CONFIGURATION
// ==================================================

// ==================================================
// TLSVAULT CONFIGURATION
// ==================================================

const TLSVAULT_LAB_SLUG = 'cryptography-tlsvault'

const TLSVAULT_CHALLENGE_PATH =
    '/practice-labs/cryptography/tlsvault'

const OSIVAULT_LAB_SLUG = 'osivault'

const OSIVAULT_CHALLENGE_PATH =
    '/practice-labs/security-fundamentals/osivault'

// ==================================================
// DISPLAY CONFIGURATION
// ==================================================

const difficultyLabels: Record<PracticeLabDifficulty, string> = {
    BEGINNER: 'Cơ bản',
    INTERMEDIATE: 'Trung cấp',
    ADVANCED: 'Nâng cao',
}

const difficultyStyles: Record<PracticeLabDifficulty, string> = {
    BEGINNER: 'bg-green-100 text-green-700',
    INTERMEDIATE: 'bg-amber-100 text-amber-700',
    ADVANCED: 'bg-red-100 text-red-700',
}

const labTypeLabels: Record<PracticeLabType, string> = {
    QUIZ: 'Trắc nghiệm',
    SIMULATION: 'Mô phỏng',
    ANALYSIS: 'Phân tích',
}

// ==================================================
// PRACTICE LAB DETAIL PAGE
// ==================================================

function PracticeLabDetailPage() {

    const { slug } = useParams<{ slug: string }>()

    const [lab, setLab] =
        useState<PracticeLabDetail | null>(null)

    const [loading, setLoading] =
        useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [retryCount, setRetryCount] =
        useState(0)

    // ==================================================
    // LOAD PRACTICE LAB DETAILS
    // ==================================================

    useEffect(() => {

        let active = true

        async function loadLab() {

            setLoading(true)
            setError(null)
            setLab(null)

            try {

                if (!slug) {
                    throw new Error('Invalid lab slug')
                }

                const data =
                    await practiceService.getLabBySlug(slug)

                if (active) {
                    setLab(data)
                }

            } catch (err) {

                if (active) {

                    if (
                        isAxiosError(err) &&
                        err.response?.status === 404
                    ) {
                        setError(
                            'Bài thực hành không tồn tại hoặc chưa được xuất bản.'
                        )
                    } else {
                        setError(
                            'Không thể tải bài thực hành. Vui lòng thử lại.'
                        )
                    }
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadLab()

        return () => {
            active = false
        }

    }, [slug, retryCount])

    // ==================================================
    // RESOLVE SUPPORTED WORKSPACES
    // ==================================================

    const isTechStore =
        lab?.slug === TECHSTORE_LAB_SLUG &&
        lab.workspaceType === 'XSS' &&
        lab.categorySlug === 'web-security' &&
        lab.status === 'PUBLISHED'

    const isNetWatch =
        lab?.slug === NETWATCH_LAB_SLUG &&
        lab.workspaceType === 'NETWORK_TRAFFIC_ANALYSIS' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'network-security' &&
        lab.status === 'PUBLISHED'

    const isRootQuest =
        lab?.slug === ROOTQUEST_LAB_SLUG &&
        lab.workspaceType === 'LINUX_PRIVILEGE_ESCALATION' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'linux-security' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    // ==================================================
    // EDUVAULT WORKSPACE
    // ==================================================

    const isEduVault =
        lab?.slug === EDUVAULT_LAB_SLUG &&
        lab.workspaceType === 'ACADEMIC_DATABASE_SECURITY' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'database-security' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    // ==================================================
    // WINWALL WORKSPACE
    // ==================================================

    const isWinWall =
        lab?.slug === WINWALL_LAB_SLUG &&
        lab.workspaceType === 'WINDOWS_FIREWALL' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'windows-security' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    // ==================================================
    // AESVAULT WORKSPACE
    // ==================================================

    const isAESVault =
        lab?.slug === AESVAULT_LAB_SLUG &&
        lab.workspaceType === 'AESVAULT' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'cryptography' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    // ==================================================
    // OSIVAULT WORKSPACE
    // ==================================================

    // ==================================================
    // TLSVAULT WORKSPACE
    // ==================================================

    const isTLSVault =
        lab?.slug === TLSVAULT_LAB_SLUG &&
        lab.workspaceType === 'TLSVAULT' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'cryptography' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    const isOSIVault =
        lab?.slug === OSIVAULT_LAB_SLUG &&
        lab.workspaceType === 'OSIVAULT' &&
        lab.workspaceVersion === 1 &&
        lab.categorySlug === 'security-fundamentals' &&
        lab.status === 'PUBLISHED' &&
        lab.labType === 'SIMULATION'

    // ==================================================
    // BACK NAVIGATION
    // ==================================================

    const backPath = lab
        ? `/practice-labs/categories/${encodeURIComponent(lab.categorySlug)}`
        : '/practice-labs'

    const backLabel = lab
        ? `Quay lại ${lab.categoryName}`
        : 'Quay lại Practice Labs'

    return (
        <div className="space-y-6">

            {/* Back navigation */}
            <Link
                to={backPath}
                className="inline-flex items-center gap-2
                           text-sm font-medium text-slate-600
                           hover:text-cyan-700"
            >
                <ArrowLeft size={18} />

                {backLabel}
            </Link>

            {/* Loading */}
            {loading && (
                <div
                    role="status"
                    className="flex items-center justify-center
                               gap-3 rounded-xl border
                               border-slate-200 bg-white
                               p-12 text-slate-500"
                >
                    <Loader2
                        size={24}
                        className="animate-spin text-cyan-600"
                    />

                    Đang tải bài thực hành...
                </div>
            )}

            {/* Error */}
            {!loading && error && (
                <div
                    role="alert"
                    className="rounded-xl border border-red-200
                               bg-red-50 p-6"
                >

                    <div className="flex items-center gap-3 text-red-700">
                        <AlertCircle size={22} />

                        <span>{error}</span>
                    </div>

                    <button
                        type="button"
                        onClick={() =>
                            setRetryCount(previous => previous + 1)
                        }
                        className="mt-4 inline-flex items-center
                                   gap-2 rounded-lg border
                                   border-red-200 bg-white
                                   px-4 py-2 text-sm font-medium
                                   text-red-700 hover:bg-red-100"
                    >
                        <RefreshCw size={16} />

                        Thử lại
                    </button>

                </div>
            )}

            {/* Lab details */}
            {!loading && !error && lab && (
                <>

                    {/* ================================== */}
                    {/* LAB HEADER                         */}
                    {/* ================================== */}

                    <section
                        className="rounded-xl bg-slate-900
                                   p-6 text-white"
                    >

                        <div className="flex items-center gap-2 text-sm text-cyan-400">
                            <BookOpen size={18} />

                            {lab.categoryName}
                        </div>

                        <h1 className="mt-3 text-2xl font-bold">
                            {lab.title}
                        </h1>

                        <p className="mt-3 max-w-3xl text-sm leading-relaxed text-slate-300">
                            {lab.description}
                        </p>

                        <div className="mt-5 flex flex-wrap items-center gap-3">

                            {/* Difficulty */}
                            <span
                                className={`rounded-full px-3 py-1
                                    text-xs font-medium
                                    ${difficultyStyles[lab.difficulty]}`}
                            >
                                {difficultyLabels[lab.difficulty]}
                            </span>

                            {/* Estimated duration */}
                            <span className="inline-flex items-center gap-2 text-sm text-slate-300">
                                <Clock size={16} />

                                {lab.estimatedMinutes} phút
                            </span>

                            {/* Maximum score */}
                            <span className="inline-flex items-center gap-2 text-sm text-slate-300">
                                <Trophy size={16} />

                                {lab.maxScore} điểm tối đa
                            </span>

                            {/* Lab type */}
                            <span className="inline-flex items-center gap-2 text-sm text-slate-300">
                                <Layers size={16} />

                                {labTypeLabels[lab.labType]}
                            </span>

                        </div>

                    </section>

                    <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_320px]">

                        {/* ================================== */}
                        {/* LEARNING CONTENT                   */}
                        {/* ================================== */}

                        <div className="min-w-0 space-y-5">

                            {/* Learning objectives */}
                            {lab.objectives?.trim() && (
                                <section
                                    className="rounded-xl border
                                               border-slate-200
                                               bg-white p-6"
                                >

                                    <h2 className="flex items-center gap-3 text-lg font-semibold text-slate-800">
                                        <Target
                                            size={22}
                                            className="text-cyan-600"
                                        />

                                        Mục tiêu thực hành
                                    </h2>

                                    <p className="mt-4 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-600">
                                        {lab.objectives}
                                    </p>

                                </section>
                            )}

                            {/* Theory */}
                            {lab.theory?.trim() && (
                                <section
                                    className="rounded-xl border
                                               border-slate-200
                                               bg-white p-6"
                                >

                                    <h2 className="flex items-center gap-3 text-lg font-semibold text-slate-800">
                                        <BookOpen
                                            size={22}
                                            className="text-cyan-600"
                                        />

                                        Kiến thức cần biết
                                    </h2>

                                    <p className="mt-4 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-600">
                                        {lab.theory}
                                    </p>

                                </section>
                            )}

                            {/* Practice instructions */}
                            {lab.instructions?.trim() && (
                                <section
                                    className="rounded-xl border
                                               border-slate-200
                                               bg-white p-6"
                                >

                                    <h2 className="flex items-center gap-3 text-lg font-semibold text-slate-800">
                                        <ListChecks
                                            size={22}
                                            className="text-cyan-600"
                                        />

                                        Hướng dẫn thực hành
                                    </h2>

                                    <p className="mt-4 whitespace-pre-wrap break-words text-sm leading-relaxed text-slate-600">
                                        {lab.instructions}
                                    </p>

                                </section>
                            )}

                        </div>

                        {/* ================================== */}
                        {/* PRACTICE ENTRY                     */}
                        {/* ================================== */}

                        <aside
                            className="rounded-xl border
                                       border-slate-200
                                       bg-white p-6"
                        >

                            <h2 className="text-lg font-semibold text-slate-800">
                                Thực hành
                            </h2>

                            <p className="mt-2 text-sm leading-relaxed text-slate-500">
                                Tương tác với bài Lab, quan sát
                                kết quả và rèn luyện kỹ năng
                                trong môi trường có kiểm soát.
                            </p>

                            {isTechStore ? (
                                <>

                                    {/* ================================== */}
                                    {/* TECHSTORE WORKSPACE                */}
                                    {/* ================================== */}

                                    <div
                                        className="mt-4 rounded-lg
                                                   border border-blue-100
                                                   bg-blue-50 p-4"
                                    >

                                        <p className="text-xs font-medium text-blue-700">
                                            Web Security · CTF Challenge
                                        </p>

                                        <p className="mt-1 text-lg font-semibold text-slate-800">
                                            TechStore
                                        </p>

                                        <p className="mt-1 text-sm font-medium text-blue-700">
                                            Reflected XSS
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-500">
                                            Phân tích HTTP Records,
                                            Source Files và Incident Reports
                                            để xác định nguyên nhân
                                            của sự cố bảo mật.
                                        </p>

                                        <div className="mt-4 space-y-2 border-t border-blue-100 pt-3">

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Clock size={15} />

                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Trophy size={15} />

                                                {lab.maxScore} điểm tối đa
                                            </div>

                                        </div>

                                    </div>

                                    {/* Start TechStore challenge */}
                                    <Link
                                        to={TECHSTORE_CHALLENGE_PATH}
                                        className="mt-5 flex w-full
                                                   items-center justify-center
                                                   gap-2 rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white
                                                   transition-colors
                                                   hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <Play size={18} />

                                        Bắt đầu thực hành
                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Có thể thực hành nhiều lần.
                                    </p>

                                </>
                            ) : isNetWatch ? (
                                <>

                                    {/* ================================== */}
                                    {/* NETWATCH WORKSPACE                 */}
                                    {/* ================================== */}

                                    <div
                                        className="mt-4 rounded-lg
                                                   border border-slate-700
                                                   bg-slate-900 p-4"
                                    >

                                        <p className="text-xs font-medium text-sky-400">
                                            Network Security · Traffic Analysis
                                        </p>

                                        <p className="mt-1 text-lg font-semibold text-slate-100">
                                            NetWatch
                                        </p>

                                        <p className="mt-1 text-sm font-medium text-sky-400">
                                            Network Traffic Analysis
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                            Phân tích lưu lượng mạng mô phỏng,
                                            kiểm tra tài sản, kết nối, gói tin,
                                            cảnh báo và chính sách bảo mật để
                                            xác định sự cố an ninh mạng.
                                        </p>

                                        <div
                                            className="mt-4 space-y-2 border-t
                                                       border-slate-700 pt-3"
                                        >

                                            <div className="flex items-center gap-2 text-xs text-slate-300">
                                                <Clock size={15} />

                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-300">
                                                <Trophy size={15} />

                                                {lab.maxScore} điểm tối đa
                                            </div>

                                        </div>

                                    </div>

                                    {/* Start NetWatch challenge */}
                                    <Link
                                        to={NETWATCH_CHALLENGE_PATH}
                                        className="mt-5 flex w-full
                                                   items-center justify-center
                                                   gap-2 rounded-lg
                                                   bg-sky-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white
                                                   transition-colors
                                                   hover:bg-sky-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-sky-400"
                                    >
                                        <Play size={18} />

                                        Bắt đầu thực hành
                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Có thể thực hành nhiều lần.
                                    </p>

                                </>
                            ) : isRootQuest ? (
                                <>

                                    {/* ================================== */}
                                    {/* ROOTQUEST WORKSPACE                */}
                                    {/* ================================== */}

                                    <div
                                        className="mt-4 rounded-lg
                                                   border border-slate-700
                                                   bg-slate-900 p-4"
                                    >

                                        <div className="flex items-center gap-3">

                                            <div
                                                className="shrink-0 rounded-lg
                                                           bg-emerald-500/10 p-3"
                                            >

                                                <Terminal
                                                    size={24}
                                                    className="text-emerald-400"
                                                />

                                            </div>

                                            <div className="min-w-0">

                                                <p className="text-xs font-medium text-emerald-400">
                                                    Linux Security
                                                </p>

                                                <p className="mt-1 text-lg font-semibold text-slate-100">
                                                    RootQuest
                                                </p>

                                            </div>

                                        </div>

                                        <p className="mt-3 text-sm font-medium text-emerald-400">
                                            Virtual Linux Workspace
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                            Tương tác với môi trường Linux
                                            mô phỏng, hoàn thành các checkpoint,
                                            khám phá hệ thống file ảo và
                                            tìm flag để hoàn thành bài thực hành.
                                        </p>

                                        <div
                                            className="mt-4 space-y-3 border-t
                                                       border-slate-700 pt-3"
                                        >

                                            <div className="flex items-center gap-2 text-xs text-slate-300">
                                                <Clock size={15} />

                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-300">
                                                <Trophy size={15} />

                                                {lab.maxScore} điểm tối đa
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-300">
                                                <Layers size={15} />

                                                {labTypeLabels[lab.labType]}
                                            </div>

                                        </div>

                                        {/* Persistent session information */}

                                        <div
                                            className="mt-4 rounded-lg
                                                       border border-emerald-500/20
                                                       bg-emerald-500/5 p-3"
                                        >

                                            <p className="text-xs font-semibold text-emerald-400">
                                                Persistent Session
                                            </p>

                                            <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                                Tiến trình thực hành được lưu
                                                trên hệ thống và có thể tiếp tục
                                                khi quay lại bài Lab.
                                            </p>

                                        </div>

                                    </div>

                                    {/* Start RootQuest challenge */}
                                    <Link
                                        to={ROOTQUEST_CHALLENGE_PATH}
                                        className="mt-5 flex w-full
                                                   items-center justify-center
                                                   gap-2 rounded-lg
                                                   bg-emerald-700 px-4 py-3
                                                   text-sm font-medium
                                                   text-white
                                                   transition-colors
                                                   hover:bg-emerald-600
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-emerald-400"
                                    >

                                        <Play size={18} />

                                        Bắt đầu thực hành

                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Có thể tiếp tục hoặc bắt đầu
                                        lượt thực hành mới.
                                    </p>

                                </>
                            ) : isEduVault ? (
                                <>

                                    {/* ================================== */}
                                    {/* EDUVAULT WORKSPACE                 */}
                                    {/* ================================== */}

                                    <div className="mt-4 rounded-lg
                                                    border border-blue-100
                                                    bg-blue-50 p-4">

                                        <div className="flex items-center gap-3">

                                            <div className="shrink-0 rounded-lg bg-white p-3">
                                                <Database
                                                    size={24}
                                                    className="text-blue-600"
                                                />
                                            </div>

                                            <div className="min-w-0">

                                                <p className="text-xs font-medium text-blue-600">
                                                    Database Security
                                                </p>

                                                <p className="mt-1 text-lg font-semibold text-slate-800">
                                                    EduVault
                                                </p>

                                            </div>

                                        </div>

                                        <p className="mt-3 text-sm font-medium text-blue-700">
                                            Academic Database Security
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                            Investigate simulated database security
                                            incidents, collect evidence, apply
                                            defensive controls and validate
                                            remediation results.
                                        </p>

                                        <div className="mt-4 space-y-3 border-t
                                                        border-blue-100 pt-3">

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Clock size={15} />
                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Trophy size={15} />
                                                {lab.maxScore} điểm tối đa
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Layers size={15} />
                                                {labTypeLabels[lab.labType]}
                                            </div>

                                        </div>

                                        <div className="mt-4 rounded-lg border
                                                        border-blue-200 bg-white p-3">

                                            <p className="text-xs font-semibold text-blue-700">
                                                Persistent Session
                                            </p>

                                            <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                                Practice progress is saved.
                                                Continue an existing attempt
                                                or start a new attempt inside
                                                the workspace.
                                            </p>

                                        </div>

                                    </div>

                                    <Link
                                        to={EDUVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex w-full
                                                   items-center justify-center
                                                   gap-2 rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white
                                                   transition-colors
                                                   hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <Play size={18} />

                                        Bắt đầu / Tiếp tục

                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Virtual Simulation - Synthetic Data
                                    </p>

                                </>
                            ) : isWinWall ? (
                                <>

                                    {/* ================================== */}
                                    {/* WINWALL WORKSPACE                  */}
                                    {/* ================================== */}

                                    <div className="mt-4 rounded-lg border
                                                    border-blue-100 bg-blue-50 p-4">

                                        <div className="flex items-center gap-3">

                                            <div className="shrink-0 rounded-lg bg-white p-3">
                                                <Shield
                                                    size={24}
                                                    className="text-blue-600"
                                                />
                                            </div>

                                            <div className="min-w-0">

                                                <p className="text-xs font-medium text-blue-600">
                                                    Windows Security
                                                </p>

                                                <p className="mt-1 text-lg font-semibold text-slate-800">
                                                    WinWall
                                                </p>

                                            </div>

                                        </div>

                                        <p className="mt-3 text-sm font-medium text-blue-700">
                                            Windows Firewall Challenge
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                            Configure simulated firewall profiles
                                            and inbound rules. Validate your
                                            configuration and submit the challenge
                                            flag to complete the lab.
                                        </p>

                                        <div className="mt-4 space-y-3 border-t
                                                        border-blue-100 pt-3">

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Clock size={15} />
                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Trophy size={15} />
                                                {lab.maxScore} điểm tối đa
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Layers size={15} />
                                                {labTypeLabels[lab.labType]}
                                            </div>

                                        </div>

                                        <div className="mt-4 rounded-lg border
                                                        border-blue-200 bg-white p-3">

                                            <p className="text-xs font-semibold text-blue-700">
                                                Persistent Session
                                            </p>

                                            <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                                Practice progress is saved.
                                                Continue or reset your attempt
                                                inside the workspace.
                                            </p>

                                        </div>

                                    </div>

                                    <Link
                                        to={WINWALL_CHALLENGE_PATH}
                                        className="mt-5 flex w-full items-center
                                                   justify-center gap-2 rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium text-white
                                                   transition-colors hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <Play size={18} />

                                        Bắt đầu / Tiếp tục
                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Virtual Simulation - No Host Firewall Changes
                                    </p>

                                </>
                            ) : isAESVault ? (
                                <>

                                    {/* ================================== */}
                                    {/* AESVAULT WORKSPACE                  */}
                                    {/* ================================== */}

                                    <div className="mt-4 rounded-lg border
                                                    border-blue-100 bg-blue-50 p-4">

                                        <div className="flex items-center gap-3">

                                            <div className="shrink-0 rounded-lg bg-white p-3">
                                                <LockKeyhole
                                                    size={24}
                                                    className="text-blue-600"
                                                />
                                            </div>

                                            <div className="min-w-0">

                                                <p className="text-xs font-medium text-blue-600">
                                                    Cryptography
                                                </p>

                                                <p className="mt-1 text-lg font-semibold text-slate-800">
                                                    AESVault
                                                </p>

                                            </div>

                                        </div>

                                        <p className="mt-3 text-sm font-medium text-blue-700">
                                            AES-128 / CBC / PKCS#7
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                            Analyze synthetic cryptographic resources,
                                            recover the encrypted message using
                                            the provided clue and submit the
                                            challenge flag.
                                        </p>

                                        <div className="mt-4 space-y-3 border-t
                                                        border-blue-100 pt-3">

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Clock size={15} />
                                                {lab.estimatedMinutes} phút
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Trophy size={15} />
                                                {lab.maxScore} điểm tối đa
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Layers size={15} />
                                                {labTypeLabels[lab.labType]}
                                            </div>

                                        </div>

                                        <div className="mt-4 rounded-lg border
                                                        border-blue-200 bg-white p-3">

                                            <p className="text-xs font-semibold text-blue-700">
                                                Persistent Session
                                            </p>

                                            <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                                Practice progress is saved.
                                                Continue or reset your attempt
                                                inside the workspace.
                                            </p>

                                        </div>

                                    </div>

                                    <Link
                                        to={AESVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex w-full items-center
                                                   justify-center gap-2 rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium text-white
                                                   transition-colors hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <Play size={18} />

                                        Bắt đầu / Tiếp tục
                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Virtual Simulation - Synthetic Cryptographic Data
                                    </p>

                                </>
                            ) : isTLSVault ? (
                                <>
                                    {/* TLSVAULT WORKSPACE */}

                                    <div className="mt-4 rounded-lg border border-indigo-100 bg-indigo-50 p-4">

                                        <div className="flex items-center gap-3">

                                            <div className="shrink-0 rounded-lg bg-white p-3">
                                                <Shield
                                                    size={26}
                                                    className="text-indigo-600"
                                                />
                                            </div>

                                            <div className="min-w-0">
                                                <p className="text-xs font-medium text-indigo-600">
                                                    Cryptography
                                                </p>

                                                <p className="mt-1 text-lg font-semibold text-slate-800">
                                                    TLSVault
                                                </p>
                                            </div>

                                        </div>

                                        <p className="mt-3 text-sm font-semibold text-indigo-700">
                                            The Broken Handshake
                                        </p>

                                        <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                            Investigate a fictional communication security incident
                                            through three connected educational missions.
                                        </p>

                                        <div className="mt-4 space-y-2">

                                            {[
                                                ['01', 'The Broken Connection', '25 pts'],
                                                ['02', 'The RSA Secret', '45 pts'],
                                                ['03', 'Restore the Trust', '30 pts'],
                                            ].map(([number, title, score]) => (
                                                <div
                                                    key={number}
                                                    className="flex items-center gap-3 rounded-lg border border-indigo-100 bg-white p-3"
                                                >
                                                    <span className="font-mono text-xs font-bold text-indigo-600">
                                                        {number}
                                                    </span>

                                                    <span className="flex-1 text-xs font-medium text-slate-700">
                                                        {title}
                                                    </span>

                                                    <span className="text-xs font-semibold text-indigo-600">
                                                        {score}
                                                    </span>
                                                </div>
                                            ))}

                                        </div>

                                        <div className="mt-4 space-y-3 border-t border-indigo-100 pt-3">

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Clock size={15} />
                                                {lab.estimatedMinutes} minutes
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Trophy size={15} />
                                                {lab.maxScore} maximum points
                                            </div>

                                            <div className="flex items-center gap-2 text-xs text-slate-600">
                                                <Layers size={15} />
                                                {labTypeLabels[lab.labType]}
                                            </div>

                                        </div>

                                        <div className="mt-4 rounded-lg border border-indigo-200 bg-white p-3">

                                            <p className="text-xs font-semibold text-indigo-700">
                                                Persistent Investigation
                                            </p>

                                            <p className="mt-2 text-xs leading-relaxed text-slate-600">
                                                Progress is saved by the backend.
                                                Complete missions, collect keys,
                                                and unlock the final debrief.
                                            </p>

                                        </div>

                                    </div>

                                    <Link
                                        to={TLSVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex w-full items-center justify-center gap-2 rounded-lg bg-indigo-600 px-4 py-3 text-sm font-medium text-white transition-colors hover:bg-indigo-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600"
                                    >
                                        <Play size={18} />
                                        Start / Continue Investigation
                                    </Link>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Educational Simulation - Synthetic Data
                                    </p>

                                </>
                            ) : isOSIVault ? (
                                <>
                                    {/* OSIVAULT WORKSPACE */}
                                    <div className="mt-4 rounded-xl border border-cyan-900 bg-slate-950 p-4 text-slate-100">
                                        <div className="flex items-center gap-3">
                                            <div className="shrink-0 rounded-lg bg-cyan-500/10 p-3">
                                                <Layers size={24} className="text-cyan-300" />
                                            </div>
                                            <div className="min-w-0">
                                                <p className="text-xs font-medium text-cyan-400">
                                                    Security Fundamentals
                                                </p>
                                                <h3 className="mt-1 text-lg font-semibold">
                                                    OSIVault
                                                </h3>
                                            </div>
                                        </div>
                                        <p className="mt-3 text-xs font-mono text-cyan-400">
                                            OPERATION LAST SIGNAL
                                        </p>
                                        <p className="mt-2 text-sm font-medium text-slate-200">
                                            Beyond the Seven Layers
                                        </p>
                                        <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                            Khôi phục tín hiệu NEXUS-07 bằng cách phân tích dữ liệu mô phỏng qua bảy tầng OSI liên kết.
                                        </p>
                                        <div className="mt-4 grid grid-cols-2 gap-2">
                                            {[
                                                ['7', 'OSI Layers'],
                                                ['21', 'Missions'],
                                                ['7', 'Layer Keys'],
                                                ['3', 'Final Phases'],
                                            ].map(([value, label]) => (
                                                <div key={label} className="rounded-lg border border-slate-800 bg-slate-900 p-3">
                                                    <p className="font-mono text-xl font-bold text-cyan-300">{value}</p>
                                                    <p className="mt-1 text-xs text-slate-400">{label}</p>
                                                </div>
                                            ))}
                                        </div>
                                        <div className="mt-4 space-y-2 border-t border-slate-800 pt-3 text-xs text-slate-300">
                                            <div className="flex items-center gap-2">
                                                <Clock size={15} />
                                                {lab.estimatedMinutes} phút
                                            </div>
                                            <div className="flex items-center gap-2">
                                                <Trophy size={15} />
                                                {lab.maxScore} điểm tối đa
                                            </div>
                                            <div className="flex items-center gap-2">
                                                <Layers size={15} />
                                                {labTypeLabels[lab.labType]}
                                            </div>
                                        </div>
                                        <div className="mt-4 rounded-lg border border-cyan-900 bg-cyan-950/40 p-3">
                                            <p className="text-xs font-semibold text-cyan-300">Persistent Session</p>
                                            <p className="mt-2 text-xs leading-relaxed text-slate-400">
                                                Tiếp tục tiến trình đã lưu hoặc bắt đầu lượt thực hành mới trong Workspace.
                                            </p>
                                        </div>
                                    </div>
                                    <Link
                                        to={OSIVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex w-full items-center justify-center gap-2 rounded-lg bg-cyan-700 px-4 py-3 text-sm font-medium text-white transition-colors hover:bg-cyan-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cyan-600"
                                    >
                                        <Play size={18} />
                                        Bắt đầu / Tiếp tục
                                    </Link>
                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Investigation Workstation · Synthetic Data
                                    </p>
                                </>
                            ) : (
                                <>

                                    {/* ================================== */}
                                    {/* UNSUPPORTED WORKSPACE              */}
                                    {/* ================================== */}

                                    <button
                                        type="button"
                                        disabled
                                        className="mt-5 flex w-full
                                                   cursor-not-allowed
                                                   items-center justify-center
                                                   gap-2 rounded-lg
                                                   bg-cyan-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white opacity-50"
                                    >
                                        <Play size={18} />

                                        Bắt đầu thực hành
                                    </button>

                                    <p className="mt-3 text-center text-xs text-slate-500">
                                        Workspace đang được phát triển.
                                    </p>

                                </>
                            )}

                        </aside>

                    </div>

                </>
            )}

        </div>
    )
}

export default PracticeLabDetailPage
