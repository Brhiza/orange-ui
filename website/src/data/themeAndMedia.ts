export interface SeedPreset {
  id: string
  name: string
  hex: string
  darkHex: string
  onAccent: string
  onDarkAccent: string
  tintLight: string
  tintDark: string
}

export const SEED_PRESETS: SeedPreset[] = [
  {
    id: 'tangerine',
    name: '橘子橙',
    hex: '#FF6A1A',
    darkHex: '#FF7D38',
    onAccent: '#FFFFFF',
    onDarkAccent: '#140800',
    tintLight: 'rgba(255, 106, 26, 0.11)',
    tintDark: 'rgba(255, 125, 56, 0.16)',
  },
  {
    id: 'origin-blue',
    name: 'OriginOS 蓝',
    hex: '#0066EE',
    darkHex: '#1C6FE6',
    onAccent: '#FFFFFF',
    onDarkAccent: '#FFFFFF',
    tintLight: 'rgba(0, 102, 238, 0.1)',
    tintDark: 'rgba(28, 111, 230, 0.15)',
  },
  {
    id: 'crimson',
    name: '绯红',
    hex: '#E53955',
    darkHex: '#FF5A73',
    onAccent: '#FFFFFF',
    onDarkAccent: '#FFFFFF',
    tintLight: 'rgba(229, 57, 85, 0.1)',
    tintDark: 'rgba(255, 90, 115, 0.15)',
  },
  {
    id: 'emerald',
    name: '翠绿',
    hex: '#10A86B',
    darkHex: '#25C483',
    onAccent: '#FFFFFF',
    onDarkAccent: '#03170E',
    tintLight: 'rgba(16, 168, 107, 0.1)',
    tintDark: 'rgba(37, 196, 131, 0.15)',
  },
  {
    id: 'amber',
    name: '琥珀',
    hex: '#E68A00',
    darkHex: '#FFA11A',
    onAccent: '#FFFFFF',
    onDarkAccent: '#1F1100',
    tintLight: 'rgba(230, 138, 0, 0.1)',
    tintDark: 'rgba(255, 161, 26, 0.15)',
  },
  {
    id: 'titanium',
    name: '钛灰',
    hex: '#5E6878',
    darkHex: '#8C97A8',
    onAccent: '#FFFFFF',
    onDarkAccent: '#0D1014',
    tintLight: 'rgba(94, 104, 120, 0.1)',
    tintDark: 'rgba(140, 151, 168, 0.15)',
  },
]

export type GlassLevelId = 'L0' | 'L1' | 'L2' | 'L3' | 'L4' | 'L5'
export type GlassTierId = 'REAL' | 'NATURAL' | 'SOFT' | 'OFF'

/**
 * 与 `OrangeSpacing.kt` / `OrangeNavigationRail.kt` / `OrangeClassicNav.kt` /
 * `OrangePermanentSidebar.kt` / `OrangeWindowInfo.kt` 一一对应的布局真值。
 */
export const ORANGE_LAYOUT_SPECS = {
  floatingBarHeightDp: 54,
  duoRailWidthDp: 84,
  duoCompactRailWidthDp: 58,
  classicRailWidthDp: 80,
  permanentSidebarWidthDp: 224,
  formMaxWidthDp: 560,
  readingMaxWidthLandscapeDp: 640,
  readingMaxWidthFoldDp: 680,
  readingMaxWidthTabletDp: 720,
  twoPaneMaxMasterWidthDp: 360,
  sidePanelMaxWidthPhoneDp: 320,
  sidePanelMaxWidthFoldDp: 360,
  sidePanelMaxWidthTabletDp: 400,
  actionSheetMaxWidthFoldDp: 420,
} as const

export interface ResolvedOrangeGlassSpec {
  level: GlassLevelId
  tier: GlassTierId
  isDark: boolean
  blurRadiusNormalized: number
  blurRadiusDp: number
  refractionRangeDp: number
  refractionIntensity: number
  saturationBoost: number
  mask1Hex: string
  mask1Alpha: number
  mask2Alpha: number
  innerLightIntensity: number
  innerLightStrokeWidthPx: number
}

interface RawGlassPreset {
  blurNorm: number
  sat: number
  refractRangeDp: number
  refractIntensity: number
  m1Hex: string
  m1Alpha: number
  m2Alpha: number
  lightIntensity: number
}

