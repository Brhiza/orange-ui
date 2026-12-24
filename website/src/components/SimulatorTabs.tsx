import { useState, type CSSProperties } from 'react'
import { SlidersHorizontal, X } from 'lucide-react'
import type { GlassTierSpec, SeedPreset } from '../data/themeAndMedia'
import { SimulatorControlsTab } from './SimulatorControlsExtra'
import { SimulatorDataTab } from './SimulatorDataExtra'
import type { OverlayKind } from './SimulatorOverlays'
import { SimulatorSettingsTab } from './SimulatorSettingsList'

export type DeviceTabId = 'glass' | 'controls' | 'list' | 'settings'
export type FormFactor = 'phone' | 'fold' | 'tablet'
export type GlassQualityMode = 'HIGH' | 'BALANCED' | 'LOW_POWER'

const QUALITY_SCALE: Record<GlassQualityMode, { label: string; scale: number; satMul: number }> = {
  HIGH: { label: '高画质 1.0x', scale: 1.0, satMul: 1.0 },
  BALANCED: { label: '均衡 0.75x', scale: 0.75, satMul: 0.94 },
  LOW_POWER: { label: '省电 0.50x', scale: 0.5, satMul: 0.8 },
}

export function GlassInspectorPanel(props: {
  simDark: boolean
  accent: string
  onAccent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
  glassTier: GlassTierSpec
  cornerPx: number
  onCornerChange: (v: number) => void
  glassQuality: GlassQualityMode
  onGlassQualityChange: (q: GlassQualityMode) => void
  specularEnabled: boolean
  onSpecularEnabledChange: (v: boolean) => void
  showHeader?: boolean
  onClose?: () => void
}) {
  const {
    simDark,
    accent,
    onAccent,
    secondaryBg,
    textPrimary,
    textSecondary,
    divider,
    glassTier,
    cornerPx,
    onCornerChange,
    glassQuality,
    onGlassQualityChange,
    specularEnabled,
    onSpecularEnabledChange,
    showHeader = false,
    onClose,
  } = props
  const qSpec = QUALITY_SCALE[glassQuality]
  const effBlur = glassTier.blurPx > 0 ? Math.round(glassTier.blurPx * qSpec.scale) : 0
  const effAlpha = simDark ? glassTier.darkAlpha : glassTier.lightAlpha

  return (
    <div className="space-y-3 text-xs">
      {showHeader && (
        <div className="flex items-center justify-between pb-2" style={{ borderBottom: `1px solid ${divider}` }}>
          <div className="flex items-center gap-1.5">
            <span className="font-semibold" style={{ color: textPrimary }}>
              参数面板
            </span>
            <span
              className="rounded-full px-1.5 py-0.5 font-mono text-[10px]"
              style={{ backgroundColor: `${accent}1A`, color: accent }}
            >
              Side
            </span>
          </div>
          {onClose && (
            <button
              type="button"
              aria-label="隐藏面板"
              onClick={onClose}
              className="rounded-full p-1"
              style={{ color: textSecondary }}
            >
              <X className="h-3.5 w-3.5" />
            </button>
          )}
        </div>
      )}

      <div>
        <div className="mb-1.5 font-medium" style={{ color: textSecondary }}>
          采样档位
        </div>
        <div className="grid grid-cols-3 gap-1 rounded-[12px] p-1" style={{ backgroundColor: secondaryBg }}>
          {(['HIGH', 'BALANCED', 'LOW_POWER'] as const).map((q) => {
            const active = glassQuality === q
            const shortLabel = q === 'HIGH' ? '1.0x' : q === 'BALANCED' ? '0.75x' : '0.50x'
            return (
              <button
                key={q}
                type="button"
                onClick={() => onGlassQualityChange(q)}
                className="rounded-[9px] py-1 font-mono text-[11px] font-medium transition-[background-color,color] duration-150"
                style={{
                  backgroundColor: active ? accent : 'transparent',
                  color: active ? onAccent : textSecondary,
                }}
              >
                {shortLabel}
              </button>
            )
          })}
        </div>
      </div>

      <div>
        <div className="flex items-center justify-between" style={{ color: textSecondary }}>
          <span>G2 圆角</span>
          <span className="font-mono" style={{ color: textPrimary }}>
            {cornerPx} dp
          </span>
        </div>
        <input
          type="range"
          min={8}
          max={28}
          value={cornerPx}
          aria-label="参数面板圆角曲率"
          onChange={(e) => onCornerChange(Number(e.target.value))}
          className="mt-1.5 w-full cursor-pointer"
          style={{ accentColor: accent }}
        />
      </div>

      <div className="flex items-center justify-between">
        <span style={{ color: textPrimary }}>边缘镜面高光</span>
        <button
          type="button"
          role="switch"
          aria-checked={specularEnabled}
          aria-label="边缘镜面高光"
          onClick={() => onSpecularEnabledChange(!specularEnabled)}
          className="relative h-5 w-9 rounded-full transition-[background-color] duration-200"
          style={{ backgroundColor: specularEnabled ? accent : 'rgba(125,130,145,0.28)' }}
        >
          <span
            className="absolute top-0.5 h-4 w-4 rounded-full bg-white shadow transition-[transform] duration-200"
            style={{ left: '2px', transform: specularEnabled ? 'translateX(16px)' : 'translateX(0px)' }}
          />
        </button>
      </div>

      <div className="grid grid-cols-2 gap-1.5 pt-2 font-mono text-[10px]" style={{ borderTop: `1px solid ${divider}` }}>
        <div className="rounded-[10px] px-2 py-1.5" style={{ backgroundColor: secondaryBg }}>
          <div style={{ color: textSecondary }}>Blur</div>
          <div className="font-semibold" style={{ color: textPrimary }}>
            {effBlur} dp
          </div>
        </div>
        <div className="rounded-[10px] px-2 py-1.5" style={{ backgroundColor: secondaryBg }}>
          <div style={{ color: textSecondary }}>Alpha</div>
          <div className="font-semibold" style={{ color: textPrimary }}>
            {effAlpha.toFixed(2)}
          </div>
        </div>
      </div>
    </div>
  )
}

