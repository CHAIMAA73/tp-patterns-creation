package ma.enset.singleton;

public class SingletonEager {
    // L'instance est créée dès le chargement de la classe
    private static final SingletonEager INSTANCE = new SingletonEager();
    private int compteur = 0;

    private SingletonEager() {
        System.out.println("[Eager] Création de l'instance unique");
    }

    public static SingletonEager getInstance() {
        return INSTANCE;
    }

    public int incrementer() {
        return ++compteur;
    }
}
