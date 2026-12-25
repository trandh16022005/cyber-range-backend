import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'

import {
    ArrowLeft,
    ArrowRight,
    BookOpen,
    Clock,
    Trophy,
    Layers,
    Loader2,
    AlertCircle,
    RefreshCw,
    FolderOpen,
    Code2,
    Play,
    Network,
    Terminal,
    Database,
    Shield,
    LockKeyhole,
} from 'lucide-react'

import { practiceService } from '../../services/practiceService'

import type {
    PracticeCategory,
    PracticeLab,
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

const ROOTQUEST_LAB_SLUG = 'linux-privilege-escalation-rootquest'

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
// PRACTICE LAB CATALOG PAGE
// ==================================================

function PracticeLabCatalogPage() {

    const { slug } = useParams<{ slug: string }>()

    const [category, setCategory] =
        useState<PracticeCategory | null>(null)

    const [labs, setLabs] =
        useState<PracticeLab[]>([])

    const [loading, setLoading] =
        useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [retryCount, setRetryCount] =
        useState(0)

    // ==================================================
    // LOAD CATALOG
    // ==================================================

    useEffect(() => {

        let active = true

        async function loadCatalog() {

            setLoading(true)
            setError(null)
            setCategory(null)
            setLabs([])

            try {

                if (!slug) {
                    throw new Error('Invalid category')
                }

                const categories =
                    await practiceService.getCategories()

                const selectedCategory = categories.find(
                    item => item.slug === slug
                )

                if (!selectedCategory) {

                    if (active) {
                        setError(
                            'Danh mục thực hành không tồn tại.'
                        )
                    }

                    return
                }

                const labList =
                    await practiceService.getLabsByCategory(slug)

                if (active) {
                    setCategory(selectedCategory)
                    setLabs(labList)
                }

            } catch {

                if (active) {
                    setError(
                        'Không thể tải danh sách bài tập. Vui lòng thử lại.'
                    )
                }

            } finally {

                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadCatalog()

        return () => {
            active = false
        }

    }, [slug, retryCount])

    // ==================================================
    // TECHSTORE CHALLENGE
    // ==================================================

    const techStoreLab = labs.find(
        lab =>
            lab.categorySlug === 'web-security' &&
            lab.slug === TECHSTORE_LAB_SLUG &&
            lab.status === 'PUBLISHED'
    )

    // ==================================================
    // NETWATCH CHALLENGE
    // ==================================================

    const netWatchLab = labs.find(
        lab =>
            lab.categorySlug === 'network-security' &&
            lab.slug === NETWATCH_LAB_SLUG &&
            lab.status === 'PUBLISHED'
    )

    // ==================================================
    // ROOTQUEST CHALLENGE
    // ==================================================

    const rootQuestLab = labs.find(
        lab =>
            lab.categorySlug === 'linux-security' &&
            lab.slug === ROOTQUEST_LAB_SLUG &&
            lab.status === 'PUBLISHED'
    )

    // ==================================================
    // EDUVAULT CHALLENGE
    // ==================================================

    const eduVaultLab = labs.find(
        lab =>
            lab.categorySlug === 'database-security' &&
            lab.slug === EDUVAULT_LAB_SLUG &&
            lab.status === 'PUBLISHED' &&
            lab.labType === 'SIMULATION'
    )

    // ==================================================
    // WINWALL CHALLENGE
    // ==================================================

    const winWallLab = labs.find(
        lab =>
            lab.categorySlug === 'windows-security' &&
            lab.slug === WINWALL_LAB_SLUG &&
            lab.status === 'PUBLISHED' &&
            lab.labType === 'SIMULATION'
    )

    // ==================================================
    // AESVAULT CHALLENGE
    // ==================================================

    const aesVaultLab = labs.find(
        lab =>
            lab.categorySlug === 'cryptography' &&
            lab.slug === AESVAULT_LAB_SLUG &&
            lab.status === 'PUBLISHED' &&
            lab.labType === 'SIMULATION'
    )

    // ==================================================
    // OSIVAULT CHALLENGE
    // ==================================================

    // ==================================================
    // TLSVAULT CHALLENGE
    // ==================================================

    const tlsVaultLab = labs.find(
        lab =>
            lab.categorySlug === 'cryptography' &&
            lab.slug === TLSVAULT_LAB_SLUG &&
            lab.status === 'PUBLISHED' &&
            lab.labType === 'SIMULATION'
    )

    const osiVaultLab = labs.find(
        lab =>
            lab.categorySlug === 'security-fundamentals' &&
            lab.slug === OSIVAULT_LAB_SLUG &&
            lab.status === 'PUBLISHED' &&
            lab.labType === 'SIMULATION'
    )

    // ==================================================
    // OTHER PRACTICE LABS
    // ==================================================

    // TechStore, NetWatch, RootQuest, EduVault, WinWall, AESVault and OSIVault are rendered separately
    // as dedicated challenge cards.
    // All other labs use the standard card.

    const otherLabs = labs.filter(
        lab =>
            lab.id !== techStoreLab?.id &&
            lab.id !== netWatchLab?.id &&
            lab.id !== rootQuestLab?.id &&
            lab.id !== eduVaultLab?.id &&
            lab.id !== winWallLab?.id &&
            lab.id !== aesVaultLab?.id &&
            lab.id !== tlsVaultLab?.id &&
            lab.id !== osiVaultLab?.id
    )

    // Count only the cards actually displayed.

    const displayedLabCount =
        otherLabs.length +
        (techStoreLab ? 1 : 0) +
        (netWatchLab ? 1 : 0) +
        (rootQuestLab ? 1 : 0) +
        (eduVaultLab ? 1 : 0) +
        (winWallLab ? 1 : 0) +
        (aesVaultLab ? 1 : 0) +
        (tlsVaultLab ? 1 : 0) +
        (osiVaultLab ? 1 : 0)

    return (
        <div className="space-y-6">

            {/* Back navigation */}
            <Link
                to="/practice-labs"
                className="inline-flex items-center gap-2 text-sm
                           font-medium text-slate-600 hover:text-blue-600"
            >
                <ArrowLeft size={18} />

                Quay lại Practice Labs
            </Link>

            {/* Page header */}
            <div>

                <h1 className="text-2xl font-bold text-slate-800">
                    {category?.name ?? 'Danh sách bài tập'}
                </h1>

                <p className="mt-1 text-sm text-slate-500">
                    {category?.description ??
                        'Khám phá các bài tập trong danh mục thực hành.'}
                </p>

            </div>

            {/* Loading */}
            {loading && (
                <div
                    role="status"
                    className="flex items-center justify-center gap-3
                               rounded-xl border border-slate-200
                               bg-white p-12 text-slate-500"
                >
                    <Loader2
                        size={24}
                        className="animate-spin"
                    />

                    Đang tải danh sách bài tập...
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
                        className="mt-4 inline-flex items-center gap-2
                                   rounded-lg bg-white px-4 py-2
                                   text-sm font-medium text-red-700
                                   border border-red-200 hover:bg-red-100"
                    >
                        <RefreshCw size={16} />

                        Thử lại
                    </button>

                </div>
            )}

            {/* Catalog */}
            {!loading && !error && category && (
                <section className="space-y-4">

                    <div className="flex items-center justify-between">

                        <h2 className="text-lg font-semibold text-slate-800">
                            Bài tập thực hành
                        </h2>

                        <span className="text-sm text-slate-500">
                            {displayedLabCount} bài tập
                        </span>

                    </div>

                    {/* Empty state */}
                    {displayedLabCount === 0 && (
                        <div
                            className="flex flex-col items-center
                                       rounded-xl border border-slate-200
                                       bg-white px-6 py-16 text-center"
                        >

                            <div
                                className="mb-4 rounded-full
                                           bg-slate-100 p-5"
                            >
                                <FolderOpen
                                    size={36}
                                    className="text-slate-400"
                                />
                            </div>

                            <h3 className="text-lg font-semibold text-slate-700">
                                Chưa có bài tập
                            </h3>

                            <p className="mt-2 max-w-md text-sm text-slate-500">
                                Danh mục {category.name} hiện chưa có
                                bài tập được xuất bản.
                            </p>

                            <Link
                                to="/practice-labs"
                                className="mt-6 rounded-lg bg-slate-800
                                           px-5 py-2.5 text-sm font-medium
                                           text-white hover:bg-slate-700"
                            >
                                Khám phá danh mục khác
                            </Link>

                        </div>
                    )}

                    {/* Practice lab cards */}
                    {displayedLabCount > 0 && (
                        <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">

                            {/* ================================== */}
                            {/* TECHSTORE CHALLENGE CARD           */}
                            {/* ================================== */}

                            {techStoreLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-slate-200
                                               bg-white p-5 shadow-sm
                                               transition-shadow
                                               hover:shadow-md"
                                >

                                    {/* Icon and difficulty */}
                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-blue-50 p-3">

                                            <Code2
                                                size={24}
                                                className="text-blue-600"
                                            />

                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[techStoreLab.difficulty]}`}
                                        >
                                            {difficultyLabels[techStoreLab.difficulty]}
                                        </span>

                                    </div>

                                    {/* Challenge title */}
                                    <h3
                                        className="mt-4 text-lg font-semibold
                                                   text-slate-800"
                                    >
                                        {techStoreLab.title}
                                    </h3>

                                    {/* Challenge category */}
                                    <p
                                        className="mt-1 text-xs font-medium
                                                   text-blue-600"
                                    >
                                        Web Security · CTF Challenge
                                    </p>

                                    {/* Challenge description */}
                                    <p
                                        className="mt-3 flex-1 text-sm
                                                   leading-relaxed
                                                   text-slate-500"
                                    >
                                        {techStoreLab.description}
                                    </p>

                                    {/* Challenge metadata */}
                                    <div
                                        className="mt-5 space-y-3 border-t
                                                   border-slate-100 pt-4"
                                    >

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Clock size={16} />

                                            {techStoreLab.estimatedMinutes} phút
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Trophy size={16} />

                                            {techStoreLab.maxScore} điểm tối đa
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Layers size={16} />

                                            {labTypeLabels[techStoreLab.labType]}
                                        </div>

                                    </div>

                                    {/* Start challenge */}
                                    <Link
                                        to={TECHSTORE_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white transition-colors
                                                   hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >

                                        <span className="flex items-center gap-2">

                                            <Play size={17} />

                                            Bắt đầu thực hành

                                        </span>

                                        <ArrowRight size={18} />

                                    </Link>

                                </article>
                            )}

                            {/* ================================== */}
                            {/* NETWATCH CHALLENGE CARD            */}
                            {/* ================================== */}

                            {netWatchLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-slate-700
                                               bg-slate-900 p-5 text-slate-100
                                               shadow-sm transition-shadow
                                               hover:shadow-md"
                                >

                                    {/* Icon and difficulty */}
                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-sky-500/10 p-3">

                                            <Network
                                                size={24}
                                                className="text-sky-400"
                                            />

                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[netWatchLab.difficulty]}`}
                                        >
                                            {difficultyLabels[netWatchLab.difficulty]}
                                        </span>

                                    </div>

                                    {/* Challenge title */}
                                    <h3
                                        className="mt-4 text-lg font-semibold
                                                   text-slate-100"
                                    >
                                        {netWatchLab.title}
                                    </h3>

                                    {/* Challenge category */}
                                    <p
                                        className="mt-1 text-xs font-medium
                                                   text-sky-400"
                                    >
                                        Network Security · Traffic Analysis
                                    </p>

                                    {/* Challenge description */}
                                    <p
                                        className="mt-3 flex-1 text-sm
                                                   leading-relaxed
                                                   text-slate-400"
                                    >
                                        {netWatchLab.description}
                                    </p>

                                    {/* Challenge metadata */}
                                    <div
                                        className="mt-5 space-y-3 border-t
                                                   border-slate-700 pt-4"
                                    >

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Clock size={16} />

                                            {netWatchLab.estimatedMinutes} phút
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Trophy size={16} />

                                            {netWatchLab.maxScore} điểm tối đa
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Layers size={16} />

                                            {labTypeLabels[netWatchLab.labType]}
                                        </div>

                                    </div>

                                    {/* Start challenge */}
                                    <Link
                                        to={NETWATCH_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-sky-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white transition-colors
                                                   hover:bg-sky-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-sky-400"
                                    >

                                        <span className="flex items-center gap-2">

                                            <Play size={17} />

                                            Bắt đầu thực hành

                                        </span>

                                        <ArrowRight size={18} />

                                    </Link>

                                </article>
                            )}

                            {/* ================================== */}
                            {/* ROOTQUEST CHALLENGE CARD            */}
                            {/* ================================== */}

                            {rootQuestLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-slate-700
                                               bg-slate-900 p-5 text-slate-100
                                               shadow-sm transition-shadow
                                               hover:shadow-md"
                                >

                                    {/* Icon and difficulty */}
                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-emerald-500/10 p-3">

                                            <Terminal
                                                size={24}
                                                className="text-emerald-400"
                                            />

                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[rootQuestLab.difficulty]}`}
                                        >
                                            {difficultyLabels[rootQuestLab.difficulty]}
                                        </span>

                                    </div>

                                    {/* Challenge title */}
                                    <h3
                                        className="mt-4 text-lg font-semibold
                                                   text-slate-100"
                                    >
                                        {rootQuestLab.title}
                                    </h3>

                                    {/* Challenge category */}
                                    <p
                                        className="mt-1 text-xs font-medium
                                                   text-emerald-400"
                                    >
                                        Linux Security · Virtual Linux Workspace
                                    </p>

                                    {/* Challenge description */}
                                    <p
                                        className="mt-3 flex-1 text-sm
                                                   leading-relaxed
                                                   text-slate-400"
                                    >
                                        {rootQuestLab.description}
                                    </p>

                                    {/* Challenge metadata */}
                                    <div
                                        className="mt-5 space-y-3 border-t
                                                   border-slate-700 pt-4"
                                    >

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Clock size={16} />

                                            {rootQuestLab.estimatedMinutes} phút
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Trophy size={16} />

                                            {rootQuestLab.maxScore} điểm tối đa
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-300"
                                        >
                                            <Layers size={16} />

                                            {labTypeLabels[rootQuestLab.labType]}
                                        </div>

                                    </div>

                                    {/* Start challenge */}
                                    <Link
                                        to={ROOTQUEST_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-emerald-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white transition-colors
                                                   hover:bg-emerald-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-emerald-400"
                                    >

                                        <span className="flex items-center gap-2">

                                            <Play size={17} />

                                            Bắt đầu thực hành

                                        </span>

                                        <ArrowRight size={18} />

                                    </Link>

                                </article>
                            )}

                            {/* ================================== */}
                            {/* EDUVAULT CHALLENGE CARD             */}
                            {/* ================================== */}

                            {eduVaultLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-blue-200
                                               bg-white p-5 shadow-sm
                                               transition-shadow
                                               hover:shadow-md"
                                >

                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-blue-50 p-3">
                                            <Database
                                                size={24}
                                                className="text-blue-600"
                                            />
                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[eduVaultLab.difficulty]}`}
                                        >
                                            {difficultyLabels[eduVaultLab.difficulty]}
                                        </span>

                                    </div>

                                    <h3 className="mt-4 text-lg font-semibold text-slate-800">
                                        {eduVaultLab.title}
                                    </h3>

                                    <p className="mt-1 text-xs font-medium text-blue-600">
                                        Database Security - Academic Database
                                    </p>

                                    <p className="mt-3 flex-1 text-sm leading-relaxed text-slate-500">
                                        {eduVaultLab.description}
                                    </p>

                                    <div className="mt-4 rounded-lg border border-blue-100
                                                    bg-blue-50 p-3 text-xs
                                                    leading-relaxed text-blue-700">
                                        Virtual Academic Database
                                        <p className="mt-1">
                                            Synthetic Data - Read-only Workspace
                                        </p>
                                    </div>

                                    <div className="mt-5 space-y-3 border-t
                                                    border-slate-100 pt-4">

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Clock size={16} />
                                            {eduVaultLab.estimatedMinutes} phút
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Trophy size={16} />
                                            {eduVaultLab.maxScore} điểm tối đa
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Layers size={16} />
                                            {labTypeLabels[eduVaultLab.labType]}
                                        </div>

                                    </div>

                                    <Link
                                        to={EDUVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium
                                                   text-white transition-colors
                                                   hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >

                                        <span className="flex items-center gap-2">
                                            <Play size={17} />
                                            Bắt đầu / Tiếp tục
                                        </span>

                                        <ArrowRight size={18} />

                                    </Link>

                                    <Link
                                        to={`/practice-labs/labs/${encodeURIComponent(eduVaultLab.slug)}`}
                                        className="mt-3 text-center text-sm
                                                   font-medium text-blue-600
                                                   hover:text-blue-800"
                                    >
                                        Xem chi tiết bài thực hành
                                    </Link>

                                </article>
                            )}

                            {/* ================================== */}
                            {/* WINWALL CHALLENGE CARD             */}
                            {/* ================================== */}

                            {winWallLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-blue-200
                                               bg-white p-5 shadow-sm
                                               transition-shadow
                                               hover:shadow-md"
                                >
                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-blue-50 p-3">
                                            <Shield
                                                size={24}
                                                className="text-blue-600"
                                            />
                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[winWallLab.difficulty]}`}
                                        >
                                            {difficultyLabels[winWallLab.difficulty]}
                                        </span>

                                    </div>

                                    <h3 className="mt-4 text-lg font-semibold text-slate-800">
                                        {winWallLab.title}
                                    </h3>

                                    <p className="mt-1 text-xs font-medium text-blue-600">
                                        Windows Security - Firewall Challenge
                                    </p>

                                    <p className="mt-3 flex-1 text-sm leading-relaxed text-slate-500">
                                        {winWallLab.description}
                                    </p>

                                    <div className="mt-4 rounded-lg border
                                                    border-blue-100 bg-blue-50
                                                    p-3 text-xs text-blue-700">
                                        Virtual Windows Firewall

                                        <p className="mt-1">
                                            Firewall Profiles - Inbound Rules - Flag
                                        </p>
                                    </div>

                                    <div className="mt-5 space-y-3 border-t
                                                    border-slate-100 pt-4">

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Clock size={16} />
                                            {winWallLab.estimatedMinutes} phút
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Trophy size={16} />
                                            {winWallLab.maxScore} điểm tối đa
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Layers size={16} />
                                            {labTypeLabels[winWallLab.labType]}
                                        </div>

                                    </div>

                                    <Link
                                        to={WINWALL_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium text-white
                                                   transition-colors hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <span className="flex items-center gap-2">
                                            <Play size={17} />
                                            Bắt đầu / Tiếp tục
                                        </span>

                                        <ArrowRight size={18} />
                                    </Link>

                                    <Link
                                        to={`/practice-labs/labs/${encodeURIComponent(winWallLab.slug)}`}
                                        className="mt-3 text-center text-sm
                                                   font-medium text-blue-600
                                                   hover:text-blue-800"
                                    >
                                        Xem chi tiết bài thực hành
                                    </Link>

                                </article>
                            )}

                            {/* ================================== */}
                            {/* AESVAULT CHALLENGE CARD             */}
                            {/* ================================== */}

                            {aesVaultLab && (
                                <article
                                    className="flex flex-col rounded-xl
                                               border border-blue-200
                                               bg-white p-5 shadow-sm
                                               transition-shadow
                                               hover:shadow-md"
                                >
                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-blue-50 p-3">
                                            <LockKeyhole
                                                size={24}
                                                className="text-blue-600"
                                            />
                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[aesVaultLab.difficulty]}`}
                                        >
                                            {difficultyLabels[aesVaultLab.difficulty]}
                                        </span>

                                    </div>

                                    <h3 className="mt-4 text-lg font-semibold text-slate-800">
                                        {aesVaultLab.title}
                                    </h3>

                                    <p className="mt-1 text-xs font-medium text-blue-600">
                                        Cryptography - AES-128 Challenge
                                    </p>

                                    <p className="mt-3 flex-1 text-sm leading-relaxed text-slate-500">
                                        {aesVaultLab.description}
                                    </p>

                                    <div className="mt-4 rounded-lg border
                                                    border-blue-100 bg-blue-50
                                                    p-3 text-xs text-blue-700">
                                        AES-128 / CBC / PKCS#7

                                        <p className="mt-1">
                                            Encrypted Message - Recovery Clue - Flag
                                        </p>
                                    </div>

                                    <div className="mt-5 space-y-3 border-t
                                                    border-slate-100 pt-4">

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Clock size={16} />
                                            {aesVaultLab.estimatedMinutes} phút
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Trophy size={16} />
                                            {aesVaultLab.maxScore} điểm tối đa
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Layers size={16} />
                                            {labTypeLabels[aesVaultLab.labType]}
                                        </div>

                                    </div>

                                    <Link
                                        to={AESVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-blue-600 px-4 py-3
                                                   text-sm font-medium text-white
                                                   transition-colors hover:bg-blue-700
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-blue-600"
                                    >
                                        <span className="flex items-center gap-2">
                                            <Play size={17} />
                                            Bắt đầu / Tiếp tục
                                        </span>

                                        <ArrowRight size={18} />
                                    </Link>

                                    <Link
                                        to={`/practice-labs/labs/${encodeURIComponent(aesVaultLab.slug)}`}
                                        className="mt-3 text-center text-sm
                                                   font-medium text-blue-600
                                                   hover:text-blue-800"
                                    >
                                        Xem chi tiết bài thực hành
                                    </Link>

                                </article>
                            )}

                            {/* TLSVAULT CHALLENGE CARD */}
                            {tlsVaultLab && (
                                <article className="flex flex-col rounded-xl border border-indigo-200 bg-white p-5 shadow-sm transition-shadow hover:shadow-md">

                                    <div className="flex items-center justify-between gap-3">

                                        <div className="rounded-lg bg-indigo-50 p-3">
                                            <Shield
                                                size={26}
                                                className="text-indigo-600"
                                            />
                                        </div>

                                        <span className={`rounded-full px-3 py-1 text-xs font-medium ${difficultyStyles[tlsVaultLab.difficulty]}`}>
                                            {difficultyLabels[tlsVaultLab.difficulty]}
                                        </span>

                                    </div>

                                    <h3 className="mt-4 text-lg font-semibold text-slate-800">
                                        {tlsVaultLab.title}
                                    </h3>

                                    <p className="mt-1 text-xs font-medium text-indigo-600">
                                        Cryptography - Secure Communication
                                    </p>

                                    <p className="mt-3 flex-1 text-sm leading-relaxed text-slate-500">
                                        {tlsVaultLab.description}
                                    </p>

                                    <div className="mt-4 rounded-lg border border-indigo-100 bg-indigo-50 p-3">

                                        <p className="text-xs font-semibold text-indigo-700">
                                            Cryptography Investigation
                                        </p>

                                        <div className="mt-3 space-y-2 text-xs text-slate-700">
                                            {[
                                                '01 - HTTPS and TLS Analysis',
                                                '02 - RSA, AES and SHA-256',
                                                '03 - Certificate and Security Policy',
                                            ].map(item => (
                                                <div
                                                    key={item}
                                                    className="rounded-md bg-white px-3 py-2"
                                                >
                                                    {item}
                                                </div>
                                            ))}
                                        </div>

                                    </div>

                                    <div className="mt-4 grid grid-cols-3 gap-2 text-center">

                                        {[
                                            ['Missions', '3'],
                                            ['Mission Keys', '3'],
                                            ['Final Flag', '1'],
                                        ].map(([label, value]) => (
                                            <div
                                                key={label}
                                                className="rounded-lg border border-slate-200 bg-slate-50 p-2"
                                            >
                                                <p className="text-lg font-bold text-indigo-600">
                                                    {value}
                                                </p>

                                                <p className="text-xs text-slate-500">
                                                    {label}
                                                </p>
                                            </div>
                                        ))}

                                    </div>

                                    <div className="mt-5 space-y-3 border-t border-slate-100 pt-4">

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Clock size={16} />
                                            {tlsVaultLab.estimatedMinutes} minutes
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Trophy size={16} />
                                            {tlsVaultLab.maxScore} maximum points
                                        </div>

                                        <div className="flex items-center gap-2 text-sm text-slate-600">
                                            <Layers size={16} />
                                            {labTypeLabels[tlsVaultLab.labType]}
                                        </div>

                                    </div>

                                    <Link
                                        to={TLSVAULT_CHALLENGE_PATH}
                                        className="mt-5 flex items-center justify-between rounded-lg bg-indigo-600 px-4 py-3 text-sm font-medium text-white transition-colors hover:bg-indigo-700 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600"
                                    >
                                        <span className="flex items-center gap-2">
                                            <Play size={17} />
                                            Start / Continue
                                        </span>

                                        <ArrowRight size={18} />
                                    </Link>

                                    <Link
                                        to={`/practice-labs/labs/${encodeURIComponent(tlsVaultLab.slug)}`}
                                        className="mt-3 text-center text-sm font-medium text-indigo-600 hover:text-indigo-800"
                                    >
                                        View Lab Details
                                    </Link>

                                </article>
                            )}

                            {/* OSIVAULT CHALLENGE CARD */}
                            {osiVaultLab && (
                                <article className="flex flex-col rounded-xl border border-cyan-900 bg-slate-950 p-5 text-slate-100 shadow-sm md:col-span-2 xl:col-span-3">
                                    <div className="flex items-center justify-between gap-3">
                                        <div className="rounded-lg bg-cyan-500/10 p-3">
                                            <Layers size={28} className="text-cyan-300" />
                                        </div>
                                        <span className={`rounded-full px-3 py-1 text-xs font-medium ${difficultyStyles[osiVaultLab.difficulty]}`}>
                                            {difficultyLabels[osiVaultLab.difficulty]}
                                        </span>
                                    </div>
                                    <p className="mt-4 font-mono text-xs tracking-widest text-cyan-400">
                                        OPERATION LAST SIGNAL
                                    </p>
                                    <h3 className="mt-2 text-2xl font-bold text-white">
                                        {osiVaultLab.title}
                                    </h3>
                                    <p className="mt-1 text-sm text-cyan-300">
                                        Security Fundamentals · Beyond the Seven Layers
                                    </p>
                                    <p className="mt-3 flex-1 text-sm leading-relaxed text-slate-400">
                                        {osiVaultLab.description}
                                    </p>
                                    <div className="mt-5 grid grid-cols-2 gap-2 sm:grid-cols-4 lg:grid-cols-7">
                                        {['Physical', 'Data Link', 'Network', 'Transport', 'Session', 'Presentation', 'Application'].map((layer, index) => (
                                            <div key={layer} className="rounded-lg border border-cyan-900/60 bg-slate-900 p-3 text-center">
                                                <p className="font-mono text-xs text-cyan-400">L{index + 1}</p>
                                                <p className="mt-2 text-xs text-slate-300">{layer}</p>
                                            </div>
                                        ))}
                                    </div>
                                    <div className="mt-5 grid grid-cols-2 gap-3 sm:grid-cols-4">
                                        {[
                                            ['OSI Layers', '7'],
                                            ['Missions', '21'],
                                            ['Layer Keys', '7'],
                                            ['Final Phases', '3'],
                                        ].map(([label, value]) => (
                                            <div key={label} className="rounded-lg border border-slate-800 bg-slate-900 p-3">
                                                <p className="font-mono text-xl font-bold text-cyan-300">{value}</p>
                                                <p className="mt-1 text-xs text-slate-400">{label}</p>
                                            </div>
                                        ))}
                                    </div>
                                    <div className="mt-5 flex flex-wrap gap-4 border-t border-slate-800 pt-4 text-sm text-slate-300">
                                        <span className="flex items-center gap-2">
                                            <Clock size={16} />
                                            {osiVaultLab.estimatedMinutes} phút
                                        </span>
                                        <span className="flex items-center gap-2">
                                            <Trophy size={16} />
                                            {osiVaultLab.maxScore} điểm tối đa
                                        </span>
                                        <span className="flex items-center gap-2">
                                            <Shield size={16} />
                                            {labTypeLabels[osiVaultLab.labType]}
                                        </span>
                                    </div>
                                    <div className="mt-5 flex flex-wrap gap-3">
                                        <Link
                                            to={OSIVAULT_CHALLENGE_PATH}
                                            className="inline-flex items-center gap-2 rounded-lg bg-cyan-700 px-4 py-3 text-sm font-medium text-white hover:bg-cyan-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cyan-400"
                                        >
                                            <Play size={17} />
                                            Bắt đầu / Tiếp tục
                                            <ArrowRight size={18} />
                                        </Link>
                                        <Link
                                            to={`/practice-labs/labs/${encodeURIComponent(osiVaultLab.slug)}`}
                                            className="inline-flex items-center gap-2 rounded-lg border border-slate-700 px-4 py-3 text-sm font-medium text-slate-300 hover:bg-slate-800"
                                        >
                                            <BookOpen size={17} />
                                            Xem chi tiết bài thực hành
                                        </Link>
                                    </div>
                                </article>
                            )}

                            {/* ================================== */}
                            {/* OTHER PRACTICE LAB CARDS           */}
                            {/* ================================== */}

                            {otherLabs.map(lab => (
                                <article
                                    key={lab.id}
                                    className="flex flex-col rounded-xl
                                               border border-slate-200
                                               bg-white p-5 shadow-sm
                                               transition-shadow hover:shadow-md"
                                >

                                    <div className="flex items-center justify-between">

                                        <div className="rounded-lg bg-blue-50 p-3">

                                            <BookOpen
                                                size={24}
                                                className="text-blue-600"
                                            />

                                        </div>

                                        <span
                                            className={`rounded-full px-3 py-1
                                                text-xs font-medium
                                                ${difficultyStyles[lab.difficulty]}`}
                                        >
                                            {difficultyLabels[lab.difficulty]}
                                        </span>

                                    </div>

                                    <h3
                                        className="mt-4 text-lg font-semibold
                                                   text-slate-800"
                                    >
                                        {lab.title}
                                    </h3>

                                    <p
                                        className="mt-2 flex-1 text-sm
                                                   leading-relaxed text-slate-500"
                                    >
                                        {lab.description}
                                    </p>

                                    <div
                                        className="mt-5 space-y-3 border-t
                                                   border-slate-100 pt-4"
                                    >

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Clock size={16} />

                                            {lab.estimatedMinutes} phút
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Trophy size={16} />

                                            {lab.maxScore} điểm tối đa
                                        </div>

                                        <div
                                            className="flex items-center gap-2
                                                       text-sm text-slate-600"
                                        >
                                            <Layers size={16} />

                                            {labTypeLabels[lab.labType]}
                                        </div>

                                    </div>

                                    {/* Lab detail navigation */}
                                    <Link
                                        to={`/practice-labs/labs/${encodeURIComponent(lab.slug)}`}
                                        className="mt-5 flex items-center
                                                   justify-between rounded-lg
                                                   bg-cyan-50 px-4 py-3
                                                   text-sm font-medium
                                                   text-cyan-700
                                                   transition-colors
                                                   hover:bg-cyan-100
                                                   focus-visible:outline-2
                                                   focus-visible:outline-offset-2
                                                   focus-visible:outline-cyan-600"
                                    >
                                        Xem bài thực hành

                                        <ArrowRight size={18} />

                                    </Link>

                                </article>
                            ))}

                        </div>
                    )}

                </section>
            )}

        </div>
    )
}

export default PracticeLabCatalogPage
