import { Link } from 'react-router'
import type { Exercise } from './repository'

export function ExerciseCard({ exercise, prefetch }: { exercise: Exercise; prefetch: () => void }) {
  return <article className="exercise-card">
    <span className="eyebrow">{exercise.category}</span>
    <h2>{exercise.name}</h2>
    <p>{exercise.equipment.length ? exercise.equipment.join(', ') : 'Обладнання не вказане'}</p>
    <Link className="button" to={`/exercises/${exercise.id}`} onPointerEnter={prefetch} onFocus={prefetch}>Деталі вправи →</Link>
  </article>
}
