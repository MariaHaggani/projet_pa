package niveau1;

import java.util.Random;

/**
 * Niveau 1 - Grille 2D tres simple : 0 = case libre, 1 = obstacle.
 */
public class GrilleNV1 {
    public static final int LIGNES = 20;
    public static final int COLS = 20;

    public int[][] cases = new int[LIGNES][COLS];
    public Case depart = new Case(10, 2);
    public Case destination = new Case(10, 17);

    public GrilleNV1() {
        chargerMurEnU();
    }

    public boolean estDansGrille(int r, int c) {
        return r >= 0 && r < LIGNES && c >= 0 && c < COLS;
    }

    /**
     * Place un mur simple en forme de U au demarrage.
     */
    public void chargerMurEnU() {
        vider();
        for (int r = 5; r <= 15; r++) {
            cases[r][11] = 1;
        }
        for (int c = 7; c <= 10; c++) {
            cases[5][c] = 1;
            cases[15][c] = 1;
        }
    }

    /**
     * Genere une carte aleatoire avec obstacles en garantissant qu'un chemin existe.
     */
    public void genererObstaclesAleatoires(Case robotActuel) {
        Random hasard = new Random();
        for (int essai = 0; essai < 25; essai++) {
            vider();
            for (int r = 0; r < LIGNES; r++) {
                for (int c = 0; c < COLS; c++) {
                    boolean protege = (r == depart.ligne && c == depart.col)
                            || (r == destination.ligne && c == destination.col)
                            || (robotActuel != null && r == robotActuel.ligne && c == robotActuel.col);
                    if (!protege && hasard.nextDouble() < 0.24) {
                        cases[r][c] = 1;
                    }
                }
            }
            // Verifie que la destination reste accessible depuis le robot
            Case source = robotActuel != null ? robotActuel : depart;
            if ("trouve".equals(AlgoNV1.bfs(cases, source, destination, 200.0).statut)) {
                return;
            }
        }
        // Secours : si aucun essai n'etait libre, on remet le mur en U
        chargerMurEnU();
    }

    public void vider() {
        for (int r = 0; r < LIGNES; r++) {
            for (int c = 0; c < COLS; c++) {
                cases[r][c] = 0;
            }
        }
    }
}
