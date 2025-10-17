public class BankAccount {
    // Constants
    private static final double CURRENT_ACCT_MIN_BALANCE = 100.0;
    private static final double SAVINGS_ACCT_MIN_BALANCE = 50.0;
    private static final double SAVINGS_ACCT_INTEREST_RATE = 0.05; // 5% per year
    private static final double CURRENT_ACCT_MAINTENANCE_FEE = 10.0;
    private static final int SAVINGS_WITHDRAWAL_LIMIT = 2;

    // Member variables
    private AccountType acctType;
    private String acctID;
    private double balance;
    private int numWithdrawals;
    private boolean inTheRed;
    private double minBalance;
    private double interestRate;
    private double maintenanceFee;
    private int withdrawalLimit;

    // Constructor 1
    public BankAccount(AccountType type, String id) {
        this.acctType = type;
        this.acctID = id;
        this.balance = 0.0;
        this.numWithdrawals = 0;

        if (type == AccountType.CURRENT) {
            this.minBalance = CURRENT_ACCT_MIN_BALANCE;
            this.interestRate = 0.0;
            this.maintenanceFee = CURRENT_ACCT_MAINTENANCE_FEE;
            this.withdrawalLimit = -1; // no limit
        } else {
            this.minBalance = SAVINGS_ACCT_MIN_BALANCE;
            this.interestRate = SAVINGS_ACCT_INTEREST_RATE;
            this.maintenanceFee = 0.0;
            this.withdrawalLimit = SAVINGS_WITHDRAWAL_LIMIT;
        }

        this.inTheRed = this.balance < this.minBalance;
    }

    // Constructor 2 (with opening balance)
    public BankAccount(AccountType type, String id, double openingBalance) {
        this(type, id); // reuse the first constructor
        this.balance = openingBalance;
        this.inTheRed = this.balance < this.minBalance;
    }

    // Getters
    public double getBalance() {
        return balance;
    }

    public AccountType getAccountType() {
        return acctType;
    }

    public String getAccountID() {
        return acctID;
    }

    public double getMinBalance() {
        return minBalance;
    }

    // Deposit
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        balance += amount;
        if (balance >= minBalance) {
            inTheRed = false;
        }
    }

    // Withdraw
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return false;
        }

        if (withdrawalLimit != -1 && numWithdrawals >= withdrawalLimit) {
            System.out.println("Sorry, could not perform withdrawal: Withdrawal limit exceeded.");
            return false;
        }

        if (inTheRed) {
            System.out.println("Sorry, could not perform withdrawal: Account is in the red.");
            return false;
        }

        if (balance - amount < minBalance) {
            System.out.println("Sorry, could not perform withdrawal: Insufficient balance.");
            return false;
        }

        balance -= amount;
        numWithdrawals++;
        inTheRed = balance < minBalance;
        return true;
    }

    // Monthly maintenance
    public void performMonthlyMaintenance() {
        double earnedInterest = (interestRate / 12) * balance;
        balance += earnedInterest;
        balance -= maintenanceFee;
        inTheRed = balance < minBalance;
        numWithdrawals = 0;

        System.out.printf("Earned interest: %.2f%n", earnedInterest);
        System.out.printf("Maintenance fee: %.2f%n", maintenanceFee);
        System.out.printf("Updated balance: %.2f%n", balance);

        if (inTheRed) {
            System.out.println("WARNING: This account is in the red!");
        }
    }

    // Transfer
    public boolean transfer(boolean transferTo, BankAccount otherAccount, double amount) {
        if (transferTo) {
            if (this.withdraw(amount)) {
                otherAccount.deposit(amount);
                return true;
            } else {
                return false;
            }
        } else {
            if (otherAccount.withdraw(amount)) {
                this.deposit(amount);
                return true;
            } else {
                return false;
            }
        }
    }
}

