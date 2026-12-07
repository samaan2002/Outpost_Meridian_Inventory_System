package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.Inventory;

public class InventoryRepository {

    private DatabaseConnection dbConnection;
    private ItemRepository itemRepository;

    public InventoryRepository(DatabaseConnection dbConnection,
                               ItemRepository itemRepository) {

        this.dbConnection = dbConnection;
        this.itemRepository = itemRepository;
    }

    public void saveInventory(Inventory inventory) {


    }

    public void loadInventory(Inventory inventory) {


    }

}
