import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { planSchema, today, type PlanData } from './model'

export function PlanForm({ initial, pending, submitLabel, onSubmit, onCancel }: {
  initial?: PlanData
  pending: boolean
  submitLabel: string
  onSubmit: (data: PlanData) => void
  onCancel?: () => void
}) {
  const { handleSubmit, register, formState: { errors } } = useForm<PlanData>({
    resolver: zodResolver(planSchema),
    defaultValues: initial ?? { date: today(), sets: 3, reps: 10, notes: '' },
  })
  return <form className="plan-form" onSubmit={handleSubmit(onSubmit)} noValidate>
    <div className="plan-form__fields">
      <label>Дата<input type="date" aria-invalid={!!errors.date} {...register('date')} />
        {errors.date && <small className="field-error">{errors.date.message}</small>}
      </label>
      <label>Підходи<input type="number" min="1" max="20" aria-invalid={!!errors.sets} {...register('sets', { valueAsNumber: true })} />
        {errors.sets && <small className="field-error">Введи ціле число від 1 до 20.</small>}
      </label>
      <label>Повторення<input type="number" min="1" max="100" aria-invalid={!!errors.reps} {...register('reps', { valueAsNumber: true })} />
        {errors.reps && <small className="field-error">Введи ціле число від 1 до 100.</small>}
      </label>
    </div>
    <label>Примітка<textarea rows={2} placeholder="Необов’язково" {...register('notes')} />
      {errors.notes && <small className="field-error">{errors.notes.message}</small>}
    </label>
    <div className="actions">
      <button className="button button--primary" type="submit" disabled={pending}>{pending ? 'Зберігаємо…' : submitLabel}</button>
      {onCancel && <button type="button" className="button" onClick={onCancel} disabled={pending}>Скасувати</button>}
    </div>
  </form>
}
