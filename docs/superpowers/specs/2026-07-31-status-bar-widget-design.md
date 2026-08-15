# Local Dictionary 状态栏组件设计

## 目标

在 IntelliJ 状态栏显示最近一次本地词典查询结果，并暴露查询错误状态。

## 组件行为

- 注册一个 `StatusBarWidget`，标识为 `LocalDictionaryStatusBarWidget`。
- 查询成功时显示最近一条结果，例如 `cache: 高速缓存`。
- 未命中时显示 `未找到`。
- 词典加载或查询异常时显示 `错误`，并在工具提示中显示异常概要。
- 点击错误状态时打开 IDE 日志目录，便于诊断。
- 组件初始状态为 `Local Dictionary`。

## 数据流

- Documentation target 是查询触发入口：IDEA 原生 Documentation popup 或 Quick Documentation 请求 target 时执行查询。
- 状态栏展示 Documentation target 的最近一次查询结果；状态栏不是独立的翻译入口。
- Documentation target 在查询完成后将结果、未命中或异常通知状态栏组件。
- 状态栏组件在 IDE UI 线程更新显示。
- 字段边界、悬浮延迟和 popup 生命周期由 IDEA Documentation 系统管理；插件不增加鼠标请求版本或自定义 popup 状态。
- 不增加词典结果缓存或平行查询入口。
- `DictionaryLookupService` 在应用预加载时准备并复用只读数据库连接，避免每次 hover 重新校验数据库内容和创建 JDBC 连接。其查询串行化以保证同一连接不被并发访问。
- Documentation popup 的位置、保持和关闭行为遵循 IDEA 原生设置。
- ECDICT 释义中的字面量 `\\n` 在读取时转换为换行；Documentation 内容按单个字段展示，状态栏正文以 ` · ` 保持单行，工具提示保留多行释义。

## 测试

- 单元测试验证成功、未命中和错误状态的显示文本及工具提示。
- 插件结构测试验证状态栏组件扩展可加载。
