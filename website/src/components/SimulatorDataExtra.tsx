import { useState } from 'react'
import { ChevronRight } from 'lucide-react'
import { SimulatorProViz } from './SimulatorProViz'
import type { FormFactor } from './SimulatorTabs'

const STATS = [
  { title: '渲染帧率', value: '120', unit: 'Hz', delta: '+0.4%', pts: [45, 58, 52, 74, 70, 88, 94] },
  { title: 'Skip 率', value: '100', unit: '%', delta: '稳定', pts: [80, 88, 92, 95, 100, 100] },
  { title: '组件总量', value: '85+', unit: '项', delta: '零 M3', pts: [30, 42, 50, 56, 62, 85] },
  { title: '模块数', value: '5', unit: '个', delta: 'v0.5', pts: [20, 40, 60, 80, 90] },
]

const TABLE_ROWS = [
  { mod: 'orange-ui', count: 42, note: '基础/扩展/浮层' },
  { mod: 'orange-navigation', count: 14, note: '三形态/双风格' },
  { mod: 'orange-core', count: 14, note: '主题/动效/悬停' },
]

const ITEMS = [
  { avatar: '核', title: 'orange-core', sub: 'G2 圆角 · 1500/0.50 弹簧 · 动态取色', badge: 2 },
  { avatar: '玻', title: 'orange-glass', sub: 'AGSL 折射 · 跟手高光 · 三档降采样', badge: 0 },
  { avatar: '导', title: 'orange-navigation', sub: 'Duo 胶囊 / OS7 原版 / 平板侧栏', badge: 4 },
]

