package ma.enset.builder;

public class MainBuilder {
    public static void main(String[] args) {
        System.out.println("===== 1. Compte complet =====");
        BankAccount compte1 = BankAccount.builder()
                .accountId("CC-001")
                .owner("Chaimaa")
                .balance(15000)
                .currency("EUR")
                .type(AccountType.SAVING_ACCOUNT)
                .status(AccountStatus.ACTIVATED)
                .build();
        System.out.println(compte1);

        System.out.println("\n===== 2. Compte minimal (valeurs par défaut) =====");
        BankAccount compte2 = BankAccount.builder()
                .accountId("CC-002")
                .owner("Ahmed")
                .build();
        System.out.println(compte2);

        System.out.println("\n===== 3. Compte invalide (sans propriétaire) =====");
        try {
            BankAccount.builder()
                    .accountId("CC-003")
                    .balance(500)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        System.out.println("\n===== 4. Compte invalide (solde négatif) =====");
        try {
            BankAccount.builder()
                    .accountId("CC-004")
                    .owner("Sara")
                    .balance(-100)
                    .build();
        } catch (IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}