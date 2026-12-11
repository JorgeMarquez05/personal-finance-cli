package model;

public enum MenuOption {
    ADD_INCOME(1, "Add Income"),
    ADD_EXPENSE(2, "Add Expense"),
    LIST_ALL(3, "List All Transactions"),
    FILTER_BY_CATEGORY(4, "Filter by Category"),
    SHOW_SUMMARY(5, "Show Balance and Totals"),
    SAVE(6, "Save to CSV"),
    EXIT(7, "Exit");

    private final int code;
    private final String label;

    MenuOption(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static MenuOption fromCode(int code) {
        for (MenuOption option : values()) {
            if (option.code == code)
                return option;
        }
        return null;
    }

    public static void printMenuOptions() {
        for (MenuOption option : MenuOption.values()) {
            System.out.println(option.getCode() + ": " + option.getLabel());
        }
    }
}
