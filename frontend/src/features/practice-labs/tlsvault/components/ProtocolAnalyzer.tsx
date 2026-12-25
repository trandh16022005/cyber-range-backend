import { useState } from 'react'
import { Globe, ShieldCheck } from 'lucide-react'

import type {
    MissionProgress,
    ProtocolAnswer,
} from '../tlsvault.types'

interface ConnectionRecord {
    id: string
    hostname: string
    previousProtocol: string
    currentProtocol: string
    previousTlsVersion: string
    currentTlsVersion: string
}

interface Props {
    mission: MissionProgress
    busy: boolean
    onSubmit: (answer: ProtocolAnswer) => void
}

export function ProtocolAnalyzer({
    mission,
    busy,
    onSubmit,
}: Props) {
    const records = (
        mission.content?.connections ?? []
    ) as ConnectionRecord[]

    const [httpSessions, setHttpSessions] =
        useState<string[]>([])

    const [legacySessions, setLegacySessions] =
        useState<string[]>([])

    const [reviewed, setReviewed] =
        useState(false)

    const completed =
        mission.status === 'COMPLETED'

    const disabled = busy || completed

    function toggle(
        values: string[],
        id: string,
    ): string[] {
        return values.includes(id)
            ? values.filter(value => value !== id)
            : [...values, id]
    }

    return (
        <section className="tls-protocol">
            <div className="tls-tool-heading">
                <Globe size={22} />
                <div>
                    <h3>Connection Analyzer</h3>
                    <p>Simulated connection records</p>
                </div>
            </div>

            <div className="tls-table-wrap">
                <table className="tls-data-table">
                    <thead>
                        <tr>
                            <th>Session</th>
                            <th>Hostname</th>
                            <th>Previous Protocol</th>
                            <th>Current Protocol</th>
                            <th>Previous TLS</th>
                            <th>Current TLS</th>
                        </tr>
                    </thead>
                    <tbody>
                        {records.map(record => (
                            <tr key={record.id}>
                                <td>{record.id}</td>
                                <td>{record.hostname}</td>
                                <td>{record.previousProtocol}</td>
                                <td>{record.currentProtocol}</td>
                                <td>{record.previousTlsVersion}</td>
                                <td>{record.currentTlsVersion}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>

            <div className="tls-assessment">
                <div className="tls-tool-heading">
                    <ShieldCheck size={22} />
                    <div>
                        <h3>Security Assessment</h3>
                        <p>Classify the connection records.</p>
                    </div>
                </div>

                <fieldset disabled={disabled}>
                    <legend>
                        Insecure HTTP Sessions
                    </legend>

                    {records.map(record => (
                        <label
                            key={record.id}
                            className="tls-choice"
                        >
                            <input
                                type="checkbox"
                                checked={
                                    httpSessions.includes(
                                        record.id,
                                    )
                                }
                                onChange={() =>
                                    setHttpSessions(previous =>
                                        toggle(previous, record.id),
                                    )
                                }
                            />
                            <span>{record.id}</span>
                            <small>{record.hostname}</small>
                        </label>
                    ))}
                </fieldset>

                <fieldset disabled={disabled}>
                    <legend>
                        Legacy TLS Sessions
                    </legend>

                    {records.map(record => (
                        <label
                            key={record.id}
                            className="tls-choice"
                        >
                            <input
                                type="checkbox"
                                checked={
                                    legacySessions.includes(
                                        record.id,
                                    )
                                }
                                onChange={() =>
                                    setLegacySessions(previous =>
                                        toggle(previous, record.id),
                                    )
                                }
                            />
                            <span>{record.id}</span>
                            <small>{record.hostname}</small>
                        </label>
                    ))}
                </fieldset>

                {!completed && (
                    <>
                        <label className="tls-choice">
                            <input
                                type="checkbox"
                                disabled={busy}
                                checked={reviewed}
                                onChange={event =>
                                    setReviewed(
                                        event.target.checked,
                                    )
                                }
                            />
                            <span>
                                I have identified the downgrade
                                evidence in the simulated records.
                            </span>
                        </label>

                        <button
                            type="button"
                            className="tls-button tls-primary"
                            disabled={
                                disabled ||
                                !reviewed ||
                                records.length === 0
                            }
                            onClick={() =>
                                onSubmit({
                                    insecureHttpSessions:
                                        httpSessions,
                                    legacyTlsSessions:
                                        legacySessions,
                                    downgradeEvidenceIdentified:
                                        reviewed,
                                })
                            }
                        >
                            {busy
                                ? 'Validating...'
                                : 'Validate Assessment'}
                        </button>
                    </>
                )}

                {completed && (
                    <div className="tls-notice tls-success">
                        Mission completed successfully.
                    </div>
                )}
            </div>
        </section>
    )
}
