import { afterEach, expect, it, vi } from 'vitest'
import { exerciseRepository } from '../src/catalog/repository'

const exercise = {
  id: 9, category: { id: 10, name: 'Abs' }, equipment: [{ name: 'Kettlebell' }],
  muscles: [], images: [], translations: [
    { name: 'Swing', language: 2, description: 'English' },
    { name: 'Махи гирею', language: 15, description: '<p>Підніми гирю</p>' },
  ],
}
afterEach(() => vi.unstubAllGlobals())

it('перетворює DTO та передає AbortSignal запиту деталей', async () => {
  const fetchMock = vi.fn().mockResolvedValue(Response.json(exercise))
  vi.stubGlobal('fetch', fetchMock)
  const controller = new AbortController()
  expect(await exerciseRepository.detail(9, controller.signal)).toMatchObject({
    id: 9, name: 'Махи гирею', category: 'Прес', description: 'Підніми гирю',
  })
  const [url, options] = fetchMock.mock.calls[0]
  expect(url.pathname).toBe('/api/v2/exerciseinfo/9/')
  expect(options.signal).toBe(controller.signal)
})

it('витягує всі сторінки категорії та не переходить на сторонній origin', async () => {
  const fetchMock = vi.fn()
    .mockResolvedValueOnce(Response.json({ count: 2, next: 'https://example.test/?offset=100', results: [exercise] }))
    .mockResolvedValueOnce(Response.json({ count: 2, next: null, results: [{ ...exercise, id: 19 }] }))
  vi.stubGlobal('fetch', fetchMock)
  expect((await exerciseRepository.list(10)).map((item) => item.id)).toEqual([9, 19])
  expect(fetchMock.mock.calls[1][0].host).toBe(fetchMock.mock.calls[0][0].host)
  expect(fetchMock.mock.calls[1][0].searchParams.get('category')).toBe('10')
  expect(fetchMock.mock.calls[1][0].searchParams.get('offset')).toBe('100')
})

it('перетворює HTTP-помилку на відхилений запит', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(null, { status: 503 })))
  await expect(exerciseRepository.categories()).rejects.toThrow('HTTP 503')
})
