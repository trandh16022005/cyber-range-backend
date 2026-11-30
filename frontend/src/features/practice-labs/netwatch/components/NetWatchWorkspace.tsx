
import { useRef, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    ChartNoAxesCombined,
    Network,
    Layers,
    ArrowLeftRight,
    Monitor,
    Shield,
} from 'lucide-react'

import { practiceService } from '../../../../services/practiceService'

import ChallengeHeader from './ChallengeHeader'
import MissionBriefing from './MissionBriefing'
import NetworkOverview from './NetworkOverview'
import NetworkTopology from './NetworkTopology'
import PacketAnalyzer from './PacketAnalyzer'
import NetworkConnections from './NetworkConnections'
import AssetInventory from './AssetInventory'
import SecurityCenter from './SecurityCenter'
import InvestigationPanel from './InvestigationPanel'
import ChallengeHints from './ChallengeHints'
import FlagSubmission from './FlagSubmission'
import ChallengeWriteup from './ChallengeWriteup'

import type { PracticeLabDetail } from '../../practice.types'

import type {
    NetWatchResponse,
    NetWatchTab,
    SecurityCenterTab,
    ChallengeStatus,
    ChallengeHint,
    IncidentClassification,
    InvestigationRequest,
    InvestigationResponse,
    FlagSubmissionRequest,
    FlagSubmissionResponse,
    PacketFiltersState,
    ConnectionFiltersState,
    AssetFiltersState,
    AlertFiltersState,
    PolicyFiltersState,
} from '../netwatch.types'

import {
    NETWATCH_HINT_COUNT,
    createDefaultPacketFilters,
    createDefaultConnectionFilters,
    createDefaultAssetFilters,
    createDefaultAlertFilters,
    createDefaultPolicyFilters,
    isEvidenceLocked,
    isValidIncidentClassification,
    resolveInvestigationEvidence,
    getNextHintNumber,
} from '../netwatch.utils'

// ==================================================
// COMPONENT PROPS
// ==================================================

interface NetWatchWorkspaceProps {
    challenge: NetWatchResponse
    lab: PracticeLabDetail
    onBack: () => void
}

// ==================================================
// WORKSPACE NAVIGATION
// ==================================================

const workspaceTabs = [
    {
        id: 'OVERVIEW',
        label: 'Overview',
        icon: ChartNoAxesCombined,
    },
    {
        id: 'TOPOLOGY',
        label: 'Network Topology',
        icon: Network,
    },
    {
        id: 'PACKETS',
        label: 'Packet Analyzer',
        icon: Layers,
    },
    {
        id: 'CONNECTIONS',
        label: 'Connections',
        icon: ArrowLeftRight,
    },
    {
        id: 'ASSETS',
        label: 'Asset Inventory',
        icon: Monitor,
    },
    {
        id: 'ALERTS',
        label: 'Security Center',
        icon: Shield,
    },
] as const

// ==================================================
// SHARED HELPERS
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

function hasText(value: unknown): value is string {
    return typeof value === 'string' && value.trim().length > 0
}

function areFiltersEqual<T extends object>(
    current: T,
    next: T
): boolean {
    const keys = Object.keys(current) as (keyof T)[]

    return (
        keys.length === Object.keys(next).length &&
        keys.every(key => current[key] === next[key])
    )
}

function hasValidScore(
    result: FlagSubmissionResponse
): boolean {
    return (
        Number.isFinite(result.score) &&
        Number.isFinite(result.maxScore) &&
        result.score >= 0 &&
        result.maxScore >= 0 &&
        result.score <= result.maxScore
    )
}

// ==================================================
// NETWATCH WORKSPACE
// ==================================================

