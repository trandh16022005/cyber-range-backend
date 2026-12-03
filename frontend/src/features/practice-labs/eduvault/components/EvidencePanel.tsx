import { useEffect, useState } from 'react'
import { ClipboardList, Trash2, Plus } from 'lucide-react'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultSessionResponse,
    EduVaultTableSchema,
} from '../eduvault.types'

interface EvidencePanelProps {
    missionNumber: number
    session: EduVaultSessionResponse
    busy: boolean
    onUpdate: (
        operation: () => Promise<EduVaultSessionResponse>
    ) => Promise<void>
}

export default function EvidencePanel({
                                          missionNumber,
                                          session,
                                          busy,
                                          onUpdate,
                                      }: EvidencePanelProps) {

    const [tables, setTables] =
        useState<EduVaultTableSchema[]>([])

    const [tableName, setTableName] = useState('')
    const [recordId, setRecordId] = useState('')
    const [observation, setObservation] = useState('')
    const [error, setError] = useState<string | null>(null)

    const evidence = session.evidence.filter(
        item => item.missionNumber === missionNumber
    )

    const canEdit =
        session.active &&
        session.attemptId != null &&
        !busy

    useEffect(() => {
        let active = true

        eduVaultService.getTables()
            .then(result => {
                if (active) setTables(result)
            })
            .catch(() => {
                if (active) {
                    setError('Không thể tải danh sách bảng.')
                }
            })

        return () => {
            active = false
        }
    }, [])

    async function collectEvidence() {
        const id = Number(recordId)

        if (
            !canEdit ||
            session.attemptId == null ||
            !tables.some(table => table.tableName === tableName) ||
            !Number.isSafeInteger(id) ||
            id <= 0 ||
            !observation.trim()
        ) {
            setError('Vui lòng nhập thông tin bằng chứng hợp lệ.')
            return
        }

        setError(null)

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
            missionNumber,
            tableName,
            recordId: id,
            observation: observation.trim(),
        }

        await onUpdate(async () => {
            const result =
                await eduVaultService.collectEvidence(request)

            setRecordId('')
            setObservation('')

            return result
        })
    }

    async function removeEvidence(evidenceId: string) {
        if (!canEdit || session.attemptId == null) return

        if (!window.confirm(
            'Xóa bằng chứng có thể ảnh hưởng đến kết quả xác minh nhiệm vụ. Tiếp tục?'
        )) return

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
        }

        await onUpdate(() =>
            eduVaultService.removeEvidence(
                evidenceId,
                request
            )
        )
    }

    return (
        <section className="space-y-5 rounded-xl border
                            border-slate-200 bg-white p-5">

            <header className="flex items-center gap-3">
                <ClipboardList className="text-blue-600" />

                <div>
                    <h3 className="font-bold text-slate-900">
                        Evidence Collection
                    </h3>

                    <p className="text-xs text-slate-500">
                        Mission {missionNumber} · {evidence.length} evidence
                    </p>
                </div>
            </header>

            {!session.active && (
                <p className="rounded-lg bg-slate-50 p-3
                              text-sm text-slate-600">
                    Cần phiên thực hành đang hoạt động để chỉnh sửa bằng chứng.
                </p>
            )}

            {error && (
                <p role="alert" className="text-sm text-red-700">
                    {error}
                </p>
            )}

            <form
                className="space-y-4 rounded-lg border
                           border-slate-200 p-4"
                onSubmit={event => {
                    event.preventDefault()
                    void collectEvidence()
                }}
            >
                <fieldset disabled={!canEdit} className="space-y-4">

                    <label className="block text-sm font-medium">
                        Database Table

                        <select
                            required
                            value={tableName}
                            onChange={event =>
                                setTableName(event.target.value)
                            }
                            className="mt-2 w-full rounded-lg border
                                       border-slate-200 bg-white p-3"
                        >
                            <option value="">Select table</option>

                            {tables.map(table => (
                                <option
                                    key={table.tableName}
                                    value={table.tableName}
                                >
                                    {table.tableName}
                                </option>
                            ))}
                        </select>
                    </label>

                    <label className="block text-sm font-medium">
                        Record ID

                        <input
                            required
                            type="number"
                            min={1}
                            step={1}
                            value={recordId}
                            onChange={event =>
                                setRecordId(event.target.value)
                            }
                            className="mt-2 w-full rounded-lg border
                                       border-slate-200 p-3"
                        />
                    </label>

                    <label className="block text-sm font-medium">
                        Observation

                        <textarea
                            required
                            rows={4}
                            maxLength={2000}
                            value={observation}
                            onChange={event =>
                                setObservation(event.target.value)
                            }
                            placeholder="Describe your security observation..."
                            className="mt-2 w-full rounded-lg border
                                       border-slate-200 p-3"
                        />
                    </label>

                    <p className="text-right text-xs text-slate-500">
                        {observation.length}/2000
                    </p>

                    <button
                        type="submit"
                        disabled={!canEdit}
                        className="inline-flex items-center gap-2
                                   rounded-lg bg-blue-600 px-4 py-2
                                   text-sm text-white disabled:opacity-50"
                    >
                        <Plus size={16} />
                        Collect Evidence
                    </button>

                </fieldset>
            </form>

            <div className="space-y-3">
                <h4 className="font-semibold">
                    Collected Evidence
                </h4>

                {evidence.length === 0 && (
                    <p className="text-sm text-slate-500">
                        No evidence collected.
                    </p>
                )}

                {evidence.map(item => (
                    <article
                        key={item.evidenceId}
                        className="rounded-lg border
                                   border-slate-200 p-4"
                    >
                        <div className="flex items-center
                                        justify-between gap-3">

                            <span className="font-mono text-sm
                                             font-medium text-blue-700">
                                {item.tableName} #{item.recordId}
                            </span>

                            <button
                                type="button"
                                disabled={!canEdit}
                                aria-label="Remove evidence"
                                onClick={() =>
                                    void removeEvidence(item.evidenceId)
                                }
                                className="rounded-lg p-2 text-red-600
                                           hover:bg-red-50
                                           disabled:opacity-40"
                            >
                                <Trash2 size={17} />
                            </button>
                        </div>

                        <p className="mt-3 whitespace-pre-wrap
                                      break-words text-sm text-slate-700">
                            {item.observation}
                        </p>

                        <p className="mt-3 text-xs text-slate-500">
                            {new Date(item.collectedAt).toLocaleString()}
                        </p>
                    </article>
                ))}
            </div>
        </section>
    )
}