function MiniSparkline({ points, color }: { points: number[]; color: string }) {
  const min = Math.min(...points)
  const max = Math.max(...points)
  const span = Math.max(1, max - min)
  const d = points
    .map((p, i) => {
      const x = (i / Math.max(1, points.length - 1)) * 100
      const y = 26 - ((p - min) / span) * 20
      return `${i === 0 ? 'M' : 'L'}${x.toFixed(1)},${y.toFixed(1)}`
    })
    .join(' ')
  return (
    <svg viewBox="0 0 100 30" className="mt-1.5 h-6 w-full overflow-visible">
      <path d={d} fill="none" stroke={color} strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

export function SimulatorDataTab(props: {
  formFactor: FormFactor
  accent: string
  onAccent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
  onToast: (msg: string) => void
}) {
  const { formFactor, accent, onAccent, cardBg, secondaryBg, textPrimary, textSecondary, divider, onToast } = props
  const [subTab, setSubTab] = useState<'overview' | 'calendar' | 'pro'>('overview')
  const [crumbDepth, setCrumbDepth] = useState(3)
  const [skeletonMode, setSkeletonMode] = useState(false)
  const [rangeStart, setRangeStart] = useState(14)
  const [rangeEnd, setRangeEnd] = useState(18)
  const [sortAsc, setSortAsc] = useState(false)
  const [activeLetter, setActiveLetter] = useState('O')

  const visibleStats = formFactor === 'tablet' ? STATS.slice(0, 3) : formFactor === 'fold' ? STATS : STATS.slice(0, 2)
  const gridClass =
    formFactor === 'tablet' ? 'grid grid-cols-3 gap-2.5' : formFactor === 'fold' ? 'grid grid-cols-2 gap-2.5' : 'space-y-2.5'
  const sortedRows = [...TABLE_ROWS].sort((a, b) => (sortAsc ? a.count - b.count : b.count - a.count))

  return (
    <div className="space-y-3">
      <div className="grid grid-cols-3 gap-1 rounded-full p-1" style={{ backgroundColor: secondaryBg }}>
        {([
          { id: 'overview', label: '看板与流水' },
          { id: 'calendar', label: '日历与表格' },
          { id: 'pro', label: '图表与目录' },
        ] as const).map((item) => {
          const active = subTab === item.id
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setSubTab(item.id)}
              className="rounded-full py-1.5 text-xs font-medium transition-[background-color,color] duration-150"
              style={{
                backgroundColor: active ? cardBg : 'transparent',
                color: active ? accent : textSecondary,
              }}
            >
              {item.label}
            </button>
          )
        })}
      </div>

      {subTab === 'pro' ? (
        <SimulatorProViz
          accent={accent}
          cardBg={cardBg}
          secondaryBg={secondaryBg}
          textPrimary={textPrimary}
          textSecondary={textSecondary}
        />
      ) : subTab === 'overview' ? (
        <>
          <div className="flex items-center justify-between rounded-[14px] px-3 py-2" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
            <div className="flex items-center gap-1 text-xs">
              {['Orange', '扩展套件', '指标面板'].slice(0, crumbDepth).map((c, idx, arr) => (
                <button
                  key={c}
                  type="button"
                  onClick={() => setCrumbDepth(idx + 1)}
                  className="font-medium"
                  style={{ color: idx === arr.length - 1 ? textPrimary : accent }}
                >
                  {idx > 0 ? ' › ' : ''}
                  {c}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={() => setSkeletonMode((v) => !v)}
              className="rounded-full px-2 py-0.5 text-[11px]"
              style={{ backgroundColor: secondaryBg, color: textSecondary }}
            >
              {skeletonMode ? '恢复' : '骨架屏'}
            </button>
          </div>

          <div className={gridClass}>
            {visibleStats.map((item) => (
              <div
                key={item.title}
                className="rounded-[18px] p-3"
                style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
              >
                {skeletonMode ? (
                  <div className="space-y-2 animate-pulse">
                    <div className="h-3 w-1/2 rounded" style={{ backgroundColor: secondaryBg }} />
                    <div className="h-6 w-2/3 rounded" style={{ backgroundColor: secondaryBg }} />
                    <div className="h-5 w-full rounded" style={{ backgroundColor: secondaryBg }} />
                  </div>
                ) : (
                  <>
                    <div className="flex items-center justify-between text-[11px]" style={{ color: textSecondary }}>
                      <span>{item.title}</span>
                      <span className="font-medium" style={{ color: accent }}>
                        {item.delta}
                      </span>
                    </div>
                    <div className="mt-1 flex items-baseline gap-1">
                      <span className="text-xl font-semibold tracking-tight" style={{ color: textPrimary }}>
                        {item.value}
                      </span>
                      <span className="text-xs" style={{ color: textSecondary }}>
                        {item.unit}
                      </span>
                    </div>
                    <MiniSparkline points={item.pts} color={accent} />
                  </>
                )}
              </div>
            ))}
          </div>

          {/* Timeline + List */}
          <div className="rounded-[18px] p-3 space-y-2" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
            {[
              { t: '动态取色校验通过', time: '06:10', done: true },
              { t: 'AGSL 着色器预热', time: '进行中', done: false },
            ].map((node, idx) => (
              <div key={node.t} className="flex items-center justify-between text-xs">
                <div className="flex items-center gap-2">
                  <span
                    className="h-2.5 w-2.5 rounded-full"
                    style={{ backgroundColor: idx === 0 && node.done ? '#10A86B' : accent }}
                  />
                  <span style={{ color: textPrimary }}>{node.t}</span>
                </div>
                <span style={{ color: textSecondary }}>{node.time}</span>
              </div>
            ))}
          </div>

          <div className="rounded-[18px] overflow-hidden" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
            {ITEMS.map((row, idx) => (
              <button
                key={row.title}
                type="button"
                onClick={() => onToast(`已选中 ${row.title}`)}
                className="flex w-full items-center gap-2.5 px-3 py-2.5 text-left transition-[background-color] duration-150"
                style={{ borderTop: idx > 0 ? `1px solid ${divider}` : 'none' }}
              >
                <div
                  className="flex h-8 w-8 shrink-0 items-center justify-center rounded-[10px] text-xs font-semibold"
                  style={{ backgroundColor: `${accent}20`, color: accent }}
                >
                  {row.avatar}
                </div>
                <div className="min-w-0 flex-1">
                  <div className="truncate text-[13px] font-medium" style={{ color: textPrimary }}>
                    {row.title}
                  </div>
                  <div className="truncate text-[11px]" style={{ color: textSecondary }}>
                    {row.sub}
                  </div>
                </div>
                {row.badge > 0 && (
                  <span className="rounded-full bg-[#F41222] px-1.5 py-0.5 text-[10px] font-semibold text-white">
                    {row.badge}
                  </span>
                )}
                <ChevronRight className="h-3.5 w-3.5 shrink-0" style={{ color: textSecondary }} />
              </button>
            ))}
          </div>
        </>
      ) : (
        <div className="space-y-2.5">
          {/* Interactive Calendar 2026-12 */}
          <div className="rounded-[18px] p-3" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
            <div className="mb-2 flex items-center justify-between text-xs font-semibold" style={{ color: textPrimary }}>
              <span>2026 年 12 月</span>
              <span style={{ color: accent }}>
                12/{rangeStart}–{rangeEnd}
              </span>
            </div>
            <div className="grid grid-cols-7 gap-1 text-center text-[10px]" style={{ color: textSecondary }}>
              {['日', '一', '二', '三', '四', '五', '六'].map((d) => (
                <div key={d}>{d}</div>
              ))}
              {Array.from({ length: 21 }, (_, idx) => {
                const day = idx + 7
                const active = day === rangeStart || day === rangeEnd
                const inRange = day > rangeStart && day < rangeEnd
                return (
                  <button
                    key={day}
                    type="button"
                    onClick={() => {
                      if (day < rangeStart || rangeStart !== rangeEnd) {
                        setRangeStart(day)
                        setRangeEnd(day)
                      } else {
                        setRangeEnd(day)
                      }
                    }}
                    className="rounded-[8px] py-1 font-medium"
                    style={{
                      backgroundColor: active ? accent : inRange ? `${accent}20` : 'transparent',
                      color: active ? onAccent : inRange ? accent : textPrimary,
                    }}
                  >
                    {day}
                  </button>
                )
              })}
            </div>
          </div>

          {/* Sortable DataTable + IndexBar */}
          <div className="flex gap-2">
            <div
              className="flex-1 overflow-hidden rounded-[18px]"
              style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
            >
              <button
                type="button"
                onClick={() => setSortAsc((v) => !v)}
                className="flex w-full items-center justify-between px-3 py-2 text-[11px] font-semibold"
                style={{ backgroundColor: secondaryBg, color: textSecondary }}
              >
                <span>模块</span>
                <span style={{ color: accent }}>组件数 {sortAsc ? '↑' : '↓'}</span>
              </button>
              {sortedRows.map((r, i) => (
                <div
                  key={r.mod}
                  className="flex items-center justify-between px-3 py-2 text-xs"
                  style={{ borderTop: i > 0 ? `1px solid ${divider}` : 'none' }}
                >
                  <span className="font-mono" style={{ color: textPrimary }}>
                    {r.mod}
                  </span>
                  <span style={{ color: textSecondary }}>{r.count} 项</span>
                </div>
              ))}
            </div>

            <div
              className="flex flex-col items-center justify-center gap-0.5 rounded-[14px] px-1.5 py-2"
              style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
            >
              {['A', 'C', 'G', 'O', 'T'].map((letter) => (
                <button
                  key={letter}
                  type="button"
                  onClick={() => {
                    setActiveLetter(letter)
                    onToast(`字母定位：${letter}`)
                  }}
                  className="flex h-4.5 w-4.5 items-center justify-center rounded-full text-[10px] font-semibold"
                  style={{
                    backgroundColor: activeLetter === letter ? accent : 'transparent',
                    color: activeLetter === letter ? onAccent : textSecondary,
                  }}
                >
                  {letter}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
