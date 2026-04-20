package de.eisner.budget;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Locale locale = Locale.US;
    private static final Scanner scanner = new Scanner(System.in).useLocale(locale);
    private static final BudgetManager bm = new BudgetManager();

    public static void main(String[] args) {
        String fileName = "purchases.txt";
        while (true) {
            printMainMenu();
            String input = scanner.next();
            System.out.println();

            switch (input) {
                case "1" -> addIncome();
                case "2" -> addPurchaseMenu();
                case "3" -> showPurchaseMenu();
                case "4" -> System.out.printf(locale, "Balance: $%.2f%n%n", bm.getBalance());
                case "5" -> saveData(fileName);
                case "6" -> loadData(fileName);
                case "7" -> analyzeMenu();
                case "0" -> {
                    System.out.println("Bye!");
                    return;
                }
            }
        }
    }

    private static void saveData(String fileName) {
        bm.save(fileName);
        System.out.println("Purchases were saved!\n");
    }

    private static void loadData(String fileName) {
        bm.load(fileName);
        System.out.println("Purchases were loaded!\n");
    }

    private static void printMainMenu() {
        System.out.println("""
                Choose your action:
                1) Add income
                2) Add purchase
                3) Show list of purchases
                4) Balance
                5) Save
                6) Load
                7) Analyze (Sort)
                0) Exit""");
    }

    private static void analyzeMenu() {
        while (true) {
            System.out.println("""
                How do you want to sort?
                1) Sort all purchases
                2) Sort by type
                3) Sort certain type
                4) Back
                """);
            String choice = scanner.next();
            System.out.println();

            if ("4".equals(choice)) return;

            switch (choice) {
                case "1" -> sortAll();
                case "2" -> sortByType();
                case "3" -> sortCertainType();
            }
        }
    }

    private static void sortAll() {
        List<Expense> sorted = bm.getSortedAllPurchases();
        if (sorted.isEmpty()) {
            System.out.println("The purchase list is empty!\n");
            return;
        }
        System.out.println("All:");
        double total = 0;
        for (var e : sorted) {
            System.out.printf(locale, "%s $%.2f%n", e.name(), e.price());
            total += e.price();
        }
        System.out.printf(locale, "Total sum: $%.2f%n%n", total);
    }

    private static void sortByType() {
        System.out.println("Types:");
        Map<BudgetManager.Category, Double> sums = bm.getCategorySums();

        bm.getSortedPurchasesByType().forEach(System.out::println);

        double total = sums.values().stream().mapToDouble(d -> d).sum();
        System.out.printf(locale, "Total sum: $%.2f%n%n", total);
    }

    private static void sortCertainType() {
        System.out.println("""
                Choose the type of purchase
                1) Food
                2) Clothes
                3) Entertainment
                4) Other
                """);
        int choice = scanner.nextInt();
        System.out.println();

        if (choice < 0 || choice > 4) return;

        BudgetManager.Category cat = BudgetManager.Category.values()[choice - 1];
        List<Expense> sorted = bm.getSortedPurchasesByCategory(cat);

        System.out.println(cat.getName() + ":");
        if (sorted.isEmpty()) {
            System.out.println("The purchase list is empty!\n");
            return;
        }

        double total = 0;
        for (var e : sorted) {
            System.out.printf(locale, "%s $%.2f%n", e.name(), e.price());
            total += e.price();
        }
        System.out.printf(locale, "Total sum: $%.2f%n%n", total);
    }

    private static void addIncome() {
        System.out.println("Enter income:");
        bm.addIncome(scanner.nextDouble());
        System.out.println("Income was added!\n");
    }

    private static void addPurchaseMenu() {
        while (true) {
            System.out.println("""
                    Choose the type of purchase
                    1) Food
                    2) Clothes
                    3) Entertainment
                    4) Other
                    5) Back""");
            int choice = scanner.nextInt();
            if (choice == 5) {
                System.out.println();
                return;
            }

            BudgetManager.Category cat = BudgetManager.Category.values()[choice - 1];
            System.out.println("\nEnter purchase name:");
            scanner.nextLine(); // consume rest of the line before
            String name = scanner.nextLine();
            System.out.println("Enter its price:");
            double price = scanner.nextDouble();

            bm.addPurchase(name, price, cat);
            System.out.println("Purchase was added!\n");
        }
    }

    private static void showPurchaseMenu() {
        while (true) {
            System.out.println("""
                    Choose the type of purchases
                    1) Food
                    2) Clothes
                    3) Entertainment
                    4) Other
                    5) All
                    6) Back""");
            int choice = scanner.nextInt();
            if (choice == 6) {
                System.out.println();
                return;
            }

            System.out.println();
            List<Expense> list;
            if (choice == 5) {
                System.out.println("All:");
                list = bm.getAllPurchases();
            } else {
                BudgetManager.Category cat = BudgetManager.Category.values()[choice - 1];
                System.out.println(cat.getName() + ":");
                list = bm.getPurchasesByCategory(cat);
            }

            if (list.isEmpty()) {
                System.out.println("The purchase list is empty!");
            } else {
                double sum = 0;
                for (var exp : list) {
                    System.out.printf(locale, "%s $%.2f%n", exp.name(), exp.price());
                    sum += exp.price();
                }
                System.out.printf(locale, "Total sum: $%.2f%n", sum);
            }
            System.out.println();
        }
    }
}
