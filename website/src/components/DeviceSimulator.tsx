import { useState, type CSSProperties } from 'react'
import { Layers, List, Plus, Settings, Sliders, Sparkles } from 'lucide-react'
import type { GlassTierSpec, SeedPreset } from '../data/themeAndMedia'
import { SimulatorOverlays } from './SimulatorOverlays'
import { SimulatorTabs, type DeviceTabId, type FormFactor } from './SimulatorTabs'

interface DeviceSimulatorProps {
  formFactor: FormFactor
  simDark: boolean
  onSimDarkChange: (v: boolean) => void
  seed: SeedPreset
  onSeedChange: (id: string) => void
  glassTier: GlassTierSpec
  onTierChange: (id: GlassTierSpec['id']) => void
  navMinimized: boolean
  onNavMinimizedChange: (v: boolean) => void
}

const NAV_ITEMS: { id: DeviceTabId; label: string; icon: typeof Layers }[] = [
  { id: 'glass', label: '玻璃', icon: Layers },
  { id: 'controls', label: '控件', icon: Sliders },
  { id: 'list', label: '列表', icon: List },
  { id: 'settings', label: '设置', icon: Settings },
]

export function DeviceSimulator(props: DeviceSimulatorProps) {
  const {
    formFactor,
    simDark,
    onSimDarkChange,
    seed,
    onSeedChange,
    glassTier,
    onTierChange,
    navMinimized,
    onNavMinimizedChange,
  } = props

  const [tab, setTab] = useState<DeviceTabId>('glass')
  const [cornerPx, setCornerPx] = useState(20)
  const [touchLight, setTouchLight] = useState(true)
  const [stepperVal, setStepperVal] = useState(4)
  const [sliderVal, setSliderVal] = useState(72)
  const [otpVal, setOtpVal] = useState('4829')
  const [selectedChip, setSelectedChip] = useState(1)
  const [composerText, setComposerText] = useState('')
  const [isGenerating, setIsGenerating] = useState(false)
  const [sheetOpen, setSheetOpen] = useState(false)
  const [toastMsg, setToastMsg] = useState<string | null>(null)

  const accent = simDark ? seed.darkHex : seed.hex
  const onAccent = simDark ? seed.onDarkAccent : seed.onAccent
  const activeTabItem = NAV_ITEMS.find((i) => i.id === tab) ?? NAV_ITEMS[0]
  const isPhone = formFactor === 'phone'
  const isFold = formFactor === 'fold'
  const isTablet = formFactor === 'tablet'

  const triggerToast = (msg: string) => {
    setToastMsg(msg)
    window.setTimeout(() => {
      setToastMsg((cur) => (cur === msg ? null : cur))
    }, 1800)
  }

  const backdropCss: CSSProperties =
    tab === 'glass'
      ? {
          backgroundColor: simDark ? '#05070C' : '#F3F4F8',
          backgroundImage: simDark
            ? `radial-gradient(circle at 84% 16%, ${seed.tintDark}, transparent 52%), radial-gradient(circle at 14% 72%, rgba(107, 141, 214, 0.16), transparent 50%)`
            : `radial-gradient(circle at 84% 16%, ${seed.tintLight}, transparent 52%), radial-gradient(circle at 14% 72%, rgba(107, 141, 214, 0.1), transparent 50%)`,
        }
      : {
          backgroundColor: simDark ? '#000000' : '#F2F2F5',
        }

  const glassPillStyle: CSSProperties = {
    backgroundColor: simDark ? `rgba(22, 23, 28, ${glassTier.darkAlpha})` : `rgba(255, 255, 255, ${glassTier.lightAlpha})`,
    backdropFilter: glassTier.blurPx > 0 ? `blur(${glassTier.blurPx}px) saturate(${glassTier.saturate})` : 'none',
    WebkitBackdropFilter: glassTier.blurPx > 0 ? `blur(${glassTier.blurPx}px) saturate(${glassTier.saturate})` : 'none',
    border: `1px solid ${simDark ? glassTier.rimDark : glassTier.rimLight}`,
    boxShadow: simDark
      ? '0 10px 28px rgba(0,0,0,0.68), inset 0 1px 0 rgba(255,255,255,0.12)'
      : '0 8px 24px rgba(15,23,42,0.12), inset 0 1px 0 rgba(255,255,255,0.75)',
  }

  const frameWidth = isTablet ? 'min(100%, 920px)' : isFold ? 'min(100%, 680px)' : 'min(100%, 384px)'
  const frameHeight = isTablet ? '530px' : isFold ? '540px' : '610px'
  const resolutionLabel = isTablet ? '2560×1600 · 平板横屏' : isFold ? '2208×2480 · 折叠展开' : '1080×2400 · 直板屏'

  return (
    <div
      className="relative mx-auto overflow-hidden rounded-[34px] transition-[max-width,height,background-color] duration-300"
      style={{
        width: '100%',
        maxWidth: frameWidth,
        height: frameHeight,
        border: simDark ? '6px solid #1E1F24' : '6px solid #E2E4EC',
        boxShadow: 'var(--orange-shadow-float)',
        ...backdropCss,
      }}
    >
      <div className="flex h-full w-full">
        {/* Tablet Permanent Left Sidebar (>= 900dp) */}
        {isTablet && (
          <aside
            aria-label="模拟平板常驻侧栏"
            className="hidden h-full w-44 shrink-0 flex-col justify-between p-3.5 md:flex"
            style={{
              backgroundColor: simDark ? '#141416' : '#FFFFFF',
              borderRight: `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}`,
            }}
          >
            <div>
              <div className="px-2 py-1">
                <div className="text-sm font-semibold" style={{ color: simDark ? '#F3F4F8' : '#15161A' }}>
                  🍊 Orange UI
                </div>
                <div className="text-[11px]" style={{ color: simDark ? '#8E93A2' : '#656976' }}>
                  OriginOS 7 · v0.5
                </div>
              </div>

              <nav className="mt-4 space-y-1">
                {NAV_ITEMS.map((item) => {
                  const Icon = item.icon
                  const active = tab === item.id
                  return (
                    <button
                      key={item.id}
                      type="button"
                      onClick={() => setTab(item.id)}
                      className="flex w-full items-center gap-2.5 rounded-[12px] px-3 py-2.5 text-left text-xs font-medium transition-[background-color,color] duration-150"
                      style={{
                        backgroundColor: active ? `${accent}1A` : 'transparent',
                        color: active ? accent : simDark ? '#D2D5E0' : '#252730',
                      }}
                    >
                      <Icon className="h-4 w-4 shrink-0" />
                      <span>{item.label}</span>
                    </button>
                  )
                })}
              </nav>
            </div>

            <button
              type="button"
              onClick={() => (tab === 'controls' ? setSheetOpen(true) : onSimDarkChange(!simDark))}
              style={{ backgroundColor: accent, color: onAccent }}
              className="flex items-center justify-center gap-1.5 rounded-full py-2 text-xs font-semibold transition-[opacity] duration-150 hover:opacity-90"
            >
              {tab === 'controls' ? <Plus className="h-3.5 w-3.5" /> : <Sparkles className="h-3.5 w-3.5" />}
              {tab === 'controls' ? '操作表' : simDark ? '切换浅色' : '纯黑 OLED'}
            </button>
          </aside>
        )}

        {/* Right Main Viewport */}
        <div className="relative flex min-w-0 flex-1 flex-col">
          <div
            className="relative z-10 flex items-center justify-between px-5 py-3.5"
            style={{
              borderBottom: `1px solid ${simDark ? 'rgba(255,255,255,0.06)' : 'rgba(15,20,35,0.06)'}`,
              backgroundColor: simDark ? 'rgba(10,10,12,0.58)' : 'rgba(242,242,245,0.68)',
              backdropFilter: 'blur(14px)',
            }}
          >
            <span className="text-[15px] font-semibold" style={{ color: simDark ? '#F3F4F8' : '#15161A' }}>
              {activeTabItem.label}
            </span>
            <span className="font-mono text-[11px]" style={{ color: simDark ? '#8E93A2' : '#656976' }}>
              {resolutionLabel}
            </span>
          </div>

          <div
            className="flex-1 overflow-y-auto px-4 pt-3.5"
            style={{
              paddingRight: isFold ? '92px' : '16px',
              paddingBottom: isTablet ? '24px' : '96px',
            }}
            onScroll={(e) => {
              if (isTablet) return
              const top = e.currentTarget.scrollTop
              if (top > 48 && !navMinimized) onNavMinimizedChange(true)
              if (top < 12 && navMinimized) onNavMinimizedChange(false)
            }}
          >
            <SimulatorTabs
              tab={tab}
              formFactor={formFactor}
              simDark={simDark}
              seed={seed}
              glassTier={glassTier}
              cornerPx={cornerPx}
              onCornerChange={setCornerPx}
              onTierChange={onTierChange}
              onSimDarkChange={onSimDarkChange}
              onSeedChange={onSeedChange}
              touchLight={touchLight}
              onTouchLightChange={setTouchLight}
              autoMinimize={navMinimized}
              onAutoMinimizeChange={onNavMinimizedChange}
              stepperVal={stepperVal}
              onStepperChange={setStepperVal}
              sliderVal={sliderVal}
              onSliderChange={setSliderVal}
              otpVal={otpVal}
              onOtpChange={setOtpVal}
              selectedChip={selectedChip}
              onChipChange={setSelectedChip}
              composerText={composerText}
              onComposerTextChange={setComposerText}
              isGenerating={isGenerating}
              onToggleGenerate={() => setIsGenerating((v) => !v)}
              onOpenSheet={() => setSheetOpen(true)}
              onToast={triggerToast}
            />
          </div>
        </div>
      </div>

      {/* Phone Floating Bottom Capsule + Hot-Corner (Compact < 600dp, or narrow tablet fallback) */}
      {(isPhone || isTablet) && (
        <div
          className={`pointer-events-none absolute inset-x-4 bottom-4 z-20 flex items-center justify-between gap-2.5 ${isTablet ? 'md:hidden' : ''}`}
        >
          {navMinimized ? (
            <button
              type="button"
              aria-label="展开底部导航"
              onClick={() => onNavMinimizedChange(false)}
              style={glassPillStyle}
              className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-200 active:scale-95"
            >
              <activeTabItem.icon className="h-4.5 w-4.5" style={{ color: accent }} />
            </button>
          ) : (
            <nav
              aria-label="模拟手机导航"
              style={glassPillStyle}
              className="pointer-events-auto grid flex-1 grid-cols-4 items-center rounded-full p-1"
            >
              {NAV_ITEMS.map((item) => {
                const Icon = item.icon
                const active = tab === item.id
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setTab(item.id)}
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
            onClick={() => (tab === 'controls' ? setSheetOpen(true) : onSimDarkChange(!simDark))}
            style={{ backgroundColor: accent, color: onAccent, boxShadow: '0 8px 20px rgba(0,0,0,0.2)' }}
            className="pointer-events-auto flex h-12 w-12 shrink-0 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
          >
            {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
          </button>
        </div>
      )}

      {/* Foldable Duo Right-Bottom Thumb Rail + Hot-Corner (600–899dp) */}
      {isFold && (
        <div className="pointer-events-none absolute right-3.5 bottom-4 z-20 flex flex-col items-center gap-2.5">
          {navMinimized ? (
            <button
              type="button"
              aria-label="展开 Duo 侧栏"
              onClick={() => onNavMinimizedChange(false)}
              style={glassPillStyle}
              className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-200 active:scale-95"
            >
              <activeTabItem.icon className="h-4.5 w-4.5" style={{ color: accent }} />
            </button>
          ) : (
            <nav
              aria-label="模拟折叠屏 Duo 导航"
              style={glassPillStyle}
              className="pointer-events-auto flex w-14 flex-col gap-1 rounded-[28px] p-1.5"
            >
              {NAV_ITEMS.map((item) => {
                const Icon = item.icon
                const active = tab === item.id
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setTab(item.id)}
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
            onClick={() => (tab === 'controls' ? setSheetOpen(true) : onSimDarkChange(!simDark))}
            style={{ backgroundColor: accent, color: onAccent, boxShadow: '0 8px 20px rgba(0,0,0,0.24)' }}
            className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
          >
            {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
          </button>
        </div>
      )}

      <SimulatorOverlays
        simDark={simDark}
        accent={accent}
        glassPillStyle={glassPillStyle}
        toastMsg={toastMsg}
        sheetOpen={sheetOpen}
        onCloseSheet={() => setSheetOpen(false)}
        onAction={(label) => {
          setSheetOpen(false)
          triggerToast(`已执行：${label}`)
        }}
      />
    </div>
  )
}