export interface SimTabProps {
  tab: DeviceTabId
  formFactor: FormFactor
  simDark: boolean
  seed: SeedPreset
  glassTier: GlassTierSpec
  cornerPx: number
  onCornerChange: (v: number) => void
  onTierChange: (id: GlassTierSpec['id']) => void
  onSimDarkChange: (v: boolean) => void
  onSeedChange: (id: string) => void
  touchLight: boolean
  onTouchLightChange: (v: boolean) => void
  autoMinimize: boolean
  onAutoMinimizeChange: (v: boolean) => void
  inspectorOpen: boolean
  onToggleInspector: () => void
  glassQuality: GlassQualityMode
  onGlassQualityChange: (q: GlassQualityMode) => void
  specularEnabled: boolean
  onSpecularEnabledChange: (v: boolean) => void
  stepperVal: number
  onStepperChange: (v: number) => void
  sliderVal: number
  onSliderChange: (v: number) => void
  otpVal: string
  onOtpChange: (v: string) => void
  selectedChip: number
  onChipChange: (idx: number) => void
  composerText: string
  onComposerTextChange: (v: string) => void
  isGenerating: boolean
  onToggleGenerate: () => void
  onOpenOverlay: (kind: OverlayKind) => void
  onToast: (msg: string) => void
}

