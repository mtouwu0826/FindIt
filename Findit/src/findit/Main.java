
package findit;

import findit.model.*;
import findit.service.MatchingService;
import findit.data.DataManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {

    static final String ADMIN_PASSWORD = "1234";
    static Scanner sc = new Scanner(System.in);

    static List<Item> items = new ArrayList<>();
    static List<ClaimRequest> claims = new ArrayList<>();

    static int nextItemId = 1;
    static int nextClaimId = 1;

    public static void main(String[] args) {

        items = DataManager.loadItems();
        claims = DataManager.loadClaims();

        for (Item item : items) {
            nextItemId = Math.max(nextItemId, item.getId() + 1);
        }

        for (ClaimRequest claim : claims) {
            nextClaimId = Math.max(nextClaimId, claim.getId() + 1);
        }

        System.out.println("======================");
        System.out.println("       FindIt");
        System.out.println("   校園智慧失物招領系統");
        System.out.println("======================");

        while (true) {

            System.out.println("\n===== 主選單 =====");
            System.out.println("1. 刊登遺失物");
            System.out.println("2. 刊登拾獲物");
            System.out.println("3. 搜尋物品");
            System.out.println("4. 查看所有物品");
            System.out.println("5. 申請認領");
            System.out.println("6. 管理員登入");
            System.out.println("0. 離開系統");
            System.out.print("請選擇功能：");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    publishItem(ItemType.LOST);
                    break;

                case "2":
                    publishItem(ItemType.FOUND);
                    break;

                case "3":
                    searchItems();
                    break;

                case "4":
                    showAllItems();
                    break;

                case "5":
                    applyClaim();
                    break;

                case "6":
                    adminLogin();
                    break;

                case "0":
                    saveData();
                    System.out.println("資料已保存，感謝使用 FindIt！");
                    return;

                default:
                    System.out.println("請輸入正確的選項！");
            }
        }
    }

    // 刊登物品
    public static void publishItem(ItemType type) {

        System.out.println("\n===== 刊登物品 =====");

        System.out.print("物品名稱：");
        String name = sc.nextLine();

        System.out.print("物品類別：");
        String category = sc.nextLine();

        System.out.print("物品顏色：");
        String color = sc.nextLine();

        System.out.print("地點：");
        String location = sc.nextLine();

        System.out.print("日期（yyyy-MM-dd）：");
        LocalDate date;

        try {
            date = LocalDate.parse(sc.nextLine());
        } catch (Exception e) {
            System.out.println("日期格式錯誤！");
            return;
        }

        System.out.print("詳細描述（關鍵字請用空格分開）：");
        String description = sc.nextLine();

        Item newItem = new Item(
                nextItemId++,
                name,
                category,
                color,
                location,
                date,
                description,
                type
        );

        items.add(newItem);

        System.out.println("\n刊登成功！");
        System.out.println(newItem);

        // 自動配對
        System.out.println("\n===== 自動配對結果 =====");

        List<Item> matches =
                MatchingService.findMatches(newItem, items);

        showMatches(newItem, matches);

        saveData();
    }

    // 顯示配對結果
    public static void showMatches(
            Item target, List<Item> matches) {

        if (matches.isEmpty()) {
            System.out.println("目前沒有找到相似物品。");
            return;
        }

        for (Item item : matches) {

            int score =
                    MatchingService.calculateScore(target, item);

            System.out.println("\n配對分數：" + score + "/100");
            System.out.println(item);

            if (score >= 80) {
                System.out.println("配對程度：高度相似");
            } else if (score >= 50) {
                System.out.println("配對程度：可能相似");
            } else {
                System.out.println("配對程度：低度相似");
            }
        }

        System.out.println("\n提醒：配對分數僅供參考，仍需人工確認。");
    }

    
    // 建立物品類別索引
    public static Map<String, List<Item>> buildCategoryIndex() {

        Map<String, List<Item>> categoryMap = new HashMap<>();

        for (Item item : items) {

            if (item.getStatus() != ItemStatus.ACTIVE) {
                continue;
            }

            String category = item.getCategory().toLowerCase();

            // 如果類別還不存在，就建立新的 ArrayList
            if (!categoryMap.containsKey(category)) {
                categoryMap.put(category, new ArrayList<>());
            }

            // 將物品放入對應的類別清單
            categoryMap.get(category).add(item);
        }

        return categoryMap;
    }

    
    // 搜尋物品
    public static void searchItems() {

        System.out.print("\n請輸入搜尋關鍵字：");
        String keyword = sc.nextLine().toLowerCase();

        // 建立類別索引
        Map<String, List<Item>> categoryMap =
                buildCategoryIndex();

        boolean found = false;

        // 如果輸入的關鍵字剛好是某個類別
        if (categoryMap.containsKey(keyword)) {

            System.out.println("\n===== 類別搜尋結果 =====");

            for (Item item : categoryMap.get(keyword)) {
                System.out.println("\n" + item);
                found = true;
            }

        } else {

            // 如果不是完整類別名稱，就搜尋其他欄位
            for (Item item : items) {

                if (item.getStatus() != ItemStatus.ACTIVE) {
                    continue;
                }

                if (item.getName().toLowerCase().contains(keyword)
                        || item.getColor().toLowerCase().contains(keyword)
                        || item.getLocation().toLowerCase().contains(keyword)
                        || item.getDescription().toLowerCase().contains(keyword)
                        || item.getCategory().toLowerCase().contains(keyword)) {

                    System.out.println("\n" + item);
                    found = true;
                }
            }
        }

        if (!found) {
            System.out.println("找不到符合條件的物品。");
        }
    }


    // 顯示所有物品
    public static void showAllItems() {

        System.out.println("\n===== 所有物品 =====");

        if (items.isEmpty()) {
            System.out.println("目前沒有任何物品資料。");
            return;
        }

        for (Item item : items) {
            System.out.println("\n" + item);
        }
    }

    // 申請認領
    public static void applyClaim() {

        System.out.println("\n===== 可認領的拾獲物 =====");

        boolean found = false;

        for (Item item : items) {

            if (item.getType() == ItemType.FOUND
                    && item.getStatus() == ItemStatus.ACTIVE) {

                System.out.println("\n" + item);
                found = true;
            }
        }

        if (!found) {
            System.out.println("目前沒有可認領的拾獲物。");
            return;
        }

        System.out.print("\n請輸入要認領的物品編號：");

        int itemId;

        try {
            itemId = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("編號格式錯誤！");
            return;
        }

        Item selected = null;

        for (Item item : items) {
            if (item.getId() == itemId
                    && item.getType() == ItemType.FOUND
                    && item.getStatus() == ItemStatus.ACTIVE) {

                selected = item;
                break;
            }
        }

        if (selected == null) {
            System.out.println("找不到可認領的物品。");
            return;
        }

        System.out.print("請輸入申請人姓名：");
        String name = sc.nextLine();

        System.out.print("請說明認領理由：");
        String reason = sc.nextLine();

        ClaimRequest claim = new ClaimRequest(
                nextClaimId++,
                itemId,
                name,
                reason
        );

        claims.add(claim);

        System.out.println("認領申請已送出，等待管理員審核。");

        saveData();
    }
    // 管理員登入
    public static void adminLogin() {

        System.out.println("\n===== 管理員登入 =====");

        System.out.print("請輸入管理員密碼：");
        String password = sc.nextLine();

        if (password.equals(ADMIN_PASSWORD)) {

            System.out.println("登入成功！");
            adminReview();

        } else {

            System.out.println("密碼錯誤，無法進入管理員功能！");
        }
    }
    // 管理員審核
    public static void adminReview() {

        System.out.println("\n===== 管理員審核 =====");

        // 建立認領申請佇列
        Queue<ClaimRequest> pendingQueue = new LinkedList<>();

        // 將所有等待審核的申請放入佇列
        for (ClaimRequest claim : claims) {

            if (claim.getStatus() == ClaimStatus.PENDING) {
                pendingQueue.offer(claim);
            }
        }

        // 如果沒有等待審核的申請
        if (pendingQueue.isEmpty()) {
            System.out.println("目前沒有待審核的申請。");
            return;
        }

        System.out.println("\n目前等待審核的申請：");

        for (ClaimRequest claim : pendingQueue) {
            System.out.println(claim);
        }

        // 取得佇列最前面的申請
        ClaimRequest selected = pendingQueue.peek();

        System.out.println("\n===== 下一筆審核 =====");
        System.out.println(selected);

        System.out.println("\n1. 核准");
        System.out.println("2. 拒絕");
        System.out.print("請選擇：");

        String choice = sc.nextLine();

        if (choice.equals("1")) {

            selected.setStatus(ClaimStatus.APPROVED);

            for (Item item : items) {
                if (item.getId() == selected.getItemId()) {
                    item.setStatus(ItemStatus.COMPLETED);
                    break;
                }
            }

            System.out.println("已核准認領申請！");

        } else if (choice.equals("2")) {

            selected.setStatus(ClaimStatus.REJECTED);

            System.out.println("已拒絕認領申請。");

        } else {

            System.out.println("無效選項！");
            return;
        }

        // 將已處理的申請移出佇列
        pendingQueue.poll();

        saveData();
    }


    // 保存所有資料
    public static void saveData() {

        DataManager.saveItems(items);
        DataManager.saveClaims(claims);
    }
}
