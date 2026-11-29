import {
    Search,
    X,
    SlidersHorizontal,
} from 'lucide-react'

interface ProductSearchProps {
    query: string
    selectedCategory: string
    categories: string[]
    resultCount: number
    totalCount: number
    onQueryChange: (query: string) => void
    onCategoryChange: (category: string) => void
}

function ProductSearch({
                           query,
                           selectedCategory,
                           categories,
                           resultCount,
                           totalCount,
                           onQueryChange,
                           onCategoryChange,
                       }: ProductSearchProps) {

    function handleReset() {
        onQueryChange('')
        onCategoryChange('ALL')
    }

    const hasFilters =
        query.length > 0 ||
        selectedCategory !== 'ALL'

    return (
        <div className="space-y-5">

            {/* Store hero */}
            <section
                className="rounded-xl bg-linear-to-r
                           from-blue-700 to-blue-500
                           px-6 py-10 text-white md:px-10"
            >
                <p className="text-sm font-medium text-blue-100">
                    TECHSTORE
                </p>

                <h2 className="mt-3 text-3xl font-bold md:text-4xl">
                    Find your next device.
                </h2>

                <p className="mt-3 max-w-xl text-sm
                              leading-relaxed text-blue-100">
                    Explore our collection of technology products,
                    accessories, networking equipment and
                    security devices.
                </p>

                {/* Search input */}
                <div className="relative mt-6 max-w-2xl">

                    <Search
                        size={21}
                        className="pointer-events-none absolute
                                   left-4 top-1/2 -translate-y-1/2
                                   text-slate-400"
                    />

                    <input
                        type="search"
                        aria-label="Search products"
                        value={query}
                        maxLength={200}
                        onChange={event =>
                            onQueryChange(event.target.value)
                        }
                        placeholder="Search for products..."
                        className="w-full rounded-lg border
                                   border-transparent bg-white
                                   py-3.5 pl-12 pr-12
                                   text-sm text-slate-800
                                   placeholder:text-slate-400
                                   outline-none
                                   focus:ring-2 focus:ring-blue-300
                                   [&::-webkit-search-cancel-button]:hidden"
                    />

                    {query.length > 0 && (
                        <button
                            type="button"
                            aria-label="Clear search"
                            onClick={() => onQueryChange('')}
                            className="absolute right-3 top-1/2
                                       -translate-y-1/2 rounded-md
                                       p-1.5 text-slate-400
                                       hover:bg-slate-100
                                       hover:text-slate-700"
                        >
                            <X size={18} />
                        </button>
                    )}

                </div>
            </section>

            {/* Product filters */}
            <section
                className="rounded-xl border border-slate-200
                           bg-white p-5"
            >
                <div className="flex flex-col gap-4
                                lg:flex-row lg:items-center
                                lg:justify-between">

                    <div className="flex flex-wrap items-center gap-2">

                        <div className="mr-2 flex items-center
                                        gap-2 text-sm
                                        font-medium text-slate-600">

                            <SlidersHorizontal size={17} />

                            Categories
                        </div>

                        {/* All categories */}
                        <button
                            type="button"
                            aria-pressed={selectedCategory === 'ALL'}
                            onClick={() => onCategoryChange('ALL')}
                            className={`rounded-lg px-4 py-2
                                        text-sm font-medium
                                        transition-colors
                                ${
                                selectedCategory === 'ALL'
                                    ? 'bg-blue-600 text-white'
                                    : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                            }`}
                        >
                            All
                        </button>

                        {/* Dynamic categories */}
                        {categories.map(category => (
                            <button
                                key={category}
                                type="button"
                                aria-pressed={
                                    selectedCategory === category
                                }
                                onClick={() =>
                                    onCategoryChange(category)
                                }
                                className={`rounded-lg px-4 py-2
                                            text-sm font-medium
                                            transition-colors
                                    ${
                                    selectedCategory === category
                                        ? 'bg-blue-600 text-white'
                                        : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
                                }`}
                            >
                                {category}
                            </button>
                        ))}

                    </div>

                    {hasFilters && (
                        <button
                            type="button"
                            onClick={handleReset}
                            className="inline-flex items-center
                                       gap-2 self-start text-sm
                                       font-medium text-blue-600
                                       hover:text-blue-800
                                       lg:self-auto"
                        >
                            <X size={16} />

                            Clear filters
                        </button>
                    )}

                </div>
            </section>

            {/* Search results summary */}
            <section
                aria-live="polite"
                className="flex flex-wrap items-center
                           justify-between gap-3"
            >
                <div className="min-w-0">

                    {query.trim() ? (
                        <h3 className="break-all text-lg
                                       font-semibold text-slate-800">

                            Results for: "{query}"

                        </h3>
                    ) : (
                        <h3 className="text-lg font-semibold
                                       text-slate-800">

                            {selectedCategory === 'ALL'
                                ? 'All Products'
                                : selectedCategory}

                        </h3>
                    )}

                    <p className="mt-1 text-sm text-slate-500">
                        Showing {resultCount} of {totalCount} products
                    </p>

                </div>

                <span className="rounded-full bg-blue-50
                                 px-3 py-1 text-xs
                                 font-medium text-blue-700">

                    Product Catalog

                </span>
            </section>

        </div>
    )
}

export default ProductSearch