# System connections and feedback

## Module diagram

```mermaid
flowchart LR
    User[Student or reviewer] --> Menu[main and displayMenu]
    Menu --> Add[addIncident]
    Add --> Validation[readInt readText isValidId isValidDate]
    Validation --> Store[storeIncident]
    File[incidents.txt] --> Load[loadIncidents and row validation]
    Load --> Store
    Store --> Risk[calculateRiskScore and classifyRisk]
    Store --> Arrays[Seven parallel arrays and incidentCount]
    Risk --> Arrays
    Arrays --> Views[Display and ID search]
    Arrays --> Stats[buildStatistics]
    Arrays --> Repeats[buildRepeatedSystems]
    Arrays --> Save[saveIncidents and writeTextFile]
    Save --> File
    Stats --> Report[generateSummaryReport]
    Repeats --> Report
    Arrays --> Report
    Report --> Text[summary_report.txt]
    Views --> User
    Report --> User
```

Arrows show data or calls; `storeIncident` remains responsible for writing a consistent record. The risk method returns a category to that caller rather than independently editing all arrays.

## How one incident affects the result

1. The user enters impact 3 and urgency 2 for INC001. Validation keeps these values in the permitted range.
2. The values are passed as method parameters. `calculateRiskScore` returns 5, and `classifyRisk` returns HIGH.
3. `storeIncident` writes all seven fields at index 0 and increments `incidentCount`.
4. Statistics visit that occupied index and increment `highCount`. With three sample incidents, the percentage becomes `1 * 100.0 / 3 = 33.33%` when displayed.
5. Repeated-system processing counts Web Server at two indices. The report combines that result with category statistics and record details.

## Cause and effect

| Change or error | Immediate effect | Downstream effect |
| --- | --- | --- |
| Enter impact 1 instead of 3 for INC001 | Score changes from 5 to 3 | Category changes HIGH → LOW; sample HIGH percentage changes from 33.33% to 0.00% |
| Change thresholds | classifyRisk can return different labels | Reloaded labels and future statistics change; existing reports must be regenerated |
| Increment incidentCount before storing all fields | Loops may visit a partial record | Incorrect output or null access; prevented by committing fields before incrementing |
| Accept duplicate IDs | One reported event may be counted twice | Inflated totals, risk percentage or repeated-system counts; prevented by duplicate checks |
| Spell the same system differently | Equality comparison treats names as different | Repeated incidents may be missed; user review and consistent naming are necessary |
| Save fails | writeTextFile returns false | Unsaved flag stays true; exit-save returns to menu so user can respond |
| Load contains one bad row | Row validation rejects it | Later valid rows can still contribute to summaries; skipped counts explain missing records |
| Generate report, then add an incident | Old report remains on disk | User must choose option 8 again to bring the report up to date |

## Human feedback cycle

```mermaid
flowchart LR
    A[Enter reported incidents] --> B[Validate and classify]
    B --> C[Show risk and repeated systems]
    C --> D[Human reviews records and possible causes]
    D --> E[Human checks data quality and considers action outside this program]
    E --> F[Record later incidents with new unique IDs]
    F --> B
```

For example, two Web Server incidents draw a human reviewer's attention. The reviewer can check the original reports and consider preventive action outside this program. Later records allow the reviewer to inspect new summaries. The application does not implement those preventive actions, prove their effectiveness, or compare time windows automatically. If inaccurate input is treated as reliable evidence, the feedback cycle can direct attention to the wrong system.

中文说明：输入通过验证后进入分类方法，再以同一个下标写入七个数组。统计和报告依赖这些数组，因此输入错误会传递到风险类别与汇总结果。报告帮助使用者复核资料、考虑外部处理措施；随后录入的新事件又进入下一轮统计。这个反馈循环包含人的判断，程序不会自动检测攻击、修复系统或证明安全改善。
