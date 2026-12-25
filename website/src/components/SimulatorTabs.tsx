import { useState, type CSSProperties } from 'react'
import { SlidersHorizontal, X } from 'lucide-react'
import {
  resolveOrangeGlassSpec,
  type GlassLevelId,
  type GlassTierId,
  type GlassTierSpec,
  type SeedPreset,
} from '../data/themeAndMedia'
import { SimulatorControlsTab } from './SimulatorControlsExtra'
import { SimulatorDataTab } from './SimulatorDataExtra'
import type { OverlayKind } from './SimulatorOverlays'
import { SimulatorSettingsTab } from './SimulatorSettingsList'

export type DeviceTabId = 'glass' | 'controls' | 'list' | 'settings'
export type FormFactor = 'phone' | 'fold' | 'tablet'
export type GlassQualityMode = 'HIGH' | 'BALANCED' | 'LOW_POWER'

const QUALITY_SCALE: Record<GlassQualityMode, { label: string; scale: number }> = {
  HIGH: { label: '高画质 1.0x', scale: 1.0 },
  BALANCED: { label: '均衡 0.75x', scale: 0.75 },
  LOW_POWER: { label: '省电 0.50x', scale: 0.5 },
}

const GLASS_LAYERS: { level: GlassLevelId; name: string; role: string }[] = [
  { level: 'L0', name: '极薄高透', role: '卡片与角标' },
  { level: 'L1', name: '导航与工具', role: '底栏与胶囊' },
  { level: 'L2', name: '浮动面板', role: '玻璃卡容器' },
  { level: 'L3', name: '深色覆层', role: '媒体控制条' },
  { level: 'L4', name: '模态浮层', role: '弹窗与菜单' },
  { level: 'L5', name: '紧凑浮层', role: '悬浮工具栏' },
]

