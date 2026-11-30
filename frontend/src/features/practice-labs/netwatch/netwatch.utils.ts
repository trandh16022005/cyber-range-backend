import type {
    CaptureInfo,
    NetworkAssetResponse,
    NetworkPacketResponse,
    NetworkConnectionResponse,
    NetworkZone,
    SecurityAlertResponse,
    NetWatchResponse,
    PacketFiltersState,
    ConnectionFiltersState,
    AssetFiltersState,
    NetworkPolicyResponse,
    AlertFiltersState,
    PolicyFiltersState,
    ChallengeStatus,
    IncidentClassification,
    ChallengeHint,
} from './netwatch.types'

// ==================================================
// STATISTICS TYPES
// ==================================================

export interface TrafficTimelinePoint {
    timestamp: string
    label: string
    packetCount: number
    bytes: number
}

export interface ProtocolStatistic {
    protocol: string
    packetCount: number
    bytes: number
    percentage: number
}

export interface EndpointStatistic {
    ipAddress: string
    hostname: string
    assetId: string | null
    sentPackets: number
    receivedPackets: number
    sentBytes: number
    receivedBytes: number
    totalPackets: number
    totalBytes: number
}

export interface ZoneStatistic {
    id: string
    name: string
    subnet: string
    assetCount: number
    percentage: number
}

export interface NetworkOverviewStatistics {
    totalPackets: number
    totalAssets: number
    totalConnections: number
    totalAlerts: number
    totalBytes: number
    captureDurationMillis: number
    timeline: TrafficTimelinePoint[]
    protocols: ProtocolStatistic[]
    topTalkers: EndpointStatistic[]
    zones: ZoneStatistic[]
    recentAlerts: SecurityAlertResponse[]
}

// ==================================================
// FORMAT BYTES
// ==================================================

export function formatBytes(bytes: number): string {

    if (!Number.isFinite(bytes) || bytes <= 0) {
        return '0 B'
    }

    const units = ['B', 'KiB', 'MiB', 'GiB', 'TiB']

    const unitIndex = Math.min(
        Math.max(
            Math.floor(Math.log(bytes) / Math.log(1024)),
            0
        ),
        units.length - 1
    )

    const value = bytes / Math.pow(1024, unitIndex)

    return `${value.toFixed(unitIndex === 0 ? 0 : 2)} ${units[unitIndex]}`
}

// ==================================================
// FORMAT UTC TIMESTAMP
// ==================================================

export function formatUtcTimestamp(
    timestamp: string
): string {

    const date = new Date(timestamp)

    if (Number.isNaN(date.getTime())) {
        return 'Unknown'
    }

    return date.toISOString()
        .replace('T', ' ')
        .replace('Z', ' UTC')
}

// ==================================================
// FORMAT UTC TIME
// ==================================================

export function formatUtcTime(
    timestamp: string
): string {

    const date = new Date(timestamp)

    if (Number.isNaN(date.getTime())) {
        return 'Unknown'
    }

    return date.toISOString().slice(11, 19)
}

// ==================================================
// FORMAT DURATION
// ==================================================

export function formatDuration(
    milliseconds: number
): string {

    if (
        !Number.isFinite(milliseconds) ||
        milliseconds < 0
    ) {
        return 'Unknown'
    }

    if (milliseconds < 1000) {
        return `${milliseconds} ms`
    }

    if (milliseconds < 60_000) {
        return `${Number(
            (milliseconds / 1000).toFixed(3)
        )} s`
    }

    const totalSeconds =
        Math.floor(milliseconds / 1000)

    const hours =
        Math.floor(totalSeconds / 3600)

    const minutes =
        Math.floor((totalSeconds % 3600) / 60)

    const seconds =
        totalSeconds % 60

    const parts: string[] = []

    if (hours > 0) {
        parts.push(`${hours}h`)
    }

    if (minutes > 0) {
        parts.push(`${minutes}m`)
    }

    if (seconds > 0 || parts.length === 0) {
        parts.push(`${seconds}s`)
    }

    return parts.join(' ')
}

// ==================================================
// CALCULATE CAPTURE DURATION
// ==================================================

export function getCaptureDuration(
    capture: CaptureInfo
): number {

    const start = Date.parse(capture.startedAt)
    const end = Date.parse(capture.endedAt)

    if (
        !Number.isFinite(start) ||
        !Number.isFinite(end) ||
        end < start
    ) {
        return 0
    }

    return end - start
}

// ==================================================
// CALCULATE TOTAL TRAFFIC
// ==================================================

export function getTotalTraffic(
    packets: NetworkPacketResponse[]
): number {

    return packets.reduce(
        (total, packet) => total + packet.length,
        0
    )
}

