# TP3 - Services web REST

HAI704I - Architectures logicielles distribuées, Université de Montpellier, M1 Informatique, parcours ICo, 2026-2027.

Auteur de cette version : Omar RHANBOURI. Enseignant : Bachar Rima.
Dépôt : https://github.com/SJOLK/RHANBOURI_Omar_HAI704I_TP3

## 1. Architecture et structure

L'application comporte trois projets Maven indépendants. Chaque hôtel et chaque agence s'exécute dans son propre processus. Le comparateur communique uniquement avec les agences ; les agences communiquent avec les hôtels via HTTP/JSON.

- hotel : API REST des offres, photos et réservations ; authentification des agences ; idempotence ; modification conditionnelle ; stockage JPA/H2.
- agence : agrégation des hôtels configurés, application de sa marge, API de réservation et traduction des incidents distants.
- comparateur : agrégation de plusieurs agences, classement des offres par prix et interface interactive en console.

Structure du dépôt :

```text
pom.xml                 POM d'agrégation des trois modules
README.md               Guide GitHub
README.pdf              Version destinée au rendu
source/hotel/           Projet Maven hôtel
source/agence/          Projet Maven agence
source/comparateur/     Projet Maven comparateur
```

Chaque projet possède son pom.xml, son Maven Wrapper, src/main/java, src/main/resources et src/test/java. L'hôtel possède aussi src/test/resources pour isoler les bases de test.

Organisation Java : api et api/vue pour les contrôleurs et représentations ; domaine pour les types et exceptions métier ; service pour les opérations métier ; client et client/dto pour les appels HTTP et leurs résultats ; configuration pour les fournisseurs ; depot/memoire et depot/jpa pour les implémentations de stockage de l'hôtel ; console pour la CLI et gui pour la fenêtre Swing du comparateur ; verification pour les scénarios exécutables de vérification.

Les DTO HTTP, les records métier et les entités JPA sont séparés. Les services et le domaine n'importent pas Spring HTTP/Web. Les clients interprètent les statuts et en-têtes puis rendent des résultats Java. La console appelle les services sans construire d'URL ni interpréter de code HTTP.

## 2. Environnement et dépendances

Environnement effectivement utilisé : Windows 11 amd64, PowerShell, Oracle JDK 21.0.10 (build 21.0.10+8-LTS-217), Apache Maven 3.10.2. L'IDE utilisé est IntelliJ IDEA 2025.3. L'IDE n'est pas nécessaire pour compiler ou exécuter.

Spring Boot : 4.1.3. Les sources ciblent Java 21. Les versions transitives sont gérées par le parent Spring Boot : les logs de l'hôtel indiquent notamment Hibernate ORM 7.4.15.Final et H2 2.4.240.

Principales dépendances : Spring Web MVC pour les API, RestClient pour les appels HTTP, Validation, Spring Data JPA et H2 pour le stockage de l'hôtel. Les tests utilisent JUnit Jupiter et les starters de test Spring Boot présents dans chaque pom.xml. Le pom.xml de chaque module est la référence exacte des dépendances.

Une connexion Internet est nécessaire au premier lancement pour télécharger Maven et les dépendances. Java et Git doivent être accessibles dans le terminal. Aucune installation séparée de Maven ni de serveur H2 n'est nécessaire.

## 3. Récupération et construction

Dans PowerShell :

```powershell
git clone https://github.com/SJOLK/RHANBOURI_Omar_HAI704I_TP3.git
cd RHANBOURI_Omar_HAI704I_TP3
java -version
.\source\hotel\mvnw.cmd -version
.\source\hotel\mvnw.cmd -f .\pom.xml clean test
.\source\hotel\mvnw.cmd -f .\pom.xml package
```

