package niveau1;

/**
 * Represente simplement une case (ligne, col) dans la grille.
 */
public class Case {
    public final int ligne;
    public final int col;

    public Case(int ligne, int col) {
        this.ligne = ligne;
        this.col = col;
    }

    public boolean estEgale(Case autre) {
        return autre != null && this.ligne == autre.ligne && this.col == autre.col;
    }

    @Override
    public String toString() {
        return "(" + ligne + ", " + col + ")";
    }
}
