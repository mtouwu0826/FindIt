
package findit.model;

public class ClaimRequest {

    private int id;
    private int itemId;
    private String claimantName;
    private String reason;
    private ClaimStatus status;

    public ClaimRequest(int id, int itemId,
                        String claimantName, String reason) {

        this.id = id;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.reason = reason;
        this.status = ClaimStatus.PENDING;
    }

    public int getId() {
        return id;
    }

    public int getItemId() {
        return itemId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public String getReason() {
        return reason;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "申請編號：" + id
                + " | 物品編號：" + itemId
                + " | 申請人：" + claimantName
                + " | 狀態：" + status
                + "\n認領理由：" + reason;
    }
}
