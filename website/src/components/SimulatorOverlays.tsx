import type { CSSProperties } from 'react'
import { Loader2, X } from 'lucide-react'

export type OverlayKind = 'sheet' | 'dialog' | 'bottomSheet' | 'drawer' | 'loading' | null

interface SimulatorOverlaysProps {
  simDark: boolean
  accent: string
  onAccent: string
  glassPillStyle: CSSProperties
  toastMsg: string | null
  activeOverlay: OverlayKind
  onCloseOverlay: () => void
  onAction: (label: string) => void
}

export function SimulatorOverlays({
  simDark,
  accent,
  onAccent,
  glassPillStyle,
  toastMsg,
  activeOverlay,
  onCloseOverlay,
  onAction,
}: SimulatorOverlaysProps) {
  const primaryText = simDark ? '#F3F4F8' : '#15161A'
  const secondaryText = simDark ? '#8E93A2' : '#656976'
  const hairline = simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'

  return (
    <>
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

      {activeOverlay === 'sheet' && (
        <div className="absolute inset-0 z-40 flex items-end justify-center bg-black/38 p-3.5" onClick={onCloseOverlay}>
          <div className="w-full max-w-[360px] space-y-2" onClick={(e) => e.stopPropagation()}>
            <div style={{ ...glassPillStyle, borderRadius: '24px' }} className="overflow-hidden">
              <div className="flex items-center justify-between px-4 py-3" style={{ borderBottom: `1px solid ${hairline}` }}>
                <span className="text-xs font-medium" style={{ color: secondaryText }}>
                  L4 同窗操作表
                </span>
                <button type="button" aria-label="关闭操作表" onClick={onCloseOverlay} style={{ color: secondaryText }}>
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
                  onClick={() => onAction(act.label)}
                  className="block w-full py-3 text-center text-sm font-medium"
                  style={{
                    color: act.danger ? '#E53955' : accent,
                    borderTop: idx > 0 ? `1px solid ${hairline}` : 'none',
                  }}
                >
                  {act.label}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={onCloseOverlay}
              style={{ ...glassPillStyle, borderRadius: '20px', color: primaryText }}
              className="block w-full py-3 text-center text-sm font-semibold"
            >
              取消
            </button>
          </div>
        </div>
      )}

      {activeOverlay === 'dialog' && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-black/38 p-4" onClick={onCloseOverlay}>
          <div
            style={{ ...glassPillStyle, borderRadius: '26px' }}
            className="w-full max-w-[320px] p-5"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="text-base font-semibold" style={{ color: primaryText }}>
              同步主题参数
            </div>
            <p className="mt-1.5 text-xs leading-relaxed" style={{ color: secondaryText }}>
              将当前种子色与 AGSL 液态玻璃折射参数应用到工程配置。
            </p>
            <div className="mt-4 flex gap-2">
              <button
                type="button"
                onClick={onCloseOverlay}
                className="flex-1 rounded-full py-2 text-xs font-medium"
                style={{ backgroundColor: simDark ? '#25262C' : '#E7E9F0', color: primaryText }}
              >
                取消
              </button>
              <button
                type="button"
                onClick={() => onAction('确认应用参数')}
                className="flex-1 rounded-full py-2 text-xs font-semibold"
                style={{ backgroundColor: accent, color: onAccent }}
              >
                确定
              </button>
            </div>
          </div>
        </div>
      )}

      {activeOverlay === 'bottomSheet' && (
        <div className="absolute inset-0 z-40 flex items-end justify-center bg-black/38" onClick={onCloseOverlay}>
          <div
            style={{ ...glassPillStyle, borderRadius: '26px 26px 0 0' }}
            className="w-full max-w-[440px] p-5"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="mx-auto mb-3 h-1 w-9 rounded-full" style={{ backgroundColor: hairline }} />
            <div className="text-sm font-semibold" style={{ color: primaryText }}>
              底部玻璃面板 · OrangeBottomSheet
            </div>
            <p className="mt-1 text-xs" style={{ color: secondaryText }}>
              支持手指下拉阻尼关闭、阈值震动与大屏居中限宽。
            </p>
            <button
              type="button"
              onClick={onCloseOverlay}
              className="mt-4 w-full rounded-full py-2.5 text-xs font-semibold"
              style={{ backgroundColor: accent, color: onAccent }}
            >
              完成关闭
            </button>
          </div>
        </div>
      )}

      {activeOverlay === 'drawer' && (
        <div className="absolute inset-0 z-40 flex justify-start bg-black/38" onClick={onCloseOverlay}>
          <div
            style={{ ...glassPillStyle, borderRadius: '0 24px 24px 0' }}
            className="h-full w-60 p-4 flex flex-col justify-between"
            onClick={(e) => e.stopPropagation()}
          >
            <div>
              <div className="text-sm font-semibold" style={{ color: primaryText }}>
                模态抽屉 · ModalDrawer
              </div>
              <div className="mt-3 space-y-1.5 text-xs">
                {['组件总览', '样式预设', '渲染报告'].map((item) => (
                  <button
                    key={item}
                    type="button"
                    onClick={() => onAction(item)}
                    className="block w-full rounded-[12px] px-3 py-2 text-left"
                    style={{ backgroundColor: simDark ? 'rgba(255,255,255,0.06)' : 'rgba(0,0,0,0.04)', color: primaryText }}
                  >
                    {item}
                  </button>
                ))}
              </div>
            </div>
            <button type="button" onClick={onCloseOverlay} className="rounded-full py-2 text-xs" style={{ color: accent }}>
              关闭抽屉
            </button>
          </div>
        </div>
      )}

      {activeOverlay === 'loading' && (
        <div className="absolute inset-0 z-40 flex items-center justify-center bg-black/38 p-4" onClick={onCloseOverlay}>
          <div
            style={{ ...glassPillStyle, borderRadius: '24px' }}
            className="flex w-48 flex-col items-center p-5 text-center"
            onClick={(e) => e.stopPropagation()}
          >
            <Loader2 className="h-7 w-7 animate-spin" style={{ color: accent }} />
            <div className="mt-3 text-xs font-medium" style={{ color: primaryText }}>
              正在校验状态…
            </div>
            <button
              type="button"
              onClick={onCloseOverlay}
              className="mt-3 rounded-full px-4 py-1 text-xs"
              style={{ backgroundColor: simDark ? '#25262C' : '#E7E9F0', color: primaryText }}
            >
              取消
            </button>
          </div>
        </div>
      )}
    </>
  )
}
