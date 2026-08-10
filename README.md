# ESPSomfy Remote (Android)

Petite appli Android native (Kotlin + Jetpack Compose) pour piloter un
contrôleur ESPSomfy-RTS via son API REST locale (port 8081 par défaut).

## Fonctionnalités

- Écran de réglages : IP + port du contrôleur, sauvegardés sur le téléphone
- Liste des volets avec position en %, curseur pour cibler une position,
  et boutons Ouvrir / Ma position (stop) / Fermer — comme la télécommande physique
- Liste des groupes avec les mêmes commandes
- Rafraîchissement automatique toutes les 4 secondes
- Fonctionne en HTTP simple (pas de HTTPS), comme le contrôleur lui-même

Cette version part du principe que ton ESPSomfy-RTS est en accès libre
(sans PIN ni identifiant). Si tu actives un jour cette protection, il
faudra ajouter l'appel à `GET/POST /login` (documenté dans le wiki du
projet) pour récupérer un `apiKey` à joindre aux requêtes protégées.

## Compiler l'application SANS Android Studio (build dans le cloud)

Ce projet inclut un workflow GitHub Actions (`.github/workflows/build.yml`)
qui compile l'APK sur les serveurs de GitHub. Ta machine n'a besoin que
d'envoyer le code — aucun SDK Android, aucun Gradle, aucune compilation
locale.

### Étape 1 — Créer le dépôt sur GitHub

1. Crée un compte gratuit sur [github.com](https://github.com) si tu n'en as
   pas déjà un
2. Clique sur **New repository** (bouton "+" en haut à droite), donne-lui
   un nom (ex. `esp-somfy-remote`), laisse-le en **Private** ou **Public**
   comme tu préfères, puis **Create repository**

### Étape 2 — Envoyer le code

**Option A — sans terminal, juste le navigateur :**
Sur la page du nouveau dépôt vide, clique sur *"uploading an existing
file"*, puis fais glisser directement le dossier `ESPSomfyRemote` décompressé
dans la zone de dépôt (glisser le dossier, pas juste les fichiers, pour
garder l'arborescence). Valide avec **Commit changes**.

**Option B — avec git (plus rapide si tu es à l'aise) :**
antiX étant basé sur Debian, `git` s'installe très légèrement :
```bash
sudo apt install git
cd ESPSomfyRemote
git init
git add .
git commit -m "Premier envoi"
git branch -M main
git remote add origin https://github.com/<ton-utilisateur>/<ton-depot>.git
git push -u origin main
```

### Étape 3 — Récupérer l'APK compilé

1. Sur GitHub, va dans l'onglet **Actions** de ton dépôt
2. Le workflow "Build APK" démarre automatiquement après le push (2 à 5
   minutes environ). Clique dessus pour suivre la progression
3. Une fois terminé (coche verte), descends jusqu'à **Artifacts** en bas
   de la page et télécharge `ESPSomfyRemote-debug-apk` (un .zip contenant
   le .apk)
4. Transfère ce .apk sur ton téléphone (câble USB, ou directement depuis
   le navigateur du téléphone si tu es connecté à ton compte GitHub), puis
   ouvre-le avec un gestionnaire de fichiers pour l'installer — Android te
   demandera d'autoriser l'installation depuis cette source la première fois

### Pour rebuilder après une modification

Renvoie simplement les fichiers modifiés (`git add . && git commit -m "..."
&& git push`, ou ré-upload via le navigateur) : le workflow se relance tout
seul à chaque push sur `main`. Tu peux aussi le relancer manuellement depuis
l'onglet Actions ("Run workflow").

## Note importante

Ce projet a été généré sans pouvoir être compilé ni testé dans mon
environnement (pas d'accès réseau ni de SDK Android). L'architecture et
les appels à l'API REST sont fidèles à la documentation officielle du
projet (github.com/rstrouse/ESPSomfy-RTS/wiki/Integrations), mais il est
possible qu'une petite erreur de compilation apparaisse au premier build
GitHub Actions — copie-moi le message d'erreur affiché dans l'onglet
Actions (bouton "..." > "View logs" sur l'étape en échec) et je corrigerai
directement les fichiers concernés.

## Où trouver l'IP de ton ESPSomfy-RTS

Dans l'interface web du contrôleur (`http://<ip>/`), section réseau — ou
directement dans l'admin de ta box / routeur (liste des appareils connectés).
