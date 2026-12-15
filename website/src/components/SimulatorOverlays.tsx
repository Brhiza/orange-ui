import type { CSSProperties } from 'react'
import { X } from 'lucide-react'

interface SimulatorOverlaysProps {
  simDark: boolean
  accent: string
  glassPillStyle: CSSProperties
  toastMsg: string | null
  sheetOpen: boolean
  onCloseSheet: () => void
  onAction: (label: string) => void
}

export function SimulatorOverlays({
  simDark,
  accent,
  glassPillStyle,
  toastMsg,
  sheetOpen,
  onCloseSheet,
  onAction,
}: SimulatorOverlaysProps) {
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

      {sheetOpen && (
        <div
          className="absolute inset-0 z-40 flex items-end justify-center bg-black/38 p-3.5"
          onClick={onCloseSheet}
        >
          <div className="w-full max-w-[360px] space-y-2" onClick={(e) => e.stopPropagation()}>
            <div style={{ ...glassPillStyle, borderRadius: '24px' }} className="overflow-hidden">
              <div
                className="flex items-center justify-between px-4 py-3"
                style={{ borderBottom: `1px solid ${simDark ? 'rgba(255,255,255,0.08)' : 'rgba(15,20,35,0.08)'}` }}
              >
                <span className="text-xs font-medium" style={{ color: simDark ? '#8E93A2' : '#656976' }}>
                  L4 同窗操作表
                </span>
                <button
                  type="button"
                  aria-label="关闭操作表"
                  onClick={onCloseSheet}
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
                  onClick={() => onAction(act.label)}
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
              onClick={onCloseSheet}
              style={{ ...glassPillStyle, borderRadius: '20px', color: simDark ? '#F3F4F8' : '#15161A' }}
              className="block w-full py-3 text-center text-sm font-semibold"
            >
              取消
            </button>
          </div>
        </div>
      )}
    </>
  )
}
