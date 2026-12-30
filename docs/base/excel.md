# excel — Excel 导入导出

## 能力概述

基于 Alibaba EasyExcel 封装，提供 Excel 导入导出的一站式解决方案。屏蔽 EasyExcel 底层细节，提供统一的导入器接口、监听器封装和导出工具。

## 核心功能

### 1. Excel 导出

`ExcelUtil` 提供静态方法，支持：

- **模板导出**：指定模板文件 + 数据填充
- **直接导出**：根据 List 数据直接生成 Excel
- **大数据导出**：流式写入，避免内存溢出
- **多 Sheet 导出**：一个文件多个 Sheet

```java
ExcelUtil.export(response, "用户列表", User.class, userList);
```

### 2. Excel 导入

`ExcelImporter` 统一导入接口：

```java
public interface ExcelImporter<T> {
    List<T> importExcel(InputStream inputStream, Class<T> clazz);
}
```

- 支持自定义校验逻辑
- 支持错误行收集与返回

### 3. 导入监听器 `DataListener`

EasyExcel 的 `ReadListener` 封装：

- 批量读取，减少内存占用
- 实时校验，错误行单独收集
- 读取完成后返回成功数据和错误数据

### 4. 导入异常处理

`ExcelException`：

- 导入格式错误
- 必填字段缺失
- 数据类型不匹配

统一抛出 `ExcelException`，由全局异常处理返回友好提示。

## 使用场景

- **数据批量导入**：用户通过 Excel 批量录入数据，如用户导入、订单导入
- **报表导出**：业务数据导出为 Excel 报表，如销售报表、用户列表
- **数据迁移**：系统间通过 Excel 进行数据迁移
- **模板下载**：提供标准 Excel 模板供用户下载填写
- **大数据导出**：百万级数据分页流式导出，避免 OOM

## 关键类

| 类名 | 说明 |
|---|---|
| `ExcelUtil` | Excel 导出工具 |
| `ExcelImporter` | Excel 导入接口 |
| `DataListener` | EasyExcel 导入监听器 |
| `ImportListener` | 导入监听扩展 |
| `ExcelException` | Excel 异常 |

## 注意事项

- 导入时建议前端限制文件大小和格式（`.xlsx` / `.xls`）
- 大数据导出建议使用流式写入，避免全量加载到内存
- 日期字段在 Excel 中可能格式不一致，导入时做好格式化校验