// ==================================================
// BUILD TRAFFIC TIMELINE
// ==================================================

export function buildTrafficTimeline(
    packets: NetworkPacketResponse[],
    capture: CaptureInfo
): TrafficTimelinePoint[] {

    const start = Date.parse(capture.startedAt)
    const end = Date.parse(capture.endedAt)

    if (
        !Number.isFinite(start) ||
        !Number.isFinite(end) ||
        end < start
    ) {
        return []
    }

    const intervalMillis = 60_000

    const bucketCount = Math.max(
        1,
        Math.ceil(
            (end - start) / intervalMillis
        )
    )

    const timeline: TrafficTimelinePoint[] =
        Array.from(
            { length: bucketCount },
            (_, index) => {

                const timestamp = new Date(
                    start + index * intervalMillis
                ).toISOString()

                return {
                    timestamp,
                    label: timestamp.slice(11, 16),
                    packetCount: 0,
                    bytes: 0,
                }
            }
        )

    for (const packet of packets) {

        const timestamp =
            Date.parse(packet.timestamp)

        if (
            !Number.isFinite(timestamp) ||
            timestamp < start ||
            timestamp > end
        ) {
            continue
        }

        const bucketIndex = Math.min(
            Math.floor(
                (timestamp - start) / intervalMillis
            ),
            bucketCount - 1
        )

        const bucket = timeline[bucketIndex]

        bucket.packetCount += 1
        bucket.bytes += packet.length
    }

    return timeline
}

// ==================================================
// BUILD PROTOCOL DISTRIBUTION
// ==================================================

export function buildProtocolDistribution(
    packets: NetworkPacketResponse[]
): ProtocolStatistic[] {

    const statistics =
        new Map<string, ProtocolStatistic>()

    for (const packet of packets) {

        const protocol =
            packet.protocol.trim().toUpperCase() ||
            'UNKNOWN'

        const existing = statistics.get(protocol)

        if (existing) {

            existing.packetCount += 1
            existing.bytes += packet.length

        } else {

            statistics.set(protocol, {
                protocol,
                packetCount: 1,
                bytes: packet.length,
                percentage: 0,
            })
        }
    }

    return Array.from(statistics.values())
        .map(item => ({
            ...item,
            percentage: packets.length > 0
                ? item.packetCount /
                packets.length * 100
                : 0,
        }))
        .sort((first, second) =>
            second.packetCount - first.packetCount ||
            first.protocol.localeCompare(
                second.protocol
            )
        )
}

// ==================================================
// BUILD ENDPOINT STATISTICS
// ==================================================

export function buildEndpointStatistics(
    packets: NetworkPacketResponse[],
    assets: NetworkAssetResponse[]
): EndpointStatistic[] {

    const assetByIp = new Map(
        assets.map(asset => [
            asset.ipAddress,
            asset,
        ])
    )

    const endpoints =
        new Map<string, EndpointStatistic>()

    function getEndpoint(
        ipAddress: string
    ): EndpointStatistic {

        const existing = endpoints.get(ipAddress)

        if (existing) {
            return existing
        }

        const asset = assetByIp.get(ipAddress)

        const endpoint: EndpointStatistic = {
            ipAddress,
            hostname: asset?.hostname ?? ipAddress,
            assetId: asset?.id ?? null,
            sentPackets: 0,
            receivedPackets: 0,
            sentBytes: 0,
            receivedBytes: 0,
            totalPackets: 0,
            totalBytes: 0,
        }

        endpoints.set(ipAddress, endpoint)

        return endpoint
    }

    for (const packet of packets) {

        const source = getEndpoint(
            packet.sourceIp
        )

        const destination = getEndpoint(
            packet.destinationIp
        )

        source.sentPackets += 1
        source.sentBytes += packet.length

        destination.receivedPackets += 1
        destination.receivedBytes += packet.length
    }

    return Array.from(endpoints.values())
        .map(endpoint => ({
            ...endpoint,
            totalPackets:
                endpoint.sentPackets +
                endpoint.receivedPackets,
            totalBytes:
                endpoint.sentBytes +
                endpoint.receivedBytes,
        }))
        .sort((first, second) =>
            second.totalBytes - first.totalBytes ||
            first.ipAddress.localeCompare(
                second.ipAddress
            )
        )
}

// ==================================================
// BUILD TOP TALKERS
// ==================================================

export function buildTopTalkers(
    packets: NetworkPacketResponse[],
    assets: NetworkAssetResponse[],
    limit = 5
): EndpointStatistic[] {

    return buildEndpointStatistics(
        packets,
        assets
    ).slice(0, Math.max(0, limit))
}

