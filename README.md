# Local Dictionary

本地查词 IntelliJ Platform 插件。

- 依赖：无其他 IDE 插件
- 网络：完全禁止
- 触发：默认为鼠标停留 250ms
- 范围：编辑器英文标识符
- 词典：内置精简 ECDICT SQLite
- 大小写：不敏感
- 命名：支持 camelCase、PascalCase、snake_case

## 发布

需要发布到 JetBrains Marketplace。

## 本地开发

构建只使用本机安装的 IntelliJ IDEA，不会下载或解包 IDE。请在用户级 Gradle 配置中设置：

```properties
localIdePath=C:/Program Files/JetBrains/IntelliJ IDEA 2026.1.2
```

该路径只应写入 `~/.gradle/gradle.properties`，不要提交到仓库。未设置时构建会失败，不会回退到下载平台依赖。

## 第三方许可

ECDICT 使用 MIT License，可以随插件分发，但必须保留其版权和许可证声明。建议将 ECDICT 的许可证放入 `THIRD-PARTY-NOTICES`。
