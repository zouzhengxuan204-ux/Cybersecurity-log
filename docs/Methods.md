# Methods and their purposes 方法说明

All methods are in `CybersecurityIncidentSystem`. `static` allows `main` to call them without creating an application object. Shared arrays hold the session; method parameters carry the particular values needed by an operation. `void` means no result is returned. Helpers assume validated inputs when stated below.

| Method and parameters | Return | English explanation | 中文说明 |
| --- | --- | --- | --- |
| `main(String[] args)` | `void` | Entry point; creates Scanner, prints startup information, repeats menu, dispatches actions, offers save on exit, handles ended input, and closes Scanner. Arguments are unused. | 程序入口；创建 Scanner，循环显示菜单，调用功能，退出前询问保存，处理输入结束并关闭 Scanner。args 未使用。 |
| `displayMenu()` | `void` | Prints the nine available choices. | 输出 0–8 的菜单选项。 |
| `readLine(Scanner input, String prompt)` | `String` | Prints prompt and returns a trimmed whole input line. An ended stream propagates to main. | 显示提示，读取整行并去除首尾空白；输入流结束由 main 处理。 |
| `readInt(Scanner input, String prompt, int minimum, int maximum)` | `int` | Repeats until a line parses as an integer within inclusive bounds; catches number format errors. | 反复读取，直到得到范围内整数；捕获非整数或溢出错误。 |
| `isValidText(String text)` | `boolean` | Checks length 1–80, no pipe separator, and no control characters. Caller trims first. | 检查文本长度、分隔符和控制字符；调用者先去除首尾空白。 |
| `readText(Scanner input, String prompt)` | `String` | Uses readLine and isValidText until valid system/type text is entered. | 组合读取和验证方法，直到系统名或事件类型合法。 |
| `isValidId(String id)` | `boolean` | Checks the allowed ID pattern and length; does not check uniqueness. | 检查编号字符和长度；不负责检查重复。 |
| `isValidDate(String date)` | `boolean` | Checks exact date shape and uses LocalDate to reject impossible calendar dates and year zero. | 检查日期格式，再使用 LocalDate 检查真实日期并拒绝年份 0000。 |
| `addIncident(Scanner input)` | `void` | Checks capacity, collects and validates all fields, rejects duplicate IDs, then stores one complete incident. | 检查容量，收集并验证所有字段，拒绝重复编号，最后一次性存入完整记录。 |
| `storeIncident(String id, String system, String type, String date, int impact, int urgency)` | `void` | Writes seven arrays at incidentCount, calculates category, increments count, and marks session changed. Caller must check validity, uniqueness, and capacity. | 在七个数组的同一位置写入字段，计算风险，增加数量并标记变更；调用前必须完成检查。 |
| `findIncidentIndex(String id)` | `int` | Linear search ignoring case; returns the matching index or −1. | 忽略大小写顺序查找；找到返回下标，否则返回 −1。 |
| `calculateRiskScore(int impact, int urgency)` | `int` | Adds two validated indicator values. | 把已验证的影响等级和紧急等级相加。 |
| `classifyRisk(int impact, int urgency)` | `String` | Gets score, compares two named thresholds, returns LOW/MEDIUM/HIGH. Inputs must already be 1–3. | 计算分数，与两个阈值比较并返回风险类别；输入须已验证为 1–3。 |
| `formatIncident(int index)` | `String` | Builds a readable record with score/category. Caller supplies an occupied index. | 根据有效下标，生成包含分数和类别的记录文本。 |
| `displayAllIncidents()` | `void` | Handles empty storage or loops over occupied indices and prints formatted records. | 空数组时给出提示，否则逐条输出记录。 |
| `searchIncident(Scanner input)` | `void` | Reads search ID, calls findIncidentIndex, prints a record or not-found message. | 读取查询编号，调用查找方法，输出记录或未找到提示。 |
| `buildStatistics()` | `String` | Counts each category with switch, calculates a double percentage with a zero-total guard, returns formatted results. | 用 switch 统计各风险类别，避免除以零，计算 double 百分比并返回文本。 |
| `buildRepeatedSystems()` | `String` | Uses nested loops to count each distinct system once; returns names occurring at least twice. | 用嵌套循环确保每个系统只统计一次，返回出现至少两次的系统。 |
| `writeTextFile(String fileName, String content)` | `boolean` | Writes UTF-8 to a temporary path, replaces target, returns success/failure, and reports file errors. | 将 UTF-8 内容写入临时文件，再替换目标；返回成功与否并处理文件错误。 |
| `saveIncidents()` | `boolean` | Serialises all records, calls writeTextFile, and clears changed flag only on success. | 将全部记录转为分隔文本并保存，仅在成功后清除未保存标记。 |
| `loadIncidents()` | `void` | Reads lines, validates seven fields, skips duplicates/invalid/excess rows, recalculates risk, appends valid rows, and prints totals. | 逐行读取，检查七个字段，跳过重复、错误或超容量记录，重新计算风险并显示导入结果。 |
| `generateSummaryReport()` | `void` | Reuses statistics, repeated-system and record formatters; prints and saves the complete report. | 复用统计、重复系统和记录格式方法，显示并保存完整报告。 |

## Trace a call 调用示例

`addIncident(input)` obtains impact `3` and urgency `2`. It passes them to `storeIncident(...)`, which calls `classifyRisk(3, 2)`. That method calls `calculateRiskScore(3, 2)` and receives integer `5`, then returns String `"HIGH"`. The caller stores that returned category at the incident's shared index.

`addIncident(input)` 获取影响等级 3 和紧急等级 2，将它们作为参数传给 `storeIncident(...)`。后者调用 `classifyRisk(3, 2)`；分类方法调用 `calculateRiskScore(3, 2)` 得到整数 5，再返回字符串 `"HIGH"`，最后把类别存入该记录对应的数组位置。

The score method's parameters are local copies of primitive values. Changing a local variable would not change the array entry automatically. By contrast, assigning `impactLevels[index]` directly changes shared application state. This distinction is useful when explaining parameters and variable scope.

分数方法的 int 参数是数值的副本。修改局部参数不会自动修改数组中的值；直接给 `impactLevels[index]` 赋值才会修改共享记录。解释参数和变量作用域时，应区分这两种情况。
