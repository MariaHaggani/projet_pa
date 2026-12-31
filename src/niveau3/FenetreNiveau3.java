package niveau3;

import commun.StyleUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import niveau1.AlgoNV1;
import niveau1.Case;
import niveau1.GrilleNV1;
import niveau1.Resultat;
import niveau2.AlgoNV2;

/**
 * Niveau 3 - Interface simple, fluide et redimensionnable :
 * - En haut : barre de manipulation
 * - A droite : panneau de comparaison (Dijkstra / A* / BFS)
 * - Au centre : grille 20x20 + bandeau d'alerte si bloquee
 * - En bas : statut + pilules de performance
 */
public class FenetreNiveau3 extends JFrame {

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

    // Controles du haut
    private final JButton btnDemarrer = StyleUI.creerBouton("Démarrer", StyleUI.ROBOT, Color.WHITE, StyleUI.ROBOT);
    private final JComboBox<String> comboAlgo = new JComboBox<>(new String[]{"A*", "Dijkstra", "BFS"});
    private final JTextField champTempsMax = new JTextField("50", 5);
    private final JCheckBox chkAuto = new JCheckBox("Obstacles dynamiques auto", false);
    private final JCheckBox chkExplorees = new JCheckBox("Cases explorées", true);
    private final JSlider sliderVitesse = new JSlider(60, 380, 170);

    // Panneau comparaison a droite
    private final JLabel lblSousTitreComp = new JLabel("Budget temps : 50 ms");
    private final Map<String, CarteComparaison> cartesComp = new LinkedHashMap<>();
    private final JTextArea txtResumeComp = new JTextArea(" ");

    // Barre du bas
    private final JLabel lblPointStatut = new JLabel("●");
    private final JLabel lblStatut = new JLabel("Statut : Prêt à démarrer.");
    private JLabel lblTempsBas;
    private JLabel lblPasBas;
    private JLabel lblExpBas;
    private JLabel lblGarantieBas;

    private final PanneauGrille panneauGrille = new PanneauGrille();
    private javax.swing.Timer timer;

    public FenetreNiveau3() {
        setTitle("Robot Intelligent — Thème 2 (Niveau 3)");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(StyleUI.FOND);
        setLayout(new BorderLayout());
        setResizable(true);

        add(construireHaut(), BorderLayout.NORTH);
        add(construireCorps(), BorderLayout.CENTER);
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
        haut.add(StyleUI.creerEntete("Navigation intelligente d'un robot", "Thème 2 — Niveau 3"));

        JPanel marge = new JPanel(new BorderLayout());
        marge.setBackground(StyleUI.FOND);
        marge.setBorder(new EmptyBorder(8, 12, 4, 12));

        JPanel barre = new JPanel();
        barre.setLayout(new BoxLayout(barre, BoxLayout.Y_AXIS));
        barre.setBackground(StyleUI.BLANC);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        // Ligne 1 : Boutons de manipulation + Obstacles auto + Vitesse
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
        chkAuto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkAuto.setForeground(StyleUI.TEXTE);
        ligne1.add(chkAuto);

        JLabel lblVit = new JLabel("Vitesse :");
        lblVit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblVit.setForeground(StyleUI.TEXTE);
        ligne1.add(lblVit);

        sliderVitesse.setOpaque(false);
        sliderVitesse.setPreferredSize(new Dimension(110, 22));
        ligne1.add(sliderVitesse);

        // Ligne 2 : Algorithme, Temps max (ms), Cases explorees
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ligne2.setOpaque(false);

        JLabel lblAlg = new JLabel("Algorithme :");
        lblAlg.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAlg.setForeground(StyleUI.SOUS_TEXTE);
        ligne2.add(lblAlg);

        comboAlgo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        comboAlgo.addActionListener(e -> calculer(false, true));
        ligne2.add(comboAlgo);

        JLabel lblTmax = new JLabel("Temps max (ms) :");
        lblTmax.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTmax.setForeground(StyleUI.SOUS_TEXTE);
        ligne2.add(lblTmax);

        champTempsMax.setHorizontalAlignment(JTextField.CENTER);
        champTempsMax.setFont(new Font("Segoe UI", Font.BOLD, 13));
        champTempsMax.addActionListener(e -> calculer(false, true));
        ligne2.add(champTempsMax);

        JButton btnCalc = StyleUI.creerBouton("Calculer", StyleUI.ROSE_VIF, Color.WHITE, StyleUI.ROSE_VIF);
        btnCalc.addActionListener(e -> calculer(false, true));
        ligne2.add(btnCalc);

        chkExplorees.setOpaque(false);
        chkExplorees.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkExplorees.addActionListener(e -> panneauGrille.repaint());
        ligne2.add(chkExplorees);

        barre.add(ligne1);
        barre.add(ligne2);
        marge.add(barre, BorderLayout.CENTER);
        haut.add(marge);
        return haut;
    }

