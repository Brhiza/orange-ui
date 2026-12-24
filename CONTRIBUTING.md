# 贡献指南（Contributing）

欢迎向 **Orange UI（橘子）** 提交 Issue 或 Pull Request。

---

## 代码与架构红线

1. **零重型外部依赖**：5 个库模块（`orange-core / glass / ui / preference / navigation`）严禁引入 `material`、`material3`、图标扩展库或第三方图片加载器；内置小图标使用 Jetpack Compose `Canvas` 矢量绘制。
2. **文件职责清晰**：单个 Kotlin 文件保持职责单一且控制在 `400` 行以内。
3. **现代修饰器与重组稳定**：
   - 自定义动画/触控/绘制修饰器一律采用 `Modifier.Node` / `ModifierNodeElement`（禁用 `Modifier.composed`）；
   - 所有公开配置/条目类标注 `@Immutable` 或 `@Stable`，确保全组件保持 `skippable`。
4. **无专有资源**：本项目坚持 Clean-Room 原创实现，禁止提交任何第三方系统 APK 资源、字体、私有接口或厂商代码。

---

## 本地提交前验证清单

提交 PR 前请在仓库根目录跑通以下校验：

```sh
# 1. 全量单元测试 + Lint + androidTest 编译 + Release 构建 + 本地发布
./gradlew testDebugUnitTest lintDebug :catalog:compileDebugAndroidTestKotlin assembleRelease publishToMavenLocal

# 2. 生成全量非增量 Compose 稳定性报告（避免增量缓存产生截断/陈旧报告）
./gradlew :orange-core:compileReleaseKotlin :orange-glass:compileReleaseKotlin :orange-ui:compileReleaseKotlin :orange-preference:compileReleaseKotlin :orange-navigation:compileReleaseKotlin -Porange.composeReports=true -Pkotlin.incremental=false --rerun-tasks

# 3. 检查是否产生非跳过命名可重启组件（且确认 CSV 非空）
python3 - <<'PY'
import csv, sys
for mod in ["orange-core", "orange-glass", "orange-ui", "orange-preference", "orange-navigation"]:
    rows = list(csv.DictReader(open(f"{mod}/build/compose_compiler/{mod}_release-composables.csv", encoding="utf-8")))
    assert rows, f"Empty report for {mod}"
    bad = [r["name"] for r in rows if r["restartable"] == "1" and r["skippable"] == "0"]
    assert not bad, f"{mod} non-skippable: {bad}"
print("Compose skippability OK")
PY

# 4. 如有 UI 或手势改动，请在模拟器或真机通过 UI 自动化测试
./gradlew :catalog:connectedDebugAndroidTest
```
