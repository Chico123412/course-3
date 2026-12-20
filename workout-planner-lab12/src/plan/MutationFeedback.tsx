export function MutationFeedback({ pending, error, success, retry }: {
  pending: boolean
  error: Error | null
  success: string
  retry: () => void
}) {
  if (pending) return <p className="feedback" role="status">Зберігаємо зміни…</p>
  if (error) return <div className="feedback feedback--error" role="alert">
    <p>{error.message}</p><button className="button" onClick={retry}>Повторити збереження</button>
  </div>
  return success ? <p className="feedback feedback--success" role="status">{success}</p> : null
}
