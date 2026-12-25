
package findit.service;

import findit.model.Item;
import findit.model.ItemType;
import findit.model.ItemStatus;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.Comparator;
import java.util.List;


public class MatchingService {
    
    // 將描述轉換成不重複的關鍵字集合
    private static Set<String> getKeywords(String description) {

        Set<String> keywords = new HashSet<>();

        String[] words = description.toLowerCase().split("\\s+");

        for (String word : words) {

            if (!word.isBlank()) {
                keywords.add(word);
            }
        }

        return keywords;
    }


    public static int calculateScore(Item a, Item b) {

        int score = 0;

        // 名稱相同
        if (a.getName().equalsIgnoreCase(b.getName())) {
            score += 25;
        }

        // 類別相同
        if (a.getCategory().equalsIgnoreCase(b.getCategory())) {
            score += 25;
        }

        // 顏色相同
        if (a.getColor().equalsIgnoreCase(b.getColor())) {
            score += 15;
        }

        // 地點相同
        if (a.getLocation().equalsIgnoreCase(b.getLocation())) {
            score += 15;
        }

        // 日期相差 7 天以內
        long days = Math.abs(
                java.time.temporal.ChronoUnit.DAYS.between(
                        a.getDate(), b.getDate()
                )
        );

        if (days <= 7) {
            score += 10;
        }
   
        // 使用 HashSet 比較描述關鍵字
        Set<String> wordsA = getKeywords(a.getDescription());
        Set<String> wordsB = getKeywords(b.getDescription());

        // 找出兩組集合中相同的關鍵字
        wordsA.retainAll(wordsB);

        // 如果有相同關鍵字，就增加分數
        if (!wordsA.isEmpty()) {
            score += 10;
        }

        return score;
    }

    public static List<Item> findMatches(
            Item target, List<Item> items) {

        List<Item> results = new ArrayList<>();

        for (Item item : items) {

            // 不能拿自己和自己配對
            if (item.getId() == target.getId()) {
                continue;
            }

            // 只能比較遺失物與拾獲物
            if (item.getType() == target.getType()) {
                continue;
            }

            // 只比較尚未完成的物品
            if (item.getStatus() != ItemStatus.ACTIVE) {
                continue;
            }

            int score = calculateScore(target, item);

            if (score > 0) {
                results.add(item);
            }
        }

        // 依照配對分數由高到低排序
        results.sort((a, b) ->
                Integer.compare(
                        calculateScore(target, b),
                        calculateScore(target, a)
                )
        );

        return results;
    }
}
