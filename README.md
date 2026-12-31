# Navigation Intelligente d'un Robot — Thème 2 (Niveaux 1, 2 et 3)

Mini-projet d'**Algorithmique Avancée** (Master 1 — ASR / GL, Université de Béjaïa) réalisé par **HAGGANI Maria** et **HECHMI Khoukha** en **Java (Swing)** sous **Apache NetBeans**.

## Arborescence du projet (organisée par niveaux)

```
PROJETPANVPARNV/
├── NavigationRobot.exe              # Exécutable Windows (double-clic pour lancer)
├── dist/
│   └── NavigationRobotTheme2.jar    # Archive Java exécutable
├── src/
│   ├── app/
│   │   └── Main.java                # Menu d'accueil (Niveau 1, Niveau 2, Niveau 3)
│   ├── commun/
│   │   └── StyleUI.java             # Couleurs pastel, boutons et dessin du plateau
│   ├── niveau1/                     # Niveau 1 : Navigation de base (obstacles fixes)
│   │   ├── Case.java
│   │   ├── Resultat.java
│   │   ├── GrilleNV1.java
│   │   ├── AlgoNV1.java             # A*, Dijkstra et BFS
│   │   └── FenetreNiveau1.java
│   ├── niveau2/                     # Niveau 2 : Environnement dynamique en temps réel
│   │   ├── AlgoNV2.java             # Détection de blocage et recalcul
│   │   └── FenetreNiveau2.java
│   └── niveau3/                     # Niveau 3 : Optimisation sous contrainte de temps
│       ├── AlgoNV3.java             # Temps borné + comparaison Dijkstra / A* / BFS
│       └── FenetreNiveau3.java
├── rapport/
│   ├── Rapport_Theme2_Niveau3.pdf   # Rapport complet (page de garde + 3 pages)
│   └── Rapport_Theme2_Niveau3.docx  # Version Word modifiable
├── nbproject/project.xml            # Configuration Apache NetBeans
├── build.xml                        # Script de compilation Ant
└── manifest.mf
```

## Lancer le projet

- **Sur Windows (le plus simple)** : double-cliquer sur `NavigationRobot.exe`.
- **Dans Apache NetBeans** : `File` → `Open Project...` → sélectionner ce dossier → appuyer sur **F6**.
- **En ligne de commande** :
  ```bash
  java -jar dist/NavigationRobotTheme2.jar
  ```
