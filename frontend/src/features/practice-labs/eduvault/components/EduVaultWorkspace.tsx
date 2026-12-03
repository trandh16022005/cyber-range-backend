import { useRef, useState } from 'react'

import {
    LayoutDashboard,
    Database,
    Search,
    ClipboardList,
    Shield,
    ShieldCheck,
    Flag,
    Lightbulb,
    Trophy,
    History,
    Lock,
    Play,
    RefreshCw,
    RotateCcw,
    Loader2,
    AlertCircle,
    CheckCircle2,
} from 'lucide-react'

import { isAxiosError } from 'axios'

import EduVaultHeader from './EduVaultHeader'
import MissionBriefing from './MissionBriefing'
import DatabaseExplorer from './DatabaseExplorer'
import InvestigationPanel from './InvestigationPanel'
import EvidencePanel from './EvidencePanel'
import RemediationPanel from './RemediationPanel'
import ValidationPanel from './ValidationPanel'
import FlagPanel from './FlagPanel'
import HintPanel from './HintPanel'
import ScorePanel from './ScorePanel'
import AuditPanel from './AuditPanel'

import { eduVaultService } from '../eduvaultService'

import type {
    EduVaultWorkspaceResponse,
    EduVaultSessionResponse,
    EduVaultMissionResponse,
} from '../eduvault.types'

interface EduVaultWorkspaceProps {
    workspace: EduVaultWorkspaceResponse
    initialSession: EduVaultSessionResponse
    missions: EduVaultMissionResponse[]
}

const navigation = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'database', label: 'Database Explorer', icon: Database },
    { id: 'investigation', label: 'Investigation', icon: Search },
    { id: 'evidence', label: 'Evidence', icon: ClipboardList },
    { id: 'remediation', label: 'Remediation', icon: Shield },
    { id: 'validation', label: 'Validation', icon: ShieldCheck },
    { id: 'flag', label: 'Flag Submission', icon: Flag },
    { id: 'hints', label: 'Hints', icon: Lightbulb },
    { id: 'score', label: 'Score', icon: Trophy },
    { id: 'audit', label: 'Audit Log', icon: History },
] as const

type WorkspaceTab = typeof navigation[number]['id']

function getErrorMessage(error: unknown): string {

    if (isAxiosError(error)) {

        const status = error.response?.status

        if (status === 401) {
            return 'PhiÃªn Ä‘Äƒng nháº­p Ä‘Ã£ háº¿t háº¡n.'
        }

        if (status === 403) {
            return 'Báº¡n khÃ´ng cÃ³ quyá»n thá»±c hiá»‡n thao tÃ¡c nÃ y.'
        }

        if (status === 409) {
            return 'Tráº¡ng thÃ¡i phiÃªn Ä‘Ã£ thay Ä‘á»•i. HÃ£y Ä‘á»“ng bá»™ láº¡i.'
        }

        if (status === 429) {
            return 'QuÃ¡ nhiá»u yÃªu cáº§u. Vui lÃ²ng thá»­ láº¡i sau.'
        }

        if (!error.response) {
            return 'KhÃ´ng thá»ƒ káº¿t ná»‘i Ä‘áº¿n Backend.'
        }
    }

    return 'KhÃ´ng thá»ƒ thá»±c hiá»‡n thao tÃ¡c. Vui lÃ²ng thá»­ láº¡i.'
}

