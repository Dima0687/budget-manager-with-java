package de.eisner.budget;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BudgetManager {
    public enum Category {
        FOOD("Food"), CLOTHES("Clothes"), ENTERTAINMENT("Entertainment"), OTHER("Other");
        private final String name;

        Category(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private final PersistenceManager pm = new PersistenceManager();

    private double income = 0;
    private Map<Category, List<Expense>> purchases = new LinkedHashMap<>();

    public BudgetManager() {
        for (Category c : Category.values()) {
            purchases.put(c, new LinkedList<>());
        }
    }

    public void addPurchase(String name, double price, Category category) {
        purchases.get(category).add(new Expense(name, price));
    }

    public List<Expense> getPurchasesByCategory(Category category) {
        return purchases.get(category);
    }

    public List<Expense> getAllPurchases() {
        return purchases.values().stream()
                .flatMap(List::stream)
                .toList();
    }

    public void addIncome(double amount) {
        if (amount > 0) this.income += amount;
    }

    private double getIncome() {
        return income;
    }

    public double getBalance() {
        double totalExpenses = getAllPurchases().stream()
                .mapToDouble(Expense::price)
                .sum();
        return Math.max(0, income - totalExpenses);
    }

    public List<Expense> getSortedAllPurchases() {
        return getAllPurchases().stream()
                .sorted((e1, e2) -> Double.compare(e2.price(), e1.price()))
                .toList();
    }

    public List<Expense> getSortedPurchasesByCategory(Category category) {
        return purchases.get(category).stream()
                .sorted((e1, e2) -> Double.compare(e2.price(), e1.price()))
                .toList();
    }

    public List<String> getSortedPurchasesByType() {
        return getCategorySums().entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(e -> String.format("%s - %.2f", e.getKey().getName(), e.getValue()))
                .toList();
    }

    public Map<Category, Double> getCategorySums() {
        Map<Category, Double> sums = new LinkedHashMap<>();
        for (Category cat : Category.values()) {
            double sum = purchases.get(cat).stream()
                    .mapToDouble(Expense::price)
                    .sum();
            sums.put(cat, sum);
        }
        return sums;
    }

    public void save(String path) {
        Path p = Path.of(path);

        Stream<String> header = Stream.of(String.format("%s;%s;%.2f", null, "Income", income));

        Stream<String> data = purchases.entrySet().stream()
                .flatMap(entry -> entry
                        .getValue().stream()
                        .map(e -> String.format("%s;%s;%.2f", entry.getKey(), e.name(), e.price())
                        )
                );

        List<String> rows = Stream.concat(header, data).toList();
        pm.save(p, rows);
    }

    public void load(String pathString) {
        Path path = Path.of(pathString);
        List<String> allLines = pm.load(path);

        if (allLines.isEmpty()) return;

        String[] headerParts = allLines.getFirst().split(";", 3);
        this.income = Double.parseDouble(headerParts[2].replace(",", "."));

        this.purchases = allLines.stream()
                .skip(1)
                .map(line -> line.split(";", 3))
                .collect(Collectors.groupingBy(
                        parts -> Category.valueOf(parts[0].toUpperCase()), // Key-Mapper
                        LinkedHashMap::new, // Map Supplier
                        Collectors.mapping( // Downstream
                                parts -> new Expense(
                                        parts[1],
                                        Double
                                                .parseDouble(parts[2]
                                                        .replace(",", "."))),
                                Collectors.toList()
                        )
                ));
    }
}
