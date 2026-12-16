package view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.util.prefs.Preferences;

public class EstiloUI {

    private static final Preferences prefs = Preferences.userNodeForPackage(EstiloUI.class);
    private static boolean temaEscuro = prefs.getBoolean("temaEscuro", true);

    public static boolean isTemaEscuro() {
        return temaEscuro;
    }

    public static void aplicarTemaSalvo() {
        try {
            if (temaEscuro) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            configurarBordasArredondadas();
        } catch (Exception ex) {
            System.err.println("Erro ao iniciar o tema FlatLaf: " + ex.getMessage());
        }
    }

    public static void alternarTema(JButton btnTema) {
        try {
            temaEscuro = !temaEscuro;
            prefs.putBoolean("temaEscuro", temaEscuro);

            if (temaEscuro) {
                FlatDarkLaf.setup();
                btnTema.setText("Modo Claro");
                btnTema.setIcon(criarIconeSol());
            } else {
                FlatLightLaf.setup();
                btnTema.setText("Modo Escuro");
                btnTema.setIcon(criarIconeLua());
            }

            configurarBordasArredondadas();
            FlatLaf.updateUI();
        } catch (Exception ex) {
            System.err.println("Erro ao alternar tema: " + ex.getMessage());
        }
    }

    private static void configurarBordasArredondadas() {
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
    }

    public static Border criarBordaDinamica() {
        return new AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color cor = UIManager.getColor("Component.borderColor");
                g2.setColor(cor != null ? cor : Color.GRAY);
                g2.drawRoundRect(x, y, width - 1, height - 1, 10, 10);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(2, 2, 2, 2);
                return insets;
            }
        };
    }

    public static JPanel criarCard(String titulo) {
        JPanel card = new JPanel();
        card.putClientProperty("FlatLaf.style", "arc: 14; background: lighten($Panel.background, 4%)");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        criarBordaDinamica(),
                        "  " + titulo + "  ",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13)
                ),
                BorderFactory.createEmptyBorder(10, 14, 14, 14)
        ));
        return card;
    }

    public static Icon criarIconeLupa() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawOval(x + 2, y + 2, 8, 8);
                g2.drawLine(x + 9, y + 9, x + 13, y + 13);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 15; }
            @Override public int getIconHeight() { return 15; }
        };
    }

    public static Icon criarIconeEngrenagem() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                g2.setStroke(new BasicStroke(1.5f));
                int cx = x + 7, cy = y + 7;
                g2.drawOval(cx - 3, cy - 3, 6, 6);
                for (int i = 0; i < 8; i++) {
                    double ang = i * Math.PI / 4;
                    g2.drawLine(
                            (int) Math.round(cx + Math.cos(ang) * 4.5),
                            (int) Math.round(cy + Math.sin(ang) * 4.5),
                            (int) Math.round(cx + Math.cos(ang) * 6.5),
                            (int) Math.round(cy + Math.sin(ang) * 6.5)
                    );
                }
                g2.dispose();
            }
            @Override public int getIconWidth() { return 15; }
            @Override public int getIconHeight() { return 15; }
        };
    }

    public static Icon criarIconeSol() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                g2.setStroke(new BasicStroke(1.5f));
                int cx = x + 7, cy = y + 7;
                g2.drawOval(cx - 3, cy - 3, 6, 6);
                for (int i = 0; i < 8; i++) {
                    double ang = i * Math.PI / 4;
                    g2.drawLine(
                            (int) Math.round(cx + Math.cos(ang) * 5),
                            (int) Math.round(cy + Math.sin(ang) * 5),
                            (int) Math.round(cx + Math.cos(ang) * 7),
                            (int) Math.round(cy + Math.sin(ang) * 7)
                    );
                }
                g2.dispose();
            }
            @Override public int getIconWidth() { return 15; }
            @Override public int getIconHeight() { return 15; }
        };
    }

    public static Icon criarIconeLua() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getForeground());
                Area lua = new Area(new Ellipse2D.Double(x + 2, y + 1, 12, 12));
                lua.subtract(new Area(new Ellipse2D.Double(x + 6, y, 11, 11)));
                g2.fill(lua);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 15; }
            @Override public int getIconHeight() { return 15; }
        };
    }
}