import { useState } from 'react'
import { Check, Copy, Pause, Play } from 'lucide-react'

interface SimulatorProMediaProps {
  accent: string
  simDark: boolean
}

const FILTER_OPTIONS = [
  { id: 'all', label: '全部', count: 20 },
  { id: 'ai', label: 'AI 对话', count: 5 },
  { id: 'media', label: '媒体附件', count: 3 },
]

const ACCORDION_ITEMS = [
  {
    id: 'zero-m3',
    title: '零 Material 3 依赖纯自研',
    body: '全部 85+ 控件直接基于 Compose Foundation 与 Canvas 绘制，确保 G2 连续曲率圆角与 120Hz 触感响应一致。',
  },
  {
    id: 'one-adapt',
    title: '手机 · 折叠屏 · 平板一次适配',
    body: '自动感知 Compact / Medium / Expanded 三档窗口尺寸并分配单栏、4:6 双栏或常驻宽侧栏。',
  },
]

const SPEEDS = ['1.0x', '1.25x', '1.5x', '2.0x']

export function SimulatorProMedia({ accent, simDark }: SimulatorProMediaProps) {
  const [noticeVisible, setNoticeVisible] = useState(true)
  const [activeFilter, setActiveFilter] = useState('all')
  const [copiedCode, setCopiedCode] = useState(false)
  const [playing, setPlaying] = useState(true)
  const [speedIdx, setSpeedIdx] = useState(1)
  const [readMoreOpen, setReadMoreOpen] = useState(false)
  const [openAccordion, setOpenAccordion] = useState('zero-m3')

  const cardBg = simDark ? '#141418' : '#FFFFFF'
  const secondaryBg = simDark ? '#1E1E24' : '#EDEDF2'
  const textPrimary = simDark ? '#F5F5F7' : '#18181C'
  const textSecondary = simDark ? '#A0A0AC' : '#646470'
  const borderCol = simDark ? 'rgba(255,255,255,0.08)' : 'rgba(24,24,28,0.08)'

  return (
    <div className="space-y-3 text-xs">
      {noticeVisible && (
        <div
          className="flex items-center justify-between gap-2 rounded-xl px-3 py-2"
          style={{ backgroundColor: `${accent}1F` }}
        >
          <div className="flex min-w-0 items-center gap-2">
            <span
              className="shrink-0 rounded px-1.5 py-0.5 text-[10px] font-bold text-white"
              style={{ backgroundColor: accent }}
            >
              公告
            </span>
            <span className="truncate font-medium" style={{ color: textPrimary }}>
              已新增 20 个图表、AI 与媒体控件（总计 85+）
            </span>
          </div>
          <button
            type="button"
            onClick={() => setNoticeVisible(false)}
            className="shrink-0 text-[11px] font-semibold"
            style={{ color: accent }}
          >
            关闭
          </button>
        </div>
      )}

      {/* FilterBar */}
      <div className="flex gap-1.5 overflow-x-auto pb-0.5">
        {FILTER_OPTIONS.map((opt) => {
          const active = activeFilter === opt.id
          return (
            <button
              key={opt.id}
              type="button"
              onClick={() => setActiveFilter(opt.id)}
              className="shrink-0 rounded-full px-3 py-1.5 text-[11px] font-medium transition-colors duration-150"
              style={{
                backgroundColor: active ? accent : secondaryBg,
                color: active ? '#FFFFFF' : textPrimary,
              }}
            >
              {opt.label} ({opt.count})
            </button>
          )
        })}
      </div>

      {/* Chat bubbles + typing + CodeBlock */}
      <div className="space-y-2 rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="flex justify-end">
          <div
            className="max-w-[82%] rounded-2xl px-3 py-2 text-[11px] text-white"
            style={{ backgroundColor: accent }}
          >
            为折叠屏与平板生成统一 AI 对话卡片。
          </div>
        </div>
        <div className="flex flex-col items-start gap-1">
          <span className="px-1 text-[10px]" style={{ color: textSecondary }}>
            Orange AI · 06:31
          </span>
          <div
            className="max-w-[88%] rounded-2xl px-3 py-2 text-[11px]"
            style={{ backgroundColor: secondaryBg, color: textPrimary }}
          >
            已载入 OrangeChatBubble、代码块与三点流式指示器。
          </div>
        </div>

        <div
          className="inline-flex items-center gap-1.5 rounded-full px-3 py-1.5"
          style={{ backgroundColor: secondaryBg }}
        >
          <span className="h-1.5 w-1.5 rounded-full opacity-90" style={{ backgroundColor: accent }} />
          <span className="h-1.5 w-1.5 rounded-full opacity-60" style={{ backgroundColor: accent }} />
          <span className="h-1.5 w-1.5 rounded-full opacity-35" style={{ backgroundColor: accent }} />
          <span className="ml-1 text-[10px]" style={{ color: textSecondary }}>
            正在生成回复
          </span>
        </div>

        {/* CodeBlock */}
        <div className="overflow-hidden rounded-xl border" style={{ borderColor: borderCol, backgroundColor: secondaryBg }}>
          <div className="flex items-center justify-between px-3 py-1.5 text-[10px]" style={{ color: textSecondary }}>
            <span className="font-semibold">Kotlin · Compose</span>
            <button
              type="button"
              onClick={() => setCopiedCode((v) => !v)}
              className="inline-flex items-center gap-1 rounded px-1.5 py-0.5 font-semibold"
              style={{ color: copiedCode ? '#10A86B' : accent, backgroundColor: cardBg }}
            >
              {copiedCode ? <Check className="h-3 w-3" /> : <Copy className="h-3 w-3" />}
              {copiedCode ? '已复制' : '复制'}
            </button>
          </div>
          <pre className="overflow-x-auto px-3 py-2 font-mono text-[10px]" style={{ color: textPrimary }}>
            {`OrangeChatBubble(text = reply, isOutgoing = false)`}
          </pre>
        </div>
      </div>

      {/* Audio bar & FileTile */}
      <div className="flex items-center gap-2.5 rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <button
          type="button"
          onClick={() => setPlaying((p) => !p)}
          aria-label={playing ? '暂停' : '播放'}
          className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full text-white"
          style={{ backgroundColor: accent }}
        >
          {playing ? <Pause className="h-3.5 w-3.5" /> : <Play className="h-3.5 w-3.5" />}
        </button>
        <div className="min-w-0 flex-1">
          <div className="flex items-center justify-between text-[11px]">
            <span className="truncate font-medium" style={{ color: textPrimary }}>
              OriginOS 7 触控设计录播.m4a
            </span>
            <span className="shrink-0 pl-2 text-[10px]" style={{ color: textSecondary }}>
              02:14 / 03:30
            </span>
          </div>
          <div className="mt-1.5 h-1.5 overflow-hidden rounded-full" style={{ backgroundColor: secondaryBg }}>
            <div className="h-full w-2/3 rounded-full" style={{ backgroundColor: accent }} />
          </div>
        </div>
        <button
          type="button"
          onClick={() => setSpeedIdx((i) => (i + 1) % SPEEDS.length)}
          className="shrink-0 rounded-lg px-2 py-1 text-[10px] font-semibold"
          style={{ backgroundColor: secondaryBg, color: textPrimary }}
        >
          {SPEEDS[speedIdx]}
        </button>
      </div>

      {/* FileTile + ReadMore + Accordion */}
      <div className="space-y-2 rounded-2xl p-3" style={{ backgroundColor: cardBg }}>
        <div className="flex items-center gap-2.5">
          <span
            className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg text-[10px] font-bold"
            style={{ backgroundColor: `${accent}20`, color: accent }}
          >
            AAR
          </span>
          <div className="min-w-0 flex-1">
            <div className="truncate font-medium" style={{ color: textPrimary }}>
              orange-ui-1.1.0-release.aar
            </div>
            <div className="text-[10px]" style={{ color: textSecondary }}>
              3.8 MB · Compose Strong Skipping
            </div>
          </div>
        </div>
        <p className="text-[11px] leading-relaxed" style={{ color: textSecondary }}>
          {readMoreOpen
            ? 'Orange UI 融合 OriginOS 7 G2 连续曲率、AGSL 实时折射玻璃与 iPhone Duo 悬浮热区导航，全模块 100% Compose 可跳过编译。'
            : 'Orange UI 融合 OriginOS 7 G2 连续曲率与 iPhone Duo 悬浮热区导航…'}
          <button
            type="button"
            onClick={() => setReadMoreOpen((o) => !o)}
            className="ml-1 font-semibold"
            style={{ color: accent }}
          >
            {readMoreOpen ? '收起' : '展开全文'}
          </button>
        </p>
      </div>

      <div className="overflow-hidden rounded-2xl" style={{ backgroundColor: cardBg }}>
        {ACCORDION_ITEMS.map((item, idx) => {
          const open = openAccordion === item.id
          return (
            <div key={item.id} style={idx > 0 ? { borderTop: `1px solid ${borderCol}` } : undefined}>
              <button
                type="button"
                onClick={() => setOpenAccordion(open ? '' : item.id)}
                className="flex w-full items-center justify-between px-3 py-2.5 text-left"
              >
                <span className="font-medium" style={{ color: textPrimary }}>
                  {item.title}
                </span>
                <span className="text-[11px] font-semibold" style={{ color: accent }}>
                  {open ? '收起' : '展开'}
                </span>
              </button>
              {open && (
                <div className="px-3 pb-2.5 text-[11px] leading-relaxed" style={{ color: textSecondary }}>
                  {item.body}
                </div>
              )}
            </div>
          )
        })}
      </div>
    </div>
  )
}
