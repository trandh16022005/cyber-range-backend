import { useState } from 'react'

import type { FormEvent } from 'react'

import {
    AlertCircle,
    Check,
    CheckCircle2,
    Copy,
    Eye,
    EyeOff,
    Loader2,
    LockKeyhole,
    RotateCcw,
} from 'lucide-react'

import {
    AESVAULT_LIMITS,
} from '../aesvault.types'

import type {
    AESVaultCryptoInfo,
    DecryptionFormData,
    DecryptResponse,
} from '../aesvault.types'

interface DecryptionToolProps {
    cryptoInfo: AESVaultCryptoInfo
    disabled?: boolean
    busy?: boolean
    result: DecryptResponse | null
    onDecrypt: (
        data: DecryptionFormData,
    ) => Promise<void>
    onClearResult: () => void
}

function DecryptionTool({
                            cryptoInfo,
                            disabled = false,
                            busy = false,
                            result,
                            onDecrypt,
                            onClearResult,
                        }: DecryptionToolProps) {

    const [ciphertext, setCiphertext] =
        useState('')

    const [key, setKey] =
        useState('')

    const [iv, setIv] =
        useState('')

    const [showKey, setShowKey] =
        useState(false)

    const [validationError, setValidationError] =
        useState<string | null>(null)

    const [copied, setCopied] =
        useState(false)

    const [copyError, setCopyError] =
        useState<string | null>(null)

    const keyByteLength =
        new TextEncoder().encode(key).length

    const normalizedIv =
        iv.trim()

    const expectedIvLength =
        cryptoInfo.ivLengthBytes * 2

    const validKey =
        keyByteLength === cryptoInfo.keyLengthBytes

    const validIv =
        normalizedIv.length === expectedIvLength &&
        /^[0-9a-fA-F]+$/.test(normalizedIv)

    const canSubmit =
        !disabled &&
        !busy &&
        ciphertext.trim().length > 0 &&
        validKey &&
        validIv

    function validate(): string | null {

        if (!ciphertext.trim()) {

            return 'Ciphertext is required.'
        }

        if (!validKey) {

            return `The secret key must contain exactly ${cryptoInfo.keyLengthBytes} UTF-8 bytes.`
        }

        if (!validIv) {

            return `The IV must contain exactly ${expectedIvLength} hexadecimal characters.`
        }

        try {

            const decoded =
                window.atob(ciphertext.trim())

            if (
                decoded.length === 0 ||
                decoded.length % 16 !== 0
            ) {

                return 'Invalid AES ciphertext length.'
            }

        } catch {

            return 'Ciphertext must be valid Base64.'
        }

        return null
    }

    async function handleSubmit(
        event: FormEvent<HTMLFormElement>,
    ) {

        event.preventDefault()

        if (disabled || busy) {
            return
        }

        const error = validate()

        setValidationError(error)

        setCopied(false)
        setCopyError(null)

        onClearResult()

        if (error) {
            return
        }

        await onDecrypt({
            ciphertext: ciphertext.trim(),
            key,
            iv: normalizedIv,
        })
    }

    function handleClear() {

        setCiphertext('')
        setKey('')
        setIv('')

        setShowKey(false)

        setValidationError(null)

        setCopied(false)
        setCopyError(null)

        onClearResult()
    }

    async function handleCopyOutput() {

        if (!result?.plaintext) {
            return
        }

        try {

            await navigator.clipboard.writeText(
                result.plaintext,
            )

            setCopied(true)
            setCopyError(null)

        } catch {

            setCopied(false)

            setCopyError(
                'Unable to copy. Please copy the output manually.',
            )
        }
    }

    return (

        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            {/* HEADER */}

            <div className="mb-5 flex items-start gap-3">

                <div className="rounded-lg bg-blue-50 p-2.5 text-blue-600">

                    <LockKeyhole className="h-5 w-5" />

                </div>

                <div>

                    <h2 className="text-lg font-semibold text-slate-900">
                        AES Decryption Tool
                    </h2>

                    <p className="mt-1 text-sm text-slate-500">
                        Recover the encrypted training message.
                    </p>

                </div>

            </div>

            {/* CRYPTOGRAPHIC PARAMETERS */}

            <div className="mb-6 grid grid-cols-1 gap-3 sm:grid-cols-3">

                <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">

                    <p className="text-xs text-slate-500">
                        Algorithm
                    </p>

                    <p className="mt-1 text-sm font-semibold text-slate-800">
                        {cryptoInfo.algorithm}
                    </p>

                </div>

                <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">

                    <p className="text-xs text-slate-500">
                        Mode
                    </p>

                    <p className="mt-1 text-sm font-semibold text-slate-800">
                        {cryptoInfo.mode}
                    </p>

                </div>

                <div className="rounded-lg border border-slate-200 bg-slate-50 p-3">

                    <p className="text-xs text-slate-500">
                        Padding
                    </p>

                    <p className="mt-1 text-sm font-semibold text-slate-800">
                        {cryptoInfo.padding}
                    </p>

                </div>

            </div>

            {/* DECRYPTION FORM */}

            <form
                onSubmit={handleSubmit}
                className="space-y-5"
            >

                {/* CIPHERTEXT */}

                <div>

                    <label
                        htmlFor="aesvault-ciphertext"
                        className="mb-2 block text-sm font-medium text-slate-700"
                    >

                        Ciphertext ({cryptoInfo.encoding})

                    </label>

                    <textarea
                        id="aesvault-ciphertext"
                        value={ciphertext}
                        disabled={disabled || busy}
                        maxLength={
                            AESVAULT_LIMITS.MAX_CIPHERTEXT_LENGTH
                        }
                        onChange={event => {
                            setCiphertext(event.target.value)
                            setValidationError(null)
                        }}
                        rows={5}
                        spellCheck={false}
                        placeholder="Paste the encrypted message here..."
                        className="w-full resize-y rounded-lg border border-slate-300 px-3 py-3 font-mono text-sm text-slate-800 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                    />

                </div>

                {/* SECRET KEY */}

                <div>

                    <div className="mb-2 flex flex-wrap items-center justify-between gap-2">

                        <label
                            htmlFor="aesvault-key"
                            className="text-sm font-medium text-slate-700"
                        >

                            Secret Key ({cryptoInfo.keyEncoding})

                        </label>

                        <span className={`text-xs font-medium ${
                            validKey
                                ? 'text-green-600'
                                : keyByteLength > cryptoInfo.keyLengthBytes
                                    ? 'text-red-600'
                                    : 'text-slate-500'
                        }`}>

                            {keyByteLength} / {cryptoInfo.keyLengthBytes} bytes

                        </span>

                    </div>

                    <div className="relative">

                        <input
                            id="aesvault-key"
                            type={showKey ? 'text' : 'password'}
                            value={key}
                            disabled={disabled || busy}
                            maxLength={
                                AESVAULT_LIMITS.MAX_KEY_LENGTH
                            }
                            onChange={event => {
                                setKey(event.target.value)
                                setValidationError(null)
                            }}
                            autoComplete="off"
                            spellCheck={false}
                            placeholder="Enter the recovery key"
                            className="w-full rounded-lg border border-slate-300 px-3 py-2.5 pr-12 font-mono text-sm text-slate-800 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                        />

                        <button
                            type="button"
                            disabled={disabled || busy}
                            aria-label={
                                showKey
                                    ? 'Hide secret key'
                                    : 'Show secret key'
                            }
                            onClick={() =>
                                setShowKey(current => !current)
                            }
                            className="absolute inset-y-0 right-0 flex items-center px-3 text-slate-500 hover:text-slate-800 disabled:opacity-50"
                        >

                            {showKey ? (

                                <EyeOff className="h-4 w-4" />

                            ) : (

                                <Eye className="h-4 w-4" />

                            )}

                        </button>

                    </div>

                    <p className="mt-1.5 text-xs text-slate-500">

                        The key must contain exactly{' '}
                        {cryptoInfo.keyLengthBytes} UTF-8 bytes.

                    </p>

                </div>

                {/* INITIALIZATION VECTOR */}

                <div>

                    <div className="mb-2 flex flex-wrap items-center justify-between gap-2">

                        <label
                            htmlFor="aesvault-iv"
                            className="text-sm font-medium text-slate-700"
                        >

                            Initialization Vector ({cryptoInfo.ivEncoding})

                        </label>

                        <span className={`text-xs font-medium ${
                            validIv
                                ? 'text-green-600'
                                : 'text-slate-500'
                        }`}>

                            {normalizedIv.length} / {expectedIvLength} characters

                        </span>

                    </div>

                    <input
                        id="aesvault-iv"
                        type="text"
                        value={iv}
                        disabled={disabled || busy}
                        maxLength={
                            AESVAULT_LIMITS.MAX_IV_LENGTH
                        }
                        onChange={event => {
                            setIv(event.target.value)
                            setValidationError(null)
                        }}
                        autoComplete="off"
                        spellCheck={false}
                        placeholder="Enter the hexadecimal IV"
                        className="w-full rounded-lg border border-slate-300 px-3 py-2.5 font-mono text-sm text-slate-800 outline-none transition focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                    />

                </div>

                {/* VALIDATION ERROR */}

                {validationError && (

                    <div
                        role="alert"
                        className="flex items-start gap-2 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700"
                    >

                        <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />

                        <span>
                            {validationError}
                        </span>

                    </div>

                )}

                {/* ACTIONS */}

                <div className="flex flex-wrap items-center gap-3">

                    <button
                        type="submit"
                        disabled={!canSubmit}
                        className="inline-flex flex-1 items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-3 text-sm font-semibold text-white transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                    >

                        {busy ? (

                            <Loader2 className="h-4 w-4 animate-spin" />

                        ) : (

                            <LockKeyhole className="h-4 w-4" />

                        )}

                        {busy
                            ? 'Processing...'
                            : 'Decrypt Message'}

                    </button>

                    <button
                        type="button"
                        disabled={disabled || busy}
                        onClick={handleClear}
                        className="inline-flex items-center justify-center gap-2 rounded-lg border border-slate-300 px-4 py-3 text-sm font-medium text-slate-600 transition hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-50"
                    >

                        <RotateCcw className="h-4 w-4" />

                        Clear Inputs

                    </button>

                </div>

            </form>

            {/* DECRYPTION OUTPUT */}

            <div className="mt-6 border-t border-slate-200 pt-5">

                <div className="mb-3 flex items-center justify-between gap-2">

                    <h3 className="text-sm font-semibold text-slate-800">
                        Decryption Output
                    </h3>

                    {result?.successful && result.plaintext && (

                        <button
                            type="button"
                            onClick={() => void handleCopyOutput()}
                            className="inline-flex items-center gap-1.5 rounded-md px-2 py-1.5 text-xs font-medium text-slate-600 hover:bg-slate-100"
                        >

                            {copied ? (

                                <Check className="h-4 w-4 text-green-600" />

                            ) : (

                                <Copy className="h-4 w-4" />

                            )}

                            {copied ? 'Copied' : 'Copy Output'}

                        </button>

                    )}

                </div>

                {!result && (

                    <div className="min-h-28 rounded-lg border border-dashed border-slate-300 bg-slate-50 p-4">

                        <p className="text-sm text-slate-500">
                            Recovered message will appear here.
                        </p>

                    </div>

                )}

                {result && (

                    <div
                        role="status"
                        className={`overflow-hidden rounded-lg border ${
                            result.successful
                                ? 'border-green-200 bg-green-50'
                                : 'border-red-200 bg-red-50'
                        }`}
                    >

                        <div className={`flex items-start gap-2 p-3 text-sm font-medium ${
                            result.successful
                                ? 'text-green-700'
                                : 'text-red-700'
                        }`}>

                            {result.successful ? (

                                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0" />

                            ) : (

                                <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />

                            )}

                            <span>
                                {result.message}
                            </span>

                        </div>

                        {result.successful && result.plaintext && (

                            <pre className="max-h-80 overflow-auto whitespace-pre-wrap break-words border-t border-green-200 bg-white/70 p-4 font-mono text-sm leading-relaxed text-slate-800">

                                {result.plaintext}

                            </pre>

                        )}

                    </div>

                )}

                {copyError && (

                    <p
                        role="alert"
                        className="mt-2 text-xs text-red-600"
                    >

                        {copyError}

                    </p>

                )}

            </div>

        </section>

    )
}

export default DecryptionTool