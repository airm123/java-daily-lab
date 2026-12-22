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

---

## 详细讲解（2026-12-22 补充）

### 任务 1 怎么改：排序

核心问题：Map 本身不能「按 value 排序」。HashMap 不保证任何顺序，LinkedHashMap 只保证插入顺序。所以套路永远是三步：计数 -> 把键值对拿出来排 -> 按排好的顺序塞进 LinkedHashMap。

```java
public static Map<String, Integer> wordFrequency(String[] words) {
    // 第一步：计数。用 LinkedHashMap 是为了记住单词第一次出现的顺序
    Map<String, Integer> frequency = new LinkedHashMap<>();
    for (String word : words) {
        frequency.put(word, frequency.getOrDefault(word, 0) + 1);
    }

    // 第二步：把键值对转成 List，按 value 从大到小排
    List<Map.Entry<String, Integer>> entries = new ArrayList<>(frequency.entrySet());
    entries.sort((a, b) -> b.getValue() - a.getValue());

    // 第三步：按排好的顺序放进新的 LinkedHashMap
    Map<String, Integer> result = new LinkedHashMap<>();
    for (Map.Entry<String, Integer> entry : entries) {
        result.put(entry.getKey(), entry.getValue());
    }
    return result;
}
```

几个关键点：

- `entrySet()` 拿到的是所有键值对的集合，每一对就是一个 `Map.Entry`，有 `getKey()` 和 `getValue()`。
- 排序比较器 `(a, b) -> b.getValue() - a.getValue()`：返回正数表示 b 排前面，所以是降序。写成 `a - b` 就是升序。注意 value 很大时相减可能溢出，严谨写法是 `Integer.compare(b.getValue(), a.getValue())`，或者 `Comparator.comparingInt(...).reversed()`。
- List 的 sort 是稳定排序：次数相同的元素保持排序前的相对顺序。排序前是首次出现顺序，所以次数相同时就满足题目要求。这就是第一步必须用 LinkedHashMap 的原因，用 HashMap 的话首次出现顺序早就丢了。
- 为什么最后要塞回 LinkedHashMap：普通 HashMap 会把顺序打乱，只有 LinkedHashMap 能把排好的顺序保存下来给调用方遍历。

Stream 版同理，一行链式：计数后 `frequency.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new))`。先把普通版写熟，Stream 版看懂即可。

### 问题 1：ArrayList 扩容

ArrayList 底层就是一个数组 `elementData`，外加一个 `size` 记录实际元素个数。数组长度固定，所以装满了只能换更大的数组。

- `new ArrayList<>()` 时数组是空的（长度 0），第一次 add 时才分配默认容量 10。
- 每次 add 前检查：如果 size 已经等于数组长度，就扩容。
- 扩容规则：新容量 = 旧容量 + 旧容量 / 2，也就是 1.5 倍。10 -> 15 -> 22 -> 33 ...
- 扩容动作：新建一个更大的数组，把旧元素全部复制过去，旧数组交给 GC 回收。
- 代价：复制是 O(n) 的。所以如果提前知道大概要装多少元素，`new ArrayList<>(1000)` 指定初始容量，可以避免反复扩容复制。工作中批量查数据组装 List 时这是个好习惯。
- 另外删除元素时后面的元素要整体前移，这也是 ArrayList 删中间元素慢、按下标查快（O(1)）的原因。

一句话版本：ArrayList 底层是数组，默认容量 10，满了扩到 1.5 倍并复制旧数据，所以知道数量时最好指定初始容量。

### 问题 2：HashMap 的 put 流程和哈希冲突

先理解结构：HashMap 底层是一个数组，数组每个位置叫一个「桶」。元素不是按顺序放的，而是根据 key 的哈希值算出应该进哪个桶。

put 的流程：

1. 算哈希：先取 `key.hashCode()`，再做一次扰动运算（高 16 位和低 16 位异或），让哈希分布更均匀，这一步叫 hash 扰动。
2. 定位桶：用 `(数组长度 - 1) & hash` 算出下标。数组长度永远是 2 的幂，所以可以用位运算代替取模，快。
3. 桶是空的：直接把键值对放进去。
4. 桶里已经有元素：逐个比较。先比哈希，再用 `equals` 比 key 本身。如果 key 相同，覆盖旧 value，返回旧值；如果都不同，说明发生了哈希冲突，把新节点挂到这个桶的链表末尾（Java 8 是尾插法）。
5. 链表太长时转化：如果某个桶的链表长度超过 8，并且数组长度至少 64，这个桶的链表会转成红黑树，查找从 O(n) 变成 O(log n)。链表变短到 6 以下又会退回链表。
6. 扩容：元素总数超过阈值（容量 * 负载因子 0.75，默认容量 16，阈值就是 12），数组扩到 2 倍，所有元素重新计算桶位置搬过去。

哈希冲突就是：不同的 key 算出了同一个桶下标。这不可避免，因为 key 的种类无限而桶的数量有限。解决办法就是上面说的：同一个桶里用链表（或红黑树）把多个元素串起来，查找时先定位桶，再在桶里逐个 equals 比较。所以 hashCode 写得好不好直接影响性能：分布越均匀，每个桶里元素越少，越接近 O(1)；如果所有 key 的 hashCode 都一样，HashMap 就退化成一条链表，O(n)。

补充两个常考点：HashMap 允许一个 null key（放在 0 号桶）和多个 null value；HashMap 不是线程安全的，多线程下要用 ConcurrentHashMap。

一句话版本：put 先算 key 的哈希定位桶，桶空直接放，桶里有元素就 equals 比较，相同覆盖、不同挂链表，链表过长转红黑树，元素太多整体扩容 2 倍。

### 问题 3：为什么重写 equals 必须重写 hashCode

因为 HashMap、HashSet 查找元素是分两步的：先用 hashCode 定位到桶，再在桶里用 equals 逐个比较。hashCode 决定「去哪找」，equals 决定「是不是它」。

Java 的约定是：两个对象 equals 相等，它们的 hashCode 必须相等。反过来 hashCode 相等，equals 不一定相等（那叫冲突，正常处理）。

如果只重写 equals 不重写 hashCode：默认的 hashCode 是根据对象地址算的，两个 id 相同的 User 对象地址不同，hashCode 就不同，会被放进不同的桶。HashSet 添加时去各自的桶里找，找不到「已存在的相同元素」，于是两个都加进去，去重失效；之后用一个等价的 User 去 contains 查找，也会因为桶不对而找不到。

你任务 3 的写法是对的：equals 只比 id，hashCode 也只用 id 算（`Objects.hash(id)`），保证 id 相同的对象一定进同一个桶，再靠 equals 确认相等。

一句话版本：hash 集合先用 hashCode 分桶、再用 equals 比较，只改 equals 不改 hashCode，相等对象会进不同桶，去重和查找都会失效，所以两者必须一起重写，且用到的字段要一致。

### 你要做的

1. 按上面的写法改任务 1，自己敲一遍不要复制，运行确认 4 个 PASS。
2. notes/day01.md 三个问题，用自己的话各写 2-3 句（可以参考上面的一句话版本，但要能自己讲出来）。
3. 复盘随便写两句：今天卡在哪、搞懂了什么。
4. 推送后告诉 Muse。
