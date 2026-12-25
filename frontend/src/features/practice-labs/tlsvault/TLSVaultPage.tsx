import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'

import {
    RefreshCw,
    ShieldCheck,
    ArrowRight,
    ArrowLeft,
} from 'lucide-react'

import { TLSVaultHeader } from './components/TLSVaultHeader'
import { MissionNavigator } from './components/MissionNavigator'
import { ProtocolAnalyzer } from './components/ProtocolAnalyzer'
import { CryptoMission } from './components/CryptoMission'
import { PolicyMission } from './components/PolicyMission'
import { HintPanel } from './components/HintPanel'
import { FinalDebrief } from './components/FinalDebrief'

import { useTLSVaultSession } from './hooks/useTLSVaultSession'

import { MISSION_INFO } from './tlsvault.types'
import type { MissionId } from './tlsvault.types'

import './tlsvault.css'

export default function TLSVaultPage() {
    const navigate = useNavigate()
    const lab = useTLSVaultSession()

    const [selection, setSelection] =
        useState<MissionId | null>(null)

    const [confirmReset, setConfirmReset] =
        useState(false)

    useEffect(() => {
        if (lab.feedback?.correct) {
            setSelection(null)
        }
    }, [lab.feedback])

    const session = lab.session
    const missions = session?.missions ?? []

    const active = missions.find(
        mission =>
            mission.status !== 'LOCKED' &&
            mission.status !== 'COMPLETED',
    )

    const selected = missions.find(
        mission =>
            mission.mission === selection &&
            mission.status !== 'LOCKED',
    ) ?? active ?? missions.find(
        mission => mission.status === 'COMPLETED',
    )

    const info = selected
        ? MISSION_INFO[selected.mission]
        : null

    const started = session?.attemptId != null

    return (
        <div className="tlsvault">
            <button
                type="button"
                className="tls-button"
                style={{
                    marginBottom: 16,
                    width: 'fit-content',
                }}
                onClick={() => navigate('/practice-labs/categories/cryptography')}
            >
                <ArrowLeft size={16} />
                Back to Cryptography
            </button>

            <TLSVaultHeader session={session} />

            <div className="tls-toolbar">
                <span>
                    {session?.incidentId ??
                        'Cryptography Investigation'}
                </span>

                <div className="tls-actions">
                    <button
                        type="button"
                        className="tls-button"
                        disabled={lab.busy || lab.loading}
                        onClick={() => void lab.reload()}
                    >
                        <RefreshCw size={16} />
                        Refresh
                    </button>

                    {started && (
                        <button
                            type="button"
                            className="tls-button tls-danger"
                            disabled={lab.busy || lab.loading}
                            onClick={() => setConfirmReset(true)}
                        >
                            Reset Session
                        </button>
                    )}
                </div>
            </div>

            {lab.error && (
                <div
                    className="tls-notice tls-error"
                    role="alert"
                >
                    {lab.error}
                </div>
            )}

            {lab.loading ? (
                <div className="tls-panel">
                    Loading TLSVault workspace...
                </div>
            ) : !started ? (
                <section className="tls-panel tls-welcome">
                    <ShieldCheck size={44} />

                    <div className="tls-eyebrow">
                        INCIDENT BRIEFING
                    </div>

                    <h2>The Broken Handshake</h2>

                    <p>
                        Review a fictional communication
                        security incident, explore cryptographic
                        principles, and evaluate secure policies.
                    </p>

                    <div className="tls-briefing-grid">
                        <div>3 Linked Missions</div>
                        <div>100 Maximum Points</div>
                        <div>No Time Limit</div>
                    </div>

                    <button
                        type="button"
                        className="tls-button tls-primary"
                        disabled={
                            lab.busy ||
                            !session ||
                            session.status !== 'NOT_STARTED'
                        }
                        onClick={() => void lab.start()}
                    >
                        Start Investigation
                        <ArrowRight size={18} />
                    </button>
                </section>
            ) : (
                <div className="tls-workspace">
                    <MissionNavigator
                        missions={missions}
                        selected={selected?.mission ?? null}
                        disabled={lab.busy}
                        onSelect={setSelection}
                    />

                    <main className="tls-panel">
                        {session?.completed && (
                            <FinalDebrief
                                key={session.attemptId}
                                session={session}
                                busy={lab.busy}
                                onReset={() =>
                                    setConfirmReset(true)
                                }
                            />
                        )}

                        {!session?.completed && info && selected && (
                            <>
                                <div className="tls-eyebrow">
                                    MISSION {info.number} / 03
                                </div>

                                <h2>{info.title}</h2>
                                <p>{info.description}</p>

                                <div className="tls-divider" />

                                <div className="tls-mission-summary">
                                    <span>
                                        Maximum: {info.maxScore}
                                    </span>
                                    <span>
                                        Attempts: {selected.attempts}
                                    </span>
                                    <span>
                                        Hint penalty: {selected.hintPenalty}
                                    </span>
                                </div>

                                {selected.mission === 'HTTPS_ANALYSIS' ? (
                                    <ProtocolAnalyzer
                                        key={`${session?.attemptId}-${selected.mission}`}
                                        mission={selected}
                                        busy={lab.busy}
                                        onSubmit={answer =>
                                            void lab.submit(
                                                'HTTPS_ANALYSIS',
                                                answer,
                                            )
                                        }
                                    />
                                ) : selected.mission === 'CRYPTOGRAPHIC_RECOVERY' ? (
                                    <CryptoMission
                                        key={`${session?.attemptId}-${selected.mission}`}
                                        mission={selected}
                                        busy={lab.busy}
                                        onSubmit={answer =>
                                            void lab.submit(
                                                'CRYPTOGRAPHIC_RECOVERY',
                                                answer,
                                            )
                                        }
                                    />
                                ) : (
                                    <PolicyMission
                                        key={`${session?.attemptId}-${selected.mission}`}
                                        mission={selected}
                                        busy={lab.busy}
                                        onSubmit={answer =>
                                            void lab.submit(
                                                'SECURE_COMMUNICATION',
                                                answer,
                                            )
                                        }
                                    />
                                )}

                                {lab.feedback && (
                                    <div
                                        role="status"
                                        className={
                                            lab.feedback.correct
                                                ? 'tls-notice tls-success'
                                                : 'tls-notice'
                                        }
                                    >
                                        {lab.feedback.message}
                                    </div>
                                )}

                                <HintPanel
                                    mission={selected}
                                    busy={lab.busy}
                                    onReveal={level =>
                                        void lab.hint(
                                            selected.mission,
                                            level,
                                        )
                                    }
                                />

                                {selected.missionKey && (
                                    <div className="tls-key">
                                        {selected.missionKey}
                                    </div>
                                )}
                            </>
                        )}

                        
                    </main>
                </div>
            )}

            {confirmReset && (
                <div className="tls-overlay">
                    <section
                        className="tls-dialog"
                        role="dialog"
                        aria-modal="true"
                        aria-labelledby="tls-reset-title"
                    >
                        <h2 id="tls-reset-title">
                            Reset Investigation?
                        </h2>

                        <p>
                            Start a new attempt with a new
                            training dataset. Your current
                            attempt will end.
                        </p>

                        <div className="tls-actions">
                            <button
                                type="button"
                                className="tls-button"
                                onClick={() =>
                                    setConfirmReset(false)
                                }
                            >
                                Cancel
                            </button>

                            <button
                                type="button"
                                className="tls-button tls-primary"
                                disabled={lab.busy}
                                onClick={() => {
                                    setConfirmReset(false)
                                    setSelection(null)
                                    void lab.reset()
                                }}
                            >
                                Reset
                            </button>
                        </div>
                    </section>
                </div>
            )}

            <footer className="tls-footer">
                TLSVault · Academic Cryptography Workstation
                · Synthetic Training Data
            </footer>
        </div>
    )
}
