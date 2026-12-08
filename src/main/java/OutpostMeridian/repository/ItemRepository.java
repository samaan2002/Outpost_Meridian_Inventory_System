package OutpostMeridian.repository;

import OutpostMeridian.config.DatabaseConnection;
import OutpostMeridian.model.items.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemRepository {

    private DatabaseConnection dbConnection;

    public ItemRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public List<Item> getAllItems() {

        List<Item> items = new ArrayList<>();

        String sql = "SELECT * FROM items";

        try (
                Connection connection = dbConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)
        ) {

            while (resultSet.next()) {

                Category category =
                        Category.valueOf(
                                resultSet.getString("category")
                                        .toUpperCase()
                        );

                Item item;

                switch (category) {

                    case WEAPON:
                    case TOOL:
                    case TECHNOLOGY:

                        String handTypeString =
                                resultSet.getString("hand_type")
                                        .toUpperCase();

                        HandType handType;

                        switch (handTypeString) {
                            case "MAIN_HAND":
                                handType = HandType.MAIN_HAND;
                                break;

                            case "OFF_HAND":
                                handType = HandType.OFF_HAND;
                                break;

                            case "TWO_HANDED":
                                handType = HandType.TWO_HANDED;
                                break;

                            default:
                                handType = HandType.NONE;
                        }

                        item = new Equipment(
                                resultSet.getInt("id"),
                                resultSet.getString("name"),
                                category,
                                resultSet.getString("sub_category"),
                                resultSet.getDouble("weight_kg"),
                                resultSet.getInt("max_stack"),
                                resultSet.getInt("value"),
                                resultSet.getString("primary_stat"),
                                resultSet.getString("description"),
                                handType
                        );
                        break;

                    case CONSUMABLE:

                        item = new Consumable(
                                resultSet.getInt("id"),
                                resultSet.getString("name"),
                                category,
                                resultSet.getString("sub_category"),
                                resultSet.getDouble("weight_kg"),
                                resultSet.getInt("max_stack"),
                                resultSet.getInt("value"),
                                resultSet.getString("primary_stat"),
                                resultSet.getString("description")
                        );
                        break;

                    default:

                        item = new GeneralItem(
                                resultSet.getInt("id"),
                                resultSet.getString("name"),
                                category,
                                resultSet.getString("sub_category"),
                                resultSet.getDouble("weight_kg"),
                                resultSet.getInt("max_stack"),
                                resultSet.getInt("value"),
                                resultSet.getString("primary_stat"),
                                resultSet.getString("description")
                                );
                }
                items.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public Item getItemById(int id) {

        List<Item> items = getAllItems();

        for (Item item : items) {

            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

}