La construction globale doit terminer par BUILD SUCCESS pour les trois modules et le POM d'agrégation. La suite comprend 8 tests : 6 dans hotel, 1 dans agence et 1 dans comparateur. Elle comporte un test de chargement de contexte par module, un scénario métier JPA avec H2 en mémoire et quatre tests métier purs dans ReservationMetierTests. Ces quatre tests construisent les services et dépôts mémoire directement, sans Spring, réseau ni base ; ils vérifient le rejeu et les conflits, l'authentification, les droits et versions, puis l'annulation et la libération de l'offre. Le scénario JPA vérifie également l'enregistrement de ces opérations. Les tests n'exigent pas de services déjà démarrés. Le résultat attendu de la commande globale est 8 tests réussis au total, répartis entre les trois modules.

## 4. Configuration et ports

Les chemins suivants sont relatifs à la racine du dépôt.

- source/hotel/src/main/resources/application.properties : port par défaut 8081 et variables des secrets autorisés.
- source/hotel/src/main/resources/application-jpa.properties : connexion H2 sur disque et configuration JPA ; actif avec le profil jpa.
- source/agence/src/main/resources/application.properties : A1, marge, délais et liste hotels.fournisseurs.
- source/agence/src/main/resources/application-agence2.properties : surcharge A2 avec le profil agence2 ; les paramètres communs sont hérités.
- source/comparateur/src/main/resources/application.properties : liste agences.fournisseurs et délais du comparateur.

Ports et identifiants : H1 = 8081 ; H2 = 8082 ; H3 = 8083. A1 = 8091, Agence Soleil, identifiant auprès des hôtels AGENCE1, marge 20 %. A2 = 8092, Agence Horizon, identifiant auprès des hôtels AGENCE2, marge 10 %. Le comparateur est un client console sans port serveur.

Les identifiants A1/A2 du comparateur sont distincts des identifiants AGENCE1/AGENCE2 utilisés pour l'authentification auprès des hôtels.

Les URL des hôtels sont http://localhost:8081, http://localhost:8082 et http://localhost:8083. Ajouter un fournisseur consiste à ajouter un élément hotels.fournisseurs avec identifiant et url, puis à redémarrer l'agence, sans recompilation. Le même principe s'applique à agences.fournisseurs dans le comparateur.

Délais agence vers hôtel : connexion 2000 ms, lecture 3000 ms. Délais comparateur vers agence : connexion 2000 ms, lecture 15000 ms.

## 5. Démarrage normal

Ordre : hôtels, agences, comparateur. Ouvrir un terminal PowerShell distinct pour chaque processus. Les chemins ci-dessous supposent que chaque nouveau terminal commence à la racine du dépôt. Attendre la fin du démarrage de chaque service avant de lancer le client.

Les secrets suivants sont fictifs et réservés à la démonstration. Les variables doivent être définies dans chaque terminal concerné avant le lancement ; elles ne sont pas partagées automatiquement entre terminaux.

### Terminal H1

```powershell
cd .\source\hotel
$env:HOTEL_SECRET_AGENCE1 = "demo-agence1"
$env:HOTEL_SECRET_AGENCE2 = "demo-agence2"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=jpa" "-Dspring-boot.run.arguments=--server.port=8081 --hotel.identifiant=H1"
```

### Terminal H2

```powershell
cd .\source\hotel
$env:HOTEL_SECRET_AGENCE1 = "demo-agence1"
$env:HOTEL_SECRET_AGENCE2 = "demo-agence2"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=jpa" "-Dspring-boot.run.arguments=--server.port=8082 --hotel.identifiant=H2"
```

### Terminal H3 (facultatif)

```powershell
cd .\source\hotel
$env:HOTEL_SECRET_AGENCE1 = "demo-agence1"
$env:HOTEL_SECRET_AGENCE2 = "demo-agence2"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=jpa" "-Dspring-boot.run.arguments=--server.port=8083 --hotel.identifiant=H3"
```

La configuration référence H3 même s'il est arrêté. Avec seulement H1 et H2 actifs, les offres restent disponibles et un incident H3 est affiché. Démarrer H3 permet un fonctionnement sans cet incident.

