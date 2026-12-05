# libs/

由于许可证原因，Minecraft 26.3 的客户端 jar 不纳入版本管理。

构建前请把 **未混淆**（Mojang 官方类名、无 mappings）的 `client.jar` 放到：

```
libs/minecraft-client.jar
```

它可以从 Mojang 的版本清单（`piston-meta.mojang.com` / `piston-data.mojang.com`）下载：

- `version_manifest_v2.json` 中找到 `26.3` 的 `url`
- 打开该版本 JSON，取 `downloads.client.url` 下载即可

`build.gradle` 会以 `compileOnly files('libs/minecraft-client.jar')` 的方式引用它。