function resolveEffectiveTier(tier: GlassTierId, quality: GlassQualityMode): GlassTierId {
  return quality === 'LOW_POWER' && tier !== 'OFF' ? 'SOFT' : tier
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
  selectedLevel: GlassLevelId
  glassTier: GlassTierSpec
  cornerPx: number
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
    selectedLevel,
    glassTier,
    cornerPx,
    glassQuality,
    onGlassQualityChange,
    specularEnabled,
    onSpecularEnabledChange,
    showHeader = false,
    onClose,
  } = props
  const qSpec = QUALITY_SCALE[glassQuality]
  const effectiveTier = resolveEffectiveTier(glassTier.id, glassQuality)
  const spec = resolveOrangeGlassSpec(selectedLevel, effectiveTier, simDark)
  const effBlur = Math.round(spec.blurRadiusDp)
  const effRefractInt = Math.round(spec.refractionIntensity)
  const effRefractRange = Math.round(spec.refractionRangeDp)
  const rimStrength = `${Math.round(spec.innerLightIntensity * 100)}%`

  return (
    <div className="space-y-3 text-xs">
      {showHeader && (
        <div className="flex items-center justify-between pb-2" style={{ borderBottom: `1px solid ${divider}` }}>
          <div className="flex items-center gap-1.5">
            <span className="font-semibold" style={{ color: textPrimary }}>
              参数面板 · {selectedLevel}
            </span>
            <span
              className="rounded-full px-2 py-0.5 text-[10px] font-medium"
              style={{ backgroundColor: `${accent}1A`, color: accent }}
            >
              侧栏停靠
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
                className="rounded-[9px] py-1 font-mono text-[11px] font-medium tabular-nums transition-[background-color,color] duration-150"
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

      <div className="pt-2.5" style={{ borderTop: `1px solid ${divider}` }}>
        <div className="mb-1.5 flex items-center justify-between font-medium" style={{ color: textSecondary }}>
          <span>光学遥测（{selectedLevel}）</span>
          <span className="font-mono text-[10px]">
            {effectiveTier === 'SOFT' && glassTier.id !== 'SOFT' ? '省电→SOFT' : effectiveTier}
          </span>
        </div>
        <div className="grid grid-cols-2 gap-1.5 text-[10.5px]">
          <div className="rounded-[10px] px-2.5 py-2" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>模糊半径</div>
            <div className="mt-0.5 font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
              {effBlur} dp
            </div>
          </div>
          <div className="rounded-[10px] px-2.5 py-2" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>折射强度</div>
            <div className="mt-0.5 font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
              {effRefractInt > 0 ? effRefractInt : effectiveTier === 'SOFT' ? '纯雾化' : '关闭'}
            </div>
          </div>
          <div className="rounded-[10px] px-2.5 py-2" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>折射范围</div>
            <div className="mt-0.5 font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
              {effRefractRange} dp
            </div>
          </div>
          <div className="rounded-[10px] px-2.5 py-2" style={{ backgroundColor: secondaryBg }}>
            <div style={{ color: textSecondary }}>描边强度</div>
            <div className="mt-0.5 font-mono font-semibold tabular-nums" style={{ color: textPrimary }}>
              {specularEnabled ? rimStrength : '关闭'}
            </div>
          </div>
        </div>
      </div>

      <div className="space-y-1.5 pt-2 text-[11px]" style={{ borderTop: `1px solid ${divider}` }}>
        <div className="flex items-center justify-between">
          <span style={{ color: textSecondary }}>遮罩不透明度</span>
          <span className="font-mono font-medium tabular-nums" style={{ color: textPrimary }}>
            {Math.round(spec.mask1Alpha * 100)}%
          </span>
        </div>
        <div className="flex items-center justify-between">
          <span style={{ color: textSecondary }}>饱和度增益</span>
          <span className="font-mono font-medium tabular-nums" style={{ color: textPrimary }}>
            +{Math.round(spec.saturationBoost)}%
          </span>
        </div>
        <div className="flex items-center justify-between">
          <span style={{ color: textSecondary }}>离屏采样倍率</span>
          <span className="font-mono font-medium tabular-nums" style={{ color: textPrimary }}>
            {qSpec.scale.toFixed(2)}x
          </span>
        </div>
        <div className="flex items-center justify-between">
          <span style={{ color: textSecondary }}>当前 G2 圆角</span>
          <span className="font-mono font-medium tabular-nums" style={{ color: textPrimary }}>
            {cornerPx} dp
          </span>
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
  selectedLevel: GlassLevelId
  onSelectLevel: (level: GlassLevelId) => void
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
    selectedLevel,
    onSelectLevel,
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
  const cardBg = simDark ? '#1C1C1E' : '#FFFFFF'
  const secondaryBg = simDark ? '#262629' : '#ECEEF3'
  const textPrimary = simDark ? '#F3F4F8' : '#15161A'
  const textSecondary = simDark ? '#9BA0AF' : '#656976'
  const divider = simDark ? 'rgba(255,255,255,0.1)' : 'rgba(15,20,35,0.08)'
  const qSpec = QUALITY_SCALE[glassQuality]
  const effectiveTier = resolveEffectiveTier(glassTier.id, glassQuality)

  const glassStyle = (level: GlassLevelId, radiusOverride?: number): CSSProperties => {
    const spec = resolveOrangeGlassSpec(level, effectiveTier, simDark)
    const alpha = Math.min(0.98, Math.max(0.42, spec.mask1Alpha))
    const bg = simDark ? `rgba(28, 28, 30, ${alpha})` : `rgba(255, 255, 255, ${alpha})`
    const rim = simDark ? glassTier.rimDark : glassTier.rimLight
    const effBlur = Math.round(spec.blurRadiusDp)
    const effSat = Math.max(1, Number((1 + spec.saturationBoost / 100).toFixed(2)))
    const specularShadow = specularEnabled
      ? simDark
        ? `, inset 0 1px 0 rgba(255,255,255,${Math.min(0.28, spec.innerLightIntensity * 0.45).toFixed(2)})`
        : `, inset 0 1px 0 rgba(255,255,255,${Math.min(0.95, 0.4 + spec.innerLightIntensity * 0.8).toFixed(2)})`
      : ''
    return {
      backgroundColor: bg,
      backdropFilter: effBlur > 0 ? `blur(${effBlur}px) saturate(${effSat})` : 'none',
      WebkitBackdropFilter: effBlur > 0 ? `blur(${effBlur}px) saturate(${effSat})` : 'none',
      border: `1px solid ${rim}`,
      borderRadius: `${radiusOverride ?? cornerPx}px`,
      boxShadow: simDark
        ? `0 8px 24px rgba(0,0,0,0.48)${specularShadow}`
        : `0 6px 20px rgba(15,23,42,0.06)${specularShadow}`,
    }
  }

  if (tab === 'glass') {
    const showDockedInspector = inspectorOpen && formFactor !== 'phone'
    const selectedSpec = resolveOrangeGlassSpec(selectedLevel, effectiveTier, simDark)
    const effBlur = Math.round(selectedSpec.blurRadiusDp)
    const effRefractInt = Math.round(selectedSpec.refractionIntensity)
    const effRefractRange = Math.round(selectedSpec.refractionRangeDp)
    const stackLayoutClass =
      formFactor === 'phone' || (showDockedInspector && formFactor === 'fold') ? 'space-y-2.5' : 'grid grid-cols-2 gap-2.5'
    const layerGridClass =
      formFactor === 'phone' || (showDockedInspector && formFactor === 'fold') ? 'grid grid-cols-2 gap-2' : 'grid grid-cols-3 gap-2'
    const cornerPct = ((cornerPx - 8) / (28 - 8)) * 100

    const mainCanvas = (
      <div className="min-w-0 space-y-2">
        <div className="flex items-center justify-between gap-2">
          <span className="truncate font-mono text-[11px]" style={{ color: textSecondary }}>
            {glassTier.refractionNote}
            {!inspectorOpen ? ` · ${qSpec.label}` : ''}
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

        <div style={glassStyle(selectedLevel)} className="px-3.5 py-2.5 transition-[border-radius,background-color] duration-200">
          <div className="flex items-center justify-between text-xs font-medium" style={{ color: textSecondary }}>
            <span>界面质感</span>
            <span className="font-mono text-[11px]">
              {effectiveTier !== glassTier.id ? '省电→SOFT' : selectedLevel}
            </span>
          </div>
          <div className="mt-1.5 grid grid-cols-4 gap-1 rounded-full p-0.5" style={{ backgroundColor: secondaryBg }}>
            {(['REAL', 'NATURAL', 'SOFT', 'OFF'] as const).map((tierId) => {
              const labelMap = { REAL: '真实', NATURAL: '自然', SOFT: '柔和', OFF: '关闭' }
              const active = glassTier.id === tierId
              return (
                <button
                  key={tierId}
                  type="button"
                  onClick={() => onTierChange(tierId)}
                  className="rounded-full py-1 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{
                    backgroundColor: active ? (simDark ? '#2E2E32' : '#FFFFFF') : 'transparent',
                    color: active ? accent : textSecondary,
                    boxShadow: active ? '0 1px 4px rgba(0,0,0,0.08)' : 'none',
                  }}
                >
                  {labelMap[tierId]}
                </button>
              )
            })}
          </div>
          <div className="mt-2 flex items-center justify-between text-xs" style={{ color: textSecondary }}>
            <span>G2 圆角曲率</span>
            <span className="font-mono tabular-nums">{cornerPx} dp</span>
          </div>
          <input
            type="range"
            min={8}
            max={28}
            value={cornerPx}
            aria-label="G2 圆角曲率"
            onChange={(e) => onCornerChange(Number(e.target.value))}
            className="orange-range mt-0.5 w-full"
            style={{ '--range-accent': accent, '--range-pct': `${cornerPct}%` } as CSSProperties}
          />
        </div>

        {/* AtomTile + Dual Glass Card */}
        <div className={stackLayoutClass}>
          <div
            role="button"
            tabIndex={0}
            onClick={() => setAtomActive((v) => !v)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') setAtomActive((v) => !v)
            }}
            style={{
              ...glassStyle('L2'),
              border: `1px solid ${atomActive ? accent : simDark ? glassTier.rimDark : glassTier.rimLight}`,
            }}
            className="cursor-pointer px-3 py-2.5 transition-[border-color] duration-150"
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
            <div className="mt-0.5 text-lg font-semibold leading-tight tabular-nums" style={{ color: textPrimary }}>
              {atomActive ? '120 Hz' : '60 Hz'}
            </div>
            <div className="mt-0.5 text-[10.5px]" style={{ color: textSecondary }}>
              点击切换高刷状态
            </div>
          </div>

          <div style={glassStyle(selectedLevel)} className="flex flex-col justify-between px-3 py-2.5">
            <div>
              <div className="flex items-center justify-between text-[12.5px] font-semibold" style={{ color: textPrimary }}>
                <span>{selectedLevel} · 液态玻璃</span>
                <span className="font-mono text-[10px]" style={{ color: accent }}>
                  AGSL
                </span>
              </div>
              <div className="mt-0.5 text-[10.5px]" style={{ color: textSecondary }}>
                {inspectorOpen
                  ? showDockedInspector
                    ? '详细光学遥测见右侧参数面板'
                    : '详细光学遥测见底部参数面板'
                  : '点选下方 L0–L5 切换实测参数'}
              </div>
            </div>
            {!inspectorOpen && (
              <div className="mt-1.5 flex flex-wrap gap-1 font-mono text-[10px] tabular-nums">
                <span className="rounded-full px-2 py-0.5" style={{ backgroundColor: secondaryBg, color: textPrimary }}>
                  模糊 {effBlur}dp
                </span>
                <span className="rounded-full px-2 py-0.5" style={{ backgroundColor: secondaryBg, color: textPrimary }}>
                  折射 {effRefractInt}
                </span>
                <span className="rounded-full px-2 py-0.5" style={{ backgroundColor: secondaryBg, color: textPrimary }}>
                  范围 {effRefractRange}dp
                </span>
              </div>
            )}
          </div>
        </div>

        {/* L0-L5 Optical Glass Stack Preview (1:1 Kotlin OrangeGlassSpecs) */}
        <div>
          <div className="mb-1 flex items-center justify-between text-[11px]" style={{ color: textSecondary }}>
            <span className="font-medium">L0–L5 材质层级（与 Kotlin 真值一致）</span>
            <span className="font-mono">点选切换</span>
          </div>
          <div className={layerGridClass}>
            {GLASS_LAYERS.map((layer) => {
              const layerSpec = resolveOrangeGlassSpec(layer.level, effectiveTier, simDark)
              const layerBlur = Math.round(layerSpec.blurRadiusDp)
              const isSelected = selectedLevel === layer.level
              return (
                <button
                  key={layer.level}
                  type="button"
                  aria-pressed={isSelected}
                  onClick={() => onSelectLevel(layer.level)}
                  style={{
                    ...glassStyle(layer.level, Math.min(cornerPx, 16)),
                    border: `1px solid ${isSelected ? accent : simDark ? glassTier.rimDark : glassTier.rimLight}`,
                  }}
                  className="px-2.5 py-1.5 text-left transition-[border-radius,border-color,background-color] duration-200"
                >
                  <div className="flex items-center justify-between">
                    <span className="font-mono text-[10.5px] font-semibold" style={{ color: accent }}>
                      {layer.level}
                    </span>
                    <span className="font-mono text-[10px] tabular-nums" style={{ color: textSecondary }}>
                      {layerBlur}dp
                    </span>
                  </div>
                  <div className="mt-0.5 text-[11.5px] font-medium leading-tight" style={{ color: textPrimary }}>
                    {layer.name}
                  </div>
                  <div className="mt-0.5 text-[10px]" style={{ color: textSecondary }}>
                    {layer.role}
                  </div>
                </button>
              )
            })}
          </div>
        </div>
      </div>
    )

    if (!showDockedInspector) {
      return mainCanvas
    }

    return (
      <div className={formFactor === 'tablet' ? 'grid grid-cols-[minmax(0,1fr)_236px] gap-3' : 'grid grid-cols-[minmax(0,1fr)_206px] gap-2.5'}>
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
            selectedLevel={selectedLevel}
            glassTier={glassTier}
            cornerPx={cornerPx}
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
