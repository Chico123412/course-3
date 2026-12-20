import type { ReactNode } from 'react'

interface Props { title: string; children?: ReactNode; kind?: 'error' | 'loading' | 'empty'; retry?: () => void }

export function Status({ title, children, kind = 'empty', retry }: Props) {
  return <section className={`status status--${kind}`} role={kind === 'error' ? 'alert' : kind === 'loading' ? 'status' : undefined}>
    <h2>{title}</h2>
    {children}
    {retry && <button className="button" onClick={retry}>Повторити запит</button>}
  </section>
}
