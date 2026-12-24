import { useState } from 'react'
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
    <section id="components" className="mx-auto max-w-6xl px-4 py-12 sm:px-6">
      <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold tracking-tight">全量组件与模块目录</h2>
          <p className="mt-1 text-sm text-[var(--orange-text-secondary)]">
            5 个独立库模块 · 179/179 命名组件可跳过（Strong Skipping）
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

      {/* Category Tabs */}
      <div
        role="tablist"
        aria-label="组件分类"
        className="mb-6 flex gap-1 overflow-x-auto border-b border-[var(--orange-divider)]"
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

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-12">
        {/* Component Grid */}
        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:col-span-7">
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
                <div className="flex items-center justify-between gap-2">
                  <span className="truncate font-mono text-sm font-semibold text-[var(--orange-text)]">
                    {item.name}
                  </span>
                  <span className="shrink-0 font-mono text-[11px] text-[var(--orange-text-muted)]">
                    {item.module}
                  </span>
                </div>
                <div className="mt-1.5 text-xs leading-relaxed text-[var(--orange-text-secondary)]">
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

        {/* Code Preview + Install */}
        <div className="space-y-4 lg:col-span-5">
          <div
            className="rounded-[20px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] p-4"
            style={{ boxShadow: 'var(--orange-shadow-card)' }}
          >
            <div className="flex items-center justify-between">
              <div>
                <div className="font-mono text-sm font-semibold text-[var(--orange-text)]">
                  {activeSpec.name}
                </div>
                <div className="text-xs text-[var(--orange-text-secondary)]">{activeSpec.module}</div>
              </div>
              <button
                type="button"
                onClick={() => copyText('comp', activeSpec.snippet)}
                className="inline-flex items-center gap-1.5 rounded-full bg-[var(--orange-surface-secondary)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)]"
              >
                {copiedId === 'comp' ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                {copiedId === 'comp' ? '已复制' : '复制示例'}
              </button>
            </div>
            <pre className="mt-3 overflow-x-auto rounded-[14px] bg-[var(--orange-surface-tertiary)] p-3.5 font-mono text-xs leading-relaxed text-[var(--orange-text)]">
              <code>{activeSpec.snippet}</code>
            </pre>
          </div>

          <div
            id="install"
            className="rounded-[20px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] p-4"
            style={{ boxShadow: 'var(--orange-shadow-card)' }}
          >
            <div className="flex items-center justify-between">
              <div className="text-sm font-semibold text-[var(--orange-text)]">
                Gradle 接入（GitHub Pages Maven）
              </div>
              <button
                type="button"
                onClick={() => copyText('gradle', GRADLE_SNIPPET)}
                className="inline-flex items-center gap-1.5 rounded-full bg-[var(--orange-surface-secondary)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)]"
              >
                {copiedId === 'gradle' ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                {copiedId === 'gradle' ? '已复制' : '复制依赖'}
              </button>
            </div>
            <pre className="mt-3 overflow-x-auto rounded-[14px] bg-[var(--orange-surface-tertiary)] p-3.5 font-mono text-xs leading-relaxed text-[var(--orange-text)]">
              <code>{GRADLE_SNIPPET}</code>
            </pre>
          </div>
        </div>
      </div>
    </section>
  )
}
