import api from '../../services/api'

import type {
    RuntimeApiResponse,
    RuntimeStatusResponse,
} from './runtime.types'

function unwrap(
    response: RuntimeApiResponse<RuntimeStatusResponse>,
): RuntimeStatusResponse {
    if (!response.success || !response.data) {
        throw new Error('Runtime status response is unavailable.')
    }

    return response.data
}

export const runtimeService = {

    async getStatus(
        signal?: AbortSignal,
    ): Promise<RuntimeStatusResponse> {

        const response = await api.get<
            RuntimeApiResponse<RuntimeStatusResponse>
        >('/runtime/status', {
            signal,
            timeout: 10000,
        })

        return unwrap(response.data)
    },

    async refresh(
        signal?: AbortSignal,
    ): Promise<RuntimeStatusResponse> {

        const response = await api.post<
            RuntimeApiResponse<RuntimeStatusResponse>
        >('/runtime/refresh', undefined, {
            signal,
            timeout: 90000,
        })

        return unwrap(response.data)
    },
}