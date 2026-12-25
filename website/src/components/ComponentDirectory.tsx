import { useCallback, useEffect, useRef, useState } from 'react'
import { Check, Copy, Search } from 'lucide-react'
import { COMPONENT_LIST, GRADLE_SNIPPET, type ComponentSpec } from '../data/componentCatalog'

const CATEGORIES: ('全部' | ComponentSpec['category'])[] = [
  '全部',
  '导航脚手架',
  '数据展示',
  '表单输入',
  '浮层反馈',
  '设置项',
]

export function ComponentDirectory() {
  const [category, setCategory] = useState<'全部' | ComponentSpec['category']>('全部')
  const [query, setQuery] = useState('')
  const [selectedName, setSelectedName] = useState(COMPONENT_LIST[0].name)
  const [copiedId, setCopiedId] = useState<string | null>(null)
  const [showRightFade, setShowRightFade] = useState(false)
  const tabsScrollRef = useRef<HTMLDivElement>(null)

  const updateTabFade = useCallback(() => {
    const el = tabsScrollRef.current
    if (!el) return
    setShowRightFade(el.scrollWidth - el.clientWidth - el.scrollLeft > 4)
  }, [])

  useEffect(() => {
    updateTabFade()
    window.addEventListener('resize', updateTabFade)
    return () => window.removeEventListener('resize', updateTabFade)
  }, [updateTabFade])

  const normalized = query.trim().toLowerCase()
  const filtered = COMPONENT_LIST.filter((c) => {
    const matchCategory = category === '全部' || c.category === category
    const matchQuery =
      !normalized ||
      c.name.toLowerCase().includes(normalized) ||
      c.summary.toLowerCase().includes(normalized) ||
      c.module.toLowerCase().includes(normalized)
    return matchCategory && matchQuery
  })

  const activeSpec =
    filtered.find((c) => c.name === selectedName) ??
    filtered[0] ??
    COMPONENT_LIST[0]

  const copyText = async (id: string, text: string) => {
    try {
      await navigator.clipboard.writeText(text)
      setCopiedId(id)
      window.setTimeout(() => setCopiedId((cur) => (cur === id ? null : cur)), 1600)
    } catch {
      // Clipboard fallback ignored safely
    }
  }

  return (
    <section id="components" className="mx-auto max-w-6xl scroll-mt-20 px-4 py-12 sm:px-6">
      <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight">全量组件与模块目录</h2>
          <p className="mt-1 text-sm text-[var(--orange-text-secondary)]">
            5 个独立库模块 · 189/189 命名组件可跳过<span className="whitespace-nowrap">（Strong Skipping）</span>
          </p>
        </div>

        <label className="relative flex w-full items-center sm:w-72">
          <Search className="pointer-events-none absolute left-3.5 h-4 w-4 text-[var(--orange-text-secondary)]" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="检索组件或模块名"
            aria-label="检索组件或模块名"
            className="w-full rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] py-2 pr-4 pl-9 text-sm text-[var(--orange-text)] outline-none focus:border-[var(--orange-accent)]"
          />
        </label>
      </div>

      {/* Category Tabs with right-edge gradient fade cue */}
      <div className="relative mb-6">
        <div
          ref={tabsScrollRef}
          onScroll={updateTabFade}
          role="tablist"
          aria-label="组件分类"
          className="no-scrollbar flex gap-1 overflow-x-auto border-b border-[var(--orange-divider)] pr-8"
        >
          {CATEGORIES.map((cat) => {
            const selected = category === cat
            return (
              <button
                key={cat}
                type="button"
                role="tab"
                aria-selected={selected}
                onClick={() => setCategory(cat)}
                className="orange-tab-btn shrink-0 px-3.5 py-2.5 text-sm font-medium transition-[color] duration-150"
                style={{
                  color: selected ? 'var(--orange-text)' : 'var(--orange-text-secondary)',
                }}
              >
                {cat}
              </button>
            )
          })}
        </div>
        {showRightFade && (
          <div
            aria-hidden="true"
            className="pointer-events-none absolute top-0 right-0 bottom-px w-12"
            style={{ background: 'linear-gradient(to left, var(--orange-page) 20%, transparent)' }}
          />
        )}
      </div>

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-[minmax(0,1.2fr)_minmax(0,1fr)]">
        {/* Component Grid */}
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
          {filtered.map((item) => {
            const active = activeSpec.name === item.name
            return (
              <button
                key={item.name}
                type="button"
                onClick={() => setSelectedName(item.name)}
                className="flex flex-col justify-between rounded-[18px] border p-4 text-left transition-[border-color,background-color] duration-150"
                style={{
                  backgroundColor: 'var(--orange-surface)',
                  borderColor: active ? 'var(--orange-accent)' : 'var(--orange-card-border)',
                  boxShadow: 'var(--orange-shadow-card)',
                }}
              >
                <div>
                  <div className="font-mono text-[13px] font-semibold leading-snug text-[var(--orange-text)] [overflow-wrap:anywhere]">
                    {item.name}
                  </div>
                  <div className="mt-1.5 inline-flex rounded-full bg-[var(--orange-surface-secondary)] px-2 py-0.5 font-mono text-[10.5px] font-medium text-[var(--orange-text-secondary)]">
                    {item.module}
                  </div>
                </div>
                <div className="mt-2.5 text-xs leading-relaxed text-[var(--orange-text-secondary)]">
                  {item.summary}
                </div>
              </button>
            )
          })}
          {filtered.length === 0 && (
            <div className="col-span-full rounded-[18px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] p-8 text-center text-sm text-[var(--orange-text-secondary)]">
              未匹配到相关组件
            </div>
          )}
        </div>

        {/* Sticky Code Preview + Install */}
        <div className="space-y-4 self-start lg:sticky lg:top-20">
          <div
            className="rounded-[20px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] p-4"
            style={{ boxShadow: 'var(--orange-shadow-card)' }}
          >
            <div className="flex items-start justify-between gap-3">
              <div className="min-w-0">
                <div className="font-mono text-sm font-semibold leading-snug text-[var(--orange-text)] [overflow-wrap:anywhere]">
                  {activeSpec.name}
                </div>
                <div className="mt-1 inline-flex rounded-full bg-[var(--orange-surface-secondary)] px-2 py-0.5 font-mono text-[10.5px] text-[var(--orange-text-secondary)]">
                  {activeSpec.module}
                </div>
              </div>
              <button
                type="button"
                onClick={() => copyText('comp', activeSpec.snippet)}
                className="inline-flex shrink-0 items-center gap-1.5 rounded-full bg-[var(--orange-surface-secondary)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)]"
              >
                {copiedId === 'comp' ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                {copiedId === 'comp' ? '已复制' : '复制示例'}
              </button>
            </div>
            <pre className="mt-3 overflow-x-auto whitespace-pre-wrap rounded-[14px] bg-[var(--orange-surface-tertiary)] p-3 font-mono text-[10.5px] leading-[1.6] text-[var(--orange-text)] [overflow-wrap:anywhere]">
              <code>{activeSpec.snippet}</code>
            </pre>
          </div>

          <div
            id="install"
            className="scroll-mt-20 rounded-[20px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] p-4"
            style={{ boxShadow: 'var(--orange-shadow-card)' }}
          >
            <div className="flex items-center justify-between gap-3">
              <div className="text-sm font-semibold text-[var(--orange-text)]">
                Gradle 接入（GitHub Pages Maven）
              </div>
              <button
                type="button"
                onClick={() => copyText('gradle', GRADLE_SNIPPET)}
                className="inline-flex shrink-0 items-center gap-1.5 rounded-full bg-[var(--orange-surface-secondary)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)]"
              >
                {copiedId === 'gradle' ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                {copiedId === 'gradle' ? '已复制' : '复制依赖'}
              </button>
            </div>
            <pre className="mt-3 overflow-x-auto whitespace-pre-wrap rounded-[14px] bg-[var(--orange-surface-tertiary)] p-3 font-mono text-[10.5px] leading-[1.6] text-[var(--orange-text)] [overflow-wrap:anywhere]">
              <code>{GRADLE_SNIPPET}</code>
            </pre>
          </div>
        </div>
      </div>
    </section>
  )
}
