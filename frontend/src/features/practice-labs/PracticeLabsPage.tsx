import {
    BookOpen,
    Globe,
    Network,
    Terminal,
    Database,
    Monitor,
    LockKeyhole,
    Shield,
} from 'lucide-react'

const categories = [
    {
        id: 'web-security',
        name: 'Web Security',
        description: 'Tìm hiểu bảo mật ứng dụng web và xử lý dữ liệu đầu vào.',
        icon: Globe,
    },
    {
        id: 'network-security',
        name: 'Network Security',
        description: 'Tìm hiểu giao thức mạng và phân tích lưu lượng.',
        icon: Network,
    },
    {
        id: 'linux-security',
        name: 'Linux Security',
        description: 'Tìm hiểu bảo mật và quản trị hệ thống Linux.',
        icon: Terminal,
    },
    {
        id: 'database-security',
        name: 'Database Security',
        description: 'Tìm hiểu bảo mật cơ sở dữ liệu và truy vấn SQL.',
        icon: Database,
    },
    {
        id: 'windows-security',
        name: 'Windows Security',
        description: 'Tìm hiểu bảo mật hệ điều hành Windows.',
        icon: Monitor,
    },
    {
        id: 'cryptography',
        name: 'Cryptography',
        description: 'Tìm hiểu mã hóa, hàm băm và bảo vệ dữ liệu.',
        icon: LockKeyhole,
    },
    {
        id: 'security-fundamentals',
        name: 'Security Fundamentals',
        description: 'Xây dựng kiến thức nền tảng về an ninh mạng.',
        icon: Shield,
    },
]

function PracticeLabsPage() {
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
                    <BookOpen className="h-10 w-10 text-cyan-400" />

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
                <h2 className="mb-4 text-lg font-semibold text-slate-800">
                    Danh mục thực hành
                </h2>

                <div className="grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3">
                    {categories.map((category) => {
                        const Icon = category.icon

                        return (
                            <article
                                key={category.id}
                                className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
                            >
                                <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-lg bg-cyan-50">
                                    <Icon className="h-6 w-6 text-cyan-600" />
                                </div>

                                <h3 className="font-semibold text-slate-800">
                                    {category.name}
                                </h3>

                                <p className="mt-2 text-sm leading-relaxed text-slate-500">
                                    {category.description}
                                </p>

                                <div className="mt-5 border-t border-slate-100 pt-4">
                                    <span className="text-xs font-medium text-slate-500">
                                        Chưa có bài tập
                                    </span>
                                </div>
                            </article>
                        )
                    })}
                </div>
            </section>
        </div>
    )
}

export default PracticeLabsPage