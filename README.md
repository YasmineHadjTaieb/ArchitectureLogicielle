# UniShop — application Web Java sans Spring

Application pédagogique de vente en ligne construite avec **Jakarta Servlets, JSP/JSTL, JDBC et MySQL**, sans Spring ni Spring Boot.

## Environnement recommandé
- JDK 17 ou supérieur
- Apache Tomcat 11.x (compatible Jakarta Servlet 6.1)
- Maven 3.9+
- MySQL 8.x

## Fonctionnalités
- Consultation du catalogue
- Recherche par nom ou catégorie
- Consultation d'un produit
- Passage d'une commande avec nom, e-mail et quantité
- Enregistrement transactionnel de la commande et de ses lignes
- Vérification et mise à jour du stock

## 1. Créer la base de données
Dans MySQL Workbench ou un client MySQL, exécuter le script `database/unishop_db.sql`.
Le script crée `unishop_db` et insère des produits de démonstration.

## 2. Configurer la connexion
Modifier `src/main/resources/db.properties` :

```properties
db.url=jdbc:mysql://localhost:3306/unishop_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=unishop_user
db.password=CHANGE_ME
```

Créer un utilisateur MySQL dédié (recommandé) et lui accorder les droits nécessaires sur `unishop_db`. Ne pas utiliser le compte administrateur root dans une installation réelle.

## 3. Construire le WAR
Depuis le dossier contenant `pom.xml` :

```bash
mvn clean package
```

Le fichier généré est `target/UniShop.war`.
La première construction nécessite une connexion Internet pour télécharger les dépendances Maven si elles ne sont pas déjà en cache.

## 4. Déployer sur Tomcat
Copier `target/UniShop.war` dans le dossier `webapps` de Tomcat, démarrer Tomcat, puis ouvrir :

`http://localhost:8080/UniShop/produits`

Sur Windows, Tomcat peut être démarré avec `bin\startup.bat`. Sur Linux/macOS, utiliser `bin/startup.sh`.

## URL de l'application
- `/produits` : catalogue
- `/recherche?q=portable` : recherche
- `/produit?id=1` : détail d'un produit
- `/commande?id=1` : formulaire de commande
- `POST /commande` : soumission de commande

## Structure
- `model/` : objets métier
- `dao/` : accès SQL avec JDBC
- `web/` : Servlets
- `WEB-INF/views/` : JSP non accessibles directement par URL
- `database/` : script de création et d'initialisation de la base

## Notes techniques
- Les Servlets utilisent les packages `jakarta.servlet.*` (Tomcat 10.1/11), pas les anciens `javax.servlet.*`.
- Les JSP utilisent JSTL 3 avec l'URI `jakarta.tags.core`.
- Les pages JSP ne contiennent pas de requêtes SQL.
- Pour une vraie boutique, ajouter l'authentification, la protection CSRF, la validation renforcée, la gestion des erreurs et un processus de paiement sécurisé. Cette application est un support pédagogique, pas une boutique prête pour la production.


## Évaluation 3 — Orchestration des services REST avec Camunda

### Architecture

Cette évaluation consiste à orchestrer les services REST de l'application UniShop à l'aide de Camunda 7.

L'architecture repose sur trois composants :

- **UniShop** : application Java qui expose les services REST pour consulter les produits et créer les commandes.
- **Camunda 7** : moteur BPMN chargé de piloter le processus de commande.
- **Worker Java** : client External Task qui communique avec Camunda et invoque les API REST d'UniShop.

### Déroulement du processus

1. Réception d'une demande de commande.
2. Consultation du produit via le service REST GET.
3. Vérification de la disponibilité du stock.
4. Si le stock est suffisant, création de la commande via le service REST POST.
5. Sinon, refus de la commande.

### Technologies utilisées

- Java 17
- Maven
- Camunda Platform 7.24
- BPMN 2.0
- Jakarta REST / Jersey
- Jackson
- Java HttpClient

### Configuration locale

- UniShop : `http://localhost:8081/UniShop`
- API REST : `http://localhost:8081/UniShop/api`
- Camunda : `http://localhost:8082/camunda`
- Camunda REST : `http://localhost:8082/engine-rest`

### Exécution du Worker

Depuis le dossier `worker/`, exécuter :

```bash
mvn clean package
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=tn.unishop.WorkerApplication
```

Le Worker doit être démarré après UniShop et Camunda.

### Scénarios testés

- **Stock suffisant** : la commande est créée avec succès.
- **Stock insuffisant** : la commande est refusée et le processus se termine sans créer de commande.