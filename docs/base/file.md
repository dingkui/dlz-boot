# file — 文件上传下载

## 能力概述

提供文件上传、下载、本地存储、静态资源映射等基础能力。支持本地存储和远程存储模式切换，集成文件配置属性，让业务项目开箱即用。

## 核心功能

### 1. 文件上传

`DlzFileUtil` / `FileUploadUtils` 提供：

- **单文件上传**：接收 `MultipartFile`，保存到指定目录
- **多文件上传**：批量接收并保存
- **文件校验**：后缀名、大小、MIME 类型检查
- **重命名**：使用 UUID 避免文件名冲突
- **图片压缩**：上传图片时自动压缩

```java
String path = DlzFileUtil.upload(file, "/upload/images/");
```

### 2. 文件下载

- **本地文件下载**：指定路径文件直接下载
- **流式下载**：大文件流式输出，避免内存溢出
- **断点续传**：支持 Range 请求，实现断点续传

### 3. 本地文件模型 `LocalFile`

封装文件元信息：

```java
LocalFile {
    originalName  // 原始文件名
    fileName      // 存储文件名
    suffix        // 后缀
    path          // 存储路径
    size          // 文件大小
    mimeType      // MIME 类型
}
```

### 4. 文件配置 `DlzFileProperties`

通过 YAML 配置：

```yaml
dlz:
  boot:
    file:
      upload-path: /data/upload
      max-size: 10MB
      allowed-suffix: jpg,png,pdf
      compress-image: true
```

### 5. 静态资源映射

自动将上传目录映射为静态资源路径，上传后的文件可通过 URL 直接访问。

## 使用场景

- **头像上传**：用户上传头像，自动压缩并生成访问 URL
- **附件上传**：合同、报告等文件上传与下载
- **图片处理**：上传图片自动压缩、生成缩略图
- **文件管理**：后台文件列表、删除、预览
- **富文本编辑器**：图片/视频上传接口

## 关键类

| 类名 | 说明 |
|---|---|
| `DlzFileUtil` | 文件上传下载工具 |
| `FileUploadUtils` | 上传辅助工具 |
| `LocalFile` | 本地文件模型 |
| `DlzFileProperties` | 文件配置属性 |
| `FtpUtil` | FTP 文件传输（远程存储） |

## 注意事项

- 生产环境建议将上传目录挂载到独立磁盘或对象存储
- 文件名使用 UUID 避免冲突，不要直接使用用户上传的原始文件名
- 图片压缩会改变文件大小，若需保留原图，建议配置开关
- FTP 工具用于远程文件服务器场景，配置信息从参数缓存读取
