import { AlertCircle, RefreshCw } from 'lucide-react'

interface Props {
    message: string
    onRetry: () => void
}

export default function SessionErrorState({
    message,
    onRetry,
}: Props) {
    return (
        <section
            role="alert"
            className="rounded-xl border border-red-200 bg-red-50 p-6"
        >
            <div className="flex items-center gap-2 font-semibold text-red-700">
                <AlertCircle size={20} />
                Session unavailable
            </div>

            <p className="mt-2 text-sm text-red-600">
                {message}
            </p>

            <button
                type="button"
                onClick={onRetry}
                className="mt-4 inline-flex items-center gap-2 rounded-lg border border-red-200 bg-white px-4 py-2 text-sm font-medium text-red-700"
            >
                <RefreshCw size={15} />
                Retry
            </button>
        </section>
    )
}
