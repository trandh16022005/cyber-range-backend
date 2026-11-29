import { useMemo, useState } from 'react'

import {
    Code2,
    FileCode,
    FolderOpen,
    Search,
    CheckCircle2,
    MousePointer2,
    Info,
    FileText,
    Layers,
} from 'lucide-react'

import type { SourceFile } from '../xss.types'

interface SourceViewerProps {
    sourceFiles: SourceFile[]
    selectedSourceFileId: string
    onSelectSourceFile: (sourceFileId: string) => void
}

// ==================================================
// LANGUAGE STYLES
// ==================================================

function getLanguageStyle(language: string): string {

    switch (language.toLowerCase()) {

        case 'java':
            return 'bg-orange-100 text-orange-700'

        case 'typescript':
        case 'tsx':
            return 'bg-blue-100 text-blue-700'

        case 'javascript':
        case 'jsx':
            return 'bg-yellow-100 text-yellow-700'

        case 'html':
            return 'bg-red-100 text-red-700'

        case 'css':
            return 'bg-violet-100 text-violet-700'

        default:
            return 'bg-slate-100 text-slate-600'
    }
}

// ==================================================
// SOURCE VIEWER
// ==================================================

function SourceViewer({
                          sourceFiles,
                          selectedSourceFileId,
                          onSelectSourceFile,
                      }: SourceViewerProps) {

    const [search, setSearch] = useState('')

    const [activeFileId, setActiveFileId] =
        useState<string | null>(null)

    // ==================================================
    // FILTER SOURCE FILES
    // ==================================================

    const filteredFiles = useMemo(() => {

        const keyword = search.trim().toLowerCase()

        return sourceFiles.filter(file =>

            !keyword ||

            file.id.toLowerCase().includes(keyword) ||

            file.fileName.toLowerCase().includes(keyword) ||

            file.language.toLowerCase().includes(keyword) ||

            file.description.toLowerCase().includes(keyword) ||

            file.content.toLowerCase().includes(keyword)

        )

    }, [sourceFiles, search])

    // ==================================================
    // ACTIVE SOURCE FILE
    // ==================================================

    const activeFile =
        filteredFiles.find(
            file => file.id === activeFileId
        ) ??
        filteredFiles[0] ??
        null

    const sourceLines =
        activeFile?.content.split(/\r?\n/) ?? []

    return (
        <div className="space-y-5">

            {/* Source Viewer header */}
            <section
                className="rounded-xl border
                           border-slate-200 bg-white p-5"
            >

                <div className="flex items-start gap-4">

                    <div className="rounded-xl bg-blue-50 p-3">
                        <Code2
                            size={26}
                            className="text-blue-600"
                        />
                    </div>

                    <div className="min-w-0">

                        <h2
                            className="text-xl font-bold
                                       text-slate-800"
                        >
                            Source Viewer
                        </h2>

                        <p
                            className="mt-1 text-sm
                                       leading-relaxed
                                       text-slate-500"
                        >
                            Review the TechStore application
                            source files, understand component
                            responsibilities and identify
                            relevant evidence for your
                            security investigation.
                        </p>

                    </div>

                </div>

                {/* Training notice */}
                <div
                    className="mt-4 flex items-start gap-3
                               rounded-lg bg-blue-50 p-3"
                >

                    <Info
                        size={18}
                        className="mt-0.5 shrink-0 text-blue-600"
                    />

                    <p
                        className="text-xs leading-relaxed
                                   text-blue-700"
                    >
                        These are read-only training source files.
                        Review the implementation and compare it
                        with the HTTP records and incident reports.
                    </p>

                </div>

            </section>

            {/* Source Viewer workspace */}
            <section
                className="grid items-start gap-4
                           xl:grid-cols-[280px_minmax(0,1fr)]"
            >

                {/* File Explorer */}
                <aside
                    className="overflow-hidden rounded-xl
                               border border-slate-200
                               bg-white"
                >

                    <header
                        className="flex items-center gap-2
                                   border-b border-slate-200
                                   bg-slate-50 px-4 py-4"
                    >

                        <FolderOpen
                            size={20}
                            className="text-blue-600"
                        />

                        <h3
                            className="font-semibold
                                       text-slate-800"
                        >
                            File Explorer
                        </h3>

                        <span
                            className="ml-auto rounded-full
                                       bg-slate-200 px-2 py-1
                                       text-xs text-slate-600"
                        >
                            {sourceFiles.length}
                        </span>

                    </header>

                    {/* File search */}
                    <div className="border-b border-slate-100 p-3">

                        <div className="relative">

                            <Search
                                size={17}
                                className="pointer-events-none
                                           absolute left-3
                                           top-1/2
                                           -translate-y-1/2
                                           text-slate-400"
                            />

                            <input
                                type="search"
                                aria-label="Search source files"
                                value={search}
                                onChange={event =>
                                    setSearch(event.target.value)
                                }
                                placeholder="Search files..."
                                className="w-full rounded-lg
                                           border border-slate-200
                                           py-2.5 pl-10 pr-3
                                           text-sm outline-none
                                           focus:border-blue-500
                                           focus:ring-1
                                           focus:ring-blue-500"
                            />

                        </div>

                    </div>

                    {/* Project root */}
                    <div
                        className="flex items-center gap-2
                                   px-4 py-3 text-xs
                                   font-semibold text-slate-500"
                    >

                        <FolderOpen
                            size={16}
                            className="text-amber-500"
                        />

                        TECHSTORE

                    </div>

                    {/* Source file list */}
                    <div
                        className="max-h-96 space-y-1
                                   overflow-y-auto px-2 pb-3"
                    >

                        {filteredFiles.map(file => {

                            const isActive =
                                activeFile?.id === file.id

                            const isEvidence =
                                selectedSourceFileId === file.id

                            return (
                                <button
                                    key={file.id}
                                    type="button"
                                    aria-pressed={isActive}
                                    onClick={() =>
                                        setActiveFileId(file.id)
                                    }
                                    className={`flex w-full
                                        items-center gap-3
                                        rounded-lg px-3 py-3
                                        text-left transition-colors
                                        ${
                                        isActive
                                            ? 'bg-blue-50 text-blue-700'
                                            : 'text-slate-600 hover:bg-slate-50'
                                    }`}
                                >

                                    <FileCode
                                        size={19}
                                        className="shrink-0"
                                    />

                                    <div className="min-w-0 flex-1">

                                        <p
                                            className="truncate
                                                       text-sm
                                                       font-medium"
                                        >
                                            {file.fileName}
                                        </p>

                                        <p
                                            className="mt-1
                                                       font-mono
                                                       text-xs
                                                       text-slate-400"
                                        >
                                            {file.id}
                                        </p>

                                    </div>

                                    {isEvidence && (
                                        <CheckCircle2
                                            size={17}
                                            aria-label="Selected evidence"
                                            className="shrink-0
                                                       text-green-600"
                                        />
                                    )}

                                </button>
                            )
                        })}

                        {filteredFiles.length === 0 && (
                            <div
                                className="px-4 py-8
                                           text-center text-sm
                                           text-slate-500"
                            >
                                No source files found.
                            </div>
                        )}

                    </div>

                    {/* Explorer footer */}
                    <footer
                        className="border-t border-slate-200
                                   bg-slate-50 px-4 py-3
                                   text-xs text-slate-500"
                    >
                        Showing {filteredFiles.length} of{' '}
                        {sourceFiles.length} files
                    </footer>

                </aside>

                {/* Source file details */}
                <div className="min-w-0 space-y-4">

                    {activeFile ? (
                        <>

                            {/* File information */}
                            <section
                                className="rounded-xl border
                                           border-slate-200
                                           bg-white p-5"
                            >

                                <div
                                    className="flex flex-wrap
                                               items-start
                                               justify-between
                                               gap-4"
                                >

                                    <div className="min-w-0">

                                        <div
                                            className="flex flex-wrap
                                                       items-center
                                                       gap-2"
                                        >

                                            <FileCode
                                                size={21}
                                                className="text-blue-600"
                                            />

                                            <h3
                                                className="break-all
                                                           text-lg
                                                           font-semibold
                                                           text-slate-800"
                                            >
                                                {activeFile.fileName}
                                            </h3>

                                            <span
                                                className={`rounded-md
                                                    px-2 py-1 text-xs
                                                    font-medium
                                                    ${getLanguageStyle(
                                                    activeFile.language
                                                )}`}
                                            >
                                                {activeFile.language}
                                            </span>

                                        </div>

                                        <p
                                            className="mt-2
                                                       font-mono
                                                       text-xs
                                                       text-slate-500"
                                        >
                                            {activeFile.id}
                                        </p>

                                    </div>

                                    {/* Evidence selection */}
                                    <button
                                        type="button"
                                        aria-pressed={
                                            selectedSourceFileId ===
                                            activeFile.id
                                        }
                                        onClick={() =>
                                            onSelectSourceFile(
                                                activeFile.id
                                            )
                                        }
                                        className={`inline-flex
                                            items-center gap-2
                                            rounded-lg px-4 py-2.5
                                            text-sm font-medium
                                            transition-colors
                                            ${
                                            selectedSourceFileId ===
                                            activeFile.id
                                                ? 'bg-green-100 text-green-700'
                                                : 'bg-blue-600 text-white hover:bg-blue-700'
                                        }`}
                                    >

                                        {selectedSourceFileId ===
                                        activeFile.id ? (
                                            <>
                                                <CheckCircle2 size={17} />

                                                Evidence Selected
                                            </>
                                        ) : (
                                            <>
                                                <MousePointer2 size={17} />

                                                Select as Evidence
                                            </>
                                        )}

                                    </button>

                                </div>

                                {/* File description */}
                                <div
                                    className="mt-4 border-t
                                               border-slate-100
                                               pt-4"
                                >

                                    <div
                                        className="flex items-center
                                                   gap-2 text-sm
                                                   font-medium
                                                   text-slate-700"
                                    >

                                        <FileText size={16} />

                                        File Description

                                    </div>

                                    <p
                                        className="mt-2
                                                   whitespace-pre-wrap
                                                   break-words
                                                   text-sm
                                                   leading-relaxed
                                                   text-slate-500"
                                    >
                                        {activeFile.description}
                                    </p>

                                </div>

                            </section>

                            {/* Source code editor */}
                            <section
                                className="overflow-hidden
                                           rounded-xl border
                                           border-slate-700
                                           bg-slate-900"
                            >

                                {/* Editor toolbar */}
                                <header
                                    className="flex flex-wrap
                                               items-center
                                               justify-between
                                               gap-3 border-b
                                               border-slate-700
                                               bg-slate-800
                                               px-4 py-3"
                                >

                                    <div
                                        className="flex min-w-0
                                                   items-center gap-2"
                                    >

                                        <Code2
                                            size={18}
                                            className="shrink-0
                                                       text-blue-400"
                                        />

                                        <span
                                            className="truncate
                                                       font-mono
                                                       text-sm
                                                       text-slate-200"
                                        >
                                            {activeFile.fileName}
                                        </span>

                                    </div>

                                    <span
                                        className="rounded-md
                                                   bg-slate-700
                                                   px-2 py-1
                                                   text-xs
                                                   text-slate-300"
                                    >
                                        Read Only
                                    </span>

                                </header>

                                {/* Source code with line numbers */}
                                <div
                                    className="min-h-80
                                               max-h-[560px]
                                               overflow-auto
                                               py-4"
                                >

                                    <div
                                        className="min-w-max
                                                   font-mono
                                                   text-xs
                                                   leading-6"
                                    >

                                        {sourceLines.map(
                                            (line, index) => (
                                                <div
                                                    key={index}
                                                    className="flex
                                                               hover:bg-slate-800"
                                                >

                                                    {/* Line number */}
                                                    <span
                                                        aria-hidden="true"
                                                        className="w-14
                                                                   shrink-0
                                                                   select-none
                                                                   border-r
                                                                   border-slate-700
                                                                   pr-4
                                                                   text-right
                                                                   text-slate-500"
                                                    >
                                                        {index + 1}
                                                    </span>

                                                    {/* Source text */}
                                                    <code
                                                        className="whitespace-pre
                                                                   px-4
                                                                   text-slate-200"
                                                    >
                                                        {line || ' '}
                                                    </code>

                                                </div>
                                            )
                                        )}

                                    </div>

                                </div>

                                {/* Editor status bar */}
                                <footer
                                    className="flex flex-wrap
                                               items-center
                                               justify-between
                                               gap-3 border-t
                                               border-slate-700
                                               bg-slate-800
                                               px-4 py-3
                                               text-xs
                                               text-slate-400"
                                >

                                    <div
                                        className="flex
                                                   items-center gap-2"
                                    >

                                        <Layers size={14} />

                                        {sourceLines.length} lines

                                    </div>

                                    <div
                                        className="flex
                                                   items-center gap-4"
                                    >

                                        <span>
                                            UTF-8
                                        </span>

                                        <span>
                                            {activeFile.language}
                                        </span>

                                        <span>
                                            Read Only
                                        </span>

                                    </div>

                                </footer>

                            </section>

                        </>
                    ) : (
                        <section
                            className="flex min-h-80 flex-col
                                       items-center justify-center
                                       rounded-xl border
                                       border-slate-200
                                       bg-white p-8 text-center"
                        >

                            <FileCode
                                size={48}
                                className="text-slate-300"
                            />

                            <h3
                                className="mt-4 font-semibold
                                           text-slate-700"
                            >
                                No Source File Selected
                            </h3>

                            <p
                                className="mt-2 text-sm
                                           text-slate-500"
                            >
                                Select a file from the File Explorer
                                to review its source code.
                            </p>

                        </section>
                    )}

                </div>

            </section>

        </div>
    )
}

export default SourceViewer