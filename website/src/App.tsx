import { useEffect, useState } from 'react'
import { ExternalLink, Moon, Sun } from 'lucide-react'
import { ComponentDirectory } from './components/ComponentDirectory'
import { LiveWorkbench } from './components/LiveWorkbench'
import { ScreenshotGallery } from './components/ScreenshotGallery'
import { SEED_PRESETS } from './data/themeAndMedia'

const THEME_STORAGE_KEY = 'orange-ui-theme'

function applyDocumentTheme(theme: 'light' | 'dark') {
  const meta = document.querySelector('meta[name="color-scheme"]')
  if (meta) {
    meta.setAttribute('content', theme)
  }
  document.documentElement.dataset.theme = theme
}

export default function App() {
  const [darkTheme, setDarkTheme] = useState<boolean>(() => {
    const saved = localStorage.getItem(THEME_STORAGE_KEY)
    if (saved === 'dark') return true
    if (saved === 'light') return false
    return window.matchMedia('(prefers-color-scheme: dark)').matches
  })
  const [selectedSeedId, setSelectedSeedId] = useState<string>('tangerine')

  const activeSeed = SEED_PRESETS.find((s) => s.id === selectedSeedId) ?? SEED_PRESETS[0]

  useEffect(() => {
    const theme = darkTheme ? 'dark' : 'light'
    applyDocumentTheme(theme)
    localStorage.setItem(THEME_STORAGE_KEY, theme)
  }, [darkTheme])

  useEffect(() => {
    const accent = darkTheme ? activeSeed.darkHex : activeSeed.hex
    document.documentElement.style.setProperty('--orange-accent', accent)
  }, [darkTheme, activeSeed])

  useEffect(() => {
    const onStorage = (e: StorageEvent) => {
      if (e.key === THEME_STORAGE_KEY && (e.newValue === 'light' || e.newValue === 'dark')) {
        setDarkTheme(e.newValue === 'dark')
      }
    }
    window.addEventListener('storage', onStorage)
    return () => window.removeEventListener('storage', onStorage)
  }, [])

  return (
    <div className="min-h-dvh">
      <header className="sticky top-0 z-30 border-b border-[var(--orange-divider)] bg-[var(--orange-page)]/85 backdrop-blur-md">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3.5 sm:px-6">
          <a href="#workbench" className="flex items-center gap-2 text-base font-semibold tracking-tight text-[var(--orange-text)]">
            <span
              className="inline-block h-3 w-3 rounded-full"
              style={{ backgroundColor: darkTheme ? activeSeed.darkHex : activeSeed.hex }}
            />
            Orange UI
          </a>

          <nav aria-label="主导航" className="hidden items-center gap-6 text-sm text-[var(--orange-text-secondary)] sm:flex">
            <a href="#workbench" className="hover:text-[var(--orange-text)]">
              交互台
            </a>
            <a href="#gallery" className="hover:text-[var(--orange-text)]">
              实机实拍
            </a>
            <a href="#components" className="hover:text-[var(--orange-text)]">
              组件清单
            </a>
            <a href="#install" className="hover:text-[var(--orange-text)]">
              快速接入
            </a>
          </nav>

          <div className="flex items-center gap-2">
            <button
              type="button"
              aria-label={darkTheme ? '切换浅色外观' : '切换深色 OLED 外观'}
              onClick={() => setDarkTheme((v) => !v)}
              className="flex h-8 w-8 items-center justify-center rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)]"
            >
              {darkTheme ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </button>
            <a
              href="https://github.com/Brhiza/orange-ui"
              target="_blank"
              rel="noreferrer"
              className="inline-flex items-center gap-1.5 rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)]"
            >
              GitHub
              <ExternalLink className="h-3 w-3" />
            </a>
          </div>
        </div>
      </header>

      <main>
        <LiveWorkbench
          simDark={darkTheme}
          onSimDarkChange={setDarkTheme}
          selectedSeedId={selectedSeedId}
          onSeedChange={setSelectedSeedId}
        />
        <ScreenshotGallery />
        <ComponentDirectory />
      </main>

      <footer className="border-t border-[var(--orange-divider)] py-6 text-center text-xs text-[var(--orange-text-secondary)]">
        <div className="mx-auto flex max-w-6xl flex-col items-center justify-between gap-2 px-4 sm:flex-row sm:px-6">
          <span>Orange UI（橘子） · Apache-2.0</span>
          <a
            href="https://github.com/Brhiza/orange-ui"
            target="_blank"
            rel="noreferrer"
            className="hover:text-[var(--orange-text)]"
          >
            github.com/Brhiza/orange-ui
          </a>
        </div>
      </footer>
    </div>
  )
}
