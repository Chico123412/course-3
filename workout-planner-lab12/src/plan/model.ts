import { z } from 'zod'

export const planSchema = z.object({
  date: z.iso.date({ error: 'Обери дату тренування.' }),
  sets: z.number({ error: 'Вкажи кількість підходів.' }).int().min(1).max(20),
  reps: z.number({ error: 'Вкажи кількість повторень.' }).int().min(1).max(100),
  notes: z.string().trim().max(160, 'Не більше 160 символів.'),
})
export const entrySchema = planSchema.extend({
  id: z.string(),
  exerciseId: z.number().int().positive(),
  label: z.string().min(1),
  completedAt: z.iso.datetime().nullable(),
})
export type PlanData = z.infer<typeof planSchema>
export type PlanEntry = z.infer<typeof entrySchema>
export type PlanChange =
  | { type: 'add'; exerciseId: number; label: string; data: PlanData }
  | { type: 'edit'; id: string; data: PlanData }
  | { type: 'remove' | 'toggle'; id: string }

export function applyPlanChange(entries: PlanEntry[], change: PlanChange): PlanEntry[] {
  if (change.type === 'add') {
    return [...entries, {
      ...planSchema.parse(change.data), id: crypto.randomUUID(),
      exerciseId: change.exerciseId, label: change.label, completedAt: null,
    }]
  }
  if (!entries.some((entry) => entry.id === change.id)) throw new Error('Запис уже відсутній у плані.')
  if (change.type === 'remove') return entries.filter((entry) => entry.id !== change.id)
  return entries.map((entry) => {
    if (entry.id !== change.id) return entry
    return change.type === 'edit'
      ? { ...entry, ...planSchema.parse(change.data) }
      : { ...entry, completedAt: entry.completedAt ? null : new Date().toISOString() }
  })
}

export function today() {
  const date = new Date()
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000)
  return local.toISOString().slice(0, 10)
}

export function formatDate(value: string) {
  const date = new Date(value.length === 10 ? `${value}T12:00:00` : value)
  return new Intl.DateTimeFormat('uk-UA', { dateStyle: 'medium' }).format(date)
}
