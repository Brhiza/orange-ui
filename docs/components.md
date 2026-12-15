# 全量组件速查手册

以下按模块与使用场景汇总 **Orange UI（橘子）** 全部可用组件。

---

## 一、布局与导航脚手架（`orange-ui` / `orange-navigation`）

| 组件 | 所在模块 | 说明 |
|---|---|---|
| `OrangeScaffold` | `orange-ui` | 单页脚手架，集成顶栏、主内容区、`OrangeOverlayHost` 与 `OrangeSnackbarHost`（带 FAB 避让） |
| `OrangeAdaptiveScaffold` | `orange-navigation` | 手机/折叠屏全自适应脚手架，支持 Duo 右侧胶囊 + 右下角热区与滚动收纳 |
| `OrangeTopAppBar` | `orange-ui` | 支持大标题平滑折叠（`28sp → 18sp`）与滚动渐显 `L1` 液态玻璃 |
| `OrangeFloatingBottomBar` | `orange-navigation` | `54dp` 悬浮玻璃底栏，支持横向拖拽扫选、收纳态与右侧热区钮槽位 |
| `OrangeNavigationRail` | `orange-navigation` | `76dp` / `58dp`（纯图标）Duo 竖向胶囊，支持拖拽扫选与长按文字提示 |
| `OrangeHotCornerButton` | `orange-navigation` | `54dp` 右下角独立拇指热区动作圆钮（支持普通玻璃态与主色强调态） |
| `OrangeTwoPaneLayout` | `orange-navigation` | `4:6` 主从双栏，自动感知硬件铰链 `BOOK` / `TABLETOP` 姿态 |
| `OrangeCenteredContent` | `orange-navigation` | 大屏单栏居中限宽容器（默认 `640dp`） |
| `OrangeAdaptiveColumns` | `orange-navigation` | 自动按断点分配 1 / 2 / 3 列的轻量卡片网格 |
| `OrangeModalDrawer` | `orange-navigation` | 同窗实时玻璃模态侧滑抽屉，支持手势关闭 |
| `OrangeNavHost` | `orange-navigation` | 轻量栈式路由容器，带视差弹簧与 Android 14+ 预测性返回手势 |
| `OrangePermanentSidebar` | `orange-navigation` | 平板横屏（`>= 900dp`）左侧 `224dp` 常驻宽侧边栏，支持头部标题与徽标 |
| `OrangeClassicBottomBar / Rail` | `orange-navigation` | OriginOS 7 原版通栏贴底栏与折叠屏左侧 `80dp` 全高贴边侧栏 |
| `OrangeBreadcrumb` | `orange-ui` | 可横向滚动路径面包屑导航，支持点击历史层级回跳 |

---

## 二、列表、头像与数据展示（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeListItem` | 通用 1–3 行列表项，支持 `overline`、`subtitle`、`metaText`、`badgeCount`、`selected` 高亮底纹、`showChevron` 与长按回调 |
| `OrangeSectionHeader` | 列表分组标题栏，支持总数展示与右侧操作链接 |
| `OrangeAvatar` | 圆形或 G2 圆角方形头像，无外部图片依赖，自动按 `name` 生成单/双字首字与柔和配色，支持 `statusColor` 状态圆点 |
| `OrangeAvatarGroup` | 叠放头像组，超出 `maxVisible` 自动渲染 `+N` 胶囊 |
| `OrangeCard` / `OrangeGlassCard` | G2 `12dp` 圆角基础卡与搭载 `AGSL` + 点触光感的悬浮玻璃卡 |
| `OrangeExpandableCard` | 标题栏点击展开/收起内容的折叠卡片（带旋转指示箭头与弹簧显隐） |
| `OrangeAtomTile` | 交互状态原子磁贴卡片，支持大字数值、微色激活底纹、开关槽位与趋势微图 |
| `OrangeSparkline` | 轻量零依赖平滑趋势折线与渐变面积微图 |
| `OrangeDataTable` | 可横向滚动数据表格，支持列头排序指示与行点击事件 |
| `OrangeTimeline` | 纵向流程时间线（已完成、进行中、待处理、告警四态节点） |
| `OrangeIndexBar` | 侧边 A–Z 字母快速定位条，支持拖拽滑动并左侧浮出气泡提示 |
| `OrangeStatCard` | 仪表盘指标卡，支持大字数值、单位、涨跌/状态 `OrangeTag` 与内嵌进度条 |
| `OrangeTag` | 5 种语义色调（`Neutral / Primary / Success / Warning / Destructive`）胶囊标签，支持填充与描边两种样式 |
| `OrangeStatusDot` | 运行状态指示圆点，支持 `pulsing = true` 呼吸动画 |
| `OrangeKeyValueRow` | 规整键值对展示行，支持等宽数字/代码字形 `monospace = true` |
| `OrangeStepIndicator` | 水平多步骤进度条（已完成对勾、当前高亮环、连接线进度） |
| `OrangeBadge` | `#F41222` 小红点或数字胶囊（`>99` 显示 `99+`） |
| `OrangeDivider` | `0.33dp` 系统级细分割线（支持左右缩进） |
| `OrangeSkeleton` / `OrangeSkeletonCard` | 流光脉冲加载骨架占位 |

