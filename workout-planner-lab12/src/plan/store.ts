import { create } from 'zustand'
import { z } from 'zod'
import { applyPlanChange, entrySchema, type PlanChange, type PlanEntry } from './model'

const KEY = 'workout-planner:plan:v1'

function restorePlan(): PlanEntry[] {
  try {
    const parsed = z.array(entrySchema).safeParse(JSON.parse(localStorage.getItem(KEY) ?? '[]'))
    return parsed.success ? parsed.data : []
  } catch {
    return []
  }
}

export const usePlanStore = create<{ entries: PlanEntry[] }>(() => ({ entries: restorePlan() }))

export function changePlan(change: PlanChange) {
  const entries = applyPlanChange(usePlanStore.getState().entries, change)
  try {
    localStorage.setItem(KEY, JSON.stringify(entries))
  } catch {
    throw new Error('Браузер не зміг зберегти план. Перевір дозвіл на локальне сховище.')
  }
  usePlanStore.setState({ entries })
}