// ==================================================
// BUILD NETWORK ZONE DISTRIBUTION
// ==================================================

export function buildZoneDistribution(
    zones: NetworkZone[],
    assets: NetworkAssetResponse[]
): ZoneStatistic[] {

    return zones.map(zone => {

        const assetCount = assets.filter(
            asset => asset.networkZone === zone.id
        ).length

        return {
            id: zone.id,
            name: zone.name,
            subnet: zone.subnet,
            assetCount,
            percentage: assets.length > 0
                ? assetCount / assets.length * 100
                : 0,
        }
    })
}

// ==================================================
// GET RECENT SECURITY ALERTS
// ==================================================

export function getRecentAlerts(
    alerts: SecurityAlertResponse[],
    limit = 5
): SecurityAlertResponse[] {

    return [...alerts]
        .sort((first, second) =>
            Date.parse(second.timestamp) -
            Date.parse(first.timestamp) ||
            first.id.localeCompare(second.id)
        )
        .slice(0, Math.max(0, limit))
}

// ==================================================
// BUILD NETWORK OVERVIEW STATISTICS
// ==================================================

export function buildNetworkOverviewStatistics(
    challenge: NetWatchResponse
): NetworkOverviewStatistics {

    return {
        totalPackets:
        challenge.packets.length,

        totalAssets:
        challenge.assets.length,

        totalConnections:
        challenge.connections.length,

        totalAlerts:
        challenge.securityAlerts.length,

        totalBytes:
            getTotalTraffic(challenge.packets),

        captureDurationMillis:
            getCaptureDuration(challenge.capture),

        timeline:
            buildTrafficTimeline(
                challenge.packets,
                challenge.capture
            ),

        protocols:
            buildProtocolDistribution(
                challenge.packets
            ),

        topTalkers:
            buildTopTalkers(
                challenge.packets,
                challenge.assets
            ),

        zones:
            buildZoneDistribution(
                challenge.networkZones,
                challenge.assets
            ),

        recentAlerts:
            getRecentAlerts(
                challenge.securityAlerts
            ),
    }
}

// ==================================================
// CREATE DEFAULT PACKET FILTERS
// ==================================================

export function createDefaultPacketFilters(): PacketFiltersState {

    return {
        search: '',
        protocol: 'ALL',
        endpointIp: '',
        sourceIp: '',
        destinationIp: '',
        sourcePort: '',
        destinationPort: '',
        connectionId: '',
        startTime: '',
        endTime: '',
    }
}

// ==================================================
// CHECK ACTIVE PACKET FILTERS
// ==================================================

export function hasActivePacketFilters(
    filters: PacketFiltersState
): boolean {

    return Object.entries(filters).some(
        ([key, value]) =>
            key === 'protocol'
                ? value !== 'ALL'
                : value.trim() !== ''
    )
}

// ==================================================
// GET PACKET PROTOCOL OPTIONS
// ==================================================

export function getPacketProtocols(
    packets: NetworkPacketResponse[]
): string[] {

    return Array.from(
        new Set(
            packets.map(packet => packet.protocol)
        )
    ).sort()
}

// ==================================================
// GET PACKET CONNECTION OPTIONS
// ==================================================

export function getPacketConnectionIds(
    packets: NetworkPacketResponse[]
): string[] {

    return Array.from(
        new Set(
            packets.map(packet => packet.connectionId)
        )
    ).sort()
}

// ==================================================
// GET PACKET ENDPOINT OPTIONS
// ==================================================

export function getPacketEndpointIps(
    packets: NetworkPacketResponse[]
): string[] {

    const addresses = new Set<string>()

    for (const packet of packets) {

        addresses.add(packet.sourceIp)

        addresses.add(packet.destinationIp)
    }

    return Array.from(addresses).sort(
        (first, second) =>
            first.localeCompare(
                second,
                undefined,
                { numeric: true }
            )
    )
}

// ==================================================
// FORMAT PACKET TIME WITH MILLISECONDS
// ==================================================

export function formatPacketTime(
    timestamp: string
): string {

    const date = new Date(timestamp)

    if (Number.isNaN(date.getTime())) {
        return 'Unknown'
    }

    return date.toISOString().slice(11, 23)
}

// ==================================================
// RESOLVE ENDPOINT HOSTNAME
// ==================================================

export function resolveEndpointHostname(
    ipAddress: string,
    assets: NetworkAssetResponse[]
): string {

    return assets.find(
        asset => asset.ipAddress === ipAddress
    )?.hostname ?? ipAddress
}

// ==================================================
// PARSE UTC TIME FILTER
// ==================================================

