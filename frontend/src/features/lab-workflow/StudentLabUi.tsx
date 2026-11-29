import { Link, useLocation } from 'react-router'

export const labAction = 'inline-flex items-center rounded-lg bg-cyan-800 px-4 py-2 text-sm font-semibold text-white focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cyan-800 disabled:opacity-50'

export function LabHeader({ title, scenario, role, team, status, ready }: {
    title: string; scenario: string; role: string; team: string; status: string; ready: boolean
}) {
    const { search } = useLocation()
    return <header className="space-y-3 rounded-xl border border-slate-200 bg-white p-5 sm:p-6">
        {role !== 'INSTRUCTOR' && <Link className="text-sm font-semibold text-cyan-800 underline" to={'/my-labs'+search}>← Bài thực hành</Link>}
        <p className="text-sm font-medium text-cyan-800">{scenario}</p>
        <h1 className="break-words text-2xl font-bold text-slate-900">{title}</h1>
        <p className="text-sm text-slate-700">{role} · {team}</p>
        <div className="flex flex-wrap items-center gap-2" role="status">
            <LabBadge ready={ready} label={ready ? 'Lab sẵn sàng' : 'Lab chưa sẵn sàng'}/>
            <span className="text-sm text-slate-700">{status}</span>
        </div>
    </header>
}

export function LabBadge({ready,label}:{ready:boolean;label:string}) {
    return <span className={'rounded-full px-3 py-1 text-xs font-semibold '+(ready ? 'bg-emerald-100 text-emerald-900' : 'bg-amber-100 text-amber-900')}>{label}</span>
}

export function LabCard({title,scenario,role,team,ready,status,next,href,action}:{
    title:string;scenario:string;role:string;team:string;ready:boolean;status:string;next?:string|null;href?:string;action?:string
}) {
    return <article className="flex min-w-0 flex-col gap-3 rounded-xl border border-slate-200 bg-white p-5">
        <div className="flex flex-wrap items-center justify-between gap-2">
            <p className="text-sm font-medium text-cyan-800">{scenario}</p>
            <LabBadge ready={ready} label={status}/>
        </div>
        <h3 className="break-words text-lg font-semibold text-slate-900">{title}</h3>
        <p className="text-sm text-slate-700">{role} · {team}</p>
        {next && <p className="text-sm text-slate-600">{next}</p>}
        {href && <div className="mt-auto pt-1"><Link className={labAction} to={href}>{action}</Link></div>}
    </article>
}

export function LabSectionLinks({sections}:{sections: readonly (readonly [string,string])[]}) {
    return <nav aria-label="Các phần của bài thực hành" className="flex flex-wrap gap-x-4 gap-y-2 rounded-xl border border-slate-200 bg-white p-4">
        {sections.map(([id,label])=><a className="text-sm font-medium text-cyan-800 underline underline-offset-4" key={id} href={'#'+id}>{label}</a>)}
    </nav>
}