function NetWatchWorkspace({
                               challenge,
                               lab,
                               onBack,
                           }: NetWatchWorkspaceProps) {

    // ==================================================
    // CHALLENGE LIFECYCLE STATE
    // ==================================================

    const [challengeStatus, setChallengeStatus] =
        useState<ChallengeStatus>('NOT_STARTED')

    const [resetVersion, setResetVersion] =
        useState(0)

    // ==================================================
    // NAVIGATION STATE
    // ==================================================

    const [activeTab, setActiveTab] =
        useState<NetWatchTab>('OVERVIEW')

    const [securityCenterTab, setSecurityCenterTab] =
        useState<SecurityCenterTab>('ALERTS')

    // ==================================================
    // FILTER STATE
    // ==================================================

    const [packetFilters, setPacketFilters] =
        useState<PacketFiltersState>(createDefaultPacketFilters)

    const [connectionFilters, setConnectionFilters] =
        useState<ConnectionFiltersState>(createDefaultConnectionFilters)

    const [assetFilters, setAssetFilters] =
        useState<AssetFiltersState>(createDefaultAssetFilters)

    const [alertFilters, setAlertFilters] =
        useState<AlertFiltersState>(createDefaultAlertFilters)

    const [policyFilters, setPolicyFilters] =
        useState<PolicyFiltersState>(createDefaultPolicyFilters)

    // ==================================================
    // ACTIVE RECORD STATE
    // ==================================================

    const [activeAssetId, setActiveAssetId] =
        useState<string | null>(null)

    const [activeConnectionId, setActiveConnectionId] =
        useState<string | null>(null)

    const [activePacketId, setActivePacketId] =
        useState<string | null>(null)

    const [activeAlertId, setActiveAlertId] =
        useState<string | null>(null)

    const [activePolicyId, setActivePolicyId] =
        useState<string | null>(null)

    // ==================================================
    // INVESTIGATION EVIDENCE STATE
    // ==================================================

    const [selectedAssetId, setSelectedAssetId] =
        useState<string | null>(null)

    const [selectedConnectionId, setSelectedConnectionId] =
        useState<string | null>(null)

    const [selectedPacketId, setSelectedPacketId] =
        useState<string | null>(null)

    const [selectedAlertId, setSelectedAlertId] =
        useState<string | null>(null)

    const [incidentClassification, setIncidentClassification] =
        useState<IncidentClassification | null>(null)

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

    const [revealedHints, setRevealedHints] =
        useState<ChallengeHint[]>([])

    const [loadingHintNumber, setLoadingHintNumber] =
        useState<number | null>(null)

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
    // SYNCHRONOUS REQUEST LOCK
    // ==================================================

    const requestLock = useRef(false)

    // ==================================================
    // DERIVED STATE
    // ==================================================

    const isFlagUnlocked =
        challengeStatus === 'FLAG_UNLOCKED'

    const isBusy =
        loadingHintNumber !== null ||
        isInvestigating ||
        isSubmittingFlag

    const evidenceLocked =
        isEvidenceLocked(challengeStatus)

    const evidenceInteractionLocked =
        evidenceLocked || isBusy

    const unlockedFlag =
        isFlagUnlocked &&
        investigationResult?.correct === true &&
        investigationResult.status === 'FLAG_UNLOCKED' &&
        hasText(investigationResult.flag)
            ? investigationResult.flag
            : null

    const nextHintNumber =
        getNextHintNumber(
            revealedHints,
            NETWATCH_HINT_COUNT
        )

    const currentScore =
        submissionResult?.score ?? 0

    const displayedMaxScore =
        submissionResult?.maxScore ?? lab.maxScore

    const hintRevealDisabled =
        evidenceLocked || isBusy

    const investigationSubmissionDisabled =
        evidenceLocked || isBusy

    const flagSubmissionDisabled =
        !isFlagUnlocked ||
        !unlockedFlag ||
        isBusy

    // ==================================================
    // CHALLENGE LIFECYCLE HELPERS
    // ==================================================

    function markChallengeStarted(): void {
        setChallengeStatus(current =>
            current === 'NOT_STARTED'
                ? 'IN_PROGRESS'
                : current
        )
    }

    function clearInvestigationFeedback(): void {
        setInvestigationResult(null)
        setInvestigationError(null)
    }

    function canEditEvidence(): boolean {
        return (
            !evidenceInteractionLocked &&
            !requestLock.current
        )
    }

    // ==================================================
    // DIRECT NAVIGATION
    // ==================================================

    function handleTabChange(tab: NetWatchTab): void {
        if (
            tab === activeTab ||
            !workspaceTabs.some(item => item.id === tab)
        ) {
            return
        }

        setActiveTab(tab)
        markChallengeStarted()
    }

    function handleSecurityCenterTabChange(
        tab: SecurityCenterTab
    ): void {
        if (
            tab === securityCenterTab ||
            (tab !== 'ALERTS' && tab !== 'POLICIES')
        ) {
            return
        }

        setSecurityCenterTab(tab)
        markChallengeStarted()
    }

    function handleBack(): void {
        onBack()
    }

    // ==================================================
    // LOCAL RECORD INSPECTION
    // ==================================================

    function handleInspectAsset(assetId: string): void {
        if (!challenge.assets.some(asset => asset.id === assetId)) {
            return
        }

        setActiveAssetId(assetId)
        markChallengeStarted()
    }

    function handleInspectPacket(packetId: string): void {
        if (!challenge.packets.some(packet => packet.id === packetId)) {
            return
        }

        setActivePacketId(packetId)
        markChallengeStarted()
    }

    function handleInspectConnection(connectionId: string): void {
        if (
            !challenge.connections.some(
                connection => connection.id === connectionId
            )
        ) {
            return
        }

        setActiveConnectionId(connectionId)
        markChallengeStarted()
    }

    // ==================================================
    // CONTEXT-BASED CROSS-NAVIGATION
    // ==================================================

    function handleViewPacketsByProtocol(
        protocol: string
    ): void {
        if (
            !challenge.packets.some(
                packet => packet.protocol === protocol
            )
        ) {
            return
        }

        setPacketFilters({
            ...createDefaultPacketFilters(),
            protocol,
        })

        setActivePacketId(null)
        setActiveTab('PACKETS')
        markChallengeStarted()
    }

    function handleViewPacketsByEndpoint(
        ipAddress: string
    ): void {
        const exists =
            challenge.assets.some(
                asset => asset.ipAddress === ipAddress
            ) ||
            challenge.packets.some(
                packet =>
                    packet.sourceIp === ipAddress ||
                    packet.destinationIp === ipAddress
            )

        if (!exists) {
            return
        }

        setPacketFilters({
            ...createDefaultPacketFilters(),
            endpointIp: ipAddress,
        })

        setActivePacketId(null)
        setActiveTab('PACKETS')
        markChallengeStarted()
    }

    function handleViewPacketsByConnection(
        connectionId: string
    ): void {
        if (
            !challenge.connections.some(
                connection => connection.id === connectionId
            )
        ) {
            return
        }

        setPacketFilters({
            ...createDefaultPacketFilters(),
            connectionId,
        })

        setActivePacketId(null)
        setActiveTab('PACKETS')
        markChallengeStarted()
    }

    function handleViewConnectionsByEndpoint(
        ipAddress: string
    ): void {
        const exists =
            challenge.assets.some(
                asset => asset.ipAddress === ipAddress
            ) ||
            challenge.connections.some(
                connection =>
                    connection.sourceIp === ipAddress ||
                    connection.destinationIp === ipAddress
            )

        if (!exists) {
            return
        }

        setConnectionFilters({
            ...createDefaultConnectionFilters(),
            endpointIp: ipAddress,
        })

        setActiveConnectionId(null)
        setActiveTab('CONNECTIONS')
        markChallengeStarted()
    }

    function handleInspectConnectionPacket(
        connectionId: string,
        packetId: string
    ): void {
        const connection = challenge.connections.find(
            record => record.id === connectionId
        )

        const packet = challenge.packets.find(
            record => record.id === packetId
        )

        if (
            !connection ||
            !packet ||
            packet.connectionId !== connectionId ||
            !connection.packetIds.includes(packetId)
        ) {
            return
        }

        setPacketFilters({
            ...createDefaultPacketFilters(),
            connectionId,
        })

        setActivePacketId(packetId)
        setActiveTab('PACKETS')
        markChallengeStarted()
    }

    function handleInspectAssetConnection(
        ipAddress: string,
        connectionId: string
    ): void {
        const connection = challenge.connections.find(
            record => record.id === connectionId
        )

        if (
            !connection ||
            (
                connection.sourceIp !== ipAddress &&
                connection.destinationIp !== ipAddress
            )
        ) {
            return
        }

        setConnectionFilters({
            ...createDefaultConnectionFilters(),
            endpointIp: ipAddress,
        })

        setActiveConnectionId(connectionId)
        setActiveTab('CONNECTIONS')
        markChallengeStarted()
    }

    // ==================================================
    // RECORD-BASED CROSS-NAVIGATION
    // ==================================================

    function handleNavigateToAsset(assetId: string): void {
        if (!challenge.assets.some(asset => asset.id === assetId)) {
            return
        }

        setAssetFilters(createDefaultAssetFilters())
        setActiveAssetId(assetId)
        setActiveTab('ASSETS')
        markChallengeStarted()
    }

    function handleNavigateToConnection(
        connectionId: string
    ): void {
        if (
            !challenge.connections.some(
                connection => connection.id === connectionId
            )
        ) {
            return
        }

        setConnectionFilters(createDefaultConnectionFilters())
        setActiveConnectionId(connectionId)
        setActiveTab('CONNECTIONS')
        markChallengeStarted()
    }

    function handleNavigateToPacket(packetId: string): void {
        if (!challenge.packets.some(packet => packet.id === packetId)) {
            return
        }

        setPacketFilters(createDefaultPacketFilters())
        setActivePacketId(packetId)
        setActiveTab('PACKETS')
        markChallengeStarted()
    }

    function handleNavigateToAlert(alertId: string): void {
        if (
            !challenge.securityAlerts.some(
                alert => alert.id === alertId
            )
        ) {
            return
        }

        setAlertFilters(createDefaultAlertFilters())
        setActiveAlertId(alertId)
        setSecurityCenterTab('ALERTS')
        setActiveTab('ALERTS')
        markChallengeStarted()
    }

    function handleNavigateToPolicy(policyId: string): void {
        if (
            !challenge.networkPolicies.some(
                policy => policy.id === policyId
            )
        ) {
            return
        }

        setPolicyFilters(createDefaultPolicyFilters())
        setActivePolicyId(policyId)
        setSecurityCenterTab('POLICIES')
        setActiveTab('ALERTS')
        markChallengeStarted()
    }

    // ==================================================
    // SECURITY CENTER INSPECTION
    // ==================================================

    function handleSecurityInspectAlert(
        alertId: string
    ): void {
        if (
            activeTab === 'ALERTS' &&
            securityCenterTab === 'ALERTS'
        ) {
            if (
                !challenge.securityAlerts.some(
                    alert => alert.id === alertId
                )
            ) {
                return
            }

            setActiveAlertId(alertId)
            markChallengeStarted()
            return
        }

        handleNavigateToAlert(alertId)
    }

    function handleSecurityInspectPolicy(
        policyId: string
    ): void {
        if (
            activeTab === 'ALERTS' &&
            securityCenterTab === 'POLICIES'
        ) {
            if (
                !challenge.networkPolicies.some(
                    policy => policy.id === policyId
                )
            ) {
                return
            }

            setActivePolicyId(policyId)
            markChallengeStarted()
            return
        }

        handleNavigateToPolicy(policyId)
    }

    // ==================================================
    // FILTER HANDLERS
    // ==================================================

    function handlePacketFiltersChange(
        filters: PacketFiltersState
    ): void {
        if (areFiltersEqual(packetFilters, filters)) {
            return
        }

        setPacketFilters(filters)
        markChallengeStarted()
    }

    function handleConnectionFiltersChange(
        filters: ConnectionFiltersState
    ): void {
        if (areFiltersEqual(connectionFilters, filters)) {
            return
        }

        setConnectionFilters(filters)
        markChallengeStarted()
    }

    function handleAssetFiltersChange(
        filters: AssetFiltersState
    ): void {
        if (areFiltersEqual(assetFilters, filters)) {
            return
        }

        setAssetFilters(filters)
        markChallengeStarted()
    }

    function handleAlertFiltersChange(
        filters: AlertFiltersState
    ): void {
        if (areFiltersEqual(alertFilters, filters)) {
            return
        }

        setAlertFilters(filters)
        markChallengeStarted()
    }

    function handlePolicyFiltersChange(
        filters: PolicyFiltersState
    ): void {
        if (areFiltersEqual(policyFilters, filters)) {
            return
        }

        setPolicyFilters(filters)
        markChallengeStarted()
    }

    // ==================================================
    // EVIDENCE SELECTION
    // ==================================================

    function handleSelectAsset(assetId: string): void {
        if (
            !canEditEvidence() ||
            selectedAssetId === assetId ||
            !challenge.assets.some(asset => asset.id === assetId)
        ) {
            return
        }

        setSelectedAssetId(assetId)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleSelectConnection(
        connectionId: string
    ): void {
        if (
            !canEditEvidence() ||
            selectedConnectionId === connectionId ||
            !challenge.connections.some(
                connection => connection.id === connectionId
            )
        ) {
            return
        }

        setSelectedConnectionId(connectionId)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleSelectPacket(packetId: string): void {
        if (
            !canEditEvidence() ||
            selectedPacketId === packetId ||
            !challenge.packets.some(
                packet => packet.id === packetId
            )
        ) {
            return
        }

        setSelectedPacketId(packetId)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleSelectAlert(alertId: string): void {
        if (
            !canEditEvidence() ||
            selectedAlertId === alertId ||
            !challenge.securityAlerts.some(
                alert => alert.id === alertId
            )
        ) {
            return
        }

        setSelectedAlertId(alertId)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    // ==================================================
    // EVIDENCE REMOVAL
    // ==================================================

    function handleRemoveAsset(): void {
        if (!canEditEvidence() || selectedAssetId === null) {
            return
        }

        setSelectedAssetId(null)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleRemoveConnection(): void {
        if (!canEditEvidence() || selectedConnectionId === null) {
            return
        }

        setSelectedConnectionId(null)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleRemovePacket(): void {
        if (!canEditEvidence() || selectedPacketId === null) {
            return
        }

        setSelectedPacketId(null)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    function handleRemoveAlert(): void {
        if (!canEditEvidence() || selectedAlertId === null) {
            return
        }

        setSelectedAlertId(null)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    // ==================================================
    // INCIDENT CLASSIFICATION
    // ==================================================

    function handleClassificationChange(
        classification: IncidentClassification | null
    ): void {
        if (
            !canEditEvidence() ||
            classification === incidentClassification ||
            (
                classification !== null &&
                !isValidIncidentClassification(classification)
            )
        ) {
            return
        }

        setIncidentClassification(classification)
        clearInvestigationFeedback()
        markChallengeStarted()
    }

    // ==================================================
    // HINT API
    // ==================================================

    async function handleRevealHint(
        hintNumber: number
    ): Promise<void> {
        if (
            requestLock.current ||
            hintRevealDisabled ||
            !Number.isSafeInteger(hintNumber) ||
            hintNumber < 1 ||
            hintNumber > NETWATCH_HINT_COUNT ||
            hintNumber !== nextHintNumber ||
            revealedHints.some(hint => hint.number === hintNumber)
        ) {
            return
        }

        requestLock.current = true

        setLoadingHintNumber(hintNumber)
        setHintError(null)
        markChallengeStarted()

        try {
            const content =
                await practiceService.getNetWatchHint(hintNumber)

            if (!hasText(content)) {
                setHintError(
                    'The server returned an invalid hint response.'
                )
                return
            }

            setRevealedHints(current => [
                ...current,
                {
                    number: hintNumber,
                    content,
                },
            ])
        } catch (error) {
            setHintError(
                getErrorMessage(
                    error,
                    'Failed to reveal the hint. Please try again.'
                )
            )
        } finally {
            setLoadingHintNumber(null)
            requestLock.current = false
        }
    }

    // ==================================================
    // INVESTIGATION API
    // ==================================================

    async function handleSubmitInvestigation(): Promise<void> {
        if (
            requestLock.current ||
            investigationSubmissionDisabled
        ) {
            return
        }

        const evidence =
            resolveInvestigationEvidence(challenge, {
                selectedAssetId,
                selectedConnectionId,
                selectedPacketId,
                selectedAlertId,
                incidentClassification,
            })

        if (
            !evidence.isReady ||
            !evidence.asset ||
            !evidence.connection ||
            !evidence.packet ||
            !evidence.alert ||
            !evidence.incidentClassification
        ) {
            return
        }

        const request: InvestigationRequest = {
            assetId: evidence.asset.id,
            connectionId: evidence.connection.id,
            packetId: evidence.packet.id,
            alertId: evidence.alert.id,
            incidentClassification: evidence.incidentClassification,
        }

        requestLock.current = true

        setIsInvestigating(true)
        setInvestigationError(null)
        setInvestigationResult(null)
        markChallengeStarted()

        try {
            const result =
                await practiceService.investigateNetWatch(request)

            if (!result || !hasText(result.message)) {
                setInvestigationError(
                    'The server returned an invalid investigation response.'
                )
                return
            }

            if (
                result.correct === false &&
                result.status === 'INCORRECT'
            ) {
                setInvestigationResult(result)
                return
            }

            if (
                result.correct === true &&
                result.status === 'FLAG_UNLOCKED' &&
                hasText(result.flag)
            ) {
                setInvestigationResult(result)
                setChallengeStatus('FLAG_UNLOCKED')
                setFlagInput('')
                setSubmissionResult(null)
                setSubmissionError(null)
                return
            }

            setInvestigationError(
                'The server returned an invalid investigation response.'
            )
        } catch (error) {
            setInvestigationError(
                getErrorMessage(
                    error,
                    'Failed to submit the investigation. Please try again.'
                )
            )
        } finally {
            setIsInvestigating(false)
            requestLock.current = false
        }
    }

    // ==================================================
    // FLAG INPUT MANAGEMENT
    // ==================================================

    function handleFlagInputChange(flag: string): void {
        if (
            requestLock.current ||
            flagSubmissionDisabled ||
            flag.length > 200 ||
            flag === flagInput
        ) {
            return
        }

        setFlagInput(flag)
        setSubmissionResult(null)
        setSubmissionError(null)
    }

    // ==================================================
    // FLAG SUBMISSION API
    // ==================================================

    async function handleSubmitFlag(): Promise<void> {
        if (
            requestLock.current ||
            flagSubmissionDisabled ||
            !hasText(flagInput) ||
            flagInput.length > 200
        ) {
            return
        }

        const request: FlagSubmissionRequest = {
            flag: flagInput,
        }

        requestLock.current = true

        setIsSubmittingFlag(true)
        setSubmissionError(null)
        setSubmissionResult(null)

        try {
            const result =
                await practiceService.submitNetWatchFlag(request)

            if (
                !result ||
                !hasText(result.message) ||
                !hasValidScore(result) ||
                (
                    result.writeup !== undefined &&
                    result.writeup !== null &&
                    typeof result.writeup !== 'string'
                )
            ) {
                setSubmissionError(
                    'The server returned an invalid flag submission response.'
                )
                return
            }

            if (
                result.correct === false &&
                result.status === 'INVALID_FLAG'
            ) {
                setSubmissionResult(result)
                return
            }

            if (
                result.correct === true &&
                result.status === 'COMPLETED'
            ) {
                setSubmissionResult(result)
                setChallengeStatus('COMPLETED')
                return
            }

            setSubmissionError(
                'The server returned an invalid flag submission response.'
            )
        } catch (error) {
            setSubmissionError(
                getErrorMessage(
                    error,
                    'Failed to submit the flag. Please try again.'
                )
            )
        } finally {
            setIsSubmittingFlag(false)
            requestLock.current = false
        }
    }

    // ==================================================
    // RESET CHALLENGE
    // ==================================================

    function handleResetChallenge(): void {
        if (requestLock.current || isBusy) {
            return
        }

        const confirmed = window.confirm(
            'All current challenge progress will be lost, ' +
            'including selected evidence, revealed hints, ' +
            'investigation results, and score.\n\n' +
            'Are you sure you want to reset this challenge?'
        )

        if (!confirmed) {
            return
        }

        // Challenge lifecycle
        setChallengeStatus('NOT_STARTED')

        // Navigation
        setActiveTab('OVERVIEW')
        setSecurityCenterTab('ALERTS')

        // Filters
        setPacketFilters(createDefaultPacketFilters())
        setConnectionFilters(createDefaultConnectionFilters())
        setAssetFilters(createDefaultAssetFilters())
        setAlertFilters(createDefaultAlertFilters())
        setPolicyFilters(createDefaultPolicyFilters())

        // Active records
        setActiveAssetId(null)
        setActiveConnectionId(null)
        setActivePacketId(null)
        setActiveAlertId(null)
        setActivePolicyId(null)

        // Evidence
        setSelectedAssetId(null)
        setSelectedConnectionId(null)
        setSelectedPacketId(null)
        setSelectedAlertId(null)
        setIncidentClassification(null)

        // Investigation
        setInvestigationResult(null)
        setInvestigationError(null)
        setIsInvestigating(false)

        // Hints
        setRevealedHints([])
        setLoadingHintNumber(null)
        setHintError(null)

        // Flag submission
        setFlagInput('')
        setSubmissionResult(null)
        setSubmissionError(null)
        setIsSubmittingFlag(false)

        // Restore local component state.
        setResetVersion(previous => previous + 1)
    }

    // ==================================================
    // ACTIVE NETWORK COMPONENT
    // ==================================================

    function renderActiveComponent() {
        switch (activeTab) {
            case 'OVERVIEW':
                return (
                    <NetworkOverview
                        challenge={challenge}
                        onViewProtocol={handleViewPacketsByProtocol}
                        onViewEndpoint={handleViewPacketsByEndpoint}
                        onViewAlert={handleNavigateToAlert}
                    />
                )

            case 'TOPOLOGY':
                return (
                    <NetworkTopology
                        challenge={challenge}
                        activeAssetId={activeAssetId}
                        selectedAssetId={selectedAssetId}
                        evidenceLocked={evidenceInteractionLocked}
                        onInspectAsset={handleInspectAsset}
                        onSelectAsset={handleSelectAsset}
                        onViewPackets={handleViewPacketsByEndpoint}
                        onViewConnections={handleViewConnectionsByEndpoint}
                    />
                )

            case 'PACKETS':
                return (
                    <PacketAnalyzer
                        challenge={challenge}
                        filters={packetFilters}
                        activePacketId={activePacketId}
                        selectedPacketId={selectedPacketId}
                        evidenceLocked={evidenceInteractionLocked}
                        onFiltersChange={handlePacketFiltersChange}
                        onInspectPacket={handleInspectPacket}
                        onSelectPacket={handleSelectPacket}
                    />
                )

            case 'CONNECTIONS':
                return (
                    <NetworkConnections
                        challenge={challenge}
                        filters={connectionFilters}
                        activeConnectionId={activeConnectionId}
                        selectedConnectionId={selectedConnectionId}
                        evidenceLocked={evidenceInteractionLocked}
                        onFiltersChange={handleConnectionFiltersChange}
                        onInspectConnection={handleInspectConnection}
                        onSelectConnection={handleSelectConnection}
                        onViewPackets={handleViewPacketsByConnection}
                        onInspectPacket={handleInspectConnectionPacket}
                    />
                )

            case 'ASSETS':
                return (
                    <AssetInventory
                        challenge={challenge}
                        filters={assetFilters}
                        activeAssetId={activeAssetId}
                        selectedAssetId={selectedAssetId}
                        evidenceLocked={evidenceInteractionLocked}
                        onFiltersChange={handleAssetFiltersChange}
                        onInspectAsset={handleInspectAsset}
                        onSelectAsset={handleSelectAsset}
                        onViewPackets={handleViewPacketsByEndpoint}
                        onViewConnections={handleViewConnectionsByEndpoint}
                        onInspectConnection={handleInspectAssetConnection}
                    />
                )

            case 'ALERTS':
                return (
                    <SecurityCenter
                        challenge={challenge}
                        activeTab={securityCenterTab}
                        alertFilters={alertFilters}
                        policyFilters={policyFilters}
                        activeAlertId={activeAlertId}
                        activePolicyId={activePolicyId}
                        selectedAlertId={selectedAlertId}
                        evidenceLocked={evidenceInteractionLocked}
                        onTabChange={handleSecurityCenterTabChange}
                        onAlertFiltersChange={handleAlertFiltersChange}
                        onPolicyFiltersChange={handlePolicyFiltersChange}
                        onInspectAlert={handleSecurityInspectAlert}
                        onSelectAlert={handleSelectAlert}
                        onInspectPolicy={handleSecurityInspectPolicy}
                        onInspectAsset={handleNavigateToAsset}
                        onInspectConnection={handleNavigateToConnection}
                        onInspectPacket={handleNavigateToPacket}
                    />
                )
        }
    }

    // ==================================================
    // WORKSPACE LAYOUT
    // ==================================================

    return (
        <div
            className="min-w-0 rounded-xl bg-slate-950
                       p-3 text-slate-100 sm:p-4 lg:p-6"
        >
            <div
                key={resetVersion}
                className="min-w-0 space-y-6"
            >

                {/* Challenge header */}

                <ChallengeHeader
                    challenge={challenge}
                    lab={lab}
                    challengeStatus={challengeStatus}
                    score={currentScore}
                    maxScore={displayedMaxScore}
                    resetDisabled={isBusy}
                    onBack={handleBack}
                    onReset={handleResetChallenge}
                />

                {/* Mission briefing */}

                <MissionBriefing challenge={challenge} />

                {/* Main navigation */}

                <nav
                    aria-label="NetWatch workspace navigation"
                    className="rounded-xl border border-slate-700
                               bg-slate-900 p-3"
                >
                    <div
                        className="grid grid-cols-2 gap-2
                                   sm:grid-cols-3 xl:grid-cols-6"
                    >
                        {workspaceTabs.map(tab => {
                            const Icon = tab.icon
                            const isActive = activeTab === tab.id

                            return (
                                <button
                                    key={tab.id}
                                    type="button"
                                    aria-pressed={isActive}
                                    onClick={() => handleTabChange(tab.id)}
                                    className={[
                                        'flex min-w-0 items-center justify-center',
                                        'gap-2 rounded-lg border px-3 py-3',
                                        'text-sm font-medium transition-colors',
                                        'focus-visible:outline-2',
                                        'focus-visible:outline-sky-400',
                                        isActive
                                            ? 'border-sky-500 bg-sky-500/10 text-sky-300'
                                            : 'border-slate-700 bg-slate-800 text-slate-400 hover:border-slate-500 hover:text-slate-100',
                                    ].join(' ')}
                                >
                                    <Icon
                                        size={18}
                                        className="shrink-0"
                                        aria-hidden="true"
                                    />

                                    <span>{tab.label}</span>
                                </button>
                            )
                        })}
                    </div>
                </nav>

                {/* Workspace body */}

                <div
                    className="grid grid-cols-1 items-start gap-6
                               2xl:grid-cols-[minmax(0,7fr)_minmax(0,3fr)]"
                >

                    {/* Main network analysis area */}

                    <section
                        aria-label="Network analysis"
                        className="min-w-0"
                    >
                        {renderActiveComponent()}
                    </section>

                    {/* Investigation sidebar */}

                    <aside
                        aria-label="Challenge investigation"
                        className="min-w-0 space-y-6"
                    >
                        <InvestigationPanel
                            challenge={challenge}
                            selectedAssetId={selectedAssetId}
                            selectedConnectionId={selectedConnectionId}
                            selectedPacketId={selectedPacketId}
                            selectedAlertId={selectedAlertId}
                            incidentClassification={incidentClassification}
                            evidenceLocked={evidenceInteractionLocked}
                            isSubmitting={isInvestigating}
                            submissionDisabled={investigationSubmissionDisabled}
                            investigationResult={investigationResult}
                            error={investigationError}
                            onInspectAsset={handleNavigateToAsset}
                            onInspectConnection={handleNavigateToConnection}
                            onInspectPacket={handleNavigateToPacket}
                            onInspectAlert={handleNavigateToAlert}
                            onRemoveAsset={handleRemoveAsset}
                            onRemoveConnection={handleRemoveConnection}
                            onRemovePacket={handleRemovePacket}
                            onRemoveAlert={handleRemoveAlert}
                            onClassificationChange={handleClassificationChange}
                            onSubmit={handleSubmitInvestigation}
                        />

                        <ChallengeHints
                            totalHints={NETWATCH_HINT_COUNT}
                            revealedHints={revealedHints}
                            loadingHintNumber={loadingHintNumber}
                            revealDisabled={hintRevealDisabled}
                            error={hintError}
                            onRevealHint={handleRevealHint}
                        />

                        <FlagSubmission
                            challengeStatus={challengeStatus}
                            unlockedFlag={unlockedFlag}
                            flagInput={flagInput}
                            isSubmitting={isSubmittingFlag}
                            submissionDisabled={flagSubmissionDisabled}
                            submissionResult={submissionResult}
                            error={submissionError}
                            onFlagInputChange={handleFlagInputChange}
                            onSubmit={handleSubmitFlag}
                        />
                    </aside>
                </div>

                {/* Official challenge writeup */}

                <ChallengeWriteup
                    challengeStatus={challengeStatus}
                    submissionResult={submissionResult}
                />

            </div>
        </div>
    )
}

export default NetWatchWorkspace
