# Navigation Intelligente d'un Robot — Thème 2 (Niveaux 1, 2 et 3)

**Binôme :** HAGGANI Maria & HECHMI Khoukha  
**Module :** Algorithmique Avancée — Master 1 (Université Abderrahmane Mira de Béjaïa)  
**Langage :** Java (Swing, sans bibliothèque externe)

---

## Structure du projet

```text
PROJETPANVPARNV/
├── NavigationRobot.exe                 # Exécutable Windows autonome
├── dist/
│   └── NavigationRobotTheme2.jar       # Archive JAR exécutable
├── rapport/
│   └── Rapport_Theme2_Niveau3.pdf      # Rapport technique (format PDF)
├── src/
│   ├── app/Main.java                   # Menu d'accueil (accès Niveau 1, 2, 3)
│   ├── commun/StyleUI.java             # Thème pastel, composants arrondis et tracé grille
│   ├── niveau1/                        # Niveau 1 : grille statique, A*, Dijkstra, BFS
│   ├── niveau2/                        # Niveau 2 : obstacles dynamiques et recalcul
│   └── niveau3/                        # Niveau 3 : contrainte de temps, raccourcis et comparaison
├── .gitignore
└── README.md
```

---

## Exécution rapide

- **Dans Apache NetBeans :** `File → Open Project...` → sélectionner `PROJETPANVPARNV`, puis appuyer sur **F6** (`Run`).
- **Sous Windows (sans IDE) :** double-cliquer sur `NavigationRobot.exe` ou exécuter :
  ```powershell
  java -jar dist/NavigationRobotTheme2.jar
  ```

- **Compilation manuelle depuis `src/` :**
  ```powershell
  New-Item -ItemType Directory -Force out | Out-Null
  javac --release 8 -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
  java -cp out app.Main
  ```
