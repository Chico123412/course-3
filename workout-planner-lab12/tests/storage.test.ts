// @vitest-environment jsdom
import { afterEach, beforeEach, expect, it, vi } from 'vitest'

beforeEach(() => { localStorage.clear(); vi.resetModules() })
afterEach(() => vi.restoreAllMocks())

it('відновлює записи після повторного створення store', async () => {
  const { changePlan, usePlanStore } = await import('../src/plan/store')
  changePlan({ type: 'add', exerciseId: 9, label: 'Махи гирею',
    data: { date: '2026-12-01', sets: 3, reps: 10, notes: '' } })
  const entries = usePlanStore.getState().entries
  vi.resetModules()
  const restored = await import('../src/plan/store')
  expect(restored.usePlanStore.getState().entries).toEqual(entries)
})

it('не падає при зламаному записі та не змінює стан, якщо запис заблоковано', async () => {
  localStorage.setItem('workout-planner:plan:v1', '{ broken ')
  const { changePlan, usePlanStore } = await import('../src/plan/store')
  vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => { throw new Error('quota') })
  const action = { type: 'add', exerciseId: 9, label: 'Махи гирею',
    data: { date: '2026-12-01', sets: 3, reps: 10, notes: '' } } as const
  expect(() => changePlan(action)).toThrow('не зміг зберегти план')
  expect(usePlanStore.getState().entries).toEqual([])
})

it('пам’ятає темну тему після перезавантаження', async () => {
  const { usePreferences } = await import('../src/shared/preferences')
  usePreferences.getState().toggleTheme()
  vi.resetModules()
  const restored = await import('../src/shared/preferences')
  expect(restored.usePreferences.getState().theme).toBe('dark')
})
