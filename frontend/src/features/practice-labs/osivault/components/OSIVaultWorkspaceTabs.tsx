import {
    ClipboardList,
    FolderOpen,
    KeyRound,
    Lock,
    Search,
    Vault,
} from 'lucide-react'

import type {
    OSIVaultWorkspaceTab,
} from '../osivault.types'

interface OSIVaultWorkspaceTabsProps {
    activeTab: OSIVaultWorkspaceTab
    finalUnlocked: boolean
    busy: boolean
    onChange: (tab: OSIVaultWorkspaceTab) => void
}

const tabs = [
    {
        id: 'INVESTIGATION',
        label: 'Investigation',
        icon: Search,
    },
    {
        id: 'ARTIFACTS',
        label: 'Artifacts',
        icon: FolderOpen,
    },
    {
        id: 'LAYER_KEYS',
        label: 'Layer Keys',
        icon: KeyRound,
    },
    {
        id: 'MISSION_LOG',
        label: 'Mission Log',
        icon: ClipboardList,
    },
    {
        id: 'FINAL_VAULT',
        label: 'Final Vault',
        icon: Vault,
    },
] as const

export default function OSIVaultWorkspaceTabs({
                                                  activeTab,
                                                  finalUnlocked,
                                                  busy,
                                                  onChange,
                                              }: OSIVaultWorkspaceTabsProps) {

    return (
        <nav
            aria-label="OSIVault workspace navigation"
            className="flex flex-wrap gap-2 rounded-xl border border-slate-800 bg-slate-950 p-2"
        >
            {tabs.map(tab => {

                const Icon = tab.icon

                const selected =
                    activeTab === tab.id

                const locked =
                    tab.id === 'FINAL_VAULT' &&
                    !finalUnlocked

                return (
                    <button
                        key={tab.id}
                        type="button"
                        disabled={busy || locked}
                        aria-pressed={selected}
                        onClick={() => onChange(tab.id)}
                        className={`inline-flex items-center gap-2 rounded-lg border px-3 py-2.5 text-xs font-medium transition ${
                            selected
                                ? 'border-cyan-500/30 bg-cyan-500/10 text-cyan-300'
                                : 'border-transparent text-slate-400 hover:bg-slate-800 hover:text-white'
                        } disabled:cursor-not-allowed disabled:opacity-40`}
                    >
                        <Icon size={16} />

                        {tab.label}

                        {locked && <Lock size={12} />}
                    </button>
                )
            })}
        </nav>
    )
}
