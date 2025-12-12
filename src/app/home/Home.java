package app.home;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import app.auth.Login;
import app.auth.Register;

/* ============================
   INTERFACE (OOP Requirement)
   ============================ */
interface Navigable {
    void navigateTo(String route);
}

/* ==============================================
   ABSTRACT CLASS (Abstraction + Inheritance base)
   ============================================== */
abstract class BaseScreen extends JFrame {

    public BaseScreen(String title) {
        super(title);
        setSize(900, 600);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI(); // POLYMORPHISM: subclass override
    }

    // Abstraction → subclass wajib implement UI
    protected abstract void buildUI();

    // Polymorphism → bisa dioverride screen lain
    public void showScreen() {
        setVisible(true);
    }
}

/* ============================
   HOME SCREEN (Main Class OOP)
   ============================ */
public class Home extends BaseScreen implements Navigable {

    // Encapsulation → private field
    private final String logoPath = "src/app/IMG/Logo.jpg";

    public Home() {
        super("PROFIDEMY | Home");
    }

    @Override
    protected void buildUI() {

        // ================= ROOT PANEL (GRADIENT BACKGROUND) =================
        JPanel rootPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(2, 6, 23),
                        0, getHeight(), new Color(15, 23, 42)
                ));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(rootPanel);

        // ================= CARD WRAPPER (CENTER RESPONSIVE) =================
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        rootPanel.add(centerWrapper, BorderLayout.CENTER);

        // ================= CARD PANEL =================
        JPanel cardPanel = new JPanel();
        cardPanel.setPreferredSize(new Dimension(420, 480));
        cardPanel.setBackground(new Color(30, 41, 59));
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        centerWrapper.add(cardPanel);

        // ================= LOGO =================
        ImageIcon icon = new ImageIcon(logoPath);
        Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(img));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(logo);

        cardPanel.add(Box.createVerticalStrut(15));

        // ================= TITLE =================
        JLabel title = new JLabel("PROFIDEMY");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(title);

        // ================= SUBTITLE =================
        JLabel subtitle = new JLabel("E-Learning Trading Platform");
        subtitle.setForeground(new Color(203, 213, 225));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(subtitle);

        cardPanel.add(Box.createVerticalStrut(20));

        // ================= DESKRIPSI =================
        JLabel desc = new JLabel(
                "<html><div style='text-align:center;'>"
                + "Belajar trading dengan materi gacor,<br>"
                + "Metode terbaik untuk profit maksimal,<br>"
                + "Easy Money."
                + "</div></html>"
        );
        desc.setForeground(new Color(148, 163, 184));
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setHorizontalAlignment(SwingConstants.CENTER);
        desc.setMaximumSize(new Dimension(320, 90));
        cardPanel.add(desc);

        cardPanel.add(Box.createVerticalStrut(30));

        // ================= BUTTON LOGIN =================
        JButton login = new JButton("LOGIN");
        login.setMaximumSize(new Dimension(220, 45));
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.setBackground(new Color(34, 197, 94));
        login.setForeground(Color.WHITE);
        login.setFont(new Font("Segoe UI", Font.BOLD, 14));
        login.setFocusPainted(false);
        cardPanel.add(login);

        cardPanel.add(Box.createVerticalStrut(15));

        // ================= BUTTON REGISTER =================
        JButton register = new JButton("REGISTER");
        register.setMaximumSize(new Dimension(220, 45));
        register.setAlignmentX(Component.CENTER_ALIGNMENT);
        register.setBackground(new Color(59, 130, 246));
        register.setForeground(Color.WHITE);
        register.setFont(new Font("Segoe UI", Font.BOLD, 14));
        register.setFocusPainted(false);
        cardPanel.add(register);

        // ================= FOOTER =================
        JLabel footer = new JLabel(
                "© 2025 PROFIDEMY - Aplikasi E-Learning Trading Profesional",
                SwingConstants.CENTER
        );
        footer.setForeground(new Color(148, 163, 184));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rootPanel.add(footer, BorderLayout.SOUTH);

        // ================= EVENT (POLYMORPHISM VIA navigateTo) =================
        login.addActionListener(e -> navigateTo("login"));
        register.addActionListener(e -> navigateTo("register"));
    }

    /* ========================================
       POLYMORPHISM 
       ======================================== */
    @Override
    public void navigateTo(String route) {
        switch (route.toLowerCase()) {
            case "login":
                new Login().setVisible(true);
                dispose();
                break;

            case "register":
                new Register().setVisible(true);
                dispose();
                break;

            default:
                System.out.println("Route tidak ditemukan.");
        }
    }
}
