package OutpostMeridian.facade;

import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Item;
import OutpostMeridian.service.InventoryService;

import java.util.List;

//Den her klasse videresender kald til InventoryService.
public class GameFacade {

    private Inventory inventory;
    private InventoryService inventoryService;

    public GameFacade(Inventory inventory, InventoryService inventoryService) {

        this.inventory = inventory;
        this.inventoryService = inventoryService;
    }


    public List<InventorySlot> getInventorySlots() {
        return inventory.getSlots();
    }

    public List<Item> getAllDatabaseItems() {
        return inventoryService.getAvailableItems();
    }

    public boolean addItem(int itemId, int amount) {

        return inventoryService.addItem(
                inventory,
                itemId,
                amount
        );
    }

    public boolean removeItem(int slotIndex,
                              int amount) {

        return inventoryService.removeItem(
                inventory,
                slotIndex,
                amount
        );
    }

    public List<InventorySlot> searchItems(String keyword) {

        return inventoryService.searchByName(
                inventory,
                keyword
        );
    }

    public void sortInventory(String criteria) {

        switch (criteria.toLowerCase()) {

            case "name":
                inventoryService.sortByName(inventory);
                break;

            case "weight":
                inventoryService.sortByWeight(inventory);
                break;

            case "category":
                inventoryService.sortByCategory(inventory);
                break;

            default:
                break;
        }
    }

    public boolean upgradeSlots(int amount) {

        return inventoryService.upgradeInventory(
                inventory,
                amount
        );
    }

    public boolean equipItem(int slotIndex) {

        return inventoryService.equipHandItem(
                inventory,
                slotIndex
        );
    }

    //for afmontér begge hænder:
    public void unequipHands() {

        inventoryService.unequipHands(inventory);
    }
    //for afmontér Main_Hand:
    public void unequipMainHand() {

        inventoryService.unequipMainHand(inventory);
    }
    //for at afmontér Off_Hand:
    public void unequipOffHand() {

        inventoryService.unequipOffHand(inventory);
    }

    public void saveProgress() {

        inventoryService.saveInventory(
                inventory
        );
    }

    public String getInventoryStatus() {

        double currentWeight = inventoryService.getCurrentWeight(inventory);
        int unlockedSlots = inventoryService.getUnlockedSlotsCount(inventory);

        String mainHandName = "Tom";
        if (inventory.getMainHand() != null) {
            mainHandName = inventory.getMainHand().getName();
        }

        String offHandName = "Tom";
        if (inventory.getOffHand() != null) {
            offHandName = inventory.getOffHand().getName();
        }
        return "Credits: " + inventory.getCredits()
                + " | Vægt: " + currentWeight + " / " + inventory.getMAX_WEIGHT() + " kg"
                + " | Åbne slots: " + unlockedSlots + "/" + inventory.getMAX_SLOTS()
                + " | Main Hand: " + mainHandName
                + " | Off-Hand: " + offHandName;
    }

    public boolean sellItem(int slotNumber, int amount) {
        return inventoryService.sellItem(inventory, slotNumber, amount);
    }

}
