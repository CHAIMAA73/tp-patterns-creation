package ma.enset;

import ma.enset.repository.AccountRepositoryImpl;

public class MainSingleton {
    public static void main(String[] args) {
        System.out.println("===== Test du pattern Singleton =====");
        // AccountRepositoryImpl repo = new AccountRepositoryImpl(); // ERREUR : constructeur privé

        AccountRepositoryImpl repository1 = AccountRepositoryImpl.getInstance();
        AccountRepositoryImpl repository2 = AccountRepositoryImpl.getInstance();
        AccountRepositoryImpl repository3 = AccountRepositoryImpl.getInstance();

        System.out.println("repository1 : " + repository1);
        System.out.println("repository2 : " + repository2);
        System.out.println("repository3 : " + repository3);
        System.out.println("repository1 == repository2 : " + (repository1 == repository2));
        System.out.println("repository2 == repository3 : " + (repository2 == repository3));

        repository1.populateData();
        System.out.println("Comptes ajoutés via repository1, lus via repository3 : "
                + repository3.findAll().size() + " comptes");
    }
}