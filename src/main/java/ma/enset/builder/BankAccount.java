package ma.enset.builder;

public class BankAccount {
    private final String accountId;
    private final String owner;
    private final double balance;
    private final String currency;
    private final AccountType type;
    private final AccountStatus status;

    // Constructeur privé : on ne peut créer un compte que via le Builder
    private BankAccount(Builder builder) {
        this.accountId = builder.accountId;
        this.owner = builder.owner;
        this.balance = builder.balance;
        this.currency = builder.currency;
        this.type = builder.type;
        this.status = builder.status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getAccountId() {
        return accountId;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }

    public AccountType getType() {
        return type;
    }

    public AccountStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "BankAccount{id='" + accountId + "', owner='" + owner + "', balance=" + balance
                + ", currency='" + currency + "', type=" + type + ", status=" + status + "}";
    }

    // Builder statique interne
    public static class Builder {
        private String accountId;
        private String owner;
        private double balance = 0;                       // valeur par défaut
        private String currency = "MAD";                  // valeur par défaut
        private AccountType type = AccountType.CURRENT_ACCOUNT;
        private AccountStatus status = AccountStatus.CREATED;

        public Builder accountId(String accountId) {
            this.accountId = accountId;
            return this;
        }

        public Builder owner(String owner) {
            this.owner = owner;
            return this;
        }

        public Builder balance(double balance) {
            this.balance = balance;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder type(AccountType type) {
            this.type = type;
            return this;
        }

        public Builder status(AccountStatus status) {
            this.status = status;
            return this;
        }

        public BankAccount build() {
            if (accountId == null || accountId.isBlank()) {
                throw new IllegalStateException("L'identifiant du compte est obligatoire");
            }
            if (owner == null || owner.isBlank()) {
                throw new IllegalStateException("Le propriétaire du compte est obligatoire");
            }
            if (balance < 0) {
                throw new IllegalStateException("Le solde initial ne peut pas être négatif");
            }
            return new BankAccount(this);
        }
    }
}