package org.example.expenses;

public class Transaction {
    private String name;
    private String category;
    private double amount;
    private String date;

    public Transaction(String name, String category, double amount, String date) {
        this.name = name;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
}