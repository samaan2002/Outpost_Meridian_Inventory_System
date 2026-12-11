package OutpostMeridian.cli;

import OutpostMeridian.facade.GameFacade;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Category;
import OutpostMeridian.model.items.Item;

import java.util.List;
import java.util.Scanner;

public class GameCli {
    private final GameFacade facade;
    private final Scanner scanner;

    public GameCli(GameFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        System.out.println("\n=== VELKOMMEN TIL OUTPOST MERIDIAN INVENTORY ===");

        while (running) {
            printMainMenu();
            System.out.println("\nVælg en mulighed: ");
            int choice = readInt();

            if (choice == 0) {

                facade.saveProgress();

                running = false;
                System.out.println("Inventory gemt.");
                System.out.println("Programmet afsluttes.");
            } else {

                handleChoice(choice);
            }
        }
    }

    private void handleChoice(int choice) {

        switch (choice) {

            case 1:
                showAllItems();
                break;
            case 2:
                showInventory();
                break;
            case 3:
                addItemMenu();
                break;
            case 4:
                removeItemMenu();
                break;
            case 5:
                sellItemMenu();
                break;
            case 6:
                searchAndSortMenu();
                break;
            case 7:
                equipMenu();
                break;
            case 8:
                upgradeSlotsMenu();
                break;
            case 9:
                facade.saveProgress();
                System.out.println("Inventory gemt.");
                break;

            default:
                System.out.println("Ugyldigt valg.");
        }
    }

    private void printMainMenu() {
        System.out.println("\n--------------------------------------------------");
        System.out.println(facade.getInventoryStatus());
        System.out.println("--------------------------------------------------");
        System.out.println("1. Se alle genstande i spillet (Database)");
        System.out.println("2. Vis mit inventory");
        System.out.println("3. Tilføj genstand til inventory");
        System.out.println("4. Fjern genstand fra inventory");
        System.out.println("5. Sælg genstand for credits");
        System.out.println("6. Søg eller sorter i inventory");
        System.out.println("7. Udstyr / afmonter håndudstyr");
        System.out.println("8. Opgrader inventory-pladser (100 credits pr. plads)");
        System.out.println("9. Gem fremskridt manuelt");
        System.out.println("0. Gem og afslut");
    }

    private void showAllItems() {

        System.out.println("\n--- TILGÆNGELIGE GENSTANDE ---");

        List<Item> items =
                facade.getAllDatabaseItems();

        for (Category category : Category.values()) {

            System.out.println("\n--- " + category + " ---");

            for (Item item : items) {

                if (item.getCategory() == category) {
                    System.out.println(
                            "ID: "
                                    + item.getId()
                                    + " | "
                                    + item.getDisplayDetails()
                                    + " | Værdi: "
                                    + item.getValue()
                                    + " Credits"
                    );
                }
            }
        }
    }

    private void showInventory() {

        System.out.println("\n===== DIT INVENTORY =====");
        System.out.println(facade.getInventoryStatus());

        for (InventorySlot slot : facade.getInventorySlots()) {
            if (!slot.isUnlocked()) {
                continue;
            }

            System.out.print("Slot " + slot.getSlotIndex() + ": ");

            if (slot.isEmpty()) {
                System.out.println("[Tom]");
            } else {
                System.out.println(
                        slot.getItem().getDisplayDetails()
                                + " | Antal: "
                                + slot.getQuantity()
                );
            }
        }
    }

    private void addItemMenu() {

        System.out.println("\n===== TILFØJ ITEM=====");
        showAllItems();

        System.out.print("Indtast item-id: ");
        int itemId = readInt();

        System.out.print("Indtast antal: ");
        int amount = readInt();

        if (facade.addItem(itemId, amount)) {
            System.out.println("Item tilføjet til inventory.");
        } else {
            System.out.println("Kunne ikke tilføje item.");
        }
    }

