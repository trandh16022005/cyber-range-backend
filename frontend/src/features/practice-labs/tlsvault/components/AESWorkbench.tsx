import { useState } from 'react'
import { LockKeyhole } from 'lucide-react'

export interface TrainingEnvelope {
    keyBase64: string
    nonceBase64: string
    ciphertextBase64: string
}

interface Props {
    envelope: TrainingEnvelope
    plaintext: string
    disabled: boolean
    onChange: (plaintext: string) => void
}

function decodeBase64(value: string): Uint8Array<ArrayBuffer> {
    const binary = atob(value)
    const bytes = new Uint8Array(binary.length)

    for (let index = 0; index < binary.length; index++) {
        bytes[index] = binary.charCodeAt(index)
    }

    return bytes
}

export function AESWorkbench({
    envelope,
    plaintext,
    disabled,
    onChange,
}: Props) {
    const [working, setWorking] = useState(false)
    const [error, setError] = useState('')
    const [authenticated, setAuthenticated] =
        useState(false)

    async function recoverTrainingMessage() {
        setWorking(true)
        setError('')
        setAuthenticated(false)
        onChange('')

        try {
            if (!globalThis.crypto?.subtle) {
                throw new Error(
                    'Web Crypto requires HTTPS or localhost.',
                )
            }

            const keyBytes =
                decodeBase64(envelope.keyBase64)

            const nonce =
                decodeBase64(envelope.nonceBase64)

            const ciphertext =
                decodeBase64(envelope.ciphertextBase64)

            if (
                keyBytes.length !== 16 ||
                nonce.length !== 12 ||
                ciphertext.length < 16
            ) {
                throw new Error(
                    'Invalid educational AES envelope.',
                )
            }

            const key = await crypto.subtle.importKey(
                'raw',
                keyBytes,
                { name: 'AES-GCM' },
                false,
                ['decrypt'],
            )

            const recovered = await crypto.subtle.decrypt(
                {
                    name: 'AES-GCM',
                    iv: nonce,
                    tagLength: 128,
                    additionalData: new TextEncoder().encode(
                        'TLSVault-Educational-Message-v1',
                    ),
                },
                key,
                ciphertext,
            )

            onChange(
                new TextDecoder('utf-8', {
                    fatal: true,
                }).decode(recovered),
            )

            setAuthenticated(true)
        } catch (cause) {
            setError(
                cause instanceof Error
                    ? cause.message
                    : 'Message authentication failed.',
            )
        } finally {
            setWorking(false)
        }
    }

    return (
        <section className="tls-crypto-tool">
            <div className="tls-tool-heading">
                <LockKeyhole size={22} />
                <div>
                    <h3>AES-128-GCM</h3>
                    <p>Workbench 02 · Authenticated Encryption</p>
                </div>
            </div>

            <div className="tls-crypto-grid">
                <div className="tls-crypto-value">
                    <small>Key Size</small>
                    <strong>128 bits</strong>
                </div>

                <div className="tls-crypto-value">
                    <small>Nonce Size</small>
                    <strong>96 bits</strong>
                </div>

                <div className="tls-crypto-value">
                    <small>Authentication Tag</small>
                    <strong>128 bits</strong>
                </div>
            </div>

            <label className="tls-crypto-field">
                <strong>Provided Training Key</strong>
                <textarea
                    readOnly
                    rows={2}
                    value={envelope.keyBase64}
                />
            </label>

            <label className="tls-crypto-field">
                <strong>Nonce (Base64)</strong>
                <textarea
                    readOnly
                    rows={2}
                    value={envelope.nonceBase64}
                />
            </label>

            <label className="tls-crypto-field">
                <strong>Ciphertext and Authentication Tag</strong>
                <textarea
                    readOnly
                    rows={4}
                    value={envelope.ciphertextBase64}
                />
            </label>

            <div className="tls-notice">
                The key is intentionally supplied for this
                educational exercise. AES-GCM verifies the
                authentication tag before returning plaintext.
            </div>

            <button
                type="button"
                className="tls-button tls-primary"
                disabled={disabled || working}
                onClick={() =>
                    void recoverTrainingMessage()
                }
            >
                {working
                    ? 'Authenticating...'
                    : 'Recover Training Message'}
            </button>

            {error && (
                <div className="tls-notice tls-error">
                    {error}
                </div>
            )}

            {authenticated && (
                <div className="tls-notice tls-success">
                    AES-GCM authentication successful.
                </div>
            )}

            <label className="tls-crypto-field">
                <strong>Recovered Plaintext</strong>
                <textarea
                    readOnly
                    rows={4}
                    value={plaintext}
                    placeholder="Recovered message appears here."
                />
            </label>
        </section>
    )
}
