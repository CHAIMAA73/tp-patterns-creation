package ma.enset;

import ma.enset.model.AccountStatus;
import ma.enset.model.AccountType;
import ma.enset.model.BankAccount;
import ma.enset.model.Customer;

public class MainPrototype {
    public static void main(String[] args) throws CloneNotSupportedException {
        BankAccount account1 = new BankAccount();
        account1.setAccountId(1L);
        account1.setBalance(8000);
        account1.setCurrency("MAD");
        account1.setType(AccountType.SAVING_ACCOUNT);
        account1.setStatus(AccountStatus.ACTIVATED);
        account1.setCustomer(new Customer(1L, "Hassan"));

        // 1. Copie "classique" : new + getters/setters (plus lent)
        BankAccount account2 = new BankAccount();
        account2.setAccountId(account1.getAccountId());
        account2.setBalance(account1.getBalance());
        account2.setCurrency(account1.getCurrency());
        account2.setType(account1.getType());
        account2.setStatus(account1.getStatus());
        account2.setCustomer(account1.getCustomer());

        // 2. Pattern Prototype : clone() copie directement l'objet en mémoire
        BankAccount account3 = account1.clone();

        // 3. Simple affectation : ce n'est PAS une copie, c'est la même référence
        BankAccount account4 = account1;

        System.out.println("===== Avant modification =====");
        System.out.println("account1 : " + account1);
        System.out.println("account2 : " + account2);
        System.out.println("account3 : " + account3);
        System.out.println("account4 : " + account4);
        System.out.println("account1 == account3 : " + (account1 == account3) + " (objets différents)");
        System.out.println("account1 == account4 : " + (account1 == account4) + " (même objet)");

        System.out.println("\n===== Modification du solde de account1 =====");
        account1.setBalance(88888);
        System.out.println("account1 : " + account1.getBalance());
        System.out.println("account3 : " + account3.getBalance() + " (le clone n'a pas changé)");
        System.out.println("account4 : " + account4.getBalance() + " (même objet que account1)");

        System.out.println("\n===== Modification du nom du client de account1 =====");
        account1.getCustomer().setName("Mohamed");
        System.out.println("account1 : " + account1.getCustomer());
        System.out.println("account3 : " + account3.getCustomer());
        System.out.println("account1.customer == account3.customer : "
                + (account1.getCustomer() == account3.getCustomer()));
    }
}