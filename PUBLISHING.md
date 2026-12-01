# GitHub 发布准备说明

本文件是一次性的发布指引，全部完成并确认无误后可以删除。

## 1. 在 GitHub 创建仓库

- 名称：`Tweakeroo-GUI-AFK-Fix`
- 可见性：Public（公开发布）
- 初始化：**不要**勾选 README / .gitignore / LICENSE（本地已经都有）

## 2. 关联远程仓库并推送

把下面命令里的 `CNkiran` 换成你的 GitHub 用户名：

```bash
git remote add origin https://github.com/CNkiran/Tweakeroo-GUI-AFK-Fix.git
git branch -M main
git push -u origin main
```

> 仓库里的默认分支请设为 `main`（工作流同时兼容 `master`）。

## 3. 推送版本标签

推送 `v*` 标签会触发 GitHub Release 自动发布：

```bash
git push origin v1.0.0
```

## 4. 检查 Action

打开仓库的 **Actions** 页面：

- `Build` 工作流应自动运行：安装 JDK 25 → 下载 Minecraft 26.2 客户端 jar → `./gradlew build` → 上传产物
- 推送 `v1.0.0` 后，`build` 完成后会自动创建 Release，并附带 `Tweakeroo-GUI-AFK-Fix-1.0.0.jar`

## 5. 替换 README 里的用户名（如果与 CNkiran 不同）

```bash
# 例如你的用户名是 SomeName
grep -rl "CNkiran/Tweakeroo-GUI-AFK-Fix" . | xargs sed -i 's/CNkiran\/Tweakeroo-GUI-AFK-Fix/SomeName\/Tweakeroo-GUI-AFK-Fix/g'
```

## 仓库内容清单

```text
.github/workflows/build.yml   CI：构建 + 打标签时自动发布 Release
.github/ISSUE_TEMPLATE/       问题反馈模板
.gitattributes               统一换行符（gradlew 用 LF）
.gitignore                   忽略构建产物与本地 Minecraft 依赖
LICENSE                      LGPL-3.0-only 许可证全文
README.md                    项目说明（含徽章、安装、构建、发布指引）
CHANGELOG.md                 更新日志
build.gradle / settings.gradle / gradle.properties
gradlew / gradlew.bat / gradle/wrapper/   Gradle Wrapper（可离线复现构建）
libs/README.md               说明如何获取 Minecraft 客户端 jar
src/                         源码、资源与图标
```

## 注意事项

- **不要提交** `libs/minecraft-client.jar`（Mojang 版权文件，已在 `.gitignore` 中忽略；CI 会自动下载）。
- 首次推送后，Actions 里第一次构建可能会下载 Gradle 发行版，属正常现象。
- 如果 GitHub Release 没有自动触发，请检查：仓库 Settings → Actions → General 是否允许读写权限（本工作流已声明 `permissions: contents: write`）。
