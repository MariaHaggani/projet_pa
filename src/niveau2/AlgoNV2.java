package niveau2;

import java.util.List;
import niveau1.AlgoNV1;
import niveau1.Case;
import niveau1.Resultat;

/**
 * Niveau 2 - Detection d'obstacle sur le chemin et recalcul automatique.
 */
public final class AlgoNV2 {

    private AlgoNV2() {}

    /**
     * Retourne true si une case du chemin prevu contient maintenant un obstacle (1).
     */
    public static boolean estCheminBloque(int[][] grille, List<Case> chemin) {
        if (chemin == null || chemin.isEmpty()) {
            return true;
        }
        for (Case c : chemin) {
            if (grille[c.ligne][c.col] == 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Recalcule un nouveau chemin depuis la position actuelle du robot si besoin.
     */
    public static Resultat recalculerSiBloque(String nomAlgo, int[][] grille, Case robot,
                                              Case destination, List<Case> cheminActuel) {
        if (!estCheminBloque(grille, cheminActuel)) {
            return null; // Chemin toujours libre : pas besoin de recalculer
        }
        return AlgoNV1.executer(nomAlgo, grille, robot, destination, 5000.0);
    }
}
