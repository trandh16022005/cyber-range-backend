import { useState } from 'react'
import { ShieldCheck } from 'lucide-react'

import {
    CertificateInspector,
    type CertificateRecord,
} from './CertificateInspector'

import {
    SecurityPolicyPanel,
    type SecurityControls,
} from './SecurityPolicyPanel'

import type {
    MissionProgress,
    PolicyAnswer,
} from '../tlsvault.types'

interface Props {
    mission: MissionProgress
    busy: boolean
    onSubmit: (answer: PolicyAnswer) => void
}

const initialControls: SecurityControls = {
    enforceHttps: false,
    enableHsts: false,
    requireTls13: false,
    disableLegacyRsaTransport: false,
    validateCertificateChain: false,
    verifyHostname: false,
}

export function PolicyMission({
    mission,
    busy,
    onSubmit,
}: Props) {
    const [certificateId, setCertificateId] =
        useState('')

    const [controls, setControls] =
        useState<SecurityControls>(initialControls)

    const rawCertificates =
        mission.content?.certificates

    const certificates = Array.isArray(rawCertificates)
        ? rawCertificates as CertificateRecord[]
        : []

    const completed =
        mission.status === 'COMPLETED'

    const disabled = busy || completed

    const selectedCertificate = certificates.some(
        certificate => certificate.id === certificateId,
    )

    const enabledCount =
        Object.values(controls).filter(Boolean).length

    if (completed) {
        return (
            <div className="tls-notice tls-success">
                Secure communication assessment completed.
                Your certificate selection and security
                policy have been verified by the backend.
            </div>
        )
    }

    if (certificates.length === 0) {
        return (
            <div
                className="tls-notice tls-error"
                role="alert"
            >
                Certificate dataset is unavailable.
                Refresh the session.
            </div>
        )
    }

    return (
        <div className="tls-crypto-mission">
            <CertificateInspector
                certificates={certificates}
                selectedId={certificateId}
                disabled={disabled}
                onSelect={setCertificateId}
            />

            <SecurityPolicyPanel
                controls={controls}
                disabled={disabled}
                onChange={setControls}
            />

            <section className="tls-crypto-tool">
                <div className="tls-tool-heading">
                    <ShieldCheck size={22} />
                    <div>
                        <h3>Secure Communication Assessment</h3>
                        <p>
                            Submit the selected certificate
                            and policy for server validation.
                        </p>
                    </div>
                </div>

                <div className="tls-checklist">
                    <span>
                        Certificate:
                        {' '}
                        {certificateId || 'Not selected'}
                    </span>

                    <span>
                        Security controls:
                        {' '}
                        {enabledCount} / 6 selected
                    </span>

                    <span>
                        Maximum mission score: 30 points
                    </span>
                </div>

                <button
                    type="button"
                    className="tls-button tls-primary"
                    disabled={
                        disabled ||
                        !selectedCertificate
                    }
                    onClick={() =>
                        onSubmit({
                            certificateId,
                            ...controls,
                        })
                    }
                >
                    {busy
                        ? 'Validating...'
                        : 'Validate Security Policy'}
                </button>
            </section>
        </div>
    )
}
