package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.items.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemRepository {

    private DatabaseConnection dbConnection;

    private List<Item> items = new ArrayList<>();

    public ItemRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public List<Item> getAllItems() {
        return items;
    }

    public Item getItemById(int id) {

        for (Item item : items) {

            if (item.getId() == id) {
                return item;
            }
        }

        return null;
    }
}
