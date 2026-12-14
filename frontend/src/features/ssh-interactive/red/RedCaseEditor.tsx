import { useState } from 'react'
import { Save, Send, LockKeyhole } from 'lucide-react'

import type {
    SshRedCase,
    SshRedReview,
    SshRedDraftRequest,
} from '../sshInteractive.types'

interface Props {
    definition: SshRedCase
    review: SshRedReview | null
    editable: boolean
    busy: boolean
    onSave: (request: SshRedDraftRequest) => Promise<void>
    onSubmit: (revision: number) => Promise<void>
}

export default function RedCaseEditor({
    definition,
    review,
    editable,
    busy,
    onSave,
    onSubmit,
}: Props) {
    const [findings, setFindings] = useState(
        review?.findings ?? '',
    )

    const [recommendation, setRecommendation] = useState(
        review?.recommendation ?? '',
    )

    const locked =
        review?.status === 'SUBMITTED' ||
        review?.status === 'REVIEWED'

    const canEdit =
        editable &&
        !busy &&
        !locked &&
        review !== null

    const valid =
        findings.trim().length > 0 &&
        findings.trim().length <= 4000 &&
        recommendation.trim().length > 0 &&
        recommendation.trim().length <= 4000

    const dirty =
        findings !== (review?.findings ?? '') ||
        recommendation !== (review?.recommendation ?? '')

    const canSave =
        canEdit &&
        valid &&
        dirty

    const canSubmit =
        canEdit &&
        valid &&
        !dirty &&
        review?.status === 'IN_REVIEW'

    async function save() {
        if (!review || !canSave) return

        await onSave({
            findings: findings.trim(),
            recommendation: recommendation.trim(),
            expectedRevision: review.revision,
        })
    }

    async function submit() {
        if (!review || !canSubmit) return

        const confirmed = window.confirm(
            'Submit this security review? ' +
            'Submitted reports cannot be edited.',
        )

        if (!confirmed) return

        await onSubmit(review.revision)
    }

    return (
        <section className="min-w-0 rounded-xl border bg-white p-5">
            <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                    <p className="text-xs font-semibold uppercase text-red-700">
                        {definition.code}
                    </p>

                    <h2 className="mt-1 text-xl font-bold text-slate-900">
                        {definition.title}
                    </h2>

                    <p className="mt-1 text-xs text-slate-500">
                        {definition.category}
                    </p>
                </div>

                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-medium text-slate-700">
                    {review?.status ?? 'NOT_STARTED'}
                </span>
            </div>

            <div className="mt-5 rounded-lg border border-slate-200 bg-slate-50 p-4">
                <h3 className="text-sm font-semibold text-slate-900">
                    Case description
                </h3>

                <p className="mt-2 whitespace-pre-wrap text-sm leading-6 text-slate-600">
                    {definition.description}
                </p>
            </div>

            <div className="mt-5">
                <h3 className="text-sm font-semibold text-slate-900">
                    Learning objectives
                </h3>

                <ul className="mt-2 list-disc space-y-1 pl-5 text-sm text-slate-600">
                    {definition.learningObjectives.map(
                        (objective, index) => (
                            <li key={index}>
                                {objective}
                            </li>
                        ),
                    )}
                </ul>
            </div>

            {locked && (
                <div className="mt-5 flex items-center gap-2 rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700">
                    <LockKeyhole size={16} />
                    Report submitted and locked.
                </div>
            )}

            {!review && (
                <p className="mt-5 rounded-lg bg-amber-50 p-3 text-sm text-amber-700">
                    Initialize the review cases before writing a report.
                </p>
            )}

            <div className="mt-6 space-y-5">
                <div>
                    <label
                        htmlFor="red-findings"
                        className="text-sm font-semibold text-slate-800"
                    >
                        Security findings
                    </label>

                    <textarea
                        id="red-findings"
                        value={findings}
                        disabled={!canEdit}
                        maxLength={4000}
                        rows={7}
                        onChange={event =>
                            setFindings(event.target.value)
                        }
                        placeholder="Document your security observations and findings."
                        className="mt-2 w-full resize-y rounded-lg border border-slate-300 p-3 text-sm outline-none focus:border-red-500 disabled:bg-slate-50"
                    />

                    <p className="mt-1 text-right text-xs text-slate-500">
                        {findings.length}/4000
                    </p>
                </div>

                <div>
                    <label
                        htmlFor="red-recommendation"
                        className="text-sm font-semibold text-slate-800"
                    >
                        Defensive recommendations
                    </label>

                    <textarea
                        id="red-recommendation"
                        value={recommendation}
                        disabled={!canEdit}
                        maxLength={4000}
                        rows={7}
                        onChange={event =>
                            setRecommendation(event.target.value)
                        }
                        placeholder="Document your risk assessment and defensive recommendations."
                        className="mt-2 w-full resize-y rounded-lg border border-slate-300 p-3 text-sm outline-none focus:border-red-500 disabled:bg-slate-50"
                    />

                    <p className="mt-1 text-right text-xs text-slate-500">
                        {recommendation.length}/4000
                    </p>
                </div>
            </div>

            {dirty && canEdit && (
                <p className="mt-3 text-xs text-amber-700">
                    Unsaved changes. Save your draft before submitting.
                </p>
            )}

            <div className="mt-5 flex flex-wrap justify-end gap-3 border-t pt-5">
                <button
                    type="button"
                    disabled={!canSave}
                    onClick={() => void save()}
                    className="inline-flex items-center gap-2 rounded-lg border px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-40"
                >
                    <Save size={16} />
                    Save draft
                </button>

                <button
                    type="button"
                    disabled={!canSubmit}
                    onClick={() => void submit()}
                    className="inline-flex items-center gap-2 rounded-lg bg-red-700 px-4 py-2 text-sm font-medium text-white hover:bg-red-800 disabled:opacity-40"
                >
                    <Send size={16} />
                    Submit review
                </button>
            </div>
        </section>
    )
}
