import { useState } from 'react'
import { ChevronDown, Trash2 } from 'lucide-react'
import type { OverlayKind } from './SimulatorOverlays'

export function SimulatorOverlaysPanel(props: {
  simDark: boolean
  accent: string
  onAccent: string
  cardBg: string
  secondaryBg: string
  textPrimary: string
  textSecondary: string
  divider: string
  onOpenOverlay: (kind: OverlayKind) => void
  onToast: (msg: string) => void
}) {
  const { simDark, accent, onAccent, cardBg, secondaryBg, textPrimary, textSecondary, divider, onOpenOverlay, onToast } = props
  const [expandOpen, setExpandOpen] = useState(false)
  const [swipeOpen, setSwipeOpen] = useState(false)
  const [pickedTime, setPickedTime] = useState({ hour: 9, minute: 30 })

  return (
    <div className="space-y-2.5">
      <div className="rounded-[18px] p-3.5 space-y-2.5" style={{ backgroundColor: cardBg, border: `1px solid ${divider}` }}>
        <div className="flex items-center justify-between">
          <span className="text-xs" style={{ color: textSecondary }}>
            滚轮时间 · OrangeTimePicker
          </span>
          <div className="flex items-center gap-1.5 font-mono text-xs font-semibold" style={{ color: textPrimary }}>
            <button
              type="button"
              onClick={() => setPickedTime((t) => ({ ...t, hour: (t.hour + 1) % 24 }))}
              className="rounded-[8px] px-2 py-1"
              style={{ backgroundColor: secondaryBg }}
            >
              {String(pickedTime.hour).padStart(2, '0')}
            </button>
            <span>:</span>
            <button
              type="button"
              onClick={() => setPickedTime((t) => ({ ...t, minute: (t.minute + 15) % 60 }))}
              className="rounded-[8px] px-2 py-1"
              style={{ backgroundColor: secondaryBg }}
            >
              {String(pickedTime.minute).padStart(2, '0')}
            </button>
          </div>
        </div>

        <div className="overflow-hidden rounded-[12px]" style={{ backgroundColor: secondaryBg }}>
          <div className="flex items-center justify-between px-3 py-2">
            <span className="text-xs font-medium" style={{ color: textPrimary }}>
              左滑操作行 · SwipeActionRow
            </span>
            <div className="flex items-center gap-1.5">
              <button
                type="button"
                onClick={() => setSwipeOpen((v) => !v)}
                className="rounded-full px-2.5 py-0.5 text-[11px]"
                style={{ backgroundColor: cardBg, color: textSecondary }}
              >
                {swipeOpen ? '收起' : '展开动作'}
              </button>
              {swipeOpen && (
                <button
                  type="button"
                  onClick={() => {
                    setSwipeOpen(false)
                    onToast('已执行行内删除')
                  }}
                  className="inline-flex items-center gap-1 rounded-full bg-[#E53955] px-2.5 py-0.5 text-[11px] font-medium text-white"
                >
                  <Trash2 className="h-3 w-3" />
                  删除
                </button>
              )}
            </div>
          </div>
        </div>

        <div>
          <button
            type="button"
            onClick={() => setExpandOpen((v) => !v)}
            className="flex w-full items-center justify-between text-xs font-medium"
            style={{ color: textPrimary }}
          >
            <span>折叠详情卡 · OrangeExpandableCard</span>
            <ChevronDown
              className="h-4 w-4 transition-[transform] duration-150"
              style={{ transform: expandOpen ? 'rotate(180deg)' : 'rotate(0deg)', color: textSecondary }}
            />
          </button>
          {expandOpen && (
            <div className="mt-2 text-xs leading-relaxed" style={{ color: textSecondary }}>
              展开态平滑呈现额外参数与说明，收起后保持列表紧凑。
            </div>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-2">
        {[
          { kind: 'sheet' as const, label: 'L4 操作表' },
          { kind: 'dialog' as const, label: 'L4 玻璃弹窗' },
          { kind: 'bottomSheet' as const, label: '底部面板' },
          { kind: 'drawer' as const, label: '模态抽屉' },
        ].map((btn) => (
          <button
            key={btn.kind}
            type="button"
            onClick={() => onOpenOverlay(btn.kind)}
            className="rounded-full py-2.5 text-xs font-semibold transition-[opacity] duration-150 hover:opacity-90"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            {btn.label}
          </button>
        ))}
      </div>
      <button
        type="button"
        onClick={() => onOpenOverlay('loading')}
        className="w-full rounded-full py-2.5 text-xs font-semibold"
        style={{ backgroundColor: simDark ? '#24252B' : '#E5E7EE', color: textPrimary }}
      >
        唤起全局加载遮罩（LoadingOverlay）
      </button>
    </div>
  )
}
