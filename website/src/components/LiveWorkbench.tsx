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

const FORM_OPTIONS: { id: FormFactor; label: string; shortLabel: string; icon: typeof Smartphone }[] = [
  { id: 'phone', label: '直板', shortLabel: '直板', icon: Smartphone },
  { id: 'fold', label: '折叠展开', shortLabel: '折叠', icon: Tablet },
  { id: 'tablet', label: '平板横屏', shortLabel: '平板', icon: Laptop },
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
  const onAccent = simDark ? seed.onDarkAccent : seed.onAccent

  return (
    <section id="workbench" className="mx-auto max-w-6xl px-4 pt-4 pb-10 sm:px-6">
      <div className="mb-3.5 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight sm:text-3xl">Orange UI</h1>
          <p className="mt-1 text-xs text-[var(--orange-text-secondary)] sm:text-sm">
            面向手机、折叠屏与平板的 Jetpack Compose 组件库，灵感来自 OriginOS 7 与 iPhone Duo
          </p>
        </div>

        <div className="flex shrink-0 items-center gap-2">
          <a
            href="#install"
            className="rounded-full px-4 py-1.5 text-xs font-semibold transition-[opacity] duration-150 hover:opacity-90"
            style={{ backgroundColor: accent, color: onAccent }}
          >
            快速接入
          </a>
          <a
            href="#gallery"
            className="rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface)] px-4 py-1.5 text-xs font-medium text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)]"
          >
            实机截图
          </a>
        </div>
      </div>

      {/* Interactive Control Strip: 1 balanced row on lg+, compact 2-3 rows on mobile */}
      <div
        className="mb-4 flex flex-col gap-2 rounded-[20px] border border-[var(--orange-card-border)] bg-[var(--orange-surface)] px-2.5 py-2 lg:flex-row lg:flex-nowrap lg:items-center lg:justify-between lg:gap-2 lg:rounded-full lg:px-3"
        style={{ boxShadow: 'var(--orange-shadow-card)' }}
      >
        {/* Row 1 (mobile): Form Factor + Nav Style */}
        <div className="flex items-center justify-between gap-1.5 lg:justify-start lg:gap-2">
          <div className="flex shrink-0 items-center gap-0.5 rounded-full bg-[var(--orange-surface-secondary)] p-0.5">
            {FORM_OPTIONS.map((opt) => {
              const Icon = opt.icon
              const active = formFactor === opt.id
              return (
                <button
                  key={opt.id}
                  type="button"
                  onClick={() => setFormFactor(opt.id)}
                  className="inline-flex items-center gap-1 whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                  style={{
                    backgroundColor: active ? 'var(--orange-surface)' : 'transparent',
                    color: active ? accent : 'var(--orange-text-secondary)',
                  }}
                >
                  <Icon className="h-3.5 w-3.5 shrink-0" />
                  <span className="xl:hidden">{opt.shortLabel}</span>
                  <span className="hidden xl:inline">{opt.label}</span>
                </button>
              )
            })}
          </div>

          {formFactor !== 'tablet' && (
            <div className="flex shrink-0 items-center gap-0.5 rounded-full bg-[var(--orange-surface-secondary)] p-0.5">
              {([
                { id: 'duo', label: 'Duo 胶囊', short: 'Duo' },
                { id: 'classic', label: 'OS7 原版', short: 'OS7' },
              ] as const).map((item) => {
                const active = navStyle === item.id
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => setNavStyle(item.id)}
                    className="whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150"
                    style={{
                      backgroundColor: active ? 'var(--orange-surface)' : 'transparent',
                      color: active ? accent : 'var(--orange-text-secondary)',
                    }}
                  >
                    <span className="xl:hidden">{item.short}</span>
                    <span className="hidden xl:inline">{item.label}</span>
                  </button>
                )
              })}
            </div>
          )}
        </div>

        <span className="hidden h-4 w-px shrink-0 bg-[var(--orange-divider)] lg:inline-block" aria-hidden="true" />

        {/* Row 2 (mobile): Seed swatches + quick toggles */}
        <div className="flex items-center justify-between gap-2 lg:justify-center">
          <div className="flex items-center gap-3">
            <span className="hidden text-xs whitespace-nowrap text-[var(--orange-text-secondary)] xl:inline">强调色</span>
            <div className="flex items-center gap-2 px-1">
              {SEED_PRESETS.map((item) => {
                const active = item.id === seed.id
                return (
                  <button
                    key={item.id}
                    type="button"
                    title={item.name}
                    aria-label={`强调色：${item.name}`}
                    onClick={() => onSeedChange(item.id)}
                    className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full transition-[transform] duration-150 hover:scale-105"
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

          <div className="flex shrink-0 items-center gap-1.5 lg:hidden">
            <button
              type="button"
              onClick={() => onSimDarkChange(!simDark)}
              className="inline-flex items-center gap-1 whitespace-nowrap rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-2.5 py-1 text-xs font-medium text-[var(--orange-text)]"
            >
              {simDark ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
              {simDark ? '浅色' : '纯黑'}
            </button>
            {formFactor !== 'tablet' && navStyle === 'duo' && (
              <button
                type="button"
                onClick={() => setNavMinimized((v) => !v)}
                className="inline-flex items-center gap-1 whitespace-nowrap rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-2.5 py-1 text-xs font-medium"
                style={{ color: navMinimized ? accent : 'var(--orange-text)' }}
              >
                <Minimize2 className="h-3 w-3" />
                {navMinimized ? '展开' : '收纳'}
              </button>
            )}
          </div>
        </div>

        <span className="hidden h-4 w-px shrink-0 bg-[var(--orange-divider)] lg:inline-block" aria-hidden="true" />

        {/* Row 3 (mobile) / Right cluster (desktop): Glass tiers + theme + minimize */}
        <div className="flex items-center gap-1.5 lg:justify-end">
          <div className="flex flex-1 items-center gap-0.5 rounded-full bg-[var(--orange-surface-secondary)] p-0.5 lg:flex-initial">
            {GLASS_TIERS.map((tier) => {
              const active = tier.id === glassTier.id
              return (
                <button
                  key={tier.id}
                  type="button"
                  onClick={() => setTierId(tier.id)}
                  className="flex-1 whitespace-nowrap rounded-full px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150 lg:flex-initial"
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
            className="hidden shrink-0 items-center gap-1 whitespace-nowrap rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-2.5 py-1 text-xs font-medium text-[var(--orange-text)] transition-[background-color] duration-150 hover:bg-[var(--orange-surface-secondary)] lg:inline-flex"
          >
            {simDark ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
            {simDark ? '浅色' : '纯黑'}
          </button>

          {formFactor !== 'tablet' && navStyle === 'duo' && (
            <button
              type="button"
              onClick={() => setNavMinimized((v) => !v)}
              className="hidden shrink-0 items-center gap-1 whitespace-nowrap rounded-full border border-[var(--orange-card-border)] bg-[var(--orange-surface-tertiary)] px-2.5 py-1 text-xs font-medium transition-[background-color,color] duration-150 lg:inline-flex"
              style={{
                color: navMinimized ? accent : 'var(--orange-text)',
              }}
            >
              <Minimize2 className="h-3.5 w-3.5" />
              {navMinimized ? '展开' : '收纳'}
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