### Terminal A1

```powershell
cd .\source\agence
$env:AGENCE_SECRET = "demo-agence1"
.\mvnw.cmd spring-boot:run
```

### Terminal A2

```powershell
cd .\source\agence
$env:AGENCE2_SECRET = "demo-agence2"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=agence2"
```

Les variables HOTEL_SECRET_AGENCE1 et HOTEL_SECRET_AGENCE2 des hôtels doivent correspondre respectivement à AGENCE_SECRET et AGENCE2_SECRET des agences. Les noms exacts à utiliser sont ceux des commandes ci-dessus. Les clients ajoutent X-Agency-Id et X-Agency-Secret ; le comparateur ne reçoit pas les secrets des hôtels.

### Terminal comparateur

```powershell
cd .\source\comparateur
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=cli"
```

## 6. Utilisation de la CLI

Menu : 1 rechercher et réserver ; 2 rejouer la dernière demande ; 3 consulter une réservation ; 4 modifier la réservation consultée ; 5 annuler la réservation consultée ; 0 quitter.

Saisir une réponse par ligne. Les dates ont le format AAAA-MM-JJ, la fin doit suivre le début et le nombre de personnes doit être un entier positif. Dans le jeu actuel, les dates et le nombre de personnes correspondent exactement aux offres. Une confirmation nécessite oui. Le numéro 0 à la sélection d'offre revient au menu.

Parcours de démonstration sur une base neuve :

1. Choisir 1 ; saisir Montpellier, 2027-01-10, 2027-01-12, 2.
2. Sélectionner la ligne Agence Horizon / H1:O3, au prix de 242 EUR ; saisir RHANBOURI et Omar ; confirmer oui.
3. Noter l'agence A2 et la référence H1:<UUID> affichées. Les références sont générées : ne pas réutiliser un UUID d'un ancien exemple.
4. Choisir 2 : la même réservation doit être retrouvée sans création supplémentaire.
5. Choisir 3 ; saisir A2 puis la référence complète. Le statut doit être CONFIRMEE.
6. Choisir 4 ; saisir le nouveau nom et prénom puis oui. La version consultée est transmise par If-Match ; un état périmé est refusé et nécessite une nouvelle consultation.
7. Choisir 5 et oui : le statut devient ANNULEE. L'offre est libérée.
8. Choisir 0 : Au revoir, fermeture du contexte et retour au terminal.

Le rejeu de l'option 2 conserve la même clé pendant la session CLI. Après fermeture de la CLI, la demande n'est plus conservée en mémoire côté console ; la réservation et la clé restent enregistrées côté hôtel. Pour retrouver une réservation après un nouveau lancement, utiliser l'option 3 avec l'agence et la référence notées.

## 7. Interface graphique - bonus F

Le seul bonus réalisé est F : une interface Swing incluse dans Java 21, sans dépendance graphique supplémentaire. Une session de bureau est nécessaire. Démarrer les mêmes hôtels et agences que pour la CLI, puis, dans un nouveau terminal depuis la racine :

```powershell
cd .\source\comparateur
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=gui"
```

Utiliser soit gui soit cli pour un lancement, sans combiner les deux profils.

