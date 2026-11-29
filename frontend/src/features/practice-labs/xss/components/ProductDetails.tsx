import { useEffect, useRef } from 'react'

import {
    X,
    Package,
    CheckCircle2,
    XCircle,
    Tag,
    Hash,
    ArrowLeft,
    Info,
} from 'lucide-react'

import type { Product } from '../xss.types'

interface ProductDetailsProps {
    product: Product
    onClose: () => void
}

const priceFormatter = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
})

function ProductDetails({
                            product,
                            onClose,
                        }: ProductDetailsProps) {

    const dialogRef = useRef<HTMLDialogElement>(null)

    useEffect(() => {
        const dialog = dialogRef.current

        if (dialog && !dialog.open) {
            dialog.showModal()
        }

        return () => {
            if (dialog?.open) {
                dialog.close()
            }
        }
    }, [])

    return (
        <dialog
            ref={dialogRef}
            aria-labelledby="product-details-title"
            onCancel={event => {
                event.preventDefault()
                onClose()
            }}
            onClick={event => {
                if (event.target === event.currentTarget) {
                    onClose()
                }
            }}
            className="fixed inset-0 m-auto
                       max-h-[90vh] w-[calc(100%-2rem)]
                       max-w-3xl overflow-y-auto
                       rounded-2xl border-0 bg-white
                       p-0 shadow-2xl
                       backdrop:bg-slate-900/60"
        >

            <div className="bg-white">

                {/* Dialog header */}
                <header
                    className="flex items-center
                               justify-between gap-4
                               border-b border-slate-200
                               px-6 py-4"
                >
                    <div className="flex items-center gap-3">

                        <div className="rounded-lg bg-blue-50 p-2">
                            <Package
                                size={22}
                                className="text-blue-600"
                            />
                        </div>

                        <div>
                            <h2
                                id="product-details-title"
                                className="font-semibold text-slate-800"
                            >
                                Product Details
                            </h2>

                            <p className="text-xs text-slate-500">
                                TechStore Product Catalog
                            </p>
                        </div>

                    </div>

                    <button
                        type="button"
                        aria-label="Close product details"
                        onClick={onClose}
                        className="rounded-lg p-2
                                   text-slate-500
                                   hover:bg-slate-100
                                   hover:text-slate-800"
                    >
                        <X size={22} />
                    </button>

                </header>

                {/* Product content */}
                <div className="grid gap-6 p-6 md:grid-cols-2">

                    {/* Product illustration */}
                    <div
                        className="flex min-h-64 flex-col
                                   items-center justify-center
                                   rounded-xl bg-linear-to-br
                                   from-slate-50 to-blue-100
                                   p-8"
                    >
                        <Package
                            size={112}
                            strokeWidth={1.2}
                            aria-hidden="true"
                            className="text-blue-500"
                        />

                        <span
                            className="mt-5 rounded-lg
                                       bg-white px-3 py-1.5
                                       font-mono text-xs
                                       text-slate-500"
                        >
                            {product.id}
                        </span>
                    </div>

                    {/* Product information */}
                    <div className="min-w-0">

                        <span
                            className="inline-flex rounded-full
                                       bg-blue-50 px-3 py-1
                                       text-xs font-medium
                                       text-blue-700"
                        >
                            {product.category}
                        </span>

                        <h3
                            className="mt-3 break-words
                                       text-2xl font-bold
                                       text-slate-900"
                        >
                            {product.name}
                        </h3>

                        {/* Price */}
                        <p
                            className="mt-4 text-3xl
                                       font-bold text-blue-600"
                        >
                            {priceFormatter.format(product.price)}
                        </p>

                        {/* Availability */}
                        <div className="mt-4">

                            {product.inStock ? (
                                <span
                                    className="inline-flex items-center
                                               gap-2 rounded-lg
                                               bg-green-50 px-3 py-2
                                               text-sm font-medium
                                               text-green-700"
                                >
                                    <CheckCircle2 size={18} />

                                    In Stock
                                </span>
                            ) : (
                                <span
                                    className="inline-flex items-center
                                               gap-2 rounded-lg
                                               bg-red-50 px-3 py-2
                                               text-sm font-medium
                                               text-red-700"
                                >
                                    <XCircle size={18} />

                                    Out of Stock
                                </span>
                            )}

                        </div>

                        {/* Description */}
                        <div
                            className="mt-5 border-t
                                       border-slate-200 pt-5"
                        >
                            <h4
                                className="text-sm font-semibold
                                           text-slate-800"
                            >
                                Description
                            </h4>

                            <p
                                className="mt-2 whitespace-pre-wrap
                                           break-words text-sm
                                           leading-relaxed
                                           text-slate-600"
                            >
                                {product.description}
                            </p>
                        </div>

                    </div>

                </div>

                {/* Product specifications */}
                <section className="px-6 pb-6">

                    <h3
                        className="mb-4 text-base
                                   font-semibold text-slate-800"
                    >
                        Product Information
                    </h3>

                    <div
                        className="divide-y divide-slate-200
                                   overflow-hidden rounded-xl
                                   border border-slate-200"
                    >

                        <div
                            className="flex items-center
                                       justify-between gap-4
                                       bg-slate-50 px-4 py-3"
                        >
                            <span
                                className="flex items-center
                                           gap-2 text-sm
                                           text-slate-500"
                            >
                                <Hash size={16} />

                                Product ID
                            </span>

                            <span
                                className="font-mono text-sm
                                           font-medium text-slate-800"
                            >
                                {product.id}
                            </span>
                        </div>

                        <div
                            className="flex items-center
                                       justify-between gap-4
                                       px-4 py-3"
                        >
                            <span
                                className="flex items-center
                                           gap-2 text-sm
                                           text-slate-500"
                            >
                                <Tag size={16} />

                                Category
                            </span>

                            <span
                                className="text-sm font-medium
                                           text-slate-800"
                            >
                                {product.category}
                            </span>
                        </div>

                        <div
                            className="flex items-center
                                       justify-between gap-4
                                       bg-slate-50 px-4 py-3"
                        >
                            <span
                                className="flex items-center
                                           gap-2 text-sm
                                           text-slate-500"
                            >
                                <Package size={16} />

                                Availability
                            </span>

                            <span
                                className={`text-sm font-medium
                                    ${
                                    product.inStock
                                        ? 'text-green-700'
                                        : 'text-red-700'
                                }`}
                            >
                                {product.inStock
                                    ? 'In Stock'
                                    : 'Out of Stock'}
                            </span>
                        </div>

                    </div>

                    {/* Training environment notice */}
                    <div
                        className="mt-4 flex items-start gap-3
                                   rounded-lg border
                                   border-blue-100 bg-blue-50 p-4"
                    >
                        <Info
                            size={18}
                            className="mt-0.5 shrink-0 text-blue-600"
                        />

                        <p
                            className="text-xs leading-relaxed
                                       text-blue-700"
                        >
                            TechStore is a simulated product catalog
                            created for cybersecurity training.
                            Products are not available for purchase.
                        </p>
                    </div>

                </section>

                {/* Dialog footer */}
                <footer
                    className="flex justify-end
                               border-t border-slate-200
                               bg-slate-50 px-6 py-4"
                >
                    <button
                        type="button"
                        onClick={onClose}
                        className="inline-flex items-center
                                   justify-center gap-2
                                   rounded-lg bg-blue-600
                                   px-5 py-2.5 text-sm
                                   font-medium text-white
                                   transition-colors
                                   hover:bg-blue-700"
                    >
                        <ArrowLeft size={17} />

                        Back to Store
                    </button>
                </footer>

            </div>

        </dialog>
    )
}

export default ProductDetails