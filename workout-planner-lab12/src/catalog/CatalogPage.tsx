import { zodResolver } from '@hookform/resolvers/zod'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { Link, useSearchParams } from 'react-router'
import { Status } from '../shared/Status'
import { ExerciseCard } from './ExerciseCard'
import { catalogOptions, categoryOptions, exerciseOptions } from './repository'
import { filterExercises, searchSchema, type Search } from './search'

const PAGE_SIZE = 9

function Filters({ values, categories, onSubmit }: {
  values: Search
  categories: { id: number; name: string }[]
  onSubmit: (data: Search) => void
}) {
  const { register, handleSubmit, formState: { errors } } = useForm<Search>({
    defaultValues: values, resolver: zodResolver(searchSchema),
  })
  return <form className="filters panel" onSubmit={handleSubmit(onSubmit)} noValidate>
    <label>Назва вправи<input placeholder="Наприклад, присідання" {...register('q')} />
      {errors.q && <small className="field-error">{errors.q.message}</small>}
    </label>
    <label>Група вправ<select {...register('category')}>
      {categories.map(({ id, name }) => <option key={id} value={id}>{name}</option>)}
    </select>{errors.category && <small className="field-error">{errors.category.message}</small>}</label>
    <label>Сортування<select {...register('sort')}>
      <option value="name">За назвою ↑</option><option value="reverse">За назвою ↓</option>
    </select></label>
    <button className="button button--primary" type="submit">Застосувати</button>
  </form>
}

export default function CatalogPage() {
  const [params, setParams] = useSearchParams()
  const client = useQueryClient()
  const categories = useQuery(categoryOptions)
  const selected = categories.data?.find((item) => item.id === Number(params.get('category'))) ?? categories.data?.[0]
  const catalog = useQuery({ ...catalogOptions(selected?.id ?? 0), enabled: !!selected })
  const sort = params.get('sort') === 'reverse' ? 'reverse' : 'name'
  const q = (params.get('q') ?? '').slice(0, 80)
  const items = filterExercises(catalog.data ?? [], q, sort)
  const count = Math.max(1, Math.ceil(items.length / PAGE_SIZE))
  const requested = Number(params.get('page'))
  const page = Number.isSafeInteger(requested) ? Math.max(1, Math.min(count, requested)) : 1

  function changePage(next: number) {
    const values = new URLSearchParams(params)
    values.set('page', String(next))
    setParams(values)
  }
  const values: Search = { q, category: String(selected?.id ?? ''), sort }
  return <>
    <header className="page-head"><span className="eyebrow">Бібліотека wger</span><h1>Каталог вправ</h1>
      <p>Вибери групу, знайди вправу та додай її до свого плану.</p></header>
    {categories.isPending ? <Status kind="loading" title="Завантажуємо категорії…" />
      : categories.isError ? <Status kind="error" title="Категорії недоступні" retry={() => void categories.refetch()}><p>{categories.error.message}</p></Status>
      : !selected ? <Status title="Категорій немає" />
      : <>
        <Filters key={JSON.stringify(values)} values={values} categories={categories.data} onSubmit={(data) => setParams({ ...data, page: '1' })} />
        {catalog.isPending ? <Status kind="loading" title="Завантажуємо вправи…" />
          : catalog.isError ? <Status kind="error" title="Не вдалося завантажити вправи" retry={() => void catalog.refetch()}><p>{catalog.error.message}</p></Status>
          : !items.length ? <Status title="Нічого не знайдено"><p>Спробуй інший пошуковий запит.</p><button className="button" onClick={() => setParams({ category: String(selected.id) })}>Очистити пошук</button></Status>
          : <>
            <div className="results"><p role="status">Знайдено: {items.length} · {selected.name}</p><Link to="/plan">Мій план →</Link></div>
            <div className="card-grid">{items.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE).map((exercise) => (
              <ExerciseCard key={exercise.id} exercise={exercise} prefetch={() => void client.prefetchQuery(exerciseOptions(exercise.id))} />
            ))}</div>
            <nav className="pagination" aria-label="Сторінки каталогу">
              <button className="button" disabled={page === 1} onClick={() => changePage(page - 1)}>← Назад</button>
              <span>Сторінка {page} із {count}</span>
              <button className="button" disabled={page === count} onClick={() => changePage(page + 1)}>Далі →</button>
            </nav>
          </>}
      </>}
  </>
}
