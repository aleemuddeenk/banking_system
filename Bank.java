import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Bank {
    private final List<Account> accounts = new ArrayList<>();
    private final LinkedList<String> log = new LinkedList<>();
    private int nextId = 1;

    public Account create(String type, String holder, double amount, int tenure) {
        Account a;
        switch (type) {
            case "savings": a = new SavingsAccount(nextId, holder, amount); break;
            case "current": a = new CurrentAccount(nextId, holder, amount); break;
            case "fd":      a = new FixedDeposit(nextId, holder, amount, tenure); break;
            default: throw new IllegalArgumentException("Unknown account type");
        }
        nextId++;
        accounts.add(a);
        return a;
    }

    public Account find(int id) {
        for (Account a : accounts) if (a.getId() == id) return a;
        throw new IllegalArgumentException("Account #" + id + " not found");
    }

    public void seed() {
        create("savings", "Arun", 5000, 0);
        create("current", "Priya", 20000, 0);
        create("fd", "Karthik", 50000, 12);
        create("savings", "Divya", 12000, 0);
    }

    public synchronized void log(String msg) {
        log.addFirst(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "  " + msg);
        if (log.size() > 20) log.removeLast();
    }

    public String accountsJson() {
        StringJoiner sj = new StringJoiner(",", "[", "]");
        for (Account a : accounts) sj.add(a.toJson());
        return sj.toString();
    }

    public synchronized String logJson() {
        StringJoiner sj = new StringJoiner(",", "[", "]");
        for (String s : log) sj.add("\"" + Json.esc(s) + "\"");
        return sj.toString();
    }

    public String rulesJson() {
        Account[] samples = {
            new SavingsAccount(0, "-", SavingsAccount.MIN_BALANCE),
            new CurrentAccount(0, "-", 1),
            new FixedDeposit(0, "-", 1, 1)
        };
        StringJoiner sj = new StringJoiner(",", "[", "]");
        for (Account a : samples)
            sj.add("{\"type\":\"" + a.getType() + "\",\"interest\":\"" + Json.esc(a.interestRule())
                 + "\",\"withdrawal\":\"" + Json.esc(a.withdrawalRule()) + "\"}");
        return sj.toString();
    }
}
