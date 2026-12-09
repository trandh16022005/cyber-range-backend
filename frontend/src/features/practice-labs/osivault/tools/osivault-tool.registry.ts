import type {
    OSIVaultToolDefinition,
    OSIVaultToolLayer,
} from './osivault-tool.types'

export const OSIVAULT_TOOL_REGISTRY:
    readonly OSIVaultToolDefinition[] = [

    // Layer 1 - Physical

    {
        id: 'signal-analyzer',
        layer: 1,
        title: 'Signal Analyzer',
        description: 'Inspect simulated signal characteristics.',
    },
    {
        id: 'signal-filter',
        layer: 1,
        title: 'Signal Filter',
        description: 'Distinguish valid samples from noise.',
    },
    {
        id: 'binary-workspace',
        layer: 1,
        title: 'Binary Workspace',
        description: 'Reconstruct a simulated binary sequence.',
    },

    // Layer 2 - Data Link

    {
        id: 'frame-inspector',
        layer: 2,
        title: 'Frame Inspector',
        description: 'Examine simulated frame structures.',
    },
    {
        id: 'integrity-checker',
        layer: 2,
        title: 'Frame Integrity Checker',
        description: 'Compare frame integrity information.',
    },
    {
        id: 'payload-workspace',
        layer: 2,
        title: 'Payload Workspace',
        description: 'Inspect frame payload information.',
    },

    // Layer 3 - Network

    {
        id: 'packet-explorer',
        layer: 3,
        title: 'Packet Explorer',
        description: 'Classify simulated network records.',
    },
    {
        id: 'topology-viewer',
        layer: 3,
        title: 'Network Topology Viewer',
        description: 'Visualize fictional network observations.',
    },
    {
        id: 'fragment-workspace',
        layer: 3,
        title: 'Fragment Workspace',
        description: 'Reconstruct simulated packet fragments.',
    },

    // Layer 4 - Transport

    {
        id: 'segment-inspector',
        layer: 4,
        title: 'Segment Inspector',
        description: 'Examine simulated transport segments.',
    },
    {
        id: 'sequence-workspace',
        layer: 4,
        title: 'Sequence Workspace',
        description: 'Organize records by sequence information.',
    },
    {
        id: 'stream-viewer',
        layer: 4,
        title: 'Stream Viewer',
        description: 'Inspect reconstructed data streams.',
    },

    // Layer 5 - Session

    {
        id: 'session-analyzer',
        layer: 5,
        title: 'Session Analyzer',
        description: 'Examine fictional session records.',
    },
    {
        id: 'timeline-explorer',
        layer: 5,
        title: 'Timeline Explorer',
        description: 'Organize session events chronologically.',
    },
    {
        id: 'session-state-viewer',
        layer: 5,
        title: 'Session State Viewer',
        description: 'Inspect simulated recovery states.',
    },

    // Layer 6 - Presentation

    {
        id: 'format-inspector',
        layer: 6,
        title: 'Format Inspector',
        description: 'Identify simulated data formats.',
    },
    {
        id: 'encoding-converter',
        layer: 6,
        title: 'Encoding Converter',
        description: 'Explore educational data encodings.',
    },
    {
        id: 'integrity-checker',
        layer: 6,
        title: 'Data Integrity Checker',
        description: 'Compare recovered data integrity records.',
    },

    // Layer 7 - Application

    {
        id: 'protocol-inspector',
        layer: 7,
        title: 'Protocol Inspector',
        description: 'Inspect fictional application messages.',
    },
    {
        id: 'message-builder',
        layer: 7,
        title: 'Message Builder',
        description: 'Reconstruct fragmented messages.',
    },
    {
        id: 'message-verifier',
        layer: 7,
        title: 'Message Verifier',
        description: 'Examine message verification records.',
    },
]

export function resolveOSIVaultTool(
    layerNumber: number,
    toolId: string,
): OSIVaultToolDefinition | undefined {

    return OSIVAULT_TOOL_REGISTRY.find(
        tool =>
            tool.layer === layerNumber &&
            tool.id === toolId,
    )
}

export function getOSIVaultLayerTools(
    layerNumber: OSIVaultToolLayer,
): readonly OSIVaultToolDefinition[] {

    return OSIVAULT_TOOL_REGISTRY.filter(
        tool => tool.layer === layerNumber,
    )
}
