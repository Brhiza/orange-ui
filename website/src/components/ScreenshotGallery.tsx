import { useEffect, useRef, useState } from 'react'
import { ChevronLeft, ChevronRight, X } from 'lucide-react'
import { SCREENSHOTS, type ScreenshotItem } from '../data/themeAndMedia'

const GALLERY_TABS: { id: 'phone' | 'fold' | 'tablet'; label: string }[] = [
  { id: 'phone', label: '直板手机（9）' },
  { id: 'fold', label: '折叠屏展开（7）' },
  { id: 'tablet', label: '平板横屏（5）' },
]

function splitCaption(caption: string): { resolution: string; desc: string } {
  const sepIdx = caption.indexOf(' · ')
  if (sepIdx === -1) return { resolution: '', desc: caption }
  return {
    resolution: caption.slice(0, sepIdx),
    desc: caption.slice(sepIdx + 3),
  }
}

const UNBROKEN_TERM_RE = /(开\s*\/\s*关|开关|L0–L5|DataTable|OrangeNavStyle\.Classic)/g

function renderCaptionText(text: string) {
  const parts = text.split(UNBROKEN_TERM_RE)
  return parts.map((part, idx) =>
    idx % 2 === 1 ? (
      <span key={idx} className="whitespace-nowrap">
        {part}
      </span>
    ) : (
      part
    )
  )
}

