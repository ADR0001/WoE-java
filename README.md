# World of Entities (WoE)

World of Entities est un mini RPG tour par tour développé en **Java 8** avec une interface graphique **Swing**.

Le joueur explore une grille générée aléatoirement, choisit une classe de personnage, combat des monstres, ramasse des objets, sauvegarde sa progression et tente de survivre jusqu'à la victoire.

Le projet met l'accent sur une architecture orientée objet claire, avec une séparation entre le moteur de jeu, le modèle du monde, le système de combat, l'IA ennemie, la sauvegarde locale et l'interface Swing.

## Features

- Système de combat tour par tour.
- IA ennemie avec comportements différenciés.
- Riposte probabiliste après une attaque du joueur.
- Dégâts de riposte modulés selon la difficulté.
- Trois niveaux de difficulté : `EASY`, `NORMAL`, `HARD`.
- Interface graphique Swing simple et interactive.
- Grille de jeu avec rendu des entités.
- Génération aléatoire du monde.
- Objets ramassables : potions de soin et épées.
- Sauvegarde et chargement de partie dans un fichier local.
- Journal de jeu affichant les déplacements, combats, ripostes et événements importants.
- Conditions de fin de partie : victoire ou Game Over.

## Project Architecture

Le projet est organisé autour d'une séparation claire entre la logique métier et l'interface utilisateur.

```text
src/main/java/org/centrale/objet/woe
├── model
│   ├── World
│   ├── Entity / Creature
│   ├── Personnage / Archer / Guerrier / Paysan
│   ├── Monstre / Loup / Lapin
│   └── Objet / PotionSoin / Epee
├── service
│   ├── GameEngine
│   ├── GameService
│   ├── CombatService
│   ├── EnemyAI
│   ├── Difficulty / DifficultyConfig
│   └── GameLogger
├── repository
│   ├── WorldRepository
│   └── FileWorldRepository
└── ui
    ├── SwingMain
    └── WorldPanel
```

### Composants principaux

- `GameEngine` : orchestre la boucle de jeu, les tours, les ripostes, la victoire et la défaite.
- `GameService` : sert de façade entre l'interface Swing et le moteur de jeu.
- `World` : représente la grille, le joueur, les PNJ, les monstres, les objets et les règles de déplacement.
- `CombatService` : centralise les attaques normales et les ripostes.
- `EnemyAI` : gère le comportement des monstres pendant le tour ennemi.
- `DifficultyConfig` : centralise les paramètres liés à la difficulté.
- `GameLogger` : collecte les messages du jeu pour les afficher dans le journal.
- `SwingMain` : classe principale et fenêtre Swing de l'application.
- `WorldPanel` : affiche la grille et les entités visibles.
- `FileWorldRepository` : sauvegarde et charge une partie depuis un fichier local.

## Installation

### Prérequis

- Java 8 ou version plus récente.

### Ouvrir dans VS Code

1. Ouvrir ce dossier dans VS Code.
2. Ouvrir la classe principale :

```text
src/main/java/org/centrale/objet/woe/ui/SwingMain.java
```

3. Cliquer sur `Run Java` au-dessus de la méthode `main`.

### Lancer avec les scripts

Sous Windows, le plus simple est d'utiliser le script Batch:

```bat
run.bat
```

Sous Windows PowerShell:

```powershell
.\run.ps1
```

Sous Linux ou macOS :

```bash
bash run.sh
```

### Compilation manuelle

Sous Windows PowerShell :

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName } | Set-Content out/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d out "@out/sources.txt"
java -cp out org.centrale.objet.woe.ui.SwingMain
```

Sous Linux ou macOS :

```bash
mkdir -p out
find src/main/java -name "*.java" > out/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d out @out/sources.txt
java -cp out org.centrale.objet.woe.ui.SwingMain
```

## Gameplay

Le joueur commence dans un monde généré aléatoirement et choisit une classe :

- `Guerrier` : personnage résistant, spécialisé dans le combat rapproché.
- `Archer` : personnage capable d'attaquer à distance avec des flèches.

Chaque action du joueur déclenche un cycle de tour complet :

1. Le joueur se déplace ou attaque.
2. Les objets présents sur la case du joueur sont ramassés automatiquement.
3. Si un monstre attaqué survit et est à portée, il peut tenter une riposte.
4. Le tour des ennemis commence.
5. Les monstres se déplacent, poursuivent, fuient ou attaquent selon leur comportement.
6. Les monstres morts sont retirés de la grille.
7. L'interface et le journal de jeu sont mis à jour.

### Déplacements

Le joueur peut se déplacer dans huit directions avec les boutons de l'interface ou les raccourcis clavier :

- `Z` : haut
- `S` : bas
- `Q` : gauche
- `D` : droite
- `A`, `E`, `W`, `C` : diagonales

### Combat

Le joueur peut attaquer le monstre le plus proche. Si la cible survit et se trouve à portée, elle peut tenter une riposte.

La riposte :

- n'est pas systématique ;
- dépend de la difficulté ;
- inflige moins de dégâts qu'une attaque normale ;
- ne remplace pas le tour ennemi normal.

### Comportement des monstres

- `Loup` : agressif, poursuit le joueur lorsqu'il est proche et attaque au contact.
- `Lapin` : passif, fuit le joueur ou se déplace aléatoirement, et attaque rarement.

### Objets

- `PotionSoin` : restaure des points de vie.
- `Epee` : augmente les dégâts d'attaque.

Les objets ramassés sont retirés de la grille.

### Conditions de fin

- `Victoire` : tous les monstres sont vaincus.
- `Game Over` : le joueur meurt.

Lorsque la partie est terminée, l'interface affiche l'état final et désactive les actions de tour.

## Difficulty Modes

La difficulté est sélectionnée dans l'interface via le curseur de difficulté. Elle est ensuite convertie en mode interne :

| Mode   | Probabilité de riposte | Ratio de dégâts de riposte |
| ------ | ---------------------: | -------------------------: |
| EASY   |                    15% |                        30% |
| NORMAL |                    35% |                        50% |
| HARD   |                    60% |                        75% |

La difficulté influence principalement la dangerosité des ripostes ennemies :

- `EASY` : ripostes rares et peu dangereuses.
- `NORMAL` : ripostes équilibrées.
- `HARD` : ripostes fréquentes et plus puissantes.

## Technologies

- Java 8
- Swing
- Programmation orientée objet
- VS Code
- Sauvegarde locale par fichier

## Classe principale

```text
org.centrale.objet.woe.ui.SwingMain
```
