import { useEffect, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { isAxiosError } from 'axios'
import { LabCard, LabHeader, LabSectionLinks, labAction } from './StudentLabUi'
import api from '../../services/api'
import type { ApiResponse } from '../exercises/exercise.types'
import { getExerciseById, getExerciseParticipants } from '../exercises/exerciseService'

interface Session { id: string; ready: boolean; status: string; desiredRunning: boolean; health: Record<string, boolean | string | null> | null }
interface Run { id: string; sessionId: string; exercise: string; role: string; state: string; redTeam: string; blueTeam: string; activatedAt: string | null; acknowledgedAt: string | null }
interface Assignment {
    exerciseId: number
    exercise: string
    scenario: string
    role: string
    team: string | null
    exerciseStatus: string
    labStatus: string
    runId: string | null
    runState: string | null
    waitingReason: string | null
    canEnter: boolean
}
interface Task { name: string; description: string; maximum: number; status: string }
interface Alert { id: number; reason: string; severity: string; detectedAt: string; latencyMs: number }
interface Log { id: number; timestamp: string; type: string; severity: string; channel: string; method: string; resource: string; status: number; source: string; application: string; origin: string; alertId: number | null }
interface Draft { eventIds: number[]; classification: string; application: string; findings: string; title: string; summary: string; conclusion: string; recommendations: string }
interface Workspace { run: Run; session: Session | null; connection: { request: string | null; success: boolean | null; checkedAt: string | null } | null; tasks: Task[]; alerts: Alert[]; draft: Draft | null }
interface Result { version: number; submittedAt: string | null; raw: number | null; maximum: number | null; normalized: number | null; feedback: string | null; studentDetectionSeconds: number | null; grades: {scoreId: number; task: string; criterion: string; maximum: number; awarded: number; source: string; reason: string; evidenceIds: number[]}[] }

interface Result {
    evidence: {id:number;type:string;verification:string;version:number;reportId:number;recordedAt:string;selectedEvents:number[]}[]
}
interface RedRead {
    requestedAt: string
    httpStatus: number | null
    finishedAt: string | null
    eventId: number | null
    simulationEvents: number
}
interface ObservationNote {actorId:number;author:string;milestone:string;note:string;submittedAt:string|null}
interface Observation {
    timeline: {kind:string;at:string}[]
    notes: ObservationNote[]
}
const milestones: Record<string,string> = {
    ACTIVATED:'RED kích hoạt tình huống', DETECTED:'Hệ thống phát hiện',
    ACKNOWLEDGED:'BLUE xác nhận Alert', SUBMITTED:'BLUE nộp báo cáo', PUBLISHED:'Điểm được công bố',
}
const panel='space-y-3 rounded-xl border border-slate-200 bg-white p-5'
const button='rounded border border-slate-300 px-3 py-2 text-sm font-medium disabled:opacity-50'
const field='block w-full rounded border border-slate-300 px-3 py-2'
const blank: Draft={ eventIds:[], classification:'', application:'', findings:'', title:'', summary:'', conclusion:'', recommendations:'' }
async function get<T>(path:string) { return (await api.get<ApiResponse<T>>(path)).data.data }
function message(err:unknown) { return isAxiosError(err) ? err.response?.data?.message ?? err.message : 'Lỗi tải dữ liệu.' }
function usePoll<T>(key:string, load:()=>Promise<T>) {
    const [data,setData]=useState<T>()
    const [error,setError]=useState('')
    const [revision,setRevision]=useState(0)
    useEffect(()=>{
        let live=true
        let timer: ReturnType<typeof setTimeout>
        async function refresh() {
            try { const value=await load(); if(live){setData(value);setError('')} }
            catch(e){ if(live)setError(message(e)) }
            finally { if(live) timer=setTimeout(refresh,5000) }
        }
        void refresh()
        return ()=>{live=false;clearTimeout(timer)}
    },[key,revision])
    return {data,error,refresh:()=>setRevision(n=>n+1)}
}
function useAction(refresh:()=>void) {
    const [busy,setBusy]=useState(false)
    const [notice,setNotice]=useState('')
    const [failed,setFailed]=useState(false)
    async function send(path:string, body?:unknown, method:'post'|'put'='post') {
        if(busy)return
        setBusy(true);setNotice('');setFailed(false)
        try { const r=await api[method](path,body);setNotice(r.data.message);refresh();return true }
        catch(e){setNotice(message(e));setFailed(true);return false}
        finally{setBusy(false)}
    }
    return {busy,notice,failed,send}
}
function RunLinks({runs}:{runs:Run[]}) {
    return <ul>{runs.map(r=><li key={r.id}><Link className="text-blue-700 underline" to={'/web-practice/'+r.id}>
        {r.exercise} · {r.role} · {r.blueTeam} / {r.redTeam} · {r.state}</Link></li>)}</ul>
}
function webStage(state: string | null) {
    const labels: Record<string,string> = {
        APPROVED:'Chờ RED kiểm tra kết nối và bắt đầu', ACTIVE:'Đang thực hành',
        SUBMITTED:'Chờ giảng viên xem bài', RETURNED:'Giảng viên yêu cầu bổ sung',
        CONFIRMED:'Chờ công bố điểm', PUBLISHED:'Đã công bố điểm',
    }
    return state ? labels[state] ?? state : null
}

function webLabLabel(status: string) {
    const labels: Record<string,string> = {
        READY:'Lab sẵn sàng', NOT_STARTED:'Lab chưa khởi động', NOT_READY:'Lab chưa sẵn sàng',
        STARTING:'Lab đang khởi động', STOPPING:'Lab đang dừng', STOPPED:'Lab đã dừng', ERROR:'Lab gặp lỗi',
    }
    return labels[status] ?? status
}

function webTeam(run: Run) {
    return run.role==='RED' ? run.redTeam : run.role==='BLUE' ? run.blueTeam : 'Quan sát'
}

export function WebAssignments() {
    const { search }=useLocation()
    const list=usePoll('web-assignments',async()=>{
        try {
            const assignments=await get<Assignment[]>('/web-practice/assignments')
            return {assignments,approved:[],overviewError:null}
        } catch (error) {
            // Vite can serve new UI code while the previous Backend process is still running.
            const approved=await get<Run[]>('/web-practice')
            return {assignments:[],approved,overviewError:message(error)}
        }
    })
    return <section aria-labelledby="web-assignment-title" className="space-y-3">
        <h2 id="web-assignment-title" className="text-lg font-semibold">Web</h2>
        {list.error && <p role="alert" className="text-red-700">{list.error}</p>}
        {!list.error && !list.data && <p role="status">Đang tải bài Web…</p>}
        {list.data?.overviewError && <p role="status">Chưa tải được tiến độ chuẩn bị Lab: {list.data.overviewError}</p>}
        {!list.error && list.data && !list.data.assignments.length && !list.data.approved.length &&
            <p className="text-sm text-slate-600">{list.data.overviewError?'Chưa có lượt Web được duyệt.':'Chưa có Exercise Web được phân công.'}</p>}
        <div className="grid gap-4 lg:grid-cols-2">
            {list.data?.assignments.map(item=><LabCard key={item.runId ?? item.exerciseId}
                title={item.exercise} scenario={item.scenario} role={item.role} team={item.team ?? 'Chưa có đội'}
                ready={item.labStatus==='READY'} status={webLabLabel(item.labStatus)}
                next={item.waitingReason ?? webStage(item.runState)}
                href={item.runId?'/web-practice/'+item.runId+search:undefined}
                action={item.role==='WHITE'?'Mở phiếu quan sát':!item.canEnter?'Xem lại':item.runState==='APPROVED'?'Vào thực hành':'Tiếp tục'}/>)}
            {list.data?.approved.map(run=><LabCard key={run.id} title={run.exercise} scenario="Web Attack Scenario"
                role={run.role} team={webTeam(run)} ready={false} status="Chưa nhận trạng thái Lab" next={webStage(run.state)}
                href={'/web-practice/'+run.id+search} action="Mở lượt"/>)}
        </div>
    </section>
}
export function WebLabControls({assessment,exerciseId,readOnly}:{assessment:number;exerciseId:number;readOnly:boolean}) {
    const base='/assessments/'+assessment
    const state=usePoll(base,async()=>{
        const [lab,runs,participants,exercise]=await Promise.all([
            get<Session|null>(base+'/web-lab'),get<Run[]>(base+'/web-practice'),
            getExerciseParticipants(exerciseId),getExerciseById(exerciseId),
        ])
        return {lab,runs,participants,exercise}
    })
    const [red,setRed]=useState('')
    const action=useAction(state.refresh)
    const lab=state.data?.lab
    const teams=new Map(state.data?.participants.filter(p=>p.role==='RED' && p.teamId).map(p=>[p.teamId,p.teamName]))
    const selectedRed=teams.has(Number(red)) ? red : teams.size===1 ? String(teams.keys().next().value) : ''
    const approved=state.data?.runs.find(run=>run.sessionId===lab?.id)
    const blocked=state.error ? 'Cần tải được trạng thái Lab và Exercise.' :
        readOnly ? 'Exercise đã kết thúc.' :
        !lab?.ready ? 'Đợi các kiểm tra dịch vụ đạt READY.' :
        state.data?.exercise.status!=='RUNNING' ? 'Chuyển Exercise sang RUNNING trong trang chi tiết Exercise.' :
        !selectedRed ? 'Phân công học viên RED và chọn đội RED.' : ''
    return <section className={panel}><h2>4. Khởi động Web Lab · {lab?.ready?'READY':lab?.status ?? 'Chưa khởi tạo'}</h2>
        {state.error && <p role="alert">{state.error}</p>}
        <Link className="text-blue-700 underline" to={'/exercises/'+exerciseId}>Quản lý trạng thái Exercise</Link>
        <div className="flex gap-2"><button className={button} disabled={action.busy || readOnly || (!!lab && lab.status!=='STOPPED')} onClick={()=>action.send(base+'/web-lab/start')}>Khởi động Web Lab</button>
        <button className={button} disabled={action.busy || !lab?.desiredRunning} onClick={()=>window.confirm('Dừng Web Lab của Assessment này?') && action.send(base+'/web-lab/stop')}>Dừng Lab</button></div>
        <h3 className="font-semibold">5. Kiểm tra READY</h3>
        {lab?.health && <dl>{Object.entries(lab.health).filter(([k])=>k!=='error').map(([k,v])=><div key={k}>{k} · {v?'Đạt':'Chưa đạt'}</div>)}{lab.health.error}</dl>}
        <h3 className="font-semibold">6. Duyệt lượt</h3>
        {approved ? <p role="status">Đã duyệt cho {approved.redTeam} và {approved.blueTeam}.</p> : <>
            <label>Đội RED<select className={field} value={selectedRed} onChange={e=>setRed(e.target.value)}><option value="">Chọn đội RED</option>{[...teams].map(([id,name])=><option key={id} value={String(id)}>{name}</option>)}</select></label>
            <button className={button} disabled={action.busy || !!blocked} onClick={()=>action.send(base+'/web-practice',{sessionId:lab?.id,redTeamId:Number(selectedRed)})}>Duyệt lượt</button>
            {blocked && <p>{blocked}</p>}
        </>}
        <RunLinks runs={state.data?.runs ?? []}/><p role="status">{action.notice}</p></section>
}
export function WebWorkspace() {
    const {id}=useParams()
    return <Practice key={id} path={'/web-practice/'+id}/>
}
function Practice({path}:{path:string}) {
    const { search }=useLocation()
    const [page,setPage]=useState(0)
    const [query,setQuery]=useState('')
    const [origin,setOrigin]=useState('')
    const [channel,setChannel]=useState('')
    const [from,setFrom]=useState('')
    const [until,setUntil]=useState('')
    const filters=new URLSearchParams({page:String(page),search:query,origin,channel})
    if(from) filters.set('from',new Date(from).toISOString())
    if(until) filters.set('until',new Date(until).toISOString())
    const state=usePoll(path+filters.toString(),async()=>{
        const work=await get<Workspace>(path)
        const review=work.run.role==='BLUE' || work.run.role==='INSTRUCTOR'
        return {work,logs:review?await get<Log[]>(path+'/logs?'+filters):[],
            result:review?await get<Result>(path+'/result'):null}
    })
    const action=useAction(state.refresh)
    const [local,setLocal]=useState<Draft|null>(null)
    const [comment,setComment]=useState('')
    const [points,setPoints]=useState('')
    const [preview,setPreview]=useState(false)
    const [now,setNow]=useState(Date.now)
    const [savedDraft,setSavedDraft]=useState<Draft|null>(null)
    const [selectedLog,setSelectedLog]=useState<Log|null>(null)
    useEffect(()=>{
        if(state.data?.work.run.role!=='RED' || state.data.work.run.state!=='APPROVED') return
        const timer=setInterval(()=>setNow(Date.now()),1000)
        return ()=>clearInterval(timer)
    },[state.data?.work.run.role,state.data?.work.run.state])
    const data=state.data
    if(!data)return <section className={panel}>
        <Link className="text-sm font-semibold text-cyan-800 underline" to={'/my-labs'+search}>← Bài thực hành</Link>
        <p role={state.error?'alert':'status'}>{state.error || 'Đang tải bài thực hành Web…'}</p>
    </section>
    const {work,logs,result}=data
    const r=work.run
    if(r.role==='WHITE') return <main className="space-y-4">
        <LabHeader title={r.exercise} scenario="Web Attack Scenario" role="WHITE" team="Quan sát"
            ready={!!work.session?.ready} status={webStage(r.state) ?? ''}/>
        <ObservationWorkspace path={path}/>
    </main>
    const draft={...blank,...(local ?? work.draft)}
    const editDraft=(next: Draft)=>{
        setLocal(next)
    }
    const selected=draft.eventIds ?? []
    const editable=r.role==='BLUE' && ['ACTIVE','RETURNED'].includes(r.state)
    const ready=!!work.session?.ready && !state.error
    const sections=[['application','Ứng dụng hoặc asset'],['findings','Nhận định điều tra'],['title','Tiêu đề báo cáo'],['summary','Tóm tắt và timeline'],['conclusion','Kết luận phát hiện'],['recommendations','Khuyến nghị phòng thủ']] as const
    const missing=[
        !r.acknowledgedAt && 'Xác nhận Alert.',
        !selected.length && 'Chọn ít nhất một Event.',
        !draft.classification && 'Chọn phân loại.',
        ...sections.filter(([key])=>!draft[key]?.trim()).map(([,label])=>'Điền '+label.toLowerCase()+'.'),
    ].filter(Boolean)
    const connection=work.connection ?? {request:null,success:null,checkedAt:null}
    const checkedAt=connection.checkedAt ? Date.parse(connection.checkedAt) : NaN
    const remaining=connection.success && Number.isFinite(checkedAt)
        ? Math.min(120,Math.max(0,Math.ceil((checkedAt+120000-now)/1000))) : 0
    const queued=!!connection.request && connection.success===null
    const redNext=!ready ? 'Chờ Lab sẵn sàng.' : r.state!=='APPROVED' ? 'Tình huống đã được kích hoạt.'
        : queued ? 'Đang chờ kết quả kiểm tra kết nối.'
        : connection.success && !remaining ? 'Kết nối đã hết hạn. Kiểm tra lại để tiếp tục.'
        : remaining ? 'Có thể kích hoạt trong '+remaining+' giây.' : 'Kiểm tra kết nối để tiếp tục.'
    return <main className="min-w-0 space-y-4">
        <LabHeader title={r.exercise} scenario="Web Attack Scenario" role={r.role} team={webTeam(r)}
            ready={ready} status={webStage(r.state) ?? ''}/>
        {r.role==='BLUE' && <LabSectionLinks sections={[['web-tasks','Nhiệm vụ'],['web-alerts','Cảnh báo'],['web-logs','Nhật ký'],['web-investigation','Điều tra và báo cáo'],...(result?[['web-result','Kết quả'] as const]:[])]}/>}
        {(state.error || action.notice) && <p role={state.error || action.failed?'alert':'status'} className="rounded-lg bg-slate-100 p-3 text-sm">{state.error || action.notice}</p>}
        {r.role==='RED'?<section className={panel}><h2>Kích hoạt tình huống HTTP mô phỏng</h2><p>Kiểm tra kết nối từ Linux Client tới Web Server đã phân công, sau đó kích hoạt bộ nhật ký đào tạo.</p>
        <button className={button} disabled={!ready || action.busy || queued || r.state!=='APPROVED'} onClick={()=>action.send(path+'/probe')}>Kiểm tra kết nối</button>
        <p className="text-sm">{redNext}</p>
        <p className="text-sm">{connection.success===true?'Kết nối thành công':connection.success===false?'Kiểm tra thất bại':connection.request?'Đang kiểm tra':'Chưa kiểm tra'}</p>
        <RedCatalog path={path} ready={ready && r.state==='APPROVED'} remaining={remaining}
            active={!!r.activatedAt} onActivated={state.refresh}/>
        <dl className="space-y-1 border-t border-slate-200 pt-3 text-sm">
            <div><dt className="font-medium">Lần kiểm tra gần nhất</dt><dd>{connection.checkedAt ? new Date(connection.checkedAt).toLocaleString('vi-VN') : 'Chưa có'}</dd></div>
            {r.activatedAt && <div><dt className="font-medium">Đã kích hoạt tình huống</dt><dd>{new Date(r.activatedAt).toLocaleString('vi-VN')}</dd></div>}
        </dl></section>:
        <><section id="web-tasks" className={panel+' scroll-mt-4'}><h2 className="font-semibold">Nhiệm vụ phòng thủ</h2>{work.tasks.map(t=><p key={t.name}>{t.name} · {t.maximum} điểm · {t.status}<br/>{t.description}</p>)}</section>
        <section id="web-alerts" className={panel+' scroll-mt-4'}><h2 className="font-semibold">Security Alerts</h2>{!work.alerts.length && <p>{r.state==='APPROVED'?'Chờ RED kích hoạt tình huống.':'Chưa có cảnh báo từ Detection Engine.'}</p>}
        {work.alerts.map(a=><p key={a.id}>#{a.id} · {a.severity} · {a.reason} · {a.detectedAt} · độ trễ {a.latencyMs} ms</p>)}
        {editable && <button className={button} disabled={action.busy || !ready || !work.alerts.length || !!r.acknowledgedAt} onClick={()=>action.send(path+'/acknowledge')}>Xác nhận đã nhận diện Alert</button>}</section>
        <section id="web-logs" className={panel+' scroll-mt-4'}><h2 className="font-semibold">Web Access Log và Application Log</h2>
        <label>Tìm Event, loại, mức độ, HTTP, tài nguyên, IP hoặc ứng dụng<input className={field} value={query} onChange={e=>{setQuery(e.target.value);setPage(0)}}/></label>
        <label>Nguồn<select value={origin} onChange={e=>{setOrigin(e.target.value);setPage(0)}}><option value="">Tất cả</option><option>SYNTHETIC</option><option>OBSERVED</option></select></label>
        <label>Log<select value={channel} onChange={e=>{setChannel(e.target.value);setPage(0)}}><option value="">Tất cả</option><option>ACCESS</option><option>APPLICATION</option></select></label>
        <label>Từ <input type="datetime-local" value={from} onChange={e=>{setFrom(e.target.value);setPage(0)}}/></label>
        <label>Đến <input type="datetime-local" value={until} onChange={e=>{setUntil(e.target.value);setPage(0)}}/></label>
        <div className="overflow-auto"><table className="w-full text-left text-sm"><thead><tr>{['Chọn','Event','Thời gian','Loại','HTTP','Nguồn','Ứng dụng','Origin','Alert'].map(k=><th key={k}>{k}</th>)}</tr></thead><tbody>
        {logs.map(l=><tr key={l.id}><td><input type="checkbox" aria-label={'Chọn Event '+l.id} disabled={!editable} checked={selected.includes(l.id)} onChange={e=>editDraft({...draft,eventIds:e.target.checked?[...selected,l.id]:selected.filter(i=>i!==l.id)})}/></td>
        <td><button type="button" className="text-cyan-800 underline" onClick={()=>setSelectedLog(l)}>#{l.id}</button></td>
        <td>{l.timestamp}</td><td>{l.type} · {l.severity}</td><td>{l.method} {l.resource} · {l.status}</td><td>{l.source}</td><td>{l.application}</td><td>{l.origin}</td><td>{l.alertId}</td></tr>)}</tbody></table></div>
        {selectedLog && <article className="space-y-1 rounded-lg bg-slate-100 p-3" aria-label="Chi tiết Event">
            <h3 className="font-semibold">Event #{selectedLog.id}</h3>
            <p>{selectedLog.method} {selectedLog.resource} · HTTP {selectedLog.status} · {selectedLog.channel} · {selectedLog.origin}</p>
            <p>{selectedLog.timestamp} · {selectedLog.source} · {selectedLog.application}</p>
            {selectedLog.alertId && <p>Alert liên quan #{selectedLog.alertId}</p>}
            <button className={button} onClick={()=>setSelectedLog(null)}>Đóng chi tiết</button>
        </article>}
        {logs.length===0 && <p className="text-sm text-slate-600">Chưa có nhật ký phù hợp với bộ lọc.</p>}
        <button className={button} disabled={page===0} onClick={()=>setPage(p=>p-1)}>Trang trước</button> {page+1} <button className={button} disabled={logs.length<100} onClick={()=>setPage(p=>p+1)}>Trang sau</button></section>
        <section id="web-investigation" className={panel+' scroll-mt-4'}><h2 className="font-semibold">Điều tra và báo cáo</h2><p>{selected.length} Event đã chọn</p>
        <label>Phân loại<select className={field} disabled={!editable} value={draft.classification ?? ''} onChange={e=>editDraft({...draft,classification:e.target.value})}><option value="">Chọn phân loại</option><option value="NORMAL">Hoạt động bình thường</option><option value="ACCESS_ANOMALY">Truy cập bất thường</option><option value="OUTAGE">Gián đoạn dịch vụ</option></select></label>
        {sections.map(([k,label])=><label key={k} className="block">{label}<textarea className={field} readOnly={!editable} value={draft[k] ?? ''} onChange={e=>editDraft({...draft,[k]:e.target.value})}/></label>)}
        {editable && <><button className={button} disabled={action.busy || !!state.error} onClick={async()=>{if(await action.send(path+'/draft',draft,'put')) setSavedDraft(draft)}}>Lưu bản nháp</button>
        <p role="status" className="text-sm">{savedDraft && JSON.stringify(savedDraft)===JSON.stringify(draft)?'Đã lưu bản nháp.':local?'Có thay đổi chưa lưu.':'Bạn có thể lưu bản nháp trước khi nộp.'}</p>
        <button className={button} onClick={()=>setPreview(!preview)}>Xem trước bài nộp</button>
        {preview && <article><h3>{draft.title}</h3><p>{draft.summary}</p><p>{draft.findings}</p><p>{draft.conclusion}</p><p>{draft.recommendations}</p><p>Event: {selected.join(', ')}</p></article>}
        <button className={button} disabled={!!missing.length || !!state.error || action.busy} onClick={()=>window.confirm('Nộp phiên bản này để chấm điểm?') && action.send(path+'/submit',draft)}>Nộp bài</button>
        {missing.length>0 && <ul className="list-disc space-y-1 pl-5 text-sm" aria-label="Điều kiện còn thiếu">{missing.map(issue=><li key={String(issue)}>{issue}</li>)}</ul>}</>}</section>
        {result && <section id="web-result" className={panel+' scroll-mt-4'}><h2 className="font-semibold">Kết quả và nhận xét</h2><p>Phiên bản {result.version} · {result.submittedAt ?? 'Chưa nộp'} · {result.feedback}</p>
        <p>Thời gian nhận diện: {result.studentDetectionSeconds===null?'Chưa đo':result.studentDetectionSeconds+' giây'} · Phản ứng: Không áp dụng</p>
        {result.evidence?.map(e=><details key={e.id}><summary>Evidence #{e.id} · {e.type==='WEB_REPORT_RECEIPT'?'Biên nhận báo cáo':'Đối chiếu điều tra'} · {e.verification}</summary>
            <p>Bài nộp v{e.version} · Báo cáo #{e.reportId} · {new Date(e.recordedAt).toLocaleString()}</p>
            <p>Event học viên đã nộp: {e.selectedEvents.join(', ')}</p></details>)}
        {result.raw!==null && <><p>{r.state==='PUBLISHED'?'Điểm chính thức':'Điểm dự kiến'} · {result.raw}/{result.maximum} điểm thô · {result.normalized}/100 chuẩn hóa</p>
        {result.grades.map(g=><p key={g.scoreId}>{g.criterion} · {g.awarded}/{g.maximum} · {g.source} · {g.reason} · Evidence {g.evidenceIds.join(', ')}</p>)}</>}
        {r.role==='INSTRUCTOR' && ['SUBMITTED','CONFIRMED'].includes(r.state) && <><label>Điểm báo cáo<input type="number" min="0" step=".01" className={field} value={points} onChange={e=>setPoints(e.target.value)}/></label>
        <label>Nhận xét<textarea className={field} value={comment} onChange={e=>setComment(e.target.value)}/></label>
        {(['return','confirm','publish'] as const).map((a,i)=><button key={a} className={button} disabled={action.busy || (a==='publish'?r.state!=='CONFIRMED':r.state!=='SUBMITTED' || !comment.trim() || (a==='confirm' && points===''))} onClick={()=>action.send(path+'/review/'+a,{version:result.version,comment,points:points===''?null:Number(points)})}>{['Yêu cầu bổ sung','Xác nhận kết quả','Công bố điểm'][i]}</button>)}</>}</section>}</>}
        {r.role==='INSTRUCTOR' && <ObservationWorkspace path={path} staff/>}
    </main>
}

function RedCatalog({path,ready,remaining,active,onActivated}: {
    path:string;ready:boolean;remaining:number;active:boolean;onActivated:()=>void
}) {
    const state=usePoll(path+'/catalog',()=>get<RedRead|null>(path+'/catalog'))
    const action=useAction(()=>{state.refresh();onActivated()})
    const read=state.data
    const recorded=read?.httpStatus===200 && read.eventId!=null
    return <section className="space-y-3 rounded-lg border border-slate-200 p-4">
        <h3 className="font-semibold">Đọc danh mục ứng dụng</h3>
        <p className="text-sm">Gửi yêu cầu đọc danh mục của ứng dụng Lab và đợi nhật ký được thu thập.</p>
        {state.error && <p role="alert">{state.error}</p>}
        {read && <p role="status">{read.httpStatus===null?'Đang chờ Runner.':read.httpStatus===0?'Không nhận được phản hồi.':'HTTP '+read.httpStatus}
            {read.eventId!=null ? ' · Nhật ký OBSERVED #'+read.eventId : read.httpStatus===200 ? ' · Chờ Collector.' : ''}</p>}
        <div className="flex flex-wrap gap-2">
            <button className={button} disabled={!ready || !remaining || action.busy || recorded || !!state.error}
                onClick={()=>action.send(path+'/catalog')}>Đọc danh mục</button>
            <button className={labAction} disabled={!ready || !remaining || action.busy || !recorded || !!state.error}
                onClick={()=>action.send(path+'/activate')}>Kích hoạt tình huống đã duyệt</button>
        </div>
        {active && <p role="status">{read?.simulationEvents ? 'Backend đã nhận '+read.simulationEvents+' nhật ký SYNTHETIC cho BLUE.' : 'Đã kích hoạt. Đang chờ nhật ký mô phỏng.'}</p>}
        {action.notice && <p role={action.failed?'alert':'status'}>{action.notice}</p>}
    </section>
}

function ObservationWorkspace({path,staff=false}:{path:string;staff?:boolean}) {
    const state=usePoll(path+'/observation',()=>get<Observation>(path+'/observation'))
    const action=useAction(state.refresh)
    const [draft,setDraft]=useState<{milestone:string;note:string}|null>(null)
    const own=!staff?state.data?.notes[0]:undefined
    const value=draft ?? {milestone:own?.milestone ?? '',note:own?.note ?? ''}
    const submitted=!!own?.submittedAt
    return <section className={panel}>
        <h2 className="font-semibold">Phiếu quan sát WHITE</h2>
        {state.error && <p role="alert">{state.error}</p>}
        {!state.data && !state.error && <p role="status">Đang tải phiếu quan sát…</p>}
        {state.data && <><h3 className="font-medium">Diễn biến của lượt</h3>
            {!state.data.timeline.length && <p>Chờ RED kích hoạt tình huống.</p>}
            <ol className="space-y-1 text-sm">{state.data.timeline.map(m=><li key={m.kind}>
                {milestones[m.kind]} · {new Date(m.at).toLocaleString('vi-VN')}
            </li>)}</ol>
            {staff ? <div className="space-y-3">{state.data.notes.length===0 && <p>Chưa có phiếu được nộp.</p>}
                {state.data.notes.map(note=><article key={note.actorId} className="rounded-lg border p-3">
                    <h3>{note.author} · {milestones[note.milestone]}</h3><p className="whitespace-pre-wrap">{note.note}</p>
                </article>)}</div> : submitted ? <article className="rounded-lg bg-emerald-50 p-3">
                    <h3>Đã nộp phiếu · {new Date(own.submittedAt!).toLocaleString('vi-VN')}</h3>
                    <p>{milestones[own.milestone]}</p><p className="whitespace-pre-wrap">{own.note}</p>
                </article> : <div className="space-y-2">
                    <label>Mốc quan sát<select className={field} value={value.milestone} onChange={e=>setDraft({...value,milestone:e.target.value})}>
                        <option value="">Chọn mốc</option>
                        {state.data.timeline.map(m=><option key={m.kind} value={m.kind}>{milestones[m.kind]}</option>)}
                    </select></label>
                    <label>Nhận xét<textarea className={field} maxLength={4000} value={value.note}
                        onChange={e=>setDraft({...value,note:e.target.value})}/></label>
                    {(!value.milestone || !value.note.trim()) && <p className="text-sm">Chọn mốc và nhập nhận xét để nộp.</p>}
                    <div className="flex flex-wrap gap-2">
                        <button className={button} disabled={!value.milestone || action.busy || !!state.error}
                            onClick={()=>action.send(path+'/observation',value,'put')}>Lưu nháp</button>
                        <button className={labAction} disabled={!value.milestone || !value.note.trim() || action.busy || !!state.error}
                            onClick={()=>window.confirm('Nộp và khóa phiếu quan sát?') && action.send(path+'/observation/submit',value)}>Nộp phiếu</button>
                    </div>
                </div>}
        </>}
        {action.notice && <p role={action.failed?'alert':'status'}>{action.notice}</p>}
    </section>
}
