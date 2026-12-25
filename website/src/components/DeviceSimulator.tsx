import { useState, type CSSProperties } from 'react'
import { Plus } from 'lucide-react'
import { resolveOrangeGlassSpec, type GlassLevelId, type GlassTierSpec, type SeedPreset } from '../data/themeAndMedia'
import {
  FoldClassicLeftRail,
  FoldDuoRightRail,
  PhoneNavBar,
  SIM_NAV_ITEMS,
  type NavStyleMode,
} from './SimulatorNavBars'
import { SimulatorOverlays, type OverlayKind } from './SimulatorOverlays'
import { GlassInspectorPanel, SimulatorTabs, type DeviceTabId, type FormFactor, type GlassQualityMode } from './SimulatorTabs'

interface DeviceSimulatorProps {
  formFactor: FormFactor
  navStyle: NavStyleMode
  simDark: boolean
  onSimDarkChange: (v: boolean) => void
  seed: SeedPreset
  onSeedChange: (id: string) => void
  glassTier: GlassTierSpec
  onTierChange: (id: GlassTierSpec['id']) => void
  navMinimized: boolean
  onNavMinimizedChange: (v: boolean) => void
}

export function DeviceSimulator(props: DeviceSimulatorProps) {
  const {
    formFactor,
    navStyle,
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
  const [selectedLevel, setSelectedLevel] = useState<GlassLevelId>('L1')
  const [cornerPx, setCornerPx] = useState(20)
  const [touchLight, setTouchLight] = useState(true)
  const [inspectorOpen, setInspectorOpen] = useState(false)
  const [glassQuality, setGlassQuality] = useState<GlassQualityMode>('HIGH')
  const [specularEnabled, setSpecularEnabled] = useState(true)
  const [stepperVal, setStepperVal] = useState(4)
  const [sliderVal, setSliderVal] = useState(72)
  const [otpVal, setOtpVal] = useState('4829')
  const [selectedChip, setSelectedChip] = useState(1)
  const [composerText, setComposerText] = useState('')
  const [isGenerating, setIsGenerating] = useState(false)
  const [activeOverlay, setActiveOverlay] = useState<OverlayKind>(null)
  const [toastMsg, setToastMsg] = useState<string | null>(null)

  const accent = simDark ? seed.darkHex : seed.hex
  const onAccent = simDark ? seed.onDarkAccent : seed.onAccent
  const cardBg = simDark ? '#1C1C1E' : '#FFFFFF'
  const secondaryBg = simDark ? '#262629' : '#ECEEF3'
  const textPrimary = simDark ? '#F3F4F8' : '#15161A'
  const textSecondary = simDark ? '#9BA0AF' : '#656976'
  const divider = simDark ? 'rgba(255,255,255,0.1)' : 'rgba(15,20,35,0.08)'
  const activeTabItem = SIM_NAV_ITEMS.find((i) => i.id === tab) ?? SIM_NAV_ITEMS[0]
  const isPhone = formFactor === 'phone'
  const isFold = formFactor === 'fold'
  const isTablet = formFactor === 'tablet'

  const triggerToast = (msg: string) => {
    setToastMsg(msg)
    window.setTimeout(() => {
      setToastMsg((cur) => (cur === msg ? null : cur))
    }, 1800)
  }

  const handleQuickAction = () => {
    if (tab === 'controls') {
      setActiveOverlay('sheet')
    } else {
      onSimDarkChange(!simDark)
    }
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

  const effectivePillTier = glassQuality === 'LOW_POWER' && glassTier.id !== 'OFF' ? 'SOFT' : glassTier.id
  const l1PillSpec = resolveOrangeGlassSpec('L1', effectivePillTier, simDark)
  const l1PillBlur = Math.round(l1PillSpec.blurRadiusDp)
  const l1PillSat = Math.max(1, Number((1 + l1PillSpec.saturationBoost / 100).toFixed(2)))
  const glassPillStyle: CSSProperties = {
    backgroundColor: simDark ? `rgba(24, 24, 28, ${l1PillSpec.mask1Alpha})` : `rgba(251, 251, 252, ${l1PillSpec.mask1Alpha})`,
    backdropFilter: l1PillBlur > 0 ? `blur(${l1PillBlur}px) saturate(${l1PillSat})` : 'none',
    WebkitBackdropFilter: l1PillBlur > 0 ? `blur(${l1PillBlur}px) saturate(${l1PillSat})` : 'none',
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
        {isTablet && (
          <aside
            aria-label="模拟平板常驻侧栏"
            className="hidden h-full w-44 shrink-0 flex-col justify-between p-3.5 md:flex"
            style={{
              backgroundColor: simDark ? '#1C1C1E' : '#FFFFFF',
              borderRight: `1px solid ${simDark ? 'rgba(255,255,255,0.1)' : 'rgba(15,20,35,0.08)'}`,
            }}
          >
            <div>
              <div className="px-2 py-1">
                <div className="flex items-center gap-2 text-sm font-semibold" style={{ color: simDark ? '#F3F4F8' : '#15161A' }}>
                  <span className="inline-block h-2.5 w-2.5 shrink-0 rounded-full" style={{ backgroundColor: accent }} />
                  <span>Orange UI</span>
                </div>
                <div className="mt-0.5 pl-[18px] font-mono text-[10.5px]" style={{ color: simDark ? '#8E93A2' : '#656976' }}>
                  0.5.0-alpha04
                </div>
              </div>
              <nav className="mt-4 space-y-1">
                {SIM_NAV_ITEMS.map((item) => {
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
              onClick={() => setActiveOverlay('sheet')}
              style={{
                backgroundColor: simDark ? '#262629' : '#ECEEF3',
                color: textPrimary,
              }}
              className="flex items-center justify-center gap-1.5 rounded-full py-2 text-xs font-medium transition-[opacity] duration-150 hover:opacity-90"
            >
              <Plus className="h-3.5 w-3.5" />
              操作表
            </button>
          </aside>
        )}

        {isFold && navStyle === 'classic' && (
          <FoldClassicLeftRail
            tab={tab}
            onTabChange={setTab}
            simDark={simDark}
            accent={accent}
            onAccent={onAccent}
            onQuickAction={handleQuickAction}
          />
        )}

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
              paddingRight: isFold && navStyle === 'duo' ? '92px' : '16px',
              paddingBottom: isTablet || (isPhone && navStyle === 'classic') ? '20px' : '96px',
            }}
            onScroll={(e) => {
              if (isTablet || navStyle === 'classic') return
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
              selectedLevel={selectedLevel}
              onSelectLevel={setSelectedLevel}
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
              inspectorOpen={inspectorOpen}
              onToggleInspector={() => setInspectorOpen((v) => !v)}
              glassQuality={glassQuality}
              onGlassQualityChange={setGlassQuality}
              specularEnabled={specularEnabled}
              onSpecularEnabledChange={setSpecularEnabled}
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
              onOpenOverlay={(kind) => setActiveOverlay(kind)}
              onToast={triggerToast}
            />
          </div>

          {isPhone && navStyle === 'classic' && (
            <PhoneNavBar
              navStyle="classic"
              tab={tab}
              onTabChange={setTab}
              simDark={simDark}
              accent={accent}
              onAccent={onAccent}
              glassPillStyle={glassPillStyle}
              navMinimized={navMinimized}
              onExpandNav={() => onNavMinimizedChange(false)}
              onQuickAction={handleQuickAction}
            />
          )}
        </div>
      </div>

      {((isPhone && navStyle === 'duo') || isTablet) && (
        <div className={isTablet ? 'md:hidden' : ''}>
          <PhoneNavBar
            navStyle="duo"
            tab={tab}
            onTabChange={setTab}
            simDark={simDark}
            accent={accent}
            onAccent={onAccent}
            glassPillStyle={glassPillStyle}
            navMinimized={navMinimized}
            onExpandNav={() => onNavMinimizedChange(false)}
            onQuickAction={handleQuickAction}
          />
        </div>
      )}

      {isFold && navStyle === 'duo' && (
        <FoldDuoRightRail
          tab={tab}
          onTabChange={setTab}
          simDark={simDark}
          accent={accent}
          onAccent={onAccent}
          glassPillStyle={glassPillStyle}
          navMinimized={navMinimized}
          onExpandNav={() => onNavMinimizedChange(false)}
          onQuickAction={handleQuickAction}
        />
      )}

      <SimulatorOverlays
        formFactor={formFactor}
        simDark={simDark}
        accent={accent}
        onAccent={onAccent}
        glassPillStyle={glassPillStyle}
        toastMsg={toastMsg}
        activeOverlay={activeOverlay}
        supportingOpen={tab === 'glass' && isPhone && inspectorOpen}
        onCloseSupporting={() => setInspectorOpen(false)}
        supportingContent={
          <GlassInspectorPanel
            simDark={simDark}
            accent={accent}
            onAccent={onAccent}
            cardBg={cardBg}
            secondaryBg={secondaryBg}
            textPrimary={textPrimary}
            textSecondary={textSecondary}
            divider={divider}
            selectedLevel={selectedLevel}
            glassTier={glassTier}
            cornerPx={cornerPx}
            glassQuality={glassQuality}
            onGlassQualityChange={setGlassQuality}
            specularEnabled={specularEnabled}
            onSpecularEnabledChange={setSpecularEnabled}
          />
        }
        onCloseOverlay={() => setActiveOverlay(null)}
        onAction={(label) => {
          setActiveOverlay(null)
          triggerToast(`已执行：${label}`)
        }}
      />
    </div>
  )
}