1. Saisir la ville, les dates AAAA-MM-JJ et le nombre de personnes ; cliquer sur Rechercher.
2. Le tableau présente les offres triées par prix ; la zone inférieure affiche les incidents des fournisseurs. Avec H3 arrêté, les résultats H1/H2 restent accessibles.
3. Sélectionner une ligne et cliquer sur Réserver l'offre sélectionnée. Saisir nom et prénom puis confirmer le prix. Noter l'agence et copier la référence affichée.
4. Rejouer la dernière demande conserve la même clé et retrouve la même réservation. La demande de rejeu reste disponible pendant la session graphique.
5. Consulter demande l'identifiant d'agence du comparateur (A1 ou A2) et la référence composite H1:<UUID> ou H2:<UUID>. Après un nouveau lancement, saisir la référence conservée précédemment.
6. Modifier agit sur la réservation consultée et transmet son ETag sans le demander à l'utilisateur. En cas d'échec, consulter de nouveau pour obtenir l'état courant.
7. Annuler demande confirmation, puis consulte l'état obtenu : ANNULEE. Une recherche peut ensuite retrouver l'offre libérée.
8. Quitter ou fermer la fenêtre termine le lanceur graphique et ferme le contexte Spring. Attendre la fin d'une opération avant de fermer la fenêtre ; si une réponse est perdue, consulter la référence connue pour vérifier l'état.

Les deux interfaces injectent les mêmes ComparaisonService et ReservationComparateurService et réutilisent les mêmes clients HTTP. Les gestionnaires Swing ne construisent aucune requête HTTP ; les opérations réseau sont exécutées en arrière-plan avec SwingWorker. Le thread graphique sert à la saisie et à l'affichage.

Validation manuelle réalisée : recherche sur deux agences, création à 242 EUR via Horizon, rejeu avec la même référence, consultation, modification du prénom, annulation, puis consultation de cette même réservation depuis la CLI. Le test automatisé de chargement Spring du comparateur passe également ; il ne constitue pas un test automatisé des interactions graphiques.

Le lancement gui et la réutilisation de la couche client doivent être décrits dans le compte-rendu et montrés dans la vidéo pour présenter le bonus F.

## 8. Jeu de données fictif

Chaque hôtel est initialisé avec les mêmes trois offres à Montpellier, Hotel Centre :

- O1 : chambre double, 2027-01-06 au 2027-01-08, 2 personnes, prix hôtel 200 EUR ; Soleil 240 EUR ; Horizon 220 EUR.
- O2 : chambre familiale, 2027-01-06 au 2027-01-08, 4 personnes, prix hôtel 300 EUR ; Soleil 360 EUR ; Horizon 330 EUR.
- O3 : chambre double, 2027-01-10 au 2027-01-12, 2 personnes, prix hôtel 220 EUR ; Soleil 264 EUR ; Horizon 242 EUR.

Les prix sont des totaux de séjour, pas des tarifs par nuit. Chaque hôtel possède ses propres réservations. Les identifiants composites H1:O3 et H2:O3 désignent donc des offres distinctes. Les réservations confirmées rendent l'offre indisponible ; une annulation la libère. L'initialisation ajoute uniquement les offres absentes et n'efface pas les réservations existantes. Aucune donnée de paiement réelle n'est utilisée.

## 9. Persistance H2 et remise à zéro

Le profil jpa active les dépôts persistants. Sans ce profil, les dépôts métier en mémoire sont sélectionnés. Toujours utiliser jpa pour la démonstration finale de persistance.

URL JDBC : jdbc:h2:file:./donnees/${hotel.identifiant}. En démarrant les hôtels depuis source/hotel, les fichiers se trouvent dans source/hotel/donnees/H1.mv.db, H2.mv.db et éventuellement H3.mv.db. Chaque processus doit avoir un identifiant unique. H2 est embarquée : aucun service de base externe à installer.

Les offres, réservations, versions et demandes d'idempotence sont stockées. Pour vérifier la persistance : réserver, noter agence et référence, arrêter uniquement l'hôtel concerné avec Ctrl+C, le relancer avec le même profil, identifiant et dossier de travail, puis consulter depuis la CLI. Les données doivent être conservées.

Pour repartir d'une base vide, arrêter d'abord tous les hôtels. Depuis la racine du dépôt, la commande suivante supprime toutes les données fictives H1/H2/H3 et leurs réservations :

```powershell
Remove-Item -Recurse -Force .\source\hotel\donnees
```

