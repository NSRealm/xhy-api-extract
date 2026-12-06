package com.shy.common.util;

import java.util.*;

/**
 * @author lxl
 * @Description 获取数组的所有组合以及每个组合的全排列
 * @createTime 2025年08月20日 09:57:00
 */
public class OptimizedCombinationPermutationGenerator {

    public static void main(String[] args) {
        List<List<Integer>> allCombinationsWithPermutations = getAllCombinationsWithPermutations(new int[]{1, 2, 3, 4});
        System.out.println(allCombinationsWithPermutations);
    }

    /**
     * 获取数组的所有组合以及每个组合的全排列
     * @param nums 输入数组
     * @return Map<组合大小, List<该大小的所有组合的全排列>>
     */
    public static List<List<Integer>> getAllCombinationsWithPermutations(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();

        // 生成所有可能的组合大小（1到数组长度）
        for (int k = 1; k <= nums.length; k++) {
            List<List<Integer>> combinations = generateCombinations(nums, k);

            // 对每个组合生成全排列
            for (List<Integer> combination : combinations) {
                List<List<Integer>> permutations = generatePermutations(combination);
                result.addAll(permutations);
            }
        }

        return result;
    }

    /**
     * 生成指定长度的组合
     */
    private static List<List<Integer>> generateCombinations(int[] nums, int k) {
        List<List<Integer>> result = new ArrayList<>();
        generateCombinationsHelper(nums, k, 0, new ArrayList<>(), result);
        return result;
    }

    private static void generateCombinationsHelper(int[] nums, int k, int start,
                                            List<Integer> current, List<List<Integer>> result) {
        if (current.size() == k) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = start; i < nums.length; i++) {
            current.add(nums[i]);
            generateCombinationsHelper(nums, k, i + 1, current, result);
            current.remove(current.size() - 1);
        }
    }

    /**
     * 生成数组的全排列
     */
    private static List<List<Integer>> generatePermutations(List<Integer> nums) {
        List<List<Integer>> result = new ArrayList<>();
        if (nums.isEmpty()) {
            return result;
        }

        // 转换为数组
        int[] numsArray = nums.stream().mapToInt(Integer::intValue).toArray();
        backtrack(numsArray, new ArrayList<>(), new boolean[numsArray.length], result);
        return result;
    }

    private static void backtrack(int[] nums, List<Integer> current, boolean[] used, List<List<Integer>> result) {
        if (current.size() == nums.length) {
            result.add(new ArrayList<>(current));
            return;
        }

        for (int i = 0; i < nums.length; i++) {
            if (!used[i]) {
                used[i] = true;
                current.add(nums[i]);
                backtrack(nums, current, used, result);
                current.remove(current.size() - 1);
                used[i] = false;
            }
        }
    }

}
