package ma.enset;

import ma.enset.repository.AccountRepositoryImpl;

import java.io.IOException;

public class MainThreads {
    public static void main(String[] args) throws IOException {
        AccountRepositoryImpl accountRepository = AccountRepositoryImpl.getInstance();

        // 10 threads utilisent le MÊME singleton en parallèle
        for (int i = 0; i < 10; i++) {
            new Thread(() -> {
                for (int j = 0; j < 100; j++) {
                    accountRepository.populateData(); // 10 comptes à chaque appel
                }
                System.out.println(Thread.currentThread().getName()
                        + " terminé | accountsCount = " + accountRepository.getAccountsCount()
                        + " | size = " + accountRepository.size());
            }).start();
        }

        System.out.println("Tapez Entrée quand tous les threads ont terminé...");
        System.in.read();

        System.out.println("===== Résultat final =====");
        System.out.println("Nombre de comptes attendu : 10 threads x 100 x 10 = 10000");
        System.out.println("accountsCount obtenu      : " + accountRepository.getAccountsCount());
        System.out.println("Nombre de comptes (size)  : " + accountRepository.size());
    }
}