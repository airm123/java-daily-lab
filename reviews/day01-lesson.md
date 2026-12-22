# Day 1 完整讲解：集合底层

目标是 Java 进阶，不只是会 CRUD。每一题都按三层讲：底层是什么、代码为什么这么写、面试怎么说。术语先用具体例子讲清。

## 地基：哈希、桶、HashMap 到底是什么

先想一个问题：List 里存了 1 万个用户，要找 id=9527 的那个，只能从头一个一个比，最坏比 1 万次。这就是 List 查找慢的原因。

HashMap 的思路是：不找，直接算出它在哪。它底层是一个数组，可以想象成一排带编号的储物柜，比如 16 个柜子，编号 0 到 15。每一个柜子就叫一个「桶」，就是数组的一个位置。

怎么知道某个 key 该进哪个柜子？靠 `hashCode()`：每个对象都能算出一个整数，比如 `"java".hashCode()` 是 3254818。这个数太大，没法直接当柜子编号，所以再做一次运算把它压到 0~15 范围内，算出来是几就进几号柜。存的时候算一次，取的时候用同样的方法再算一次，直接走到那个柜子，不用挨个找。这就是 HashMap 快的根本原因，平均 O(1)。

问题：key 有无限多种，柜子只有 16 个，必然有两个不同的 key 算出同一个柜子编号。这叫哈希冲突。解决办法：同一个柜子里不只放一个元素，而是把它们串成一条链表。查找时先走到柜子，再沿链表一个一个用 equals 比对，确认到底是不是要找的那个。

记住画面：HashMap = 数组（柜子排）+ 每个柜子里的链表。链表太长时（超过 8 个）会变成红黑树，一种查找更快的树形结构；现在只需要知道「链表太长会升级成树，避免查找变慢」。

## 任务 1：词频统计 + 排序

考两件事：用 Map 计数、用 List 排序。计数已写对，缺排序。

为什么排序必须把 Map 转成 List？Map 的设计目标是按 key 快速查找，它没有「顺序」概念，HashMap 遍历顺序由柜子编号决定，跟次数无关。LinkedHashMap 是例外，它额外维护一条链表记住插入顺序，但也只能记插入顺序，不能按 value 排。

套路三步：计数用 LinkedHashMap（记住单词第一次出现的顺序）-> `entrySet()` 把所有键值对拿出来变成 List（每个键值对叫一个 Entry，有 getKey 和 getValue）-> 对 List 按 value 降序排序 -> 按排好的顺序塞进新的 LinkedHashMap 返回。最后一步必须用 LinkedHashMap，因为只有它能保存排好的顺序，塞回 HashMap 顺序又乱了。

```java
public static Map<String, Integer> wordFrequency(String[] words) {
    // 第一步：计数。用 LinkedHashMap 记住单词第一次出现的顺序
    Map<String, Integer> frequency = new LinkedHashMap<>();
    for (String word : words) {
        frequency.put(word, frequency.getOrDefault(word, 0) + 1);
    }

    // 第二步：键值对转成 List，按 value 从大到小排
    List<Map.Entry<String, Integer>> entries = new ArrayList<>(frequency.entrySet());
    entries.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

    // 第三步：按排好的顺序放进新的 LinkedHashMap
    Map<String, Integer> result = new LinkedHashMap<>();
    for (Map.Entry<String, Integer> entry : entries) {
        result.put(entry.getKey(), entry.getValue());
    }
    return result;
}
```

细节：

- 比较器 `(a, b) -> Integer.compare(b.getValue(), a.getValue())` 是降序，写反就是升序。用 Integer.compare 而不是直接相减，避免大数相减溢出。
- 题目要求次数相同时保持首次出现顺序。List 的 sort 是稳定排序：次数相同的元素不交换相对位置。排序前是首次出现顺序，排完自然满足。这就是计数阶段必须用 LinkedHashMap、不能用 HashMap 的原因。

## 任务 2a：LinkedHashSet 保序去重

HashSet 底层就是一个 HashMap，元素当 key 存，value 是凑数的假对象。去重原理：add 时先算哈希定位柜子，再在柜子里用 equals 比对，已经有了就不重复加。

