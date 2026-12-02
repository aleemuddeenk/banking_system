import java.util.Locale;

public class CurrentAccount extends Account {
    public static final double OVERDRAFT_LIMIT = 10000.0;

    public CurrentAccount(int id, String holder, double openingBalance) {
        super(id, holder, openingBalance);
    }

    @Override
    public double withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (balance - amount < -OVERDRAFT_LIMIT)
            throw new InsufficientFundsException(String.format(Locale.US,
                "Current rule: overdraft limit of Rs.%.0f exceeded (balance after this: %.2f)", OVERDRAFT_LIMIT, balance - amount));
        balance -= amount;
        return amount;
    }

    @Override
    public double calculateInterest() {
        return 0;                                 // current accounts earn no interest
    }

    @Override public String getType() { return "Current"; }
    @Override public String interestRule() { return "No interest is paid"; }
    @Override public String withdrawalRule() { return "Overdraft allowed up to Rs.10,000 below zero"; }
    @Override public String status() {
        return balance < 0 ? String.format(Locale.US, "Overdraft Rs.%.2f used", -balance) : "In credit";
    }
}
