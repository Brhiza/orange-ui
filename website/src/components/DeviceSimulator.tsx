import { useState, type CSSProperties } from 'react'
import { Layers, List, Plus, Settings, Sliders, Sparkles, X } from 'lucide-react'
import type { GlassTierSpec, SeedPreset } from '../data/catalogData'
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
  const isFold = formFactor === 'fold'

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

  const frameWidth = isFold ? 'min(100%, 680px)' : 'min(100%, 384px)'

  return (
    <div
      className="relative mx-auto overflow-hidden rounded-[34px] transition-[max-width,background-color] duration-300"
      style={{
        width: '100%',
        maxWidth: frameWidth,
        height: isFold ? '540px' : '610px',
        border: simDark ? '6px solid #1E1F24' : '6px solid #E2E4EC',
        boxShadow: 'var(--orange-shadow-float)',
        ...backdropCss,
      }}
    >
      {/* Simulated Status + Frosted Top Bar */}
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
          {isFold ? '2208×2480 · 展开态' : '1080×2400 · 直板屏'}
        </span>
      </div>

      {/* Main Content Area */}
      <div
        className="h-[calc(100%-53px)] overflow-y-auto px-4 pt-3.5 pb-24"
        style={{ paddingRight: isFold ? '92px' : '16px' }}
        onScroll={(e) => {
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

      {/* Phone Floating Bottom Capsule + Hot-Corner (Compact < 600dp) */}
      {!isFold && (
        <div className="pointer-events-none absolute inset-x-4 bottom-4 z-20 flex items-center justify-between gap-2.5">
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
            onClick={() => {
              if (tab === 'controls') {
                setSheetOpen(true)
              } else {
                onSimDarkChange(!simDark)
              }
            }}
            style={{
              backgroundColor: accent,
              color: onAccent,
              boxShadow: '0 8px 20px rgba(0,0,0,0.2)',
            }}
            className="pointer-events-auto flex h-12 w-12 shrink-0 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
          >
            {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
          </button>
        </div>
      )}

      {/* Foldable Duo Right-Bottom Thumb Rail + Hot-Corner (>= 600dp) */}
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
            style={{
              backgroundColor: accent,
              color: onAccent,
              boxShadow: '0 8px 20px rgba(0,0,0,0.24)',
            }}
            className="pointer-events-auto flex h-12 w-12 items-center justify-center rounded-full transition-[transform] duration-150 active:scale-95"
          >
            {tab === 'controls' ? <Plus className="h-5 w-5" /> : <Sparkles className="h-4.5 w-4.5" />}
          </button>
        </div>
      )}

      {/* Simulated Toast */}
      {toastMsg && (
        <div
          className="pointer-events-none absolute top-14 left-1/2 z-30 -translate-x-1/2 rounded-full px-3.5 py-1.5 text-xs font-medium"
          style={{
            backgroundColor: simDark ? 'rgba(32,33,38,0.92)' : 'rgba(21,22,26,0.88)',
            color: '#FFFFFF',
          }}
        >
          {toastMsg}
        </div>
      )}

      {/* Simulated In-Window L4 Glass ActionSheet */}
      {sheetOpen && (
        <div
          className="absolute inset-0 z-40 flex items-end justify-center bg-black/38 p-3.5"
          onClick={() => setSheetOpen(false)}
        >
          <div
            className="w-full max-w-[360px] space-y-2"
            onClick={(e) => e.stopPropagation()}
          >
            <div style={{ ...glassPillStyle, borderRadius: '24px' }} className="overflow-hidden">
              <div className="flex items-center justify-between px-4 py-3" style={{ borderBottom: `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}` }}>
                <span className="text-xs font-medium" style={{ color: simDark ? '#8E93A2' : '#656976' }}>
                  L4 同窗操作表
                </span>
                <button
                  type="button"
                  aria-label="关闭操作表"
                  onClick={() => setSheetOpen(false)}
                  style={{ color: simDark ? '#8E93A2' : '#656976' }}
                >
                  <X className="h-3.5 w-3.5" />
                </button>
              </div>
              {[
                { label: '导出主题色板', danger: false },
                { label: '生成 Compose 代码', danger: false },
                { label: '重置本地状态', danger: true },
              ].map((act, idx) => (
                <button
                  key={act.label}
                  type="button"
                  onClick={() => {
                    setSheetOpen(false)
                    triggerToast(`已执行：${act.label}`)
                  }}
                  className="block w-full py-3 text-center text-sm font-medium"
                  style={{
                    color: act.danger ? '#E53955' : accent,
                    borderTop: idx > 0 ? `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}` : 'none',
                  }}
                >
                  {act.label}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={() => setSheetOpen(false)}
              style={{ ...glassPillStyle, borderRadius: '20px', color: simDark ? '#F3F4F8' : '#15161A' }}
              className="block w-full py-3 text-center text-sm font-semibold"
            >
              取消
            </button>
          </div>
        </div>
      )}
    </div>
  )
}