function parseUtcTimeFilter(
    value: string
): number | null {

    const normalized = value.trim()

    if (!normalized) {
        return null
    }

    const hasTimezone =
        /(?:Z|[+-]\d{2}:\d{2})$/i.test(normalized)

    return Date.parse(
        hasTimezone
            ? normalized
            : `${normalized}Z`
    )
}

// ==================================================
// VALIDATE PACKET FILTERS
// ==================================================

export function validatePacketFilters(
    filters: PacketFiltersState
): string | null {

    const ports = [
        {
            label: 'Source port',
            value: filters.sourcePort,
        },
        {
            label: 'Destination port',
            value: filters.destinationPort,
        },
    ]

    for (const port of ports) {

        const value = port.value.trim()

        if (!value) {
            continue
        }

        const number = Number(value)

        if (
            !/^\d+$/.test(value) ||
            !Number.isInteger(number) ||
            number < 0 ||
            number > 65535
        ) {
            return `${port.label} must be between 0 and 65535.`
        }
    }

    const startTime =
        parseUtcTimeFilter(filters.startTime)

    const endTime =
        parseUtcTimeFilter(filters.endTime)

    if (
        startTime !== null &&
        !Number.isFinite(startTime)
    ) {
        return 'Invalid start time.'
    }

    if (
        endTime !== null &&
        !Number.isFinite(endTime)
    ) {
        return 'Invalid end time.'
    }

    if (
        startTime !== null &&
        endTime !== null &&
        startTime > endTime
    ) {
        return 'Start time must not be after end time.'
    }

    return null
}

// ==================================================
// FILTER NETWORK PACKETS
// ==================================================

export function filterNetworkPackets(
    packets: NetworkPacketResponse[],
    assets: NetworkAssetResponse[],
    filters: PacketFiltersState
): NetworkPacketResponse[] {

    if (validatePacketFilters(filters)) {
        return []
    }

    const keyword =
        filters.search.trim().toLowerCase()

    const endpointIp =
        filters.endpointIp.trim()

    const sourceIp =
        filters.sourceIp.trim()

    const destinationIp =
        filters.destinationIp.trim()

    const sourcePort =
        filters.sourcePort.trim()

    const destinationPort =
        filters.destinationPort.trim()

    const connectionId =
        filters.connectionId.trim()

    const startTime =
        parseUtcTimeFilter(filters.startTime)

    const endTime =
        parseUtcTimeFilter(filters.endTime)

    const hostnameByIp = new Map(
        assets.map(asset => [
            asset.ipAddress,
            asset.hostname.toLowerCase(),
        ])
    )

    return packets.filter(packet => {

        // ==========================================
        // SEARCH
        // ==========================================

        const matchesSearch =
            !keyword ||
            [
                packet.id,
                String(packet.frameNumber),
                packet.connectionId,
                packet.sourceIp,
                packet.destinationIp,
                packet.sourceMac,
                packet.destinationMac,
                packet.protocol,
                packet.transportProtocol,
                packet.info,
                hostnameByIp.get(packet.sourceIp) ?? '',
                hostnameByIp.get(packet.destinationIp) ?? '',
            ].some(value =>
                value.toLowerCase().includes(keyword)
            )

        // ==========================================
        // PROTOCOL
        // ==========================================

        const matchesProtocol =
            filters.protocol === 'ALL' ||
            packet.protocol === filters.protocol

        // ==========================================
        // ENDPOINT IP
        // ==========================================

        const matchesEndpoint =
            !endpointIp ||
            packet.sourceIp === endpointIp ||
            packet.destinationIp === endpointIp

        // ==========================================
        // SOURCE AND DESTINATION IP
        // ==========================================

        const matchesSourceIp =
            !sourceIp ||
            packet.sourceIp === sourceIp

        const matchesDestinationIp =
            !destinationIp ||
            packet.destinationIp === destinationIp

        // ==========================================
        // SOURCE AND DESTINATION PORT
        // ==========================================

        const matchesSourcePort =
            !sourcePort ||
            (
                packet.sourcePort != null &&
                packet.sourcePort === Number(sourcePort)
            )

        const matchesDestinationPort =
            !destinationPort ||
            (
                packet.destinationPort != null &&
                packet.destinationPort === Number(destinationPort)
            )

        // ==========================================
        // CONNECTION ID
        // ==========================================

        const matchesConnection =
            !connectionId ||
            packet.connectionId === connectionId

        // ==========================================
        // UTC TIME RANGE
        // ==========================================

        const timestamp =
            Date.parse(packet.timestamp)

        const matchesStartTime =
            startTime === null ||
            timestamp >= startTime

        const matchesEndTime =
            endTime === null ||
            timestamp <= endTime

        // ==========================================
        // COMBINE FILTER CONDITIONS
        // ==========================================

        return (
            matchesSearch &&
            matchesProtocol &&
            matchesEndpoint &&
            matchesSourceIp &&
            matchesDestinationIp &&
            matchesSourcePort &&
            matchesDestinationPort &&
            matchesConnection &&
            matchesStartTime &&
            matchesEndTime
        )
    })
}

