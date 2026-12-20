import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface Preferences { theme: 'light' | 'dark'; toggleTheme: () => void }

export const usePreferences = create<Preferences>()(
  persist(
    (set) => ({
      theme: 'light',
      toggleTheme: () => set((state) => ({ theme: state.theme === 'dark' ? 'light' : 'dark' })),
    }),
    { name: 'workout-planner:preferences:v1', partialize: ({ theme }) => ({ theme }) },
  ),
)
