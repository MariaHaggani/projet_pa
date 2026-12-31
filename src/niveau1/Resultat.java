package niveau1;

import java.util.ArrayList;
import java.util.List;

/**
 * Contient le resultat d'un algorithme de recherche de chemin.
 */
public class Resultat {
    public String algorithme;
    public String statut; // "trouve", "timeout", "impossible"
    public List<Case> chemin;
    public boolean[][] explorees;
    public int nbExplorees;
    public int longueur;
    public double tempsMs;

    public Resultat(String algorithme, String statut, List<Case> chemin,
                    boolean[][] explorees, int nbExplorees, double tempsMs) {
        this.algorithme = algorithme;
        this.statut = statut;
        this.chemin = chemin != null ? chemin : new ArrayList<>();
        this.explorees = explorees;
        this.nbExplorees = nbExplorees;
        this.longueur = this.chemin.isEmpty() ? 0 : this.chemin.size() - 1;
        this.tempsMs = tempsMs;
    }
}
