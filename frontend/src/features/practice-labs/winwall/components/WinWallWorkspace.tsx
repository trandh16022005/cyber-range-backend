import { useRef, useState } from 'react'

import {
    ShieldCheck,
    ListFilter,
    Flag,
    Plus,
    Play,
    RotateCcw,
    RefreshCw,
    ClipboardCheck,
    Lightbulb,
    Loader2,
} from 'lucide-react'

import { isAxiosError } from 'axios'

import FirewallOverview from './FirewallOverview'
import InboundRules from './InboundRules'
import RuleDialog from './RuleDialog'
import ChallengePanel from './ChallengePanel'

import { winwallService } from '../winwallService'

import type {
    AttemptRequest,
    ConfigurationCheck,
    FirewallProfile,
    FirewallRule,
    RuleFormData,
    WinWallSession,
    WinWallTab,
    WinWallWorkspaceInfo,
} from '../winwall.types'

interface Props {
    workspace: WinWallWorkspaceInfo
    initialSession: WinWallSession
}

const navigation = [
    {
        id: 'overview',
        label: 'Overview',
        icon: ShieldCheck,
    },
    {
        id: 'inbound',
        label: 'Inbound Rules',
        icon: ListFilter,
    },
    {
        id: 'challenge',
        label: 'Challenge',
        icon: Flag,
    },
] as const

const actionClass =
    'flex w-full items-center gap-2 rounded px-2 py-2 text-left text-xs text-slate-700 hover:bg-blue-50 disabled:opacity-40'

