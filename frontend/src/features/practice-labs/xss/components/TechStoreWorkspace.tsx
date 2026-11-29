import { useMemo, useRef, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    Store,
    Activity,
    FileCode,
    FileText,
    ShieldCheck,
    Target,
    Trophy,
    RotateCcw,
    Clock,
    CheckCircle2,
    Flag,
    Info,
    PackageSearch,
} from 'lucide-react'

import { practiceService } from '../../../../services/practiceService'

import ProductSearch from './ProductSearch'
import ProductCard from './ProductCard'
import ProductDetails from './ProductDetails'
import HttpInspector from './HttpInspector'
import SourceViewer from './SourceViewer'
import IncidentReports from './IncidentReports'
import InvestigationPanel from './InvestigationPanel'
import ChallengeHints from './ChallengeHints'
import FlagSubmission from './FlagSubmission'
import ChallengeWriteup from './ChallengeWriteup'

import type {
    Product,
    TechStoreResponse,
    TechStoreTab,
    ChallengeStatus,
    ChallengeHint,
    InvestigationRequest,
    InvestigationResponse,
    FlagSubmissionRequest,
    FlagSubmissionResponse,
} from '../xss.types'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface TechStoreWorkspaceProps {
    challenge: TechStoreResponse
    maxScore: number
    estimatedMinutes: number
}

// ==================================================
// WORKSPACE CONFIGURATION
// ==================================================

const TOTAL_HINTS = 3

const workspaceTabs = [
    {
        id: 'STORE',
        label: 'Store',
        icon: Store,
    },
    {
        id: 'HTTP_INSPECTOR',
        label: 'HTTP Inspector',
        icon: Activity,
    },
    {
        id: 'SOURCE_VIEWER',
        label: 'Source Viewer',
        icon: FileCode,
    },
    {
        id: 'INCIDENT_REPORTS',
        label: 'Incident Reports',
        icon: FileText,
    },
] as const

const challengeStatusConfig: Record<
    ChallengeStatus,
    {
        label: string
        className: string
    }
> = {
    NOT_STARTED: {
        label: 'Not Started',
        className: 'bg-slate-100 text-slate-600',
    },
    IN_PROGRESS: {
        label: 'In Progress',
        className: 'bg-blue-100 text-blue-700',
    },
    FLAG_UNLOCKED: {
        label: 'Flag Unlocked',
        className: 'bg-amber-100 text-amber-700',
    },
    COMPLETED: {
        label: 'Completed',
        className: 'bg-green-100 text-green-700',
    },
}

// ==================================================
// API ERROR HANDLING
// ==================================================

function getErrorMessage(
    error: unknown,
    fallback: string
): string {

    if (isAxiosError(error)) {

        const message = error.response?.data?.message

        if (typeof message === 'string' && message.trim()) {
            return message
        }
    }

    return fallback
}

// ==================================================
// TECHSTORE WORKSPACE
// ==================================================

