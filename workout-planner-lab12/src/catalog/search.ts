import { z } from 'zod'
import type { Exercise } from './repository'

export const searchSchema = z.object({
  q: z.string().trim().max(80, 'Введіть не більше 80 символів.'),
  category: z.string().regex(/^\d+$/, 'Оберіть групу вправ.'),
  sort: z.enum(['name', 'reverse']),
})
export type Search = z.infer<typeof searchSchema>

export function filterExercises(items: Exercise[], q: string, sort: Search['sort']) {
  const needle = q.trim().toLocaleLowerCase()
  return items
    .filter((exercise) => exercise.name.toLocaleLowerCase().includes(needle))
    .sort((a, b) => a.name.localeCompare(b.name, 'uk') * (sort === 'reverse' ? -1 : 1))
}
