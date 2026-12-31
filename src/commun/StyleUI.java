package commun;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import niveau1.Case;

/**
 * Palette de couleurs pastel (theme rose et prune) et methodes graphiques simples.
 */
public final class StyleUI {

    private StyleUI() {}

    // Couleurs principales
    public static final Color FOND = new Color(0xFF, 0xF1, 0xF5);
    public static final Color BLANC = Color.WHITE;
    public static final Color BORDURE = new Color(0xF3, 0xD1, 0xE2);
    public static final Color LIGNE_GRILLE = new Color(0xFB, 0xCF, 0xE8);

    public static final Color TITRE = new Color(0x2A, 0x08, 0x1A);
    public static final Color TEXTE = new Color(0x24, 0x0B, 0x1A);
    public static final Color SOUS_TEXTE = new Color(0x7A, 0x14, 0x42);

    public static final Color ROSE_VIF = new Color(0xDB, 0x27, 0x77);
    public static final Color ROBOT = new Color(0xEC, 0x48, 0x99);
    public static final Color LAVANDE = new Color(0x93, 0x33, 0xEA);
    public static final Color VERT = new Color(0x05, 0x96, 0x69);
    public static final Color ORANGE = new Color(0xEA, 0x58, 0x0C);
    public static final Color OBSTACLE = new Color(0x5B, 0x21, 0x41);
    public static final Color EXPLOREE = new Color(0xFC, 0xE7, 0xF3);
    public static final Color TRACE = new Color(0xF9, 0xA8, 0xD4);

    // Couleurs des pilules du bas
    public static final Color PILULE_ROSE = new Color(0xFD, 0xF2, 0xF8);
    public static final Color PILULE_VERT_FOND = new Color(0xEC, 0xFD, 0xF5);
    public static final Color PILULE_VERT_BORD = new Color(0xA7, 0xF3, 0xD0);
    public static final Color PILULE_VERT_TEXTE = new Color(0x04, 0x78, 0x57);
    public static final Color PILULE_ALERTE_FOND = new Color(0xFF, 0xF7, 0xED);
    public static final Color PILULE_ALERTE_BORD = new Color(0xFE, 0xD7, 0xAA);
    public static final Color PILULE_ALERTE_TEXTE = new Color(0xC2, 0x41, 0x0C);

    /**
     * Active le theme visuel Windows natif et le lissage net des polices.
     */
    public static void activerLookAndFeel() {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        Font policeDefaut = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("Label.font", policeDefaut);
        UIManager.put("CheckBox.font", policeDefaut);
        UIManager.put("ComboBox.font", policeDefaut);
        UIManager.put("TextField.font", policeDefaut);
    }

    /**
     * Cree un bouton simple et arrondi.
     */
    public static JButton creerBouton(String texte, Color fond, Color texteCouleur, Color bordure) {
        JButton btn = new JButton(texte) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Color couleurFond = fond;
                if (getModel().isRollover()) {
                    couleurFond = fond.equals(BLANC) ? EXPLOREE : fond.darker();
                }
                g2.setColor(couleurFond);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(bordure);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(texteCouleur);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        return btn;
    }

    /**
     * Cree le bandeau rose en haut de la fenetre.
     */
    public static JPanel creerEntete(String titre, String badgeDroite) {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(ROSE_VIF);
        entete.setBorder(new EmptyBorder(10, 16, 10, 16));

        JLabel lblTitre = new JLabel(titre);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitre.setForeground(Color.WHITE);

        JLabel lblBadge = new JLabel(badgeDroite);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBadge.setForeground(EXPLOREE);

        entete.add(lblTitre, BorderLayout.WEST);
        entete.add(lblBadge, BorderLayout.EAST);
        return entete;
    }

