package niveau2;

import commun.StyleUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import niveau1.AlgoNV1;
import niveau1.Case;
import niveau1.GrilleNV1;
import niveau1.Resultat;

/**
 * Niveau 2 - Environnement dynamique en temps reel (ajout/suppression d'obstacles pendant le trajet).
 */
public class FenetreNiveau2 extends JFrame {

    private static final int TAILLE = 23;

    private final GrilleNV1 grille = new GrilleNV1();
    private final Random hasard = new Random();
    private Case robot = grille.depart;
    private List<Case> trace = new ArrayList<>();
    private Resultat resultatActuel;
    private boolean enMarche = false;
    private int compteurAuto = 0;
    private int nbRecalculs = 0;
    private int actionGlisser = -1;
    private int dernierR = -1;
    private int dernierC = -1;

    private final JComboBox<String> comboAlgo = new JComboBox<>(new String[]{"A*", "Dijkstra", "BFS"});
    private final JCheckBox chkAuto = new JCheckBox("Obstacles dynamiques auto", false);
    private final JCheckBox chkExplorees = new JCheckBox("Cases explorées", true);
    private final JSlider sliderVitesse = new JSlider(60, 380, 180);
    private final JButton btnDemarrer = StyleUI.creerBouton("Démarrer", StyleUI.ROBOT, Color.WHITE, StyleUI.ROBOT);

    private final JLabel lblPointStatut = new JLabel("●");
    private final JLabel lblStatut = new JLabel("Statut : Prêt à démarrer.");
    private JLabel lblTempsBas;
    private JLabel lblPasBas;
    private JLabel lblExpBas;
    private JLabel lblRecalcBas;

    private final PanneauGrille panneauGrille = new PanneauGrille();
    private javax.swing.Timer timer;

    public FenetreNiveau2() {
        setTitle("Robot Intelligent — Niveau 2 (Environnement dynamique)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(StyleUI.FOND);
        setLayout(new BorderLayout());
        setResizable(true);

        add(construireHaut(), BorderLayout.NORTH);
        add(construireCentre(), BorderLayout.CENTER);
        add(construireBas(), BorderLayout.SOUTH);

        reinitialiser();
        pack();
        setMinimumSize(getPreferredSize());
        setLocationRelativeTo(null);
    }

    private JPanel construireHaut() {
        JPanel haut = new JPanel();
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.setBackground(StyleUI.FOND);
        haut.add(StyleUI.creerEntete("Navigation intelligente d'un robot", "Thème 2 — Niveau 2"));

        JPanel marge = new JPanel(new BorderLayout());
        marge.setBackground(StyleUI.FOND);
        marge.setBorder(new EmptyBorder(8, 12, 4, 12));

        JPanel barre = new JPanel();
        barre.setLayout(new BoxLayout(barre, BoxLayout.Y_AXIS));
        barre.setBackground(StyleUI.BLANC);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ligne1.setOpaque(false);

        btnDemarrer.addActionListener(e -> demarrerOuPause());
        JButton btnReset = StyleUI.creerBouton("Réinitialiser", StyleUI.BLANC, StyleUI.TEXTE, StyleUI.BORDURE);
        btnReset.addActionListener(e -> reinitialiser());
        JButton btnGen = StyleUI.creerBouton("Générer Carte", StyleUI.LAVANDE, Color.WHITE, StyleUI.LAVANDE);
        btnGen.addActionListener(e -> genererCarte());
        JButton btnEff = StyleUI.creerBouton("Effacer Murs", StyleUI.BLANC, StyleUI.SOUS_TEXTE, StyleUI.BORDURE);
        btnEff.addActionListener(e -> effacerMurs());

        ligne1.add(btnDemarrer);
        ligne1.add(btnReset);
        ligne1.add(btnGen);
        ligne1.add(btnEff);

        chkAuto.setOpaque(false);
        chkAuto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ligne1.add(chkAuto);

        ligne1.add(new JLabel("Vitesse :"));
        sliderVitesse.setOpaque(false);
        sliderVitesse.setPreferredSize(new Dimension(100, 22));
        ligne1.add(sliderVitesse);

        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        ligne2.setOpaque(false);
        ligne2.add(new JLabel("Algorithme :"));
        comboAlgo.addActionListener(e -> calculer(false));
        ligne2.add(comboAlgo);

        chkExplorees.setOpaque(false);
        chkExplorees.addActionListener(e -> panneauGrille.repaint());
        ligne2.add(chkExplorees);

        barre.add(ligne1);
        barre.add(ligne2);
        marge.add(barre, BorderLayout.CENTER);
        haut.add(marge);
        return haut;
    }

    private JPanel construireCentre() {
        JPanel centre = new JPanel(new BorderLayout(0, 4));
        centre.setBackground(StyleUI.FOND);
        centre.setBorder(new EmptyBorder(4, 14, 4, 14));

        JPanel cadre = new JPanel(new BorderLayout());
        cadre.setBackground(new Color(0xF4, 0x72, 0xB6));
        cadre.setBorder(new EmptyBorder(2, 2, 2, 2));
        cadre.add(panneauGrille, BorderLayout.CENTER);

        centre.add(cadre, BorderLayout.CENTER);
        centre.add(StyleUI.creerLegende(), BorderLayout.SOUTH);
        return centre;
    }

    private JPanel construireBas() {
        JPanel marge = new JPanel(new BorderLayout());
        marge.setBackground(StyleUI.FOND);
        marge.setBorder(new EmptyBorder(2, 12, 10, 12));

        JPanel barre = new JPanel();
        barre.setBackground(StyleUI.BLANC);
        barre.setLayout(new BoxLayout(barre, BoxLayout.Y_AXIS));
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                new EmptyBorder(8, 12, 8, 12)));

