import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { isAxiosError } from 'axios'
import api from '../../services/api'
import type { ApiResponse } from '../exercises/exercise.types'
import { getExerciseById, getExerciseParticipants } from '../exercises/exerciseService'

interface Session { id: string; ready: boolean; status: string; desiredRunning: boolean; health: Record<string, boolean | string | null> | null }
interface Run { id: string; sessionId: string; exercise: string; role: string; state: string; redTeam: string; blueTeam: string; acknowledgedAt: string | null }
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
interface Workspace { run: Run; session: Session | null; connection: { request: string | null; success: boolean | null; checkedAt: string | null }; tasks: Task[]; alerts: Alert[]; draft: Draft | null }
interface Result { version: number; submittedAt: string | null; raw: number | null; maximum: number | null; normalized: number | null; feedback: string | null; studentDetectionSeconds: number | null; grades: {scoreId: number; task: string; criterion: string; maximum: number; awarded: number; source: string; reason: string; evidenceIds: number[]}[] }

interface Result {
    evidence: {id:number;type:string;verification:string;version:number;reportId:number;recordedAt:string;selectedEvents:number[]}[]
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
    async function send(path:string, body?:unknown, method:'post'|'put'='post') {
        if(busy)return
        setBusy(true);setNotice('')
        try { const r=await api[method](path,body);setNotice(r.data.message);refresh() }
        catch(e){setNotice(message(e))}
        finally{setBusy(false)}
    }
    return {busy,notice,send}
}
function RunLinks({runs}:{runs:Run[]}) {
    return <ul>{runs.map(r=><li key={r.id}><Link className="text-blue-700 underline" to={'/web-practice/'+r.id}>
        {r.exercise} · {r.role} · {r.blueTeam} / {r.redTeam} · {r.state}</Link></li>)}</ul>
}
export function WebAssignments() {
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
    return <section className={panel}>
        <h2 className="text-lg font-semibold">Bài thực hành Web được giao</h2>
        {list.error && <p role="alert">{list.error}</p>}
        {!list.error && !list.data && <p role="status">Đang tải…</p>}
        {!list.error && list.data?.overviewError && <>
            <p role="status">Chưa tải được tiến độ chuẩn bị Lab: {list.data.overviewError}</p>
            {list.data.approved.length ? <RunLinks runs={list.data.approved}/> : <p>Chưa có lượt Web được duyệt.</p>}
        </>}
        {!list.error && list.data && !list.data.overviewError && list.data.assignments.length===0 && <p>Chưa có Exercise Web được phân công.</p>}
        {!list.error && list.data?.assignments.map(item=><article key={item.runId ?? item.exerciseId} className="space-y-2 rounded-lg border border-slate-200 p-4">
            <h3 className="font-semibold">{item.exercise}</h3>
            <p className="text-sm">{item.scenario} · {item.role} · {item.team ?? 'Chưa có đội'}</p>
            <p className="text-sm">Exercise {item.exerciseStatus} · Lab {item.labStatus === 'NOT_STARTED' ? 'chưa khởi động' : item.labStatus}
                {item.runState && <> · Lượt {item.runState}</>}</p>
            {item.waitingReason && <p className="text-sm text-slate-600">{item.waitingReason}</p>}
            {item.runId && <Link className={button+' inline-block'} to={'/web-practice/'+item.runId}>
                {item.canEnter ? 'Vào thực hành' : 'Xem lại lượt'}
            </Link>}
        </article>)}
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
        const red=work.run.role==='RED'
        return {work,logs:red?[]:await get<Log[]>(path+'/logs?'+filters),result:red?null:await get<Result>(path+'/result')}
    })
    const action=useAction(state.refresh)
    const [local,setLocal]=useState<Draft|null>(null)
    const [comment,setComment]=useState('')
    const [points,setPoints]=useState('')
    const [preview,setPreview]=useState(false)
    const data=state.data
    if(!data)return <p>{state.error || 'Đang tải bài thực hành Web…'}</p>
    const {work,logs,result}=data
    const r=work.run
    const draft={...blank,...(local ?? work.draft)}
    const selected=draft.eventIds ?? []
    const editable=r.role==='BLUE' && ['ACTIVE','RETURNED'].includes(r.state)
    const ready=!!work.session?.ready && !state.error
    const sections=[['application','Ứng dụng hoặc asset'],['findings','Nhận định điều tra'],['title','Tiêu đề báo cáo'],['summary','Tóm tắt và timeline'],['conclusion','Kết luận phát hiện'],['recommendations','Khuyến nghị phòng thủ']] as const
    const complete=selected.length>0 && !!draft.classification && sections.every(([k])=>draft[k]?.trim())
    return <main className="space-y-4"><section className={panel}><h1>{r.exercise} · {r.role}</h1><p>{r.blueTeam} / {r.redTeam} · {r.state} · {ready?'Lab READY':'Lab chưa sẵn sàng'}</p>
        <p role="status">{state.error || action.notice}</p></section>
        {r.role==='RED'?<section className={panel}><h2>Kích hoạt tình huống HTTP mô phỏng</h2><p>Kiểm tra kết nối từ Linux Client tới Web Server đã phân công, sau đó kích hoạt bộ nhật ký đào tạo.</p>
        <button className={button} disabled={!ready || action.busy || r.state!=='APPROVED'} onClick={()=>action.send(path+'/probe')}>Kiểm tra kết nối</button>
        <p>{work.connection.success===true?'Kết nối thành công':work.connection.success===false?'Kiểm tra thất bại':work.connection.request?'Đang kiểm tra':'Chưa kiểm tra'}</p>
        <button className={button} disabled={!ready || action.busy || r.state!=='APPROVED' || !work.connection.success} onClick={()=>action.send(path+'/activate')}>Kích hoạt tình huống đã duyệt</button></section>:
        <><section className={panel}><h2>Nhiệm vụ phòng thủ</h2>{work.tasks.map(t=><p key={t.name}>{t.name} · {t.maximum} điểm · {t.status}<br/>{t.description}</p>)}</section>
        <section className={panel}><h2>Security Alerts</h2>{!work.alerts.length && <p>Chưa có cảnh báo từ Detection Engine.</p>}
        {work.alerts.map(a=><p key={a.id}>#{a.id} · {a.severity} · {a.reason} · {a.detectedAt} · độ trễ {a.latencyMs} ms</p>)}
        {editable && <button className={button} disabled={action.busy || !ready || !work.alerts.length || !!r.acknowledgedAt} onClick={()=>action.send(path+'/acknowledge')}>Xác nhận đã nhận diện Alert</button>}</section>
        <section className={panel}><h2>Web Access Log và Application Log</h2>
        <label>Tìm Event, loại, mức độ, HTTP, tài nguyên, IP hoặc ứng dụng<input className={field} value={query} onChange={e=>{setQuery(e.target.value);setPage(0)}}/></label>
        <label>Nguồn<select value={origin} onChange={e=>{setOrigin(e.target.value);setPage(0)}}><option value="">Tất cả</option><option>SYNTHETIC</option><option>OBSERVED</option></select></label>
        <label>Log<select value={channel} onChange={e=>{setChannel(e.target.value);setPage(0)}}><option value="">Tất cả</option><option>ACCESS</option><option>APPLICATION</option></select></label>
        <label>Từ <input type="datetime-local" value={from} onChange={e=>{setFrom(e.target.value);setPage(0)}}/></label>
        <label>Đến <input type="datetime-local" value={until} onChange={e=>{setUntil(e.target.value);setPage(0)}}/></label>
        <div className="overflow-auto"><table className="w-full text-left text-sm"><thead><tr>{['Chọn','Event','Thời gian','Loại','HTTP','Nguồn','Ứng dụng','Origin','Alert'].map(k=><th key={k}>{k}</th>)}</tr></thead><tbody>
        {logs.map(l=><tr key={l.id}><td><input type="checkbox" aria-label={'Chọn Event '+l.id} disabled={!editable} checked={selected.includes(l.id)} onChange={e=>setLocal({...draft,eventIds:e.target.checked?[...selected,l.id]:selected.filter(i=>i!==l.id)})}/></td>
        <td>{l.id}</td><td>{l.timestamp}</td><td>{l.type} · {l.severity}</td><td>{l.method} {l.resource} · {l.status}</td><td>{l.source}</td><td>{l.application}</td><td>{l.origin}</td><td>{l.alertId}</td></tr>)}</tbody></table></div>
        <button className={button} disabled={page===0} onClick={()=>setPage(p=>p-1)}>Trang trước</button> {page+1} <button className={button} disabled={logs.length<100} onClick={()=>setPage(p=>p+1)}>Trang sau</button></section>
        <section className={panel}><h2>Điều tra và báo cáo</h2><p>{selected.length} Event đã chọn</p>
        <label>Phân loại<select className={field} disabled={!editable} value={draft.classification ?? ''} onChange={e=>setLocal({...draft,classification:e.target.value})}><option value="">Chọn phân loại</option><option value="NORMAL">Hoạt động bình thường</option><option value="ACCESS_ANOMALY">Truy cập bất thường</option><option value="OUTAGE">Gián đoạn dịch vụ</option></select></label>
        {sections.map(([k,label])=><label key={k} className="block">{label}<textarea className={field} readOnly={!editable} value={draft[k] ?? ''} onChange={e=>setLocal({...draft,[k]:e.target.value})}/></label>)}
        {editable && <><button className={button} disabled={action.busy} onClick={()=>action.send(path+'/draft',draft,'put')}>Lưu bản nháp</button>
        <button className={button} onClick={()=>setPreview(!preview)}>Xem trước bài nộp</button>
        {preview && <article><h3>{draft.title}</h3><p>{draft.summary}</p><p>{draft.findings}</p><p>{draft.conclusion}</p><p>{draft.recommendations}</p><p>Event: {selected.join(', ')}</p></article>}
        <button className={button} disabled={!complete || !r.acknowledgedAt || action.busy} onClick={()=>window.confirm('Nộp phiên bản này để chấm điểm?') && action.send(path+'/submit',draft)}>Nộp bài</button>
        {(!complete || !r.acknowledgedAt) && <p>Cần xác nhận Alert, chọn Event, phân loại và điền đầy đủ điều tra, báo cáo.</p>}</>}</section>
        {result && <section className={panel}><h2>Kết quả và nhận xét</h2><p>Phiên bản {result.version} · {result.submittedAt ?? 'Chưa nộp'} · {result.feedback}</p>
        <p>Thời gian nhận diện: {result.studentDetectionSeconds===null?'Chưa đo':result.studentDetectionSeconds+' giây'} · Phản ứng: Không áp dụng</p>
        {result.evidence?.map(e=><details key={e.id}><summary>Evidence #{e.id} · {e.type==='WEB_REPORT_RECEIPT'?'Biên nhận báo cáo':'Đối chiếu điều tra'} · {e.verification}</summary>
            <p>Bài nộp v{e.version} · Báo cáo #{e.reportId} · {new Date(e.recordedAt).toLocaleString()}</p>
            <p>Event học viên đã nộp: {e.selectedEvents.join(', ')}</p></details>)}
        {result.raw!==null && <><p>{r.state==='PUBLISHED'?'Điểm chính thức':'Điểm dự kiến'} · {result.raw}/{result.maximum} điểm thô · {result.normalized}/100 chuẩn hóa</p>
        {result.grades.map(g=><p key={g.scoreId}>{g.criterion} · {g.awarded}/{g.maximum} · {g.source} · {g.reason} · Evidence {g.evidenceIds.join(', ')}</p>)}</>}
        {r.role==='INSTRUCTOR' && ['SUBMITTED','CONFIRMED'].includes(r.state) && <><label>Điểm báo cáo<input type="number" min="0" step=".01" className={field} value={points} onChange={e=>setPoints(e.target.value)}/></label>
        <label>Nhận xét<textarea className={field} value={comment} onChange={e=>setComment(e.target.value)}/></label>
        {(['return','confirm','publish'] as const).map((a,i)=><button key={a} className={button} disabled={action.busy || (a==='publish'?r.state!=='CONFIRMED':r.state!=='SUBMITTED' || !comment.trim() || (a==='confirm' && points===''))} onClick={()=>action.send(path+'/review/'+a,{version:result.version,comment,points:points===''?null:Number(points)})}>{['Yêu cầu bổ sung','Xác nhận kết quả','Công bố điểm'][i]}</button>)}</>}</section>}</>}
    </main>
}
