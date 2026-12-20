import { Link } from 'react-router'
import { Status } from '../shared/Status'
import { formatDate } from './model'
import { usePlanStore } from './store'

export default function HistoryPage() {
  const entries = usePlanStore((state) => state.entries)
  const completed = entries.filter((entry) => entry.completedAt !== null)
    .sort((a, b) => (b.completedAt ?? '').localeCompare(a.completedAt ?? ''))
  const volume = completed.reduce((total, entry) => total + entry.sets * entry.reps, 0)
  return <>
    <header className="page-head"><span className="eyebrow">Результати</span><h1>Журнал виконання</h1>
      <p>Виконано: {completed.length} · Повторень загалом: {volume}</p></header>
    {!completed.length ? <Status title="Виконаних вправ ще немає">
      <p>Познач вправу виконаною в плані — і вона з’явиться тут.</p><Link className="button" to="/plan">Мій план</Link>
    </Status> : <div className="plan-list">{completed.map((entry) => <article key={entry.id} className="panel">
      <span className="eyebrow">{formatDate(entry.completedAt!)}</span>
      <h2><Link to={`/exercises/${entry.exerciseId}`}>{entry.label}</Link></h2>
      <p>{entry.sets} підходів × {entry.reps} повторень</p>
    </article>)}</div>}
  </>
}
