import { describe, expect, it } from 'vitest'
import { filterExercises, searchSchema } from '../src/catalog/search'
import type { Exercise } from '../src/catalog/repository'
import { applyPlanChange, entrySchema, planSchema } from '../src/plan/model'

const data = { date: '2026-12-01', sets: 3, reps: 10, notes: '' }

describe('План тренувань', () => {
  it('відхиляє некоректну дату, дробові підходи й повторення поза межами', () => {
    for (const values of [{ date: '2026-02-30' }, { sets: 1.5 }, { reps: 0 }, { reps: 101 }]) {
      expect(planSchema.safeParse({ ...data, ...values }).success).toBe(false)
    }
  })

  it('додає, редагує, позначає виконання й видаляє запис', () => {
    const entries = applyPlanChange([], { type: 'add', exerciseId: 9, label: 'Махи гирею', data })
    const [{ id }] = entries
    expect(entrySchema.safeParse(entries[0]).success).toBe(true)
    const edited = applyPlanChange(entries, { type: 'edit', id, data: { ...data, reps: 12 } })
    expect(entries[0].reps).toBe(10)
    expect(edited[0].reps).toBe(12)
    const done = applyPlanChange(edited, { type: 'toggle', id })
    expect(done[0].completedAt).not.toBeNull()
    expect(applyPlanChange(done, { type: 'toggle', id })[0].completedAt).toBeNull()
    expect(applyPlanChange(done, { type: 'remove', id })).toEqual([])
  })
})

describe('Каталог', () => {
  it('застосовує пошук та сортування без зміни початкових даних', () => {
    const exercise = (id: number, name: string): Exercise => ({
      id, name, description: '', image: undefined, category: 'Ноги', equipment: [], muscles: [],
    })
    const results = [exercise(1, 'Присідання'), exercise(2, 'Планка'), exercise(3, 'Випади')]
    expect(filterExercises(results, '  ПЛА ', 'name').map((item) => item.id)).toEqual([2])
    expect(filterExercises(results, '', 'reverse').map((item) => item.id)).toEqual([1, 2, 3])
    expect(filterExercises(results, '', 'name').map((item) => item.id)).toEqual([3, 2, 1])
    expect(results.map((item) => item.id)).toEqual([1, 2, 3])
  })

  it('перевіряє параметри форми фільтра', () => {
    expect(searchSchema.safeParse({ q: '', category: '10', sort: 'name' }).success).toBe(true)
    expect(searchSchema.safeParse({ q: 'a'.repeat(81), category: '10', sort: 'name' }).success).toBe(false)
  })
})
