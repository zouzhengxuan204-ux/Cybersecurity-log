# Application walkthrough in English and Chinese

CSS3100 · Problem 27

## 1. How the program starts 程序如何开始

**English.** Java starts at `public static void main(String[] args)`. The class has seven arrays of length 100 and an `incidentCount` initially equal to zero. `main` creates a Scanner, explains the provisional rules, and prints the current data folder. A `do-while` loop displays the menu, and a `switch` calls the chosen method. After the operation returns, the loop displays the menu again. Choosing 0 exits, with a save question if the session has changed.

**中文。** Java 从 `public static void main(String[] args)` 开始执行。类中有七个长度为 100 的数组，`incidentCount` 初始为 0。`main` 创建 Scanner，显示暂定规则和数据文件夹。`do-while` 循环反复显示菜单，`switch` 根据选项调用方法。功能执行完后回到菜单。选择 0 时退出；如果本次会话有变更，会先询问是否保存。

Start by choosing 7 to load the examples. Starting a new process does not automatically load a file. Arrays disappear when a process exits; files remain.

首次演示可以选择 7 导入示例。每次重新运行时不会自动读取文件。数组中的数据只存在于当前进程内，退出后消失；文件可以保留下来。

## 2. Trace one incident 跟踪一条记录

**English.** Choose 1 and enter INC001, Web Server, Brute Force Attack, 2026-11-26, impact 3, urgency 2. `addIncident` checks capacity and the ID, reads text, checks the date, and asks for integer levels. It holds the input in local variables until every field is valid. Then `storeIncident` writes all arrays at one shared index. This makes a partly entered incident unable to affect statistics.

**中文。** 选择 1，依次输入 INC001、Web Server、Brute Force Attack、2026-11-26、影响等级 3、紧急等级 2。`addIncident` 先检查容量和编号，再读取文字、验证日期并读取整数等级。所有字段验证完成前，内容只保存在局部变量中。最后 `storeIncident` 才把字段写入七个数组的同一个下标位置。因此，未输入完整的事件不会参与统计。

```text
incidentIds[0]     = "INC001"
affectedSystems[0] = "Web Server"
incidentTypes[0]   = "Brute Force Attack"
incidentDates[0]   = "2026-11-26"
impactLevels[0]    = 3
urgencyLevels[0]   = 2
riskCategories[0] = "HIGH"
incidentCount     = 1
```

The next incident uses index 1. An index identifies a position; an incident ID is a String used to search. They are different things.

下一条事件使用下标 1。下标表示数组位置；事件编号是用于查询的字符串，两者不是同一个概念。

## 3. How methods cooperate 方法如何配合

**English.** A method name expresses an operation. A parameter supplies its input; a return value supplies its result. `calculateRiskScore(3, 2)` receives two int values and returns 5. `classifyRisk(3, 2)` uses that score and returns the String `"HIGH"`. `findIncidentIndex("INC001")` returns an index such as 0, or −1 when no match exists. A `void` method such as `displayAllIncidents()` performs its action without returning a value.

**中文。** 方法名称表示操作，参数向方法提供输入，返回值把结果交回调用者。`calculateRiskScore(3, 2)` 接收两个 int，返回 5；`classifyRisk(3, 2)` 使用分数并返回字符串 `"HIGH"`。`findIncidentIndex("INC001")` 返回记录下标，例如 0；找不到则返回 −1。`displayAllIncidents()` 的返回类型为 `void`，表示执行操作但不返回结果。

Read [Methods.md](Methods.md) for a bilingual explanation of **every one of the 22 methods**, including parameters, returned values, and side effects. Practice following this call chain:

请查看 [Methods.md](Methods.md)，其中逐一说明了全部 **22 个方法** 的参数、返回值和作用。练习跟踪下面的调用关系：

```text
main → addIncident → storeIncident → classifyRisk → calculateRiskScore
main → generateSummaryReport → buildStatistics / buildRepeatedSystems / formatIncident
main → saveIncidents → writeTextFile
main → loadIncidents → validation → storeIncident
```

