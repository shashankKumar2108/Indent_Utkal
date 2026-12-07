package models;

import java.util.ArrayList;
import java.util.List;

/**
 * Test data model for one Department Indent end-to-end execution loaded from Excel or CSV.
 */
public class DeptIndentTestData {

    private String username;
    private String password;
    private String indentStore;
    private String supplyStore;
    private String priority;
    private boolean performReturn;
    private String returnReason;
    private final List<ItemSpec> items = new ArrayList<>();

    public static class ItemSpec {
        private final String itemCode;
        private String itemName;
        private final int indentQty;
        private final int approvedQty;
        private final int issueQty;
        private final int receiveQty;
        private int returnQty;

        public ItemSpec(String itemCode, int indentQty, int issueQty) {
            this.itemCode = itemCode;
            this.indentQty = indentQty;
            this.approvedQty = indentQty;
            this.issueQty = issueQty;
            this.receiveQty = issueQty;
            this.returnQty = 0;
        }

        public String getItemCode() {
            return itemCode;
        }

        public String getItemName() {
            return itemName;
        }

        public void setItemName(String itemName) {
            this.itemName = itemName;
        }

        public int getIndentQty() {
            return indentQty;
        }

        public int getApprovedQty() {
            return approvedQty;
        }

        public int getIssueQty() {
            return issueQty;
        }

        public int getReceiveQty() {
            return receiveQty;
        }

        public int getReturnQty() {
            return returnQty;
        }

        public void setReturnQty(int returnQty) {
            this.returnQty = returnQty;
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getIndentStore() {
        return indentStore;
    }

    public void setIndentStore(String indentStore) {
        this.indentStore = indentStore;
    }

    public String getSupplyStore() {
        return supplyStore;
    }

    public void setSupplyStore(String supplyStore) {
        this.supplyStore = supplyStore;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public boolean isPerformReturn() {
        return performReturn;
    }

    public void setPerformReturn(boolean performReturn) {
        this.performReturn = performReturn;
    }

    public String getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(String returnReason) {
        this.returnReason = returnReason;
    }

    public List<ItemSpec> getItems() {
        return items;
    }

    public void addOrUpdateItem(String itemCode, int indentQty, int issueQty) {
        items.add(new ItemSpec(itemCode, indentQty, issueQty));
    }

    public void applyReturnQty(String itemCode, int returnQty) {
        for (ItemSpec item : items) {
            if (item.getItemCode().equalsIgnoreCase(itemCode)) {
                item.setReturnQty(returnQty);
                return;
            }
        }
        ItemSpec fallback = new ItemSpec(itemCode, returnQty, returnQty);
        fallback.setReturnQty(returnQty);
        items.add(fallback);
    }

    @Override
    public String toString() {
        return username + " [" + indentStore + " -> " + supplyStore + ", items=" + items.size() + ", return=" + performReturn + "]";
    }
}
