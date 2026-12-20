import { lazy, Suspense, useEffect } from 'react'
import { Link, NavLink, Outlet, Route, Routes, useLocation } from 'react-router'
import { Status } from './shared/Status'
import { usePreferences } from './shared/preferences'

const CatalogPage = lazy(() => import('./catalog/CatalogPage'))
const ExercisePage = lazy(() => import('./catalog/ExercisePage'))
const PlanPage = lazy(() => import('./plan/PlanPage'))
const HistoryPage = lazy(() => import('./plan/HistoryPage'))

const links = [
  ['/exercises', 'Каталог'],
  ['/plan', 'Мій план'],
  ['/history', 'Журнал'],
]

function Layout() {
  const theme = usePreferences((state) => state.theme)
  const toggle = usePreferences((state) => state.toggleTheme)
  const { pathname } = useLocation()
  useEffect(() => { document.documentElement.dataset.theme = theme }, [theme])
  useEffect(() => { window.scrollTo(0, 0) }, [pathname])

  return <div className="layout">
    <a href="#main-content" className="skip-link" onClick={(event) => {
      event.preventDefault()
      document.getElementById('main-content')?.focus()
    }}>До основного вмісту</a>
    <header className="topbar"><div className="topbar__inner">
      <Link to="/" className="brand"><span className="brand__mark" aria-hidden="true">WP</span>Workout Planner</Link>
      <nav className="topbar__links" aria-label="Основна навігація">{links.map(([path, label]) => <NavLink key={path} to={path}>{label}</NavLink>)}</nav>
      <button className="button topbar__theme" onClick={toggle} aria-pressed={theme === 'dark'}>Темна тема</button>
    </div></header>
    <main id="main-content" tabIndex={-1} className="layout__main">
      <Suspense fallback={<Status kind="loading" title="Завантажуємо сторінку…" />}><Outlet /></Suspense>
    </main>
    <footer className="layout__footer"><span>Workout Planner · Вебсистеми, №12</span><span>Каталог: <a href="https://wger.de/" target="_blank" rel="noreferrer">wger</a></span></footer>
  </div>
}

function Home() {
  return <>
    <section className="hero">
      <div className="hero__body">
        <span className="eyebrow hero__eyebrow">Особистий тренувальний простір</span>
        <h1>Від вправи<br />до звички<span>.</span></h1>
        <p>Знайди потрібну вправу, заплануй підходи та відміть, що вдалося виконати.</p>
        <div className="actions">
          <Link className="button button--primary" to="/exercises">Відкрити каталог →</Link>
          <Link className="button hero__secondary" to="/plan">Мій план</Link>
        </div>
      </div>
      <div className="hero__art" aria-hidden="true"><span>01 / ПЛАН</span><b>03<span>×</span>10</b><span>ПІДХОДИ · ПОВТОРЕННЯ</span></div>
    </section>
    <section className="home-steps" aria-label="Як користуватися">
      <article className="panel"><span className="eyebrow">01 / Пошук</span><h2>Обери вправу</h2><p>Звідки почати? Обери потрібну групу в каталозі.</p></article>
      <article className="panel"><span className="eyebrow">02 / План</span><h2>Задай навантаження</h2><p>Запиши дату, кількість підходів і повторень.</p></article>
      <article className="panel"><span className="eyebrow">03 / Результат</span><h2>Відміть виконання</h2><p>Переглянь виконані вправи та сумарні повторення в журналі.</p></article>
    </section>
  </>
}

export default function App() {
  return <Routes><Route element={<Layout />}>
    <Route index element={<Home />} />
    <Route path="exercises" element={<CatalogPage />} />
    <Route path="exercises/:id" element={<ExercisePage />} />
    <Route path="plan" element={<PlanPage />} />
    <Route path="history" element={<HistoryPage />} />
    <Route path="*" element={<Status title="Сторінку не знайдено"><Link to="/">На головну</Link></Status>} />
  </Route></Routes>
}
