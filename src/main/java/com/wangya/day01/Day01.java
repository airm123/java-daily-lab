package com.wangya.day01;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Day 1：Java 集合摸底与补强
 *
 * 只需要完成标有 TODO 的 4 处。写完直接运行 main，
 * 看到 4 个 PASS 就说明结果对了，然后把答案写到 notes/day01.md，
 * 推送到 GitHub 后告诉 Muse「Day 1 做完了」。
 */
public class Day01 {

    /**
     * 任务 1：词频统计
     * 统计每个单词出现次数，并按次数从高到低返回。
     * 次数相同时，保持单词第一次出现的顺序。
     *
     * 例：["java", "ai", "java", "spring", "ai", "java"]
     *  -> {java=3, ai=2, spring=1}
     */
    public static Map<String, Integer> wordFrequency(String[] words) {
        // TODO 1: 先用 HashMap 计数，再按 value 降序排好放进 LinkedHashMap 返回
        HashMap<String, Integer> frequency = new HashMap<String, Integer>();
        for (String word : words) {
            frequency.put(word, frequency.getOrDefault(word, 0) + 1);
        }
        return new LinkedHashMap<>(frequency);
    }

    /**
     * 任务 2a：保序去重（集合版）
     * 例：[3, 1, 3, 2, 1, 4] -> [3, 1, 2, 4]
     * 提示：想想哪个 Set 既能去重又能保序。
     */
    public static List<Integer> dedupeKeepOrder(List<Integer> list) {
        LinkedHashSet<Integer> linkedList = new LinkedHashSet<>(list);

        // TODO 2: 用集合实现
        return new ArrayList<>(linkedList);
    }

    /**
     * 任务 2b：保序去重（Stream 版）
     * 结果同上，用 Stream 写一版。
     */
    public static List<Integer> dedupeKeepOrderByStream(List<Integer> list) {
        // TODO 3: 用 Stream 实现（提示：distinct 是保序的）
        List<Integer> collect = list.stream().distinct().toList();
        return new ArrayList<>(collect);
    }

    /**
     * 任务 3：只按 id 判断相等
     * 两个 id 相同、name 不同的 User，放进 HashSet 后应该只剩 1 个。
     */
    static class User {
        private final long id;
        private final String name;

        User(long id, String name) {
            this.id = id;
            this.name = name;
        }

        // TODO 4: 重写 equals 和 hashCode，只用 id 判断


        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            User user = (User) o;
            return id == user.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "User{id=" + id + ", name=" + name + "}";
        }
    }

    // ---------- 下面是自检，不用改 ----------
    public static void main(String[] args) {
        Map<String, Integer> freq = wordFrequency(
                new String[]{"java", "ai", "java", "spring", "ai", "java"});
        check("任务1 词频统计", "{java=3, ai=2, spring=1}", String.valueOf(freq));

        List<Integer> input = Arrays.asList(3, 1, 3, 2, 1, 4);
        check("任务2a 保序去重(集合)", "[3, 1, 2, 4]", String.valueOf(dedupeKeepOrder(input)));
        check("任务2b 保序去重(Stream)", "[3, 1, 2, 4]", String.valueOf(dedupeKeepOrderByStream(input)));

        Set<User> set = new HashSet<>();
        set.add(new User(1L, "WangYa"));
        set.add(new User(1L, "Wang"));
        check("任务3 HashSet 去重", "1", String.valueOf(set.size()));

        System.out.println();
        System.out.println("4 个 PASS 就交作业；有 FAIL 先看期望和实际差在哪，卡住直接把代码发给 Muse。");
    }

    private static void check(String name, String expected, String actual) {
        boolean pass = expected.equals(actual);
        System.out.println((pass ? "PASS " : "FAIL ") + name
                + " | 期望: " + expected + " | 实际: " + actual);
    }
}
