package ma.enset.singleton;

public class SingletonThreadSafe {
    // volatile : garantit que tous les threads voient l'instance complètement construite
    private static volatile SingletonThreadSafe instance;

    private SingletonThreadSafe() {
        System.out.println("[ThreadSafe] Création de l'instance unique par " + Thread.currentThread().getName());
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Double vérification (double-checked locking)
    public static SingletonThreadSafe getInstance() {
        if (instance == null) {
            synchronized (SingletonThreadSafe.class) {
                if (instance == null) {
                    instance = new SingletonThreadSafe();
                }
            }
        }
        return instance;
    }
}