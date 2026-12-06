package tr.edu.sakarya.bil002.dto;

public class AccountSummary {

    private final String accountNumber;
    private final double totalDeposited;
    private final double totalWithdrawn;
    private final long transactionCount;

    public AccountSummary(String accountNumber, double totalDeposited, double totalWithdrawn,
                          long transactionCount) {
        this.accountNumber = accountNumber;
        this.totalDeposited = totalDeposited;
        this.totalWithdrawn = totalWithdrawn;
        this.transactionCount = transactionCount;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getTotalDeposited() {
        return totalDeposited;
    }

    public double getTotalWithdrawn() {
        return totalWithdrawn;
    }

    public long getTransactionCount() {
        return transactionCount;
    }
}
