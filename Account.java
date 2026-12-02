import java.util.Locale;

public abstract class Account {
    protected final int id;
    protected final String holder;
    protected double balance;

    protected Account(int id, String holder, double openingBalance) {
        if (holder == null || holder.trim().isEmpty())
            throw new IllegalArgumentException("Account holder name is required");
        if (openingBalance <= 0)
            throw new IllegalArgumentException("Opening balance must be positive");
        this.id = id;
        this.holder = holder.trim();
        this.balance = openingBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        balance += amount;
    }

    // Overridden by every account type: returns the cash handed to the customer
    public abstract double withdraw(double amount) throws InsufficientFundsException;

    // Overridden by every account type
    public abstract double calculateInterest();

    public void creditInterest() {
        balance += calculateInterest();
    }

    public abstract String getType();
    public abstract String interestRule();
    public abstract String withdrawalRule();
    public abstract String status();

    public int getId() { return id; }
    public double getBalance() { return balance; }

    public String toJson() {
        return String.format(Locale.US,
            "{\"id\":%d,\"type\":\"%s\",\"holder\":\"%s\",\"balance\":%.2f,\"interest\":%.2f,\"status\":\"%s\"}",
            id, getType(), Json.esc(holder), balance, calculateInterest(), Json.esc(status()));
    }
}
