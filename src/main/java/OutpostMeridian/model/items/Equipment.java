package OutpostMeridian.model.items;

public class Equipment extends Item {

    private HandType handType;

    public Equipment(int id, String name, Category category, String subCategory, double weight, int maxStack, int value, String primaryStat, String description, HandType handType) {
        super(id, name, category, subCategory, weight, maxStack, value, primaryStat, description);
        this.handType = handType;
    }

    public HandType getHandType() {
        return handType;
    }


    @Override
    public String getDisplayDetails() {
        return name
                + " ["
                + category
                + " | Hånd: "
                + handType
                + " | Vægt: "
                + weight
                + " kg] Stat: "
                + primaryStat
                + " - "
                + description;
    }
}
