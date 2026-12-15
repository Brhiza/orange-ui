import type { CSSProperties } from 'react'
import { Layers, List, Plus, Settings, Sliders, Sparkles } from 'lucide-react'
import type { DeviceTabId } from './SimulatorTabs'

export type NavStyleMode = 'duo' | 'classic'

export const SIM_NAV_ITEMS: { id: DeviceTabId; label: string; icon: typeof Layers }[] = [
  { id: 'glass', label: '玻璃', icon: Layers },
  { id: 'controls', label: '控件', icon: Sliders },
  { id: 'list', label: '列表', icon: List },
  { id: 'settings', label: '设置', icon: Settings },
]

interface NavProps {
  tab: DeviceTabId
  onTabChange: (t: DeviceTabId) => void
  simDark: boolean
  accent: string
  onAccent: string
  glassPillStyle: CSSProperties
  navMinimized: boolean
  onExpandNav: () => void
  onQuickAction: () => void
}

export function PhoneNavBar({
  navStyle,
  ...props
}: NavProps & { navStyle: NavStyleMode }) {
  const { tab, onTabChange, simDark, accent, onAccent, glassPillStyle, navMinimized, onExpandNav, onQuickAction } =
    props
  const activeTabItem = SIM_NAV_ITEMS.find((i) => i.id === tab) ?? SIM_NAV_ITEMS[0]

  if (navStyle === 'classic') {
    return (
      <nav
        aria-label="OS7 原版贴底导航"
        className="relative z-20 grid shrink-0 grid-cols-4 px-2 py-1.5"
        style={{
          backgroundColor: simDark ? '#141416' : '#FFFFFF',
          borderTop: `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}`,
        }}
      >
        {SIM_NAV_ITEMS.map((item) => {
          const Icon = item.icon
          const active = tab === item.id
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onTabChange(item.id)}
              className="flex flex-col items-center justify-center rounded-[12px] py-1.5 transition-[color] duration-150"
              style={{
                color: active ? accent : simDark ? '#8E93A2' : '#656976',
              }}
            >
              <Icon className="h-4.5 w-4.5" />
              <span className="mt-0.5 text-[10px] font-medium">{item.label}</span>
            </button>
          )
        })}
      </nav>
    )
  }

  return (
    <div className="pointer-events-none absolute inset-x-4 bottom-4 z-20 flex items-center justify-between gap-2.5">
      {navMinimized ? (
        <button
          type="button"
          aria-label="展开底部导航"
          onClick={onExpandNav}
          style={glassPillStyle}
          className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-200 active:scale-95"
        >
          <activeTabItem.icon className="h-4.5 w-4.5" style={{ color: accent }} />
        </button>
      ) : (
        <nav
          aria-label="Duo 悬浮底栏"
          style={glassPillStyle}
          className="pointer-events-auto grid flex-1 grid-cols-4 items-center rounded-full p-1"
        >
          {SIM_NAV_ITEMS.map((item) => {
            const Icon = item.icon
            const active = tab === item.id
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onTabChange(item.id)}
                className="flex flex-col items-center justify-center rounded-full py-1.5 transition-[background-color,color] duration-150"
                style={{
                  backgroundColor: active ? `${accent}18` : 'transparent',
                  color: active ? accent : simDark ? '#9BA0AF' : '#656976',
                }}
              >
                <Icon className="h-4 w-4" />
                <span className="mt-0.5 text-[10px] font-medium">{item.label}</span>
              </button>
            )
          })}
        </nav>
      )}

      <button
        type="button"
        aria-label="快捷操作热区"
        onClick={onQuickAction}
        style={{ backgroundColor: accent, color: onAccent, boxShadow: '0 8px 20px rgba(0,0,0,0.2)' }}
        className="pointer-events-auto flex h-12 w-12 shrink-0 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
      >
        {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
      </button>
    </div>
  )
}

export function FoldClassicLeftRail({
  tab,
  onTabChange,
  simDark,
  accent,
  onAccent,
  onQuickAction,
}: Omit<NavProps, 'glassPillStyle' | 'navMinimized' | 'onExpandNav'>) {
  return (
    <aside
      aria-label="OS7 原版折叠屏窄侧栏"
      className="flex h-full w-17 shrink-0 flex-col items-center justify-between px-1.5 py-4"
      style={{
        backgroundColor: simDark ? '#141416' : '#FFFFFF',
        borderRight: `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}`,
      }}
    >
      <div />
      <nav className="w-full space-y-2">
        {SIM_NAV_ITEMS.map((item) => {
          const Icon = item.icon
          const active = tab === item.id
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => onTabChange(item.id)}
              className="flex w-full flex-col items-center justify-center rounded-[14px] py-2 transition-[background-color,color] duration-150"
              style={{
                backgroundColor: active ? `${accent}1A` : 'transparent',
                color: active ? accent : simDark ? '#8E93A2' : '#656976',
              }}
            >
              <Icon className="h-4.5 w-4.5" />
              <span className="mt-1 text-[10px] font-medium">{item.label}</span>
            </button>
          )
        })}
      </nav>
      <button
        type="button"
        aria-label="侧栏快捷操作"
        onClick={onQuickAction}
        style={{ backgroundColor: accent, color: onAccent }}
        className="flex h-10 w-10 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
      >
        {tab === 'controls' ? <Plus className="h-4.5 w-4.5" /> : <Sparkles className="h-4 w-4" />}
      </button>
    </aside>
  )
}

export function FoldDuoRightRail({
  tab,
  onTabChange,
  simDark,
  accent,
  onAccent,
  glassPillStyle,
  navMinimized,
  onExpandNav,
  onQuickAction,
}: NavProps) {
  const activeTabItem = SIM_NAV_ITEMS.find((i) => i.id === tab) ?? SIM_NAV_ITEMS[0]
  return (
    <div className="pointer-events-none absolute right-3.5 bottom-4 z-20 flex flex-col items-center gap-2.5">
      {navMinimized ? (
        <button
          type="button"
          aria-label="展开 Duo 侧栏"
          onClick={onExpandNav}
          style={glassPillStyle}
          className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-200 active:scale-95"
        >
          <activeTabItem.icon className="h-4.5 w-4.5" style={{ color: accent }} />
        </button>
      ) : (
        <nav
          aria-label="Duo 竖向侧栏"
          style={glassPillStyle}
          className="pointer-events-auto flex w-14 flex-col gap-1 rounded-[28px] p-1.5"
        >
          {SIM_NAV_ITEMS.map((item) => {
            const Icon = item.icon
            const active = tab === item.id
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => onTabChange(item.id)}
                className="flex flex-col items-center justify-center rounded-[20px] py-2 transition-[background-color,color] duration-150"
                style={{
                  backgroundColor: active ? `${accent}18` : 'transparent',
                  color: active ? accent : simDark ? '#9BA0AF' : '#656976',
                }}
              >
                <Icon className="h-4 w-4" />
                <span className="mt-0.5 text-[10px] font-medium">{item.label}</span>
              </button>
            )
          })}
        </nav>
      )}

      <button
        type="button"
        aria-label="Duo 右下角热区钮"
        onClick={onQuickAction}
        style={{ backgroundColor: accent, color: onAccent, boxShadow: '0 8px 20px rgba(0,0,0,0.24)' }}
        className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
      >
        {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
      </button>
    </div>
  )
}