## 4. Arrays and loops 数组与循环

**English.** Each of the seven arrays stores one field for many incidents. The fields at the same index belong together. `incidentCount` tells loops how many positions contain records. Displaying all records uses `for (int i = 0; i < incidentCount; i++)`. Searching uses the same pattern but returns immediately when an ID matches. File loading uses a `while` loop until the reader reaches the end of the file.

**中文。** 每个数组存放所有事件的某一种字段；七个数组中相同下标的值组成一条事件。`incidentCount` 告诉循环有多少有效记录。显示全部记录时使用 `for (int i = 0; i < incidentCount; i++)`。查找编号也使用类似循环，只是在找到后立即返回。读取文件时用 `while` 循环，直到文件结束。

Repeated-system detection uses nested loops. Before counting a system, the program checks whether that name appeared at an earlier index. If it did, the system was already processed. Otherwise, another loop counts all its records. This prevents Web Server from being printed twice when it has two incidents.

查找重复系统使用嵌套循环。统计某个系统前，先检查前面的记录是否已出现该名称；如果出现过，说明已经统计过。如果没有，再遍历全部记录来计数。这样 Web Server 即使有两条事件，也只输出一行统计结果。

## 5. Selection and risk classification 条件判断与风险分类

**English.** The score is `impact + urgency`. After validation guarantees each is 1–3, the possible score is 2–6. An `if / else if / else` checks from the lowest category upward:

**中文。** 分数等于 `impact + urgency`。验证保证两个等级都是 1–3，所以总分只能是 2–6。程序通过 `if / else if / else` 从低风险开始判断：

```java
if (score <= LOW_MAX_SCORE) {
    return "LOW";
} else if (score <= MEDIUM_MAX_SCORE) {
    return "MEDIUM";
} else {
    return "HIGH";
}
```

With thresholds 3 and 4, score 3 is LOW, score 4 is MEDIUM, score 5 is HIGH. The second branch does not need `score > 3` because reaching it already means the first condition was false. These thresholds are assumptions pending confirmation by the lecturer.

阈值暂定为 3 和 4，因此 3 分是 LOW、4 分是 MEDIUM、5 分是 HIGH。第二个分支不必再写 `score > 3`，因为能进入这里就说明第一个条件不成立。这些阈值是项目假设，尚未得到老师确认。

## 6. Statistics 统计计算

**English.** `buildStatistics` starts three counters at zero and examines every stored category using switch. For three sample records, each counter ends at one. The percentage is `highCount * 100.0 / incidentCount`. The decimal literal `100.0` makes it double arithmetic; `String.format` displays two decimal places. When the count is zero, the method leaves the percentage at 0.0 to avoid division by zero.

**中文。** `buildStatistics` 把三个计数器初始化为 0，再通过 switch 逐条统计风险类别。三个示例中，各类数量都是 1。高风险百分比为 `highCount * 100.0 / incidentCount`。使用 `100.0` 会进行 double 运算，然后用 `String.format` 显示两位小数。如果总数为 0，就保留百分比 0.0，避免除以零。

## 7. Reading and writing files 文件读写

**English.** Saving builds one line per incident with seven fields separated by `|`. UTF-8 encoding preserves text such as Chinese system names. `writeTextFile` writes a temporary file first, then replaces the destination. It returns true only when the operation succeeds. Saving replaces the entire data file with the current session; it does not append one line to the old file.

**中文。** 保存时，每条事件转换成一行文本，七个字段之间用 `|` 分隔。UTF-8 编码可以保存中文系统名称。`writeTextFile` 先写临时文件，再替换目标文件，成功后才返回 true。保存会用当前会话中的全部记录覆盖原数据文件，并不是向旧文件末尾追加一行。

Loading uses a BufferedReader to read lines. Each line is split into seven fields, validated, checked for duplicates and capacity, and then passed to `storeIncident`. The category is recalculated using current rules. Loading merges records: if the session already has an ID, its existing record wins. Blank lines are ignored. Invalid rows are reported and skipped.

