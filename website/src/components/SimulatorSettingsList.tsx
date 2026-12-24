import { Check } from 'lucide-react'
import type { SeedPreset } from '../data/themeAndMedia'
import type { FormFactor } from './SimulatorTabs'

export function SimulatorSettingsTab(props: {
  formFactor: FormFactor
  simDark: boolean
  seed: SeedPreset
  accent: string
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
