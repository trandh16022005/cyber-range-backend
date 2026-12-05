import { useState } from 'react'

import {
    Check,
    Copy,
    Download,
    Eye,
    FileJson,
    FileLock,
    FileText,
    FolderOpen,
    X,
} from 'lucide-react'

import type {
    AESVaultResource,
} from '../aesvault.types'

interface ChallengeResourcesProps {
    resources: AESVaultResource[]
    disabled?: boolean
}

function getResourceIcon(resource: AESVaultResource) {

    switch (resource.id) {

        case 'encrypted-message':
            return FileLock

        case 'crypto-config':
            return FileJson

        default:
            return FileText
    }
}

function ChallengeResources({
                                resources,
                                disabled = false,
                            }: ChallengeResourcesProps) {

    const [selectedResourceId, setSelectedResourceId] =
        useState<string | null>(null)

    const [copied, setCopied] =
        useState(false)

    const [copyError, setCopyError] =
        useState<string | null>(null)

    const selectedResource = resources.find(
        resource => resource.id === selectedResourceId,
    )

    function handlePreview(resourceId: string) {

        setSelectedResourceId(
            current =>
                current === resourceId
                    ? null
                    : resourceId,
        )

        setCopied(false)
        setCopyError(null)
    }

    function handleDownload(resource: AESVaultResource) {

        const blob = new Blob(
            [resource.content],
            {
                type: `${resource.contentType};charset=utf-8`,
            },
        )

        const url = URL.createObjectURL(blob)

        const link = document.createElement('a')

        link.href = url
        link.download = resource.filename

        document.body.appendChild(link)

        link.click()

        link.remove()

        window.setTimeout(() => {
            URL.revokeObjectURL(url)
        }, 1000)
    }

    async function handleCopy() {

        if (!selectedResource) {
            return
        }

        try {

            await navigator.clipboard.writeText(
                selectedResource.content,
            )

            setCopied(true)
            setCopyError(null)

        } catch {

            setCopied(false)

            setCopyError(
                'Unable to copy. Please select and copy the content manually.',
            )
        }
    }

    return (

        <section className="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">

            {/* HEADER */}

            <div className="mb-5 flex items-start gap-3">

                <div className="rounded-lg bg-blue-50 p-2.5 text-blue-600">

                    <FolderOpen className="h-5 w-5" />

                </div>

                <div className="flex-1">

                    <h2 className="text-lg font-semibold text-slate-900">
                        Challenge Resources
                    </h2>

                    <p className="mt-1 text-sm text-slate-500">
                        Analyze the provided cryptographic artifacts.
                    </p>

                </div>

                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-600">
                    {resources.length} files
                </span>

            </div>

            {/* EMPTY STATE */}

            {resources.length === 0 && (

                <div className="rounded-lg border border-dashed border-slate-300 bg-slate-50 p-8 text-center">

                    <FolderOpen className="mx-auto mb-3 h-8 w-8 text-slate-400" />

                    <p className="text-sm font-medium text-slate-700">
                        No resources available
                    </p>

                    <p className="mt-1 text-sm text-slate-500">
                        Start the challenge to generate your resources.
                    </p>

                </div>

            )}

            {/* RESOURCE LIST */}

            <div className="space-y-3">

                {resources.map(resource => {

                    const ResourceIcon =
                        getResourceIcon(resource)

                    const selected =
                        resource.id === selectedResourceId

                    return (

                        <div
                            key={resource.id}
                            className={`flex flex-wrap items-center gap-3 rounded-lg border p-3 transition-colors ${
                                selected
                                    ? 'border-blue-300 bg-blue-50/50'
                                    : 'border-slate-200 bg-white hover:bg-slate-50'
                            }`}
                        >

                            <div className="rounded-lg bg-blue-50 p-2.5 text-blue-600">

                                <ResourceIcon className="h-5 w-5" />

                            </div>

                            <div className="min-w-0 flex-1">

                                <p className="break-all text-sm font-semibold text-slate-800">
                                    {resource.filename}
                                </p>

                                <p className="mt-1 text-xs text-slate-500">
                                    {resource.description}
                                </p>

                            </div>

                            <div className="flex items-center gap-2">

                                <button
                                    type="button"
                                    disabled={disabled}
                                    title="Preview resource"
                                    aria-label={`Preview ${resource.filename}`}
                                    aria-expanded={selected}
                                    onClick={() =>
                                        handlePreview(resource.id)
                                    }
                                    className="rounded-lg border border-slate-200 bg-white p-2 text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
                                >

                                    <Eye className="h-4 w-4" />

                                </button>

                                <button
                                    type="button"
                                    disabled={disabled}
                                    title="Download resource"
                                    aria-label={`Download ${resource.filename}`}
                                    onClick={() =>
                                        handleDownload(resource)
                                    }
                                    className="rounded-lg border border-slate-200 bg-white p-2 text-slate-600 transition hover:border-blue-300 hover:text-blue-600 disabled:cursor-not-allowed disabled:opacity-50"
                                >

                                    <Download className="h-4 w-4" />

                                </button>

                            </div>

                        </div>

                    )
                })}

            </div>

            {/* RESOURCE PREVIEW */}

            {selectedResource && (

                <div className="mt-5 overflow-hidden rounded-lg border border-slate-200">

                    <div className="flex flex-wrap items-center gap-2 border-b border-slate-200 bg-slate-50 px-4 py-3">

                        <FileText className="h-4 w-4 text-slate-500" />

                        <span className="min-w-0 flex-1 break-all text-sm font-semibold text-slate-700">

                            {selectedResource.filename}

                        </span>

                        <button
                            type="button"
                            disabled={disabled}
                            onClick={() => void handleCopy()}
                            className="inline-flex items-center gap-1.5 rounded-md px-2 py-1.5 text-xs font-medium text-slate-600 hover:bg-slate-200 disabled:opacity-50"
                        >

                            {copied ? (

                                <Check className="h-4 w-4 text-green-600" />

                            ) : (

                                <Copy className="h-4 w-4" />

                            )}

                            {copied ? 'Copied' : 'Copy'}

                        </button>

                        <button
                            type="button"
                            aria-label="Close resource preview"
                            onClick={() => {
                                setSelectedResourceId(null)
                                setCopied(false)
                                setCopyError(null)
                            }}
                            className="rounded-md p-1.5 text-slate-500 hover:bg-slate-200"
                        >

                            <X className="h-4 w-4" />

                        </button>

                    </div>

                    <pre className="max-h-80 overflow-auto whitespace-pre-wrap break-all bg-slate-50 p-4 font-mono text-sm leading-relaxed text-slate-800">

                        {selectedResource.content}

                    </pre>

                    {copyError && (

                        <p
                            role="alert"
                            className="border-t border-red-100 bg-red-50 px-4 py-2 text-xs text-red-700"
                        >

                            {copyError}

                        </p>

                    )}

                </div>

            )}

        </section>

    )
}

export default ChallengeResources