function TechStoreWorkspace({
                                challenge,
                                maxScore,
                                estimatedMinutes,
                            }: TechStoreWorkspaceProps) {

    // ==================================================
    // CHALLENGE STATE
    // ==================================================

    const [challengeStatus, setChallengeStatus] =
        useState<ChallengeStatus>('NOT_STARTED')

    const [activeTab, setActiveTab] =
        useState<TechStoreTab>('STORE')

    const [resetVersion, setResetVersion] =
        useState(0)

    // Synchronous request lock.
    const requestLock = useRef(false)

    // ==================================================
    // STORE STATE
    // ==================================================

    const [query, setQuery] =
        useState('')

    const [selectedCategory, setSelectedCategory] =
        useState('ALL')

    const [selectedProduct, setSelectedProduct] =
        useState<Product | null>(null)

    // ==================================================
    // EVIDENCE STATE
    // ==================================================

    const [
        selectedIncidentReportId,
        setSelectedIncidentReportId,
    ] = useState('')

    const [
        selectedHttpRecordId,
        setSelectedHttpRecordId,
    ] = useState('')

    const [
        selectedSourceFileId,
        setSelectedSourceFileId,
    ] = useState('')

    const [rootCause, setRootCause] =
        useState('')

    // ==================================================
    // INVESTIGATION STATE
    // ==================================================

    const [investigationResult, setInvestigationResult] =
        useState<InvestigationResponse | null>(null)

    const [isInvestigating, setIsInvestigating] =
        useState(false)

    const [investigationError, setInvestigationError] =
        useState<string | null>(null)

    // ==================================================
    // HINT STATE
    // ==================================================

    const [hints, setHints] =
        useState<ChallengeHint[]>([])

    const [isLoadingHint, setIsLoadingHint] =
        useState(false)

    const [hintError, setHintError] =
        useState<string | null>(null)

    // ==================================================
    // FLAG SUBMISSION STATE
    // ==================================================

    const [flagInput, setFlagInput] =
        useState('')

    const [submissionResult, setSubmissionResult] =
        useState<FlagSubmissionResponse | null>(null)

    const [isSubmittingFlag, setIsSubmittingFlag] =
        useState(false)

    const [submissionError, setSubmissionError] =
        useState<string | null>(null)

    // ==================================================
    // DERIVED CHALLENGE STATE
    // ==================================================

    const isCompleted =
        challengeStatus === 'COMPLETED'

    const isFlagUnlocked =
        investigationResult?.correct === true &&
        investigationResult.status === 'FLAG_UNLOCKED'

    const isBusy =
        isInvestigating ||
        isLoadingHint ||
        isSubmittingFlag

    const isEvidenceLocked =
        isBusy ||
        isFlagUnlocked ||
        isCompleted

    const statusConfig =
        challengeStatusConfig[challengeStatus]

    const currentScore =
        submissionResult?.score ?? 0

    const displayedMaxScore =
        submissionResult?.maxScore ?? maxScore

    // ==================================================
    // PRODUCT CATEGORIES
    // ==================================================

    const categories = useMemo(() => {

        return Array.from(
            new Set(
                challenge.products.map(
                    product => product.category
                )
            )
        ).sort()

    }, [challenge.products])

    // ==================================================
    // FILTERED PRODUCTS
    // ==================================================

    const filteredProducts = useMemo(() => {

        const normalizedQuery =
            query.trim().toLowerCase()

        return challenge.products.filter(product => {

            const matchesCategory =
                selectedCategory === 'ALL' ||
                product.category === selectedCategory

            const searchableText = [
                product.id,
                product.name,
                product.category,
                product.description,
            ].join(' ').toLowerCase()

            const matchesQuery =
                !normalizedQuery ||
                searchableText.includes(normalizedQuery)

            return matchesCategory && matchesQuery
        })

    }, [
        challenge.products,
        query,
        selectedCategory,
    ])

    // ==================================================
    // START CHALLENGE
    // ==================================================

    function markChallengeStarted() {

        setChallengeStatus(previous =>
            previous === 'NOT_STARTED'
                ? 'IN_PROGRESS'
                : previous
        )
    }

    // ==================================================
    // WORKSPACE NAVIGATION
    // ==================================================

    function handleTabChange(tab: TechStoreTab) {

        setActiveTab(tab)
        setSelectedProduct(null)

        markChallengeStarted()
    }

    // ==================================================
    // STORE HANDLERS
    // ==================================================

    function handleQueryChange(value: string) {

        setQuery(value)

        markChallengeStarted()
    }

    function handleCategoryChange(category: string) {

        setSelectedCategory(category)

        markChallengeStarted()
    }

    function handleViewProduct(product: Product) {

        setSelectedProduct(product)

        markChallengeStarted()
    }

    // ==================================================
    // CLEAR PREVIOUS INVESTIGATION FEEDBACK
    // ==================================================

    function clearInvestigationFeedback() {

        setInvestigationResult(null)
        setInvestigationError(null)
    }

    // ==================================================
    // EVIDENCE SELECTION
    // ==================================================

    function handleSelectIncidentReport(
        incidentReportId: string
    ) {

        if (isEvidenceLocked || requestLock.current) {
            return
        }

        if (
            incidentReportId === selectedIncidentReportId
        ) {
            return
        }

        const exists = challenge.incidentReports.some(
            report => report.id === incidentReportId
        )

        if (!exists && incidentReportId !== '') {
            return
        }

        setSelectedIncidentReportId(incidentReportId)

        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleSelectHttpRecord(
        httpRecordId: string
    ) {

        if (isEvidenceLocked || requestLock.current) {
            return
        }

        if (httpRecordId === selectedHttpRecordId) {
            return
        }

        const exists = challenge.httpRecords.some(
            record => record.id === httpRecordId
        )

        if (!exists && httpRecordId !== '') {
            return
        }

        setSelectedHttpRecordId(httpRecordId)

        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleSelectSourceFile(
        sourceFileId: string
    ) {

        if (isEvidenceLocked || requestLock.current) {
            return
        }

        if (sourceFileId === selectedSourceFileId) {
            return
        }

        const exists = challenge.sourceFiles.some(
            file => file.id === sourceFileId
        )

        if (!exists && sourceFileId !== '') {
            return
        }

        setSelectedSourceFileId(sourceFileId)

        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleRootCauseChange(value: string) {

        if (isEvidenceLocked || requestLock.current) {
            return
        }

        setRootCause(value)

        clearInvestigationFeedback()
        markChallengeStarted()
    }

    // ==================================================
    // REQUEST CHALLENGE HINT
    // ==================================================

    async function handleRequestHint(number: number) {

        if (
            requestLock.current ||
            isBusy ||
            isCompleted
        ) {
            return
        }

        if (
            !Number.isInteger(number) ||
            number < 1 ||
            number > TOTAL_HINTS
        ) {
            return
        }

        const nextHintNumber = Array.from(
            { length: TOTAL_HINTS },
            (_, index) => index + 1
        ).find(hintNumber =>
            !hints.some(
                hint => hint.number === hintNumber
            )
        )

        if (number !== nextHintNumber) {
            return
        }

        requestLock.current = true

        setIsLoadingHint(true)
        setHintError(null)

        markChallengeStarted()

        try {

            const content =
                await practiceService.getTechStoreHint(
                    number
                )

            setHints(previous => {

                if (
                    previous.some(
                        hint => hint.number === number
                    )
                ) {
                    return previous
                }

                return [
                    ...previous,
                    {
                        number,
                        content,
                    },
                ].sort(
                    (first, second) =>
                        first.number - second.number
                )
            })

        } catch (error) {

            setHintError(
                getErrorMessage(
                    error,
                    'Unable to load the challenge hint.'
                )
            )

        } finally {

            requestLock.current = false
            setIsLoadingHint(false)
        }
    }

    // ==================================================
    // VERIFY INVESTIGATION
    // ==================================================

    async function handleInvestigate(
        request: InvestigationRequest
    ) {

        if (
            requestLock.current ||
            isBusy ||
            isFlagUnlocked ||
            isCompleted
        ) {
            return
        }

        if (
            !request.incidentReportId ||
            !request.httpRecordId ||
            !request.sourceFileId ||
            !request.rootCause.trim()
        ) {
            setInvestigationError(
                'Please complete all investigation requirements.'
            )

            return
        }

        requestLock.current = true

        setIsInvestigating(true)
        setInvestigationError(null)
        setInvestigationResult(null)

        markChallengeStarted()

        try {

            const result =
                await practiceService.investigateTechStore(
                    request
                )

            setInvestigationResult(result)

            if (
                result.correct &&
                result.status === 'FLAG_UNLOCKED'
            ) {

                setChallengeStatus('FLAG_UNLOCKED')

            } else {

                setChallengeStatus('IN_PROGRESS')
            }

        } catch (error) {

            setInvestigationError(
                getErrorMessage(
                    error,
                    'Unable to verify the investigation.'
                )
            )

        } finally {

            requestLock.current = false
            setIsInvestigating(false)
        }
    }

    // ==================================================
    // FLAG INPUT
    // ==================================================

    function handleFlagChange(value: string) {

        if (
            requestLock.current ||
            isBusy ||
            !isFlagUnlocked ||
            isCompleted
        ) {
            return
        }

        setFlagInput(value)
        setSubmissionResult(null)
        setSubmissionError(null)
    }

    // ==================================================
    // SUBMIT FLAG
    // ==================================================

    async function handleSubmitFlag(
        request: FlagSubmissionRequest
    ) {

        if (
            requestLock.current ||
            isBusy ||
            !isFlagUnlocked ||
            isCompleted
        ) {
            return
        }

        const normalizedFlag = request.flag.trim()

        if (
            !normalizedFlag ||
            normalizedFlag.length > 200
        ) {
            setSubmissionError(
                'Please enter a valid challenge flag.'
            )

            return
        }

        requestLock.current = true

        setIsSubmittingFlag(true)
        setSubmissionError(null)
        setSubmissionResult(null)

        try {

            const result =
                await practiceService.submitTechStoreFlag({
                    flag: normalizedFlag,
                })

            setSubmissionResult(result)

            if (
                result.correct &&
                result.status === 'COMPLETED'
            ) {

                setChallengeStatus('COMPLETED')

            } else {

                setChallengeStatus('FLAG_UNLOCKED')
            }

        } catch (error) {

            setSubmissionError(
                getErrorMessage(
                    error,
                    'Unable to submit the challenge flag.'
                )
            )

        } finally {

            requestLock.current = false
            setIsSubmittingFlag(false)
        }
    }

    // ==================================================
    // RESET CHALLENGE
    // ==================================================

    function handleResetChallenge() {

        if (requestLock.current || isBusy) {
            return
        }

        const confirmed = window.confirm(
            'Reset the TechStore challenge?\n\n' +
            'Your current investigation, revealed hints, ' +
            'submitted flag and score will be cleared.'
        )

        if (!confirmed) {
            return
        }

        // Challenge
        setChallengeStatus('NOT_STARTED')
        setActiveTab('STORE')

        // Store
        setQuery('')
        setSelectedCategory('ALL')
        setSelectedProduct(null)

        // Evidence
        setSelectedIncidentReportId('')
        setSelectedHttpRecordId('')
        setSelectedSourceFileId('')
        setRootCause('')

        // Investigation
        setInvestigationResult(null)
        setInvestigationError(null)
        setIsInvestigating(false)

        // Hints
        setHints([])
        setHintError(null)
        setIsLoadingHint(false)

        // Flag submission
        setFlagInput('')
        setSubmissionResult(null)
        setSubmissionError(null)
        setIsSubmittingFlag(false)

        // Reset internal state of child components.
        setResetVersion(previous => previous + 1)
    }

    return (
        <div className="space-y-6">

            {/* ====================================== */}
            {/* CHALLENGE HEADER                       */}
            {/* ====================================== */}

            <section
                className="overflow-hidden rounded-2xl
                           border border-slate-200 bg-white"
            >

                <div className="p-6">

                    <div
                        className="flex flex-wrap
                                   items-start justify-between
                                   gap-4"
                    >

                        <div className="flex items-start gap-4">

                            <div
                                className="rounded-xl
                                           bg-blue-100 p-4"
                            >

                                <ShieldCheck
                                    size={30}
                                    className="text-blue-600"
                                />

                            </div>

                            <div>

                                <p
                                    className="text-xs
                                               font-semibold
                                               uppercase
                                               tracking-wider
                                               text-blue-600"
                                >
                                    Web Security Challenge
                                </p>

                                <h1
                                    className="mt-1 text-2xl
                                               font-bold
                                               text-slate-800"
                                >
                                    {challenge.challengeName}
                                </h1>

                                <div
                                    className="mt-3 flex
                                               flex-wrap
                                               items-center
                                               gap-2"
                                >

                                    <span
                                        className="rounded-full
                                                   bg-green-100
                                                   px-3 py-1
                                                   text-xs
                                                   font-medium
                                                   text-green-700"
                                    >
                                        Beginner
                                    </span>

                                    <span
                                        className={`rounded-full
                                            px-3 py-1 text-xs
                                            font-medium
                                            ${statusConfig.className}`}
                                    >
                                        {statusConfig.label}
                                    </span>

                                </div>

                            </div>

                        </div>

                        {/* Reset button */}
                        <button
                            type="button"
                            disabled={isBusy}
                            onClick={handleResetChallenge}
                            className="inline-flex items-center
                                       gap-2 rounded-lg
                                       border border-slate-200
                                       bg-white px-4 py-2.5
                                       text-sm font-medium
                                       text-slate-600
                                       transition-colors
                                       hover:bg-slate-50
                                       disabled:cursor-not-allowed
                                       disabled:opacity-50"
                        >

                            <RotateCcw size={17} />

                            Reset Challenge

                        </button>

                    </div>

                    {/* Challenge metadata */}
                    <div
                        className="mt-6 grid gap-3
                                   sm:grid-cols-2
                                   lg:grid-cols-3"
                    >

                        <div
                            className="flex items-center gap-3
                                       rounded-xl bg-slate-50 p-4"
                        >

                            <Clock
                                size={22}
                                className="text-blue-600"
                            />

                            <div>

                                <p className="text-xs text-slate-500">
                                    Estimated Time
                                </p>

                                <p
                                    className="mt-1 font-semibold
                                               text-slate-800"
                                >
                                    {estimatedMinutes} minutes
                                </p>

                            </div>

                        </div>

                        <div
                            className="flex items-center gap-3
                                       rounded-xl bg-slate-50 p-4"
                        >

                            <Trophy
                                size={22}
                                className="text-amber-500"
                            />

                            <div>

                                <p className="text-xs text-slate-500">
                                    Challenge Score
                                </p>

                                <p
                                    className="mt-1 font-semibold
                                               text-slate-800"
                                >
                                    {currentScore} / {displayedMaxScore}
                                </p>

                            </div>

                        </div>

                        <div
                            className="flex items-center gap-3
                                       rounded-xl bg-slate-50 p-4"
                        >

                            <Flag
                                size={22}
                                className="text-green-600"
                            />

                            <div>

                                <p className="text-xs text-slate-500">
                                    Flag Status
                                </p>

                                <p
                                    className="mt-1 font-semibold
                                               text-slate-800"
                                >
                                    {isCompleted
                                        ? 'Submitted'
                                        : isFlagUnlocked
                                            ? 'Unlocked'
                                            : 'Locked'}
                                </p>

                            </div>

                        </div>

                    </div>

                </div>

                {/* Challenge objective */}
                <div
                    className="border-t border-blue-100
                               bg-blue-50 p-6"
                >

                    <div className="flex items-start gap-3">

                        <Target
                            size={23}
                            className="mt-0.5 shrink-0
                                       text-blue-600"
                        />

                        <div>

                            <h2
                                className="font-semibold
                                           text-blue-900"
                            >
                                Challenge Objective
                            </h2>

                            <p
                                className="mt-2 whitespace-pre-wrap
                                           text-sm leading-relaxed
                                           text-blue-800"
                            >
                                {challenge.objective}
                            </p>

                        </div>

                    </div>

                </div>

            </section>

            {/* ====================================== */}
            {/* COMPLETION NOTICE                      */}
            {/* ====================================== */}

            {isCompleted && (
                <section
                    role="status"
                    className="flex items-start gap-4
                               rounded-xl border
                               border-green-200
                               bg-green-50 p-5"
                >

                    <CheckCircle2
                        size={27}
                        className="shrink-0 text-green-600"
                    />

                    <div>

                        <h2
                            className="font-bold
                                       text-green-800"
                        >
                            TechStore Challenge Completed
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-green-700"
                        >
                            Your investigation and flag submission
                            have been completed successfully.
                            Review the official write-up below.
                        </p>

                    </div>

                </section>
            )}

            {/* ====================================== */}
            {/* MAIN WORKSPACE                         */}
            {/* ====================================== */}

            <div
                className="grid items-start gap-6
                           xl:grid-cols-[minmax(0,1fr)_360px]
                           2xl:grid-cols-[minmax(0,1fr)_400px]"
            >

                {/* Left workspace */}
                <div className="min-w-0 space-y-6">

                    {/* Workspace navigation */}
                    <section
                        className="overflow-hidden rounded-xl
                                   border border-slate-200
                                   bg-white"
                    >

                        <header
                            className="flex items-center
                                       justify-between gap-3
                                       border-b border-slate-200
                                       p-4"
                        >

                            <div className="flex items-center gap-2">

                                <Store
                                    size={21}
                                    className="text-blue-600"
                                />

                                <span
                                    className="text-lg font-bold
                                               text-slate-800"
                                >
                                    TechStore
                                </span>

                            </div>

                            <span
                                className="text-xs
                                           text-slate-500"
                            >
                                Practice Environment
                            </span>

                        </header>

                        <nav
                            aria-label="TechStore workspace navigation"
                            className="flex flex-wrap gap-1 p-2"
                        >

                            {workspaceTabs.map(tab => {

                                const TabIcon = tab.icon

                                const isActive =
                                    activeTab === tab.id

                                return (
                                    <button
                                        key={tab.id}
                                        type="button"
                                        aria-pressed={isActive}
                                        onClick={() =>
                                            handleTabChange(tab.id)
                                        }
                                        className={`inline-flex
                                            items-center gap-2
                                            rounded-lg px-3 py-2.5
                                            text-sm font-medium
                                            transition-colors
                                            ${
                                            isActive
                                                ? 'bg-blue-600 text-white'
                                                : 'text-slate-600 hover:bg-slate-100'
                                        }`}
                                    >

                                        <TabIcon size={17} />

                                        {tab.label}

                                    </button>
                                )
                            })}

                        </nav>

                    </section>

                    {/* Evidence selection notice */}
                    {activeTab !== 'STORE' &&
                        isEvidenceLocked && (
                            <div
                                className="flex items-start gap-3
                                       rounded-lg border
                                       border-slate-200
                                       bg-slate-50 p-4"
                            >

                                <Info
                                    size={18}
                                    className="shrink-0
                                           text-slate-500"
                                />

                                <p
                                    className="text-sm
                                           text-slate-600"
                                >
                                    {isFlagUnlocked || isCompleted
                                        ? 'Your investigation evidence is locked. Reset the challenge to make new selections.'
                                        : 'Please wait until the current request has finished.'}
                                </p>

                            </div>
                        )}

                    {/* ================================== */}
                    {/* STORE TAB                          */}
                    {/* ================================== */}

                    {activeTab === 'STORE' && (
                        <div className="space-y-6">

                            <ProductSearch
                                query={query}
                                selectedCategory={selectedCategory}
                                categories={categories}
                                resultCount={filteredProducts.length}
                                totalCount={challenge.products.length}
                                onQueryChange={handleQueryChange}
                                onCategoryChange={handleCategoryChange}
                            />

                            {filteredProducts.length > 0 ? (
                                <div
                                    className="grid gap-4
                                               sm:grid-cols-2
                                               2xl:grid-cols-3"
                                >

                                    {filteredProducts.map(product => (
                                        <ProductCard
                                            key={product.id}
                                            product={product}
                                            onViewDetails={
                                                handleViewProduct
                                            }
                                        />
                                    ))}

                                </div>
                            ) : (
                                <section
                                    className="rounded-xl border
                                               border-slate-200
                                               bg-white p-10
                                               text-center"
                                >

                                    <PackageSearch
                                        size={42}
                                        className="mx-auto
                                                   text-slate-400"
                                    />

                                    <h3
                                        className="mt-4 font-semibold
                                                   text-slate-700"
                                    >
                                        No Products Found
                                    </h3>

                                    <p
                                        className="mt-2 text-sm
                                                   text-slate-500"
                                    >
                                        Try a different search
                                        term or category.
                                    </p>

                                    <button
                                        type="button"
                                        onClick={() => {
                                            setQuery('')
                                            setSelectedCategory('ALL')
                                        }}
                                        className="mt-5 rounded-lg
                                                   bg-blue-600
                                                   px-4 py-2
                                                   text-sm font-medium
                                                   text-white
                                                   hover:bg-blue-700"
                                    >
                                        Clear Filters
                                    </button>

                                </section>
                            )}

                        </div>
                    )}

                    {/* ================================== */}
                    {/* HTTP INSPECTOR TAB                 */}
                    {/* ================================== */}

                    {activeTab === 'HTTP_INSPECTOR' && (
                        <HttpInspector
                            key={`http-${resetVersion}`}
                            records={challenge.httpRecords}
                            selectedRecordId={selectedHttpRecordId}
                            onSelectRecord={handleSelectHttpRecord}
                        />
                    )}

                    {/* ================================== */}
                    {/* SOURCE VIEWER TAB                  */}
                    {/* ================================== */}

                    {activeTab === 'SOURCE_VIEWER' && (
                        <SourceViewer
                            key={`source-${resetVersion}`}
                            sourceFiles={challenge.sourceFiles}
                            selectedSourceFileId={selectedSourceFileId}
                            onSelectSourceFile={handleSelectSourceFile}
                        />
                    )}

                    {/* ================================== */}
                    {/* INCIDENT REPORTS TAB               */}
                    {/* ================================== */}

                    {activeTab === 'INCIDENT_REPORTS' && (
                        <IncidentReports
                            key={`reports-${resetVersion}`}
                            reports={challenge.incidentReports}
                            selectedIncidentReportId={
                                selectedIncidentReportId
                            }
                            onSelectIncidentReport={
                                handleSelectIncidentReport
                            }
                        />
                    )}

                </div>

                {/* ====================================== */}
                {/* RIGHT SIDEBAR                          */}
                {/* ====================================== */}

                <aside className="min-w-0 space-y-6">

                    <ChallengeHints
                        key={`hints-${resetVersion}`}
                        hints={hints}
                        totalHints={TOTAL_HINTS}
                        isLoading={isLoadingHint}
                        isCompleted={isCompleted}
                        error={hintError}
                        onRequestHint={handleRequestHint}
                    />

                    <InvestigationPanel
                        reports={challenge.incidentReports}
                        httpRecords={challenge.httpRecords}
                        sourceFiles={challenge.sourceFiles}

                        selectedIncidentReportId={
                            selectedIncidentReportId
                        }

                        selectedHttpRecordId={
                            selectedHttpRecordId
                        }

                        selectedSourceFileId={
                            selectedSourceFileId
                        }

                        rootCause={rootCause}

                        investigationResult={
                            investigationResult
                        }

                        isSubmitting={isInvestigating}
                        isCompleted={isCompleted}
                        error={investigationError}

                        onRootCauseChange={
                            handleRootCauseChange
                        }

                        onInvestigate={handleInvestigate}
                    />

                    <FlagSubmission
                        flagInput={flagInput}
                        isFlagUnlocked={isFlagUnlocked}
                        isSubmitting={isSubmittingFlag}
                        isCompleted={isCompleted}

                        submissionResult={submissionResult}
                        error={submissionError}

                        maxScore={maxScore}

                        onFlagChange={handleFlagChange}
                        onSubmitFlag={handleSubmitFlag}
                    />

                </aside>

            </div>

            {/* ====================================== */}
            {/* CHALLENGE WRITE-UP                     */}
            {/* ====================================== */}

            <ChallengeWriteup
                key={`writeup-${resetVersion}`}
                isCompleted={isCompleted}
                writeup={submissionResult?.writeup ?? null}
            />

            {/* ====================================== */}
            {/* PRODUCT DETAILS MODAL                  */}
            {/* ====================================== */}

            {selectedProduct && (
                <ProductDetails
                    product={selectedProduct}
                    onClose={() => setSelectedProduct(null)}
                />
            )}

        </div>
    )
}

export default TechStoreWorkspace