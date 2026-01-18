package io.boot.fast.common.utils;

import io.boot.fast.common.domain.geo.CaPoint;

import java.util.*;

public class MultiSplitWithClosureUtil {

    /**
     * 处理主方法：将一维坐标数组拆分为多维数组（多个闭环）
     */
    public static List<List<CaPoint>> processCoordinates(List<CaPoint> caPoints) {
        List<List<CaPoint>> result = new ArrayList<>();
        if (caPoints == null || caPoints.isEmpty()) return result;

        // 用于记录已经处理过的索引，防止重复处理
        Set<Integer> usedIndices = new HashSet<>();
        // 用于记录已经作为“起始点”处理过的 caPoints，防止同一组被反复切
        Set<CaPoint> processedGroups = new HashSet<>();

        // 1. 第一遍扫描：查找所有可以构成闭环的“重复点”组
        for (int i = 0; i < caPoints.size(); i++) {
            if (usedIndices.contains(i)) continue;

            CaPoint currentCaPoint = caPoints.get(i);

            // 跳过已经被处理过的组
            if (processedGroups.contains(currentCaPoint)) continue;

            // 寻找下一个与 currentCaPoint 重复的点
            Integer endIndex = findNextDuplicateIndex(caPoints, i, currentCaPoint, usedIndices);

            if (endIndex != null) {
                // 找到了重复点，切片 [i, endIndex]
                List<CaPoint> slice = new ArrayList<>();
                for (int j = i; j <= endIndex; j++) {
                    slice.add(caPoints.get(j));
                    usedIndices.add(j); // 标记已使用
                }
                result.add(slice);
                processedGroups.add(currentCaPoint); // 标记这一组已处理
                i = endIndex; // 跳过已处理的区间
            }
        }

        // 2. 第二遍扫描：收集所有未被处理的剩余点
        List<CaPoint> remaining = new ArrayList<>();
        for (int i = 0; i < caPoints.size(); i++) {
            if (!usedIndices.contains(i)) {
                remaining.add(caPoints.get(i));
            }
        }

        // 3. 处理剩余数组（新数组闭环逻辑）
        if (!remaining.isEmpty()) {
            // --- 闭环逻辑：根据你的要求“取当前新数组的第一条数据作为闭环元素” ---
            // 这里有两种理解：
            // A. 只是标记一下，不改变数据结构 -> 我们可以把第一个点加到末尾，真正形成坐标闭环
            // B. 只是记录这个点作为属性 -> 这里我按 A 实现（地理围栏通常需要首尾闭合）

            CaPoint firstCaPoint = remaining.get(0);
            // 检查最后一个点是否已经是第一个点了，不是的话就加上
//            if (!(remaining.get(remaining.size() - 1).equals(firstCaPoint))) {
//                remaining.add(new CaPoint(firstCaPoint.lat, firstCaPoint.lng)); // 闭合
//            }
            result.add(remaining);
        }

        return result;
    }

    /**
     * 辅助方法：从 startIndex 之后寻找与 targetCaPoint 重复的下一个索引
     */
    private static Integer findNextDuplicateIndex(List<CaPoint> caPoints, int startIndex, CaPoint targetCaPoint, Set<Integer> usedIndices) {
        for (int i = startIndex + 1; i < caPoints.size(); i++) {
            if (usedIndices.contains(i)) continue;
            if (caPoints.get(i).equals(targetCaPoint)) {
                return i;
            }
        }
        return null;
    }

    // --- 测试 ---
    public static void main(String[] args) {
        List<CaPoint> coords = Arrays.asList(
                // --- 组 1 ---
                new CaPoint(29.60137997, 106.62356731),
                new CaPoint(29.59658315, 106.62504263),
                new CaPoint(29.60137997, 106.62356731), // 重复：纬度同第一个

                // --- 组 2 (模拟第二组重复) ---
                new CaPoint(29.50000000, 106.70000000),
                new CaPoint(29.49000000, 106.71000000),
                new CaPoint(29.50000000, 106.72000000), // 重复：纬度同组2第一个

                // --- 剩余组 (孤点，需要闭环) ---
                new CaPoint(29.45655658, 106.62786721),
                new CaPoint(29.45000000, 106.63000000)
                // 这两个点没有重复，最后应该被切出来，并自动首尾相连
        );

        List<List<CaPoint>> finalResult = processCoordinates(coords);

        // 打印结果
        for (int i = 0; i < finalResult.size(); i++) {
            System.out.println("\n--- 闭环数组 " + (i + 1) + " (大小: " + finalResult.get(i).size() + ") ---");
            finalResult.get(i).forEach(System.out::println);
        }
    }
}
