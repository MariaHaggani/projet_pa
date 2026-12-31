package app;

import commun.StyleUI;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import niveau1.FenetreNiveau1;
import niveau2.FenetreNiveau2;
import niveau3.FenetreNiveau3;

/**
 * Menu principal simple et accueillant permettant d'ouvrir le Niveau 1, 2 ou 3.
 */
public class Main extends JFrame {

    public Main() {
        setTitle("Navigation Intelligente d'un Robot — Thème 2 (Java)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(StyleUI.FOND);
        setLayout(new BorderLayout());
        setResizable(true);
        setMinimumSize(new Dimension(760, 320));

        add(StyleUI.creerEntete("Navigation intelligente d'un robot", "Thème 2 • Master 1"), BorderLayout.NORTH);

        JPanel cartes = new JPanel(new GridLayout(1, 3, 14, 0));
        cartes.setBackground(StyleUI.FOND);
        cartes.setBorder(new EmptyBorder(20, 20, 20, 20));

        cartes.add(creerCarte(
                "Niveau 1 — Facile",
                "Navigation de base",
                "• Grille 20x20 avec obstacles fixes\n• Algorithmes : A*, Dijkstra, BFS\n• Ligne continue robot → destination\n• Alerte visuelle si passage bloqué",
                "Ouvrir le Niveau 1",
                StyleUI.BLANC, StyleUI.TEXTE, StyleUI.BORDURE,
                () -> new FenetreNiveau1().setVisible(true)));

        cartes.add(creerCarte(
                "Niveau 2 — Moyen",
                "Environnement dynamique",
                "• Ajout/retrait d'obstacles en direct\n• Mode obstacles dynamiques auto\n• Détection immédiate de blocage\n• Recalcul automatique du trajet",
                "Ouvrir le Niveau 2",
                StyleUI.LAVANDE, Color.WHITE, StyleUI.LAVANDE,
                () -> new FenetreNiveau2().setVisible(true)));

        cartes.add(creerCarte(
                "Niveau 3 — Difficile",
                "Optimisation intelligente",
                "• Plus court chemin sous temps borné\n• Recalcul optimal & raccourcis\n• Comparaison Dijkstra / A* / BFS\n• Barre de progression en direct",
                "Ouvrir le Niveau 3",
                StyleUI.ROSE_VIF, Color.WHITE, StyleUI.ROSE_VIF,
                () -> new FenetreNiveau3().setVisible(true)));

        add(cartes, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel creerCarte(String badge, String titre, String desc, String btnTexte,
                              Color fondBtn, Color fgBtn, Color bordBtn, Runnable action) {
        JPanel carte = new JPanel();
        carte.setBackground(StyleUI.BLANC);
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setPreferredSize(new Dimension(240, 225));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleUI.BORDURE, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel lblBadge = new JLabel(" " + badge + " ");
        lblBadge.setOpaque(true);
        lblBadge.setBackground(StyleUI.EXPLOREE);
        lblBadge.setForeground(StyleUI.ROSE_VIF);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitre.setForeground(StyleUI.TITRE);
        lblTitre.setBorder(new EmptyBorder(8, 0, 8, 0));
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea zone = new JTextArea(desc);
        zone.setEditable(false);
        zone.setOpaque(false);
        zone.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        zone.setForeground(StyleUI.TEXTE);
        zone.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btn = StyleUI.creerBouton(btnTexte, fondBtn, fgBtn, bordBtn);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.addActionListener(e -> action.run());

        carte.add(lblBadge);
        carte.add(lblTitre);
        carte.add(zone);
        carte.add(Box.createVerticalGlue());
        carte.add(btn);
        return carte;
    }

    public static void main(String[] args) {
        StyleUI.activerLookAndFeel();
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
