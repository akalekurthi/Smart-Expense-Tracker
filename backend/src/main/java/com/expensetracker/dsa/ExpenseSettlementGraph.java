package com.expensetracker.dsa;

import java.util.*;

/**
 * Graph-based settlement algorithm for optimal family expense settlement
 * Uses Min-Cash Flow algorithm to minimize the number of transactions
 * Time Complexity: O(n^2) where n is the number of people
 * Space Complexity: O(n^2) for adjacency matrix
 */
public class ExpenseSettlementGraph {
    
    private int numPeople;
    private double[][] graph;
    private List<String> people;
    private Map<String, Integer> personToIndex;
    
    public ExpenseSettlementGraph(List<String> people) {
        this.people = new ArrayList<>(people);
        this.numPeople = people.size();
        this.graph = new double[numPeople][numPeople];
        this.personToIndex = new HashMap<>();
        
        for (int i = 0; i < people.size(); i++) {
            personToIndex.put(people.get(i), i);
        }
    }
    
    /**
     * Add an expense to the settlement graph
     * @param paidBy Person who paid
     * @param amount Total amount paid
     * @param splitBetween List of people to split between
     */
    public void addExpense(String paidBy, double amount, List<String> splitBetween) {
        if (!personToIndex.containsKey(paidBy)) {
            throw new IllegalArgumentException("Person " + paidBy + " not found");
        }
        
        int paidByIndex = personToIndex.get(paidBy);
        double perPersonAmount = amount / splitBetween.size();
        
        for (String person : splitBetween) {
            if (!personToIndex.containsKey(person)) {
                throw new IllegalArgumentException("Person " + person + " not found");
            }
            
            int personIndex = personToIndex.get(person);
            if (personIndex != paidByIndex) {
                // Person owes money to the one who paid
                graph[personIndex][paidByIndex] += perPersonAmount;
            }
        }
    }
    
    /**
     * Calculate the net amount each person owes or is owed
     * @return Map of person to net amount (positive = owes money, negative = is owed money)
     */
    public Map<String, Double> calculateNetAmounts() {
        Map<String, Double> netAmounts = new HashMap<>();
        
        for (int i = 0; i < numPeople; i++) {
            double netAmount = 0.0;
            
            // Calculate what this person owes to others
            for (int j = 0; j < numPeople; j++) {
                netAmount += graph[i][j];
            }
            
            // Calculate what others owe to this person
            for (int j = 0; j < numPeople; j++) {
                netAmount -= graph[j][i];
            }
            
            netAmounts.put(people.get(i), netAmount);
        }
        
        return netAmounts;
    }
    
    /**
     * Find optimal settlement using Min-Cash Flow algorithm
     * @return List of transactions to minimize the number of payments
     */
    public List<Transaction> findOptimalSettlement() {
        Map<String, Double> netAmounts = calculateNetAmounts();
        List<Transaction> transactions = new ArrayList<>();
        
        // Separate creditors (positive net amount) and debtors (negative net amount)
        List<PersonAmount> creditors = new ArrayList<>();
        List<PersonAmount> debtors = new ArrayList<>();
        
        for (Map.Entry<String, Double> entry : netAmounts.entrySet()) {
            if (entry.getValue() > 0.01) { // Creditor (is owed money)
                creditors.add(new PersonAmount(entry.getKey(), entry.getValue()));
            } else if (entry.getValue() < -0.01) { // Debtor (owes money)
                debtors.add(new PersonAmount(entry.getKey(), -entry.getValue()));
            }
        }
        
        // Sort by amount (largest first)
        creditors.sort((a, b) -> Double.compare(b.amount, a.amount));
        debtors.sort((a, b) -> Double.compare(b.amount, a.amount));
        
        // Greedy algorithm to minimize transactions
        int creditorIndex = 0;
        int debtorIndex = 0;
        
        while (creditorIndex < creditors.size() && debtorIndex < debtors.size()) {
            PersonAmount creditor = creditors.get(creditorIndex);
            PersonAmount debtor = debtors.get(debtorIndex);
            
            double amount = Math.min(creditor.amount, debtor.amount);
            
            if (amount > 0.01) { // Only add transaction if amount is significant
                transactions.add(new Transaction(debtor.person, creditor.person, amount));
                
                creditor.amount -= amount;
                debtor.amount -= amount;
                
                if (creditor.amount < 0.01) {
                    creditorIndex++;
                }
                if (debtor.amount < 0.01) {
                    debtorIndex++;
                }
            } else {
                break;
            }
        }
        
        return transactions;
    }
    
