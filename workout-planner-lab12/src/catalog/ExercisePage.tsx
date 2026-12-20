import { useQuery } from '@tanstack/react-query'
import { Link, useParams } from 'react-router'
import { PlanForm } from '../plan/PlanForm'
import { MutationFeedback } from '../plan/MutationFeedback'
import { usePlanMutation } from '../plan/usePlanMutation'
import { Status } from '../shared/Status'
import { exerciseOptions } from './repository'

export default function ExercisePage() {
  const id = Number(useParams().id)
  const valid = Number.isSafeInteger(id) && id > 0
  const exercise = useQuery({ ...exerciseOptions(id), enabled: valid })
  const mutation = usePlanMutation()
  if (!valid) return <Status title="Некоректний номер вправи"><Link to="/exercises">До каталогу</Link></Status>
  if (exercise.isPending) return <Status kind="loading" title="Відкриваємо вправу…" />
  if (exercise.isError) return <Status title="Не вдалося відкрити вправу" kind="error"
    retry={() => void exercise.refetch()}><p>{exercise.error.message}</p><Link to="/exercises">До каталогу</Link></Status>
  const item = exercise.data
  return <>
    <Link className="back" to="/exercises">← Каталог вправ</Link>
    <header className="page-head"><span className="eyebrow">{item.category}</span><h1>{item.name}</h1></header>
    <div className="detail-grid">
      <section className="panel detail">
        {item.image && <img className="detail__image" src={item.image} alt={`Ілюстрація: ${item.name}`} />}
        <h2>Про вправу</h2>
        <p className="detail__description">{item.description || 'Опис цієї вправи в каталозі відсутній.'}</p>
        <dl><dt>Обладнання</dt><dd>{item.equipment.join(', ') || 'Не вказано'}</dd>
          <dt>Основні м’язи</dt><dd>{item.muscles.join(', ') || 'Не вказано'}</dd></dl>
        <p className="muted"><a href={`https://wger.de/en/exercise/${id}/view/`} target="_blank" rel="noreferrer">Джерело: wger ↗</a>
          {item.author ? ` · ${item.author}` : ''}{item.license ? ` · ${item.license}` : ''}</p>
      </section>
      <section className="panel">
        <h2>Додати до плану</h2>
        <PlanForm key={id} submitLabel="Додати вправу" pending={mutation.isPending}
          onSubmit={(data) => mutation.mutate({ type: 'add', exerciseId: id, label: item.name, data })} />
        <MutationFeedback pending={mutation.isPending} error={mutation.error}
          success={mutation.isSuccess ? 'Вправу додано до плану.' : ''}
          retry={() => { if (mutation.variables) mutation.mutate(mutation.variables) }} />
        {mutation.isSuccess && <Link to="/plan">Перейти до плану →</Link>}
      </section>
    </div>
  </>
}
