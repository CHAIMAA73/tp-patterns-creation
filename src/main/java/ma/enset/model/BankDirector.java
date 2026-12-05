package ma.enset.model;

// Le Director : c'est lui qui fournit les builders
public class BankDirector {
    public static BankAccount.AccountBuilder accountBuilder() {
        return new BankAccount.AccountBuilder();
    }
}