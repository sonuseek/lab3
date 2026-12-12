package lab3;
public enum Dish {
    SALAD("Salad", 600, Equipment.PREP_TABLE),
    SOUP("Soup", 1_200, Equipment.STOVE),
    PIZZA("Pizza", 1_800, Equipment.OVEN);

    private final String displayName;
    private final int cookingMillis;
    private final Equipment equipment;

    Dish(String displayName, int cookingMillis, Equipment equipment) {
        this.displayName = displayName;
        this.cookingMillis = cookingMillis;
        this.equipment = equipment;
    }

    public String displayName() {
        return displayName;
    }

    public int cookingMillis() {
        return cookingMillis;
    }

    public Equipment equipment() {
        return equipment;
    }
}