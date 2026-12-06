package atm.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * One line of a customer's history: when, what, how much, and the balance afterwards.
 * Immutable (all fields are final), so a saved record can never change by accident.
 */
public class Transaction {

    public static final String OPENING = "Opening";
    public static final String DEPOSIT = "Deposit";
    public static final String WITHDRAWAL = "Withdrawal";

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final LocalDateTime time;
    private final String type;
    private final double amount;
    private final double balanceAfter;

    /** Creates a transaction that happened just now. */
    public Transaction(String type, double amount, double balanceAfter) {
        this(LocalDateTime.now(), type, amount, balanceAfter);
    }

    /** Used when loading a saved transaction. */
    public Transaction(LocalDateTime time, String type, double amount, double balanceAfter) {
        this.time = time;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public String getDisplayTime() {
        return time.format(DISPLAY);
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    /** One line of text for the file: time|type|amount|balance */
    public String toRecord() {
        return time + "|" + type + "|" + amount + "|" + balanceAfter;
    }

    public static Transaction fromRecord(String record) {
        String[] p = record.split("\\|");
        if (p.length != 4) {
            throw new IllegalArgumentException("Bad transaction record: " + record);
        }
        return new Transaction(LocalDateTime.parse(p[0]), p[1],
                Double.parseDouble(p[2]), Double.parseDouble(p[3]));
    }

    /** Fixed-width line used by the mini statement. */
    public String toStatementLine() {
        return String.format("%-17s %-10s %10.2f %12.2f", getDisplayTime(), type, amount, balanceAfter);
    }
}