    /**
     * Get the total amount to be settled
     */
    public double getTotalSettlementAmount() {
        Map<String, Double> netAmounts = calculateNetAmounts();
        double total = 0.0;
        
        for (double amount : netAmounts.values()) {
            if (amount > 0) {
                total += amount;
            }
        }
        
        return total;
    }
    
    /**
     * Get the minimum number of transactions needed
     */
    public int getMinimumTransactions() {
        Map<String, Double> netAmounts = calculateNetAmounts();
        int creditors = 0;
        int debtors = 0;
        
        for (double amount : netAmounts.values()) {
            if (amount > 0.01) {
                creditors++;
            } else if (amount < -0.01) {
                debtors++;
            }
        }
        
        return Math.max(creditors, debtors);
    }
    
    /**
     * Check if the settlement is balanced (total owed = total to be paid)
     */
    public boolean isBalanced() {
        Map<String, Double> netAmounts = calculateNetAmounts();
        double total = 0.0;
        
        for (double amount : netAmounts.values()) {
            total += amount;
        }
        
        return Math.abs(total) < 0.01; // Allow for small floating point errors
    }
    
    /**
     * Get a summary of the settlement
     */
    public SettlementSummary getSettlementSummary() {
        Map<String, Double> netAmounts = calculateNetAmounts();
        List<Transaction> transactions = findOptimalSettlement();
        
        return new SettlementSummary(
            netAmounts,
            transactions,
            getTotalSettlementAmount(),
            getMinimumTransactions(),
            isBalanced()
        );
    }
    
    /**
     * Clear all expenses from the graph
     */
    public void clear() {
        for (int i = 0; i < numPeople; i++) {
            Arrays.fill(graph[i], 0.0);
        }
    }
    
    // Helper classes
    public static class Transaction {
        public final String from;
        public final String to;
        public final double amount;
        
        public Transaction(String from, String to, double amount) {
            this.from = from;
            this.to = to;
            this.amount = amount;
        }
        
        @Override
        public String toString() {
            return String.format("%s pays %.2f to %s", from, amount, to);
        }
    }
    
    public static class PersonAmount {
        public String person;
        public double amount;
        
        public PersonAmount(String person, double amount) {
            this.person = person;
            this.amount = amount;
        }
    }
    
    public static class SettlementSummary {
        public final Map<String, Double> netAmounts;
        public final List<Transaction> transactions;
        public final double totalAmount;
        public final int minimumTransactions;
        public final boolean isBalanced;
        
        public SettlementSummary(Map<String, Double> netAmounts, List<Transaction> transactions,
                               double totalAmount, int minimumTransactions, boolean isBalanced) {
            this.netAmounts = netAmounts;
            this.transactions = transactions;
            this.totalAmount = totalAmount;
            this.minimumTransactions = minimumTransactions;
            this.isBalanced = isBalanced;
        }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Settlement Summary:\n");
            sb.append("Total Amount: ").append(String.format("%.2f", totalAmount)).append("\n");
            sb.append("Minimum Transactions: ").append(minimumTransactions).append("\n");
            sb.append("Is Balanced: ").append(isBalanced).append("\n\n");
            
            sb.append("Net Amounts:\n");
            for (Map.Entry<String, Double> entry : netAmounts.entrySet()) {
                sb.append(entry.getKey()).append(": ").append(String.format("%.2f", entry.getValue())).append("\n");
            }
            
            sb.append("\nTransactions:\n");
            for (Transaction transaction : transactions) {
                sb.append(transaction.toString()).append("\n");
            }
            
            return sb.toString();
        }
    }
}
