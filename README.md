# Wildcard Pattern · NeoForge 1.21.1

Wildcard Pattern 用于按格雷材料生成 AE2 处理样板。原作者为 LeoDreamer，许可见 [MIT License](LICENSE)。

本分支从 [上游 v0.1.2-gtl](https://github.com/LeoDreamer2004/Wildcard-Pattern/tree/v0.1.2-gtl) 建立。上游标签使用 Minecraft 1.20.1 和 Forge。这里的 NeoForge 移植代码根据 MIT 许可的 `wildcard-pattern-neoforge-0.1.2-gtl.1.jar`，使用 Vineflower 1.10.1 还原并对照上游整理。该移植包不是上游发布的 1.21.1 源码标签。

## 安装已验证的兼容包

[下载 269 兼容版](https://github.com/FortyTwoCn/Wildcard-Pattern/releases/tag/neoforge-1.21.1-0.1.2-gtl.1-compat.5475d72)。测试组合为 Java 21、Minecraft 1.21.1、NeoForge 21.1.269、[GregTech-Modern 5475d72](https://github.com/FortyTwoCn/GregTech-Modern/commit/5475d7248c31a404fda983d7a31905e914525b4e)、AE2 19.2.20 和 LDLib 1.0.41 或更高版本。

**发行附件依赖 [GTMThings 1.6.0-compat.5475d72](https://github.com/FortyTwoCn/GTMThings/releases/tag/neoforge-1.21.1-1.6.0-compat.5475d72) 提供的 PortAPI。** 旧移植版的模组元数据没有声明这项额外依赖。请在客户端和服务端同步替换原件，只保留一份 `wildcard_pattern`。附件内部版本仍为 `0.1.2-gtl.1`。

## 从 Java 源码开发

本分支的 46 个 Java 文件包含样板编辑界面、AE2 样板展开、材料过滤和配方注册。新版 GTCEu 的材料、标签前缀变成注册表条目。源码在实际使用时读取粉、板、铝、聚乙烯的条目值，并用 `GTRegistries.TAG_PREFIXES` 读取旧样板和枚举材料示例。旧式 `plateDouble` 和命名空间格式均可解析。

使用 JDK 21 和 Gradle 8.8。将 Mojang 映射的开发依赖放在 `libs/` 下，或在 `dev-classpath.txt` 中为每个 JAR 写一行绝对路径。可以通过 `-PdevClasspath=<清单路径>` 切换清单。需要 Minecraft 与 NeoForge 开发库、上述 GTCEu、AE2、LDLib，以及 Registrate、ModularUI、Mixin、ASM 9.10.1（含 tree）、JetBrains annotations 和相应依赖。嵌套依赖请先解包。验证时使用了 NeoForge 21.1.251 开发映射库，目标游戏加载器为 21.1.269。

```text
gradlew.bat build
```

常规构建输出在 `build/libs/`。源码版直接访问注册表，不依赖额外的 PortAPI。它与下方兼容包使用相同的模组 ID，两者不可同时安装。`verifyPort` 通过 JVM 验证全部 59 个类，检查旧标签名称、注册表调用和数值边界。此检查不启动游戏，也不测试联机。

## 重建 269 发行附件

[Rebuild269.java](tools/Rebuild269.java) 保留了实测版的构建期字节码修改。它只对给定的移植包生效，改写 5 处字段读取和 2 处标签前缀方法调用。先准备开发依赖及原版移植 JAR，再运行以下命令。

```text
gradlew.bat rebuild269 -PoriginalJar=inputs/wildcard-pattern-neoforge-0.1.2-gtl.1.jar
```

- 原始包 SHA-256 为 `c3b8f8d87d7bcaa52a88af27a0797997ccb9ce3019a8f9f850e880276c01202d`。
- 输出在 `build/compat/`。任务按路径排序后核验 68 个解压条目的内容摘要，忽略 ZIP 时间戳和压缩差异。
- GitHub 附件直接取自已验证的 269 实例，其 SHA-256 为 `437e0fa2feb239bd762fef2783e0073aeeb6fa55c7e7313d6bf9bff1c42a0a3f`。