export default function EduVaultWorkspace({
                                              workspace,
                                              initialSession,
                                              missions,
                                          }: EduVaultWorkspaceProps) {

    const [session, setSession] = useState(initialSession)

    const [activeTab, setActiveTab] =
        useState<WorkspaceTab>('overview')

    const [missionNumber, setMissionNumber] = useState(
        missions[0]?.missionNumber ?? 1
    )

    const [busy, setBusy] = useState(false)

    const [error, setError] = useState<string | null>(null)

    const [notice, setNotice] = useState<string | null>(null)

    const requestLock = useRef(false)

    const selectedMission = missions.find(
        mission => mission.missionNumber === missionNumber
    )

    const activeNavigation = navigation.find(
        item => item.id === activeTab
    )

    async function updateSession(
        operation: () => Promise<EduVaultSessionResponse>
    ) {

        if (requestLock.current) return

        requestLock.current = true

        setBusy(true)
        setError(null)
        setNotice(null)

        try {

            const result = await operation()

            setSession(result)

        } catch (err) {

            setError(getErrorMessage(err))

        } finally {

            requestLock.current = false
            setBusy(false)
        }
    }

    async function resetMission() {

        if (
            requestLock.current ||
            !session.active ||
            session.attemptId == null ||
            !selectedMission
        ) return

        const confirmed = window.confirm(
            `Reset Mission ${missionNumber}: ${selectedMission.title}?\n\n` +
            'Evidence, remediation and verification for this mission ' +
            'will be reset. Other missions and unlocked hints are retained.'
        )

        if (!confirmed) return

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
        }

        await updateSession(async () => {

            const result = await eduVaultService.resetMission(
                missionNumber,
                request
            )

            setActiveTab('overview')
            setNotice(`Mission ${missionNumber} has been reset.`)

            return result
        })
    }

    async function resetLab() {

        if (
            requestLock.current ||
            session.attemptId == null
        ) return

        const confirmed = window.confirm(
            'Reset the entire EduVault lab?\n\n' +
            'A new practice attempt will be created. ' +
            'Progress from the current attempt will not carry over.'
        )

        if (!confirmed) return

        const request = {
            attemptId: session.attemptId,
            revision: session.revision,
        }

        await updateSession(async () => {

            const result = await eduVaultService.reset(request)

            setMissionNumber(missions[0]?.missionNumber ?? 1)
            setActiveTab('overview')
            setNotice('A new EduVault practice attempt has been created.')

            return result
        })
    }

    return (
        <div className="min-w-0 space-y-5 rounded-xl
                        bg-slate-50 p-3 text-slate-800 md:p-5">

            {/* WORKSPACE HEADER */}

            <EduVaultHeader
                workspace={workspace}
                session={session}
            />

            {/* ERROR MESSAGE */}

            {error && (
                <div
                    role="alert"
                    className="flex items-center gap-3 rounded-lg
                               border border-red-200 bg-red-50
                               p-4 text-sm text-red-700"
                >
                    <AlertCircle size={20} />
                    {error}
                </div>
            )}

            {/* SUCCESS NOTIFICATION */}

            {notice && (
                <div
                    role="status"
                    className="flex items-center gap-3 rounded-lg
                               border border-emerald-200
                               bg-emerald-50 p-4
                               text-sm text-emerald-700"
                >
                    <CheckCircle2 size={20} />
                    {notice}
                </div>
            )}

            {/* COMPLETION BANNER */}

            {session.completed && (
                <section className="flex flex-wrap items-center
                                    justify-between gap-4 rounded-xl
                                    border border-emerald-200
                                    bg-emerald-50 p-5">

                    <div className="flex items-center gap-4">

                        <Trophy
                            size={32}
                            className="text-emerald-600"
                        />

                        <div>
                            <h2 className="font-bold text-emerald-900">
                                EduVault Lab Completed
                            </h2>

                            <p className="mt-1 text-sm text-emerald-700">
                                Final Score: {session.score.totalScore}
                                {' / '}
                                {session.score.maxScore}
                            </p>
                        </div>

                    </div>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => setActiveTab('score')}
                        className="rounded-lg border border-emerald-200
                                   bg-white px-4 py-2 text-sm
                                   font-medium text-emerald-700
                                   disabled:opacity-50"
                    >
                        View Assessment
                    </button>

                </section>
            )}

            {/* SESSION MANAGEMENT */}

            <section className="flex flex-wrap items-center
                                justify-between gap-4 rounded-xl
                                border border-slate-200 bg-white p-4">

                <div>

                    <h2 className="font-semibold text-slate-900">
                        Practice Session
                    </h2>

                    <p className="mt-1 text-xs text-slate-500">
                        Attempt: {session.attemptId ?? 'â€”'}
                        {' Â· '}
                        Revision: {session.revision}
                        {' Â· '}
                        {session.stage}
                    </p>

                </div>

                <div className="flex flex-wrap gap-2">

                    {!session.started && (
                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => void updateSession(
                                () => eduVaultService.start()
                            )}
                            className="inline-flex items-center gap-2
                                       rounded-lg bg-blue-600 px-4
                                       py-2.5 text-sm font-medium
                                       text-white hover:bg-blue-700
                                       disabled:opacity-50"
                        >
                            <Play size={16} />
                            Start Lab
                        </button>
                    )}

                    <button
                        type="button"
                        disabled={busy}
                        onClick={() => void updateSession(
                            () => eduVaultService.getSession()
                        )}
                        className="inline-flex items-center gap-2
                                   rounded-lg border border-slate-200
                                   bg-white px-4 py-2.5 text-sm
                                   hover:bg-slate-50
                                   disabled:opacity-50"
                    >
                        {busy
                            ? <Loader2
                                size={16}
                                className="animate-spin"
                            />
                            : <RefreshCw size={16} />
                        }

                        Refresh Session
                    </button>

                    {session.active && session.attemptId != null && (
                        <button
                            type="button"
                            disabled={busy || !selectedMission}
                            onClick={() => void resetMission()}
                            className="inline-flex items-center gap-2
                                       rounded-lg border border-amber-200
                                       bg-amber-50 px-4 py-2.5
                                       text-sm font-medium text-amber-700
                                       hover:bg-amber-100
                                       disabled:opacity-50"
                        >
                            <RotateCcw size={16} />
                            Reset Mission {missionNumber}
                        </button>
                    )}

                    {session.attemptId != null && (
                        <button
                            type="button"
                            disabled={busy}
                            onClick={() => void resetLab()}
                            className="inline-flex items-center gap-2
                                       rounded-lg border border-red-200
                                       bg-red-50 px-4 py-2.5
                                       text-sm font-medium text-red-700
                                       hover:bg-red-100
                                       disabled:opacity-50"
                        >
                            <RotateCcw size={16} />
                            Reset Lab
                        </button>
                    )}

                </div>

            </section>

            {/* WORKSPACE LAYOUT */}

            <div className="grid items-start gap-5
                            xl:grid-cols-[240px_minmax(0,1fr)]">

                {/* SIDEBAR */}

                <aside className="space-y-5 rounded-xl border
                                  border-slate-200 bg-white p-3">

                    {/* WORKSPACE NAVIGATION */}

                    <div>

                        <p className="px-3 py-2 text-xs font-semibold
                                      uppercase tracking-wider
                                      text-slate-400">
                            Workspace
                        </p>

                        <nav
                            aria-label="EduVault workspace"
                            className="space-y-1"
                        >

                            {navigation.map(item => {

                                const Icon = item.icon

                                const selected =
                                    activeTab === item.id

                                const available = !busy

                                return (
                                    <button
                                        key={item.id}
                                        type="button"
                                        disabled={!available}
                                        aria-current={
                                            selected ? 'page' : undefined
                                        }
                                        onClick={() => setActiveTab(item.id)}
                                        className={`flex w-full items-center
                                            gap-3 rounded-lg px-3 py-2.5
                                            text-left text-sm font-medium
                                            ${selected
                                            ? 'bg-blue-50 text-blue-700'
                                            : 'text-slate-600 hover:bg-slate-50'
                                        }
                                            disabled:cursor-not-allowed
                                            disabled:opacity-50`}
                                    >
                                        <Icon size={17} />

                                        {item.label}
                                    </button>
                                )
                            })}

                        </nav>

                    </div>

                    {/* MISSION NAVIGATION */}

                    <div className="border-t border-slate-100 pt-3">

                        <p className="px-3 py-2 text-xs font-semibold
                                      uppercase tracking-wider
                                      text-slate-400">
                            Missions
                        </p>

                        <div className="space-y-2">

                            {missions.map(mission => {

                                const completed =
                                    session.verifiedMissions.includes(
                                        mission.missionNumber
                                    )

                                const selected =
                                    missionNumber === mission.missionNumber

                                return (
                                    <button
                                        key={mission.missionNumber}
                                        type="button"
                                        disabled={busy}
                                        aria-pressed={selected}
                                        onClick={() => {
                                            setMissionNumber(
                                                mission.missionNumber
                                            )

                                            setActiveTab('overview')
                                        }}
                                        className={`w-full rounded-lg border
                                            p-3 text-left transition-colors
                                            ${selected
                                            ? 'border-blue-200 bg-blue-50'
                                            : 'border-slate-200 hover:bg-slate-50'
                                        }`}
                                    >

                                        <div className="flex items-center
                                                        justify-between gap-2">

                                            <span className="text-xs font-semibold
                                                             text-blue-600">
                                                Mission {mission.missionNumber}
                                            </span>

                                            {completed && (
                                                <CheckCircle2
                                                    size={16}
                                                    className="text-emerald-600"
                                                />
                                            )}

                                        </div>

                                        <p className="mt-2 text-xs font-medium
                                                      leading-relaxed
                                                      text-slate-700">
                                            {mission.title}
                                        </p>

                                    </button>
                                )
                            })}

                        </div>

                    </div>

                </aside>

                {/* MAIN WORKSPACE */}

                <main className="min-w-0 space-y-4">

                    {/* ACTIVE TAB HEADER */}

                    <div className="flex items-center justify-between">

                        <h2 className="text-lg font-bold text-slate-800">
                            {activeNavigation?.label}
                        </h2>

                        <span className="inline-flex items-center gap-2
                                         text-xs text-slate-500">
                            <Lock size={14} />
                            Read-only Database
                        </span>

                    </div>

                    {/* OVERVIEW */}

                    {activeTab === 'overview' && selectedMission && (
                        <MissionBriefing
                            mission={selectedMission}
                            session={session}
                        />
                    )}

                    {/* DATABASE EXPLORER */}

                    {activeTab === 'database' && (
                        <DatabaseExplorer key={session.attemptId ?? "not-started"} />
                    )}

                    {/* INVESTIGATION WORKSPACE */}

                    {activeTab === 'investigation' && (
                        <InvestigationPanel
                            missionNumber={missionNumber}
                            revision={session.revision}
                            attemptId={session.attemptId ?? null}
                        />
                    )}

                    {/* EVIDENCE WORKSPACE */}

                    {activeTab === 'evidence' && (
                        <EvidencePanel
                            key={`${session.attemptId}-${missionNumber}`}
                            missionNumber={missionNumber}
                            session={session}
                            busy={busy}
                            onUpdate={updateSession}
                        />
                    )}

                    {/* REMEDIATION WORKSPACE */}

                    {activeTab === 'remediation' && (
                        <RemediationPanel
                            key={`${session.attemptId}-${missionNumber}`}
                            missionNumber={missionNumber}
                            session={session}
                            busy={busy}
                            onUpdate={updateSession}
                        />
                    )}

                    {/* VALIDATION WORKSPACE */}

                    {activeTab === 'validation' && (
                        <ValidationPanel
                            key={`${session.attemptId}-${missionNumber}`}
                            missionNumber={missionNumber}
                            session={session}
                            busy={busy}
                            onUpdate={updateSession}
                        />
                    )}

                    {/* FLAG WORKSPACE */}

                    {activeTab === 'flag' && (
                        <FlagPanel
                            key={`${session.attemptId}-${missionNumber}-${session.revision}`}
                            missionNumber={missionNumber}
                            session={session}
                            busy={busy}
                            onUpdate={updateSession}
                        />
                    )}

                    {/* HINT WORKSPACE */}

                    {activeTab === 'hints' && (
                        <HintPanel
                            totalHints={workspace.totalHints}
                            session={session}
                            busy={busy}
                            onUpdate={updateSession}
                        />
                    )}

                    {/* SCORE WORKSPACE */}

                    {activeTab === 'score' && (
                        <ScorePanel session={session} />
                    )}

                    {/* AUDIT WORKSPACE */}

                    {activeTab === 'audit' && (
                        <AuditPanel
                            session={session}
                            missions={missions}
                        />
                    )}

                    {/* SESSION SUMMARY */}

                    <div className="rounded-xl border border-slate-200
                                    bg-white p-5">

                        <h3 className="font-semibold text-slate-800">
                            Session Summary
                        </h3>

                        <div className="mt-4 grid grid-cols-2
                                        gap-3 lg:grid-cols-4">

                            {[
                                [
                                    'Evidence',
                                    session.evidenceCount,
                                ],
                                [
                                    'Applied Controls',
                                    session.appliedRemediationCount,
                                ],
                                [
                                    'Validated Controls',
                                    session.validatedRemediationCount,
                                ],
                                [
                                    'Revealed Hints',
                                    session.revealedHintCount,
                                ],
                            ].map(([label, value]) => (
                                <div
                                    key={label}
                                    className="rounded-lg
                                               bg-slate-50 p-4"
                                >
                                    <p className="text-xs text-slate-500">
                                        {label}
                                    </p>

                                    <p className="mt-2 text-xl font-bold
                                                  text-slate-900">
                                        {value}
                                    </p>
                                </div>
                            ))}

                        </div>

                    </div>

                </main>

            </div>

            {/* WORKSPACE FOOTER */}

            <footer className="flex flex-wrap items-center
                               justify-between gap-3 rounded-xl
                               border border-slate-200 bg-white
                               px-5 py-3 text-xs text-slate-500">

                <span className="flex items-center gap-2">
                    <ShieldCheck
                        size={16}
                        className="text-emerald-600"
                    />
                    Virtual Database Â· Synthetic Data Â· Read-only
                </span>

                <span>
                    EduVault Workspace v{workspace.workspaceVersion}
                </span>

            </footer>

        </div>
    )
}
