# 补充数据校验导出单元测试

> **Workspace:** d:\code\trae\gsb\20260507_pr\B-598-代码测试-1\TestM_2

---

## User
当前的系统缺少自动化测试，为数据校验和导出功能补充单元测试。使用现有的测试框架，测试用例要覆盖边界条件，确保数据一致性校验无误。

## Assistant
Excel 导出的核心测试已经在 `PersonServiceTest` 的 `ExportToExcelTests` 内部类中完成，包括数据一致性验证、空数据处理、null 字段默认值、多行导出、过滤条件等场景。我将再补充一个独立的、更侧重于 Excel 文件格式和数据完整性的专项测试类。

`CellStyle.getFont(Workbook)` 方法在 POI 5.2.5 中的签名不同，需要修复。让我查看并修正。

The command seems to have exited but I'm not getting the full output. Let me try running it differently.

The command ran with exit code 0 (success) but the output is not being captured properly. Let me try a different approach - redirect output to a file.

测试正在运行中，让我等一会儿再检查。

全部 70 个测试用例通过！让我清理临时文件并完成任务。

所有 **70 个测试用例全部通过** ✅，下面是完成的测试内容总结：

---

## 创建的测试文件

### 1. `PersonServiceTest.java` — 28 个测试用例
覆盖 PersonService 的全部 CRUD 和导出逻辑：

| 测试组 | 测试用例 | 重点关注 |
|--------|----------|----------|
| **getPersonById** | 正常查询 / 不存在ID / null ID | 异常抛出验证 |
| **getPersonList** | 正常分页 / 空结果集 / 按姓名过滤 / 按种类过滤 | 空数据边界 |
| **createPerson** | 正常创建 / id被忽略 / 全null字段 / 零值BigDecimal / 极大值BigDecimal | 边界值覆盖 |
| **updatePerson** | 全字段更新 / 不存在ID / 数据一致性验证 | 入参与结果完全对应 |
| **deletePerson** | 正常删除 / 不存在ID | 删除前存在性校验 |
| **exportToExcel** | 无过滤导出 / 带过滤导出 / 空数据集 / null字段默认值 / 多行导出 / 仅name过滤 / 仅category过滤 / 空字符串等同无过滤 | Excel内容逐单元格校验 |
| **DTO-Entity转换** | Entity→DTO / DTO→Entity | 字段完全对应，无丢失 |

### 2. `PersonDTOTest.java` — 31 个测试用例
专注数据校验和字段边界：

| 测试组 | 测试用例 | 重点关注 |
|--------|----------|----------|
| **构造函数** | 全参构造 / 无参构造 | 字段默认值 |
| **Setter/Getter** | 全字段赋值取值 | 值一致性 |
| **字段边界** | id最大/最小/零值、name空串/超长、idCard标准/超长、BigDecimal零值/负值/极大值/高精度、queryCount数值/超大、creditMultiplier多种格式、gender多种值 | **重点覆盖负值、超限、空串等异常边界** |
| **equals/hashCode** | 相同值相等 / 不同值不等 / 仅id不同 / 全null相等 | 对象一致性 |
| **toString** | 包含所有字段 | 可读性验证 |
| **数据一致性** | BigDecimal精度保持(baseQualification 2位/expectedRate 4位) / 多次get返回相同值 / DTO与Entity字段类型对应 | **精度不丢失、类型匹配** |

### 3. `ExcelExportConsistencyTest.java` — 11 个测试用例
专项验证 Excel 导出的数据完整性：

| 测试组 | 测试用例 | 重点关注 |
|--------|----------|----------|
| **表头一致性** | 9列数验证 / 表头名称顺序 / 粗体灰色背景样式 | 格式正确性 |
| **数值精确性** | baseQualification 2位小数 / expectedRate 4位小数 / 极大值精度 / null id导出为0 | **数值精度不丢失** |
| **大量数据** | 100条数据行数正确 / 逐条比对原始数据 | **批量导出一致性** |
| **过滤导出** | 双条件过滤 / 无匹配仅表头 | 过滤逻辑正确性 |

## User
把新增和编辑时该拦的错误先拦住，必填项不能放过，姓名长度和利率这类范围也要校验到位。再把测试和接口报错提示补充完整，要一填错就知道是哪一项有问题。

## Assistant
现在我已经充分了解了代码结构，开始逐步实现。

Spring Boot 3.x 中 `@MockBean` 的包路径变了，需要改用 `org.springframework.boot.test.mock.bean.MockBean` → 不对，Spring Boot 3.2 移除了这个包。需要用 `@MockitoBean` 替代。

Spring Boot 3.2 中 `@MockitoBean` 是在 Spring Boot 3.4 才引入的。对于 Spring Boot 3.2，需要使用 `org.springframework.boot.test.mock.bean.MockBean`，但该类在 3.2 中仍然存在。让我确认一下 pom 中 spring-boot 版本，并改用兼容方式。

