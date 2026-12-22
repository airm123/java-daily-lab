# Day 1 批改

提交：`d8d7281`（day01）

## 结论

4 个自检里预计 3 个 PASS、1 个 FAIL。任务 2、3 做对了，任务 1 还差「排序」这一步，笔记还没写完。改完这两处 Day 1 就过关。

## 逐项

### 任务 1 词频统计：未完成

计数写对了，但最后直接 `return new LinkedHashMap<>(frequency);`，没有按次数排序。
HashMap 的遍历顺序由哈希桶位置决定，和次数、插入顺序都无关，所以输出顺序是不可靠的，这次自检大概率是 FAIL（期望 `{java=3, ai=2, spring=1}`）。

改法提示：

1. 计数时先用 `LinkedHashMap`，这样能记住单词第一次出现的顺序（题目要求次数相同时保持这个顺序）。
2. 把 `entrySet` 拿出来，按 `value` 从大到小排序。排序是稳定的，次数相同的会保持原来的先后。
3. 排好后依次放进一个新的 `LinkedHashMap` 返回。

### 任务 2a 保序去重（集合版）：通过

`new LinkedHashSet<>(list)` 再转回 ArrayList，思路对。
小毛病：变量名 `linkedList` 起得不好，它是 Set 不是 List，改成 `set` 或 `deduped` 更清楚。

### 任务 2b 保序去重（Stream 版）：通过

`stream().distinct().toList()` 正确，distinct 对有序流保序。
小毛病：`toList()` 已经是 List 了，再包一层 `new ArrayList<>(collect)` 没必要；另外 `toList()` 返回的是不可变列表，如果调用方要增删元素要注意，这次没关系。

### 任务 3 equals/hashCode：通过

只用 `id` 判断，`equals` 和 `hashCode` 保持一致，HashSet 去重正确。
可以想一下：`getClass() != o.getClass()` 和 `instanceof` 有什么区别，子类场景下哪个更合适？面试会问。

### 笔记 notes/day01.md：未完成

第 1 题只写了「ArrayList扩容」四个字，第 2、3 题和复盘都是空的。用自己的话每题写 2-3 句就行，这是把「会写」变成「能讲」的关键一步，面试就靠这个。

参考要点（先自己想，再对照）：

1. ArrayList 底层是数组，默认初始容量 10（第一次 add 时才分配），满了扩到原来的 1.5 倍，扩容要复制旧数组，所以频繁扩容费性能，知道大概数量时可以指定初始容量。
2. HashMap put：算哈希、定位桶、桶空直接放、桶里有元素就比较 key，相同则覆盖，不同则挂链表（太长转红黑树），元素太多就扩容重哈希。哈希冲突就是不同 key 落到同一个桶，靠链表/红黑树解决。
3. HashMap/HashSet 先用 hashCode 定位桶，再用 equals 比较。只重写 equals 不重写 hashCode，两个「相等」的对象可能进不同桶，去重和查找就失效了。

### 代码风格小提醒

- `import java.util.*;` 通配符导入在公司项目里一般不推荐，IDEA 可以自动优化导入（Ctrl+Alt+O）。
- `Collectors` 导入了没用上，删掉。
- `new HashMap<String, Integer>()` 可以简写成 `new HashMap<>()`。

## 下一步

1. 修任务 1 的排序，运行 main 确认 4 个 PASS。
2. 补完 notes/day01.md 的 3 个问题和复盘。
3. 推送后告诉 Muse，再定 Day 2。
