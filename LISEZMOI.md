# Bulle Réponse

Une bulle flottante pour Android. Elle apparaît dans l'appli X. Quand tu la touches, elle lit le post affiché, demande une réponse à Claude et l'insère dans le champ de réponse. **C'est toi qui appuies sur « Répondre »** : l'appli ne publie jamais seule, ce qui reste dans les règles de X.

## 1. Choisir le mode

- **Sans clé API (par défaut)** : la bulle passe par l'**appli Claude** installée sur le téléphone, avec ton abonnement.
  1. Dans X, appuie sur « Répondre », puis touche la bulle.
  2. Claude s'ouvre avec la demande prête : envoie-la.
  3. Copie la réponse et reviens dans X.
  4. Fais un **appui long** sur la bulle : la réponse se colle dans le champ.
- **Avec une clé API (facultatif)** : la réponse s'insère directement, sans quitter X.

Pour obtenir une clé API :

1. Va sur console.anthropic.com, crée un compte et ajoute quelques euros de crédit.
2. Dans **API Keys**, crée une clé (elle commence par `sk-ant-`) et garde-la de côté.

Chaque réponse coûte une fraction de centime. Haiku est le modèle le moins cher.

## 2. Construire l'APK (sans rien installer, via GitHub)

1. Crée un dépôt **privé** sur github.com.
2. Ajoute tous les fichiers de ce dossier avec **Add file → Upload files**, en gardant l'arborescence. Le dossier `.github` est indispensable.
3. Ouvre l'onglet **Actions**. La compilation « Construire l'APK » se lance toute seule et dure environ 3 minutes.
4. Ouvre la compilation terminée et télécharge l'artefact **BulleReponse-apk**. C'est un zip qui contient `app-debug.apk`.

Autre option : ouvre le dossier dans Android Studio, puis **Build → Build APK(s)**.

## 3. Installer sur le téléphone

1. Copie `app-debug.apk` sur le téléphone et ouvre-le. Autorise l'installation depuis cette source si Android te le demande.
2. Ouvre **Bulle Réponse**, règle tes consignes de ton (et ta clé API si tu en as une), puis appuie sur **Enregistrer**.
3. Appuie sur **Activer la bulle**. Dans Accessibilité, va dans *Applis téléchargées → Bulle Réponse (X)* et active-la.

**Android 13 ou plus récent** : si l'option est grisée (« Paramètre restreint »), va dans *Paramètres → Applis → Bulle Réponse*, touche le menu **⋮** en haut à droite, choisis **Autoriser les paramètres restreints**, puis recommence l'étape 3.

## 4. Utilisation

- Ouvre X, appuie sur **Répondre** sous un post, puis touche la bulle ✨ : la réponse s'insère dans le champ.
- Pour orienter la réponse, tape d'abord une idée dans le champ (ex. « pas d'accord, trop cher »). La bulle la transforme en vraie réponse.
- Touche la bulle à nouveau pour obtenir une autre version.
- Fais glisser la bulle pour la déplacer.
- Si tu touches la bulle sans avoir ouvert le champ de réponse, la réponse est copiée : colle-la ensuite.

## Confidentialité

- La clé API reste sur le téléphone.
- Le texte de l'écran est lu et envoyé à l'API d'Anthropic **uniquement quand tu touches la bulle**, et uniquement dans l'appli X.
- Le service d'accessibilité reçoit les changements d'appli pour savoir quand afficher la bulle, mais il ne lit le contenu d'aucune autre appli.

## Si ça ne marche pas

- **« Je ne vois pas l'appli X »** : l'appli X a peut-être un autre identifiant sur ton téléphone. Modifie `X_PACKAGE` dans `BubbleService.java`.
- **La réponse est copiée au lieu d'être insérée** : X a changé son champ de saisie. Colle simplement la réponse.
- **Erreur 401** : la clé API est incorrecte.
