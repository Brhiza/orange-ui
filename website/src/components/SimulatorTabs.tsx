import { useState, type CSSProperties } from 'react'
import type { GlassTierSpec, SeedPreset } from '../data/themeAndMedia'
import { SimulatorControlsTab } from './SimulatorControlsExtra'
import { SimulatorDataTab } from './SimulatorDataExtra'
import type { OverlayKind } from './SimulatorOverlays'
import { SimulatorSettingsTab } from './SimulatorSettingsList'

export type DeviceTabId = 'glass' | 'controls' | 'list' | 'settings'
export type FormFactor = 'phone' | 'fold' | 'tablet'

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

  const glassStyle = (alphaDelta = 0): CSSProperties => {
    const baseAlpha = simDark ? glassTier.darkAlpha : glassTier.lightAlpha
    const alpha = Math.min(0.98, Math.max(0.45, baseAlpha + alphaDelta))
    const bg = simDark ? `rgba(22, 23, 28, ${alpha})` : `rgba(255, 255, 255, ${alpha})`
    const rim = simDark ? glassTier.rimDark : glassTier.rimLight
    return {
      backgroundColor: bg,
      backdropFilter: glassTier.blurPx > 0 ? `blur(${glassTier.blurPx}px) saturate(${glassTier.saturate})` : 'none',
      WebkitBackdropFilter: glassTier.blurPx > 0 ? `blur(${glassTier.blurPx}px) saturate(${glassTier.saturate})` : 'none',
      border: `1px solid ${rim}`,
      borderRadius: `${cornerPx}px`,
      boxShadow: simDark
        ? '0 8px 24px rgba(0,0,0,0.48), inset 0 1px 0 rgba(255,255,255,0.12)'
        : '0 6px 20px rgba(15,23,42,0.06), inset 0 1px 0 rgba(255,255,255,0.75)',
    }
  }

  if (tab === 'glass') {
    return (
      <div className="space-y-3">
        <div style={glassStyle(0.04)} className="p-3.5 transition-[border-radius,background-color] duration-200">
          <div className="flex items-center justify-between text-xs font-medium" style={{ color: textSecondary }}>
            <span>界面质感</span>
            <span>{glassTier.refractionNote}</span>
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
        <div className={formFactor === 'phone' ? 'space-y-2.5' : 'grid grid-cols-2 gap-2.5'}>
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
              点击切换高刷与趋势微图状态
            </div>
          </div>

          <div style={glassStyle(-0.04)} className="p-3.5">
            <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
              L1 / L4 双层液态玻璃
            </div>
            <div className="mt-1 text-xs" style={{ color: textSecondary }}>
              模糊 {glassTier.blurPx}dp · 饱和 {glassTier.saturate}x · 双光源描边
            </div>
          </div>
        </div>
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
