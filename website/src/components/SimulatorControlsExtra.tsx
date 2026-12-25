import { useEffect, useState, type CSSProperties } from 'react'
import { Minus, Plus, Search, Send, Sparkles, Square, Star, X } from 'lucide-react'
import { SimulatorOverlaysPanel } from './SimulatorControlsPickers'
import { SimulatorProMedia } from './SimulatorProMedia'
import type { OverlayKind } from './SimulatorOverlays'

const CHIPS = ['全部', '液态玻璃', '折叠适配', '扩展组件']

export interface ControlsExtraProps {
  simDark: boolean
  accent: string
  onAccent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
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

export function SimulatorControlsTab(props: ControlsExtraProps) {
  const {
    simDark,
    accent,
    onAccent,
    cardBg,
    secondaryBg,
    textPrimary,
    textSecondary,
    divider,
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

  const [subTab, setSubTab] = useState<'inputs' | 'overlays' | 'media'>('inputs')
  const [searchText, setSearchText] = useState('')
  const [rating, setRating] = useState(4.5)
  const [countdown, setCountdown] = useState(0)
  const [tags, setTags] = useState<string[]>(['Compose', 'OriginOS 7', 'AGSL'])
  const [tagDraft, setTagDraft] = useState('')
  const [rangeEnd, setRangeEnd] = useState(82)

  useEffect(() => {
    if (countdown <= 0) return
    const timer = window.setTimeout(() => setCountdown((c) => c - 1), 1000)
    return () => window.clearTimeout(timer)
  }, [countdown])

  const digits = otpVal.padEnd(6, ' ').slice(0, 6).split('')

  return (
    <div className="space-y-3">
      {/* Sub-tabs */}
      <div className="grid grid-cols-3 gap-1 rounded-full p-1" style={{ backgroundColor: secondaryBg }}>
        {([
          { id: 'inputs', label: '输入与工具' },
          { id: 'overlays', label: '选择与浮层' },
          { id: 'media', label: 'AI 与媒体' },
        ] as const).map((item) => {
          const active = subTab === item.id
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => setSubTab(item.id)}
              className="rounded-full py-1.5 text-xs font-medium transition-[background-color,color] duration-150"
              style={{
                backgroundColor: active ? cardBg : 'transparent',
                color: active ? accent : textSecondary,
              }}
            >
              {item.label}
            </button>
          )
        })}
      </div>

      {subTab === 'inputs' ? (
        <>
          <div
            className="flex items-center gap-2 rounded-full px-3 py-2"
            style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}
          >
            <Search className="h-3.5 w-3.5 shrink-0" style={{ color: textSecondary }} />
            <input
              type="search"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              placeholder="搜索组件（OrangeSearchBar）"
              aria-label="模拟搜索框"
              className="min-w-0 flex-1 bg-transparent text-xs outline-none"
              style={{ color: textPrimary }}
            />
          </div>

          <div className="flex flex-wrap gap-1.5">
            {CHIPS.map((c, idx) => {
              const active = selectedChip === idx
              return (
                <button
                  key={c}
                  type="button"
                  onClick={() => onChipChange(idx)}
                  className="rounded-full px-3 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{ backgroundColor: active ? accent : secondaryBg, color: active ? onAccent : textSecondary }}
                >
                  {c}
                </button>
              )
            })}
          </div>

          <div className="rounded-[18px] p-3.5 space-y-3" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
            {/* Stepper + Countdown */}
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="inline-flex items-center gap-2 rounded-full px-2 py-1" style={{ backgroundColor: secondaryBg }}>
                <button
                  type="button"
                  aria-label="减少"
                  onClick={() => onStepperChange(Math.max(1, stepperVal - 1))}
                  className="flex h-6 w-6 items-center justify-center rounded-full"
                  style={{ backgroundColor: cardBg, color: textPrimary }}
                >
                  <Minus className="h-3 w-3" />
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
                  <Plus className="h-3 w-3" />
                </button>
              </div>

              <button
                type="button"
                disabled={countdown > 0}
                onClick={() => setCountdown(15)}
                className="rounded-full px-3 py-1.5 text-xs font-medium transition-[opacity] duration-150 disabled:opacity-55"
                style={{ backgroundColor: secondaryBg, color: accent }}
              >
                {countdown > 0 ? `${countdown}s 后重发` : '倒计时获取'}
              </button>
            </div>

            {/* RatingBar + Sliders */}
            <div className="flex items-center justify-between pt-2" style={{ borderTop: `1px solid ${divider}` }}>
              <span className="text-xs" style={{ color: textSecondary }}>
                评分 · {rating} 分
              </span>
              <div className="flex items-center gap-1">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    aria-label={`${star} 星`}
                    onClick={() => setRating(rating === star ? star - 0.5 : star)}
                    className="p-0.5"
                  >
                    <Star
                      className="h-4 w-4"
                      style={{
                        color: star <= Math.ceil(rating) ? '#E68A00' : textSecondary,
                        fill: star <= rating ? '#E68A00' : star - 0.5 === rating ? '#E68A0080' : 'transparent',
                      }}
                    />
                  </button>
                ))}
              </div>
            </div>

            <div className="pt-2" style={{ borderTop: `1px solid ${divider}` }}>
              <div className="flex items-center justify-between text-xs" style={{ color: textSecondary }}>
                <span>范围调节 · {Math.min(sliderVal, rangeEnd)}%–{Math.max(sliderVal, rangeEnd)}%</span>
                <span className="font-mono">RangeSlider</span>
              </div>
              <div className="mt-1.5 grid grid-cols-2 gap-2">
                <input
                  type="range"
                  min={10}
                  max={60}
                  value={sliderVal}
                  aria-label="范围下限"
                  onChange={(e) => onSliderChange(Number(e.target.value))}
                  className="orange-range w-full"
                  style={{ '--range-accent': accent, '--range-pct': `${Math.max(0, Math.min(100, ((sliderVal - 10) / 50) * 100))}%` } as CSSProperties}
                />
                <input
                  type="range"
                  min={61}
                  max={100}
                  value={rangeEnd}
                  aria-label="范围上限"
                  onChange={(e) => setRangeEnd(Number(e.target.value))}
                  className="orange-range w-full"
                  style={{ '--range-accent': accent, '--range-pct': `${Math.max(0, Math.min(100, ((rangeEnd - 61) / 39) * 100))}%` } as CSSProperties}
                />
              </div>
            </div>

            {/* TagInput */}
            <div className="pt-2 space-y-2" style={{ borderTop: `1px solid ${divider}` }}>
              <div className="flex flex-wrap gap-1.5">
                {tags.map((tag) => (
                  <button
                    key={tag}
                    type="button"
                    onClick={() => setTags(tags.filter((t) => t !== tag))}
                    className="inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-[11px] font-medium"
                    style={{ backgroundColor: `${accent}1A`, color: accent }}
                  >
                    {tag}
                    <X className="h-3 w-3" />
                  </button>
                ))}
              </div>
              <div className="flex items-center gap-1.5">
                <input
                  type="text"
                  value={tagDraft}
                  onChange={(e) => setTagDraft(e.target.value)}
                  placeholder="新增标签（TagInput）"
                  aria-label="标签输入"
                  className="min-w-0 flex-1 rounded-[10px] px-2.5 py-1.5 text-xs outline-none"
                  style={{ backgroundColor: secondaryBg, color: textPrimary }}
                />
                <button
                  type="button"
                  onClick={() => {
                    const clean = tagDraft.trim()
                    if (clean && !tags.includes(clean)) setTags([...tags, clean])
                    setTagDraft('')
                  }}
                  className="rounded-[10px] px-2.5 py-1.5 text-xs font-medium"
                  style={{ backgroundColor: accent, color: onAccent }}
                >
                  添加
                </button>
              </div>
            </div>

            {/* OTP + NumberPad */}
            <div className="pt-2 space-y-2" style={{ borderTop: `1px solid ${divider}` }}>
              <div className="grid grid-cols-6 gap-1.5">
                {digits.map((ch, idx) => (
                  <div
                    key={idx}
                    className="flex h-8 items-center justify-center rounded-[10px] font-mono text-xs font-semibold"
                    style={{
                      backgroundColor: secondaryBg,
                      color: textPrimary,
                      border: `1.5px solid ${idx === Math.min(5, otpVal.length) ? accent : 'transparent'}`,
                    }}
                  >
                    {ch.trim()}
                  </div>
                ))}
              </div>
              <div className="grid grid-cols-6 gap-1">
                {['1', '2', '3', '4', '5', '⌫'].map((k) => (
                  <button
                    key={k}
                    type="button"
                    onClick={() => {
                      if (k === '⌫') onOtpChange(otpVal.slice(0, -1))
                      else if (otpVal.length < 6) onOtpChange(otpVal + k)
                    }}
                    className="rounded-[8px] py-1.5 font-mono text-xs font-semibold"
                    style={{ backgroundColor: secondaryBg, color: textPrimary }}
                  >
                    {k}
                  </button>
                ))}
              </div>
            </div>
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
        </>
      ) : subTab === 'media' ? (
        <SimulatorProMedia accent={accent} simDark={simDark} />
      ) : (
        <SimulatorOverlaysPanel
          simDark={simDark}
          accent={accent}
          onAccent={onAccent}
          cardBg={cardBg}
          secondaryBg={secondaryBg}
          textPrimary={textPrimary}
          textSecondary={textSecondary}
          divider={divider}
          onOpenOverlay={onOpenOverlay}
          onToast={onToast}
        />
      )}
    </div>
  )
}
