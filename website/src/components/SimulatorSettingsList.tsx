import { useEffect, useRef, useState, type CSSProperties } from 'react'
import { Check, ChevronRight, GripVertical, Maximize2, Minimize2, RotateCcw } from 'lucide-react'
import { ORANGE_LAYOUT_SPECS, type SeedPreset } from '../data/themeAndMedia'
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
  const [hapticsEnabled, setHapticsEnabled] = useState(true)
  const [reduceMotion, setReduceMotion] = useState(false)
  const [langLabel, setLangLabel] = useState<'简体中文' | 'English'>('简体中文')
  const splitContainerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    if (!isSplitCapable) {
      setDetailFocused(false)
    }
  }, [isSplitCapable])

  const clampRatio = (r: number) => Math.min(MAX_SPLIT_RATIO, Math.max(MIN_SPLIT_RATIO, r))
  const masterPct = Math.round(splitRatio * 100)
  const detailPct = 100 - masterPct
  const rangePct = ((masterPct - 30) / (62 - 30)) * 100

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

  const readingWidthDp =
    formFactor === 'tablet'
      ? ORANGE_LAYOUT_SPECS.readingMaxWidthTabletDp
      : ORANGE_LAYOUT_SPECS.readingMaxWidthFoldDp
  const detailTitle = detailFocused
    ? '详情专注全屏'
    : formFactor === 'tablet'
      ? `双栏可调 · 左 ${ORANGE_LAYOUT_SPECS.twoPaneMaxMasterWidthDp}dp 封顶`
      : formFactor === 'fold'
        ? '主从双栏'
        : '直板单栏布局'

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

      <div className="rounded-[18px] px-3.5 py-1" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
        <button
          type="button"
          onClick={() => setLangLabel((cur) => (cur === '简体中文' ? 'English' : '简体中文'))}
          className="flex w-full items-center justify-between py-2.5 text-left"
        >
          <span className="text-[13px]" style={{ color: textPrimary }}>
            界面语言
          </span>
          <span className="inline-flex items-center gap-1 text-xs" style={{ color: textSecondary }}>
            {langLabel}
            <ChevronRight className="h-3.5 w-3.5" />
          </span>
        </button>
        <SettingToggleRow
          title="触感反馈"
          checked={hapticsEnabled}
          accent={accent}
          textPrimary={textPrimary}
          divider={divider}
          onToggle={() => setHapticsEnabled((v) => !v)}
        />
        <SettingToggleRow
          title="减弱动态效果"
          checked={reduceMotion}
          accent={accent}
          textPrimary={textPrimary}
          divider={divider}
          onToggle={() => setReduceMotion((v) => !v)}
        />
        <div
          className="flex items-center justify-between py-2.5"
          style={{ borderTop: `1px solid ${divider}` }}
        >
          <span className="text-[13px]" style={{ color: textPrimary }}>
            渲染管线
          </span>
          <span className="font-mono text-[11px]" style={{ color: textSecondary }}>
            AGSL · 120Hz
          </span>
        </div>
      </div>
    </div>
  )

  const effectiveMasterPct = detailFocused ? 0 : masterPct

  const detailContent = (
    <div
      className="flex min-w-0 flex-col justify-between rounded-[18px] p-3.5"
      style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
    >
      <div>
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
            {detailTitle}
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
            导航：{formFactor === 'tablet' ? `左侧 ${ORANGE_LAYOUT_SPECS.permanentSidebarWidthDp}dp 常驻宽侧栏` : formFactor === 'fold' ? `右侧 ${ORANGE_LAYOUT_SPECS.duoRailWidthDp}dp Duo 竖向胶囊` : `底部 ${ORANGE_LAYOUT_SPECS.floatingBarHeightDp}dp 悬浮胶囊`}
          </div>
          <div>
            策略：{isSplitCapable ? (detailFocused ? '详情专注全屏（Alt+\\ 切换）' : 'OrangeTwoPaneLayout · 可拖拽调宽') : `OrangeCenteredContent · 表单 ${ORANGE_LAYOUT_SPECS.formMaxWidthDp}dp`}
          </div>
          <div>交互：{formFactor === 'tablet' ? '悬停高亮 · 焦点边框 · Esc 退栈' : '刚度 1500 · 阻尼 0.50'}</div>
        </div>

        {isSplitCapable && (
          <div className="mt-3 pt-2.5" style={{ borderTop: `1px solid ${divider}` }}>
            <div className="mb-1.5 flex items-center justify-between text-[11px]" style={{ color: textSecondary }}>
              <span>主从宽度示意</span>
              {detailFocused && (
                <span className="font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
                  0% / 100%
                </span>
              )}
            </div>
            <div className="flex h-2 w-full overflow-hidden rounded-full" style={{ backgroundColor: secondaryBg }}>
              <div
                className="h-full transition-[width] duration-150"
                style={{ width: `${effectiveMasterPct}%`, backgroundColor: accent }}
              />
            </div>
            <div className="mt-1.5 flex items-center justify-between text-[10.5px]" style={{ color: textSecondary }}>
              <span className="inline-flex items-center gap-1">
                <span className="inline-block h-2 w-2 rounded-full" style={{ backgroundColor: accent }} />
                主栏 Master
              </span>
              <span className="inline-flex items-center gap-1">
                <span className="inline-block h-2 w-2 rounded-full" style={{ backgroundColor: secondaryBg }} />
                详情 Detail
              </span>
            </div>
          </div>
        )}
      </div>

      {isSplitCapable && (
        <div className="mt-3 space-y-2 pt-3" style={{ borderTop: `1px solid ${divider}` }}>
          <div className="text-[11px] font-medium" style={{ color: textSecondary }}>
            内容宽度与快捷键策略
          </div>
          <div className="grid grid-cols-2 gap-1.5 text-[11px]">
            {[
              { label: '表单容器', value: `${ORANGE_LAYOUT_SPECS.formMaxWidthDp} dp` },
              { label: '阅读容器', value: `${readingWidthDp} dp` },
              { label: '专注切换', value: 'Alt + \\' },
              { label: '重置分栏', value: '双击中线' },
            ].map((item) => (
              <div
                key={item.label}
                className="flex items-center justify-between rounded-[10px] px-2.5 py-1.5"
                style={{ backgroundColor: secondaryBg }}
              >
                <span style={{ color: textSecondary }}>{item.label}</span>
                <span className="font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
                  {item.value}
                </span>
              </div>
            ))}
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
          <span className="shrink-0 font-mono text-[11px] font-semibold tabular-nums" style={{ color: textPrimary }}>
            {masterPct}% / {detailPct}%
          </span>
          <input
            type="range"
            min={30}
            max={62}
            value={masterPct}
            aria-label="调整分栏比例"
            onChange={(e) => setSplitRatio(clampRatio(Number(e.target.value) / 100))}
            className="orange-range min-w-20 flex-1"
            style={{ '--range-accent': accent, '--range-pct': `${rangePct}%` } as CSSProperties}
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
          style={{ gridTemplateColumns: `minmax(0, ${splitRatio}fr) 18px minmax(0, ${1 - splitRatio}fr)` }}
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
            className="group relative flex h-full w-full cursor-col-resize touch-none items-center justify-center"
          >
            <span
              aria-hidden="true"
              className="absolute inset-y-1.5 left-1/2 w-px -translate-x-1/2 transition-[background-color] duration-150"
              style={{ backgroundColor: dragging ? accent : divider }}
            />
            <span
              className="relative z-10 flex h-10 w-3.5 items-center justify-center rounded-full border transition-[border-color,background-color] duration-150"
              style={{
                backgroundColor: dragging ? `${accent}24` : cardBg,
                borderColor: dragging ? accent : divider,
              }}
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
