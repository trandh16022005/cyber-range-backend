import { useState } from 'react'
import { ShieldCheck } from 'lucide-react'

import {
    RSAWorkbench,
    type RsaExercise,
    type RsaAnswer,
} from './RSAWorkbench'

import {
    AESWorkbench,
    type TrainingEnvelope,
} from './AESWorkbench'

import { HashWorkbench } from './HashWorkbench'

import type {
    MissionProgress,
    CryptoAnswer,
} from '../tlsvault.types'

interface Props {
    mission: MissionProgress
    busy: boolean
    onSubmit: (answer: CryptoAnswer) => void
}

interface CryptoContent {
    rsa: RsaExercise
    envelope: TrainingEnvelope
    trustedDigest: string
}

const emptyRsa: RsaAnswer = {
    n: '',
    phi: '',
    d: '',
    ciphertext: '',
    recoveredMessage: '',
}

export function CryptoMission({
    mission,
    busy,
    onSubmit,
}: Props) {
    const content =
        mission.content as Partial<CryptoContent> | null

    const [rsa, setRsa] =
        useState<RsaAnswer>(emptyRsa)

    const [plaintext, setPlaintext] = useState('')
    const [digest, setDigest] = useState('')

    const completed =
        mission.status === 'COMPLETED'

    const disabled = busy || completed

    if (completed) {
        return (
            <div className="tls-notice tls-success">
                Cryptography mission completed.
                Your results have been verified by the backend.
            </div>
        )
    }

    if (
        !content?.rsa ||
        !content.envelope ||
        typeof content.trustedDigest !== 'string'
    ) {
        return (
            <div className="tls-notice tls-error">
                Cryptography dataset is unavailable.
                Refresh the session.
            </div>
        )
    }

    const rsaReady = Object.values(rsa).every(
        value => /^\d{1,20}$/.test(value),
    )

    const digestReady =
        /^[a-f0-9]{64}$/i.test(digest)

    const ready =
        rsaReady &&
        plaintext.length > 0 &&
        digestReady

    return (
        <div className="tls-crypto-mission">
            <RSAWorkbench
                exercise={content.rsa}
                answer={rsa}
                disabled={disabled}
                onChange={setRsa}
            />

            <AESWorkbench
                envelope={content.envelope}
                plaintext={plaintext}
                disabled={disabled}
                onChange={value => {
                    setPlaintext(value)
                    setDigest('')
                }}
            />

            <HashWorkbench
                plaintext={plaintext}
                trustedDigest={content.trustedDigest}
                digest={digest}
                disabled={disabled}
                onChange={setDigest}
            />

            <div className="tls-crypto-tool">
                <div className="tls-tool-heading">
                    <ShieldCheck size={22} />
                    <div>
                        <h3>Cryptography Assessment</h3>
                        <p>Submit results for server validation.</p>
                    </div>
                </div>

                <div className="tls-checklist">
                    <span>
                        {rsaReady ? '✓' : '○'}
                        {' '}RSA calculations entered
                    </span>
                    <span>
                        {plaintext ? '✓' : '○'}
                        {' '}Training message recovered
                    </span>
                    <span>
                        {digestReady ? '✓' : '○'}
                        {' '}SHA-256 calculated
                    </span>
                </div>

                <button
                    type="button"
                    className="tls-button tls-primary"
                    disabled={disabled || !ready}
                    onClick={() =>
                        onSubmit({
                            ...rsa,
                            recoveredPlaintext: plaintext,
                            sha256: digest,
                        })
                    }
                >
                    {busy
                        ? 'Validating...'
                        : 'Validate Cryptography Assessment'}
                </button>
            </div>
        </div>
    )
}