// ==================================================
// CREATE DEFAULT CONNECTION FILTERS
// ==================================================

export function createDefaultConnectionFilters(): ConnectionFiltersState {

    return {
        search: '',
        protocol: 'ALL',
        endpointIp: '',
        state: 'ALL',
    }
}

// ==================================================
// CHECK ACTIVE CONNECTION FILTERS
// ==================================================

export function hasActiveConnectionFilters(
    filters: ConnectionFiltersState
): boolean {

    return (
        filters.search.trim() !== '' ||
        filters.protocol !== 'ALL' ||
        filters.endpointIp.trim() !== '' ||
        filters.state !== 'ALL'
    )
}

// ==================================================
// GET CONNECTION PROTOCOL OPTIONS
// ==================================================

export function getConnectionProtocols(
    connections: NetworkConnectionResponse[]
): string[] {

    return Array.from(
        new Set(
            connections.map(
                connection => connection.protocol
            )
        )
    ).sort()
}

// ==================================================
// GET CONNECTION STATE OPTIONS
// ==================================================

export function getConnectionStates(
    connections: NetworkConnectionResponse[]
): string[] {

    return Array.from(
        new Set(
            connections.map(
                connection => connection.state
            )
        )
    ).sort()
}

// ==================================================
// GET CONNECTION ENDPOINT OPTIONS
// ==================================================

export function getConnectionEndpointIps(
    connections: NetworkConnectionResponse[]
): string[] {

    const addresses = new Set<string>()

    for (const connection of connections) {

        addresses.add(connection.sourceIp)

        addresses.add(connection.destinationIp)
    }

    return Array.from(addresses).sort(
        (first, second) =>
            first.localeCompare(
                second,
                undefined,
                { numeric: true }
            )
    )
}

// ==================================================
// FILTER NETWORK CONNECTIONS
// ==================================================

export function filterNetworkConnections(
    connections: NetworkConnectionResponse[],
    assets: NetworkAssetResponse[],
    filters: ConnectionFiltersState
): NetworkConnectionResponse[] {

    const keyword =
        filters.search.trim().toLowerCase()

    const endpointIp =
        filters.endpointIp.trim()

    const hostnameByIp = new Map(
        assets.map(asset => [
            asset.ipAddress,
            asset.hostname.toLowerCase(),
        ])
    )

    return connections.filter(connection => {

        // ==========================================
        // SEARCH
        // ==========================================

        const matchesSearch =
            !keyword ||
            [
                connection.id,
                connection.sourceIp,
                connection.destinationIp,
                connection.protocol,
                connection.transportProtocol,
                connection.state,
                hostnameByIp.get(
                    connection.sourceIp
                ) ?? '',
                hostnameByIp.get(
                    connection.destinationIp
                ) ?? '',
            ].some(value =>
                value.toLowerCase().includes(keyword)
            )

        // ==========================================
        // PROTOCOL
        // ==========================================

        const matchesProtocol =
            filters.protocol === 'ALL' ||
            connection.protocol === filters.protocol

        // ==========================================
        // ENDPOINT IP
        // ==========================================

        const matchesEndpoint =
            !endpointIp ||
            connection.sourceIp === endpointIp ||
            connection.destinationIp === endpointIp

        // ==========================================
        // CONNECTION STATE
        // ==========================================

        const matchesState =
            filters.state === 'ALL' ||
            connection.state === filters.state

        // ==========================================
        // COMBINE FILTER CONDITIONS
        // ==========================================

        return (
            matchesSearch &&
            matchesProtocol &&
            matchesEndpoint &&
            matchesState
        )
    })
}

// ==================================================
// GET RELATED CONNECTION PACKETS
// ==================================================

export function getConnectionPackets(
    connection: NetworkConnectionResponse,
    packets: NetworkPacketResponse[]
): NetworkPacketResponse[] {

    const packetById = new Map(
        packets.map(packet => [
            packet.id,
            packet,
        ])
    )

    const relatedPackets: NetworkPacketResponse[] = []

    const processedPacketIds = new Set<string>()

    for (const packetId of connection.packetIds) {

        if (processedPacketIds.has(packetId)) {
            continue
        }

        const packet = packetById.get(packetId)

        if (!packet) {
            continue
        }

        if (packet.connectionId !== connection.id) {
            continue
        }

        relatedPackets.push(packet)

        processedPacketIds.add(packetId)
    }

    return relatedPackets
}

