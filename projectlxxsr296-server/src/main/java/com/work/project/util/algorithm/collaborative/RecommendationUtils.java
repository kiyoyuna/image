package com.work.project.util.algorithm.collaborative;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 推荐算法流程：
 *
 * 1. 获取目标用户浏览历史
 *    - 查询用户浏览过的物品列表
 *
 * 2. 寻找相似用户
 *    - 获取所有用户ID
 *    - 计算目标用户与其他用户的相似度
 *    - 选取相似度最高的前20个用户
 *
 * 3. 生成推荐信息
 *    - 遍历每个相似用户浏览过的信息
 *    - 过滤掉目标用户已经浏览过的信息
 *    - 累加相似度作为推荐分数
 *
 * 4. 排序返回结果
 *    - 按推荐分数降序排序
 *    - 取前10个最高分的分类作为推荐结果
 *    - 如果个性化推荐结果为空，则使用热门推荐
 *
 * 相似度计算
 * 推荐分数：相似用户的相似度累加和
 *
 * 核心思想：找到你与其他用户的共同点 比如A用户和B用户都喜欢看港剧，某一天B用户突然看了很多美剧，这个时候会给A用户推荐B用户看过的美剧
 * 与你兴趣相似的用户喜欢的东西，你可能也会喜欢
 *
 */
// RecommendationUtils.java
public class RecommendationUtils {

  /**
   * 基于用户的协同过滤推荐
   * @param targetUserId 目标用户ID
   * @param targetUserItems 目标用户的历史物品列表
   * @param allUserItems 所有用户的物品数据 Map<用户ID, 物品列表>
   * @param itemService 物品服务接口，用于根据ID获取物品详情
   * @param topK 返回推荐数量
   * @param excludeViewed 是否排除已浏览的物品，默认false(不排除)
   * @return 推荐结果列表
   */
  public static <T> List<T> userBasedCF(
    String targetUserId,
    List<Integer> targetUserItems,
    Map<String, List<Integer>> allUserItems,
    Function<Integer, T> itemService,
    int topK,
    boolean excludeViewed) {

    // 1. 找到相似用户
    Map<String, Double> similarUsers = findSimilarUsers(targetUserId, targetUserItems, allUserItems);

    // 2. 计算物品推荐分数
    Map<Integer, Double> itemScores = calculateItemScores(targetUserItems, similarUsers, allUserItems, excludeViewed);

    // 3. 如果个性化推荐结果为空，使用热门推荐
    if (itemScores.isEmpty()) {
      return getPopularItems(targetUserItems, allUserItems, itemService, topK, excludeViewed);
    }

    // 4. 返回个性化推荐结果
    return itemScores.entrySet().stream()
      .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
      .limit(topK)
      .map(entry -> itemService.apply(entry.getKey()))
      .filter(Objects::nonNull)
      .collect(Collectors.toList());
  }

  /**
   * 重载方法，默认不排除已浏览的物品
   */
  public static <T> List<T> userBasedCF(
    String targetUserId,
    List<Integer> targetUserItems,
    Map<String, List<Integer>> allUserItems,
    Function<Integer, T> itemService,
    int topK) {
    return userBasedCF(targetUserId, targetUserItems, allUserItems, itemService, topK, false);
  }

  private static Map<String, Double> findSimilarUsers(
    String targetUserId,
    List<Integer> targetUserItems,
    Map<String, List<Integer>> allUserItems) {

    Map<String, Double> similarUsers = new HashMap<>();

    for (Map.Entry<String, List<Integer>> entry : allUserItems.entrySet()) {
      String otherUserId = entry.getKey();
      if (otherUserId.equals(targetUserId)) continue;

      List<Integer> otherUserItems = entry.getValue();
      double similarity = calculateJaccardSimilarity(targetUserItems, otherUserItems);

      if (similarity > 0) {
        similarUsers.put(otherUserId, similarity);
      }
    }

    // 返回前20个最相似的用户
    return similarUsers.entrySet().stream()
      .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
      .limit(20)
      .collect(Collectors.toMap(
        Map.Entry::getKey,
        Map.Entry::getValue,
        (e1, e2) -> e1,
        LinkedHashMap::new
      ));
  }

  private static Map<Integer, Double> calculateItemScores(
    List<Integer> targetUserItems,
    Map<String, Double> similarUsers,
    Map<String, List<Integer>> allUserItems,
    boolean excludeViewed) {

    Map<Integer, Double> itemScores = new HashMap<>();

    for (Map.Entry<String, Double> entry : similarUsers.entrySet()) {
      String similarUserId = entry.getKey();
      Double similarity = entry.getValue();

      List<Integer> similarUserItems = allUserItems.get(similarUserId);
      if (similarUserItems == null) continue;

      for (Integer itemId : similarUserItems) {
        // 根据开关决定是否排除已浏览的物品
        if (!excludeViewed || !targetUserItems.contains(itemId)) {
          itemScores.merge(itemId, similarity, Double::sum);
        }
      }
    }

    return itemScores;
  }

  /**
   * 热门推荐降级策略
   */
  private static <T> List<T> getPopularItems(
    List<Integer> targetUserItems,
    Map<String, List<Integer>> allUserItems,
    Function<Integer, T> itemService,
    int topK,
    boolean excludeViewed) {

    // 创建目标用户已浏览物品的集合，用于快速查找
    Set<Integer> viewedItems = new HashSet<>(targetUserItems);

    // 统计所有物品的流行度（被多少用户浏览过），并排除目标用户已浏览的物品
    Map<Integer, Long> itemPopularity = allUserItems.entrySet().stream()
      .flatMap(entry -> entry.getValue().stream()
        .filter(itemId -> !viewedItems.contains(itemId)) // 排除目标用户已浏览的物品
      )
      .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

    // 按流行度降序排序，返回topK
    return itemPopularity.entrySet().stream()
      .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
      .limit(topK)
      .map(entry -> itemService.apply(entry.getKey()))
      .filter(Objects::nonNull)
      .collect(Collectors.toList());
  }

  private static double calculateJaccardSimilarity(List<Integer> listA, List<Integer> listB) {
    if (listA.isEmpty() || listB.isEmpty()) return 0.0;

    Set<Integer> setA = new HashSet<>(listA);
    Set<Integer> setB = new HashSet<>(listB);

    Set<Integer> intersection = new HashSet<>(setA);
    intersection.retainAll(setB);

    Set<Integer> union = new HashSet<>(setA);
    union.addAll(setB);

    return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
  }
}
