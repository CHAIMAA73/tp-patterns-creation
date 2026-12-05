# Activité Pratique N°6 – Patterns de création : Singleton, Builder, Prototype

**Réalisé par :** Chaimaa Zandar – GLSID3, ENSET Mohammedia
**Encadrant :** Pr. Mohamed YOUSSFI

---

## 1. Objectif

Mettre en œuvre trois design patterns de la catégorie **création** (patterns qui définissent les bonnes pratiques pour instancier les objets) à travers une application de gestion de comptes bancaires :
- **Builder** : construire des objets complexes de manière lisible ;
- **Singleton** : garantir une instance unique d'une classe, y compris dans un environnement multithread ;
- **Prototype** : créer des copies d'objets par clonage (copie superficielle et copie profonde).

## 2. Structure du projet

```
tp-patterns-creation
├── pom.xml                                   (dépendance Jackson)
├── captures
└── src/main/java/ma/enset
    ├── model
    │   ├── AccountType.java                  (enum)
    │   ├── AccountStatus.java                (enum)
    │   ├── BankAccount.java                  (+ AccountBuilder interne, Cloneable)
    │   ├── BankDirector.java                 (Director du Builder)
    │   └── Customer.java                     (Cloneable)
    ├── repository
    │   ├── AccountRepository.java            (interface)
    │   └── AccountRepositoryImpl.java        (Singleton)
    ├── util
    │   └── JsonSerializer.java               (sérialisation JSON avec Jackson)
    ├── MainBuilder.java                      (test du Builder)
    ├── Main.java                             (test du repository)
    ├── MainSingleton.java                    (test du Singleton)
    ├── MainThreads.java                      (test multithread)
    └── MainPrototype.java                    (test du Prototype)
```

## 3. Diagramme de classes

```mermaid
classDiagram
    class AccountType {
        <<enumeration>>
        CURRENT_ACCOUNT
        SAVING_ACCOUNT
    }
    class AccountStatus {
        <<enumeration>>
        CREATED
        ACTIVATED
        SUSPENDED
        BLOCKED
    }
    class BankAccount {
        -Long accountId
        -double balance
        -String currency
        -AccountType type
        -AccountStatus status
        -Customer customer
        +clone() BankAccount
    }
    class AccountBuilder {
        -BankAccount bankAccount
        +accountId(Long) AccountBuilder
        +balance(double) AccountBuilder
        +currency(String) AccountBuilder
        +type(AccountType) AccountBuilder
        +status(AccountStatus) AccountBuilder
        +build() BankAccount
    }
    class BankDirector {
        +accountBuilder()$ AccountBuilder
    }
    class Customer {
        -Long id
        -String name
        +clone() Customer
    }
    class AccountRepository {
        <<interface>>
        +save(BankAccount) BankAccount
        +findAll() List~BankAccount~
        +findById(Long) Optional~BankAccount~
        +searchAccounts(Predicate~BankAccount~) List~BankAccount~
        +update(BankAccount) BankAccount
        +deleteById(Long) void
    }
    class AccountRepositoryImpl {
        -AccountRepositoryImpl accountRepository$
        -Map~Long, BankAccount~ bankAccountMap
        -long accountsCount
        -AccountRepositoryImpl()
        +getInstance()$ AccountRepositoryImpl
        +populateData() void
    }
    class JsonSerializer~T~ {
        -ObjectMapper objectMapper
        +toJson(T) String
    }

    BankAccount --> AccountType
    BankAccount --> AccountStatus
    BankAccount --> Customer
    BankAccount *-- AccountBuilder : classe interne
    AccountBuilder ..> BankAccount : construit
    BankDirector ..> AccountBuilder : fournit
    AccountRepository <|.. AccountRepositoryImpl
    AccountRepositoryImpl o--> BankAccount
    AccountRepositoryImpl ..> BankDirector : utilise
```

---

## 4. Le modèle et la couche repository

La classe `BankAccount` représente un compte bancaire : identifiant, solde, devise, type (`CURRENT_ACCOUNT`, `SAVING_ACCOUNT`) et statut (`CREATED`, `ACTIVATED`, `SUSPENDED`, `BLOCKED`).

La couche **repository** gère les comptes sans base de données :
- `AccountRepository` : interface avec `save`, `findAll`, `findById`, `searchAccounts`, `update` et `deleteById` ;
- `AccountRepositoryImpl` : stocke les comptes dans une `Map<Long, BankAccount>` et utilise un compteur `accountsCount` pour l'auto-incrément des identifiants.

