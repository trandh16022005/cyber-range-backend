import { isAxiosError } from 'axios'

import type {
    OSIVaultMissionAnswer,
    OSIVaultMissionStatus,
    OSIVaultMissionType,
    OSIVaultRecord,
} from './osivault.types'

// ==================================================
// CONFIGURATION
// ==================================================

export const OSIVAULT_LAB_SLUG = 'osivault'

export const OSIVAULT_CATEGORY_SLUG =
    'security-fundamentals'

export const OSIVAULT_WORKSPACE_TYPE =
    'OSIVAULT'

export const OSIVAULT_WORKSPACE_VERSION = 1

export const OSIVAULT_CHALLENGE_PATH =
    '/practice-labs/security-fundamentals/osivault'

export const OSIVAULT_CATEGORY_PATH =
    '/practice-labs/categories/security-fundamentals'

export const OSIVAULT_API_PATH =
    '/practice/security-fundamentals/osivault'

export const OSIVAULT_MAX_SCORE = 1000

export const OSIVAULT_TOTAL_MISSIONS = 21

export const OSIVAULT_TOTAL_LAYERS = 7

// ==================================================
// LABELS
// ==================================================

export const missionStatusLabels:
    Record<OSIVaultMissionStatus, string> = {

    LOCKED: 'Locked',
    AVAILABLE: 'Available',
    IN_PROGRESS: 'In Progress',
    COMPLETED: 'Completed',
}

export const missionStatusStyles:
    Record<OSIVaultMissionStatus, string> = {

    LOCKED: 'border-slate-700 bg-slate-800 text-slate-500',

    AVAILABLE: 'border-cyan-500/30 bg-cyan-500/10 text-cyan-300',

    IN_PROGRESS: 'border-amber-500/30 bg-amber-500/10 text-amber-300',

    COMPLETED: 'border-emerald-500/30 bg-emerald-500/10 text-emerald-300',
}

export const missionTypeLabels:
    Record<OSIVaultMissionType, string> = {

    INVESTIGATION: 'Investigation',
    ANALYSIS: 'Analysis',
    RECONSTRUCTION: 'Reconstruction',
}

// ==================================================
// ANSWER UTILITIES
// ==================================================

export function createEmptyAnswer(): OSIVaultMissionAnswer {

    return {
        selectedIds: [],
        orderedIds: [],
        text: '',
        fields: {},
    }
}

// ==================================================
// SCORE UTILITIES
// ==================================================

export function formatScore(score: number): string {

    if (!Number.isFinite(score)) {
        return '0'
    }

    return new Intl.NumberFormat('en-US', {
        maximumFractionDigits: 2,
    }).format(score)
}

export function calculateProgress(
    completed: number,
    total: number,
): number {

    if (
        !Number.isFinite(completed) ||
        !Number.isFinite(total) ||
        total <= 0
    ) {
        return 0
    }

    return Math.min(
        100,
        Math.max(0, (completed / total) * 100),
    )
}

// ==================================================
// MISSION UTILITIES
// ==================================================

export function isMissionAccessible(
    status: OSIVaultMissionStatus,
): boolean {

    return status !== 'LOCKED'
}

export function isMissionSubmittable(
    status: OSIVaultMissionStatus,
): boolean {

    return status === 'AVAILABLE'
        || status === 'IN_PROGRESS'
}

export function getMissionLayerNumber(
    missionId: string,
): number | null {

    const match =
        /^L([1-7])-M[1-3]$/.exec(missionId)

    return match
        ? Number(match[1])
        : null
}

// ==================================================
// RECORD UTILITIES
// ==================================================

export function getRecordId(
    record: OSIVaultRecord,
): string {

    return typeof record.id === 'string'
        ? record.id
        : ''
}

export function formatRecordValue(
    value: unknown,
): string {

    if (value === null || value === undefined) {
        return '—'
    }

    if (typeof value === 'string') {
        return value
    }

    if (
        typeof value === 'number' ||
        typeof value === 'boolean'
    ) {
        return String(value)
    }

    try {
        return JSON.stringify(value, null, 2) ?? '—'
    } catch {
        return '—'
    }
}

// ==================================================
// ERROR HANDLING
// ==================================================

export function getOSIVaultErrorMessage(
    error: unknown,
): string {

    if (isAxiosError(error)) {

        const status = error.response?.status

        if (status === 401) {
            return 'Phiên đăng nhập không hợp lệ hoặc đã hết hạn.'
        }

        if (status === 403) {
            return 'Bạn không có quyền truy cập OSIVault.'
        }

        if (status === 404) {
            return 'Không tìm thấy tài nguyên OSIVault.'
        }

        if (status === 409) {
            return 'Trạng thái phiên không còn đồng bộ. Vui lòng tải lại.'
        }

        if (status === 429) {
            return 'Quá nhiều yêu cầu. Vui lòng thử lại sau.'
        }

        if (status !== undefined && status >= 500) {
            return 'Máy chủ đang gặp lỗi. Vui lòng thử lại.'
        }

        if (!error.response) {
            return 'Không thể kết nối đến máy chủ.'
        }

        return 'Yêu cầu không hợp lệ hoặc không thể thực hiện.'
    }

    if (error instanceof Error) {
        return error.message
    }

    return 'Đã xảy ra lỗi không xác định.'
}