const MAX_BLUR_DP = 48

function clamp(v: number, min: number, max: number): number {
  return Math.min(max, Math.max(min, v))
}

/**
 * 1:1 镜像 `orange-glass/src/main/kotlin/com/orange/glass/OrangeGlassSpecs.kt`。
 */
const ORANGE_GLASS_TABLE: Record<`${GlassLevelId}:${'REAL' | 'NATURAL'}:${'light' | 'dark'}`, RawGlassPreset> = {
  // L0
  'L0:REAL:light': { blurNorm: 0.005, sat: 0, refractRangeDp: 32, refractIntensity: 50, m1Hex: '#FFFFFF', m1Alpha: 0.07, m2Alpha: 0.12, lightIntensity: 0.64 },
  'L0:NATURAL:light': { blurNorm: 0.04, sat: 0, refractRangeDp: 48, refractIntensity: 50, m1Hex: '#FFFFFF', m1Alpha: 0.1, m2Alpha: 0.12, lightIntensity: 0.32 },
  'L0:REAL:dark': { blurNorm: 0.005, sat: 20, refractRangeDp: 32, refractIntensity: 50, m1Hex: '#000000', m1Alpha: 0.16, m2Alpha: 0.08, lightIntensity: 0.64 },
  'L0:NATURAL:dark': { blurNorm: 0.04, sat: 20, refractRangeDp: 32, refractIntensity: 50, m1Hex: '#000000', m1Alpha: 0.3, m2Alpha: 0.08, lightIntensity: 0.64 },
  // L1 (Toolbar / Search / BottomNav / FAB)
  'L1:REAL:light': { blurNorm: 0.058, sat: 24, refractRangeDp: 28, refractIntensity: 96, m1Hex: '#FBFBFC', m1Alpha: 0.72, m2Alpha: 0.02, lightIntensity: 0.42 },
  'L1:NATURAL:light': { blurNorm: 0.088, sat: 24, refractRangeDp: 28, refractIntensity: 96, m1Hex: '#FBFBFC', m1Alpha: 0.78, m2Alpha: 0.02, lightIntensity: 0.42 },
  'L1:REAL:dark': { blurNorm: 0.058, sat: 20, refractRangeDp: 28, refractIntensity: 96, m1Hex: '#18181C', m1Alpha: 0.74, m2Alpha: 0.05, lightIntensity: 0.34 },
  'L1:NATURAL:dark': { blurNorm: 0.088, sat: 20, refractRangeDp: 28, refractIntensity: 96, m1Hex: '#18181C', m1Alpha: 0.78, m2Alpha: 0.05, lightIntensity: 0.34 },
  // L2 (Panels)
  'L2:REAL:light': { blurNorm: 0.11, sat: 20, refractRangeDp: 56, refractIntensity: 160, m1Hex: '#F2F2F2', m1Alpha: 0.16, m2Alpha: 0.16, lightIntensity: 0.48 },
  'L2:NATURAL:light': { blurNorm: 0.21, sat: 20, refractRangeDp: 48, refractIntensity: 170, m1Hex: '#F2F2F2', m1Alpha: 0.18, m2Alpha: 0.4, lightIntensity: 0.24 },
  'L2:REAL:dark': { blurNorm: 0.11, sat: 20, refractRangeDp: 56, refractIntensity: 160, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.4, lightIntensity: 0.48 },
  'L2:NATURAL:dark': { blurNorm: 0.21, sat: 20, refractRangeDp: 48, refractIntensity: 170, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.4, lightIntensity: 0.24 },
  // L3 (Dark-tinted Overlay)
  'L3:REAL:light': { blurNorm: 0.15, sat: 18, refractRangeDp: 52, refractIntensity: 100, m1Hex: '#F2F2F5', m1Alpha: 0.26, m2Alpha: 0.18, lightIntensity: 0.48 },
  'L3:NATURAL:light': { blurNorm: 0.25, sat: 24, refractRangeDp: 47, refractIntensity: 142, m1Hex: '#F2F2F5', m1Alpha: 0.3, m2Alpha: 0.22, lightIntensity: 0.3 },
  'L3:REAL:dark': { blurNorm: 0.15, sat: 0, refractRangeDp: 60, refractIntensity: 120, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.5, lightIntensity: 0.4 },
  'L3:NATURAL:dark': { blurNorm: 0.25, sat: 30, refractRangeDp: 47, refractIntensity: 142, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.4, lightIntensity: 0.24 },
  // L4 (Dialogs / Sheets / Menus)
  'L4:REAL:light': { blurNorm: 0.46, sat: 8, refractRangeDp: 18, refractIntensity: 24, m1Hex: '#FAFBFD', m1Alpha: 0.95, m2Alpha: 0.06, lightIntensity: 0.26 },
  'L4:NATURAL:light': { blurNorm: 0.56, sat: 8, refractRangeDp: 22, refractIntensity: 28, m1Hex: '#FAFBFD', m1Alpha: 0.97, m2Alpha: 0.06, lightIntensity: 0.28 },
  'L4:REAL:dark': { blurNorm: 0.46, sat: 10, refractRangeDp: 18, refractIntensity: 24, m1Hex: '#1B1C21', m1Alpha: 0.95, m2Alpha: 0.14, lightIntensity: 0.24 },
  'L4:NATURAL:dark': { blurNorm: 0.56, sat: 10, refractRangeDp: 22, refractIntensity: 28, m1Hex: '#1B1C21', m1Alpha: 0.97, m2Alpha: 0.14, lightIntensity: 0.26 },
  // L5 (Compact Floating)
  'L5:REAL:light': { blurNorm: 0.11, sat: 32, refractRangeDp: 30, refractIntensity: 160, m1Hex: '#F2F2F2', m1Alpha: 0.16, m2Alpha: 0.16, lightIntensity: 0.48 },
  'L5:NATURAL:light': { blurNorm: 0.15, sat: 32, refractRangeDp: 48, refractIntensity: 170, m1Hex: '#F2F2F2', m1Alpha: 0.18, m2Alpha: 0.4, lightIntensity: 0.24 },
  'L5:REAL:dark': { blurNorm: 0.11, sat: 32, refractRangeDp: 30, refractIntensity: 160, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.45, lightIntensity: 0.4 },
  'L5:NATURAL:dark': { blurNorm: 0.15, sat: 32, refractRangeDp: 48, refractIntensity: 170, m1Hex: '#CCCCCC', m1Alpha: 0.1, m2Alpha: 0.45, lightIntensity: 0.24 },
}