Deux bonnes pratiques sont utilisées :
- `findById` retourne un **`Optional<BankAccount>`**, car le compte recherché peut ne pas exister (comme dans Spring Data) ;
- `searchAccounts` reçoit un **`Predicate<BankAccount>`**, ce qui permet une recherche multicritère avec des expressions lambda.

```java
List<BankAccount> resultat = accountRepository.searchAccounts(
        acc -> acc.getType().equals(AccountType.CURRENT_ACCOUNT)
                && acc.getStatus().equals(AccountStatus.ACTIVATED));
```

L'affichage en **JSON** est assuré par une classe générique `JsonSerializer<T>` basée sur `ObjectMapper` de Jackson. L'exception surveillée `JsonProcessingException` est transformée en `RuntimeException`.

![Tests du repository](captures/repository-tests.png)

*Figure 1 : Affichage des comptes en JSON, recherche par identifiant (Optional) et recherche multicritère (Predicate)*

---

## 5. Pattern Builder

### 5.1 Principe
Il y a trois façons de créer un compte :
1. le constructeur sans paramètres, puis les setters ;
2. le constructeur avec paramètres : peu lisible quand il y a beaucoup d'attributs, car il faut connaître l'ordre des paramètres ;
3. le **pattern Builder**, utilisé pour construire des **objets complexes** (beaucoup d'attributs, attributs composés ou dépendants les uns des autres).

### 5.2 Implémentation
Une classe **statique interne** `AccountBuilder` construit le compte. **L'astuce du pattern** : chaque méthode remplit un attribut et **retourne `this`**, c'est-à-dire le même builder, ce qui permet d'enchaîner les appels. La méthode `build()` retourne l'objet construit.

```java
public static class AccountBuilder {
    private BankAccount bankAccount = new BankAccount();

    public AccountBuilder balance(double balance) {
        bankAccount.balance = balance;
        return this;
    }
    // accountId(), currency(), type(), status() sur le même modèle

    public BankAccount build() {
        return this.bankAccount;
    }
}
```

La méthode qui fournit le builder est placée dans une classe **Director**. Dans le pattern, c'est le Director qui fabrique les builders ; il pourrait en fournir plusieurs (par exemple un pour les comptes courants et un pour les comptes épargne).
```java
public class BankDirector {
    public static BankAccount.AccountBuilder accountBuilder() {
        return new BankAccount.AccountBuilder();
    }
}
```

Utilisation dans `populateData()` :
```java
BankAccount bankAccount = BankDirector.accountBuilder()
        .balance(10000 + Math.random() * 90000)
        .type(Math.random() > 0.5 ? AccountType.SAVING_ACCOUNT : AccountType.CURRENT_ACCOUNT)
        .status(Math.random() > 0.5 ? AccountStatus.CREATED : AccountStatus.ACTIVATED)
        .currency(Math.random() > 0.5 ? "MAD" : "USD")
        .build();
```

![Builder](captures/builder.png)

*Figure 2 : Comptes créés avec le pattern Builder via le Director*

---

## 6. Pattern Singleton

### 6.1 Principe
Le **Singleton** garantit qu'une classe n'a **qu'une seule instance** dans l'application. Le repository doit être unique, mais rien n'empêchait de créer plusieurs instances avec `new`.

### 6.2 Implémentation
- un attribut **`static final`** du même type ;
- un **bloc `static`** qui crée l'instance au chargement de la classe en mémoire, une seule fois ;
- un **constructeur `private`**, qui interdit `new` depuis l'extérieur ;
- une méthode **`static getInstance()`** qui retourne l'instance unique.

```java
private static final AccountRepositoryImpl accountRepository;

static {
    System.out.println("Singleton instantiation");
    accountRepository = new AccountRepositoryImpl();
}

private AccountRepositoryImpl() {
}

public static AccountRepositoryImpl getInstance() {
    return accountRepository;
}
```

Même si `getInstance()` est appelée trois fois, le message « Singleton instantiation » ne s'affiche qu'une seule fois, et les trois références pointent vers le **même objet**.

![Singleton](captures/singleton.png)

*Figure 3 : Une seule instance du repository, même après plusieurs appels à getInstance()*

**Variante lazy :** sans bloc statique, on peut créer l'instance au premier appel de `getInstance()` avec un test `if (instance == null)`. Dans ce cas, la méthode doit être déclarée `synchronized`. Sinon, deux threads peuvent trouver `null` en même temps et créer chacun une instance.

### 6.3 Singleton et multithreading
Un singleton est **partagé** par tous les threads. Dans le test, **10 threads** appellent `populateData()` sur le même repository (100 fois chacun, soit 10 000 comptes attendus).

**Problème :** l'instruction `++accountsCount` n'est pas atomique. Le processeur **lit** la valeur en mémoire, l'**incrémente** dans un registre, puis la **réécrit** en mémoire. Si deux threads lisent la même valeur avant que l'un d'eux ne l'ait réécrite, une incrémentation est **perdue**. Il en va de même pour `put()` dans la `HashMap`, qui n'est pas synchronisée : des comptes sont écrasés. On obtient donc **moins de 10 000** comptes.

![Problème multithread](captures/threads-probleme.png)

*Figure 4 : Sans synchronisation, aucun thread n'atteint 10 000 comptes et des comptes sont perdus*

**Solution :** les instructions qui modifient des données partagées forment une **zone critique**. On la protège avec `synchronized (this)` : le premier thread qui y arrive verrouille l'objet, et les autres attendent qu'il ait terminé.

```java
public BankAccount save(BankAccount account) {
    Long accountId;
    synchronized (this) {               // zone critique 1
        accountId = ++accountsCount;
    }
    account.setAccountId(accountId);    // chaque thread modifie son propre compte
    synchronized (this) {               // zone critique 2
        bankAccountMap.put(accountId, account);
    }
    return account;
}
```

On synchronise uniquement les zones critiques, et non toute la méthode `populateData()`. Synchroniser toute la méthode ferait s'exécuter les threads l'un après l'autre et ferait perdre l'intérêt du parallélisme.

![Solution multithread](captures/threads-solution.png)

*Figure 5 : Avec synchronized, le total atteint exactement 10 000 comptes*

---

## 7. Pattern Prototype

### 7.1 Principe
Le **Prototype** consiste à créer une copie d'un objet par **clonage**, directement au niveau de la mémoire, au lieu de passer par `new` et de recopier chaque attribut avec les getters et setters. Le clonage est **plus rapide** et consomme moins de ressources. C'est par exemple ce que fait un copier-coller dans un logiciel de dessin.

En Java, il suffit d'implémenter l'interface **`Cloneable`** et de redéfinir la méthode `clone()` héritée de `Object` (qui est `protected`) en la rendant `public` et en retournant le bon type :
```java
public class BankAccount implements Cloneable {
    @Override
    public BankAccount clone() throws CloneNotSupportedException {
        return (BankAccount) super.clone();
    }
}
```

### 7.2 Clone vs simple affectation
- `account3 = account1.clone()` : **nouvel objet** en mémoire. Modifier le solde de `account1` ne change pas `account3` ;
- `account4 = account1` : **pas une copie**, c'est la même référence. Modifier `account1` modifie aussi `account4`.

### 7.3 Copie superficielle (shallow copy)
Par défaut, `clone()` copie les types primitifs, les `String` et les classes enveloppes (`Long`, `Double`…). En revanche, les **objets composés** (ici `Customer`) ne sont pas clonés : le clone garde une **référence vers le même objet**. Modifier le nom du client de `account1` modifie donc aussi celui de `account3`.

![Copie superficielle](captures/prototype-shallow.png)

*Figure 6 : Copie superficielle, le Customer est partagé entre l'original et le clone*

### 7.4 Copie profonde (deep copy)
Pour cloner aussi l'objet composé, la classe `Customer` implémente `Cloneable`, et la méthode `clone()` de `BankAccount` clone le `Customer` :
```java
@Override
public BankAccount clone() throws CloneNotSupportedException {
    BankAccount bankAccount = (BankAccount) super.clone();
    if (this.customer != null) {
        bankAccount.setCustomer(this.customer.clone());
    }
    return bankAccount;
}
```
L'original et le clone sont maintenant **totalement indépendants**.

![Copie profonde](captures/prototype-deep.png)

*Figure 7 : Copie profonde, le clone garde son propre Customer*

---

## 8. Conclusion

Ce TP a permis de mettre en pratique trois patterns de création sur une application bancaire :
- le **Builder**, avec une classe interne et un Director, facilite la construction d'objets complexes grâce à des appels enchaînés ;
- le **Singleton** garantit une instance unique du repository. Dans un environnement **multithread**, l'objet partagé doit être protégé en synchronisant les **zones critiques**, sinon des données sont perdues ;
- le **Prototype** permet de créer rapidement des copies d'objets. Il faut faire la différence entre une **copie superficielle**, où les objets composés sont partagés, et une **copie profonde**, où ils sont aussi clonés.
