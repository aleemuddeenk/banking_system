import java.util.Locale;

public class FixedDeposit extends Account {
    public static final double RATE = 7.0;         // % per annum, simple interest
    public static final double PENALTY = 1.0;      // % of principal on premature closure

    private final int tenureMonths;
    private int monthsElapsed = 0;
    private boolean closed = false;

    public FixedDeposit(int id, String holder, double principal, int tenureMonths) {
        super(id, holder, principal);
        if (tenureMonths < 1 || tenureMonths > 120)
            throw new IllegalArgumentException("Tenure must be between 1 and 120 months");
        this.tenureMonths = tenureMonths;
    }

    public void advance(int months) {
        if (closed) throw new IllegalStateException("FD is already closed");
        if (months < 1) throw new IllegalArgumentException("Months must be at least 1");
        monthsElapsed += months;
    }

    public boolean isMatured() { return monthsElapsed >= tenureMonths; }

    @Override
    public void deposit(double amount) {
        throw new UnsupportedOperationException("FD rule: money cannot be added to a Fixed Deposit");
    }

    @Override
    public double calculateInterest() {            // interest for the whole tenure
        return closed ? 0 : balance * RATE * tenureMonths / 1200;
    }

    @Override
    public void creditInterest() {
        throw new UnsupportedOperationException("FD rule: interest is paid only at maturity");
    }

    @Override
    public double withdraw(double amount) throws InsufficientFundsException {
        if (closed) throw new InsufficientFundsException("FD is already closed");
        double payout;
        if (isMatured()) {
            payout = balance + calculateInterest();
        } else {
            payout = balance - balance * PENALTY / 100;   // penalty, no interest
        }
        balance = 0;
        closed = true;
        return payout;
    }

    @Override public String getType() { return "Fixed Deposit"; }
    @Override public String interestRule() { return "7% per annum simple interest for the full tenure, paid at maturity"; }
    @Override public String withdrawalRule() { return "Full closure only. After maturity: principal + interest. Before: principal - 1% penalty"; }
    @Override public String status() {
        if (closed) return "Closed";
        if (isMatured()) return "Matured - ready to close";
        return String.format(Locale.US, "Month %d of %d", monthsElapsed, tenureMonths);
    }
}
