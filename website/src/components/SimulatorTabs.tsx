import type { CSSProperties } from 'react'
import { Minus, Plus, Send, Sparkles, Square } from 'lucide-react'
import type { GlassTierSpec, SeedPreset } from '../data/themeAndMedia'
import { SimulatorListTab, SimulatorSettingsTab } from './SimulatorSettingsList'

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
  onOpenSheet: () => void
  onToast: (msg: string) => void
}

const CHIPS = ['全部', '液态玻璃', '折叠适配', '设置项']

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
    onOpenSheet,
    onToast,
  } = props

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

        <div className={formFactor === 'phone' ? 'space-y-2.5' : 'grid grid-cols-2 gap-2.5'}>
          <div style={glassStyle(-0.08)} className="p-3.5">
            <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
              L1 工具栏与胶囊层
            </div>
            <div className="mt-1 text-xs" style={{ color: textSecondary }}>
              模糊 {glassTier.blurPx}dp · 饱和 {glassTier.saturate}x · 实时同窗采样
            </div>
          </div>
          <div style={glassStyle(0.1)} className="p-3.5">
            <div className="text-[13px] font-semibold" style={{ color: textPrimary }}>
              L4 浮层与操作菜单
            </div>
            <div className="mt-1 text-xs" style={{ color: textSecondary }}>
              内发光双描边 · 零背景字色污染
            </div>
          </div>
        </div>
      </div>
    )
  }

  if (tab === 'controls') {
    const digits = otpVal.padEnd(6, ' ').slice(0, 6).split('')
    return (
      <div className="space-y-3">
        <div className="flex flex-wrap gap-1.5">
          {CHIPS.map((c, idx) => {
            const active = selectedChip === idx
            return (
              <button
                key={c}
                type="button"
                onClick={() => onChipChange(idx)}
                className="rounded-full px-3 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                style={{
                  backgroundColor: active ? accent : secondaryBg,
                  color: active ? onAccent : textSecondary,
                }}
              >
                {c}
              </button>
            )
          })}
        </div>

        <div className="rounded-[18px] p-3.5" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
          <div className="flex items-center justify-between">
            <span className="text-[13px] font-medium" style={{ color: textPrimary }}>
              微调步进器
            </span>
            <div className="inline-flex items-center gap-2 rounded-full px-2 py-1" style={{ backgroundColor: secondaryBg }}>
              <button
                type="button"
                aria-label="减少"
                onClick={() => onStepperChange(Math.max(1, stepperVal - 1))}
                className="flex h-6 w-6 items-center justify-center rounded-full"
                style={{ backgroundColor: cardBg, color: textPrimary }}
              >
                <Minus className="h-3.5 w-3.5" />
              </button>
              <span className="min-w-5 text-center font-mono text-xs font-semibold" style={{ color: textPrimary }}>
                {stepperVal}
              </span>
              <button
                type="button"
                aria-label="增加"
                onClick={() => onStepperChange(Math.min(12, stepperVal + 1))}
                className="flex h-6 w-6 items-center justify-center rounded-full"
                style={{ backgroundColor: cardBg, color: textPrimary }}
              >
                <Plus className="h-3.5 w-3.5" />
              </button>
            </div>
          </div>

          <div className="mt-3 pt-3" style={{ borderTop: `1px solid ${divider}` }}>
            <div className="flex items-center justify-between text-xs" style={{ color: textSecondary }}>
              <span>响应阈值</span>
              <span className="font-mono">{sliderVal}%</span>
            </div>
            <input
              type="range"
              min={10}
              max={100}
              value={sliderVal}
              aria-label="响应阈值"
              onChange={(e) => onSliderChange(Number(e.target.value))}
              className="mt-1.5 w-full cursor-pointer"
              style={{ accentColor: accent }}
            />
          </div>

          <div className="mt-3 pt-3" style={{ borderTop: `1px solid ${divider}` }}>
            <div className="flex items-center justify-between text-xs" style={{ color: textSecondary }}>
              <span>6 位安全验证码</span>
              <span className="font-mono">OrangeOtpField</span>
            </div>
            <label className="relative mt-2 block cursor-text">
              <input
                type="text"
                inputMode="numeric"
                maxLength={6}
                value={otpVal}
                aria-label="安全验证码"
                onChange={(e) => onOtpChange(e.target.value.replace(/\D/g, '').slice(0, 6))}
                className="absolute inset-0 h-full w-full opacity-0"
              />
              <div className="grid grid-cols-6 gap-1.5">
                {digits.map((ch, idx) => {
                  const focused = idx === Math.min(5, otpVal.length)
                  return (
                    <div
                      key={idx}
                      className="flex h-9 items-center justify-center rounded-[10px] font-mono text-sm font-semibold"
                      style={{
                        backgroundColor: secondaryBg,
                        color: textPrimary,
                        border: `1.5px solid ${focused ? accent : 'transparent'}`,
                      }}
                    >
                      {ch.trim()}
                    </div>
                  )
                })}
              </div>
            </label>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={onOpenSheet}
            className="flex-1 rounded-full py-2.5 text-xs font-semibold transition-[opacity] duration-150 hover:opacity-90"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            唤起 L4 操作表
          </button>
        </div>

        <div
          className="flex items-center gap-2 rounded-full px-3 py-1.5"
          style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
        >
          <Sparkles className="h-3.5 w-3.5 shrink-0" style={{ color: accent }} />
          <input
            type="text"
            value={composerText}
            onChange={(e) => onComposerTextChange(e.target.value)}
            placeholder="AI 对话输入底栏"
            aria-label="AI 对话输入"
            className="min-w-0 flex-1 bg-transparent text-xs outline-none"
            style={{ color: textPrimary }}
          />
          <button
            type="button"
            aria-label={isGenerating ? '停止生成' : '发送消息'}
            onClick={() => {
              onToggleGenerate()
              onToast(isGenerating ? '已停止流式输出' : '已发送至对话底栏')
            }}
            className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            {isGenerating ? <Square className="h-3 w-3" /> : <Send className="h-3 w-3" />}
          </button>
        </div>
      </div>
    )
  }

  const shared = { formFactor, simDark, seed, accent, cardBg, secondaryBg, textPrimary, textSecondary, divider }
  if (tab === 'list') {
    return <SimulatorListTab {...shared} onToast={onToast} />
  }

  return (
    <SimulatorSettingsTab
      {...shared}
      touchLight={touchLight}
      autoMinimize={autoMinimize}
      onSimDarkChange={onSimDarkChange}
      onTouchLightChange={onTouchLightChange}
      onAutoMinimizeChange={onAutoMinimizeChange}
      onSeedChange={onSeedChange}
    />
  )
}
