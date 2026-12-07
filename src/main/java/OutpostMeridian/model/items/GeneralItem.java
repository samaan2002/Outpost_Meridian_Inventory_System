package OutpostMeridian.model.items;

public class GeneralItem extends Item {

    public GeneralItem(int id, String name, Category category, String subCategory, double weight, int maxStack, int value, String primaryStat, String description) {
        super(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
    }

    @Override
    public String getDisplayDetails() {
        return name
                + " [ Category: " + category
                + " | Maks stak: " + maxStack
                + " | Vægt: " + weight + " kg] "
                + description;
    }
}
