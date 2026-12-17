package model;

public enum MenuOption {
    ADD_INCOME(1, "Add Income"),
    ADD_EXPENSE(2, "Add Expense"),
    LIST_ALL(3, "List All Transactions"),
    FILTER_BY_CATEGORY(4, "Filter by Category"),
    FILTER_BY_TYPE(5, "Filter by Type"),
    FILTER_BY_MONTH(6, "Filter by Month"),
    SHOW_SUMMARY(7, "Show Balance and Totals"),
    EXPORT_YEAR_CSV(8, "Export year Csv"),
    EXPORT_MONTHLY_CSV(9, "Export Monthly Csv"),
    SAVE(10, "Save to CSV"),
    EXIT(11, "Exit");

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
