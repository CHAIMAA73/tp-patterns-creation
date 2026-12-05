package ma.enset;

import ma.enset.model.AccountStatus;
import ma.enset.model.AccountType;
import ma.enset.model.BankAccount;
import ma.enset.model.BankDirector;
import ma.enset.repository.AccountRepositoryImpl;

import java.util.List;

public class MainBuilder {
    public static void main(String[] args) {
        System.out.println("===== 3 façons de créer un compte =====");

        // 1. Constructeur sans paramètres + setters
        BankAccount account1 = new BankAccount();
        account1.setAccountId(1L);
        account1.setBalance(5000);
        account1.setCurrency("MAD");
        account1.setType(AccountType.CURRENT_ACCOUNT);
        account1.setStatus(AccountStatus.CREATED);
        System.out.println("Setters      : " + account1);

        // 2. Constructeur avec paramètres (il faut connaître l'ordre des paramètres)
        BankAccount account2 = new BankAccount(2L, 7000, "USD", AccountType.SAVING_ACCOUNT, AccountStatus.ACTIVATED);
        System.out.println("Constructeur : " + account2);

        // 3. Pattern Builder (via le Director)
        BankAccount account3 = BankDirector.accountBuilder()
                .accountId(3L)
                .balance(9000)
                .currency("MAD")
                .type(AccountType.SAVING_ACCOUNT)
                .status(AccountStatus.ACTIVATED)
                .build();
        System.out.println("Builder      : " + account3);

        System.out.println("\n===== populateData() : 10 comptes créés avec le Builder =====");
        AccountRepositoryImpl accountRepository = AccountRepositoryImpl.getInstance();
        accountRepository.populateData();
        List<BankAccount> bankAccounts = accountRepository.findAll();
        bankAccounts.forEach(System.out::println);
    }
}