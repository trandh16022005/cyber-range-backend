export type OSIVaultToolLayer = 1 | 2 | 3 | 4 | 5 | 6 | 7

export type OSIVaultToolId =
    | 'signal-analyzer'
    | 'signal-filter'
    | 'binary-workspace'
    | 'frame-inspector'
    | 'integrity-checker'
    | 'payload-workspace'
    | 'packet-explorer'
    | 'topology-viewer'
    | 'fragment-workspace'
    | 'segment-inspector'
    | 'sequence-workspace'
    | 'stream-viewer'
    | 'session-analyzer'
    | 'timeline-explorer'
    | 'session-state-viewer'
    | 'format-inspector'
    | 'encoding-converter'
    | 'protocol-inspector'
    | 'message-builder'
    | 'message-verifier'

export type OSIVaultToolDefinition = {
    id: OSIVaultToolId
    layer: OSIVaultToolLayer
    title: string
    description: string
}

export type OSIVaultToolRecord = Record<string, unknown>

export type OSIVaultToolMetadata = Record<string, unknown>

export type OSIVaultToolContext = {
    missionId: string
    layerNumber: OSIVaultToolLayer
    toolId: string
    instruction: string
    records: readonly OSIVaultToolRecord[]
    metadata: OSIVaultToolMetadata
    disabled: boolean
}
