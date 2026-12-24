import { useEffect, useRef, useState } from 'react'
import { Check, GripVertical, Maximize2, Minimize2, RotateCcw } from 'lucide-react'
import type { SeedPreset } from '../data/themeAndMedia'
import type { FormFactor } from './SimulatorTabs'

const MIN_SPLIT_RATIO = 0.3
const MAX_SPLIT_RATIO = 0.62

export function SimulatorSettingsTab(props: {
  formFactor: FormFactor
  simDark: boolean
  seed: SeedPreset
  accent: string
  onAccent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
  touchLight: boolean
  autoMinimize: boolean
  onSimDarkChange: (v: boolean) => void
  onTouchLightChange: (v: boolean) => void
  onAutoMinimizeChange: (v: boolean) => void
  onSeedChange: (id: string) => void
}) {
  const {
    formFactor,
    simDark,
    seed,
    accent,
    onAccent,
    cardBg,
    secondaryBg,
    textPrimary,
    textSecondary,
    divider,
    touchLight,
    autoMinimize,
    onSimDarkChange,
    onTouchLightChange,
    onAutoMinimizeChange,
    onSeedChange,
  } = props

  const isSplitCapable = formFactor === 'fold' || formFactor === 'tablet'
  const defaultRatio = formFactor === 'tablet' ? 0.36 : 0.42
  const [detailFocused, setDetailFocused] = useState(false)
  const [splitRatio, setSplitRatio] = useState<number>(defaultRatio)
  const [dragging, setDragging] = useState(false)
  const splitContainerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!isSplitCapable) {
      setDetailFocused(false)
    }
  }, [isSplitCapable])

  const clampRatio = (r: number) => Math.min(MAX_SPLIT_RATIO, Math.max(MIN_SPLIT_RATIO, r))
  const masterPct = Math.round(splitRatio * 100)
  const detailPct = 100 - masterPct

  const handleDividerPointerDown = (e: React.PointerEvent<HTMLButtonElement>) => {
    e.currentTarget.setPointerCapture(e.pointerId)
    setDragging(true)
  }

  const handleDividerPointerMove = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (!dragging || !splitContainerRef.current) return
    const rect = splitContainerRef.current.getBoundingClientRect()
    if (rect.width <= 0) return
    setSplitRatio(clampRatio((e.clientX - rect.left) / rect.width))
  }

  const handleDividerPointerUp = (e: React.PointerEvent<HTMLButtonElement>) => {
    if (e.currentTarget.hasPointerCapture(e.pointerId)) {
      e.currentTarget.releasePointerCapture(e.pointerId)
    }
    setDragging(false)
  }

  const masterContent = (
    <div className="min-w-0 space-y-2.5">
      <div className="rounded-[18px] px-3.5 py-1" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
        <SettingToggleRow
          title="纯黑 OLED 深色"
          checked={simDark}
          accent={accent}
          textPrimary={textPrimary}
          onToggle={() => onSimDarkChange(!simDark)}
        />
        <SettingToggleRow
          title="点触光感"
          checked={touchLight}
          accent={accent}
          textPrimary={textPrimary}
          divider={divider}
          onToggle={() => onTouchLightChange(!touchLight)}
        />
        <SettingToggleRow
          title="滚动自动收纳"
          checked={autoMinimize}
          accent={accent}
          textPrimary={textPrimary}
          divider={divider}
          onToggle={() => onAutoMinimizeChange(!autoMinimize)}
        />
      </div>

      <div className="rounded-[18px] p-3" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
        <div className="text-xs font-medium" style={{ color: textSecondary }}>
          品牌强调色（{seed.name}）
        </div>
        <div className="mt-2.5 flex flex-wrap items-center gap-2">
          {['tangerine', 'origin-blue', 'crimson', 'emerald', 'amber', 'titanium'].map((id) => {
            const colorMap: Record<string, string> = {
              tangerine: '#FF6A1A',
              'origin-blue': '#0066EE',
              crimson: '#E53955',
              emerald: '#10A86B',
              amber: '#E68A00',
              titanium: '#5E6878',
            }
            const active = seed.id === id
            return (
              <button
                key={id}
                type="button"
                aria-label={`选择主题色 ${id}`}
                onClick={() => onSeedChange(id)}
                className="flex h-6 w-6 items-center justify-center rounded-full"
                style={{
                  backgroundColor: colorMap[id],
                  boxShadow: active ? `0 0 0 2px ${cardBg}, 0 0 0 3.5px ${colorMap[id]}` : 'none',
                }}
              >
                {active && <Check className="h-3 w-3 text-white" />}
              </button>
            )
          })}
        </div>
      </div>
    </div>
  )

  const detailContent = (
    <div className="min-w-0 rounded-[18px] p-3.5" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
          {formFactor === 'tablet' ? '双栏可调 · 左 360dp 封顶' : formFactor === 'fold' ? `${masterPct}:${detailPct} 主从双栏` : '直板单栏布局'}
        </div>
        {isSplitCapable && (
          <button
            type="button"
            onClick={() => setDetailFocused((v) => !v)}
            aria-pressed={detailFocused}
            className="inline-flex shrink-0 items-center gap-1 rounded-full px-2.5 py-1 text-[11px] font-medium transition-[background-color,color] duration-150"
            style={{
              backgroundColor: detailFocused ? accent : secondaryBg,
              color: detailFocused ? onAccent : textPrimary,
            }}
          >
            {detailFocused ? <Minimize2 className="h-3 w-3" /> : <Maximize2 className="h-3 w-3" />}
            <span>{detailFocused ? '恢复双栏' : '专注全屏'}</span>
          </button>
        )}
      </div>

      <div className="mt-2.5 space-y-1.5 text-xs" style={{ color: textSecondary }}>
        <div>
          断点：{formFactor === 'tablet' ? 'EXPANDED >= 900dp' : formFactor === 'fold' ? 'MEDIUM 600–899dp' : 'COMPACT < 600dp'}
        </div>
        <div>
          导航：{formFactor === 'tablet' ? '左侧 224dp 常驻宽侧栏' : formFactor === 'fold' ? '右侧 Duo 竖向胶囊' : '底部 54dp 悬浮胶囊'}
        </div>
        <div>
          策略：{isSplitCapable ? (detailFocused ? '详情专注全屏（Alt+\\ 切换）' : 'OrangeTwoPaneLayout · resizable') : 'OrangeCenteredContent · Form 560dp'}
        </div>
        <div>交互：{formFactor === 'tablet' ? '悬停高亮 · 焦点边框 · Esc 退栈' : 'stiffness 1500 · 阻尼 0.50'}</div>
      </div>

      {isSplitCapable && (
        <div className="mt-3 grid grid-cols-2 gap-1.5 pt-2.5 font-mono text-[10px]" style={{ borderTop: `1px solid ${divider}` }}>
          <div className="rounded-[10px] px-2.5 py-1.5" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>Master</div>
            <div className="font-semibold" style={{ color: textPrimary }}>
              {detailFocused ? '0%' : `${masterPct}%`}
            </div>
          </div>
          <div className="rounded-[10px] px-2.5 py-1.5" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>Detail</div>
            <div className="font-semibold" style={{ color: textPrimary }}>
              {detailFocused ? '100%' : `${detailPct}%`}
            </div>
          </div>
        </div>
      )}
    </div>
  )

  if (!isSplitCapable) {
    return (
      <div className="space-y-3">
        {masterContent}
        {detailContent}
      </div>
    )
  }

  return (
    <div className="space-y-2.5">
      {!detailFocused && (
        <div
          className="flex flex-wrap items-center gap-2 rounded-[14px] px-3 py-1.5"
          style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
        >
          <span className="shrink-0 text-[11px] font-medium" style={{ color: textSecondary }}>
            分栏比例
          </span>
          <span className="shrink-0 font-mono text-[11px] font-semibold" style={{ color: textPrimary }}>
            {masterPct}% / {detailPct}%
          </span>
          <input
            type="range"
            min={30}
            max={62}
            value={masterPct}
            aria-label="调整分栏比例"
            onChange={(e) => setSplitRatio(clampRatio(Number(e.target.value) / 100))}
            className="min-w-20 flex-1 cursor-pointer"
            style={{ accentColor: accent }}
          />
          <button
            type="button"
            aria-label="重置分栏比例"
            onClick={() => setSplitRatio(defaultRatio)}
            className="inline-flex shrink-0 items-center gap-1 rounded-full px-2 py-0.5 text-[10px] font-medium"
            style={{ backgroundColor: secondaryBg, color: textSecondary }}
          >
            <RotateCcw className="h-2.5 w-2.5" />
            复位
          </button>
        </div>
      )}

      {detailFocused ? (
        detailContent
      ) : (
        <div
          ref={splitContainerRef}
          className="grid items-stretch"
          style={{ gridTemplateColumns: `minmax(0, ${splitRatio}fr) 16px minmax(0, ${1 - splitRatio}fr)` }}
        >
          {masterContent}
          <button
            type="button"
            aria-label="拖拽调整分栏宽度"
            title="拖拽调整分栏，双击复位"
            onPointerDown={handleDividerPointerDown}
            onPointerMove={handleDividerPointerMove}
            onPointerUp={handleDividerPointerUp}
            onPointerCancel={handleDividerPointerUp}
            onDoubleClick={() => setSplitRatio(defaultRatio)}
            className="group flex cursor-col-resize touch-none items-center justify-center rounded-full"
          >
            <span
              className="flex h-12 w-3 items-center justify-center rounded-full transition-[background-color] duration-150"
              style={{ backgroundColor: dragging ? `${accent}33` : secondaryBg }}
            >
              <GripVertical className="h-3 w-3" style={{ color: dragging ? accent : textSecondary }} />
            </span>
          </button>
          {detailContent}
        </div>
      )}
    </div>
  )
}

function SettingToggleRow(props: {
  title: string
  checked: boolean
  accent: string
  textPrimary: string
  divider?: string
  onToggle: () => void
}) {
  const { title, checked, accent, textPrimary, divider, onToggle } = props
  return (
    <div
      className="flex items-center justify-between py-2.5"
      style={{ borderTop: divider ? `1px solid ${divider}` : 'none' }}
    >
      <span className="truncate pr-2 text-[13px]" style={{ color: textPrimary }}>
        {title}
      </span>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={title}
        onClick={onToggle}
        className="relative h-6 w-11 shrink-0 rounded-full transition-[background-color] duration-200"
        style={{ backgroundColor: checked ? accent : 'rgba(125,130,145,0.28)' }}
      >
        <span
          className="absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-[transform] duration-200"
          style={{ left: '2px', transform: checked ? 'translateX(20px)' : 'translateX(0px)' }}
        />
      </button>
    </div>
  )
}
