// @vitest-environment jsdom
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, beforeEach, expect, it, vi } from 'vitest'
import App from '../src/App'
import { usePlanStore } from '../src/plan/store'

const dto = {
  id: 9, category: { id: 10, name: 'Abs' }, equipment: [], muscles: [], images: [],
  translations: [{ language: 15, name: 'Махи гирею', description: '' }],
}
function renderApp(path: string) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false, gcTime: 0 } } })
  return render(<QueryClientProvider client={client}><MemoryRouter initialEntries={[path]}><App /></MemoryRouter></QueryClientProvider>)
}
beforeEach(() => {
  localStorage.clear()
  usePlanStore.setState({ entries: [] })
  vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
  vi.stubGlobal('fetch', vi.fn(async (input: URL) => {
    if (input.pathname.includes('exercisecategory')) return Response.json({ results: [dto.category] })
    if (input.pathname.endsWith('/9/')) return Response.json(dto)
    return Response.json({ count: 1, next: null, results: [dto] })
  }))
})
afterEach(() => { cleanup(); vi.restoreAllMocks(); vi.unstubAllGlobals() })

it('проходить каталог, деталі, валідацію, план і журнал', async () => {
  const user = userEvent.setup()
  renderApp('/exercises?category=10&sort=reverse')
  await user.click(await screen.findByRole('link', { name: 'Деталі вправи →' }))
  expect(await screen.findByRole('heading', { name: 'Махи гирею', level: 1 })).toBeTruthy()
  const sets = screen.getByRole('spinbutton', { name: 'Підходи' })
  await user.clear(sets)
  await user.type(sets, '0')
  await user.click(screen.getByRole('button', { name: 'Додати вправу' }))
  expect(await screen.findByText('Введи ціле число від 1 до 20.')).toBeTruthy()
  await user.clear(sets)
  await user.type(sets, '4')
  await user.click(screen.getByRole('button', { name: 'Додати вправу' }))
  await user.click(await screen.findByRole('link', { name: 'Перейти до плану →' }))
  expect(await screen.findByText('4 підходів × 10 повторень')).toBeTruthy()
  await user.click(screen.getByRole('button', { name: 'Позначити виконаною' }))
  await user.click(screen.getByRole('link', { name: 'Журнал' }))
  expect(await screen.findByText('Виконано: 1 · Повторень загалом: 40')).toBeTruthy()
  expect(JSON.parse(localStorage.getItem('workout-planner:plan:v1')!)[0].completedAt).toBeTruthy()
}, 10000)

it('показує HTTP-помилку і повторює запит', async () => {
  vi.mocked(fetch).mockResolvedValueOnce(new Response(null, { status: 503 }))
  const user = userEvent.setup()
  renderApp('/exercises')
  await screen.findByRole('heading', { name: 'Категорії недоступні' })
  await user.click(screen.getByRole('button', { name: 'Повторити запит' }))
  expect(await screen.findByRole('heading', { name: 'Махи гирею' })).toBeTruthy()
})

it('дозволяє повторити запис після збою сховища', async () => {
  const user = userEvent.setup()
  renderApp('/exercises/9')
  await screen.findByRole('heading', { name: 'Махи гирею' })
  const write = vi.spyOn(Storage.prototype, 'setItem').mockImplementationOnce(() => {
    throw new Error('Quota exceeded')
  })
  await user.click(screen.getByRole('button', { name: 'Додати вправу' }))
  expect(await screen.findByRole('alert')).toBeTruthy()
  expect(usePlanStore.getState().entries).toEqual([])
  await user.click(screen.getByRole('button', { name: 'Повторити збереження' }))
  expect(await screen.findByText('Вправу додано до плану.')).toBeTruthy()
  expect(usePlanStore.getState().entries).toHaveLength(1)
  write.mockRestore()
})