Ne l'exécuter que pour une remise à zéro volontaire. Au prochain démarrage jpa, les tables et les offres initiales seront recréées. Les tests JPA utilisent des URL jdbc:h2:mem: distinctes ; les tests métier purs n'utilisent aucune base. Aucun test ne modifie les fichiers de démonstration.

## 10. Pannes simulées et vérifications

Pour simuler un hôtel lent, arrêter H2 puis le relancer depuis source/hotel avec les mêmes secrets :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=jpa,hotel-lent" "-Dspring-boot.run.arguments=--server.port=8082 --hotel.identifiant=H2"
```

Le filtre de démonstration attend 5 secondes, au-delà du délai de lecture de 3 secondes de l'agence. H2 est signalé DELAI_DEPASSE. Laisser H3 arrêté permet de montrer simultanément INJOIGNABLE. Les offres de H1 restent affichées.

Pour simuler un 500, arrêter H2 puis lancer :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=jpa,hotel-erreur" "-Dspring-boot.run.arguments=--server.port=8082 --hotel.identifiant=H2"
```

L'incident indique ERREUR_SERVEUR avec le statut hôtel 500. Relancer ensuite H2 avec uniquement jpa pour revenir au fonctionnement normal. Ne pas activer les profils lent et erreur ensemble.

Si aucun hôtel n'est exploitable, l'agence renvoie une erreur application/problem+json : 504 si tous les incidents sont des dépassements de délai, sinon 502. Le comparateur conserve les résultats des agences disponibles et distingue l'échec de toutes les agences d'une recherche réussie sans offres.

Profils de vérification du comparateur, alternatifs au profil cli :

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=verification-comparaison"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=verification-reservation"
```

Ces scénarios utilisent des critères prédéfinis et celui de réservation consomme une offre disponible. Pour l'utilisation normale, privilégier la CLI.

## 11. Arrêt et dépannage

Quitter la CLI avec 0. Arrêter ensuite les agences et les hôtels avec Ctrl+C dans leurs terminaux. Attendre la fin de chaque processus avant de déplacer le projet ou de supprimer une base.

- Port occupé : arrêter l'ancienne instance avant de relancer. Modifier le port impose de modifier aussi l'URL configurée chez son client.
- Refus d'authentification : vérifier la casse AGENCE1/AGENCE2 et la correspondance des secrets dans les terminaux de démarrage ; redémarrer le service après changement d'une variable.
- Aucun résultat : utiliser une période et une capacité du jeu fourni ; vérifier si l'offre est déjà réservée. Annuler la réservation ou réinitialiser volontairement les données si nécessaire.
- Réservation introuvable : vérifier l'agence d'origine, le préfixe H1/H2, l'identifiant de base et le dossier de travail de l'hôtel.
- Base verrouillée : ne pas lancer deux processus sur le même fichier H2 ; utiliser des identifiants distincts.
- Après modification du code d'une agence déjà active : la redémarrer pour charger les changements.

## 12. Vidéo de démonstration

Lien de la vidéo : https://youtu.be/xO3Lncn_SnE

La vidéo présente la démonstration de l’application. Le même lien doit figurer dans le compte-rendu.

## 13. Périmètre et rendu

Seul le bonus F (interface graphique Swing) est réalisé. Les bonus B à E ne sont pas revendiqués : pas de base externe, d'OpenAPI, de bonus cache mesuré ni d'hypermédia. La persistance H2 et la CLI relèvent de la partie obligatoire.

Le rendu doit également contenir le compte-rendu PDF, les relevés HTTP A0/A3/A5 et la vidéo (ou son lien accessible). Le compte-rendu comporte la déclaration d'usage des outils d'IA. Ces livrables sont distincts de ce guide. Avant remise, ajouter les liens effectifs du rapport et de la vidéo lorsqu'ils existent.

Les dossiers target, donnees et les fichiers IDE sont exclus du dépôt. Les wrappers Maven et les images de démonstration doivent rester versionnés.
