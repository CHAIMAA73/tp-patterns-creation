package ma.enset.repository;

import ma.enset.model.AccountStatus;
import ma.enset.model.AccountType;
import ma.enset.model.BankAccount;
import ma.enset.model.BankDirector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class AccountRepositoryImpl implements AccountRepository {
    // Pattern Singleton : l'instance unique de la classe
    private static final AccountRepositoryImpl accountRepository;

    // Bloc statique : exécuté une seule fois, au chargement de la classe en mémoire
    static {
        System.out.println("Singleton instantiation");
        accountRepository = new AccountRepositoryImpl();
    }

    private Map<Long, BankAccount> bankAccountMap = new HashMap<>();
    private long accountsCount = 0;

    // Constructeur privé : interdit l'instanciation avec new depuis l'extérieur
    private AccountRepositoryImpl() {
    }

    // Méthode statique qui retourne l'instance unique
    public static AccountRepositoryImpl getInstance() {
        return accountRepository;
    }

    @Override
    public BankAccount save(BankAccount account) {
        Long accountId;
        // Zone critique 1 : incrémentation du compteur partagé
        synchronized (this) {
            accountId = ++accountsCount;
        }
        // Pas besoin de synchroniser : chaque thread modifie son propre objet compte
        account.setAccountId(accountId);
        // Zone critique 2 : ajout dans la Map partagée
        synchronized (this) {
            bankAccountMap.put(accountId, account);
        }
        return account;
    }

    @Override
    public List<BankAccount> findAll() {
        return new ArrayList<>(bankAccountMap.values());
    }

    @Override
    public Optional<BankAccount> findById(Long id) {
        BankAccount account = bankAccountMap.get(id);
        if (account == null) {
            return Optional.empty();
        } else {
            return Optional.of(account);
        }
    }

    @Override
    public List<BankAccount> searchAccounts(Predicate<BankAccount> predicate) {
        return bankAccountMap.values().stream().filter(predicate).toList();
    }

    @Override
    public BankAccount update(BankAccount account) {
        bankAccountMap.put(account.getAccountId(), account);
        return account;
    }

    @Override
    public void deleteById(Long id) {
        bankAccountMap.remove(id);
    }

    public long getAccountsCount() {
        return accountsCount;
    }

    public int size() {
        return bankAccountMap.size();
    }

    public void populateData() {
        for (int i = 0; i < 10; i++) {
            BankAccount bankAccount = BankDirector.accountBuilder()
                    .balance(10000 + Math.random() * 90000)
                    .type(Math.random() > 0.5 ? AccountType.SAVING_ACCOUNT : AccountType.CURRENT_ACCOUNT)
                    .status(Math.random() > 0.5 ? AccountStatus.CREATED : AccountStatus.ACTIVATED)
                    .currency(Math.random() > 0.5 ? "MAD" : "USD")
                    .build();
            save(bankAccount);
        }
    }
}