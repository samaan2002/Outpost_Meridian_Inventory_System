package OutpostMeridian.model;

import OutpostMeridian.model.items.Item;

public class InventorySlot {

    private int slotIndex;
    private Item item;
    private int quantity;
    private boolean isUnlocked;

    public InventorySlot(int slotIndex, Item item, int quantity, boolean isUnlocked) {
        this.slotIndex = slotIndex;
        this.item = item;
        this.quantity = quantity;
        this.isUnlocked = isUnlocked;
    }

    public boolean isEmpty() {
        return item == null;
    }

    public boolean isUnlocked() {
        return isUnlocked;
    }

    public void setUnlocked(boolean unlocked) {
        this.isUnlocked = unlocked;
    }

    public void clear() {
        this.item = null;
        this.quantity = 0;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;


    }




}