读取使用 BufferedReader 逐行处理。每行拆分为七个字段，验证后检查重复编号和容量，再调用 `storeIncident`。风险类别按照当前规则重新计算。导入采用合并方式：若编号已存在，保留会话里的记录。空行忽略，错误行显示原因并跳过。

`generateSummaryReport` combines existing formatting methods, so the report and console statistics use the same calculations. The report is a snapshot; select 8 again after changing records. A report does not itself save the incident data file.

`generateSummaryReport` 复用已有的格式和统计方法，所以报告与控制台使用相同计算。报告是生成时的数据快照；记录变化后，应重新选择 8。生成报告本身不会保存事件数据文件。

## 8. Invalid input 错误输入处理

**English.** All Scanner input is read as a whole line. For a numeric prompt, `Integer.parseInt` converts the line. Text such as `abc`, a decimal, or an overflowing integer raises `NumberFormatException`, which prints feedback and retries. A valid integer outside 1–3 also retries. This avoids mixing `nextInt()` and `nextLine()`.

**中文。** Scanner 始终按整行读取。需要数字时，使用 `Integer.parseInt` 转换。输入 `abc`、小数或超出 int 范围的整数，会触发 `NumberFormatException`，程序捕获后给出提示并重新输入。整数不在 1–3 范围内，也会要求重输。这种方法避免混用 `nextInt()` 和 `nextLine()`。

Dates are checked for both shape and calendar meaning, so `2026-02-29` is rejected while `2024-02-29` is accepted. Duplicate IDs are rejected without case sensitivity. File exceptions produce messages and return control to the menu. If console input ends, main closes the Scanner and reports that unsaved changes were not written; it does not pretend to have saved them.

日期既检查格式，也检查实际日历，因此 `2026-02-29` 无效，而 `2024-02-29` 有效。编号忽略大小写检查重复。文件异常会给出提示并返回菜单。如果控制台输入流结束，main 会关闭 Scanner，并说明未保存的更改没有写入文件，不会声称保存成功。

## 9. Demonstration practice 演示练习

1. **Introduce / 介绍：** “This program records reported incidents and supports human review. / 本程序记录已报告事件，辅助人工分析。”
2. **Load / 导入：** Choose 7. Explain that text lines become array entries. / 选择 7，说明文本行如何转换为数组记录。
3. **Display and search / 显示和查询：** Choose 2, then 3 with `inc001`. Explain the shared index and linear search. / 选择 2，再选择 3 输入 `inc001`，解释共同下标和顺序查找。
4. **Summarise / 汇总：** Choose 4 and 5. Explain 33.33% and Web Server's count of two. / 选择 4 和 5，解释 33.33% 和 Web Server 的两条记录。
5. **Validate / 验证：** Choose 1, try an existing ID, then a new ID. Try impact `abc` and `4` before a valid value. / 选择 1，先输入已有编号再输入新编号；影响等级先输入 `abc` 和 `4`，再输入合法数字。
6. **Persist / 保存：** Choose 6 and 8, exit, restart, and choose 7. Explain why arrays alone do not persist. / 选择 6 和 8，退出后重新运行并选择 7，说明为什么仅有数组不能永久保存数据。
7. **Discuss limits / 说明限制：** State the 100-record limit and provisional scoring rules; explain that no attacks are detected automatically. / 说明容量限制为 100，评分规则暂定，程序不自动检测攻击。

Practice questions: Why is the first index zero? Why return −1 for a failed search? Why use 100.0? Why must a duplicate be rejected before incrementing the count? Why is the report regenerated after data changes? Which constants and tests need updating if the lecturer changes the rules?

自测问题：为什么第一个下标为 0？为什么查找失败返回 −1？为什么使用 100.0？为什么增加记录数量前必须先排除重复编号？数据变化后为什么要重新生成报告？老师修改规则后，需要更新哪些常量和测试？
