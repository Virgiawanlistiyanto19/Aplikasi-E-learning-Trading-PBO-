package app.auth;

import app.config.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Register
 */

interface Navigable {
    void navigateTo(String route);
}

abstract class BaseScreen extends JFrame {
    private int defaultW = 1100;
    private int defaultH = 650;
    private Dimension minSize = new Dimension(900, 550);

    public BaseScreen(String title) {
        super(title);
        setSize(defaultW, defaultH);
        setMinimumSize(minSize);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    protected abstract void buildUI();

    public void showScreen() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    // Encapsulation for min size
    public Dimension getMinSizeDim() { return minSize; }
    public void setMinSizeDim(Dimension d) {
        if (d != null) { this.minSize = d; setMinimumSize(this.minSize); }
    }
}

public class Register extends BaseScreen implements Navigable {

    // Encapsulated UI components
    private JTextField txtName;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton btnRegister, btnBack;

    private final String logoPath = "src/app/IMG/Logo.jpg";

    public Register() {
        super("PROFIDEMY | Register");
    }

    @Override
    protected void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        setContentPane(root);

        // LEFT: form
        JPanel leftPanel = new JPanel();
        leftPanel.setPreferredSize(new Dimension(420, getHeight()));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(50,50,50,50));

        JLabel title = new JLabel("REGISTER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(title);

        leftPanel.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("Daftar Akun PROFIDEMY");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100,116,139));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(subtitle);

        leftPanel.add(Box.createVerticalStrut(35));

        // NAME
        JLabel lblName = new JLabel("Nama");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblName);

        txtName = new JTextField();
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        leftPanel.add(txtName);
        leftPanel.add(Box.createVerticalStrut(15));

        // EMAIL
        JLabel lblEmail = new JLabel("Email");
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblEmail);

        txtEmail = new JTextField();
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        leftPanel.add(txtEmail);
        leftPanel.add(Box.createVerticalStrut(15));

        // PASSWORD
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        leftPanel.add(txtPassword);
        leftPanel.add(Box.createVerticalStrut(15));

        // ROLE
        JLabel lblRole = new JLabel("Sebagai");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(lblRole);

        cmbRole = new JComboBox<>(new String[] {"Trader", "Mentor"});
        cmbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        leftPanel.add(cmbRole);
        leftPanel.add(Box.createVerticalStrut(35));

        // BUTTON REGISTER
        btnRegister = new JButton("DAFTAR");
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        btnRegister.setBackground(new Color(59,130,246));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setFocusPainted(false);
        btnRegister.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(btnRegister);
        leftPanel.add(Box.createVerticalStrut(12));

        // BUTTON BACK
        btnBack = new JButton("KEMBALI");
        btnBack.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        btnBack.setBackground(new Color(34,197,94));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBack.setFocusPainted(false);
        btnBack.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(btnBack);

        leftPanel.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("© 2025 PROFIDEMY | Easy Money");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(100,116,139));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(footer);

        // RIGHT: visual
        JPanel rightPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0,0,new Color(2,6,23), getWidth(),getHeight(), new Color(15,23,42));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        rightPanel.setLayout(null);

        try {
            ImageIcon icon = new ImageIcon(logoPath);
            Image img = icon.getImage().getScaledInstance(140,140,Image.SCALE_SMOOTH);
            JLabel logo = new JLabel(new ImageIcon(img));
            logo.setBounds(120,70,140,140);
            rightPanel.add(logo);
        } catch (Exception ignore) {}

        JLabel bigText = new JLabel("JOIN NOW");
        bigText.setFont(new Font("Segoe UI", Font.BOLD, 42));
        bigText.setForeground(Color.WHITE);
        bigText.setBounds(120,240,500,50);
        rightPanel.add(bigText);

        JLabel smallText = new JLabel("Bangun masa depan tradingmu bersama PROFIDEMY");
        smallText.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        smallText.setForeground(new Color(203,213,225));
        smallText.setBounds(120,295,600,30);
        rightPanel.add(smallText);

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        // EVENTS
        btnRegister.addActionListener(this::processRegister);
        btnBack.addActionListener(a -> navigateTo("login"));
    }

    // Core registration flow (follows activity diagram)
    private void processRegister(ActionEvent e) {
        String name = getNameInput();
        String email = getEmailInput();
        String password = getPasswordInput();
        String role = (String) cmbRole.getSelectedItem();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama, Email & Password wajib diisi!");
            return;
        }

        if (!isValidEmailFormat(email)) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid!");
            return;
        }

        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        try {
            conn = Koneksi.getKoneksi();

            // 1) cek apakah email sudah terdaftar?
            String checkSql = "SELECT COUNT(*) AS cnt FROM users WHERE email = ?";
            pst = conn.prepareStatement(checkSql);
            pst.setString(1, email);
            rs = pst.executeQuery();
            if (rs.next() && rs.getInt("cnt") > 0) {
                
                JOptionPane.showMessageDialog(this, "Email sudah digunakan");
                return;
            }
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (pst != null) pst.close(); } catch (Exception ignore) {}

            // 2) enkripsi password
            String encryptedPassword = encryptSHA256(password);

            // 3) simpan data ke database 
            String token = UUID.randomUUID().toString();
            String insertSql = "INSERT INTO users (name, email, password, role, verified, verification_token, photo) VALUES (?, ?, ?, ?, ?, ?, NULL)";
            pst = conn.prepareStatement(insertSql);
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, encryptedPassword);
            pst.setString(4, role);
            pst.setInt(5, 0); // verified = 0
            pst.setString(6, token);
            pst.executeUpdate();

            // 4) show token (simulasi email) and open verify dialog
            showTokenAndOpenVerify(email, token);

            // 5) display success message (we can keep this or show after verify)
            // JOptionPane.showMessageDialog(this, "✅ Registrasi Berhasil. Silakan cek token verifikasi.");

            // optionally navigate to login if you prefer:
            // navigateTo("login");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Gagal register! Silakan coba lagi.");
            ex.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignore) {}
            try { if (pst != null) pst.close(); } catch (Exception ignore) {}
            // jangan menutup koneksi global (Koneksi menangani)
        }
    }

    // Show token popup and open verify dialog (in this file)
    private void showTokenAndOpenVerify(String email, String token) {
        String verificationLink = "https://your-domain/verify?email=" + email + "&token=" + token;

        // Show popup with token (user can copy)
        String message = "Registrasi berhasil.\n\nToken verifikasi (salin dan gunakan pada layar Verifikasi):\n\n" 
                         + token + "\n\n(Atau URL verifikasi:)\n" + verificationLink;

        JOptionPane.showMessageDialog(this, message, "Token Verifikasi (Simulasi)", JOptionPane.INFORMATION_MESSAGE);

        // Debug output
        System.out.println("DEBUG TOKEN: " + token);
        System.out.println("DEBUG LINK : " + verificationLink);

        // Open Verify dialog, with email pre-filled
        VerifyDialog vd = new VerifyDialog(this, email);
        vd.setVisible(true);
    }

    // Helper getters (encapsulation)
    private String getNameInput() { return txtName == null ? "" : txtName.getText().trim(); }
    private String getEmailInput() { return txtEmail == null ? "" : txtEmail.getText().trim().toLowerCase(); }
    private String getPasswordInput() { return txtPassword == null ? "" : String.valueOf(txtPassword.getPassword()); }

    private boolean isValidEmailFormat(String email) {
        return email.contains("@") && email.contains(".");
    }

    // SHA-256 encryption
    private String encryptSHA256(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = md.digest(input.getBytes("UTF-8"));
        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) hex.append(String.format("%02x", b));
        return hex.toString();
    }

    // Implementasi navigasi
    @Override
    public void navigateTo(String route) {
        if ("login".equalsIgnoreCase(route)) {
            try { new Login().setVisible(true); } catch (Exception ex) { /* ignore if class not present */ }
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Route '" + route + "' belum diimplementasi.");
        }
    }

    // ---------------------------
    // Inner class: VerifyDialog
    // ---------------------------
    private static class VerifyDialog extends JDialog {

        private final JTextField txtEmail;
        private final JTextField txtToken;
        private final JButton btnVerify;
        private final JButton btnClose;

        public VerifyDialog(Frame owner, String prefillEmail) {
            super(owner, "Verifikasi Akun", true);
            setSize(480, 210);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());

            JPanel p = new JPanel(new GridBagLayout());
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(8,8,8,8);
            c.fill = GridBagConstraints.HORIZONTAL;

            JLabel lblEmail = new JLabel("Email:");
            c.gridx = 0; c.gridy = 0; c.weightx = 0; p.add(lblEmail, c);
            txtEmail = new JTextField(prefillEmail == null ? "" : prefillEmail);
            txtEmail.setEditable(false);
            c.gridx = 1; c.weightx = 1.0; p.add(txtEmail, c);

            JLabel lblToken = new JLabel("Token Verifikasi:");
            c.gridx = 0; c.gridy = 1; c.weightx = 0; p.add(lblToken, c);
            txtToken = new JTextField();
            c.gridx = 1; c.weightx = 1.0; p.add(txtToken, c);

            btnVerify = new JButton("Verifikasi");
            btnVerify.addActionListener(this::doVerify);
            c.gridx = 0; c.gridy = 2; c.gridwidth = 2; p.add(btnVerify, c);

            btnClose = new JButton("Tutup");
            btnClose.addActionListener(a -> dispose());
            c.gridy = 3; p.add(btnClose, c);

            add(p, BorderLayout.CENTER);
        }

        // Memproses verifikasi token
        private void doVerify(ActionEvent ev) {
            String email = txtEmail.getText().trim().toLowerCase();
            String token = txtToken.getText().trim();

            if (email.isEmpty() || token.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email dan token wajib diisi.");
                return;
            }

            try (Connection conn = Koneksi.getKoneksi()) {
                String checkSql = "SELECT id FROM users WHERE email = ? AND verification_token = ? AND verified = 0";
                try (PreparedStatement pst = conn.prepareStatement(checkSql)) {
                    pst.setString(1, email);
                    pst.setString(2, token);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            int userId = rs.getInt("id");
                            String updateSql = "UPDATE users SET verified = 1, verification_token = NULL WHERE id = ?";
                            try (PreparedStatement up = conn.prepareStatement(updateSql)) {
                                up.setInt(1, userId);
                                up.executeUpdate();
                            }

                            JOptionPane.showMessageDialog(this, "Verifikasi berhasil. Anda akan diarahkan ke halaman Login.");

                            // buka Login lalu tutup hal Register
                            java.awt.Window ownerWindow = getOwner();
                            try {
                                SwingUtilities.invokeLater(() -> {
                                    try { new Login().setVisible(true); } catch (Exception ex) { /* ignore */ }
                                });
                            } catch (Exception ign) {}

                            try { if (ownerWindow != null) ownerWindow.dispose(); } catch (Exception ign) {}

                            dispose();
                            return;
                        } else {
                            JOptionPane.showMessageDialog(this, "Token tidak cocok atau akun sudah terverifikasi.");
                            return;
                        }
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memproses verifikasi: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}
