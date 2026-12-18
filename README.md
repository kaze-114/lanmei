# 蓝莓物语 · Lanmei

在 Minecraft 里种一片莓果园，烘焙甜点，经营自己的咖啡馆。

**Minecraft Java 1.21.1 · NeoForge 21.1.265 · Java 21 · 2.0.0**

## 第一天开店

用一本书和一颗蓝莓果实合成制作图鉴。准备一张桌子、一把正对桌子的椅子和一个空餐盘，在村民附近空手右击营业牌。顾客入座后，按照头顶的菜名上菜，再去收银机领取蓝莓金币。

[查看开店、果树栽培与订单指南](GUIDE.md)

## 开发与构建

安装 JDK 21，在项目根目录运行 Gradle Wrapper。首次构建需要联网下载依赖。

| 目标 | Windows PowerShell | Linux / macOS |
| --- | --- | --- |
| 构建模组 | `.\gradlew.bat build` | `./gradlew build` |
| 启动开发客户端 | `.\gradlew.bat runClient` | `./gradlew runClient` |

构建产物位于 `build/libs/`。安装时只保留一个版本的 lanmei JAR，升级前请备份世界存档。

项目使用 Gradle 9.2.1、ModDevGradle、Parchment 和 Mixin，提供 JEI 配方兼容。Java 源码位于 `src/main/java`，模型、贴图和数据包位于 `src/main/resources`，构建也会读取 `src/generated/resources`。

## 授权

模组采用 All Rights Reserved。模板授权见 [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)。
