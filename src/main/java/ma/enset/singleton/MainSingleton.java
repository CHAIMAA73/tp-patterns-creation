package ma.enset.singleton;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class MainSingleton {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== 1. Singleton Eager =====");
        SingletonEager e1 = SingletonEager.getInstance();
        SingletonEager e2 = SingletonEager.getInstance();
        System.out.println("e1 == e2 : " + (e1 == e2));
        System.out.println("e1.incrementer() = " + e1.incrementer());
        System.out.println("e2.incrementer() = " + e2.incrementer() + " (même compteur partagé)");

        System.out.println("\n===== 2. Singleton Lazy (non thread-safe) avec 5 threads =====");
        Set<Integer> instancesLazy = testerAvecThreads(() -> SingletonLazy.getInstance().hashCode());
        System.out.println("Nombre d'instances différentes créées : " + instancesLazy.size());

        System.out.println("\n===== 3. Singleton Thread-safe avec 5 threads =====");
        Set<Integer> instancesSafe = testerAvecThreads(() -> SingletonThreadSafe.getInstance().hashCode());
        System.out.println("Nombre d'instances différentes créées : " + instancesSafe.size());
    }

    private static Set<Integer> testerAvecThreads(Supplier<Integer> getInstance)
            throws InterruptedException {
        Set<Integer> hashCodes = Collections.synchronizedSet(new HashSet<>());
        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> hashCodes.add(getInstance.get()), "Thread-" + (i + 1));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        return hashCodes;
    }
}