// ==================================================
// CREATE DEFAULT ASSET FILTERS
// ==================================================

export function createDefaultAssetFilters(): AssetFiltersState {
    return {
        search: '',
        networkZone: 'ALL',
        deviceType: 'ALL',
    }
}

// ==================================================
// CHECK ACTIVE ASSET FILTERS
// ==================================================

export function hasActiveAssetFilters(
    filters: AssetFiltersState
): boolean {
    return (
        filters.search.trim() !== '' ||
        filters.networkZone !== 'ALL' ||
        filters.deviceType !== 'ALL'
    )
}

// ==================================================
// GET ASSET DEVICE TYPE OPTIONS
// ==================================================

export function getAssetDeviceTypes(
    assets: NetworkAssetResponse[]
): string[] {
    return Array.from(
        new Set(assets.map(asset => asset.deviceType))
    ).sort()
}

// ==================================================
// FORMAT DEVICE TYPE
// ==================================================

export function formatDeviceType(deviceType: string): string {
    return deviceType.trim()
        .toLowerCase()
        .split('_')
        .filter(Boolean)
        .map(word => word.charAt(0).toUpperCase() + word.slice(1))
        .join(' ') || 'Unknown'
}

// ==================================================
// RESOLVE NETWORK ZONE NAME
// ==================================================

export function resolveNetworkZoneName(
    zoneId: string,
    zones: NetworkZone[]
): string {
    return zones.find(zone => zone.id === zoneId)?.name ?? zoneId
}

// ==================================================
// FILTER NETWORK ASSETS
// ==================================================

export function filterNetworkAssets(
    assets: NetworkAssetResponse[],
    zones: NetworkZone[],
    filters: AssetFiltersState
): NetworkAssetResponse[] {
    const keyword = filters.search.trim().toLowerCase()
    const zoneNameById = new Map(zones.map(zone => [zone.id, zone.name]))

    return assets.filter(asset => {
        const matchesSearch = !keyword || [
            asset.id,
            asset.hostname,
            asset.ipAddress,
            asset.macAddress,
            asset.deviceType,
            formatDeviceType(asset.deviceType),
            asset.operatingSystem,
            asset.department,
            asset.networkZone,
            zoneNameById.get(asset.networkZone) ?? '',
            ...asset.services,
        ].some(value => value.toLowerCase().includes(keyword))

        const matchesNetworkZone = filters.networkZone === 'ALL' ||
            asset.networkZone === filters.networkZone

        const matchesDeviceType = filters.deviceType === 'ALL' ||
            asset.deviceType === filters.deviceType

        return matchesSearch && matchesNetworkZone && matchesDeviceType
    })
}

// ==================================================
// GET RELATED ASSET PACKETS
// ==================================================

export function getAssetPackets(
    asset: NetworkAssetResponse,
    packets: NetworkPacketResponse[]
): NetworkPacketResponse[] {
    return packets.filter(packet =>
        packet.sourceIp === asset.ipAddress ||
        packet.destinationIp === asset.ipAddress
    )
}

// ==================================================
// GET RELATED ASSET CONNECTIONS
// ==================================================

export function getAssetConnections(
    asset: NetworkAssetResponse,
    connections: NetworkConnectionResponse[]
): NetworkConnectionResponse[] {
    return connections.filter(connection =>
        connection.sourceIp === asset.ipAddress ||
        connection.destinationIp === asset.ipAddress
    )
}

// ==================================================
// GET ASSET TRAFFIC STATISTICS
// ==================================================

export function getAssetTrafficStatistics(
    asset: NetworkAssetResponse,
    packets: NetworkPacketResponse[]
): EndpointStatistic {
    const relatedPackets = getAssetPackets(asset, packets)
    const statistics = buildEndpointStatistics(relatedPackets, [asset])
        .find(endpoint => endpoint.ipAddress === asset.ipAddress)

    return statistics ?? {
        ipAddress: asset.ipAddress,
        hostname: asset.hostname,
        assetId: asset.id,
        sentPackets: 0,
        receivedPackets: 0,
        sentBytes: 0,
        receivedBytes: 0,
        totalPackets: 0,
        totalBytes: 0,
    }
}

// ==================================================
// SECURITY ALERT FILTERS
// ==================================================

export function createDefaultAlertFilters(): AlertFiltersState {
    return { search: '', severity: 'ALL', relatedPolicyId: 'ALL' }
}

export function hasActiveAlertFilters(filters: AlertFiltersState): boolean {
    return filters.search.trim() !== '' ||
        filters.severity !== 'ALL' || filters.relatedPolicyId !== 'ALL'
}

