import { useEffect, useState } from 'react'
import { Link } from 'react-router'

import {
    BookOpen,
    Globe,
    Network,
    Terminal,
    Database,
    Monitor,
    LockKeyhole,
    Shield,
    Loader2,
    AlertCircle,
    RefreshCw,
    FolderOpen,
    ArrowRight,
    type LucideIcon,
} from 'lucide-react'

import { practiceService } from '../../services/practiceService'

import type { PracticeCategory } from './practice.types'

const categoryIcons: Record<string, LucideIcon> = {
    Globe,
    Network,
    Terminal,
    Database,
    Monitor,
    LockKeyhole,
    Shield,
}

function PracticeLabsPage() {
    const [categories, setCategories] =
        useState<PracticeCategory[]>([])

    const [loading, setLoading] = useState(true)

    const [error, setError] = useState<string | null>(null)

    const [retryCount, setRetryCount] = useState(0)

    useEffect(() => {
        let active = true

        async function loadCategories() {
            setLoading(true)
            setError(null)

            try {
                const data =
                    await practiceService.getCategories()

                if (active) {
                    setCategories(data)
                }
            } catch {
                if (active) {
                    setError(
                        'Không thể tải danh mục thực hành. Vui lòng thử lại.',
                    )
                }
            } finally {
                if (active) {
                    setLoading(false)
                }
            }
        }

        void loadCategories()

        return () => {
            active = false
        }
    }, [retryCount])

    return (
        <div className="space-y-6">

            {/* Page header */}
            <div>
                <h1 className="text-2xl font-bold text-slate-800">
                    Practice Labs
                </h1>

                <p className="mt-1 text-sm text-slate-500">
                    Không gian tự học và luyện tập kỹ năng an ninh mạng.
                </p>
            </div>

            {/* Introduction */}
            <div className="rounded-xl bg-slate-900 p-6 text-white">
                <div className="flex items-center gap-4">
                    <BookOpen
                        className="h-10 w-10 shrink-0 text-cyan-400"
                    />

                    <div>
                        <h2 className="text-xl font-semibold">
                            Khám phá và thực hành
                        </h2>

                        <p className="mt-2 text-sm text-slate-300">
                            Lựa chọn chủ đề phù hợp để học tập
                            và rèn luyện kỹ năng trong môi trường
                            thực hành có kiểm soát.
                        </p>
                    </div>
                </div>
            </div>

            {/* Categories */}
            <section>
                <div className="mb-4 flex items-center justify-between">
                    <h2 className="text-lg font-semibold text-slate-800">
                        Danh mục thực hành
                    </h2>

                    {!loading && !error && (
                        <span className="text-sm text-slate-500">
                            {categories.length} danh mục
                        </span>
                    )}
                </div>

                {/* Loading */}
                {loading && (
                    <div
                        role="status"
                        className="flex flex-col items-center
                                   justify-center rounded-xl border
                                   border-slate-200 bg-white py-16"
                    >
                        <Loader2
                            className="mb-3 h-8 w-8 animate-spin
                                       text-cyan-600"
                        />

                        <p className="text-sm text-slate-500">
                            Đang tải danh mục thực hành...
                        </p>
                    </div>
                )}

                {/* Error */}
                {!loading && error && (
                    <div
                        role="alert"
                        className="flex flex-col items-center
                                   justify-center rounded-xl border
                                   border-red-200 bg-red-50 px-6 py-12"
                    >
                        <AlertCircle
                            className="mb-3 h-8 w-8 text-red-500"
                        />

                        <p className="text-center text-sm text-red-700">
                            {error}
                        </p>

                        <button
                            type="button"
                            onClick={() =>
                                setRetryCount(
                                    previous => previous + 1
                                )
                            }
                            className="mt-4 inline-flex items-center
                                       gap-2 rounded-lg bg-white
                                       px-4 py-2 text-sm font-medium
                                       text-red-700 shadow-sm
                                       hover:bg-red-100"
                        >
                            <RefreshCw className="h-4 w-4" />
                            Thử lại
                        </button>
                    </div>
                )}

                {/* Empty state */}
                {!loading && !error && categories.length === 0 && (
                    <div
                        className="flex flex-col items-center
                                   justify-center rounded-xl border
                                   border-slate-200 bg-white py-16"
                    >
                        <FolderOpen
                            className="mb-3 h-10 w-10 text-slate-400"
                        />

                        <h3 className="font-medium text-slate-700">
                            Chưa có danh mục thực hành
                        </h3>

                        <p className="mt-1 text-sm text-slate-500">
                            Các danh mục sẽ được hiển thị khi có sẵn.
                        </p>
                    </div>
                )}

                {/* Category grid */}
                {!loading && !error && categories.length > 0 && (
                    <div
                        className="grid grid-cols-1 gap-5
                                   md:grid-cols-2 xl:grid-cols-3"
                    >
                        {categories.map(category => {
                            const Icon =
                                categoryIcons[category.icon ?? ''] ??
                                BookOpen

                            return (
                                <Link
                                    key={category.id}
                                    to={`/practice-labs/categories/${encodeURIComponent(category.slug)}`}
                                    className="group flex h-full flex-col
                                               rounded-xl border
                                               border-slate-200 bg-white
                                               p-5 shadow-sm transition-all
                                               hover:border-cyan-400
                                               hover:shadow-md
                                               focus-visible:outline-2
                                               focus-visible:outline-offset-2
                                               focus-visible:outline-cyan-600"
                                >
                                    {/* Category icon */}
                                    <div
                                        className="mb-4 flex h-12 w-12
                                                   items-center justify-center
                                                   rounded-lg bg-cyan-50
                                                   transition-colors
                                                   group-hover:bg-cyan-100"
                                    >
                                        <Icon
                                            className="h-6 w-6 text-cyan-600"
                                        />
                                    </div>

                                    {/* Category name */}
                                    <h3
                                        className="font-semibold
                                                   text-slate-800
                                                   transition-colors
                                                   group-hover:text-cyan-700"
                                    >
                                        {category.name}
                                    </h3>

                                    {/* Category description */}
                                    <p
                                        className="mt-2 flex-1 text-sm
                                                   leading-relaxed
                                                   text-slate-500"
                                    >
                                        {category.description ||
                                            'Chưa có mô tả.'}
                                    </p>

                                    {/* Category navigation */}
                                    <div
                                        className="mt-5 flex items-center
                                                   justify-between
                                                   border-t border-slate-100
                                                   pt-4"
                                    >
                                        <span
                                            className="text-sm font-medium
                                                       text-cyan-700"
                                        >
                                            Xem bài tập
                                        </span>

                                        <ArrowRight
                                            className="h-4 w-4
                                                       text-cyan-600
                                                       transition-transform
                                                       group-hover:translate-x-1"
                                        />
                                    </div>
                                </Link>
                            )
                        })}
                    </div>
                )}
            </section>
        </div>
    )
}

export default PracticeLabsPage