export function SimulatorTabs(props: SimTabProps) {
  const {
    tab,
    formFactor,
    simDark,
    seed,
    glassTier,
    cornerPx,
    onCornerChange,
    onTierChange,
    onSimDarkChange,
    onSeedChange,
    touchLight,
    onTouchLightChange,
    autoMinimize,
    onAutoMinimizeChange,
    inspectorOpen,
    onToggleInspector,
    glassQuality,
    onGlassQualityChange,
    specularEnabled,
    onSpecularEnabledChange,
    stepperVal,
    onStepperChange,
    sliderVal,
    onSliderChange,
    otpVal,
    onOtpChange,
    selectedChip,
    onChipChange,
    composerText,
    onComposerTextChange,
    isGenerating,
    onToggleGenerate,
    onOpenOverlay,
    onToast,
  } = props

  const [atomActive, setAtomActive] = useState(true)

  const accent = simDark ? seed.darkHex : seed.hex
  const onAccent = simDark ? seed.onDarkAccent : seed.onAccent
  const cardBg = simDark ? '#141416' : '#FFFFFF'
  const secondaryBg = simDark ? '#202126' : '#ECEEF3'
  const textPrimary = simDark ? '#F3F4F8' : '#15161A'
  const textSecondary = simDark ? '#8E93A2' : '#656976'
  const divider = simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'
  const qSpec = QUALITY_SCALE[glassQuality]

  const glassStyle = (alphaDelta = 0): CSSProperties => {
    const baseAlpha = simDark ? glassTier.darkAlpha : glassTier.lightAlpha
    const alpha = Math.min(0.98, Math.max(0.45, baseAlpha + alphaDelta))
    const bg = simDark ? `rgba(22, 23, 28, ${alpha})` : `rgba(255, 255, 255, ${alpha})`
    const rim = simDark ? glassTier.rimDark : glassTier.rimLight
    const effBlur = glassTier.blurPx > 0 ? Math.round(glassTier.blurPx * qSpec.scale) : 0
    const effSat = Math.max(1, Number((glassTier.saturate * qSpec.satMul).toFixed(2)))
    const specularShadow = specularEnabled
      ? simDark
        ? ', inset 0 1px 0 rgba(255,255,255,0.16)'
        : ', inset 0 1px 0 rgba(255,255,255,0.85)'
      : ''
    return {
      backgroundColor: bg,
      backdropFilter: effBlur > 0 ? `blur(${effBlur}px) saturate(${effSat})` : 'none',
      WebkitBackdropFilter: effBlur > 0 ? `blur(${effBlur}px) saturate(${effSat})` : 'none',
      border: `1px solid ${rim}`,
      borderRadius: `${cornerPx}px`,
      boxShadow: simDark
        ? `0 8px 24px rgba(0,0,0,0.48)${specularShadow}`
        : `0 6px 20px rgba(15,23,42,0.06)${specularShadow}`,
    }
  }

  if (tab === 'glass') {
    const showDockedInspector = inspectorOpen && formFactor !== 'phone'
    const effBlur = glassTier.blurPx > 0 ? Math.round(glassTier.blurPx * qSpec.scale) : 0
    const stackLayoutClass =
      formFactor === 'phone' || (showDockedInspector && formFactor === 'fold') ? 'space-y-2.5' : 'grid grid-cols-2 gap-2.5'

    const mainCanvas = (
      <div className="min-w-0 space-y-3">
        <div className="flex items-center justify-between gap-2">
          <span className="truncate font-mono text-[11px]" style={{ color: textSecondary }}>
            {glassTier.refractionNote} · {qSpec.label}
          </span>
          <button
            type="button"
            onClick={onToggleInspector}
            aria-pressed={inspectorOpen}
            className="inline-flex shrink-0 items-center gap-1.5 rounded-full px-3 py-1 text-xs font-medium transition-[background-color,color] duration-150"
            style={{
              backgroundColor: inspectorOpen ? accent : secondaryBg,
              color: inspectorOpen ? onAccent : textPrimary,
            }}
          >
            <SlidersHorizontal className="h-3 w-3" />
            <span>{inspectorOpen ? '隐藏面板' : '参数面板'}</span>
          </button>
        </div>

        <div style={glassStyle(0.04)} className="p-3.5 transition-[border-radius,background-color] duration-200">
          <div className="flex items-center justify-between text-xs font-medium" style={{ color: textSecondary }}>
            <span>界面质感</span>
            <span className="font-mono">{effBlur}dp</span>
          </div>
          <div className="mt-2.5 grid grid-cols-4 gap-1 rounded-full p-1" style={{ backgroundColor: secondaryBg }}>
            {(['REAL', 'NATURAL', 'SOFT', 'OFF'] as const).map((tierId) => {
              const labelMap = { REAL: '真实', NATURAL: '自然', SOFT: '柔和', OFF: '关闭' }
              const active = glassTier.id === tierId
              return (
                <button
                  key={tierId}
                  type="button"
                  onClick={() => onTierChange(tierId)}
                  className="rounded-full py-1.5 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{
                    backgroundColor: active ? (simDark ? '#2B2C32' : '#FFFFFF') : 'transparent',
                    color: active ? accent : textSecondary,
                    boxShadow: active ? '0 1px 4px rgba(0,0,0,0.08)' : 'none',
                  }}
                >
                  {labelMap[tierId]}
                </button>
              )
            })}
          </div>
          <div className="mt-3 flex items-center justify-between text-xs" style={{ color: textSecondary }}>
            <span>G2 圆角曲率</span>
            <span className="font-mono">{cornerPx} dp</span>
          </div>
          <input
            type="range"
            min={8}
            max={28}
            value={cornerPx}
            aria-label="G2 圆角曲率"
            onChange={(e) => onCornerChange(Number(e.target.value))}
            className="mt-1.5 w-full cursor-pointer"
            style={{ accentColor: accent }}
          />
        </div>

        {/* AtomTile + Glass Stack */}
        <div className={stackLayoutClass}>
          <div
            role="button"
            tabIndex={0}
            onClick={() => setAtomActive((v) => !v)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') setAtomActive((v) => !v)
            }}
            style={{
              ...glassStyle(0.02),
              border: `1px solid ${atomActive ? accent : simDark ? glassTier.rimDark : glassTier.rimLight}`,
            }}
            className="cursor-pointer p-3.5 transition-[border-color] duration-150"
          >
            <div className="flex items-center justify-between text-xs">
              <span style={{ color: atomActive ? accent : textSecondary }}>原子磁贴 · AtomTile</span>
              <span
                className="rounded-full px-2 py-0.5 text-[10px] font-medium"
                style={{ backgroundColor: atomActive ? accent : secondaryBg, color: atomActive ? onAccent : textSecondary }}
              >
                {atomActive ? '高刷' : '标准'}
              </span>
            </div>
            <div className="mt-1.5 text-lg font-semibold" style={{ color: textPrimary }}>
              {atomActive ? '120 Hz' : '60 Hz'}
            </div>
            <div className="mt-0.5 text-[11px]" style={{ color: textSecondary }}>
              点击切换高刷状态
            </div>
          </div>

          <div style={glassStyle(-0.04)} className="p-3.5">
            <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
              L1 / L4 双层液态玻璃
            </div>
            <div className="mt-1 text-xs" style={{ color: textSecondary }}>
              模糊 {effBlur}dp · 饱和 {Math.max(1, Number((glassTier.saturate * qSpec.satMul).toFixed(2)))}x ·{' '}
              {specularEnabled ? '镜面开启' : '镜面关闭'}
            </div>
          </div>
        </div>
      </div>
    )

    if (!showDockedInspector) {
      return mainCanvas
    }

    return (
      <div className={formFactor === 'tablet' ? 'grid grid-cols-[minmax(0,1fr)_240px] gap-3' : 'grid grid-cols-[minmax(0,1fr)_206px] gap-2.5'}>
        {mainCanvas}
        <aside
          aria-label="参数面板"
          className="h-fit rounded-[18px] p-3"
          style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
        >
          <GlassInspectorPanel
            simDark={simDark}
            accent={accent}
            onAccent={onAccent}
            cardBg={cardBg}
            secondaryBg={secondaryBg}
            textPrimary={textPrimary}
            textSecondary={textSecondary}
            divider={divider}
            glassTier={glassTier}
            cornerPx={cornerPx}
            onCornerChange={onCornerChange}
            glassQuality={glassQuality}
            onGlassQualityChange={onGlassQualityChange}
            specularEnabled={specularEnabled}
            onSpecularEnabledChange={onSpecularEnabledChange}
            showHeader
            onClose={onToggleInspector}
          />
        </aside>
      </div>
    )
  }

  if (tab === 'controls') {
    return (
      <SimulatorControlsTab
        simDark={simDark}
        accent={accent}
        onAccent={onAccent}
        cardBg={cardBg}
        secondaryBg={secondaryBg}
        textPrimary={textPrimary}
        textSecondary={textSecondary}
        divider={divider}
        stepperVal={stepperVal}
        onStepperChange={onStepperChange}
        sliderVal={sliderVal}
        onSliderChange={onSliderChange}
        otpVal={otpVal}
        onOtpChange={onOtpChange}
        selectedChip={selectedChip}
        onChipChange={onChipChange}
        composerText={composerText}
        onComposerTextChange={onComposerTextChange}
        isGenerating={isGenerating}
        onToggleGenerate={onToggleGenerate}
        onOpenOverlay={onOpenOverlay}
        onToast={onToast}
      />
    )
  }

  if (tab === 'list') {
    return (
      <SimulatorDataTab
        formFactor={formFactor}
        accent={accent}
        onAccent={onAccent}
        cardBg={cardBg}
        secondaryBg={secondaryBg}
        textPrimary={textPrimary}
        textSecondary={textSecondary}
        divider={divider}
        onToast={onToast}
      />
    )
  }

  return (
    <SimulatorSettingsTab
      formFactor={formFactor}
      simDark={simDark}
      seed={seed}
      accent={accent}
      onAccent={onAccent}
      cardBg={cardBg}
      secondaryBg={secondaryBg}
      textPrimary={textPrimary}
      textSecondary={textSecondary}
      divider={divider}
      touchLight={touchLight}
      autoMinimize={autoMinimize}
      onSimDarkChange={onSimDarkChange}
      onTouchLightChange={onTouchLightChange}
      onAutoMinimizeChange={onAutoMinimizeChange}
      onSeedChange={onSeedChange}
    />
  )
}
