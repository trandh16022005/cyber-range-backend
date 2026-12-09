import {
    AlertTriangle,
    RotateCcw,
    X,
} from 'lucide-react'

import { useEffect, useRef } from 'react'

interface OSIVaultResetDialogProps {
    open: boolean
    busy: boolean
    onClose: () => void
    onConfirm: () => void
}

export default function OSIVaultResetDialog({
                                                open,
                                                busy,
                                                onClose,
                                                onConfirm,
                                            }: OSIVaultResetDialogProps) {

    const dialogRef =
        useRef<HTMLDialogElement>(null)

    useEffect(() => {

        const dialog = dialogRef.current

        if (!dialog) {
            return
        }

        if (open && !dialog.open) {
            dialog.showModal()
        }

        if (!open && dialog.open) {
            dialog.close()
        }

    }, [open])

    return (
        <dialog
            ref={dialogRef}
            aria-labelledby="osivault-reset-title"
            aria-describedby="osivault-reset-description"
            onCancel={event => {
                event.preventDefault()

                if (!busy) {
                    onClose()
                }
            }}
            className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-2xl border border-slate-700 bg-slate-950 p-0 text-white shadow-2xl backdrop:bg-black/80"
        >
            <div className="p-6">

                <div className="flex items-start justify-between gap-4">

                    <div className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-3 text-amber-400">
                        <AlertTriangle size={28} />
                    </div>

                    <button
                        type="button"
                        aria-label="Close reset dialog"
                        disabled={busy}
                        onClick={onClose}
                        className="rounded-lg p-2 text-slate-400 hover:bg-slate-800 disabled:opacity-40"
                    >
                        <X size={20} />
                    </button>

                </div>

                <h2
                    id="osivault-reset-title"
                    className="mt-5 text-xl font-bold"
                >
                    Reset Recovery Operation?
                </h2>

                <p
                    id="osivault-reset-description"
                    className="mt-3 text-sm leading-6 text-slate-400"
                >
                    A new recovery attempt will be created.
                    Your current workstation progress will
                    be replaced by a new session.
                </p>

                <div className="mt-5 space-y-3 rounded-xl border border-slate-800 bg-slate-900 p-4 text-sm text-slate-300">

                    <p>• Current mission progress will restart.</p>

                    <p>• Collected artifacts will not carry over.</p>

                    <p>• Recovered layer keys will not carry over.</p>

                    <p>• A new simulated dataset will be generated.</p>

                    <p>• Previous best scores remain subject to the server's progress policy.</p>

                </div>

                <div className="mt-6 flex flex-wrap justify-end gap-3">

                    <button
                        type="button"
                        autoFocus
                        disabled={busy}
                        onClick={onClose}
                        className="rounded-lg border border-slate-700 px-4 py-2.5 text-sm text-slate-300 hover:bg-slate-800 disabled:opacity-40"
                    >
                        Cancel
                    </button>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={onConfirm}
                        className="inline-flex items-center gap-2 rounded-lg bg-red-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-red-600 disabled:opacity-40"
                    >
                        <RotateCcw size={16} />

                        {busy
                            ? 'Resetting...'
                            : 'Confirm Reset'}
                    </button>

                </div>

            </div>
        </dialog>
    )
}