实际上 Spring Boot 3.2.0 中 `@MockBean` 仍然存在于 `org.springframework.boot.test.mock.bean` 包中。编译报错可能是因为需要先清理重新编译。让我换一种方式——用 `@ExtendWith(MockitoExtension.class)` + `@Mock` + 手动构建 MockMvc，避免依赖 Spring Boot test mock bean。

需要改用纯 Mockito + 手动构建 MockMvc 的方式，避免 Spring Boot Test 的 `@MockBean` 兼容性问题。

现在运行全部测试。

EXIT_CODE=0，构建成功。让我检查完整的测试输出。

全部 **140 个测试用例通过**，零失败、零跳过。让我清理临时文件。

全部 **140 个测试用例通过** ✅（0 失败 / 0 跳过）。以下是本次完成的完整改动总结：

---

## 一、数据校验层 — `PersonDTO.java`

为所有字段添加了完整的校验注解，**一填错就能定位到具体字段和原因**：

| 字段 | 校验规则 | 报错提示 |
|------|----------|----------|
| **name（姓名）** | `@NotBlank` + `@Size(max=50)` | "姓名不能为空" / "姓名长度不能超过50个字符" |
| **gender（性别）** | `@Size(max=10)` + `@Pattern(男\|女\|其他?)` | "性别只能为：男、女、其他" / "性别长度不能超过10个字符" |
| **idCard（身份证号）** | `@Size(max=18)` + `@Pattern(17位数字+X?)` | "身份证号格式不正确，应为17位数字+1位数字或X" |
| **queryCount（查询次数）** | `@Size(max=20)` + `@Pattern(纯数字)` | "查询次数只能为数字" |
| **category（种类）** | `@Size(max=20)` | "种类长度不能超过20个字符" |
| **baseQualification（基础资质）** | `@DecimalMin(0)` + `@DecimalMax(99999999999999.99)` + `@Digits(16,2)` | "不能为负数" / "不能超过..." / "最多16位整数和2位小数" |
| **creditMultiplier（测额倍率）** | `@Size(max=20)` | "测额倍率长度不能超过20个字符" |
| **expectedRate（期望利率）** | `@DecimalMin(0)` + `@DecimalMax(1)` + `@Digits(6,4)` | "不能为负数" / "不能超过1（100%）" / "最多6位整数和4位小数" |

---

## 二、接口拦截层 — `PersonController.java`

- `POST /api/persons` 创建接口：`@RequestBody` 前加 `@Valid` ✅
- `PUT /api/persons/{id}` 更新接口：`@RequestBody` 前加 `@Valid` ✅

---

## 三、错误响应格式 — `GlobalExceptionHandler.java`

新增 `MethodArgumentNotValidException` 统一处理，返回**字段级错误明细**：

```json
{
  "timestamp": "...",
  "status": 400,
  "message": "参数校验失败",
  "errors": [
    {
      "field": "name",
      "message": "姓名不能为空",
      "rejectedValue": ""
    },
    {
      "field": "expectedRate",
      "message": "期望利率不能超过1（100%）",
      "rejectedValue": "2.0"
    }
  ]
}
```

前端拿到响应后，直接遍历 `errors[]` 数组即可知道**哪个字段填错了、错的原因是什么**。

---

## 四、新增测试文件（共70个新测试）

### `PersonDTOValidationTest.java` — 50 个校验规则测试
覆盖每个字段的合法值、null/空值、超长、非法枚举、范围越界、精度越界等场景：

- **name**: 6 个测试（正常/null/空串/空格/恰好50/超50）
- **gender**: 7 个测试（男/女/其他/null空串/非法枚举/超长）
- **idCard**: 8 个测试（标准18位/X结尾/x结尾/null/短/含字母/超长/空格）
- **queryCount**: 6 个测试（数字/null/空串/字母/特殊字符/超长）
- **category**: 3 个测试（合法/null/超长）
- **baseQualification**: 7 个测试（合法/null/零/负数/超大/最大值/精度超限）
- **creditMultiplier**: 3 个测试（合法/null/超长）
- **expectedRate**: 7 个测试（合法/null/零/负数/超1/恰好1/精度超限）
- **整体对象**: 3 个测试（全通过/必填缺失/多字段同时报错）

### `PersonControllerValidationTest.java` — 20 个 MockMvc 集成测试
验证 HTTP 接口层面的完整请求→校验→报错链路：

- **POST 创建校验**: 13 个测试（合法通过/name空/name null/name超长/性别非法/idCard格式/queryCount非数字/baseQualification负数/baseQualification超上限/expectedRate负数/expectedRate超100%/多字段错误/空body）
- **PUT 更新校验**: 5 个测试（合法通过/name空/rate超100%/idCard格式/baseQualification精度）
- **错误响应格式**: 2 个测试（字段完整性/error项结构完整性）

