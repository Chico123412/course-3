import { useState } from 'react'
import { Link } from 'react-router'
import { Status } from '../shared/Status'
import { formatDate } from './model'
import { MutationFeedback } from './MutationFeedback'
import { PlanForm } from './PlanForm'
import { usePlanStore } from './store'
import { usePlanMutation } from './usePlanMutation'

export default function PlanPage() {
  const entries = usePlanStore((state) => state.entries)
  const [editing, setEditing] = useState<string>()
  const mutation = usePlanMutation()
  const sorted = [...entries].sort((a, b) => a.date.localeCompare(b.date))
  const completed = entries.filter((entry) => entry.completedAt).length
  return <>
    <header className="page-head"><span className="eyebrow">Особистий розклад</span><h1>Мій план</h1>
      <p>Виконано: {completed} із {entries.length}. Зміни залишаються в цьому браузері.</p></header>
    <MutationFeedback pending={mutation.isPending} error={mutation.error}
      success={mutation.isSuccess ? 'Зміни збережено.' : ''}
      retry={() => { if (mutation.variables) mutation.mutate(mutation.variables, { onSuccess: () => setEditing(undefined) }) }} />
    {!entries.length ? <Status title="План ще порожній"><p>Вибери вправу з каталогу, щоб запланувати тренування.</p>
      <Link className="button button--primary" to="/exercises">До каталогу</Link></Status>
      : <div className="plan-list">{sorted.map((entry) => <article key={entry.id} className="panel plan-entry">
          <span className="eyebrow">{formatDate(entry.date)} · {entry.completedAt ? 'Виконано' : 'Заплановано'}</span>
          <h2><Link to={`/exercises/${entry.exerciseId}`}>{entry.label}</Link></h2>
          {editing === entry.id
            ? <PlanForm initial={entry} submitLabel="Зберегти зміни" pending={mutation.isPending}
                onCancel={() => setEditing(undefined)} onSubmit={(data) => mutation.mutate(
                  { type: 'edit', id: entry.id, data }, { onSuccess: () => setEditing(undefined) },
                )} />
            : <>
              <p>{entry.sets} підходів × {entry.reps} повторень{entry.notes ? ` · ${entry.notes}` : ''}</p>
              <div className="actions">
                <button className="button button--primary" disabled={mutation.isPending}
                  onClick={() => mutation.mutate({ type: 'toggle', id: entry.id })}>{entry.completedAt ? 'Повернути в план' : 'Позначити виконаною'}</button>
                <button className="button" disabled={mutation.isPending} onClick={() => setEditing(entry.id)}>Редагувати</button>
                <button className="button button--danger" disabled={mutation.isPending}
                  onClick={() => mutation.mutate({ type: 'remove', id: entry.id })}>Видалити</button>
              </div>
            </>}
        </article>)}</div>}
  </>
}
