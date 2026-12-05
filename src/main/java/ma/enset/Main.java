package ma.enset;

import ma.enset.model.AccountStatus;
import ma.enset.model.AccountType;
import ma.enset.model.BankAccount;
import ma.enset.repository.AccountRepositoryImpl;
import ma.enset.util.JsonSerializer;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        JsonSerializer<BankAccount> bankAccountJsonSerializer = new JsonSerializer<>();
        AccountRepositoryImpl accountRepository = AccountRepositoryImpl.getInstance();
        accountRepository.populateData();

        System.out.println("===== 1. findAll() en format JSON =====");
        List<BankAccount> bankAccounts = accountRepository.findAll();
        bankAccounts.stream()
                .map(bankAccountJsonSerializer::toJson)
                .forEach(System.out::println);

        System.out.println("\n===== 2. findById(1L) =====");
        BankAccount account = accountRepository.findById(1L).orElse(null);
        if (account != null) {
            System.out.println(bankAccountJsonSerializer.toJson(account));
        }

        System.out.println("\n===== 3. findById(100L) : compte inexistant =====");
        System.out.println(accountRepository.findById(100L).orElse(null));

        System.out.println("\n===== 4. searchAccounts : comptes courants ET activés =====");
        List<BankAccount> resultat = accountRepository.searchAccounts(
                acc -> acc.getType().equals(AccountType.CURRENT_ACCOUNT)
                        && acc.getStatus().equals(AccountStatus.ACTIVATED));
        resultat.forEach(System.out::println);
    }
}