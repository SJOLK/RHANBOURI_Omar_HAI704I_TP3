# Relevés HTTP - TP3 REST

HAI704I - Architectures logicielles distribuées, 2026-2027. Relevés exécutés le 12 décembre 2026.

Ce dossier rassemble les réponses HTTP brutes enregistrées avec curl.exe, les corps et en-têtes de certaines requêtes, et les captures Postman. Les commandes et résultats ont été vérifiés pendant les essais. Les tableaux ci-dessous indiquent les observations propres à ces exécutions ; les UUID, dates HTTP, ETag et données des services publics peuvent varier lors d'une reproduction.

Les fichiers `.txt` produits avec `curl.exe -i` contiennent les en-têtes de réponse et, lorsqu'il existe, le corps. Ils ne contiennent pas automatiquement les en-têtes de requête : ceux-ci figurent dans les fichiers `.headers` conservés pour les scénarios concernés. Le relevé verbose montre également la requête envoyée. Pour lire les accents dans Windows PowerShell, utiliser `Get-Content -Encoding UTF8 chemin-du-fichier`.

## A0 - Observer des API publiques

### Géoplateforme

Base : `https://data.geopf.fr`.

| Relevé | Requête et résultat observé | Explication |
|---|---|---|
| [01-geocodage-succes.txt](A0/01-geocodage-succes.txt) | `GET /geocodage/search/?q=montpellier&limit=1` : `200` | La recherche réussit et renvoie une collection GeoJSON contenant Montpellier. Un ETag identifie la représentation. |
| [02-geocodage-sans-q.txt](A0/02-geocodage-sans-q.txt) | `GET /geocodage/search/?limit=1` : `400` | Le paramètre obligatoire `q` est absent ; le corps explique le défaut de la requête. |
| [10-geocodage-verbose.txt](A0/10-geocodage-verbose.txt) | Même recherche avec `curl -v` : `200` | Les lignes préfixées par `>` montrent notamment GET, Host et `Accept: */*`. Les lignes `<` montrent les en-têtes de réponse. Le corps est enregistré séparément dans [10-geocodage-corps.json](A0/10-geocodage-corps.json). |
| [14-geocodage-conditionnel.txt](A0/14-geocodage-conditionnel.txt) | Même GET avec `If-None-Match` : `304` | L'ETag envoyé correspond à la représentation courante. Aucun corps n'est transféré ; le client peut réutiliser sa représentation conservée. L'en-tête envoyé figure dans [14-geocodage-requete.headers](A0/14-geocodage-requete.headers). |

### GitHub

Base : `https://api.github.com`.

| Relevé | Requête et résultat observé | Explication |
|---|---|---|
| [03-github-succes.txt](A0/03-github-succes.txt) | `GET /repos/spring-projects/spring-boot` : `200` | Les métadonnées sont accompagnées notamment de ETag, Cache-Control et des en-têtes X-RateLimit. |
| [04-github-conditionnel.txt](A0/04-github-conditionnel.txt) | GET conditionnel : `200` | L'ETag de cette réponse diffère de celui du premier relevé : le serveur renvoie une nouvelle représentation complète. Ce relevé est conservé comme observation, pas présenté comme un 304. L'en-tête envoyé est dans [04-github-requete.headers](A0/04-github-requete.headers). |
| [05-github-conditionnel.txt](A0/05-github-conditionnel.txt) | GET avec l'ETag récent : `304` | La représentation n'a pas changé selon le validateur. Le corps est vide. Voir [05-github-requete.headers](A0/05-github-requete.headers). |
| [06-github-404.txt](A0/06-github-404.txt) | `GET /repos/SJOLK/depot-inexistant-tp3-20261212` : `404` | Le dépôt demandé n'existe pas ; la réponse contient un corps d'erreur. |

