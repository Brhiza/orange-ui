import { useState } from 'react'

interface SimulatorProVizProps {
  accent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
}

const WEEKLY_BARS = [
  { label: '一', val: 46 },
  { label: '二', val: 68 },
  { label: '三', val: 52 },
  { label: '四', val: 84 },
  { label: '五', val: 96 },
  { label: '六', val: 74 },
  { label: '日', val: 62 },
]

const HEATMAP_VALUES = [1, 2, 0, 3, 4, 2, 1, 2, 4, 3, 4, 4, 1, 2, 0, 3, 4, 4, 3, 2, 4]

const TREE_ITEMS = [
  {
    id: 'charts',
    label: 'OrangeCharts.kt',
    badge: '3',
    children: [
      { id: 'bar', label: 'OrangeBarChart' },
      { id: 'donut', label: 'OrangeDonutChart' },
      { id: 'gauge', label: 'OrangeGauge' },
    ],
  },
  {
    id: 'media',
    label: 'OrangeMediaComponents.kt',
    badge: '3',
    children: [
      { id: 'audio', label: 'OrangeAudioPlayerBar' },
      { id: 'grid', label: 'OrangeMediaGrid' },
    ],
  },
]

export function SimulatorProViz({
  accent,
  cardBg,
  secondaryBg,
  textPrimary,
  textSecondary,
}: SimulatorProVizProps) {
  const [selectedBar, setSelectedBar] = useState(4)
  const [expandedNodes, setExpandedNodes] = useState<string[]>(['charts'])
  const [selectedNode, setSelectedNode] = useState('bar')
  const [page, setPage] = useState(3)

  const toggleNode = (id: string) => {
    setExpandedNodes((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]))
  }

  return (
    <div className="space-y-3 text-xs">
      {/* BarChart */}
      <div className="rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="mb-2 flex items-center justify-between">
          <span className="font-medium" style={{ color: textPrimary }}>
            胶囊柱状图（OrangeBarChart）
          </span>
          <span className="text-[11px]" style={{ color: accent }}>
            周{WEEKLY_BARS[selectedBar].label} · {WEEKLY_BARS[selectedBar].val}
          </span>
        </div>
        <div className="grid grid-cols-7 gap-1.5">
          {WEEKLY_BARS.map((bar, idx) => {
            const active = selectedBar === idx
            return (
              <button
                key={bar.label}
                type="button"
                onClick={() => setSelectedBar(idx)}
                className="flex flex-col items-center gap-1"
              >
                <span className="text-[10px]" style={{ color: active ? accent : textSecondary }}>
                  {bar.val}
                </span>
                <div
                  className="flex h-20 w-full items-end overflow-hidden rounded-lg p-0.5"
                  style={{ backgroundColor: secondaryBg }}
                >
                  <div
                    className="w-full rounded-md transition-[height] duration-200"
                    style={{
                      height: `${bar.val}%`,
                      backgroundColor: accent,
                      opacity: active ? 1 : 0.36,
                    }}
                  />
                </div>
                <span className="text-[10px]" style={{ color: active ? textPrimary : textSecondary }}>
                  {bar.label}
                </span>
              </button>
            )
          })}
        </div>
      </div>

      {/* Donut & Comparison */}
      <div className="rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="flex items-center gap-4">
          <div className="relative flex h-20 w-20 shrink-0 items-center justify-center">
            <svg viewBox="0 0 80 80" className="h-full w-full -rotate-90">
              <circle cx="40" cy="40" r="30" fill="none" stroke={secondaryBg} strokeWidth="9" />
              <circle
                cx="40"
                cy="40"
                r="30"
                fill="none"
                stroke={accent}
                strokeWidth="9"
                strokeLinecap="round"
                strokeDasharray="106 188"
              />
              <circle
                cx="40"
                cy="40"
                r="30"
                fill="none"
                stroke="#10A86B"
                strokeWidth="9"
                strokeLinecap="round"
                strokeDasharray="52 188"
                strokeDashoffset="-114"
              />
            </svg>
            <div className="absolute text-center">
              <div className="text-sm font-bold leading-none" style={{ color: textPrimary }}>
                85+
              </div>
              <div className="mt-0.5 text-[9px]" style={{ color: textSecondary }}>
                控件总数
              </div>
            </div>
          </div>

          <div className="flex-1 space-y-2">
            <div className="text-[11px] font-medium" style={{ color: textPrimary }}>
              模块占比条（ComparisonBar）
            </div>
            <div className="flex h-2.5 overflow-hidden rounded-full" style={{ backgroundColor: secondaryBg }}>
              <div className="w-[52%]" style={{ backgroundColor: accent }} />
              <div className="w-[24%] bg-[#10A86B]" />
              <div className="w-[24%] bg-[#E68A00]" />
            </div>
            <div className="flex justify-between text-[10px]" style={{ color: textSecondary }}>
              <span>UI 52%</span>
              <span>图表 24%</span>
              <span>导航 24%</span>
            </div>
          </div>
        </div>
      </div>

      {/* HeatmapGrid */}
      <div className="rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="mb-2 flex items-center justify-between text-[11px]">
          <span className="font-medium" style={{ color: textPrimary }}>
            活跃热力图（OrangeHeatmapGrid）
          </span>
          <span style={{ color: textSecondary }}>近 3 周</span>
        </div>
        <div className="grid grid-cols-7 gap-1.5">
          {HEATMAP_VALUES.map((lvl, idx) => (
            <div
              key={idx}
              className="aspect-square rounded-md"
              style={{
                backgroundColor: lvl === 0 ? secondaryBg : accent,
                opacity: lvl === 0 ? 1 : lvl * 0.23,
              }}
            />
          ))}
        </div>
      </div>

      {/* TreeView & Pagination */}
      <div className="space-y-2 rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="font-medium" style={{ color: textPrimary }}>
          树形目录与分页（TreeView · Pagination）
        </div>
        <div className="space-y-1">
          {TREE_ITEMS.map((group) => {
            const expanded = expandedNodes.includes(group.id)
            return (
              <div key={group.id}>
                <button
                  type="button"
                  onClick={() => toggleNode(group.id)}
                  className="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-left"
                  style={{ backgroundColor: secondaryBg }}
                >
                  <span className="font-medium" style={{ color: textPrimary }}>
                    {expanded ? '▾ ' : '▸ '}
                    {group.label}
                  </span>
                  <span className="text-[10px]" style={{ color: textSecondary }}>
                    {group.badge}
                  </span>
                </button>
                {expanded && (
                  <div className="mt-1 space-y-1 pl-4">
                    {group.children.map((child) => {
                      const sel = selectedNode === child.id
                      return (
                        <button
                          key={child.id}
                          type="button"
                          onClick={() => setSelectedNode(child.id)}
                          className="block w-full rounded-lg px-2.5 py-1 text-left text-[11px]"
                          style={{
                            backgroundColor: sel ? `${accent}1F` : 'transparent',
                            color: sel ? accent : textPrimary,
                            fontWeight: sel ? 600 : 400,
                          }}
                        >
                          • {child.label}
                        </button>
                      )
                    })}
                  </div>
                )}
              </div>
            )
          })}
        </div>

        <div className="flex items-center justify-center gap-1.5 pt-1">
          {[1, 2, 3, 4, 5].map((n) => {
            const active = page === n
            return (
              <button
                key={n}
                type="button"
                onClick={() => setPage(n)}
                className="rounded-lg px-2.5 py-1 text-[11px] font-medium"
                style={{
                  backgroundColor: active ? accent : secondaryBg,
                  color: active ? '#FFFFFF' : textPrimary,
                }}
              >
                {n}
              </button>
            )
          })}
        </div>
      </div>
    </div>
  )
}