普通 HashSet 不记顺序，遍历顺序由柜子编号决定。LinkedHashSet 在 HashSet 基础上多维护一条链表，记录元素插入先后，所以遍历时按插入顺序输出。`new LinkedHashSet<>(list)` 就是把 list 元素依次 add 进去，重复的被挡掉，剩下的保持原顺序，再转回 ArrayList。此题已做对。

## 任务 2b：Stream distinct

`list.stream().distinct()` 内部也是用一个 Set 记录见过的元素，见过的就过滤掉，和 2a 本质一样，只是写法不同。distinct 对有序流（List 转的流是有序的）保证保留第一次出现的位置，所以结果保序。此题已做对。提醒：`.toList()` 返回不可变列表，不能再 add，工作中要注意。

## 任务 3 + 问题 3：equals 和 hashCode

HashSet 判断「是不是同一个元素」分两步：先用 hashCode 算柜子编号，再在柜子里用 equals 逐个比。

Java 约定：equals 相等的对象，hashCode 必须相等。为什么？如果两个 User 的 id 都是 1，按 equals 它们相等，但 hashCode 一个进 3 号柜、另一个进 7 号柜，HashSet 添加第二个时去 7 号柜找，找不到 3 号柜里那个，就会把两个都存进去，去重失效。查找同理，柜子找错就永远找不到。

默认 hashCode 按对象内存地址算，两个不同对象几乎必然不同。所以只要重写 equals，就必须重写 hashCode，且两个方法用到的字段要一致：equals 只比 id，hashCode 就只用 id 算。此题已写对。

面试说法：hash 集合先用 hashCode 分桶、再用 equals 比较，只改 equals 不改 hashCode，相等对象会进不同桶，去重和查找都会失效，所以两者必须一起重写且字段一致。

## 问题 1：ArrayList 扩容

ArrayList 底层是数组。数组创建时长度定死，不能变长。所以 ArrayList 维护两个东西：数组本身，和 size（实际装了几个）。数组长度叫容量，size <= 容量。

`new ArrayList<>()` 时数组长度是 0，第一次 add 才分配容量 10。装满 10 个后再 add，就扩容：新建一个 1.5 倍大的数组（10 -> 15 -> 22 -> 33），把旧元素全部复制过去，旧数组扔掉等 GC 回收。

扩容代价是复制，装了 1 万个元素扩容就要复制 1 万次。所以提前知道大概数量时，`new ArrayList<>(1000)` 指定初始容量，避免反复复制。

面试顺序：底层数组、默认容量 10、1.5 倍扩容、复制代价、指定初始容量优化。顺带：按下标查 O(1)，删中间元素要整体前移所以慢。

## 问题 2：HashMap 的 put 完整流程

用柜子画面走一遍 `map.put("java", 3)`：

1. 算哈希：`"java".hashCode()` 得到大整数，再做扰动运算（高 16 位和低 16 位异或），让分布更均匀、少冲突。
2. 定柜子：`(容量 - 1) & hash` 算编号。容量永远是 2 的幂，所以能用位运算代替取模，速度快。
3. 柜子是空的，直接放。
4. 柜子里有东西，沿链表逐个比：先比哈希值，再用 equals 比 key。key 相同，覆盖旧 value；全都不同，说明冲突，把新节点挂到链表末尾。
5. 某个柜子的链表超过 8 个、且总容量至少 64，链表转红黑树。
6. 元素总数超过容量 x 0.75（默认容量 16，阈值 12），整体扩容：柜子数量翻倍到 32，所有元素重新算编号搬家。0.75 叫负载因子，是空间和冲突的平衡点：太小浪费内存，太大冲突多变慢。

补充常考点：HashMap 允许一个 null key（放 0 号柜）和多个 null value；HashMap 不是线程安全的，多线程要用 ConcurrentHashMap。

面试顺序：算哈希 -> 定桶 -> 空桶直接放 -> 有元素 equals 比较、相同覆盖、不同挂链表 -> 链表过长转红黑树 -> 超过阈值扩容 2 倍。重点说清冲突处理和扩容时机。

## 要做的事

1. 任务 1 自己敲一遍排序部分，不要复制粘贴，运行确认 4 个 PASS。
2. notes/day01.md 三个问题，用自己的话各写 2-3 句。想象面试官在对面，能不能用柜子的画面讲清楚。
3. 复盘写两句：今天卡在哪、搞懂了什么。
4. 推送后告诉 Muse，Day 1 过关就安排 Day 2。