const SOFT_BLUR_NORM: Record<GlassLevelId, number> = {
  L0: 0.25,
  L1: 0.38,
  L2: 0.45,
  L3: 0.55,
  L4: 0.75,
  L5: 0.4,
}

export function resolveOrangeGlassSpec(
  level: GlassLevelId,
  tier: GlassTierId,
  isDark: boolean,
): ResolvedOrangeGlassSpec {
  if (tier === 'OFF') {
    return {
      level,
      tier,
      isDark,
      blurRadiusNormalized: 0,
      blurRadiusDp: 0,
      refractionRangeDp: 0,
      refractionIntensity: 0,
      saturationBoost: 0,
      mask1Hex: isDark ? '#242426' : '#F7F7FA',
      mask1Alpha: 0.94,
      mask2Alpha: 0,
      innerLightIntensity: 0.08,
      innerLightStrokeWidthPx: 2,
    }
  }

  if (tier === 'SOFT') {
    const blurNorm = SOFT_BLUR_NORM[level]
    return {
      level,
      tier,
      isDark,
      blurRadiusNormalized: blurNorm,
      blurRadiusDp: clamp(blurNorm * MAX_BLUR_DP, 8, 44),
      refractionRangeDp: 0,
      refractionIntensity: 0,
      saturationBoost: isDark ? 15 : 35,
      mask1Hex: isDark ? '#141416' : '#F6F6F9',
      mask1Alpha: level === 'L4' ? 0.92 : 0.62,
      mask2Alpha: isDark ? 0.14 : 0.1,
      innerLightIntensity: isDark ? 0.16 : 0.28,
      innerLightStrokeWidthPx: 3,
    }
  }

  const raw = ORANGE_GLASS_TABLE[`${level}:${tier}:${isDark ? 'dark' : 'light'}`]
  return {
    level,
    tier,
    isDark,
    blurRadiusNormalized: raw.blurNorm,
    blurRadiusDp: clamp(raw.blurNorm * MAX_BLUR_DP + 6, 6, 44),
    refractionRangeDp: raw.refractRangeDp,
    refractionIntensity: raw.refractIntensity,
    saturationBoost: raw.sat,
    mask1Hex: raw.m1Hex,
    mask1Alpha: raw.m1Alpha,
    mask2Alpha: raw.m2Alpha,
    innerLightIntensity: raw.lightIntensity,
    innerLightStrokeWidthPx: 4,
  }
}

