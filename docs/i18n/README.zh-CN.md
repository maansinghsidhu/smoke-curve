# SmokeCurve — 烧烤烹饪时间轴、滞留-包裹曲线与平衡腌制实验室

**SmokeCurve** (`com.northfield.smokecurve`) 是一款专为烧烤大师和熟食制作人打造的硬件独立、零电池消耗的 Android 工作台。从晚餐供应时间倒排规划，结合交互式双轴热平台滞留与包裹曲线，计算 USDA 安全的平衡腌制，并干净利落地搭配烟熏木，告别蓝牙温度计断连困扰。

## 核心功能
- **倒排烹饪时间轴**: 输入肉类重量、熏炉类型（侧挂木柴炉、颗粒炉、陶瓷蛋炉、凯特尔/WSM）、炉温（`225°F–300°F`）、包裹方式（肉类专用纸、铝箔纸、不包裹）和上菜目标，计算火坑、肉上烤网、滞留突入、包裹、出炉和余热静置里程碑。
- **交互式双轴热曲线画布**: 直接在曲线上拖动炉温和包裹点手柄（带触觉反馈），实时观察滞留持续时间和点火 ETA 变化。
- **平衡腌制实验室**: 精确计算犹太盐 %、糖 %、1 号/2 号腌制盐（`Weight_g * 0.0025` 满足 USDA 156 ppm 亚硝酸钠安全上限）以及按肉厚计算的腌制天数。
- **烟熏木搭配矩阵**: 按蛋白质类别对橡木、山核桃木、豆科灌木、山核桃、樱桃木、苹果木和赤杨木进行强度评级和拼配比例筛选。
- **原生 Android 超能力**: 持续烹饪阶段通知（`立即包裹`、`记录探针`、`开始静置` 行动按钮）与 Jetpack Glance 晚餐 ETA 倒计时小组件。
- **专业烤肉大师实验室 (Google Play Billing v8)**:
  - **AI 烟熏层与滞留顾问**（通过 Firebase AI Logic 的 `gemini-2.5-flash`）进行烟熏层/标签照片和实时温度诊断。
  - **多设备云同步**（可选的 Google Credential Manager + 隔离租户的 Firebase Auth &amp; Cloud Firestore）。
  - **品牌烤肉大师烹饪日志 PDF 报告**（嵌入温度曲线与腌制批次记录）。

## 隐私与离线优先保证
核心时间轴规划、曲线建模、平衡腌制数学计算、烟熏木搭配以及 CSV/JSON 导出均**100% 离线运行，无任何强制注册且无广告**。云同步与 AI 烟熏层分析完全可选。请参阅 [PRIVACY_POLICY.zh-CN.md](PRIVACY_POLICY.zh-CN.md)。

## 从源码构建
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```