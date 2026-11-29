import {
    Keyboard,
    Mouse,
    KeyRound,
    Network,
    Router,
    HardDrive,
    Package,
    ArrowRight,
    CheckCircle2,
    XCircle,
} from 'lucide-react'

import type { LucideIcon } from 'lucide-react'
import type { Product } from '../xss.types'

interface ProductCardProps {
    product: Product
    onViewDetails: (product: Product) => void
}

// ==================================================
// PRODUCT ICONS
// ==================================================

const productIcons: Record<string, LucideIcon> = {
    P001: Keyboard,
    P002: Mouse,
    P003: KeyRound,
    P004: Network,
    P005: Router,
    P006: HardDrive,
}

// ==================================================
// CATEGORY STYLES
// ==================================================

const categoryStyles: Record<string, string> = {
    Accessories: 'bg-blue-50 text-blue-700',
    Security: 'bg-violet-50 text-violet-700',
    Networking: 'bg-cyan-50 text-cyan-700',
    Storage: 'bg-amber-50 text-amber-700',
}

const priceFormatter = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
})

// ==================================================
// PRODUCT CARD
// ==================================================

function ProductCard({
                         product,
                         onViewDetails,
                     }: ProductCardProps) {

    const ProductIcon =
        productIcons[product.id] ?? Package

    const categoryStyle =
        categoryStyles[product.category] ??
        'bg-slate-100 text-slate-600'

    return (
        <article
            className="group flex h-full flex-col
                       overflow-hidden rounded-xl
                       border border-slate-200
                       bg-white shadow-sm
                       transition-all duration-200
                       hover:border-blue-300
                       hover:shadow-md"
        >

            {/* Product illustration */}
            <div
                className="relative flex h-44 items-center
                           justify-center bg-linear-to-br
                           from-slate-50 to-blue-50"
            >

                <ProductIcon
                    size={76}
                    strokeWidth={1.4}
                    aria-hidden="true"
                    className="text-blue-500
                               transition-transform duration-200
                               group-hover:scale-110"
                />

                {/* Product ID */}
                <span
                    className="absolute left-3 top-3
                               rounded-md border
                               border-slate-200 bg-white
                               px-2 py-1 font-mono
                               text-xs text-slate-500"
                >
                    {product.id}
                </span>

                {/* Availability */}
                <span
                    className={`absolute right-3 top-3
                                inline-flex items-center
                                gap-1.5 rounded-full
                                px-2.5 py-1 text-xs
                                font-medium
                        ${
                        product.inStock
                            ? 'bg-green-100 text-green-700'
                            : 'bg-red-100 text-red-700'
                    }`}
                >
                    {product.inStock ? (
                        <>
                            <CheckCircle2 size={13} />
                            In Stock
                        </>
                    ) : (
                        <>
                            <XCircle size={13} />
                            Out of Stock
                        </>
                    )}
                </span>

            </div>

            {/* Product information */}
            <div className="flex flex-1 flex-col p-5">

                {/* Category */}
                <span
                    className={`self-start rounded-full
                                px-2.5 py-1 text-xs
                                font-medium ${categoryStyle}`}
                >
                    {product.category}
                </span>

                {/* Product name */}
                <h3
                    className="mt-3 text-lg font-semibold
                               text-slate-800"
                >
                    {product.name}
                </h3>

                {/* Description */}
                <p
                    className="mt-2 line-clamp-2
                               text-sm leading-relaxed
                               text-slate-500"
                >
                    {product.description}
                </p>

                {/* Price and details */}
                <div className="mt-auto pt-5">

                    <div
                        className="flex items-center
                                   justify-between gap-3
                                   border-t border-slate-100
                                   pt-4"
                    >

                        <div>
                            <p className="text-xs text-slate-400">
                                Price
                            </p>

                            <p
                                className="mt-1 text-xl
                                           font-bold text-slate-900"
                            >
                                {priceFormatter.format(product.price)}
                            </p>
                        </div>

                        <button
                            type="button"
                            aria-label={`View details for ${product.name}`}
                            onClick={() => onViewDetails(product)}
                            className="inline-flex items-center
                                       gap-2 rounded-lg
                                       bg-blue-600 px-4 py-2.5
                                       text-sm font-medium
                                       text-white transition-colors
                                       hover:bg-blue-700
                                       focus-visible:outline-2
                                       focus-visible:outline-offset-2
                                       focus-visible:outline-blue-600"
                        >
                            View Details

                            <ArrowRight size={16} />
                        </button>

                    </div>

                </div>

            </div>

        </article>
    )
}

export default ProductCard