`Cache-Control` indique ici des durées de fraîcheur. `ETag` permet la validation conditionnelle. `X-RateLimit-Limit`, `Remaining`, `Used` et `Reset` rendent observable le quota d'appels. Un `304` économise le corps ; il ne signifie pas que le serveur renvoie une collection vide.

### httpbingo

Base : `https://httpbingo.org`.

| Relevé | Requête | Résultat et intérêt |
|---|---|---|
| [07-httpbingo-409.txt](A0/07-httpbingo-409.txt) | `GET /status/409` | `409` volontaire. |
| [07-httpbingo-422.txt](A0/07-httpbingo-422.txt) | `GET /status/422` | `422` volontaire. |
| [07-httpbingo-503.txt](A0/07-httpbingo-503.txt) | `GET /status/503` | `503` volontaire. |
| [08-httpbingo-get.txt](A0/08-httpbingo-get.txt) | `GET /get` | `200`, observation de la requête renvoyée par le service. |
| [08-httpbingo-post.txt](A0/08-httpbingo-post.txt) | `POST /post` | `200`. |
| [08-httpbingo-put.txt](A0/08-httpbingo-put.txt) | `PUT /put` | `200`. |
| [08-httpbingo-patch.txt](A0/08-httpbingo-patch.txt) | `PATCH /patch` | `200`. |
| [08-httpbingo-delete.txt](A0/08-httpbingo-delete.txt) | `DELETE /delete` | `200`. |
| [09-httpbingo-post-json.txt](A0/09-httpbingo-post-json.txt) | `POST /post`, `Content-Type: application/json` | `200` ; le service restitue le JSON envoyé depuis [09-corps.json](A0/09-corps.json). |

Ces routes publiques servent à observer HTTP. Leurs statuts ne remplacent pas les refus métier réels de notre application, enregistrés dans A3 et A5.

### Postman

Les trois captures montrent la méthode, l'URL, le statut et le corps de réponse ou son absence. La troisième montre aussi l'en-tête de requête conditionnel.

- [11-postman-geocodage-200.png.jpg](A0/11-postman-geocodage-200.png.jpg) : GET valide, `200`, GeoJSON.
- [12-postman-geocodage-400.png.jpg](A0/12-postman-geocodage-400.png.jpg) : `q` absent, `400`, détail `q: required param`.
- [13-postman-github-304.png.jpg](A0/13-postman-github-304.png.jpg) : `If-None-Match`, `304`, corps vide.

Les extensions doubles ci-dessus correspondent aux noms effectivement enregistrés. Les paramètres se consultent dans Params ; les en-têtes de requête dans Headers en haut ; les en-têtes de réponse dans la vue Headers de la réponse. Les captures listées ne remplacent pas une démonstration de ces vues.

## A2 - Photo de la chambre

| Fichier | Résultat observé |
|---|---|
| [En-têtes photo](A2/01-photo-200.headers) | 200, Content-Type: image/jpeg, ETag et Content-Length: 51475 |
| [Photo reçue](A2/01-photo.jpg) | Fichier de 51475 octets, conforme au Content-Length |
| [Format refusé](A2/02-photo-format-refuse-406.txt) | Accept: application/json entraîne 406, avec Accept: image/jpeg et un corps application/problem+json |

## Tests métier sans réseau ni base

[Journal d’exécution](tests/reservation-metier.txt)

ReservationMetierTests construit directement le service avec les dépôts
en mémoire, sans démarrer Spring ni utiliser de réseau ou de base.

Les quatre tests vérifient :
- le rejeu et les conflits de réservation ;
- le refus d’authentification sans occupation de l’offre ;
- les droits d’accès et la modification sous condition de version ;
- l’annulation répétée et la libération de l’offre.

Résultat : 4 tests, 0 échec, 0 erreur.

## A3 - Erreurs de l'API hôtel

Base : `http://localhost:8081`. Les réponses relevées utilisent `application/problem+json`. Le corps contient `type`, `title`, `status`, `detail`, et l'URI concernée dans `instance`.

