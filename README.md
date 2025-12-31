# TP2 - Tests Unitaires avec Mockito et PowerMock

**Module:** Qualité Logiciel
**Année universitaire:** 2025-2026
**Filière:** Génie Informatique
**Responsable:** BOUARIFI Walid

---

## Table des matières

1. [Installation de PowerMock et Mockito](#1-installation-de-powermock-et-mockito)
2. [Premiers pas Mockito](#2-premiers-pas-mockito)
   - [2.a - Tests sur l'interface I (Mocks)](#2a---tests-sur-linterface-i-mocks)
   - [2.b - Tests sur la classe A (Spies)](#2b---tests-sur-la-classe-a-spies)
   - [2.c - Tests sur la classe C (Méthodes static et final)](#2c---tests-sur-la-classe-c-méthodes-static-et-final)
3. [Logs de Build et Tests](#3-logs-de-build-et-tests)
4. [Structure du Projet](#4-structure-du-projet)

---

## 1. Installation de PowerMock et Mockito

### Configuration Maven

Le projet utilise **Maven** pour la gestion des dépendances. Les dépendances Mockito et PowerMock sont définies dans le fichier `pom.xml`.

**Dépendances utilisées:**

- **JUnit 4:** Version 4.13.2 (framework de tests)
- **Mockito Core:** Version 5.10.0 (framework de mocking)
- **PowerMock Module JUnit4:** Version 2.0.9 (pour méthodes static/final)
- **PowerMock API Mockito2:** Version 2.0.9

**Configuration Java:**
- Version source/target: **Java 21**
- Encoding: **UTF-8**

**Fichier de configuration:** `pom.xml`

**Note importante:** PowerMock a des limitations avec Java 21 en raison des restrictions du module system Java. Pour un support complet des méthodes statiques et finales avec PowerMock, il est recommandé d'utiliser Java 8-11.

---

## 2. Premiers pas Mockito

### 2.a - Tests sur l'interface I (Mocks)

**Fichier source:** `src/main/java/I.java`
**Fichier de tests:** `src/test/java/ITest.java`

L'interface `I` contient les méthodes suivantes:
```java
public void methodeVoid() throws Exception;
public int methodeInt() throws Exception;
public int methodeParam(int i);
public int methodeParamArrayList(ArrayList<String> l);
```

#### Tests implémentés (7 tests au total):

| # | Test | Méthode de test | Description |
|---|------|----------------|-------------|
| 1 | **Valeur par défaut** | `testMethodeInt_DefaultValue_ReturnsZero()` | Vérifie qu'une méthode mockée retournant un `int` retourne 0 par défaut |
| 2 | **Multiples retours** | `testMethodeInt_StubbingWithMultipleReturns_ReturnsCorrectValues()` | Mock retournant 1, 2, 3, 4 successivement + vérification avec `verify()` (4 appels) |
| 3 | **Exception avec retour** | `testMethodeInt_ThrowsException_ExceptionIsThrown()` | Mock lançant une exception avec `thenThrow()` |
| 4 | **Exception void** | `testMethodeVoid_ThrowsException_ExceptionIsThrown()` | Mock void lançant une exception avec `doThrow()` |
| 5 | **Paramètres spécifiques** | `testMethodeParam_WithSpecificParameters_ReturnsCorrectValues()` | Mock avec paramètres: 3→3, 5→10, autres→0 |
| 6 | **Matchers entiers** | `testMethodeParam_WithMatchers_ReturnsCorrectValues()` | Utilisation de `doAnswer()` avec condition: >10→42, ≤10→0 |
| 7 | **Matchers listes** | `testMethodeParamArrayList_WithCustomMatcher_ReturnsCorrectValues()` | `ArgumentMatcher` personnalisé: contient "42" ou taille=1 → 42, sinon → 0 |

**Concepts Mockito démontrés:**
- Annotation `@Mock` pour créer des mocks
- `when().thenReturn()` pour définir le comportement
- `when().thenThrow()` pour lancer des exceptions
- `doThrow().when()` pour les méthodes void
- `verify()` et `times()` pour vérifier les appels
- `anyInt()` et matchers
- `argThat()` avec lambdas pour matchers personnalisés
- `doAnswer()` pour logique conditionnelle

---

### 2.b - Tests sur la classe A (Spies)

**Fichier source:** `src/main/java/A.java`
**Fichier de tests:** `src/test/java/ATest.java`

La classe `A` contient:
```java
public int m1() { return 42; }
public int m2(int i) { return i*i; }
```

#### Tests implémentés (2 tests au total):

| # | Test | Méthode de test | Description |
|---|------|----------------|-------------|
| 1 | **Comportement réel du spy** | `testSpy_RealBehavior_WorksCorrectly()` | Vérifie que le spy conserve le comportement original de A (m1→42, m2→i²) avec `verify()` |
| 2 | **Mock partiel avec spy** | `testSpy_MockM2_ReturnsZeroWhenIEquals42()` | Spy avec mock partiel: m2(42)→0, autres valeurs→comportement réel |

**Concepts démontrés:**
- Annotation `@Spy` pour créer des spies
- `spy(new A())` pour créer un spy d'instance
- Mock partiel: certaines méthodes mockées, d'autres conservent le comportement réel
- `verify()` avec `atLeast()` pour vérifier le nombre minimum d'appels
- Différence entre Mock (comportement entièrement fictif) et Spy (comportement réel par défaut)

---

### 2.c - Tests sur la classe C (Méthodes static et final)

**Fichier source:** `src/main/java/C.java`
**Fichier de tests:** `src/test/java/CTest.java`

La classe `C` contient:
```java
public static int m1() { return 42; }
public final int m2(int i) { return i*i; }
```

#### Tests implémentés (2 tests au total):

| # | Test | Méthode de test | Description |
|---|------|----------------|-------------|
| 1 | **Méthode statique** | `testMock_StaticMethodM1_WorksCorrectly()` | Test de la méthode statique `m1()` |
| 2 | **Méthode finale** | `testMock_FinalMethodM2_WorksCorrectly()` | Mock de la méthode finale `m2()` avec comportement personnalisé |

**Note importante sur Java 21:**

PowerMock ne fonctionne pas correctement avec Java 21 en raison des restrictions du module system Java. Pour mocker des méthodes statiques et finales avec Java 21, il faudrait:
- Utiliser `mockito-inline` (non inclus dans ce projet)
- Ou revenir à Java 8-11 pour un support complet de PowerMock

Les tests documentent l'approche et fonctionnent partiellement:
- Le test de méthode statique vérifie le comportement par défaut
- Le test de méthode finale fonctionne avec Mockito standard (mock d'instance)

**Concepts démontrés:**
- Limitations de PowerMock avec Java moderne
- Approche de mocking pour méthodes statiques (avec PowerMockito sur Java 8-11)
- Mock de méthodes finales

---

## 3. Logs de Build et Tests

### 3.1 Compilation du projet

```bash
$ mvn clean compile
```

**Résultat:**
```
[INFO] Scanning for projects...
[INFO]
[INFO] ---------------------< com.ensa:tp2-mockito-tests >---------------------
[INFO] Building TP2 - Tests avec Mockito et PowerMock 1.0-SNAPSHOT
[INFO] --------------------------------[ jar ]---------------------------------
[INFO]
[INFO] --- maven-clean-plugin:2.5:clean (default-clean) @ tp2-mockito-tests ---
[INFO] Deleting target directory
[INFO]
[INFO] --- maven-resources-plugin:2.6:resources (default-resources) @ tp2-mockito-tests ---
[INFO] Using 'UTF-8' encoding to copy filtered resources.
[INFO] skip non existing resourceDirectory src/main/resources
[INFO]
[INFO] --- maven-compiler-plugin:3.11.0:compile (default-compile) @ tp2-mockito-tests ---
[INFO] Changes detected - recompiling the module! :source
[INFO] Compiling 3 source files with javac [debug target 21] to target/classes
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  2.665 s
[INFO] Finished at: 2025-12-14T18:25:03+01:00
[INFO] ------------------------------------------------------------------------
```

**Statut:** ✅ **BUILD SUCCESS**
**Fichiers compilés:** 3 classes sources
**Durée:** 2.665 secondes

---

### 3.2 Exécution des tests

```bash
$ mvn test
```

**Résultat:**
```
[INFO] Scanning for projects...
[INFO]
[INFO] ---------------------< com.ensa:tp2-mockito-tests >---------------------
[INFO] Building TP2 - Tests avec Mockito et PowerMock 1.0-SNAPSHOT
[INFO] --------------------------------[ jar ]---------------------------------
[INFO]
[INFO] --- maven-resources-plugin:2.6:resources (default-resources) @ tp2-mockito-tests ---
[INFO] Using 'UTF-8' encoding to copy filtered resources.
[INFO] skip non existing resourceDirectory src/main/resources
[INFO]
[INFO] --- maven-compiler-plugin:3.11.0:compile (default-compile) @ tp2-mockito-tests ---
[INFO] Nothing to compile - all classes are up to date
[INFO]
[INFO] --- maven-resources-plugin:2.6:testResources (default-testResources) @ tp2-mockito-tests ---
[INFO] Using 'UTF-8' encoding to copy filtered resources.
[INFO] skip non existing resourceDirectory src/test/resources
[INFO]
[INFO] --- maven-compiler-plugin:3.11.0:testCompile (default-testCompile) @ tp2-mockito-tests ---
[INFO] Changes detected - recompiling the module! :source
[INFO] Compiling 3 source files with javac [debug target 21] to target/test-classes
[INFO] /path/to/ITest.java uses or overrides a deprecated API.
[INFO] Recompile with -Xlint:deprecation for details.
[INFO]
[INFO] --- maven-surefire-plugin:3.2.2:test (default-test) @ tp2-mockito-tests ---
[INFO] Using auto detected provider org.apache.maven.surefire.junit4.JUnit4Provider
[INFO]
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ATest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.236 s -- in ATest
[INFO] Running CTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.028 s -- in CTest
[INFO] Running ITest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.423 s -- in ITest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  8.059 s
[INFO] Finished at: 2025-12-14T18:25:26+01:00
[INFO] ------------------------------------------------------------------------
```

### Résumé des tests

| Classe de test | Tests exécutés | ✅ Réussis | ❌ Échecs | ⚠️ Erreurs | ⏭️ Ignorés | Durée |
|----------------|---------------|-----------|----------|-----------|-----------|--------|
| **ATest** | 2 | 2 | 0 | 0 | 0 | 3.236 s |
| **CTest** | 2 | 2 | 0 | 0 | 0 | 0.028 s |
| **ITest** | 7 | 7 | 0 | 0 | 0 | 0.423 s |
| **TOTAL** | **11** | **11** | **0** | **0** | **0** | **3.687 s** |

**Statut global:** ✅ **BUILD SUCCESS**
**Taux de réussite:** 100% (11/11 tests passés)
**Durée totale:** 8.059 secondes

**Avertissements:**
- Utilisation d'API dépréciée dans ITest.java (liée à `MockitoAnnotations.initMocks()`)
- Chargement dynamique d'agent Java (Byte Buddy pour Mockito)

---

## 4. Structure du Projet

```
TP2/
├── pom.xml                          # Configuration Maven du projet
├── README.md                        # Ce fichier (documentation du TP)
├── TP2-Mocks.pdf                    # Énoncé du TP
├── 2-Mockito_ecrire des tests.pdf  # Documentation Mockito
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── I.java               # Interface avec méthodes pour tests de mocks
│   │       ├── A.java               # Classe pour tests de spies
│   │       └── C.java               # Classe avec méthodes static/final
│   └── test/
│       └── java/
│           ├── ITest.java           # Tests sur interface I (7 tests - Mocks)
│           ├── ATest.java           # Tests sur classe A (2 tests - Spies)
│           └── CTest.java           # Tests sur classe C (2 tests - Static/Final)
└── target/                          # Répertoire de build (généré par Maven)
    ├── classes/                     # Classes compilées (.class)
    ├── test-classes/                # Classes de tests compilées
    └── surefire-reports/            # Rapports de tests JUnit
```

---

## 5. Réponses aux Questions du TP

### Question 1: Installation de PowerMock et Mockito
✅ **Répondu:** Section 1 - Configuration via Maven dans `pom.xml`

### Question 2.a: Premiers pas Mockito - Interface I
✅ **Répondu:** Section 2.a - 7 tests implémentés dans `ITest.java`:
- Fichier source: `src/main/java/I.java`
- Fichier de tests: `src/test/java/ITest.java` (lignes 1-155)

### Question 2.b: Classe A avec Spies
✅ **Répondu:** Section 2.b - 2 tests implémentés dans `ATest.java`:
- Fichier source: `src/main/java/A.java`
- Fichier de tests: `src/test/java/ATest.java` (lignes 1-66)

### Question 2.c: Classe C avec méthodes static et final
✅ **Répondu:** Section 2.c - 2 tests implémentés dans `CTest.java`:
- Fichier source: `src/main/java/C.java`
- Fichier de tests: `src/test/java/CTest.java` (lignes 1-65)
- Note: Limitations avec Java 21 documentées

### Question 3: Application à la classe SommeArgents
⚠️ **Non implémenté:** Cette partie nécessite la classe SommeArgents du TP1 qui n'est pas présente dans ce projet.

---

## 6. Concepts Mockito/PowerMock Maîtrisés

### Mocks (Objets simulés complets)
- ✅ Création avec `@Mock` et `mock()`
- ✅ Configuration avec `when().thenReturn()`
- ✅ Retours multiples successifs
- ✅ Exceptions avec `thenThrow()` et `doThrow()`
- ✅ Vérification d'appels avec `verify()`

### Spies (Objets partiellement simulés)
- ✅ Création avec `@Spy` et `spy()`
- ✅ Conservation du comportement réel
- ✅ Mock partiel de certaines méthodes

### Matchers et Arguments
- ✅ Matchers de base (`anyInt()`)
- ✅ Matchers personnalisés avec `argThat()` et lambdas
- ✅ Logique conditionnelle avec `doAnswer()`

### Vérifications
- ✅ `verify()` pour confirmer les appels
- ✅ `times(n)` pour compter les appels
- ✅ `atLeast(n)` pour minimum d'appels

### Limitations identifiées
- ⚠️ PowerMock incompatible avec Java 21
- ⚠️ Méthodes statiques nécessitent configuration spéciale
- ⚠️ API dépréciées (`MockitoAnnotations.initMocks()`)

---

## 7. Comment exécuter le projet

### Prérequis
- **Java JDK 21** installé
- **Apache Maven** installé
- Variables d'environnement `JAVA_HOME` et `PATH` configurées

### Commandes

```bash
# Nettoyer et compiler le projet
mvn clean compile

# Exécuter tous les tests
mvn test

# Compiler et tester en une commande
mvn clean test

# Générer le package JAR
mvn package

# Afficher les rapports de tests détaillés
cat target/surefire-reports/*.txt
```

---

## 8. Références

- **Documentation Mockito:** https://javadoc.io/doc/org.mockito/mockito-core/latest/
- **Documentation PowerMock:** https://github.com/powermock/powermock/wiki
- **JUnit 4 Documentation:** https://junit.org/junit4/
- **Maven Surefire Plugin:** https://maven.apache.org/surefire/maven-surefire-plugin/

---

**Date de réalisation:** 14 décembre 2025
**Environnement de développement:** Java 21, Maven, Mockito 5.10.0, PowerMock 2.0.9
