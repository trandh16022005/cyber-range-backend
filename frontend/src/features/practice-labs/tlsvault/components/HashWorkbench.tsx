import { useState } from 'react'
import { Fingerprint } from 'lucide-react'

interface Props {
    plaintext: string
    trustedDigest: string
    digest: string
    disabled: boolean
    onChange: (digest: string) => void
}

export function HashWorkbench({
    plaintext,
    trustedDigest,
    digest,
    disabled,
    onChange,
}: Props) {
    const [working, setWorking] = useState(false)
    const [error, setError] = useState('')

    const matches =
        digest.length === 64 &&
        digest.toLowerCase() ===
            trustedDigest.toLowerCase()

    async function calculateDigest() {
        setWorking(true)
        setError('')
        onChange('')

        try {
            if (!globalThis.crypto?.subtle) {
                throw new Error(
                    'Web Crypto requires HTTPS or localhost.',
                )
            }

            const buffer = await crypto.subtle.digest(
                'SHA-256',
                new TextEncoder().encode(plaintext),
            )

            const hex = Array.from(
                new Uint8Array(buffer),
                byte => byte.toString(16).padStart(2, '0'),
            ).join('')

            onChange(hex)
        } catch (cause) {
            setError(
                cause instanceof Error
                    ? cause.message
                    : 'Unable to calculate SHA-256.',
            )
        } finally {
            setWorking(false)
        }
    }

    return (
        <section className="tls-crypto-tool">
            <div className="tls-tool-heading">
                <Fingerprint size={22} />
                <div>
                    <h3>SHA-256 Integrity Verification</h3>
                    <p>Workbench 03 · Message Integrity</p>
                </div>
            </div>

            <label className="tls-crypto-field">
                <strong>Trusted SHA-256 Digest</strong>
                <textarea
                    readOnly
                    rows={3}
                    value={trustedDigest}
                />
            </label>

            <button
                type="button"
                className="tls-button tls-primary"
                disabled={
                    disabled ||
                    working ||
                    !plaintext
                }
                onClick={() => void calculateDigest()}
            >
                {working
                    ? 'Calculating...'
                    : 'Calculate SHA-256'}
            </button>

            <label className="tls-crypto-field">
                <strong>Calculated Digest</strong>
                <textarea
                    readOnly
                    rows={3}
                    value={digest}
                    placeholder="64 hexadecimal characters"
                />
            </label>

            {error && (
                <div className="tls-notice tls-error">
                    {error}
                </div>
            )}

            {digest && (
                <div
                    className={
                        matches
                            ? 'tls-notice tls-success'
                            : 'tls-notice tls-error'
                    }
                >
                    {matches
                        ? 'Integrity verified: digests match.'
                        : 'Integrity verification failed.'}
                </div>
            )}
        </section>
    )
}
