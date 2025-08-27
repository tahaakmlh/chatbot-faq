# Chatbot FAQ Assurance – TelegramBotFAQ

Ce projet est un **chatbot Telegram développé en Java**, conçu pour répondre automatiquement aux **questions fréquentes** des clients dans le domaine de l’assurance. L’interface est entièrement basée sur des boutons inline, sans saisie manuelle, et prend en charge deux langues : **français** et **arabe**.

---

## Fonctionnalités principales

| Fonctionnalité               | Description                                                                 |
|-----------------------------|-----------------------------------------------------------------------------|
| Prise en charge multilingue | Tous les messages, menus et options s’adaptent à la langue choisie.         |
| Navigation à boutons        | Interaction uniquement via boutons inline, sans saisie clavier.             |
| Suivi du parcours utilisateur| Masque les options déjà sélectionnées pour éviter les doublons.             |
| Réinitialisation            | Le bouton « Recommencer » réinitialise la session et ramène au choix de langue. |
| Fin de session propre       | Le bouton « Quitter » termine la session et supprime les données associées. |
| Aide contextuelle           | Un bouton « Aide » explique le fonctionnement général du chatbot.           |

---

## Technologies utilisées

- Java 17
- Telegram Bots API (version 6.7.0)
- Maven (gestionnaire de projet)
- Visual Studio Code (environnement de développement)

---

## Structure du projet

```bash
TelegramBotFAQ/
│
├── src/
│   └── main/
│       └── java/
│           ├── Main.java           # Point d’entrée du projet
│           └── FAQBot.java         # Logique complète du bot Telegram
│
├── pom.xml                        # Déclaration des dépendances et plugins Maven
├── .vscode/settings.json          # Configuration de l’environnement de développement
└── README.md                      # Fichier de documentation (présent)
```

---

## Lancer le bot localement

1. Ouvrir un terminal dans le dossier du projet :
   ```bash
   cd TelegramBotFAQ
   ```

2. Compiler et exécuter le projet :
   ```bash
   mvn clean compile exec:java
   ```

3. Le bot devient actif sur Telegram.  
   **Remarque** : remplace `"YOUR_BOT_TOKEN_HERE"` dans le fichier `FAQBot.java` par le token de votre propre bot (voir ci-dessous).

---

## Créer un bot Telegram via BotFather

Pour obtenir un token de bot et l’utiliser avec ce projet :

1. Ouvrez Telegram et cherchez le contact **@BotFather**.
2. Démarrez une conversation avec lui et tapez `/newbot`.
3. Donnez un **nom** à votre bot (visible par les utilisateurs).
4. Donnez un **nom d'utilisateur** unique (terminant par `bot`, par exemple : `MonSuperBot`).
5. BotFather vous renverra un **token d’accès** (à insérer dans `getBotToken()` dans le fichier `FAQBot.java`).
6. Ne partagez jamais ce token publiquement.

---

## Déroulement utilisateur (scénario)

1. Message de bienvenue  
2. Choix de la langue : français ou arabe  
3. Choix du mode : création de compte ou visiteur  
4. Affichage d’un menu de catégories (contrat, paiement, support)  
5. Navigation dans les sous-menus de questions  
6. Boutons disponibles : aide, retour au menu, recommencer, quitter  

---

## Améliorations envisagées

- Ajout de pièces jointes ou visuels (images explicatives)  
- Intégration d’un tableau de bord pour les statistiques d’usage  
- Hébergement cloud (Render, Railway ou autre)  
- Optimisation de l’apparence et des animations  

---

## A propos

Ce projet a été réalisé dans le cadre d’un stage en développement informatique.  
Il a permis de concevoir un bot fonctionnel, multilingue, personnalisable et évolutif, destiné à améliorer le support client dans le secteur assurantiel.

---