    /**
     * Cree une petite pilule d'information en bas de la fenetre.
     */
    public static JLabel creerPilule(JPanel parent, String texte, Color fond, Color bord, Color fg) {
        JPanel cadre = new JPanel(new BorderLayout());
        cadre.setBackground(fond);
        cadre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bord, 1, true),
                new EmptyBorder(5, 10, 5, 10)));

        JLabel lbl = new JLabel(texte);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(fg);
        cadre.add(lbl, BorderLayout.CENTER);
        parent.add(cadre);
        return lbl;
    }

    public static void majCouleurPilule(JLabel lbl, Color fond, Color bord, Color fg) {
        JPanel cadre = (JPanel) lbl.getParent();
        if (lbl.getForeground().equals(fg) && cadre.getBackground().equals(fond)) {
            return;
        }
        lbl.setForeground(fg);
        cadre.setBackground(fond);
        cadre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bord, 1, true),
                new EmptyBorder(5, 10, 5, 10)));
    }

    /**
     * Dessine la grille, les obstacles, les cases explorees, la trace et le chemin.
     */
    public static void dessinerPlateau(
            Graphics2D g2,
            int[][] grille,
            boolean[][] exploree,
            boolean afficherExplorees,
            List<Case> trace,
            List<Case> chemin,
            boolean cheminPartiel,
            Case robot,
            Case destination,
            int taille) {
        int lignes = grille.length;
        int cols = grille[0].length;

        // 1. Cases de la grille
        for (int r = 0; r < lignes; r++) {
            for (int c = 0; c < cols; c++) {
                int x = c * taille;
                int y = r * taille;

                if (grille[r][c] == 1) {
                    g2.setColor(OBSTACLE);
                } else if (afficherExplorees && exploree != null && exploree[r][c]) {
                    g2.setColor(EXPLOREE);
                } else {
                    g2.setColor(BLANC);
                }
                g2.fillRect(x, y, taille, taille);
                g2.setColor(LIGNE_GRILLE);
                g2.drawRect(x, y, taille, taille);
            }
        }

        // 2. Trace deja parcourue
        if (trace != null && trace.size() >= 2) {
            g2.setColor(TRACE);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < trace.size() - 1; i++) {
                Case a = trace.get(i);
                Case b = trace.get(i + 1);
                g2.drawLine(
                        a.col * taille + taille / 2, a.ligne * taille + taille / 2,
                        b.col * taille + taille / 2, b.ligne * taille + taille / 2);
            }
        }

        // 3. Ligne continue du chemin (robot -> destination)
        if (chemin != null && chemin.size() >= 2) {
            g2.setColor(cheminPartiel ? ORANGE : ROSE_VIF);
            if (cheminPartiel) {
                g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        1f, new float[]{6f, 5f}, 0f));
            } else {
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            }
            for (int i = 0; i < chemin.size() - 1; i++) {
                Case a = chemin.get(i);
                Case b = chemin.get(i + 1);
                g2.drawLine(
                        a.col * taille + taille / 2, a.ligne * taille + taille / 2,
                        b.col * taille + taille / 2, b.ligne * taille + taille / 2);
            }
        }

        // 4. Destination ("D" vert)
        int dx = destination.col * taille + 4;
        int dy = destination.ligne * taille + 4;
        g2.setColor(VERT);
        g2.fillRect(dx, dy, taille - 8, taille - 8);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRect(dx, dy, taille - 8, taille - 8);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(11, taille / 2)));
        FontMetrics fmD = g2.getFontMetrics();
        g2.drawString("D",
                destination.col * taille + (taille - fmD.stringWidth("D")) / 2,
                destination.ligne * taille + (taille + fmD.getAscent() - fmD.getDescent()) / 2);

        // 5. Robot ("R" rose)
        int rx = robot.col * taille + 3;
        int ry = robot.ligne * taille + 3;
        g2.setColor(ROBOT);
        g2.fillOval(rx, ry, taille - 6, taille - 6);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(rx, ry, taille - 6, taille - 6);
        FontMetrics fmR = g2.getFontMetrics();
        g2.drawString("R",
                robot.col * taille + (taille - fmR.stringWidth("R")) / 2,
                robot.ligne * taille + (taille + fmR.getAscent() - fmR.getDescent()) / 2);
    }

    /**
     * Affiche un bandeau simple sur la grille quand tous les passages sont bloques.
     */
    public static void dessinerBandeauBloque(Graphics2D g2, int largeur, int hauteur) {
        int bw = Math.min(largeur - 28, 410);
        int bh = 62;
        int bx = (largeur - bw) / 2;
        int by = (hauteur - bh) / 2;

        g2.setColor(new Color(0xF4, 0x3F, 0x5E, 235));
        g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, 18, 18));
        g2.setColor(new Color(0xFB, 0x71, 0x85));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Double(bx, by, bw, bh, 18, 18));

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String titre = "ATTENTION : TOUS LES PASSAGES SONT BLOQUÉS";
        FontMetrics fm1 = g2.getFontMetrics();
        g2.drawString(titre, bx + (bw - fm1.stringWidth(titre)) / 2, by + 26);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String sous = "La destination est inaccessible • Cliquez sur un obstacle pour ouvrir un passage";
        FontMetrics fm2 = g2.getFontMetrics();
        g2.drawString(sous, bx + (bw - fm2.stringWidth(sous)) / 2, by + 46);
    }

    /**
     * Cree la petite legende sous la grille.
     */
    public static JPanel creerLegende() {
        JPanel legende = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        legende.setBackground(FOND);
        Object[][] items = {
            {ROBOT, "Robot"}, {VERT, "Arrivée"}, {OBSTACLE, "Obstacle"},
            {EXPLOREE, "Explorée"}, {ROSE_VIF, "Chemin"}, {ORANGE, "Partiel"}
        };
        for (Object[] item : items) {
            JLabel pt = new JLabel("●");
            pt.setForeground((Color) item[0]);
            pt.setFont(new Font("Segoe UI", Font.BOLD, 12));
            JLabel txt = new JLabel((String) item[1]);
            txt.setForeground(TEXTE);
            txt.setFont(new Font("Segoe UI", Font.BOLD, 12));
            legende.add(pt);
            legende.add(txt);
        }
        return legende;
    }
}