    private JPanel construireCorps() {
        JPanel corps = new JPanel(new BorderLayout(14, 0));
        corps.setBackground(StyleUI.FOND);
        corps.setBorder(new EmptyBorder(4, 12, 4, 12));

        JPanel gauche = new JPanel(new BorderLayout(0, 4));
        gauche.setBackground(StyleUI.FOND);

        JPanel cadre = new JPanel(new BorderLayout());
        cadre.setBackground(new Color(0xF4, 0x72, 0xB6));
        cadre.setBorder(new EmptyBorder(2, 2, 2, 2));
        cadre.add(panneauGrille, BorderLayout.CENTER);

        gauche.add(cadre, BorderLayout.CENTER);
        gauche.add(StyleUI.creerLegende(), BorderLayout.SOUTH);
        corps.add(gauche, BorderLayout.CENTER);

        corps.add(construirePanneauComparaison(), BorderLayout.EAST);
        return corps;
    }

    private JPanel construirePanneauComparaison() {
        JPanel droite = new JPanel();
        droite.setBackground(StyleUI.BLANC);
        droite.setLayout(new BoxLayout(droite, BoxLayout.Y_AXIS));
        droite.setPreferredSize(new Dimension(335, 480));
        droite.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel titre = new JLabel("Comparaison des algorithmes");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titre.setForeground(StyleUI.OBSTACLE);
        titre.setAlignmentX(Component.LEFT_ALIGNMENT);
        titre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        droite.add(titre);

        lblSousTitreComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSousTitreComp.setForeground(StyleUI.SOUS_TEXTE);
        lblSousTitreComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSousTitreComp.setBorder(new EmptyBorder(2, 0, 8, 0));
        droite.add(lblSousTitreComp);

        JButton btnComp = StyleUI.creerBouton("Comparer (3 algos)", StyleUI.OBSTACLE, Color.WHITE, StyleUI.OBSTACLE);
        btnComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnComp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnComp.addActionListener(e -> actualiserComparaison());
        droite.add(btnComp);
        droite.add(Box.createVerticalStrut(10));

        String[] algos = {"Dijkstra", "A*", "BFS"};
        Color[] couleurs = {StyleUI.LAVANDE, StyleUI.ROSE_VIF, StyleUI.VERT};

        for (int i = 0; i < algos.length; i++) {
            CarteComparaison carte = new CarteComparaison(algos[i], couleurs[i]);
            cartesComp.put(algos[i], carte);
            droite.add(carte);
            droite.add(Box.createVerticalStrut(8));
        }

        // JTextArea sans HTML pour eviter tout scintillement ou recalcul de fenetre
        txtResumeComp.setEditable(false);
        txtResumeComp.setFocusable(false);
        txtResumeComp.setLineWrap(true);
        txtResumeComp.setWrapStyleWord(true);
        txtResumeComp.setBackground(new Color(0xF3, 0xE8, 0xFF));
        txtResumeComp.setForeground(StyleUI.OBSTACLE);
        txtResumeComp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtResumeComp.setBorder(new EmptyBorder(7, 9, 7, 9));
        txtResumeComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtResumeComp.setPreferredSize(new Dimension(305, 52));
        txtResumeComp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        droite.add(txtResumeComp);

        return droite;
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
        lblPointStatut.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblStatut.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ligneStatut.add(lblPointStatut);
        ligneStatut.add(lblStatut);

        JPanel pilules = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pilules.setOpaque(false);
        lblTempsBas = StyleUI.creerPilule(pilules, "Temps : -", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblPasBas = StyleUI.creerPilule(pilules, "Progression : 0 / 0 pas", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblExpBas = StyleUI.creerPilule(pilules, "Cases explorées : -", StyleUI.PILULE_ROSE, StyleUI.BORDURE, StyleUI.TEXTE);
        lblGarantieBas = StyleUI.creerPilule(
                pilules, "Garantie temps borné : Respecté", StyleUI.PILULE_VERT_FOND, StyleUI.PILULE_VERT_BORD, StyleUI.PILULE_VERT_TEXTE);

        barre.add(ligneStatut);
        barre.add(pilules);
        marge.add(barre, BorderLayout.CENTER);
        return marge;
    }

    private double lireTempsMax() {
        try {
            double t = Double.parseDouble(champTempsMax.getText().trim().replace(",", "."));
            return t > 0 ? t : 50.0;
        } catch (NumberFormatException e) {
            return 50.0;
        }
    }

    public void calculer(boolean estRecalcul, boolean rafraichirComp) {
        String algo = (String) comboAlgo.getSelectedItem();
        double tmax = lireTempsMax();
        resultatActuel = AlgoNV3.calculerBorne(algo, grille.cases, robot, grille.destination, tmax);
        if (estRecalcul && enMarche) {
            nbRecalculs++;
        }
        majBarreBas();
        if (rafraichirComp) {
            actualiserComparaison();
        }
        panneauGrille.repaint();
    }

    public void actualiserComparaison() {
        double tmax = lireTempsMax();
        lblSousTitreComp.setText(String.format(Locale.US, "Depuis la position du robot (budget : %.2f ms)", tmax));

        List<Resultat> liste = AlgoNV3.comparerTroisAlgos(grille.cases, robot, grille.destination, tmax);
        int maxExp = 1;
        for (Resultat r : liste) {
            if (r.nbExplorees > maxExp) {
                maxExp = r.nbExplorees;
            }
        }

        Resultat meilleur = null;
        int expDijkstra = 0;
        for (Resultat r : liste) {
            if ("Dijkstra".equals(r.algorithme)) {
                expDijkstra = r.nbExplorees;
            }
            if ("trouve".equals(r.statut) && (meilleur == null || r.nbExplorees < meilleur.nbExplorees)) {
                meilleur = r;
            }
            CarteComparaison carte = cartesComp.get(r.algorithme);
            if (carte != null) {
                carte.mettreAJour(r, maxExp);
            }
        }

        if (meilleur != null && expDijkstra > 0 && !"Dijkstra".equals(meilleur.algorithme)) {
            double gain = ((expDijkstra - meilleur.nbExplorees) * 100.0) / expDijkstra;
            txtResumeComp.setText(String.format(Locale.US,
                    "Plus efficace : %s (%d cases, soit %.0f%% moins que Dijkstra)",
                    meilleur.algorithme, meilleur.nbExplorees, gain));
        } else if (meilleur != null) {
            txtResumeComp.setText("Meilleur ici : " + meilleur.algorithme + " (" + meilleur.nbExplorees + " cases)");
        } else {
            txtResumeComp.setText("Aucun chemin complet trouvé dans ce budget de temps.");
        }
    }

    private void majBarreBas() {
        double tmax = lireTempsMax();
        int pasFaits = trace.size() - 1;
        int restants = resultatActuel.longueur;
        int total = pasFaits + restants;

        if (robot.estEgale(grille.destination)) {
            lblPointStatut.setForeground(StyleUI.VERT);
            lblStatut.setForeground(StyleUI.PILULE_VERT_TEXTE);
            lblStatut.setText("Statut : Destination atteinte avec succès !");
        } else if ("trouve".equals(resultatActuel.statut)) {
            lblPointStatut.setForeground(StyleUI.VERT);
            lblStatut.setForeground(StyleUI.PILULE_VERT_TEXTE);
            lblStatut.setText(enMarche ? "Statut : Déplacement en cours..." : "Statut : Chemin optimal trouvé ! Prêt à démarrer.");
        } else if ("timeout".equals(resultatActuel.statut)) {
            lblPointStatut.setForeground(StyleUI.ORANGE);
            lblStatut.setForeground(StyleUI.PILULE_ALERTE_TEXTE);
            lblStatut.setText("Statut : Temps max atteint — suivi d'un chemin partiel.");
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

        if ("timeout".equals(resultatActuel.statut)) {
            lblGarantieBas.setText(String.format(Locale.US, "Temps borné : Coupure à %.2f ms • Recalculs : %d", tmax, nbRecalculs));
            StyleUI.majCouleurPilule(lblGarantieBas, StyleUI.PILULE_ALERTE_FOND, StyleUI.PILULE_ALERTE_BORD, StyleUI.PILULE_ALERTE_TEXTE);
        } else {
            lblGarantieBas.setText(String.format(Locale.US, "Garantie temps borné : Respecté (< %.2f ms) • Recalculs : %d", tmax, nbRecalculs));
            StyleUI.majCouleurPilule(lblGarantieBas, StyleUI.PILULE_VERT_FOND, StyleUI.PILULE_VERT_BORD, StyleUI.PILULE_VERT_TEXTE);
        }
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

        if (resultatActuel.chemin.size() < 2) {
            if ("timeout".equals(resultatActuel.statut)) {
                calculer(true, false);
                // Si le budget est tellement petit que le chemin partiel fait 0 pas, on met en pause proprement
                if (resultatActuel.chemin.size() < 2) {
                    arreter();
                    lblStatut.setText("Statut : Budget temps trop court pour avancer — augmentez Temps max.");
                    return;
                }
            } else {
                majBarreBas();
                panneauGrille.repaint();
                return;
            }
        }

        robot = resultatActuel.chemin.get(1);
        resultatActuel.chemin.remove(0);
        trace.add(robot);

        if (robot.estEgale(grille.destination)) {
            arreter();
            actualiserComparaison();
        }
        majBarreBas();
        panneauGrille.repaint();
    }

    private void perturberGrille() {
        if (hasard.nextDouble() < 0.65 && resultatActuel.chemin.size() > 3) {
            int idx = 2 + hasard.nextInt(resultatActuel.chemin.size() - 3);
            Case c = resultatActuel.chemin.get(idx);
            // Evite de bloquer totalement la grille pendant la demo auto
            grille.cases[c.ligne][c.col] = 1;
            if ("trouve".equals(AlgoNV1.bfs(grille.cases, robot, grille.destination, 200.0).statut)) {
                calculer(true, true);
            } else {
                grille.cases[c.ligne][c.col] = 0;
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
                basculerCase(m.ligne, m.col, 0, true);
            }
        }
    }

    private void basculerCase(int r, int c, int etat, boolean rafraichirComp) {
        if (!grille.estDansGrille(r, c)) return;
        if ((r == robot.ligne && c == robot.col) || (r == grille.destination.ligne && c == grille.destination.col)) {
            return;
        }
        if (grille.cases[r][c] == etat) return;
        grille.cases[r][c] = etat;

        if (etat == 1) {
            if (AlgoNV2.estCheminBloque(grille.cases, resultatActuel.chemin)) {
                calculer(true, rafraichirComp);
            } else {
                if (rafraichirComp) {
                    actualiserComparaison();
                }
                panneauGrille.repaint();
            }
        } else {
            calculer(true, rafraichirComp);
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
        calculer(false, true);
    }

    private void genererCarte() {
        arreter();
        robot = grille.depart;
        trace = new ArrayList<>();
        trace.add(robot);
        nbRecalculs = 0;
        compteurAuto = 0;
        grille.genererObstaclesAleatoires(robot);
        calculer(false, true);
    }

    private void effacerMurs() {
        arreter();
        robot = grille.depart;
        trace = new ArrayList<>();
        trace.add(robot);
        nbRecalculs = 0;
        compteurAuto = 0;
        grille.vider();
        calculer(false, true);
    }

    private static class CarteComparaison extends JPanel {
        private final JLabel lblEtat = new JLabel("-");
        private final JLabel lblDetails = new JLabel("Longueur : -  |  Temps : -");
        private final JLabel lblExplorees = new JLabel("Cases explorées : -");
        private double ratio = 0.0;

        CarteComparaison(String nom, Color couleurBarre) {
            setBackground(StyleUI.PILULE_ROSE);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

            JPanel haut = new JPanel(new BorderLayout());
            haut.setOpaque(false);
            haut.setAlignmentX(Component.LEFT_ALIGNMENT);
            JLabel lblNom = new JLabel(nom);
            lblNom.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblNom.setForeground(StyleUI.TEXTE);
            lblEtat.setFont(new Font("Segoe UI", Font.BOLD, 12));
            haut.add(lblNom, BorderLayout.WEST);
            haut.add(lblEtat, BorderLayout.EAST);

            lblDetails.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblDetails.setForeground(StyleUI.TEXTE);
            lblDetails.setBorder(new EmptyBorder(3, 0, 4, 0));
            lblDetails.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel barre = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(StyleUI.BLANC);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(couleurBarre);
                    int w = Math.max(4, (int) (getWidth() * ratio));
                    g.fillRect(0, 0, w, getHeight());
                    g.setColor(StyleUI.BORDURE);
                    g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                }
            };
            barre.setAlignmentX(Component.LEFT_ALIGNMENT);
            barre.setPreferredSize(new Dimension(240, 9));
            barre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));

            lblExplorees.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblExplorees.setForeground(StyleUI.SOUS_TEXTE);
            lblExplorees.setBorder(new EmptyBorder(4, 0, 0, 0));
            lblExplorees.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(haut);
            add(lblDetails);
            add(barre);
            add(lblExplorees);
        }

        void mettreAJour(Resultat r, int maxExplorees) {
            if ("trouve".equals(r.statut)) {
                lblEtat.setText("Optimal");
                lblEtat.setForeground(StyleUI.VERT);
            } else if ("timeout".equals(r.statut)) {
                lblEtat.setText("Partiel");
                lblEtat.setForeground(StyleUI.ORANGE);
            } else {
                lblEtat.setText("Bloqué");
                lblEtat.setForeground(Color.RED);
            }

            String longTxt = r.chemin.isEmpty() ? "-" : r.longueur + " pas";
            lblDetails.setText(String.format(Locale.US, "Longueur : %s   |   Temps : %.3f ms", longTxt, r.tempsMs));
            lblExplorees.setText("Cases explorées : " + r.nbExplorees);
            this.ratio = maxExplorees > 0 ? Math.min(1.0, (double) r.nbExplorees / maxExplorees) : 0.0;
            repaint();
        }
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
                    basculerCase(c.ligne, c.col, actionGlisser, false);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (actionGlisser == -1) return;
                    Case c = caseDepuisSouris(e);
                    if (c == null || (c.ligne == dernierR && c.col == dernierC)) return;
                    dernierR = c.ligne;
                    dernierC = c.col;
                    basculerCase(c.ligne, c.col, actionGlisser, false);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (actionGlisser != -1) {
                        actualiserComparaison();
                    }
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
                    resultatActuel != null && "timeout".equals(resultatActuel.statut),
                    robot, grille.destination, t);

            if (resultatActuel != null && "impossible".equals(resultatActuel.statut)) {
                StyleUI.dessinerBandeauBloque(g2, plateauW, plateauH);
            }
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        StyleUI.activerLookAndFeel();
        SwingUtilities.invokeLater(() -> new FenetreNiveau3().setVisible(true));
    }
}
