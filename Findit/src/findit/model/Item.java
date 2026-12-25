
package findit.model;

import java.time.LocalDate;

public class Item {

    private int id;
    private String name;
    private String category;
    private String color;
    private String location;
    private LocalDate date;
    private String description;
    private ItemType type;
    private ItemStatus status;

    public Item(int id, String name, String category,
                String color, String location,
                LocalDate date, String description,
                ItemType type) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.color = color;
        this.location = location;
        this.date = date;
        this.description = description;
        this.type = type;
        this.status = ItemStatus.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getColor() {
        return color;
    }

    public String getLocation() {
        return location;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public ItemType getType() {
        return type;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "編號：" + id
                + " | 名稱：" + name
                + " | 類別：" + category
                + " | 顏色：" + color
                + " | 地點：" + location
                + " | 日期：" + date
                + " | 類型：" + type
                + " | 狀態：" + status
                + "\n描述：" + description;
    }
}
