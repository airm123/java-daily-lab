# Day 1：Java 集合摸底与补强

预计 60-90 分钟。目标：搞清 ArrayList、HashMap、HashSet 的常用用法和底层逻辑。

## 代码写在哪

`src/main/java/com/wangya/day01/Day01.java`，只完成标了 TODO 的 4 处。
写完运行 `main`，控制台出现 4 个 PASS 就是结果对了。

## 任务

1. 词频统计：统计每个单词出现次数，按次数从高到低返回；次数相同时保持第一次出现的顺序。
   例：`["java", "ai", "java", "spring", "ai", "java"]` -> `{java=3, ai=2, spring=1}`
2. 保序去重，写两版：集合版 + Stream 版。
   例：`[3, 1, 3, 2, 1, 4]` -> `[3, 1, 2, 4]`
3. 给 `User` 类重写 `equals` 和 `hashCode`，只用 `id` 判断相等。
   两个 id 相同、name 不同的 User 放进 HashSet 后只剩 1 个。

## 检查问题（答案写到 notes/day01.md）

1. ArrayList 扩容是怎么扩的？
2. HashMap 的 put 流程大概是怎样的？哈希冲突怎么处理？
3. 为什么重写 equals 时必须重写 hashCode？

用自己的话写，每题 2-3 句就行。卡住超过 15 分钟就把代码和报错发给 Muse，别硬扛。
