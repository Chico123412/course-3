import { queryOptions } from '@tanstack/react-query'

interface Page<T> { count: number; next: string | null; results: T[] }
interface CategoryDto { id: number; name: string }
interface ExerciseDto {
  id: number
  category: CategoryDto
  equipment: { name: string }[]
  muscles: { name: string; name_en: string }[]
  translations: { name: string; language: number; description: string }[]
  images: { image: string; is_main: boolean }[]
  license_author?: string
  license?: { full_name: string; url: string }
}

export interface Exercise {
  id: number
  name: string
  description: string
  image: string | undefined
  category: string
  equipment: string[]
  muscles: string[]
  author?: string
  license?: string
}

const categoryNames: Record<string, string> = {
  Abs: 'Прес', Arms: 'Руки', Back: 'Спина', Calves: 'Литки',
  Chest: 'Груди', Legs: 'Ноги', Shoulders: 'Плечі', Cardio: 'Кардіо',
}

const base = (import.meta.env.VITE_WGER_API ?? 'https://wger.de/api/v2/').replace(/\/?$/, '/')

async function get<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await fetch(new URL(path, base), {
    headers: { Accept: 'application/json' },
    signal,
  })
  if (!response.ok) throw new Error(`Не вдалося отримати дані (HTTP ${response.status}).`)
  return response.json() as Promise<T>
}

// Вміст API відображається тільки як текст, без вставляння стороннього HTML.
export function mapExercise(dto: ExerciseDto): Exercise {
  const translation = dto.translations.find((item) => item.language === 15)
    ?? dto.translations.find((item) => item.language === 2)
    ?? dto.translations[0]
  const description = (translation?.description ?? '')
    .replace(/<\/?(?:p|li)\b[^>]*>|<br\s*\/?>/gi, '\n')
    .replace(/<[^>]*>/g, '')
    .replaceAll('&nbsp;', ' ').replaceAll('&amp;', '&').replaceAll('&#39;', "'").trim()
  const image = (dto.images.find((item) => item.is_main) ?? dto.images[0])?.image
  return {
    id: dto.id,
    name: translation?.name ?? `Вправа №${dto.id}`,
    description,
    image: image?.startsWith('https://') ? image : undefined,
    category: categoryNames[dto.category.name] ?? dto.category.name,
    equipment: dto.equipment.map((item) => item.name),
    muscles: dto.muscles.map((item) => item.name_en || item.name),
    author: dto.license_author,
    license: dto.license?.full_name,
  }
}

export const exerciseRepository = {
  async categories(signal?: AbortSignal) {
    const page = await get<Page<CategoryDto>>('exercisecategory/?limit=50', signal)
    return page.results.map(({ id, name }) => ({ id, name: categoryNames[name] ?? name }))
  },
  async list(category: number, signal?: AbortSignal) {
    const limit = 100
    const path = (offset: number) => `exerciseinfo/?category=${category}&limit=${limit}&offset=${offset}`
    const first = await get<Page<ExerciseDto>>(path(0), signal)
    const rest = []
    let page = first
    while (page.next) {
      const offset = new URL(page.next, base).searchParams.get('offset')
      if (!offset || !/^\d+$/.test(offset)) break
      const next = await get<Page<ExerciseDto>>(path(Number(offset)), signal)
      rest.push(...next.results)
      if (next.next === page.next) break
      page = next
    }
    return [...first.results, ...rest].map(mapExercise)
  },
  async detail(id: number, signal?: AbortSignal) {
    return mapExercise(await get<ExerciseDto>(`exerciseinfo/${id}/`, signal))
  },
}

export const categoryOptions = queryOptions({
  queryKey: ['categories'],
  queryFn: ({ signal }) => exerciseRepository.categories(signal),
})
export const catalogOptions = (category: number) => queryOptions({
  queryKey: ['exercises', category],
  queryFn: ({ signal }) => exerciseRepository.list(category, signal),
})
export const exerciseOptions = (id: number) => queryOptions({
  queryKey: ['exercise', id],
  queryFn: ({ signal }) => exerciseRepository.detail(id, signal),
})