    private void removeItemMenu() {

        System.out.println("\n===== FJERN ITEM=====");

        System.out.print("Indtast slotnummer: ");
        int slotIndex = readInt();

        System.out.println("Indtast antal: ");
        int amount = readInt();

        if (facade.removeItem(slotIndex, amount)) {
            System.out.println("Item fjernet fra inventory.");
        } else {
            System.out.println("Kunne ikke fjerne item.");
        }
    }

    private void sellItemMenu() {

        System.out.println("\n===== SÆLG ITEM =====");
        showInventory();

        System.out.println("Indtast slotnummer: ");
        int slotNumber = readInt();

        System.out.println("Indtast antal: ");
        int amount = readInt();

        if (facade.sellItem(slotNumber, amount)) {
            System.out.println("Item solgt. Credits er tilføjet.");
        } else {
            System.out.println("Kunne ikke sælge item fra det valgte slot.");
        }
    }

    private void searchAndSortMenu() {

        System.out.println("\n===== SØG OG SORTÉR =====");
        System.out.println("1. Søg efter navn");
        System.out.println("2. Sortér efter navn");
        System.out.println("3. Sortér efter vægt");
        System.out.println("4. Sortér efter kategori");

        System.out.print("Indtast valg: ");

        int choice = readInt();

        switch (choice) {

            case 1:
                System.out.print("Indtast søgeord: ");

                String keyword = scanner.nextLine();

                List<InventorySlot> results =
                        facade.searchItems(keyword);

                printSearchResults(results);

                break;

            case 2:

                facade.sortInventory("name");
                System.out.println("Inventory sorteret efter navn.");
                break;

            case 3:

                facade.sortInventory("weight");
                System.out.println("Inventory sorteret efter vægt.");
                break;

            case 4:

                facade.sortInventory("category");
                System.out.println("Inventory sorteret efter kategori.");
                break;

            default:

                System.out.println("Ugyldigt valg.");
        }
    }

    private void equipMenu() {

        showInventory();

        System.out.println("\n===== UDSTYR ITEM=====");
        System.out.println("1. Udstyr item");
        System.out.println("2. Afmontér Main Hand");
        System.out.println("3. Afmontér Off Hand");
        System.out.println("4. Afmontér alt");

        int choice = readInt();

        switch (choice) {

            case 1:
                System.out.print("Indtast slotnummer: ");

                int slotNumber = readInt();

                if (facade.equipItem(slotNumber)) {
                    System.out.println("Item udstyret.");
                } else {
                    System.out.println("Kunne ikke udstyre item.");
                }
                break;

            case 2:

                facade.unequipMainHand();

                System.out.println(
                        "Main Hand blev afmonteret."
                );
                break;

            case 3:

                facade.unequipOffHand();

                System.out.println(
                        "Off Hand blev afmonteret."
                );
                break;

            case 4:

                facade.unequipHands();

                System.out.println(
                        "Alt udstyr blev afmonteret."
                );
                break;

            default:
                System.out.println("Ugyldigt valg.");
        }

    }

    private void printSearchResults(
            List<InventorySlot> results) {

        if (results.isEmpty()) {

            System.out.println("Ingen items fundet.");
            return;
        }

        for (InventorySlot slot : results) {

            System.out.println(
                    "Slot "
                            + slot.getSlotIndex()
                            + " | "
                            + slot.getItem()
                            .getDisplayDetails()
                            + " | Antal: "
                            + slot.getQuantity()
            );
        }
    }

    private void upgradeSlotsMenu() {

        System.out.println("Hvor mange slots vil du købe?: ");
        int amount = readInt();

        if (facade.upgradeSlots(amount)) {

            System.out.println("Slot opgraderet.");

        } else {

            System.out.println("Kunne ikke opgradere slots.");
        }
    }

    private int readInt() {

        while (true) {

            try {
                int value =
                        Integer.parseInt(
                                scanner.nextLine()
                        );

                if (value < 0) {

                    System.out.println("Tallet må ikke være negativ.");

                    continue;
                }
                return value;

            } catch (NumberFormatException e) {

                System.out.println(
                        "Indtast venligt et gyldigt heltal."
                );
            }
        }
    }
}