---

## 三、按钮与表单输入（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeButton` | 4 种样式（`Primary / Secondary / Destructive / Glass`）主按钮，高度固定 `48dp` 带流体按压缩放与触感 |
| `OrangeIconButton` | `40dp` 圆形图标按钮 |
| `OrangeChip` / `OrangeFilterChip` | G2 胶囊标签与可勾选筛选胶囊 |
| `OrangeTextField` / `OrangeSearchBar` | 单行表单输入框（焦点/错误动画描边、密码显隐切换、最大字数计数、错误无障碍语义）与胶囊玻璃搜索框 |
| `OrangeTextArea` | 多行文本编辑域，支持 `minLines / maxLines / maxLength`、字数统计与底部自定义操作槽 |
| `OrangeOtpField` | 4–8 位验证码 / PIN 分格输入框，兼容系统短信填充与整串粘贴，支持 `masked = true` 密文圆点 |
| `OrangeStepper` | `- 值 +` 数值微调胶囊，支持长按连发递增/递减与到达边界自动置灰拦截 |
| `OrangeSwitch` | `46×24dp` 圆环轨道弹性开关 |
| `OrangeCheckbox` / `OrangeRadioButton` | G2 圆角复选框与单选框 |
| `OrangeSlider` / `OrangeGearSlider` | 连续滑块与支持档位刻度震动的齿轮滑块 |
| `OrangeRangeSlider` | 双端区间范围滑块 |
| `OrangeComposerBar` | 悬浮 `L1` 玻璃底部输入栏（1–4 行自动增高 + 发送态/流式生成停止按钮），开箱适配 AI 对话与 IM 场景 |
| `OrangeCalendar` | 阳历月历选择器（单选 / 起止日期区间选 / 日程标记点） |
| `OrangeRatingBar` | 原生绘制星级评分条，支持点按与横向拖拽调节整星或半星 |
| `OrangeCountdownButton` | 验证码获取 / 防连点倒计时按钮（自动每秒读秒并归零回调） |
| `OrangeTagInput` | 多标签胶囊输入框（支持添加、自动去重与点击删除） |
| `OrangeNumberPad` | G2 圆角安全数字与记账键盘（0–9、小数点/清空与确认） |

---

## 四、页签与滚轮选择器（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeSegmentedTabRow` | 锁定 `40dp` 高度的 2–4 项分段胶囊页签，支持手指横向拖拽扫选与弹性微拉伸 |
| `OrangeScrollableTabRow` | 面向 5–12+ 分类的横向滚动胶囊页签，选中项自动平滑滚入视野中心 |
| `OrangePagerIndicator` | 当前页平滑拉长成 `20dp` 的液态胶囊分页点 |
| `OrangeDropdown` | 在 `OrangeOverlayHost` 内自动防溢出翻转的同窗玻璃下拉选择框 |
| `OrangeWheelPicker` | 惯性滚轮底座，支持刻度吸附 `Tick` 震动与循环/非循环滚动 |
| `OrangeTimePicker` / `OrangeDatePicker` | 时分双滚轮与年月日三列联动（内置闰年与大小月天数校验） |
| `OrangeColorPicker` | HSB 色相环与明度调节调色板 |

---

