import java.util.Locale;

public class SavingsAccount extends Account {
    public static final double RATE = 4.0;          // % per annum
    public static final double MIN_BALANCE = 500.0;

    public SavingsAccount(int id, String holder, double openingBalance) {
        super(id, holder, openingBalance);
        if (openingBalance < MIN_BALANCE)
            throw new IllegalArgumentException("Savings account needs an opening balance of at least Rs." + (int) MIN_BALANCE);
    }

    @Override
    public double withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (balance - amount < MIN_BALANCE)
            throw new InsufficientFundsException(String.format(Locale.US,
                "Savings rule: balance cannot fall below Rs.%.0f (balance after this: %.2f)", MIN_BALANCE, balance - amount));
        balance -= amount;
        return amount;
    }

    @Override
    public double calculateInterest() {          // one month's interest
        return balance * RATE / 1200;
    }

    @Override public String getType() { return "Savings"; }
    @Override public String interestRule() { return "4% per annum, credited monthly (balance x 4 / 1200)"; }
    @Override public String withdrawalRule() { return "Balance must stay at or above Rs.500"; }
    @Override public String status() { return "Active"; }
}
