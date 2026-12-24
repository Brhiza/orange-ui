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
    hex: '#0F77FF',
    darkHex: '#2785FF',
    onAccent: '#FFFFFF',
    onDarkAccent: '#FFFFFF',
    tintLight: 'rgba(15, 119, 255, 0.1)',
    tintDark: 'rgba(39, 133, 255, 0.15)',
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

export interface GlassTierSpec {
  id: 'REAL' | 'NATURAL' | 'SOFT' | 'OFF'
  name: string
  blurPx: number
  saturate: number
  lightAlpha: number
  darkAlpha: number
  rimLight: string
  rimDark: string
  refractionNote: string
}

export const GLASS_TIERS: GlassTierSpec[] = [
  {
    id: 'REAL',
    name: '真实',
    blurPx: 26,
    saturate: 1.45,
    lightAlpha: 0.62,
    darkAlpha: 0.54,
    rimLight: 'rgba(255, 255, 255, 0.78)',
    rimDark: 'rgba(255, 255, 255, 0.22)',
    refractionNote: '高折射 · 强镜面描边',
  },
  {
    id: 'NATURAL',
    name: '自然',
    blurPx: 20,
    saturate: 1.3,
    lightAlpha: 0.74,
    darkAlpha: 0.66,
    rimLight: 'rgba(255, 255, 255, 0.65)',
    rimDark: 'rgba(255, 255, 255, 0.16)',
    refractionNote: '平衡折射 · 日常推荐',
  },
  {
    id: 'SOFT',
    name: '柔和',
    blurPx: 14,
    saturate: 1.12,
    lightAlpha: 0.85,
    darkAlpha: 0.78,
    rimLight: 'rgba(255, 255, 255, 0.45)',
    rimDark: 'rgba(255, 255, 255, 0.11)',
    refractionNote: '纯雾化模糊 · 零色散',
  },
  {
    id: 'OFF',
    name: '关闭',
    blurPx: 0,
    saturate: 1,
    lightAlpha: 0.96,
    darkAlpha: 0.94,
    rimLight: 'rgba(15, 20, 35, 0.08)',
    rimDark: 'rgba(255, 255, 255, 0.1)',
    refractionNote: '纯色省电退化层',
  },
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
    caption: '1080×2400 · L0–L5 光学材质、54dp 底部胶囊与右下角热区钮',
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
    caption: '1080×2400 · 滚动频道页签、OrangeStatCard 与头像列表行',
  },
  {
    id: 'phone-action-sheet',
    formFactor: 'phone',
    file: 'phone-action-sheet.png',
    title: '同窗 L4 玻璃操作表',
    caption: '1080×2400 · 原生同窗遮罩、危险操作标红与独立取消胶囊',
  },
  {
    id: 'phone-settings-tangerine-dark',
    formFactor: 'phone',
    file: 'phone-settings-tangerine-dark.png',
    title: '纯黑 OLED 与橘子橙主题',
    caption: '1080×2400 · #000000 OLED 纯黑底色与 #FF6A1A 品牌强调色',
  },
  {
    id: 'phone-image-viewer',
    formFactor: 'phone',
    file: 'phone-image-viewer.png',
    title: '全屏媒体预览',
    caption: '1080×2400 · 双指缩放、双击放大、下拉关闭与白色状态栏自适应',
  },
  {
    id: 'phone-classic-nav',
    formFactor: 'phone',
    file: 'phone-classic-nav.png',
    title: 'OS7 原版贴底导航',
    caption: '1080×2400 · OrangeNavStyle.Classic 通栏贴底，不强绑悬浮胶囊',
  },
  {
    id: 'phone-extended-kit',
    formFactor: 'phone',
    file: 'phone-extended-kit.png',
    title: '原子磁贴、月历与扩展组件',
    caption: '1080×2400 · AtomTile、Sparkline、Breadcrumb、Calendar 与评分条',
  },
  {
    id: 'phone-pro-kit',
    formFactor: 'phone',
    file: 'phone-pro-kit.png',
    title: '图表看板、AI 对话与进阶套件',
    caption: '1080×2400 · BarChart、DonutChart、Gauge、ChatBubble 与树形目录',
  },
  {
    id: 'fold-glass-lab',
    formFactor: 'fold',
    file: 'fold-glass-lab.png',
    title: '展开态液态玻璃实验室',
    caption: '2208×2480 · 右侧中下 Duo 竖向胶囊与右下角独立圆钮',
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
    caption: '2208×2480 · 320dp 限宽玻璃抽屉，支持拖拽与边缘关闭',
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