## 五、浮层、媒体预览与反馈（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeDialog` | `L4` 液态玻璃弹窗（G2 `30dp` 圆角、大屏限宽 `420dp`、`.imePadding()` 软键盘避让） |
| `OrangeBottomSheet` | 顶部 G2 `28dp` 圆角底部面板，支持手势下拉阻尼关闭与阈值震动 |
| `OrangeActionSheet` | 底部操作表，支持标题描述、选中对勾、红字危险操作与独立「取消」胶囊 |
| `OrangePopupMenu` | 根据触发按钮四象限自动防溢出翻转并从按钮边缘原地弹开（动态 `TransformOrigin`）的玻璃菜单 |
| `OrangeTooltipBox` | 包裹任意锚点的长按解释气泡（1.8 秒自动消隐） |
| `OrangeImageViewer` | 全屏同窗预览浮层（零图片库依赖），支持双指缩放、双击放大、平移夹紧、下拉关闭及自动白色状态栏图标 |
| `OrangeFloatingToolbar` | `54dp` 悬浮玻璃多动作工具栏 |
| `OrangeSnackbarHost` / `OrangeToast` | 玻璃底部提示条（支持 Action 撤销按钮）与轻量中心悬浮提示 |
| `OrangeBannerTip` | 4 种语义顶部提示横幅（支持关闭与操作链接） |
| `OrangePullToRefreshBox` | 物理阻尼下拉刷新容器（支持刷新阈值震动确认） |
| `OrangeSwipeActionRow` | 左滑弹性展开操作胶囊的行容器 |
| `OrangeLinearProgressIndicator` / `Circular` | 确定态与无限流动/旋转加载指示器 |
| `OrangeEmptyState` | 空数据占位引导（标题、描述与主操作按钮） |
| `OrangeLoadingOverlay` | 同窗 `L4` 液态玻璃加载遮罩（支持取消按钮与 `Esc` 退层） |

---

## 六、设置页组件（`orange-preference`）

- `OrangePreferenceCategory`：自动包裹 `OrangeCard` 与组标题/底部注解。
- `OrangeTextPreference`：纯信息或右值展示行。
- `OrangeNavigationPreference`：带右值与矢量的详情跳转行。
- `OrangeSwitchPreference` / `OrangeCheckboxPreference` / `OrangeRadioPreference`：全行可点联动开关、复选与单选。
- `OrangeSliderPreference`：内嵌实时数值显示的滑块设置项。
- `OrangeDropdownPreference`：标题与右对齐同窗玻璃下拉触发器（窄双栏下自动防挤压）。

---

## 七、图表可视化、AI 对话与进阶结构套件（`orange-ui`）

| 组件 | 核心用途与特性 |
|---|---|
| `OrangeBarChart` | OriginOS 7 胶囊圆角柱状图，支持柱体选中态高亮、弹簧过渡动画与悬停聚焦态 |
| `OrangeDonutChart` | 多段圆弧环图（支持间隙控制、中心大字摘要与百分比右侧图例） |
| `OrangeGauge` | 240° 仪表盘弧形刻度器，适合容量、性能与健康度读数 |
| `OrangeHeatmapGrid` | GitHub 风格 G2 圆角活跃度热力图矩阵（支持 5 档阶梯图例与自适应列数） |
| `OrangeComparisonBar` | 多项比例分段横向胶囊对比条，自动按值归一化渲染占比与图例 |
| `OrangeMetricRing` | 三环同心圆目标进度对比器，附带左侧三环动画与右侧指标列 |
| `OrangeChatBubble` | 收发双向对话气泡，内置发送者角标、时间戳与圆角容器 |
| `OrangeTypingIndicator` | 三点呼吸律动流式生成中胶囊指示器 |
| `OrangeCodeBlock` | 等宽代码块容器，自带语言标签头、横向滚动与剪贴板一键复制回执 |
| `OrangeCallout` | 四语义色条引用提示卡（`Info / Success / Warning / Destructive`） |
| `OrangeReadMoreText` | 长文本截断折叠与「展开全文 / 收起」弹簧动画文本块 |
| `OrangeAudioPlayerBar` | 语音/播客播放条（几何播放/暂停图标、实时进度条与倍速切换胶囊） |
| `OrangeMediaGrid` | 多列正方形媒体/相册网格，末尾自动渲染 `+N` 剩余计数蒙层 |
| `OrangeFileTile` | 文件与安装包附件行（格式标牌、体积元信息、内嵌上传/下载进度条与操作钮） |
| `OrangeNoticeBar` | 顶部跑马灯公告条（支持 `marquee` 横向滚动与一键关闭） |
| `OrangeResultState` | 居中结果确认页（几何状态徽标、说明文案与主/次级双操作按钮） |
| `OrangeFilterBar` | 横向可滚动多选筛选条，支持数量角标与触感反馈 |
| `OrangeAccordion` | 分组折叠手风琴列表（支持单展开或多展开及物理弹簧显隐） |
| `OrangeTreeView` | 多层级树形目录视图（缩进层级、折叠箭头、节点角标与选中底纹） |
| `OrangePagination` | 智能 `…` 省略号收拢的分页器胶囊条 |
