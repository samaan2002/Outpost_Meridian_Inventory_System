package OutpostMeridian.cli;

import OutpostMeridian.facade.GameFacade;
import OutpostMeridian.model.Inventory;
import OutpostMeridian.model.InventorySlot;
import OutpostMeridian.model.items.Item;
import OutpostMeridian.repository.ItemRepository;

import java.sql.SQLException;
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

        while (running) {

            printMainMenu();

            System.out.println("Vælg en mulighed: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 0) {
                running = false;
                System.out.println("Programmet afsluttes.");
            } else {

                handleChoice(choice);
            }
        }
    }

    private void printMainMenu() {

        System.out.println("\n====== OUTPOST MERIDIAN =====");
        System.out.println("1. Vis inventory");
        System.out.println("2. Tilføje item");
        System.out.println("3. Fjern item");
        System.out.println("4. Søg og sortér");
        //System.out.println("5. Udstyr item");
        System.out.println("6. Vis items");
        System.out.println("7. Gem inventory\n");
        System.out.println("0. Afslut");
        System.out.println();
    }

    private void handleChoice(int choice) {

        switch (choice) {

            case 1:
                showInventory();
                break;

            case 2:
                addItemMenu();
                break;

            case 3:
                removeItemMenu();
                break;

            case 4:
                searchAndSortMenu();
                break;

            case 5:
               // equipMenu();
                break;

            case 6:
                showAllItems();
                break;

            case 7:
                facade.saveProgress();
                System.out.println("Inventory gemt.");
                break;

            default:
                System.out.println("Ugyldigt valg.");
        }
    }

    private void showInventory() {

        System.out.println("\n===== INVENTORY =====");

        System.out.println(facade.getInventoryStatus());

        for (InventorySlot slot : facade.getInventorySlots()) {

            if (!slot.isUnlocked()) {
                continue;
            }
            System.out.println("Slot " + slot.getSlotIndex() + ": ");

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

        List<Item> items = facade.getAllDatabaseItems();
        System.out.println("Antal items: " + items.size());


        for (Item item : facade.getAllDatabaseItems()) {

            System.out.println(
                    item.getId()
                            + ": "
                            + item.getDisplayDetails()
            );
        }

        System.out.print("Indtast item-id: ");
        int itemId = scanner.nextInt();

        System.out.print("Indtast antal: ");
        int amount = scanner.nextInt();

        scanner.nextLine();

        boolean success =
                facade.addItem(itemId, amount);

        if (success) {

            System.out.println(
                    "Item tilføjet til inventory."
            );
        } else {
            System.out.println(
                    "Kunne ikke tilføje item."
            );
        }
    }

    private void removeItemMenu() {

        System.out.println("\n===== FJERN ITEM=====");

        System.out.print("Indtast slotnummer: ");
        int slotIndex = scanner.nextInt();

        System.out.println("Indtast antal: ");
        int amount = scanner.nextInt();

        scanner.nextLine();

        boolean success =
                facade.removeItem(
                        slotIndex,
                        amount
                );

        if (success) {

            System.out.println(
                    "Item fjernet fra inventory."
            );
        } else {

            System.out.println(
                    "Kunne ikke fjerne item."
            );
        }
    }

    private void searchAndSortMenu() {

        System.out.println("\n===== SØG OG SORTÉR =====");
        System.out.println("1. Søg efter item");
        System.out.println("2. Sortér efter navn");
        System.out.println("3. Sortér efter vægt");
        System.out.println("4. Sortér efter kategori");

        System.out.print("Indtast din valg: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:

                System.out.print("Indtast søgeord: ");
                String keyword = scanner.nextLine();

                List<InventorySlot> results =
                        facade.searchItems(keyword);

                if (results.isEmpty()) {

                    System.out.println("Ingen items fundet.");
                } else {

                    for (InventorySlot slot : results) {

                        System.out.println(
                                "Slot "
                                        + slot.getSlotIndex()
                                        + ": "
                                        + slot.getItem().getDisplayDetails()
                                        + " | Antal: "
                                        + slot.getQuantity()
                        );
                    }
                }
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

        System.out.println("\n===== UDSTYR ITEM=====");

        System.out.print("Indtast slotnummer: ");
        int slotIndex = scanner.nextInt();
        scanner.nextLine();

        boolean success = facade.equipItem(slotIndex);

        if (success) {

            System.out.println("Item udstyret.");
        } else {

            System.out.println("Kunne ikke udstyre.");
        }
    }

    private void showAllItems() {

        System.out.println("\n===== ALLE ITEMS =====");

        List<Item> items = facade.getAllDatabaseItems();

        if (items.isEmpty()) {

            System.out.println("Ingen items fundet.");
            return;
        }

        for (Item item : items) {

            System.out.println(
                    item.getId()
                            + " | "
                            + item.getDisplayDetails()
            );
        }
    }
}
