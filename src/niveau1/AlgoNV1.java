package niveau1;

import java.util.*;

/**
 * Niveau 1 - Les 3 algorithmes demandes : BFS, Dijkstra et A*.
 * Code simple, court et lisible avec des tableaux classiques.
 */
public final class AlgoNV1 {

    // 4 directions : haut, bas, gauche, droite
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    private AlgoNV1() {}

    public static int manhattan(int r1, int c1, int r2, int c2) {
        return Math.abs(r1 - r2) + Math.abs(c1 - c2);
    }

    private static List<Case> reconstruire(Case[][] parent, Case depart, Case cible) {
        List<Case> chemin = new ArrayList<>();
        Case courant = cible;
        while (courant != null) {
            chemin.add(courant);
            if (courant.estEgale(depart)) {
                break;
            }
            courant = parent[courant.ligne][courant.col];
        }
        Collections.reverse(chemin);
        if (!chemin.isEmpty() && chemin.get(0).estEgale(depart)) {
            return chemin;
        }
        return new ArrayList<>();
    }

    private static class Noeud {
        int r, c, g, f;
        Noeud(int r, int c, int g, int f) {
            this.r = r;
            this.c = c;
            this.g = g;
            this.f = f;
        }
    }

    /**
     * Parcours en largeur (BFS) avec une file FIFO simple.
     */
    public static Resultat bfs(int[][] grille, Case depart, Case arrivee, double tempsMaxMs) {
        long debut = System.nanoTime();
        int L = grille.length;
        int C = grille[0].length;
        boolean[][] visite = new boolean[L][C];
        Case[][] parent = new Case[L][C];

        if (grille[depart.ligne][depart.col] == 1 || grille[arrivee.ligne][arrivee.col] == 1) {
            return new Resultat("BFS", "impossible", null, visite, 0, 0.0);
        }

        Queue<Case> file = new LinkedList<>();
        file.add(depart);
        visite[depart.ligne][depart.col] = true;

        Case meilleure = depart;
        int nbExplorees = 0;

        while (!file.isEmpty()) {
            // Verifie le budget temps seulement apres avoir explore au moins 1 case
            if (nbExplorees >= 1) {
                double ms = (System.nanoTime() - debut) / 1_000_000.0;
                if (ms >= tempsMaxMs) {
                    return new Resultat("BFS", "timeout", reconstruire(parent, depart, meilleure), visite, nbExplorees, ms);
                }
            }

            Case courant = file.poll();
            nbExplorees++;

            if (manhattan(courant.ligne, courant.col, arrivee.ligne, arrivee.col)
                    < manhattan(meilleure.ligne, meilleure.col, arrivee.ligne, arrivee.col)) {
                meilleure = courant;
            }

            if (courant.estEgale(arrivee)) {
                double finMs = (System.nanoTime() - debut) / 1_000_000.0;
                return new Resultat("BFS", "trouve", reconstruire(parent, depart, arrivee), visite, nbExplorees, finMs);
            }

            for (int k = 0; k < 4; k++) {
                int nr = courant.ligne + DR[k];
                int nc = courant.col + DC[k];
                if (nr >= 0 && nr < L && nc >= 0 && nc < C && grille[nr][nc] == 0 && !visite[nr][nc]) {
                    visite[nr][nc] = true;
                    parent[nr][nc] = courant;
                    file.add(new Case(nr, nc));
                }
            }
        }

        double finMs = (System.nanoTime() - debut) / 1_000_000.0;
        return new Resultat("BFS", "impossible", null, visite, nbExplorees, finMs);
    }

    /**
     * Algorithme de Dijkstra (priorite sur la distance g depuis le robot).
     */
    public static Resultat dijkstra(int[][] grille, Case depart, Case arrivee, double tempsMaxMs) {
        return rechercheAvecCout(grille, depart, arrivee, tempsMaxMs, false);
    }

    /**
     * Algorithme A* (priorite sur f = g + distance de Manhattan).
     */
    public static Resultat astar(int[][] grille, Case depart, Case arrivee, double tempsMaxMs) {
        return rechercheAvecCout(grille, depart, arrivee, tempsMaxMs, true);
    }

    private static Resultat rechercheAvecCout(int[][] grille, Case depart, Case arrivee,
                                              double tempsMaxMs, boolean avecHeuristique) {
        String nom = avecHeuristique ? "A*" : "Dijkstra";
        long debut = System.nanoTime();
        int L = grille.length;
        int C = grille[0].length;
        boolean[][] visite = new boolean[L][C];
        int[][] dist = new int[L][C];
        Case[][] parent = new Case[L][C];

        for (int r = 0; r < L; r++) {
            Arrays.fill(dist[r], Integer.MAX_VALUE);
        }

        if (grille[depart.ligne][depart.col] == 1 || grille[arrivee.ligne][arrivee.col] == 1) {
            return new Resultat(nom, "impossible", null, visite, 0, 0.0);
        }

        PriorityQueue<Noeud> file = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        int h0 = avecHeuristique ? manhattan(depart.ligne, depart.col, arrivee.ligne, arrivee.col) : 0;
        file.add(new Noeud(depart.ligne, depart.col, 0, h0));
        dist[depart.ligne][depart.col] = 0;

        Case meilleure = depart;
        int nbExplorees = 0;

        while (!file.isEmpty()) {
            if (nbExplorees >= 1) {
                double ms = (System.nanoTime() - debut) / 1_000_000.0;
                if (ms >= tempsMaxMs) {
                    return new Resultat(nom, "timeout", reconstruire(parent, depart, meilleure), visite, nbExplorees, ms);
                }
            }

            Noeud courant = file.poll();
            if (visite[courant.r][courant.c]) {
                continue;
            }
            visite[courant.r][courant.c] = true;
            nbExplorees++;

            if (manhattan(courant.r, courant.c, arrivee.ligne, arrivee.col)
                    < manhattan(meilleure.ligne, meilleure.col, arrivee.ligne, arrivee.col)) {
                meilleure = new Case(courant.r, courant.c);
            }

            if (courant.r == arrivee.ligne && courant.c == arrivee.col) {
                double finMs = (System.nanoTime() - debut) / 1_000_000.0;
                return new Resultat(nom, "trouve", reconstruire(parent, depart, arrivee), visite, nbExplorees, finMs);
            }

            for (int k = 0; k < 4; k++) {
                int nr = courant.r + DR[k];
                int nc = courant.c + DC[k];
                if (nr >= 0 && nr < L && nc >= 0 && nc < C && grille[nr][nc] == 0 && !visite[nr][nc]) {
                    int nouveauG = courant.g + 1;
                    if (nouveauG < dist[nr][nc]) {
                        dist[nr][nc] = nouveauG;
                        parent[nr][nc] = new Case(courant.r, courant.c);
                        int h = avecHeuristique ? manhattan(nr, nc, arrivee.ligne, arrivee.col) : 0;
                        file.add(new Noeud(nr, nc, nouveauG, nouveauG + h));
                    }
                }
            }
        }

        double finMs = (System.nanoTime() - debut) / 1_000_000.0;
        return new Resultat(nom, "impossible", null, visite, nbExplorees, finMs);
    }

    public static Resultat executer(String nomAlgo, int[][] grille, Case depart, Case arrivee, double tempsMaxMs) {
        if ("BFS".equals(nomAlgo)) {
            return bfs(grille, depart, arrivee, tempsMaxMs);
        }
        if ("Dijkstra".equals(nomAlgo)) {
            return dijkstra(grille, depart, arrivee, tempsMaxMs);
        }
        return astar(grille, depart, arrivee, tempsMaxMs);
    }
}