export interface GlassTierSpec {
  id: GlassTierId
  name: string
  blurPx: number
  saturate: number
  lightAlpha: number
  darkAlpha: number
  rimLight: string
  rimDark: string
  refractionNote: string
}

function buildL1TierSummary(
  id: GlassTierId,
  name: string,
  rimLight: string,
  rimDark: string,
  refractionNote: string,
): GlassTierSpec {
  const light = resolveOrangeGlassSpec('L1', id, false)
  const dark = resolveOrangeGlassSpec('L1', id, true)
  return {
    id,
    name,
    blurPx: Math.round(light.blurRadiusDp),
    saturate: Number((1 + light.saturationBoost / 100).toFixed(2)),
    lightAlpha: light.mask1Alpha,
    darkAlpha: dark.mask1Alpha,
    rimLight,
    rimDark,
    refractionNote,
  }
}

/**
 * 顶部切换条与悬浮胶囊共用 L1（Toolbar / BottomNav / Duo Rail）真值。
 */
export const GLASS_TIERS: GlassTierSpec[] = [
  buildL1TierSummary('REAL', '真实', 'rgba(255, 255, 255, 0.78)', 'rgba(255, 255, 255, 0.24)', '高折射 · 轻模糊'),
  buildL1TierSummary('NATURAL', '自然', 'rgba(255, 255, 255, 0.65)', 'rgba(255, 255, 255, 0.18)', '平衡折射 · 日常推荐'),
  buildL1TierSummary('SOFT', '柔和', 'rgba(255, 255, 255, 0.45)', 'rgba(255, 255, 255, 0.12)', '纯雾化模糊 · 零折射'),
  buildL1TierSummary('OFF', '关闭', 'rgba(15, 20, 35, 0.08)', 'rgba(255, 255, 255, 0.1)', '纯色省电退化层'),
]

export interface ScreenshotItem {
  id: string
  formFactor: 'phone' | 'fold' | 'tablet'
  file: string
  title: string
  caption: string
}

