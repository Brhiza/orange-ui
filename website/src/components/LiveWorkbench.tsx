import { useState } from 'react'
import { Check, Laptop, Minimize2, Moon, Smartphone, Sun, Tablet } from 'lucide-react'
import { GLASS_TIERS, SEED_PRESETS, type GlassTierSpec } from '../data/themeAndMedia'
import { DeviceSimulator } from './DeviceSimulator'
import type { NavStyleMode } from './SimulatorNavBars'
import type { FormFactor } from './SimulatorTabs'

interface LiveWorkbenchProps {
  simDark: boolean
  onSimDarkChange: (v: boolean) => void
  selectedSeedId: string
  onSeedChange: (id: string) => void
}

const FORM_OPTIONS: { id: FormFactor; label: string; icon: typeof Smartphone }[] = [
  { id: 'phone', label: '直板手机', icon: Smartphone },
  { id: 'fold', label: '折叠屏展开', icon: Tablet },
  { id: 'tablet', label: '平板横屏', icon: Laptop },
]

export function LiveWorkbench({
  simDark,
  onSimDarkChange,
  selectedSeedId,
  onSeedChange,
}: LiveWorkbenchProps) {
  const [formFactor, setFormFactor] = useState<FormFactor>('phone')
  const [navStyle, setNavStyle] = useState<NavStyleMode>('duo')
  const [tierId, setTierId] = useState<GlassTierSpec['id']>('NATURAL')
  const [navMinimized, setNavMinimized] = useState(false)

  const seed = SEED_PRESETS.find((s) => s.id === selectedSeedId) ?? SEED_PRESETS[0]
  const glassTier = GLASS_TIERS.find((t) => t.id === tierId) ?? GLASS_TIERS[1]
  const accent = simDark ? seed.darkHex : seed.hex

  return (
    <section id="workbench" className="mx-auto max-w-6xl px-4 pt-6 pb-12 sm:px-6">
      <div className="mb-6 flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h1 className="text-3xl font-semibold tracking-tight sm:text-4xl">Orange UI</h1>
          <p className="mt-2 text-sm text-[var(--orange-text-secondary)]">
            面向手机、折叠屏与平板的 Jetpack Compose 组件库，灵感来自 OriginOS 7 与 iPhone Duo
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <a
            href="#install"
            className="rounded-full px-4 py-2 text-xs font-semibold text-white transition-[opacity] duration-150 hover:opacity-90"
            style={{ backgroundColor: accent }}
          >
            快速接入
          </a>
          <a
            href="#gallery"
            className="rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] px-4 py-2 text-xs font-medium text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)]"
          >
            实机截图
          </a>
        </div>
      </div>

      {/* Interactive Control Strip */}
      <div
        className="mb-6 flex flex-wrap items-center justify-between gap-3 rounded-[22px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] px-4 py-3"
        style={{ boxShadow: 'var(--orange-shadow-card)' }}
      >
        <div className="flex flex-wrap items-center gap-2">
          <div className="flex flex-wrap items-center gap-1 rounded-full bg-[var(--orange-surface-secondary)] p-1">
            {FORM_OPTIONS.map((opt) => {
              const Icon = opt.icon
              const active = formFactor === opt.id
              return (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => setFormFactor(opt.id)}
                  className="inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{
                    backgroundColor: active ? 'var(--orange-surface)' : 'transparent',
                    color: active ? accent : 'var(--orange-text-secondary)',
                  }}
                >
                  <Icon className="h-3.5 w-3.5" />
                  {opt.label}
                </button>
              )
            })}
          </div>

          {formFactor !== 'tablet' && (
            <div className="flex items-center gap-1 rounded-full bg-[var(--orange-surface-secondary)] p-1">
              {([
                { id: 'duo', label: 'Duo 胶囊' },
                { id: 'classic', label: 'OS7 原版' },
              ] as const).map((item) => {
                const active = navStyle === item.id
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setNavStyle(item.id)}
                    className="rounded-full px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                    style={{
                      backgroundColor: active ? 'var(--orange-surface)' : 'transparent',
                      color: active ? accent : 'var(--orange-text-secondary)',
                    }}
                  >
                    {item.label}
                  </button>
                )
              })}
            </div>
          )}
        </div>

        <div className="flex items-center gap-2">
          <span className="text-xs text-[var(--orange-text-secondary)]">强调色</span>
          <div className="flex items-center gap-1.5">
            {SEED_PRESETS.map((item) => {
              const active = item.id === seed.id
              return (
                <button
                  key={item.id}
                  type="button"
                  title={item.name}
                  aria-label={`强调色：${item.name}`}
                  onClick={() => onSeedChange(item.id)}
                  className="flex h-6 w-6 items-center justify-center rounded-full transition-[transform] duration-150 hover:scale-105"
                  style={{
                    backgroundColor: item.hex,
                    boxShadow: active ? `0 0 0 2px var(--orange-surface), 0 0 0 3.5px ${item.hex}` : 'none',
                  }}
                >
                  {active && <Check className="h-3 w-3 text-white" />}
                </button>
              )
            })}
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="flex items-center gap-1 rounded-full bg-[var(--orange-surface-secondary)] p-1">
            {GLASS_TIERS.map((tier) => {
              const active = tier.id === glassTier.id
              return (
                <button
                  key={tier.id}
                  type="button"
                  onClick={() => setTierId(tier.id)}
                  className="rounded-full px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{
                    backgroundColor: active ? 'var(--orange-surface)' : 'transparent',
                    color: active ? accent : 'var(--orange-text-secondary)',
                  }}
                >
                  {tier.name}
                </button>
              )
            })}
          </div>

          <button
            type="button"
            onClick={() => onSimDarkChange(!simDark)}
            className="inline-flex items-center gap-1.5 rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-3 py-1.5 text-xs font-medium text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)]"
          >
            {simDark ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
            {simDark ? '浅色' : '纯黑 OLED'}
          </button>

          {formFactor !== 'tablet' && navStyle === 'duo' && (
            <button
              type="button"
              onClick={() => setNavMinimized((v) => !v)}
              className="inline-flex items-center gap-1.5 rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-3 py-1.5 text-xs font-medium transition-[background-color,color] duration-150"
              style={{
                color: navMinimized ? accent : 'var(--orange-text)',
              }}
            >
              <Minimize2 className="h-3.5 w-3.5" />
              {navMinimized ? '展开导航' : '收纳导航'}
            </button>
          )}
        </div>
      </div>

      <DeviceSimulator
        formFactor={formFactor}
        navStyle={navStyle}
        simDark={simDark}
        onSimDarkChange={onSimDarkChange}
        seed={seed}
        onSeedChange={onSeedChange}
        glassTier={glassTier}
        onTierChange={setTierId}
        navMinimized={navMinimized}
        onNavMinimizedChange={setNavMinimized}
      />
    </section>
  )
}