export function ScreenshotGallery() {
  const [activeTab, setActiveTab] = useState<'phone' | 'fold' | 'tablet'>('phone')
  const [selected, setSelected] = useState<ScreenshotItem | null>(null)
  const dialogRef = useRef<HTMLDialogElement>(null)
  const tabRefs = useRef<(HTMLButtonElement | null)[]>([])

  const filtered = SCREENSHOTS.filter((s) => s.formFactor === activeTab)
  const baseUrl = import.meta.env.BASE_URL

  useEffect(() => {
    const dialog = dialogRef.current
    if (!dialog) return
    if (selected && !dialog.open) {
      dialog.showModal()
    } else if (!selected && dialog.open) {
      dialog.close()
    }
  }, [selected])

  const stepSelected = (delta: number) => {
    if (!selected) return
    const idx = filtered.findIndex((i) => i.id === selected.id)
    if (idx < 0) return
    const nextIdx = (idx + delta + filtered.length) % filtered.length
    setSelected(filtered[nextIdx])
  }

  return (
    <section id="gallery" className="mx-auto max-w-6xl scroll-mt-20 px-4 py-12 sm:px-6">
      <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight">真机与模拟器实拍</h2>
          <p className="mt-1 text-sm text-[var(--orange-text-secondary)]">
            Android 16 硬件 GPU 渲染直出，覆盖直板单手、折叠屏 Duo 与平板横屏三形态
          </p>
        </div>

        <div
          role="tablist"
          aria-label="屏幕形态切换"
          className="inline-flex overflow-x-auto border-b border-[var(--orange-divider)]"
        >
          {GALLERY_TABS.map((t, idx) => {
            const isSelected = activeTab === t.id
            return (
              <button
                key={t.id}
                ref={(el) => {
                  tabRefs.current[idx] = el
                }}
                type="button"
                role="tab"
                id={`gallery-tab-${t.id}`}
                aria-selected={isSelected}
                aria-controls={`gallery-panel-${t.id}`}
                tabIndex={isSelected ? 0 : -1}
                onClick={() => setActiveTab(t.id)}
                onKeyDown={(e) => {
                  if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
                    e.preventDefault()
                    const delta = e.key === 'ArrowRight' ? 1 : -1
                    const nextIdx = (idx + delta + GALLERY_TABS.length) % GALLERY_TABS.length
                    setActiveTab(GALLERY_TABS[nextIdx].id)
                    tabRefs.current[nextIdx]?.focus()
                  }
                }}
                className="orange-tab-btn shrink-0 px-4 py-2.5 text-sm font-medium transition-[color] duration-150"
                style={{
                  color: isSelected ? 'var(--orange-text)' : 'var(--orange-text-secondary)',
                }}
              >
                {t.label}
              </button>
            )
          })}
        </div>
      </div>

      <div
        role="tabpanel"
        id={`gallery-panel-${activeTab}`}
        aria-labelledby={`gallery-tab-${activeTab}`}
        className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-3"
      >
        {filtered.map((item) => {
          const { resolution, desc } = splitCaption(item.caption)
          if (item.formFactor === 'phone') {
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setSelected(item)}
                className="group flex flex-row items-stretch overflow-hidden rounded-[22px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] text-left transition-[transform] duration-200 hover:-translate-y-0.5"
                style={{ boxShadow: 'var(--orange-shadow-card)' }}
              >
                <div className="flex w-[142px] shrink-0 items-center justify-center bg-[var(--orange-surface-tertiary)] p-3">
                  <div className="aspect-[9/20] w-full overflow-hidden rounded-[16px] border-2 border-[var(--orange-card-border)] bg-[var(--orange-surface)] shadow-sm">
                    <img
                      src={`${baseUrl}screenshots/${item.file}`}
                      alt={item.title}
                      loading="lazy"
                      className="h-full w-full object-cover"
                    />
                  </div>
                </div>
                <div className="flex min-w-0 flex-1 flex-col justify-between p-4">
                  <div>
                    {resolution && (
                      <span className="inline-flex rounded-full bg-[var(--orange-surface-secondary)] px-2 py-0.5 font-mono text-[10.5px] font-medium text-[var(--orange-text-secondary)]">
                        {resolution}
                      </span>
                    )}
                    <div className="mt-2.5 text-[15px] font-semibold leading-snug text-[var(--orange-text)]">
                      {item.title}
                    </div>
                    <div className="mt-1.5 text-xs leading-relaxed text-[var(--orange-text-secondary)]">
                      {renderCaptionText(desc)}
                    </div>
                  </div>
                  <div className="mt-3 text-[11px] font-medium text-[var(--orange-accent)]">
                    点击查看大图 →
                  </div>
                </div>
              </button>
            )
          }

          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setSelected(item)}
              className="group flex flex-col overflow-hidden rounded-[22px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] text-left transition-[transform] duration-200 hover:-translate-y-0.5"
              style={{ boxShadow: 'var(--orange-shadow-card)' }}
            >
              <div
                className={`flex w-full items-center justify-center bg-[var(--orange-surface-tertiary)] p-2.5 ${
                  item.formFactor === 'fold' ? 'aspect-[9/10]' : 'aspect-[16/10]'
                }`}
              >
                <img
                  src={`${baseUrl}screenshots/${item.file}`}
                  alt={item.title}
                  loading="lazy"
                  className="h-full w-full rounded-[12px] border border-[var(--orange-card-border)] object-contain"
                />
              </div>
              <div className="flex flex-1 flex-col justify-center border-t border-[var(--orange-divider)] px-4 py-3">
                <div className="text-sm font-semibold text-[var(--orange-text)]">{item.title}</div>
                <div className="mt-0.5 text-xs leading-relaxed text-[var(--orange-text-secondary)]">
                  {renderCaptionText(item.caption)}
                </div>
              </div>
            </button>
          )
        })}
      </div>

      {/* Native <dialog closedby="any"> Lightbox */}
      <dialog
        ref={dialogRef}
        closedby="any"
        aria-labelledby="lightbox-title"
        onClose={() => setSelected(null)}
        onClick={(e) => {
          const dialog = dialogRef.current
          if (!dialog || 'closedBy' in HTMLDialogElement.prototype) return
          const rect = dialog.getBoundingClientRect()
          const outside =
            e.clientX < rect.left ||
            e.clientX > rect.right ||
            e.clientY < rect.top ||
            e.clientY > rect.bottom
          if (outside) setSelected(null)
        }}
        className="orange-dialog"
      >
        {selected && (
          <div className="flex flex-col">
            <div className="flex items-center justify-between border-b border-[var(--orange-divider)] px-5 py-3.5">
              <div>
                <h3 id="lightbox-title" className="text-base font-semibold">
                  {selected.title}
                </h3>
                <p className="text-xs text-[var(--orange-text-secondary)]">{selected.caption}</p>
              </div>
              <button
                type="button"
                aria-label="关闭大图"
                onClick={() => setSelected(null)}
                className="flex h-8 w-8 items-center justify-center rounded-full bg-[var(--orange-surface-secondary)] text-[var(--orange-text)]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="relative flex items-center justify-center bg-[var(--orange-surface-tertiary)] p-4 sm:p-6">
              <button
                type="button"
                aria-label="上一张"
                onClick={() => stepSelected(-1)}
                className="absolute left-3 flex h-9 w-9 items-center justify-center rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] text-[var(--orange-text)]"
              >
                <ChevronLeft className="h-4 w-4" />
              </button>
              <img
                src={`${baseUrl}screenshots/${selected.file}`}
                alt={selected.title}
                className="max-h-[72dvh] w-auto rounded-[16px] object-contain"
              />
              <button
                type="button"
                aria-label="下一张"
                onClick={() => stepSelected(1)}
                className="absolute right-3 flex h-9 w-9 items-center justify-center rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] text-[var(--orange-text)]"
              >
                <ChevronRight className="h-4 w-4" />
              </button>
            </div>
          </div>
        )}
      </dialog>
    </section>
  )
}