export const SCREENSHOTS: ScreenshotItem[] = [
  {
    id: 'phone-compact-duo',
    formFactor: 'phone',
    file: 'phone-compact-duo.png',
    title: '液态玻璃与底部 Duo 胶囊',
    caption: '1080×2400 · L0–L5 材质与底部悬浮胶囊',
  },
  {
    id: 'phone-components-basic',
    formFactor: 'phone',
    file: 'phone-components-basic.png',
    title: '基础控件与搜索框',
    caption: '1080×2400 · 大标题、胶囊搜索栏、Chips、开关与滑块',
  },
  {
    id: 'phone-dashboard-list',
    formFactor: 'phone',
    file: 'phone-dashboard-list.png',
    title: '单列指标卡与通用列表',
    caption: '1080×2400 · 频道页签、指标卡与头像列表',
  },
  {
    id: 'phone-action-sheet',
    formFactor: 'phone',
    file: 'phone-action-sheet.png',
    title: '同窗 L4 玻璃操作表',
    caption: '1080×2400 · 同窗遮罩、危险项与取消胶囊',
  },
  {
    id: 'phone-settings-tangerine-dark',
    formFactor: 'phone',
    file: 'phone-settings-tangerine-dark.png',
    title: '纯黑 OLED 与橘子橙主题',
    caption: '1080×2400 · OLED 纯黑底色与橘子橙强调色',
  },
  {
    id: 'phone-image-viewer',
    formFactor: 'phone',
    file: 'phone-image-viewer.png',
    title: '全屏媒体预览',
    caption: '1080×2400 · 双指缩放与下拉关闭预览',
  },
  {
    id: 'phone-classic-nav',
    formFactor: 'phone',
    file: 'phone-classic-nav.png',
    title: 'OS7 原版贴底导航',
    caption: '1080×2400 · Classic 通栏贴底导航风格',
  },
  {
    id: 'phone-extended-kit',
    formFactor: 'phone',
    file: 'phone-extended-kit.png',
    title: '原子磁贴与月历扩展',
    caption: '1080×2400 · 原子磁贴、月历与评分条套件',
  },
  {
    id: 'phone-pro-kit',
    formFactor: 'phone',
    file: 'phone-pro-kit.png',
    title: '图表看板与进阶套件',
    caption: '1080×2400 · 图表看板、对话气泡与树形目录',
  },
  {
    id: 'fold-glass-lab',
    formFactor: 'fold',
    file: 'fold-glass-lab.png',
    title: '展开态液态玻璃实验室',
    caption: '2208×2480 · 右侧中下 Duo 84dp 竖向胶囊与右下角 54dp 圆钮',
  },
  {
    id: 'fold-scroll-minimized',
    formFactor: 'fold',
    file: 'fold-scroll-minimized.png',
    title: '下滑自动收纳态',
    caption: '2208×2480 · 向下浏览自动收纳为 54dp 单圆钮，内容区宽度零跳变',
  },
  {
    id: 'fold-emerald-settings',
    formFactor: 'fold',
    file: 'fold-emerald-settings.png',
    title: '4:6 双栏设置与主题色',
    caption: '2208×2480 · 避让铰链的主从双栏与翠绿品牌强调色',
  },
  {
    id: 'fold-dashboard-list',
    formFactor: 'fold',
    file: 'fold-dashboard-list.png',
    title: '2×2 响应式指标卡与列表',
    caption: '2208×2480 · 展开态自动扩展双列仪表盘、步骤条与头像组',
  },
  {
    id: 'fold-action-sheet',
    formFactor: 'fold',
    file: 'fold-action-sheet.png',
    title: '大屏居中限宽操作表',
    caption: '2208×2480 · 宽屏限宽 420dp 的同窗 L4 实时玻璃操作菜单',
  },
  {
    id: 'fold-modal-drawer',
    formFactor: 'fold',
    file: 'fold-modal-drawer.png',
    title: '模态玻璃侧滑抽屉',
    caption: '2208×2480 · 自适应限宽（折叠 360dp）玻璃抽屉，支持滚动与边缘关闭',
  },
  {
    id: 'fold-classic-nav',
    formFactor: 'fold',
    file: 'fold-classic-nav.png',
    title: 'OS7 原版左侧窄侧栏',
    caption: '2208×2480 · OrangeNavStyle.Classic 左侧 80dp 全高贴边侧栏',
  },
  {
    id: 'tablet-glass-lab',
    formFactor: 'tablet',
    file: 'tablet-glass-lab.png',
    title: '平板横屏常驻侧栏与双列玻璃',
    caption: '2560×1600 · >=900dp 左侧 224dp 常驻导航栏 + 限宽双列玻璃卡',
  },
  {
    id: 'tablet-dashboard-list',
    formFactor: 'tablet',
    file: 'tablet-dashboard-list.png',
    title: '三列指标卡与桌面仪表盘',
    caption: '2560×1600 · EXPANDED 三列统计卡布局与通用列表项',
  },
  {
    id: 'tablet-settings-dark',
    formFactor: 'tablet',
    file: 'tablet-settings-dark.png',
    title: '平板三栏纯黑 OLED 设置',
    caption: '2560×1600 · 常驻侧栏 + 360dp 封顶主栏 + 详情预览与橘子橙',
  },
  {
    id: 'tablet-extended-kit',
    formFactor: 'tablet',
    file: 'tablet-extended-kit.png',
    title: '平板扩展套件（日历与数据表）',
    caption: '2560×1600 · 双列原子磁贴、月历区间选与可排序 DataTable',
  },
  {
    id: 'tablet-pro-kit',
    formFactor: 'tablet',
    file: 'tablet-pro-kit.png',
    title: '平板双列图表、AI 与结构化目录',
    caption: '2560×1600 · 双列柱图/圆环/仪表盘对比与手风琴树形视图',
  },
]