| Relevé | Situation réelle | Résultat et justification |
|---|---|---|
| [01-offre-inexistante-404.txt](A3/01-offre-inexistante-404.txt) | `GET /api/v1/offres/OFFRE_INEXISTANTE` | `404` : la ressource demandée n'existe pas. |
| [02-methode-interdite-405.txt](A3/02-methode-interdite-405.txt) | `DELETE /api/v1/offres/O1` | `405`, avec `Allow: GET` : la méthode n'est pas exposée sur cette route. Spring MVC détecte l'incompatibilité ; le gestionnaire reprend les en-têtes de l'exception. |
| [03-parametre-absent-400.txt](A3/03-parametre-absent-400.txt) | Recherche sans `ville` | `400` : un paramètre obligatoire manque. |
| [04-dates-invalides-422.txt](A3/04-dates-invalides-422.txt) | Fin antérieure au début | `422` : les dates sont lisibles mais les critères sont inacceptables pour le métier. |
| [05-type-contenu-415.txt](A3/05-type-contenu-415.txt) | POST réservation en `text/plain` | `415` : le type de média du corps n'est pas accepté. L'en-tête de réponse `Accept: application/json` indique le format attendu. |
| [06-json-illisible-400.txt](A3/06-json-illisible-400.txt) | POST avec JSON incomplet | `400` : le corps ne peut pas être lu comme JSON. Le corps envoyé est conservé dans [06-corps-invalide.json](A3/06-corps-invalide.json). |
| [07-offre-occupee-409.txt](A3/07-offre-occupee-409.txt) | Nouvelle réservation de O3 déjà prise | `409` : la ressource existe mais son état interdit une réservation supplémentaire. Copie du relevé A5 correspondant. |

`400` et `422` distinguent ici défaut de lecture/structure et validation métier. `404` et `409` distinguent absence de ressource et conflit avec son état.

## A5 - Réservation, authentification, idempotence et ETag

Les appels de cette série visent directement H1 sur `http://localhost:8081`, avec l'agence fictive `AGENCE2`. Ils complètent les essais manuels de la chaîne comparateur-agence-hôtel, mais ne constituent pas à eux seuls un relevé de cette chaîne entière.

Offre : O3, Montpellier, 10 au 12 janvier 2027, deux personnes. Prix hôtel total : 220 EUR. Le prix via Agence Horizon est 242 EUR après sa marge de 10 %.

Réservation créée pendant cette série : `92cb2192-0422-4fdf-80fd-a1d8e88d38ca`. L'URI de consultation annoncée est `/api/v1/reservations/92cb2192-0422-4fdf-80fd-a1d8e88d38ca`.

