import { useMutation } from '@tanstack/react-query'
import type { PlanChange } from './model'
import { changePlan } from './store'

export function usePlanMutation() {
  return useMutation({
    mutationFn: async (change: PlanChange) => changePlan(change),
    networkMode: 'always',
  })
}