export default function WinWallWorkspace({
    workspace,
    initialSession,
}: Props) {

    const [session, setSession] = useState(initialSession)

    const [tab, setTab] =
        useState<WinWallTab>('overview')

    const [busy, setBusy] = useState(false)

    const [error, setError] = useState('')

    const [notice, setNotice] = useState('')

    const [checks, setChecks] =
        useState<ConfigurationCheck[]>([])

    const [issuedFlag, setIssuedFlag] = useState('')

    const [dialogOpen, setDialogOpen] = useState(false)

    const [editingRule, setEditingRule] =
        useState<FirewallRule | null>(null)

    const lock = useRef(false)

    function getAttempt(): AttemptRequest {

        if (session.attemptId == null) {
            throw new Error('Start the lab first.')
        }

        return {
            attemptId: session.attemptId,
            revision: session.revision,
        }
    }

    function clearValidation() {
        setChecks([])
        setIssuedFlag('')
    }

    async function execute(
        operation: () => Promise<void>,
    ): Promise<void> {

        if (lock.current) {
            return
        }

        lock.current = true

        setBusy(true)
        setError('')
        setNotice('')

        try {
            await operation()
        } catch (exception) {

            if (isAxiosError(exception)) {
                setError(
                    exception.response?.data?.message ??
                    'Unable to complete the request.',
                )
            } else {
                setError(
                    exception instanceof Error
                        ? exception.message
                        : 'An unexpected error occurred.',
                )
            }
        } finally {
            lock.current = false
            setBusy(false)
        }
    }

    async function start() {

        await execute(async () => {
            setSession(await winwallService.start())
            clearValidation()
            setNotice('Practice session started.')
        })
    }

    async function refresh() {

        await execute(async () => {
            setSession(await winwallService.getSession())
            clearValidation()
            setNotice('Session refreshed.')
        })
    }

    async function reset() {

        if (
            !window.confirm(
                'Reset this lab? Current configuration will be discarded.',
            )
        ) {
            return
        }

        await execute(async () => {
            const updated = await winwallService.reset(getAttempt())

            setSession(updated)
            clearValidation()
            setTab('overview')
            setNotice('Practice session reset.')
        })
    }

    async function updateProfile(
        profile: FirewallProfile,
        enabled: boolean,
    ) {

        await execute(async () => {
            const updated = await winwallService.updateProfile({
                ...getAttempt(),
                profile,
                enabled,
            })

            setSession(updated)
            clearValidation()
        })
    }

    function openCreateDialog() {
        setEditingRule(null)
        setDialogOpen(true)
    }

    function openEditDialog(rule: FirewallRule) {
        setEditingRule(rule)
        setDialogOpen(true)
    }

    async function saveRule(data: RuleFormData) {

        await execute(async () => {

            const request = {
                ...getAttempt(),
                ...data,
            }

            const updated = editingRule
                ? await winwallService.updateRule(
                    editingRule.id,
                    request,
                )
                : await winwallService.createRule(request)

            setSession(updated)
            clearValidation()
            setDialogOpen(false)
            setEditingRule(null)
            setTab('inbound')
            setNotice('Firewall rule saved.')
        })
    }

    async function toggleRule(rule: FirewallRule) {

        await execute(async () => {
            const updated = await winwallService.updateRuleStatus(
                rule.id,
                {
                    ...getAttempt(),
                    enabled: !rule.enabled,
                },
            )

            setSession(updated)
            clearValidation()
        })
    }

    async function removeRule(rule: FirewallRule) {

        if (!window.confirm(`Delete "${rule.name}"?`)) {
            return
        }

        await execute(async () => {
            const updated = await winwallService.removeRule(
                rule.id,
                getAttempt(),
            )

            setSession(updated)
            clearValidation()
            setNotice('Firewall rule removed.')
        })
    }

    async function checkConfiguration() {

        await execute(async () => {
            const result =
                await winwallService.checkConfiguration(
                    getAttempt(),
                )

            setSession(result.session)
            setChecks(result.checks)
            setIssuedFlag('')
            setTab('challenge')

            if (result.passed) {
                setNotice('All configuration requirements passed.')
            }
        })
    }

    async function issueFlag() {

        await execute(async () => {
            const result = await winwallService.issueFlag(
                getAttempt(),
            )

            setIssuedFlag(result.flag)
            setTab('challenge')
            setNotice('Challenge flag issued.')
        })
    }

    async function submitFlag(flag: string) {

        await execute(async () => {
            const result = await winwallService.submitFlag({
                ...getAttempt(),
                flag,
            })

            setSession(result.session)

            if (result.successful) {
                setIssuedFlag('')
                setNotice(result.message)
            } else {
                setError(result.message)
            }
        })
    }

    async function revealHint() {

        await execute(async () => {
            const updated = await winwallService.revealHint(
                getAttempt(),
            )

            setSession(updated)
            setTab('challenge')
        })
    }

    const disabled = busy || !session.active

    return (
        <section className="overflow-hidden rounded-md border border-slate-300 bg-white text-slate-800 shadow-sm">

            <header className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-300 bg-slate-100 px-4 py-3">
                <div className="flex items-center gap-2">
                    <ShieldCheck className="h-6 w-6 text-blue-600" />

                    <div>
                        <h1 className="font-semibold">
                            {workspace.challengeName}
                        </h1>

                        <p className="text-xs text-slate-500">
                            Windows Firewall Simulation
                        </p>
                    </div>
                </div>

                <div className="flex items-center gap-3 text-xs">
                    {busy && (
                        <Loader2 className="h-4 w-4 animate-spin text-blue-600" />
                    )}

                    <span className="rounded border border-slate-300 bg-white px-2 py-1">
                        {session.status.replace(/_/g, ' ')}
                    </span>

                    <span className="font-semibold">
                        {session.score}/{session.maxScore} pts
                    </span>
                </div>
            </header>

            {error && (
                <div
                    role="alert"
                    className="border-b border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {notice && (
                <div
                    role="status"
                    className="border-b border-green-200 bg-green-50 px-4 py-3 text-sm text-green-700"
                >
                    {notice}
                </div>
            )}

            <div className="grid min-h-[600px] grid-cols-1 lg:grid-cols-[180px_minmax(0,1fr)_165px]">

                <aside className="border-b border-slate-200 bg-slate-50 p-3 lg:border-b-0 lg:border-r">
                    <h2 className="mb-3 text-xs font-semibold text-slate-500">
                        Firewall Management
                    </h2>

                    <nav className="space-y-1">
                        {navigation.map((item) => {
                            const Icon = item.icon

                            return (
                                <button
                                    key={item.id}
                                    type="button"
                                    disabled={busy}
                                    onClick={() => setTab(item.id)}
                                    className={
                                        'flex w-full items-center gap-2 rounded px-3 py-2.5 text-left text-sm ' +
                                        (tab === item.id
                                            ? 'bg-blue-100 font-medium text-blue-800'
                                            : 'hover:bg-slate-200')
                                    }
                                >
                                    <Icon className="h-4 w-4 shrink-0" />

                                    {item.label}
                                </button>
                            )
                        })}
                    </nav>
                </aside>

                <main className="min-w-0 p-5">

                    {!session.started && (
                        <div className="mb-5 rounded border border-blue-200 bg-blue-50 p-4">
                            <h3 className="font-semibold text-blue-900">
                                Ready to begin?
                            </h3>

                            <p className="mt-1 text-sm text-blue-700">
                                Start the lab to configure the simulated firewall.
                            </p>

                            <button
                                type="button"
                                disabled={busy}
                                onClick={() => void start()}
                                className="mt-3 flex items-center gap-2 rounded bg-blue-600 px-4 py-2 text-sm text-white disabled:opacity-50"
                            >
                                <Play className="h-4 w-4" />
                                Start Lab
                            </button>
                        </div>
                    )}

                    {tab === 'overview' && (
                        <FirewallOverview
                            session={session}
                            busy={busy}
                            onToggle={updateProfile}
                        />
                    )}

                    {tab === 'inbound' && (
                        <InboundRules
                            session={session}
                            busy={busy}
                            onCreate={openCreateDialog}
                            onEdit={openEditDialog}
                            onToggle={toggleRule}
                            onRemove={removeRule}
                        />
                    )}

                    {tab === 'challenge' && (
                        <ChallengePanel
                            key={session.attemptId ?? 'not-started'}
                            workspace={workspace}
                            session={session}
                            checks={checks}
                            issuedFlag={issuedFlag}
                            busy={busy}
                            onCheck={checkConfiguration}
                            onIssueFlag={issueFlag}
                            onSubmitFlag={submitFlag}
                            onRevealHint={revealHint}
                        />
                    )}
                </main>

                <aside className="border-t border-slate-200 bg-slate-50 lg:border-l lg:border-t-0">

                    <h2 className="border-b border-slate-200 bg-slate-100 px-3 py-3 text-sm font-semibold">
                        Actions
                    </h2>

                    <div className="space-y-1 p-2">

                        <button
                            type="button"
                            disabled={disabled || session.rules.length >= 30}
                            onClick={openCreateDialog}
                            className={actionClass}
                        >
                            <Plus className="h-4 w-4 shrink-0 text-blue-600" />
                            New Rule...
                        </button>

                        <button
                            type="button"
                            disabled={disabled}
                            onClick={() => void checkConfiguration()}
                            className={actionClass}
                        >
                            <ClipboardCheck className="h-4 w-4 shrink-0 text-blue-600" />
                            Check Configuration
                        </button>

                        <button
                            type="button"
                            disabled={disabled || !session.configurationChecked}
                            onClick={() => void issueFlag()}
                            className={actionClass}
                        >
                            <Flag className="h-4 w-4 shrink-0 text-blue-600" />
                            Get Flag
                        </button>

                        <button
                            type="button"
                            disabled={disabled}
                            onClick={() => setTab('challenge')}
                            className={actionClass}
                        >
                            <Flag className="h-4 w-4 shrink-0 text-blue-600" />
                            Submit Flag
                        </button>

                        <button
                            type="button"
                            disabled={disabled}
                            onClick={() => void revealHint()}
                            className={actionClass}
                        >
                            <Lightbulb className="h-4 w-4 shrink-0 text-amber-500" />
                            Reveal Hint
                        </button>

                        <div className="my-2 border-t border-slate-200" />

                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => void refresh()}
                            className={actionClass}
                        >
                            <RefreshCw className="h-4 w-4 shrink-0" />
                            Refresh
                        </button>

                        <button
                            type="button"
                            disabled={busy || session.attemptId == null}
                            onClick={() => void reset()}
                            className={actionClass}
                        >
                            <RotateCcw className="h-4 w-4 shrink-0" />
                            Reset Lab
                        </button>
                    </div>
                </aside>
            </div>

            <footer className="flex flex-wrap items-center justify-between gap-2 border-t border-slate-300 bg-slate-100 px-4 py-2 text-xs text-slate-500">
                <span className="flex items-center gap-2">
                    <span className="h-2 w-2 rounded-full bg-green-500" />
                    Simulation Environment
                </span>

                <span>
                    WinWall v1.0 | Revision {session.revision}
                </span>
            </footer>

            {dialogOpen && (
                <RuleDialog
                    key={editingRule?.id ?? 'new-rule'}
                    rule={editingRule}
                    busy={busy}
                    onClose={() => setDialogOpen(false)}
                    onSave={saveRule}
                />
            )}
        </section>
    )
}