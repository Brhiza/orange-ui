import { Check, ChevronRight } from 'lucide-react'
import type { SeedPreset } from '../data/themeAndMedia'
import type { FormFactor } from './SimulatorTabs'

const STATS = [
  { title: '渲染帧率', value: '120', unit: 'Hz', delta: '+0.4%', progress: 94 },
  { title: '组件跳过率', value: '100', unit: '%', delta: 'Skippable', progress: 100 },
  { title: '模块数', value: '5', unit: '个', delta: '零 M3', progress: 88 },
  { title: '预置组件', value: '50+', unit: '项', delta: 'v0.5', progress: 92 },
]

const ITEMS = [
  { avatar: '核', title: 'orange-core', sub: 'G2 圆角 · 1500/0.50 弹簧 · 动态取色', badge: 2 },
  { avatar: '玻', title: 'orange-glass', sub: 'AGSL 折射 · 跟手高光 · 三档降采样', badge: 0 },
  { avatar: '导', title: 'orange-navigation', sub: '手机底栏 / 折叠屏 Duo 侧栏 / 双栏', badge: 4 },
]

interface ListSettingsShared {
  formFactor: FormFactor
  simDark: boolean
  seed: SeedPreset
  accent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
}

export function SimulatorListTab(props: ListSettingsShared & { onToast: (msg: string) => void }) {
  const { formFactor, accent, cardBg, secondaryBg, textPrimary, textSecondary, divider, onToast } = props
  const visibleStats = formFactor === 'tablet' ? STATS.slice(0, 3) : formFactor === 'fold' ? STATS : STATS.slice(0, 2)
  const gridClass =
    formFactor === 'tablet' ? 'grid grid-cols-3 gap-2.5' : formFactor === 'fold' ? 'grid grid-cols-2 gap-2.5' : 'space-y-2.5'
  return (
    <div className="space-y-3">
      <div className={gridClass}>
        {visibleStats.map((item) => (
          <div
            key={item.title}
            className="rounded-[18px] p-3"
            style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
          >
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
            <div className="mt-2 h-1.5 w-full overflow-hidden rounded-full" style={{ backgroundColor: secondaryBg }}>
              <div className="h-full rounded-full" style={{ width: `${item.progress}%`, backgroundColor: accent }} />
            </div>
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
    </div>
  )
}

export function SimulatorSettingsTab(
  props: ListSettingsShared & {
    touchLight: boolean
    autoMinimize: boolean
    onSimDarkChange: (v: boolean) => void
    onTouchLightChange: (v: boolean) => void
    onAutoMinimizeChange: (v: boolean) => void
    onSeedChange: (id: string) => void
  },
) {
  const {
    formFactor,
    simDark,
    seed,
    accent,
    cardBg,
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

  const containerClass =
    formFactor === 'tablet'
      ? 'grid grid-cols-1 gap-3 md:grid-cols-[240px_1fr]'
      : formFactor === 'fold'
        ? 'grid grid-cols-5 gap-3'
        : 'space-y-3'
  const leftClass = formFactor === 'fold' ? 'col-span-3 space-y-2.5' : 'space-y-2.5'
  const rightClass = formFactor === 'fold' ? 'col-span-2' : ''

  return (
    <div className={containerClass}>
      <div className={leftClass}>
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
          <div className="mt-2.5 flex items-center gap-2">
            {['tangerine', 'origin-blue', 'crimson', 'emerald', 'amber', 'titanium'].map((id) => {
              const colorMap: Record<string, string> = {
                tangerine: '#FF6A1A',
                'origin-blue': '#0A59F7',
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

      <div className={rightClass}>
        <div className="rounded-[18px] p-3.5" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
          <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
            {formFactor === 'tablet' ? '左栏 360dp 封顶 + 详情铺满' : formFactor === 'fold' ? '4:6 主从双栏' : '直板单栏布局'}
          </div>
          <div className="mt-1.5 space-y-1.5 text-xs" style={{ color: textSecondary }}>
            <div>
              断点：{formFactor === 'tablet' ? 'EXPANDED >= 900dp' : formFactor === 'fold' ? 'MEDIUM 600–899dp' : 'COMPACT < 600dp'}
            </div>
            <div>
              导航：{formFactor === 'tablet' ? '左侧 224dp 常驻宽侧栏' : formFactor === 'fold' ? '右侧 Duo 竖向胶囊' : '底部 54dp 悬浮胶囊'}
            </div>
            <div>交互：{formFactor === 'tablet' ? '悬停高亮 · 焦点边框 · Esc 退栈' : 'stiffness 1500 · 阻尼 0.50'}</div>
          </div>
        </div>
      </div>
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
      <span className="text-[13px]" style={{ color: textPrimary }}>
        {title}
      </span>
      <button
        type="button"
        role="switch"
        aria-checked={checked}
        aria-label={title}
        onClick={onToggle}
        className="relative h-6 w-11 rounded-full transition-[background-color] duration-200"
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
