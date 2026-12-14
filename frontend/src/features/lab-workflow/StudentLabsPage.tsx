import { useSearchParams } from 'react-router'
import { SshAssignments } from './SshPracticePage'
import { WebAssignments } from './WebPracticePage'
import StudentSessionCatalog from '../ssh-interactive/components/StudentSessionCatalog'

const filters = [['all','Tất cả'],['web','Web'],['ssh','SSH']] as const

export default function StudentLabsPage() {
    const [params,setParams]=useSearchParams()
    const selected=filters.find(([id])=>id===params.get('lab'))?.[0] ?? 'all'
    return <main className="min-w-0 space-y-6">
        <header>
            <h1 className="text-2xl font-bold text-slate-900">Bài thực hành</h1>
            <p className="mt-1 text-sm text-slate-600">Chọn bài được giao để kiểm tra trạng thái và tiếp tục phần việc của đội bạn.</p>
        </header>
        <div role="group" aria-label="Lọc loại Lab" className="flex flex-wrap gap-2">
            {filters.map(([id,label])=><button key={id} type="button" aria-pressed={selected===id}
                className={'rounded-lg px-4 py-2 text-sm font-semibold focus-visible:outline-2 focus-visible:outline-offset-2 '+(selected===id?'bg-slate-900 text-white':'border border-slate-300 bg-white text-slate-700')}
                onClick={()=>setParams(id==='all'?{}:{lab:id})}>{label}</button>)}
        </div>
        {selected!=='ssh' && <WebAssignments/>}
        {selected!=='web' && <StudentSessionCatalog/>}
        {selected!=='web' && <SshAssignments/>}
    </main>
}
