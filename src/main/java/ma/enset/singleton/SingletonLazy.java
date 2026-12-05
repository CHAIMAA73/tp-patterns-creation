package ma.enset.singleton;

public class SingletonLazy {
    private static SingletonLazy instance;

    private SingletonLazy() {
        System.out.println("[Lazy] Création d'une instance par " + Thread.currentThread().getName());
        try {
            Thread.sleep(50); // simule une initialisation longue
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // NON thread-safe : plusieurs threads peuvent créer chacun une instance
    public static SingletonLazy getInstance() {
        if (instance == null) {
            instance = new SingletonLazy();
        }
        return instance;
    }
}