export function getAlertSeverities(alerts: SecurityAlertResponse[]): string[] {
    return Array.from(new Set(alerts.map(alert => alert.severity))).sort()
}

export function filterSecurityAlerts(
    alerts: SecurityAlertResponse[],
    filters: AlertFiltersState
): SecurityAlertResponse[] {
    const keyword = filters.search.trim().toLowerCase()

    return alerts.filter(alert => {
        const matchesSearch = !keyword || [
            alert.id,
            alert.title,
            alert.description,
            alert.severity,
            ...alert.relatedAssetIds,
            ...alert.relatedConnectionIds,
            ...alert.relatedPacketIds,
            ...alert.relatedPolicyIds,
        ].some(value => value.toLowerCase().includes(keyword))

        const matchesSeverity = filters.severity === 'ALL' ||
            alert.severity === filters.severity

        const matchesPolicy = filters.relatedPolicyId === 'ALL' ||
            (filters.relatedPolicyId === 'NONE'
                ? alert.relatedPolicyIds.length === 0
                : alert.relatedPolicyIds.includes(filters.relatedPolicyId))

        return matchesSearch && matchesSeverity && matchesPolicy
    })
}

// ==================================================
// NETWORK POLICY FILTERS
// ==================================================

export function createDefaultPolicyFilters(): PolicyFiltersState {
    return { search: '', scope: 'ALL' }
}

export function hasActivePolicyFilters(filters: PolicyFiltersState): boolean {
    return filters.search.trim() !== '' || filters.scope !== 'ALL'
}

export function getPolicyScopes(policies: NetworkPolicyResponse[]): string[] {
    return Array.from(new Set(policies.map(policy => policy.scope))).sort()
}

export function filterNetworkPolicies(
    policies: NetworkPolicyResponse[],
    filters: PolicyFiltersState
): NetworkPolicyResponse[] {
    const keyword = filters.search.trim().toLowerCase()

    return policies.filter(policy => {
        const matchesSearch = !keyword || [
            policy.id,
            policy.name,
            policy.description,
            policy.scope,
            policy.status,
            ...policy.rules,
            ...policy.approvedServices,
        ].some(value => value.toLowerCase().includes(keyword))

        const matchesScope = filters.scope === 'ALL' ||
            policy.scope === filters.scope

        return matchesSearch && matchesScope
    })
}

// ==================================================
// RESOLVE RELATED RECORDS
// ==================================================

function resolveRelatedRecords<T extends { id: string }>(
    ids: string[],
    records: T[]
): T[] {
    const recordById = new Map(records.map(record => [record.id, record]))
    const result: T[] = []

    for (const id of new Set(ids)) {
        const record = recordById.get(id)
        if (record) {
            result.push(record)
        }
    }

    return result
}

export function getAlertAssets(
    alert: SecurityAlertResponse,
    assets: NetworkAssetResponse[]
): NetworkAssetResponse[] {
    return resolveRelatedRecords(alert.relatedAssetIds, assets)
}

export function getAlertConnections(
    alert: SecurityAlertResponse,
    connections: NetworkConnectionResponse[]
): NetworkConnectionResponse[] {
    return resolveRelatedRecords(alert.relatedConnectionIds, connections)
}

export function getAlertPackets(
    alert: SecurityAlertResponse,
    packets: NetworkPacketResponse[]
): NetworkPacketResponse[] {
    return resolveRelatedRecords(alert.relatedPacketIds, packets)
}

export function getAlertPolicies(
    alert: SecurityAlertResponse,
    policies: NetworkPolicyResponse[]
): NetworkPolicyResponse[] {
    return resolveRelatedRecords(alert.relatedPolicyIds, policies)
}

export function getPolicyAlerts(
    policy: NetworkPolicyResponse,
    alerts: SecurityAlertResponse[]
): SecurityAlertResponse[] {
    const seen = new Set<string>()
    return alerts.filter(alert => {
        if (seen.has(alert.id) || !alert.relatedPolicyIds.includes(policy.id)) {
            return false
        }
        seen.add(alert.id)
        return true
    })
}

// ==================================================
// SECURITY CENTER STATISTICS
// ==================================================

export interface SecurityAlertStatistics {
    totalAlerts: number
    highAlerts: number
    mediumAlerts: number
    lowAlerts: number
}

export interface NetworkPolicyStatistics {
    totalPolicies: number
    activePolicies: number
    totalRules: number
    totalApprovedServices: number
}

export function buildSecurityAlertStatistics(
    alerts: SecurityAlertResponse[]
): SecurityAlertStatistics {
    return {
        totalAlerts: alerts.length,
        highAlerts: alerts.filter(alert => alert.severity === 'HIGH').length,
        mediumAlerts: alerts.filter(alert => alert.severity === 'MEDIUM').length,
        lowAlerts: alerts.filter(alert => alert.severity === 'LOW').length,
    }
}

