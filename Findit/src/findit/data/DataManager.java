
package findit.data;

import findit.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private static final String ITEM_FILE = "items.txt";
    private static final String CLAIM_FILE = "claims.txt";

    private static String clean(String value) {
        return value.replace("|", " ")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }

    public static void saveItems(List<Item> items) {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(ITEM_FILE))) {

            for (Item item : items) {

                writer.println(
                        item.getId() + "|"
                        + clean(item.getName()) + "|"
                        + clean(item.getCategory()) + "|"
                        + clean(item.getColor()) + "|"
                        + clean(item.getLocation()) + "|"
                        + item.getDate() + "|"
                        + clean(item.getDescription()) + "|"
                        + item.getType() + "|"
                        + item.getStatus()
                );
            }

        } catch (IOException e) {
            System.out.println("物品資料保存失敗：" + e.getMessage());
        }
    }

    public static List<Item> loadItems() {

        List<Item> items = new ArrayList<>();

        File file = new File(ITEM_FILE);

        if (!file.exists()) {
            return items;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 9) {
                    continue;
                }

                Item item = new Item(
                        Integer.parseInt(data[0]),
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        LocalDate.parse(data[5]),
                        data[6],
                        ItemType.valueOf(data[7])
                );

                item.setStatus(ItemStatus.valueOf(data[8]));

                items.add(item);
            }

        } catch (Exception e) {
            System.out.println("物品資料讀取失敗：" + e.getMessage());
        }

        return items;
    }

    public static void saveClaims(List<ClaimRequest> claims) {

        try (PrintWriter writer =
                new PrintWriter(new FileWriter(CLAIM_FILE))) {

            for (ClaimRequest claim : claims) {

                writer.println(
                        claim.getId() + "|"
                        + claim.getItemId() + "|"
                        + clean(claim.getClaimantName()) + "|"
                        + clean(claim.getReason()) + "|"
                        + claim.getStatus()
                );
            }

        } catch (IOException e) {
            System.out.println("認領資料保存失敗：" + e.getMessage());
        }
    }

    public static List<ClaimRequest> loadClaims() {

        List<ClaimRequest> claims = new ArrayList<>();

        File file = new File(CLAIM_FILE);

        if (!file.exists()) {
            return claims;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length != 5) {
                    continue;
                }

                ClaimRequest claim = new ClaimRequest(
                        Integer.parseInt(data[0]),
                        Integer.parseInt(data[1]),
                        data[2],
                        data[3]
                );

                claim.setStatus(ClaimStatus.valueOf(data[4]));

                claims.add(claim);
            }

        } catch (Exception e) {
            System.out.println("認領資料讀取失敗：" + e.getMessage());
        }

        return claims;
    }
}
