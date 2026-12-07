package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.items.Category;
import OutpostMeridian.model.items.GeneralItem;
import OutpostMeridian.model.items.Item;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {

    private DatabaseConnection dbConnection;

    private List<Item> items = new ArrayList<>();

    public ItemRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public List<Item> getAllItems() {

        String sql = "SELECT * FROM items";

        try {
            Connection connection = dbConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {

                Item item = new GeneralItem(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        Category.valueOf(
                                resultSet.getString("category")
                                        .toUpperCase()
                        ),
                        resultSet.getString("sub_category"),
                        resultSet.getDouble("weight_kg"),
                        resultSet.getInt("max_stack"),
                        resultSet.getInt("value"),
                        resultSet.getString("primary_stat"),
                        resultSet.getString("description")
                );

                items.add(item);

                System.out.println(resultSet.getInt("id")
                        + " | "
                        + resultSet.getString("name")
                        + " | "
                        + resultSet.getString("category")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        System.out.println("Antal fundne rækker: " + items.size());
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
