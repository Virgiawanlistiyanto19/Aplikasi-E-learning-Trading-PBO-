package app.auth;

import app.admin.DashboardAdmin;
import app.config.Koneksi;
import app.home.Home;
import app.mentor.DashboardMentor;
import app.trader.DashboardTrader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Login
 */
public class Login extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnBack;

    public Login() {
        setTitle("PROFIDEMY | Login");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        JPanel leftPanel = new JPanel();
        leftPanel.setPreferredSize(new Dimension(420, getHeight()));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(new EmptyBorder(50, 50, 50, 50));

        JLabel title = new JLabel("LOGIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(title);
        leftPanel.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("Masuk ke akun PROFIDEMY");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(subtitle);
        leftPanel.add(Box.createVerticalStrut(35));

        Dimension inputSize = new Dimension(Integer.MAX_VALUE, 42);
        Color borderColor = new Color(203, 213, 225);

        // Label changed to "Nama" to match DB column 'name' (display only)
        leftPanel.add(labelForm("Nama"));
        txtUsername = inputField();
        txtUsername.setMaximumSize(inputSize);
        txtUsername.setBorder(new LineBorder(borderColor, 1, true));
        leftPanel.add(txtUsername);
        leftPanel.add(Box.createVerticalStrut(18));

        leftPanel.add(labelForm("Password"));
        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(inputSize);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBorder(new LineBorder(borderColor, 1, true));
        txtPassword.setBackground(new Color(248, 250, 252));
        txtPassword.setCaretColor(Color.BLACK);
        leftPanel.add(txtPassword);
        leftPanel.add(Box.createVerticalStrut(35));

        btnLogin = new JButton("LOGIN");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setBackground(new Color(34, 197, 94));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        leftPanel.add(btnLogin);
        leftPanel.add(Box.createVerticalStrut(12));

        btnBack = new JButton("KEMBALI");
        btnBack.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnBack.setBackground(new Color(59, 130, 246));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        leftPanel.add(btnBack);
        leftPanel.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("© 2025 PROFIDEMY | Easy Money");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(100, 116, 139));
        leftPanel.add(footer);

        JPanel rightPanel = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(2, 6, 23),
                        getWidth(), getHeight(), new Color(15, 23, 42)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        rightPanel.setLayout(null);

        try {
            java.net.URL logoUrl = getClass().getResource("/app/IMG/Logo.jpg");
            if (logoUrl != null) {
                ImageIcon icon = new ImageIcon(logoUrl);
                Image img = icon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
                JLabel logo = new JLabel(new ImageIcon(img));
                logo.setBounds(120, 80, 140, 140);
                rightPanel.add(logo);
            } else {
                // resource not found: don't throw NPE, just log
                System.err.println("WARN: /app/IMG/Logo.jpg resource not found.");
            }
        } catch (Exception ignored) {
            System.err.println("WARN: failed to load logo: " + ignored.getMessage());
        }

        JLabel bigText = new JLabel("WELCOME BACK");
        bigText.setFont(new Font("Segoe UI", Font.BOLD, 42));
        bigText.setForeground(Color.WHITE);
        bigText.setBounds(120, 240, 500, 50);
        rightPanel.add(bigText);

        JLabel smallText = new JLabel("Masuk dan mulai trading bersama PROFIDEMY");
        smallText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        smallText.setForeground(new Color(203, 213, 225));
        smallText.setBounds(120, 295, 600, 30);
        rightPanel.add(smallText);

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        btnLogin.addActionListener(this::processLogin);
        btnBack.addActionListener(e -> {
            new Home().setVisible(true);
            dispose();
        });
    }

    private JTextField inputField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(248, 250, 252));
        field.setCaretColor(Color.BLACK);
        return field;
    }

    private JLabel labelForm(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return lbl;
    }

    // proses login 
    private void processLogin(ActionEvent e) {

        String name = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword()).trim();

        if (name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama dan Password wajib diisi!",
                    "Validasi Gagal",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String encryptedPassword = encryptSHA256(password);

            // ambil id, role, verified
            String sql = "SELECT id, role, verified FROM users WHERE name = ? AND password = ?";

            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, name);
                pst.setString(2, encryptedPassword);

                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        int userId = rs.getInt("id");
                        String roleRaw = null;
                        try {
                            roleRaw = rs.getString("role");
                        } catch (Exception ignore) {
                        }
                        int verified = 0;
                        try {
                            verified = rs.getInt("verified");
                        } catch (Exception ignore) {
                        }

                        if (verified == 0) {
                            int option = JOptionPane.showConfirmDialog(this,
                                    "Akun belum terverifikasi. Buka layar verifikasi sekarang?",
                                    "Verifikasi Diperlukan",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.INFORMATION_MESSAGE);
                            if (option == JOptionPane.YES_OPTION) {
                                try {
                                    Class<?> cls = Class.forName("app.auth.VerifyAccount");
                                    Object obj = cls.getDeclaredConstructor().newInstance();
                                    if (obj instanceof JFrame) {
                                        ((JFrame) obj).setVisible(true);
                                    }
                                } catch (ClassNotFoundException cnf) {
                                    JOptionPane.showMessageDialog(this,
                                            "Layar verifikasi tidak ditemukan. Silakan gunakan fitur verifikasi di pendaftaran atau hubungi admin.",
                                            "Verifikasi Tidak Tersedia",
                                            JOptionPane.WARNING_MESSAGE);
                                } catch (Exception ex) {
                                    ex.printStackTrace();
                                    JOptionPane.showMessageDialog(this,
                                            "Gagal membuka layar verifikasi: " + ex.getMessage(),
                                            "Error",
                                            JOptionPane.ERROR_MESSAGE);
                                }
                            }
                            return;
                        }

                        // Normalisasi role
                        String roleNormalized = "";
                        if (roleRaw != null) {
                            roleNormalized = roleRaw.trim().toLowerCase();
                        } else {
                            try {
                                int roleInt = rs.getInt("role");
                                if (roleInt == 1) roleNormalized = "admin";
                                else if (roleInt == 2) roleNormalized = "mentor";
                                else if (roleInt == 3) roleNormalized = "trader";
                            } catch (Exception ignore) {
                            }
                        }

                        // tolerant mapping
                        if (roleNormalized.equals("administrator")) roleNormalized = "admin";
                        if (roleNormalized.equals("adm")) roleNormalized = "admin";
                        if (roleNormalized.equals("guru")) roleNormalized = "mentor";
                        if (roleNormalized.equals("pengajar")) roleNormalized = "mentor";
                        if (roleNormalized.equals("traders")) roleNormalized = "trader";

                        // DEBUG: print role values to console (hapus jika sudah yakin)
                        System.out.println("DBG: roleRaw='" + roleRaw + "' -> normalized='" + roleNormalized + "' (userId=" + userId + ")");

                        // --- REPLACED: open dashboard with userId so header shows proper name ---
                        try {
                            if ("trader".equals(roleNormalized)) {
                                new DashboardTrader(userId).setVisible(true);
                            } else if ("mentor".equals(roleNormalized)) {
                                new DashboardMentor(userId).setVisible(true);
                            } else if ("admin".equals(roleNormalized)) {
                                new DashboardAdmin(userId).setVisible(true);
                            } else {
                                new Home().setVisible(true);
                            }
                        } catch (Throwable t) {
                            t.printStackTrace();
                            JOptionPane.showMessageDialog(this,
                                    "Gagal membuka dashboard: " + t.getMessage() + "\nLihat console untuk detail.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }

                        dispose();
                        return;
                    }
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Akun belum terdaftar atau password salah!",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan sistem! Lihat console untuk detail:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String encryptSHA256(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }

}
