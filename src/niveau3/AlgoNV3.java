package niveau3;

import java.util.ArrayList;
import java.util.List;
import niveau1.AlgoNV1;
import niveau1.Case;
import niveau1.Resultat;

/**
 * Niveau 3 - Navigation optimale sous contrainte de temps et comparaison des 3 algorithmes.
 */
public final class AlgoNV3 {

    private AlgoNV3() {}

    /**
     * Calcule le plus court chemin dans la limite tempsMaxMs.
     * Si la limite expire, renvoie un chemin partiel vers la case la plus proche de l'arrivee.
     */
    public static Resultat calculerBorne(String nomAlgo, int[][] grille, Case robot,
                                         Case destination, double tempsMaxMs) {
        return AlgoNV1.executer(nomAlgo, grille, robot, destination, tempsMaxMs);
    }

    /**
     * Compare les 3 algorithmes (Dijkstra, A*, BFS) sur la grille actuelle.
     */
    public static List<Resultat> comparerTroisAlgos(int[][] grille, Case robot,
                                                    Case destination, double tempsMaxMs) {
        List<Resultat> liste = new ArrayList<>();
        liste.add(AlgoNV1.dijkstra(grille, robot, destination, tempsMaxMs));
        liste.add(AlgoNV1.astar(grille, robot, destination, tempsMaxMs));
        liste.add(AlgoNV1.bfs(grille, robot, destination, tempsMaxMs));
        return liste;
    }
}