        JPanel ligneStatut = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        ligneStatut.setOpaque(false);
        lblPointStatut.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatut.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ligneStatut.add(lblPointStatut);
        ligneStatut.add(lblStatut);

        JPanel pilules = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pilules.setOpaque(false);
        lblTempsBas = StyleUI.creerPilule(pilules, "Temps : -", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblPasBas = StyleUI.creerPilule(pilules, "Progression : 0 / 0 pas", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblExpBas = StyleUI.creerPilule(pilules, "Cases explorées : -", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblRecalcBas = StyleUI.creerPilule(pilules, "Recalculs : 0", StyleUI.PILULE_VERT_FOND, StyleUI.PILULE_VERT_BORD, StyleUI.PILULE_VERT_TEXTE);

        barre.add(ligneStatut);
        barre.add(pilules);
        marge.add(barre, BorderLayout.CENTER);
        return marge;
    }

    private void calculer(boolean estRecalcul) {
        String algo = (String) comboAlgo.getSelectedItem();
        resultatActuel = AlgoNV1.executer(algo, grille.cases, robot, grille.destination, 5000.0);
        if (estRecalcul && enMarche) {
            nbRecalculs++;
        }
        majBarreBas();
        panneauGrille.repaint();
    }

    private void majBarreBas() {
        int pasFaits = trace.size() - 1;
        int restants = resultatActuel.longueur;
        int total = pasFaits + restants;

        if (robot.estEgale(grille.destination)) {
            lblPointStatut.setForeground(StyleUI.VERT);
            lblStatut.setForeground(StyleUI.PILULE_VERT_TEXTE);
            lblStatut.setText("Statut : Destination atteinte !");
        } else if ("trouve".equals(resultatActuel.statut)) {
            lblPointStatut.setForeground(StyleUI.VERT);
            lblStatut.setForeground(StyleUI.PILULE_VERT_TEXTE);
            lblStatut.setText(enMarche ? "Statut : Déplacement dynamique en cours..." : "Statut : Chemin trouvé ! Prêt à démarrer.");
        } else {
            lblPointStatut.setForeground(Color.RED);
            lblStatut.setForeground(new Color(0xBE, 0x12, 0x3C));
            lblStatut.setText("Statut : Tous les passages sont bloqués !");
        }

        lblTempsBas.setText(String.format(Locale.US, "Temps %s : %.3f ms", resultatActuel.algorithme, resultatActuel.tempsMs));
        lblPasBas.setText("impossible".equals(resultatActuel.statut)
                ? "Progression : " + pasFaits + " pas (bloqué)"
                : "Progression : " + pasFaits + " / " + total + " pas (" + restants + " restants)");
        lblExpBas.setText("Cases explorées : " + resultatActuel.nbExplorees);
        lblRecalcBas.setText("Recalculs dynamiques : " + nbRecalculs);
    }

    public void demarrerOuPause() {
        if (enMarche) {
            arreter();
            majBarreBas();
        } else {
            if (robot.estEgale(grille.destination)) {
                reinitialiser();
            }
            enMarche = true;
            btnDemarrer.setText("Pause");
            majBarreBas();
            timer = new javax.swing.Timer(sliderVitesse.getValue(), e -> avancer());
            timer.start();
        }
    }

    private void avancer() {
        if (!enMarche) return;
        timer.setDelay(sliderVitesse.getValue());

        if (robot.estEgale(grille.destination)) {
            arreter();
            majBarreBas();
            return;
        }

        if (chkAuto.isSelected()) {
            compteurAuto++;
            if (compteurAuto % 3 == 0) {
                perturberGrille();
            }
        }

        if ("impossible".equals(resultatActuel.statut) || resultatActuel.chemin.size() < 2) {
            majBarreBas();
            panneauGrille.repaint();
            return;
        }

        robot = resultatActuel.chemin.get(1);
        resultatActuel.chemin.remove(0);
        trace.add(robot);

        if (robot.estEgale(grille.destination)) {
            arreter();
        }
        majBarreBas();
        panneauGrille.repaint();
    }

    private void perturberGrille() {
        if (hasard.nextDouble() < 0.65 && resultatActuel.chemin.size() > 3) {
            int idx = 2 + hasard.nextInt(resultatActuel.chemin.size() - 3);
            Case c = resultatActuel.chemin.get(idx);
            // En mode auto, on verifie que cet obstacle ne bloque pas totalement la grille
            grille.cases[c.ligne][c.col] = 1;
            if ("trouve".equals(AlgoNV1.bfs(grille.cases, robot, grille.destination, 200.0).statut)) {
                calculer(true);
            } else {
                grille.cases[c.ligne][c.col] = 0; // On evite de bloquer completement en mode auto
            }
        } else {
            List<Case> murs = new ArrayList<>();
            for (int r = 0; r < GrilleNV1.LIGNES; r++) {
                for (int c = 0; c < GrilleNV1.COLS; c++) {
                    if (grille.cases[r][c] == 1) {
                        murs.add(new Case(r, c));
                    }
                }
            }
            if (!murs.isEmpty()) {
                Case m = murs.get(hasard.nextInt(murs.size()));
                basculerCase(m.ligne, m.col, 0);
            }
        }
    }

    private void basculerCase(int r, int c, int etat) {
        if (!grille.estDansGrille(r, c)) return;
        if ((r == robot.ligne && c == robot.col) || (r == grille.destination.ligne && c == grille.destination.col)) {
            return;
        }
        if (grille.cases[r][c] == etat) return;
        grille.cases[r][c] = etat;

        if (etat == 1) {
            if (AlgoNV2.estCheminBloque(grille.cases, resultatActuel.chemin)) {
                calculer(true);
            } else {
                panneauGrille.repaint();
            }
        } else if ("impossible".equals(resultatActuel.statut)) {
            calculer(true);
        } else {
            panneauGrille.repaint();
        }
    }

    private void arreter() {
        enMarche = false;
        btnDemarrer.setText("Démarrer");
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void reinitialiser() {
        arreter();
        robot = grille.depart;
        trace = new ArrayList<>();
        trace.add(robot);
        nbRecalculs = 0;
        compteurAuto = 0;
        calculer(false);
    }

    private void genererCarte() {
        arreter();
        robot = grille.depart;
        trace = new ArrayList<>();
        trace.add(robot);
        nbRecalculs = 0;
        compteurAuto = 0;
        grille.genererObstaclesAleatoires(robot);
        calculer(false);
    }

    private void effacerMurs() {
        arreter();
        robot = grille.depart;
        trace = new ArrayList<>();
        trace.add(robot);
        nbRecalculs = 0;
        compteurAuto = 0;
        grille.vider();
        calculer(false);
    }

    private class PanneauGrille extends JPanel {
        PanneauGrille() {
            setBackground(StyleUI.FOND);
            setPreferredSize(new Dimension(GrilleNV1.COLS * TAILLE, GrilleNV1.LIGNES * TAILLE));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            MouseAdapter souris = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    Case c = caseDepuisSouris(e);
                    if (c == null) return;
                    dernierR = c.ligne;
                    dernierC = c.col;
                    actionGlisser = (grille.cases[c.ligne][c.col] == 0) ? 1 : 0;
                    basculerCase(c.ligne, c.col, actionGlisser);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (actionGlisser == -1) return;
                    Case c = caseDepuisSouris(e);
                    if (c == null || (c.ligne == dernierR && c.col == dernierC)) return;
                    dernierR = c.ligne;
                    dernierC = c.col;
                    basculerCase(c.ligne, c.col, actionGlisser);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    actionGlisser = -1;
                    dernierR = -1;
                    dernierC = -1;
                }
            };
            addMouseListener(souris);
            addMouseMotionListener(souris);
        }

        private Case caseDepuisSouris(MouseEvent e) {
            int t = tailleCaseActuelle();
            int dx = (getWidth() - GrilleNV1.COLS * t) / 2;
            int dy = (getHeight() - GrilleNV1.LIGNES * t) / 2;
            int x = e.getX() - dx;
            int y = e.getY() - dy;
            if (x < 0 || y < 0) return null;
            int r = y / t;
            int c = x / t;
            return grille.estDansGrille(r, c) ? new Case(r, c) : null;
        }

        private int tailleCaseActuelle() {
            return Math.max(12, Math.min(getWidth() / GrilleNV1.COLS, getHeight() / GrilleNV1.LIGNES));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int t = tailleCaseActuelle();
            int plateauW = GrilleNV1.COLS * t;
            int plateauH = GrilleNV1.LIGNES * t;
            g2.translate((getWidth() - plateauW) / 2, (getHeight() - plateauH) / 2);

            StyleUI.dessinerPlateau(
                    g2, grille.cases,
                    resultatActuel != null ? resultatActuel.explorees : null,
                    chkExplorees.isSelected(),
                    trace,
                    resultatActuel != null ? resultatActuel.chemin : null,
                    false, robot, grille.destination, t);

            if (resultatActuel != null && "impossible".equals(resultatActuel.statut)) {
                StyleUI.dessinerBandeauBloque(g2, plateauW, plateauH);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        StyleUI.activerLookAndFeel();
        SwingUtilities.invokeLater(() -> new FenetreNiveau2().setVisible(true));
    }
}
