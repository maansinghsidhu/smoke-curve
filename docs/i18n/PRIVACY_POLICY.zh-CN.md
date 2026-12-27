# 隐私政策 — SmokeCurve

**生效日期:** 2026 年 12 月 27 日  
**发布商:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**支持联系人:** maanindersinghsidhu@gmail.com  
**在线政策网址:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#smoke-curve

## 1. 离线优先的核心架构
SmokeCurve 默认离线运行。您的烹饪计划、探针检查点、腌制批次和熏炉配置文件均使用 Android Room 和 DataStore Preferences 本地存储在您的设备上。使用核心烧烤时间轴、热曲线、木材搭配或腌制计算功能无需任何账号或互联网连接。

## 2. 可选的云同步与身份验证 (专业版)
如果您选择在设置中登录 Google 以启用专业版多设备同步：
- 身份验证使用 Google Credential Manager 和隔离租户的 Firebase 身份验证实例 (`smoke-curve-ainer`)。
- 您同步的烹饪日志、腌制批次和熏炉配置文件将存储在您的私有用户 ID (`/users/{uid}/...`) 下的 Cloud Firestore (`smoke-curve`) 中，其他用户无法读取。
- 您可以随时登出，或通过我们公布的账号/数据删除页面 (`https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html`) 请求删除。

## 3. 可选的 AI 烟熏层与滞留分析 (专业版)
当您明确点击**“分析滞留与烟熏层”**时，SmokeCurve 仅为了返回您的烹饪建议，会通过 Firebase AI Logic 将您输入的温度/时间遥测数据以及您通过 Android 照片选择器手动选择的照片发送给 Google Gemini (`gemini-2.5-flash`)。照片绝不会在后台被扫描。

## 4. 权限与计费
- `POST_NOTIFICATIONS`: 仅在您启用持续的实时烹饪阶段通知时请求。
- `INTERNET`: 仅用于可选的 Google Play 计费、可选的云同步以及可选的 AI 烟熏层分析。
- 费用由 Google Play 计费安全处理；Northfield Software LTD 绝不会接收或存储信用卡号。

## 5. 联系方式
如有疑问或数据删除请求：**maanindersinghsidhu@gmail.com**