| Relevé | Méthode et scénario | Observation et sens |
|---|---|---|
| [00-offres-disponibles.txt](A5/00-offres-disponibles.txt) | GET collection filtrée | `200` : O3 disponible avant la création. |
| [01-creation-201.txt](A5/01-creation-201.txt) | POST `/api/v1/reservations` | `201`, `Location` vers la réservation créée, ETag `"1"`, statut métier CONFIRMEE. |
| [02-consultation-200.txt](A5/02-consultation-200.txt) | GET de l'URI annoncée | `200`, même identifiant et même état, ETag `"1"`. La Location est exploitable. |
| [03-rejeu-200.txt](A5/03-rejeu-200.txt) | Même POST, même clé et même corps | `200`, mêmes identifiant, Location, prix et ETag. Une réservation existante est retrouvée, sans nouvelle création. |
| [04-conflit-cle-409.txt](A5/04-conflit-cle-409.txt) | Même clé, nom différent | `409`, type `urn:probleme:conflit-idempotence` : la clé est déjà associée à une autre demande. |
| [05-offre-occupee-409.txt](A5/05-offre-occupee-409.txt) | Nouvelle clé, même offre occupée | `409`, type `urn:probleme:offre-indisponible` : il s'agit d'une nouvelle intention refusée pour conflit d'état. |
| [06-sans-condition-428.txt](A5/06-sans-condition-428.txt) | PUT sans `If-Match` | `428` : le serveur exige une condition avant la modification. |
| [07-modification-200.txt](A5/07-modification-200.txt) | PUT avec `If-Match: "1"` | `200`, ETag `"2"`, prénom OmarReleve : la version attendue correspondait. |
| [08-version-perimee-412.txt](A5/08-version-perimee-412.txt) | PUT avec l'ancien ETag `"1"` | `412` : la condition fournie est fausse. Le serveur refuse d'écraser un état plus récent. |
| [09-controle-apres-refus-200.txt](A5/09-controle-apres-refus-200.txt) | GET après le refus | `200`, ETag toujours `"2"` et prénom OmarReleve. Le refus n'a pas modifié l'état observé. |
| [10-annulation-1-204.txt](A5/10-annulation-1-204.txt) | Premier DELETE | `204`, sans corps : annulation traitée. |
| [10-annulation-2-204.txt](A5/10-annulation-2-204.txt) | Second DELETE identique | `204` également dans notre implémentation. |
| [11-etat-annule-200.txt](A5/11-etat-annule-200.txt) | GET après les deux DELETE | `200`, statut ANNULEE, ETag `"3"` : une seule transition de version après l'état `"2"`. |
| [12-secret-incorrect-401.txt](A5/12-secret-incorrect-401.txt) | POST avec secret erroné | `401`, `WWW-Authenticate: Agency realm="hotel"`, corps problem+json. |
| [13-agence-inconnue-401.txt](A5/13-agence-inconnue-401.txt) | POST avec agence inconnue | `401` avec le même challenge : le demandeur n'est pas authentifié. |
| [14-offre-inexistante-404.txt](A5/14-offre-inexistante-404.txt) | POST vers une offre absente | `404`, type `urn:probleme:offre-introuvable`. Différent du `409` d'une offre existante mais occupée. |

### Corps et en-têtes des requêtes

- [01-creation-requete.headers](A5/01-creation-requete.headers) : Content-Type, identifiant d'agence, secret fictif et clé d'idempotence de la création et du rejeu.
- [01-creation-corps.json](A5/01-creation-corps.json) : O3, nom RHANBOURI, prénom Omar.
- [04-corps-different.json](A5/04-corps-different.json) : même offre, nom AUTRE pour provoquer le conflit de clé.
- [06-modification-corps.json](A5/06-modification-corps.json) : nom RHANBOURI et prénom OmarReleve.
- [07-modification-requete.headers](A5/07-modification-requete.headers) : authentification fictive et `If-Match: "1"`, utilisé pour la modification puis le refus de version périmée.
- [14-offre-inexistante-corps.json](A5/14-offre-inexistante-corps.json) : offre OFFRE_INEXISTANTE.

Les secrets `demo-agence1` et `demo-agence2` sont exclusivement des données fictives de démonstration. Aucun secret réel ni donnée de paiement n'est requis pour reproduire ces scénarios.

### Interprétation et limites

L'idempotence de DELETE concerne son effet : répéter l'annulation ne doit pas produire une nouvelle transition métier. Elle n'impose pas que tous les serveurs renvoient le même statut à chaque appel ; notre choix est de rendre 204 aussi pour une réservation déjà annulée et toujours connue.

La clé d'idempotence permet de rejouer une création après une réponse perdue. Une nouvelle clé représente une nouvelle demande. La comparaison d'ETag protège la modification contre une version périmée ; les appels successifs enregistrés démontrent ce refus, sans constituer un test de charge concurrente.

Ces relevés documentent HTTP. Les essais de redémarrage avec conservation de la réservation et de sa clé, ainsi que les parcours CLI et Swing, sont décrits dans le guide global et doivent être montrés dans la vidéo. Ne pas attribuer à ces fichiers une preuve de redémarrage qu'ils ne contiennent pas.
