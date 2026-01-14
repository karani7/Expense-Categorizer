import java.util.*;

public class ExpenseCategorizer {

    // Store expenses by category
    private Map<String, List<Expense>> categorizedExpenses;
    private Map<String, Double> categoryTotals;

    // Keywords for auto-categorization
    private Map<String, String[]> categoryKeywords;

    public ExpenseCategorizer() {
        categorizedExpenses = new HashMap<>();
        categoryTotals = new HashMap<>();
        categoryKeywords = new HashMap<>();

        // Initialize categories
        initializeCategories();
        setupKeywords();
    }

    private void initializeCategories() {
        String[] categories = {"Food", "Transport", "Bills", "Entertainment", "Shopping", "Other"};
        for (String category : categories) {
            categorizedExpenses.put(category, new ArrayList<>());
            categoryTotals.put(category, 0.0);
        }
    }

    private void setupKeywords() {
        // Define keywords for each category
        categoryKeywords.put("Food", new String[]{
                "restaurant", "grocery", "cafe", "pizza", "burger", "lunch",
                "dinner", "breakfast", "coffee", "starbucks", "food", "mcdonald"
        });

        categoryKeywords.put("Transport", new String[]{
                "uber", "taxi", "bus", "train", "gas", "fuel", "parking",
                "metro", "lyft", "toll", "car"
        });

        categoryKeywords.put("Bills", new String[]{
                "electricity", "water", "internet", "phone", "rent", "insurance",
                "utilities", "subscription", "netflix", "spotify"
        });

        categoryKeywords.put("Entertainment", new String[]{
                "movie", "cinema", "concert", "game", "ticket", "theater",
                "sports", "gym", "club"
        });

        categoryKeywords.put("Shopping", new String[]{
                "amazon", "store", "mall", "clothes", "shoes", "electronics",
                "book", "walmart", "target"
        });
    }

    // Auto-categorize based on description
    private String autoCategorizе(String description) {
        String lowerDesc = description.toLowerCase();

        for (Map.Entry<String, String[]> entry : categoryKeywords.entrySet()) {
            String category = entry.getKey();
            String[] keywords = entry.getValue();

            for (String keyword : keywords) {
                if (lowerDesc.contains(keyword)) {
                    return category;
                }
            }
        }

        return "Other";
    }

    public void addExpense(String description, double amount) {
        String category = autoCategorizе(description);
        Expense expense = new Expense(description, amount, category);

        // Add to categorized list
        categorizedExpenses.get(category).add(expense);

        // Update category total
        categoryTotals.put(category, categoryTotals.get(category) + amount);

        System.out.println("✓ Added: " + description + " ($" + amount + ") → " + category);
    }

    public void displayMonthlySummary() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                   MONTHLY EXPENSE SUMMARY");
        System.out.println("=".repeat(60));

        double grandTotal = 0.0;

        // Sort categories by total (highest first)
        List<Map.Entry<String, Double>> sortedCategories = new ArrayList<>(categoryTotals.entrySet());
        sortedCategories.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for (Map.Entry<String, Double> entry : sortedCategories) {
            String category = entry.getKey();
            double total = entry.getValue();

            if (total > 0) {
                System.out.println("\n" + category.toUpperCase());
                System.out.println("-".repeat(60));

                List<Expense> expenses = categorizedExpenses.get(category);
                for (Expense exp : expenses) {
                    System.out.printf("  • %-40s $%.2f%n", exp.description, exp.amount);
                }

                System.out.printf("  Category Total: $%.2f%n", total);
                grandTotal += total;
            }
        }

        System.out.println("\n" + "=".repeat(60));
        System.out.printf("GRAND TOTAL: $%.2f%n", grandTotal);
        System.out.println("=".repeat(60));

        // Show percentage breakdown
        displayPercentageBreakdown(grandTotal);
    }

    private void displayPercentageBreakdown(double grandTotal) {
        if (grandTotal == 0) return;

        System.out.println("\nPERCENTAGE BREAKDOWN:");
        System.out.println("-".repeat(60));

        List<Map.Entry<String, Double>> sortedCategories = new ArrayList<>(categoryTotals.entrySet());
        sortedCategories.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        for (Map.Entry<String, Double> entry : sortedCategories) {
            String category = entry.getKey();
            double total = entry.getValue();

            if (total > 0) {
                double percentage = (total / grandTotal) * 100;
                System.out.printf("  %-15s $%-10.2f (%5.1f%%) %s%n",
                        category + ":", total, percentage, getBar(percentage));
            }
        }
    }

    private String getBar(double percentage) {
        int bars = (int) (percentage / 5);
        return "█".repeat(bars);
    }

    // Inner class for Expense
    static class Expense {
        String description;
        double amount;
        String category;

        Expense(String description, double amount, String category) {
            this.description = description;
            this.amount = amount;
            this.category = category;
        }
    }

    public static void main(String[] args) {
        ExpenseCategorizer categorizer = new ExpenseCategorizer();
        Scanner scanner = new Scanner(System.in);

        System.out.println("╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║          EXPENSE CATEGORIZER - Monthly Tracker            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.println("\nCommands: 'add' to add expense, 'summary' to view, 'quit' to exit\n");

        while (true) {
            System.out.print("Enter command: ");
            String command = scanner.nextLine().trim().toLowerCase();

            if (command.equals("quit") || command.equals("exit")) {
                System.out.println("\nGoodbye! 👋");
                break;
            }
            else if (command.equals("add")) {
                System.out.print("Description: ");
                String description = scanner.nextLine().trim();

                System.out.print("Amount: $");
                try {
                    double amount = Double.parseDouble(scanner.nextLine().trim());
                    categorizer.addExpense(description, amount);
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid amount. Please enter a number.");
                }
            }
            else if (command.equals("summary")) {
                categorizer.displayMonthlySummary();
            }
            else {
                System.out.println("❌ Unknown command. Use 'add', 'summary', or 'quit'");
            }

            System.out.println();
        }

        scanner.close();
    }
}