export function buildNetworkPolicyStatistics(
    policies: NetworkPolicyResponse[]
): NetworkPolicyStatistics {
    return {
        totalPolicies: policies.length,
        activePolicies: policies.filter(policy => policy.status === 'ACTIVE').length,
        totalRules: policies.reduce((total, policy) => total + policy.rules.length, 0),
        totalApprovedServices: policies.reduce(
            (total, policy) => total + policy.approvedServices.length, 0
        ),
    }
}

// ==================================================
// CHALLENGE CONFIGURATION
// ==================================================

export const NETWATCH_HINT_COUNT = 3

export const INCIDENT_CLASSIFICATION_OPTIONS: ReadonlyArray<{
    value: IncidentClassification
    label: string
}> = [
    { value: 'NORMAL_NETWORK_ACTIVITY', label: 'Normal Network Activity' },
    { value: 'DNS_RESOLUTION_FAILURE', label: 'DNS Resolution Failure' },
    { value: 'NETWORK_PERFORMANCE_ISSUE', label: 'Network Performance Issue' },
    { value: 'INTERNAL_SERVICE_FAILURE', label: 'Internal Service Failure' },
    { value: 'UNAUTHORIZED_OUTBOUND_CONNECTION', label: 'Unauthorized Outbound Connection' },
    { value: 'INSUFFICIENT_EVIDENCE', label: 'Insufficient Evidence' },
]

export function formatChallengeStatus(status: ChallengeStatus): string {
    const labels: Record<ChallengeStatus, string> = {
        NOT_STARTED: 'Not Started',
        IN_PROGRESS: 'In Progress',
        FLAG_UNLOCKED: 'Flag Unlocked',
        COMPLETED: 'Completed',
    }
    return labels[status] ?? 'Unknown'
}

export function formatIncidentClassification(
    classification: IncidentClassification | null
): string {
    if (classification === null) return 'Not selected'
    return INCIDENT_CLASSIFICATION_OPTIONS.find(
        option => option.value === classification
    )?.label ?? 'Unknown'
}

export function isEvidenceLocked(status: ChallengeStatus): boolean {
    return status === 'FLAG_UNLOCKED' || status === 'COMPLETED'
}

export function isValidIncidentClassification(
    value: unknown
): value is IncidentClassification {
    return INCIDENT_CLASSIFICATION_OPTIONS.some(option => option.value === value)
}

// ==================================================
// INVESTIGATION EVIDENCE RESOLUTION
// ==================================================

export interface InvestigationSelection {
    selectedAssetId: string | null
    selectedConnectionId: string | null
    selectedPacketId: string | null
    selectedAlertId: string | null
    incidentClassification: IncidentClassification | null
}

export interface ResolvedInvestigationEvidence {
    asset: NetworkAssetResponse | null
    connection: NetworkConnectionResponse | null
    packet: NetworkPacketResponse | null
    alert: SecurityAlertResponse | null
    incidentClassification: IncidentClassification | null
    selectedFieldCount: number
    isReady: boolean
}

export function resolveInvestigationEvidence(
    challenge: NetWatchResponse,
    selection: InvestigationSelection
): ResolvedInvestigationEvidence {
    const asset = challenge.assets.find(record => record.id === selection.selectedAssetId) ?? null
    const connection = challenge.connections.find(record => record.id === selection.selectedConnectionId) ?? null
    const packet = challenge.packets.find(record => record.id === selection.selectedPacketId) ?? null
    const alert = challenge.securityAlerts.find(record => record.id === selection.selectedAlertId) ?? null
    const incidentClassification = isValidIncidentClassification(selection.incidentClassification)
        ? selection.incidentClassification : null

    const selectedFieldCount = [asset, connection, packet, alert, incidentClassification]
        .filter(value => value !== null).length

    return {
        asset,
        connection,
        packet,
        alert,
        incidentClassification,
        selectedFieldCount,
        isReady: selectedFieldCount === 5,
    }
}

// ==================================================
// CHALLENGE HINT SEQUENCE
// ==================================================

export function getNextHintNumber(
    revealedHints: readonly ChallengeHint[],
    totalHints: number = NETWATCH_HINT_COUNT
): number | null {
    if (!Number.isSafeInteger(totalHints) || totalHints <= 0) return null

    const revealedNumbers = new Set(
        revealedHints.filter(hint => hint.content.trim() !== '')
            .map(hint => hint.number)
    )

    for (let number = 1; number <= totalHints; number++) {
        if (!revealedNumbers.has(number)) return number
    }

    return null
}
