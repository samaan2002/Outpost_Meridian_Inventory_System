package OutpostMeridian.service;

import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Category;
import OutpostMeridian.model.items.Equipment;
import OutpostMeridian.model.items.Item;
import OutpostMeridian.repository.InventoryRepository;
import OutpostMeridian.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;

public class InventoryService {

    private ItemRepository itemRepository;
    private InventoryRepository inventoryRepository;
    private List<Item> availableItems;

    public InventoryService(ItemRepository itemRepository,
                            InventoryRepository inventoryRepository) {

        this.itemRepository = itemRepository;
        this.inventoryRepository = inventoryRepository;

        this.availableItems = itemRepository.getAllItems();
    }

    public List<Item> getAvailableItems() {
        return itemRepository.getAllItems();
    }

    public boolean addItem(Inventory inventory, int itemId, int amount) {

        if (amount <= 0) {
            return false;
        }

        Item item = itemRepository.getItemById(itemId);

        if (item == null) {
            return false;
        }

        double newWeight =
                getCurrentWeight(inventory)
                        + (item.getWeight() * amount);

        if (newWeight > inventory.getMAX_WEIGHT()) {
            return false;
        }

        if (item.isStackble()) {

            for (InventorySlot slot : inventory.getSlots()) {

                if (!slot.isEmpty()
                        && slot.getItem().getId() == item.getId()
                        && slot.getQuantity() < item.getMaxStack()) {

                    int freeSpace =
                            item.getMaxStack()
                                    - slot.getQuantity();

                    int toAdd =
                            Math.min(amount, freeSpace);

                    slot.setQuantity(
                            slot.getQuantity() + toAdd);

                    amount -= toAdd;

                    if (amount == 0) {
                        return true;
                    }
                }
            }
        }

        for (InventorySlot slot : inventory.getSlots()) {

            if (slot.isUnlocked() && slot.isEmpty()) {

                int quantityToPlace =
                        Math.min(amount, item.getMaxStack());

                slot.setItem(item);
                slot.setQuantity(quantityToPlace);

                amount -= quantityToPlace;

                if (amount == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean removeItem(Inventory inventory,
                              int slotIndex,
                              int amount) {

        InventorySlot slot =
                findSlot(inventory, slotIndex);

        if (slot == null) {
            return false;
        }

        //slot er tømt.
        if (slot.isEmpty()) {
            return false;
        }
        //Ugyldigt antal.
        if (amount <= 0) {
            return false;
        }

        int currentQuantity = slot.getQuantity();
        //fjern hele stacken.
        if (amount >= currentQuantity) {

            slot.clear();

        } else {
            //fjern en del stakken.
            slot.setQuantity(currentQuantity - amount);
        }
        return true;
    }

    public boolean sellItem(
            Inventory inventory,
            int slotNumber,
            int amount) {

        InventorySlot slot =
                findSlot(inventory, slotNumber);

        if (slot == null) {
            return false;
        }

        if (slot.isEmpty()) {
            return false;
        }

        if (amount <= 0) {
            return false;
        }

        if (amount > slot.getQuantity()) {
            return false;
        }

        Item item = slot.getItem();

        int creditsEarned = item.getValue() * amount;

        inventory.addCredits(creditsEarned);

        if (amount == slot.getQuantity()) {
            slot.clear();
        } else {
            slot.setQuantity(
                    slot.getQuantity() - amount
            );
        }
        return true;
    }


    public double getCurrentWeight(Inventory inventory) {

        double totalWeight = 0;

        for (InventorySlot slot : inventory.getSlots()) {

            if (!slot.isEmpty()) {

                totalWeight +=
                        slot.getItem().getWeight()
                                * slot.getQuantity();
            }
        }
        return totalWeight;
    }

    public int getUnlockedSlotsCount(Inventory inventory) {

        int count = 0;

        for (InventorySlot slot : inventory.getSlots()) {

            if (slot.isUnlocked()) {
                count++;
            }
        }
        return count;
    }

    public boolean upgradeInventory(Inventory inventory,
                                    int extraSlots) {
        if (extraSlots <= 0) {
            return false;
        }

        if (getUnlockedSlotsCount(inventory)
                + extraSlots
                > inventory.getMAX_SLOTS()) {

            return false;
        }

        final int SLOT_PRICE = 100;

        int totalPrice = extraSlots * SLOT_PRICE;

        //Har spilleren nok credits?
        if (!inventory.spendCredits(totalPrice)) {
            return false;
        }

        int unlockedSlots = 0;

        for (InventorySlot slot : inventory.getSlots()) {

            if (!slot.isUnlocked()) {

                slot.setUnlocked(true);
                unlockedSlots++;

                if (unlockedSlots == extraSlots) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<InventorySlot> searchByName(Inventory inventory,
                                            String query) {

        List<InventorySlot> results = new ArrayList<>();

        for (InventorySlot slot : inventory.getSlots()) {

            if (!slot.isEmpty()
                    && slot.getItem()
                    .getName()
                    .toLowerCase()
                    .contains(query.toLowerCase())) {

                results.add(slot);
            }
        }
        return results;
    }

    public List<InventorySlot> searchByCategory(Inventory inventory,
                                                Category category) {

        List<InventorySlot> results = new ArrayList<>();

        for (InventorySlot slot : inventory.getSlots()) {

            if (!slot.isEmpty()
                    && slot.getItem().getCategory() == category) {

                results.add(slot);
            }
        }
        return results;
    }

    public void sortByName(Inventory inventory) {

        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {

            for (int j = 0; j < slots.size() - 1 - i; j++) {

                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                if (current.getItem().getName()
                        .compareToIgnoreCase(
                                next.getItem().getName()) > 0) {

                    slots.set(j, next);
                    slots.set(j + 1, current);

                }
            }
        }
    }

    public void sortByWeight(Inventory inventory) {

        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {
            for (int j = 0; j < slots.size() - 1 - i; j++) {

                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                if (current.getItem().getWeight()
                        > next.getItem().getWeight()) {

                    slots.set(j, next);
                    slots.set(j + 1, current);
                }
            }
        }
    }

    public void sortByCategory(Inventory inventory) {

        List<InventorySlot> slots = inventory.getSlots();

        for (int i = 0; i < slots.size() - 1; i++) {

            for (int j = 0; j < slots.size() - 1 - i; j++) {

                InventorySlot current = slots.get(j);
                InventorySlot next = slots.get(j + 1);

                if (current.isEmpty() || next.isEmpty()) {
                    continue;
                }

                if (current.getItem().getCategory()
                        .name()
                        .compareTo(
                                next.getItem()
                                        .getCategory()
                                        .name()) > 0) {

                    slots.set(j, next);
                    slots.set(j + 1, current);
                }
            }
        }
    }

    public boolean equipHandItem(Inventory inventory,
                                 int slotIndex) {

        InventorySlot slot = findSlot(inventory, slotIndex);

        if (slot == null) {
            return false;
        }

        if (slot.isEmpty()) {
            return false;
        }

        if (!(slot.getItem() instanceof Equipment)) {
            return false;
        }

        Equipment equipment =
                (Equipment) slot.getItem();

        if (inventory.getMainHand() != null
        && inventory.getMainHand()
        == inventory.getOffHand()) {

            return false;
        }

        switch (equipment.getHandType()) {

            case MAIN_HAND:
                inventory.setMainHand(equipment);
                break;

            case OFF_HAND:
                inventory.setOffHand(equipment);
                break;

            case TWO_HANDED:
                inventory.setMainHand(equipment);
                inventory.setOffHand(equipment);
                break;

            case NONE:
                return false;
        }
        return true;
    }

    public void unequipHands(Inventory inventory) {

        inventory.setMainHand(null);
        inventory.setOffHand(null);
    }
    //Afmonter kun Main Hand
    public void unequipMainHand(Inventory inventory) {

        if (inventory.getMainHand() != null
                && inventory.getMainHand() == inventory.getOffHand()) {
            //Tohåndsudstyr kræver begge hænder
            unequipHands(inventory);
        } else {

            inventory.setMainHand(null);
        }
    }
    //Afmonter kun Off Hand
    public void unequipOffHand(Inventory inventory) {

        if (inventory.getOffHand() != null
                && inventory.getMainHand() == inventory.getOffHand()) {
            //Tohånsudstyr kræver begge hænder
            unequipHands(inventory);
        } else {

            inventory.setOffHand(null);
        }
    }

    public void saveInventory(Inventory inventory) {

        inventoryRepository.saveInventory(inventory);
    }

    public void loadInventory(Inventory inventory) {
        inventoryRepository.loadInventory(inventory);
    }

    private InventorySlot findSlot(
            Inventory inventory,
            int slotNumber) {

        for (InventorySlot slot : inventory.getSlots()) {

            if (slot.getSlotIndex() == slotNumber) {
                return slot;
            }
        }
        return null;
    }

}
