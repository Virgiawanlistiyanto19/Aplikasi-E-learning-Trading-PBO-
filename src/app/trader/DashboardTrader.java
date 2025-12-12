package app.trader;

import app.base.Dashboard;
import app.config.Koneksi;
import app.home.Home;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.lang.reflect.Constructor;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.nio.charset.StandardCharsets;

/**
 * DashboardTrader (fixed)
 * - Semua komponen yang dipakai di lambda jadi fields (tidak perlu final local).
 * - Tidak memanggil overridable method dari konstruktor.
 * - Reflection-based module launcher: coba ctor(int) lalu no-arg.
 */
public class DashboardTrader extends Dashboard {

    private final int currentUserId;

    // header / global UI fields (dipakai di lambda / inner classes)
    private final JLabel profileIcon;
    private final JLabel lblName;
    private final JLabel progressLabel;
    private final JButton btnLogout;

    // sidebar buttons (dipakai dari action listeners)
    private final JButton sbMateri;
    private final JButton sbVideo;
    private final JButton sbKuis;
    private final JButton sbDiskusi;

    public DashboardTrader() {
        this(-1);
    }

    public DashboardTrader(int userId) {
        this.currentUserId = userId;

        // initialize fields that used across methods / lambdas
        profileIcon = new JLabel("", SwingConstants.CENTER);
        lblName = new JLabel("Profile", SwingConstants.CENTER);
        progressLabel = new JLabel("0%", SwingConstants.CENTER);
        btnLogout = new JButton("Logout");

        sbMateri = new JButton("Materi");
        sbVideo = new JButton("Video");
        sbKuis = new JButton("Kuis");
        sbDiskusi = new JButton("Diskusi");

        setTitle("PROFIDEMY | Dashboard Trader");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // langsung bangun UI di konstruktor (tidak memanggil metode yang bisa dioverride)
        initUI();
        // load data profil/progress setelah UI siap
        loadProfileToHeader();
    }

    // --- Implementasi abstract method dari Dashboard ---
    @Override
    public void buildMenu() {
        // Implementasi minimal agar class tidak abstract lagi.
        JMenuBar mb = new JMenuBar();
        JMenu mFile = new JMenu("File");
        JMenuItem miExit = new JMenuItem("Exit");
        miExit.addActionListener(e -> dispose());
        mFile.add(miExit);
        mb.add(mFile);
        setJMenuBar(mb);
    }

    // initUI tidak dioverride jadi aman dipanggil dari konstruktor
    private void initUI() {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 110));
        header.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel headerPaint = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                Color c1 = new Color(2, 6, 23);
                Color c2 = new Color(15, 23, 42);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        headerPaint.setLayout(new BorderLayout());
        header.add(headerPaint, BorderLayout.CENTER);

        JLabel title = new JLabel("PROFIDEMY | TRADER PANEL");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(new EmptyBorder(8, 12, 8, 12));
        headerPaint.add(title, BorderLayout.WEST);

        // avatar config
        profileIcon.setPreferredSize(new Dimension(56, 56));
        profileIcon.setOpaque(true);
        profileIcon.setBackground(Color.WHITE);
        profileIcon.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        profileIcon.setFont(new Font("Segoe UI", Font.BOLD, 18));

        lblName.setForeground(Color.WHITE);
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblName.setBorder(new EmptyBorder(8, 8, 0, 8));

        progressLabel.setForeground(Color.WHITE);
        progressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        progressLabel.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel avatarStack = new JPanel();
        avatarStack.setOpaque(false);
        avatarStack.setLayout(new BoxLayout(avatarStack, BoxLayout.Y_AXIS));
        JPanel avatarHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        avatarHolder.setOpaque(false);
        avatarHolder.add(profileIcon);
        avatarStack.add(avatarHolder);
        avatarStack.add(Box.createVerticalStrut(4));
        JPanel progHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        progHolder.setOpaque(false);
        progHolder.add(progressLabel);
        avatarStack.add(progHolder);

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        userInfo.setOpaque(false);
        userInfo.add(avatarStack);
        JPanel nameHolder = new JPanel(new BorderLayout());
        nameHolder.setOpaque(false);
        nameHolder.add(lblName, BorderLayout.CENTER);
        userInfo.add(nameHolder);

        // Logout button styling
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setOpaque(false);
        rightContainer.add(userInfo, BorderLayout.CENTER);
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
        logoutPanel.setOpaque(false);
        logoutPanel.add(btnLogout);
        rightContainer.add(logoutPanel, BorderLayout.EAST);

        headerPaint.add(rightContainer, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridBagLayout());
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(12, 38, 63));
        sidebar.setBorder(new EmptyBorder(24, 12, 24, 12));

        GridBagConstraints sc = new GridBagConstraints();
        sc.gridx = 0; sc.gridy = 0; sc.weightx = 1;
        sc.fill = GridBagConstraints.HORIZONTAL; sc.insets = new Insets(10,8,10,8);

        JLabel menuTitle = new JLabel("Menu", SwingConstants.CENTER);
        menuTitle.setForeground(Color.WHITE);
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sidebar.add(menuTitle, sc);

        sc.gridy++;
        styleSidebarButton(sbMateri); sidebar.add(sbMateri, sc);
        sc.gridy++;
        styleSidebarButton(sbVideo); sidebar.add(sbVideo, sc);
        sc.gridy++;
        styleSidebarButton(sbKuis); sidebar.add(sbKuis, sc);
        sc.gridy++;
        styleSidebarButton(sbDiskusi); sidebar.add(sbDiskusi, sc);

        sc.gridy++;
        sidebar.add(Box.createVerticalGlue(), sc);

        add(sidebar, BorderLayout.WEST);

        // Center content (welcome)
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(241, 245, 249));
        content.setBorder(new EmptyBorder(28, 28, 28, 28));
        JLabel welcome = new JLabel("Selamat datang di Dashboard Trader", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(new Color(34,34,34));
        content.add(welcome, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        // Listeners (menggunakan fields sehingga tidak perlu final locals)
        btnLogout.addActionListener(e -> {
            try { new Home().setVisible(true); } catch (Exception ex) { ex.printStackTrace(); }
            dispose();
        });

        profileIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                EditProfileDialog dlg = new EditProfileDialog(DashboardTrader.this, currentUserId);
                dlg.setVisible(true);
                loadProfileToHeader();
            }
        });

        // sidebar actions: langsung lambda memakai string literal (tidak perlu variable lokal)
        sbMateri.addActionListener(e -> openModule("app.trader.modul.LihatMateriTeks"));
        sbVideo.addActionListener(e -> openModule("app.trader.modul.TontonVideoCourse"));
        sbKuis.addActionListener(e -> openModule("app.trader.kuis.KerjakanKuis"));
        sbDiskusi.addActionListener(e -> openModule("app.trader.diskusi.DiskusiTrader"));
    }

    private void styleSidebarButton(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(20, 52, 90));
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(160, 44));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    }

    /**
     * Reflection-based module opener:
     * - try ctor(int) -> new Modul(currentUserId)
     * - else try no-arg ctor
     *
     * Perbaikan:
     * - cast ke final JFrame/JDialog sebelum digunakan di lambda agar "effectively final"
     */
    private void openModule(String className) {
        try {
            Class<?> cls = Class.forName(className);
            Object instance = null;
            // try ctor(int)
            try {
                Constructor<?> c = cls.getConstructor(int.class);
                instance = c.newInstance(currentUserId);
            } catch (NoSuchMethodException ignored) {
                // try no-arg
                try {
                    Constructor<?> c2 = cls.getConstructor();
                    instance = c2.newInstance();
                } catch (NoSuchMethodException ex) {
                    JOptionPane.showMessageDialog(this, "Kelas " + className + " tidak memiliki konstruktor yang cocok.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            if (instance instanceof JFrame) {
                final JFrame frame = (JFrame) instance; // effectively final
                SwingUtilities.invokeLater(() -> frame.setVisible(true));
            } else if (instance instanceof JDialog) {
                final JDialog dialog = (JDialog) instance; // effectively final
                SwingUtilities.invokeLater(() -> dialog.setVisible(true));
            } else {
                JOptionPane.showMessageDialog(this, "Module dibuat tetapi bukan JFrame/JDialog: " + className, "Info", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (ClassNotFoundException cnf) {
            JOptionPane.showMessageDialog(this, "Module tidak ditemukan: " + className, "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Throwable t) {
            t.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal membuka module: " + t.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Load profile photo/name and progress for header.
     */
    private void loadProfileToHeader() {
        SwingUtilities.invokeLater(() -> {
            String name = "User";
            String photo = null;
            int persen = 0;

            if (currentUserId > 0) {
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("SELECT name, photo FROM users WHERE id = ?")) {
                    pst.setInt(1, currentUserId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            name = rs.getString("name");
                            photo = rs.getString("photo");
                        }
                    }
                } catch (Exception ex) { ex.printStackTrace(); }

                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst2 = conn.prepareStatement("SELECT persen FROM progress WHERE user_id = ?")) {
                    pst2.setInt(1, currentUserId);
                    try (ResultSet rs2 = pst2.executeQuery()) {
                        if (rs2.next()) persen = rs2.getInt("persen");
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            } else {
                name = "Guest";
            }

            lblName.setText(name == null ? "Profile" : name);

            if (photo != null && !photo.isBlank()) {
                boolean loaded = false;
                try {
                    File f = new File(photo);
                    if (f.exists()) {
                        ImageIcon ic = new ImageIcon(photo);
                        Image scaled = ic.getImage().getScaledInstance(56, 56, Image.SCALE_SMOOTH);
                        profileIcon.setIcon(new ImageIcon(scaled));
                        profileIcon.setText("");
                        loaded = true;
                    } else {
                        ImageIcon ic = new ImageIcon(photo);
                        if (ic.getIconWidth() > 0) {
                            Image scaled = ic.getImage().getScaledInstance(56, 56, Image.SCALE_SMOOTH);
                            profileIcon.setIcon(new ImageIcon(scaled));
                            profileIcon.setText("");
                            loaded = true;
                        }
                    }
                } catch (Exception ex) { /* ignore */ }

                if (!loaded) {
                    profileIcon.setIcon(null);
                    profileIcon.setText(getInitial(name));
                }
            } else {
                profileIcon.setIcon(null);
                profileIcon.setText(getInitial(name));
            }

            progressLabel.setText(persen + "%");
            progressLabel.setToolTipText("Progress belajar: " + persen + "%");
        });
    }

    private String getInitial(String name) {
        if (name == null || name.isBlank()) return "U";
        return name.substring(0,1).toUpperCase();
    }

    public void refreshProgress() {
        loadProfileToHeader();
    }

    // -----------------------
    // Edit Profile Dialog (inner class)
    // -----------------------
    private static class EditProfileDialog extends JDialog {
        private final int userId;
        private JTextField txtName, txtEmail;
        private JPasswordField txtPassword;
        private JLabel lblPhotoPreview;
        private String photoPath = null;

        EditProfileDialog(JFrame owner, int userId) {
            super(owner, "Edit Profile", true);
            this.userId = userId;
            initUI();
            loadCurrent();
            setSize(460, 420);
            setLocationRelativeTo(owner);
        }

        private void initUI() {
            setLayout(new BorderLayout());
            JPanel p = new JPanel(null);
            p.setBackground(Color.WHITE);
            p.setBorder(new EmptyBorder(12,12,12,12));

            JLabel l1 = new JLabel("Name:"); l1.setBounds(12, 12, 100, 24); p.add(l1);
            txtName = new JTextField(); txtName.setBounds(120, 12, 300, 24); p.add(txtName);

            JLabel l2 = new JLabel("Email:"); l2.setBounds(12, 52, 100, 24); p.add(l2);
            txtEmail = new JTextField(); txtEmail.setBounds(120, 52, 300, 24); p.add(txtEmail);

            JLabel l3 = new JLabel("Password:"); l3.setBounds(12, 92, 100, 24); p.add(l3);
            txtPassword = new JPasswordField(); txtPassword.setBounds(120, 92, 300, 24);
            txtPassword.setToolTipText("Kosongkan jika tidak ingin mengubah password"); p.add(txtPassword);

            JLabel l4 = new JLabel("Photo:"); l4.setBounds(12, 132, 100, 24); p.add(l4);
            lblPhotoPreview = new JLabel("", SwingConstants.CENTER);
            lblPhotoPreview.setBounds(120,132,140,140);
            lblPhotoPreview.setBorder(BorderFactory.createLineBorder(new Color(200,200,200))); p.add(lblPhotoPreview);

            JButton btnChoose = new JButton("Choose..."); btnChoose.setBounds(270,132,150,30); p.add(btnChoose);
            btnChoose.addActionListener(e -> choosePhoto());

            JButton btnSave = new JButton("Save"); btnSave.setBackground(new Color(34,197,94)); btnSave.setForeground(Color.WHITE); btnSave.setBounds(120,290,140,36); p.add(btnSave);
            JButton btnCancel = new JButton("Cancel"); btnCancel.setBounds(280,290,140,36); p.add(btnCancel);

            btnSave.addActionListener(e -> saveProfile());
            btnCancel.addActionListener(e -> dispose());

            add(p, BorderLayout.CENTER);
        }

        private void choosePhoto() {
            JFileChooser chooser = new JFileChooser();
            int res = chooser.showOpenDialog(this);
            if (res == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                photoPath = f.getAbsolutePath();
                try {
                    ImageIcon ic = new ImageIcon(photoPath);
                    Image scaled = ic.getImage().getScaledInstance(140,140, Image.SCALE_SMOOTH);
                    lblPhotoPreview.setIcon(new ImageIcon(scaled));
                } catch (Exception ex) {
                    lblPhotoPreview.setIcon(null);
                    lblPhotoPreview.setText("Preview error");
                }
            }
        }

        private void loadCurrent() {
            if (userId <= 0) return;
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT name, email, photo FROM users WHERE id = ?")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        txtName.setText(rs.getString("name"));
                        txtEmail.setText(rs.getString("email"));
                        String p = rs.getString("photo");
                        if (p != null && !p.isBlank()) {
                            photoPath = p;
                            try {
                                ImageIcon ic = new ImageIcon(p);
                                Image scaled = ic.getImage().getScaledInstance(140,140, Image.SCALE_SMOOTH);
                                lblPhotoPreview.setIcon(new ImageIcon(scaled));
                            } catch (Exception ignore) {}
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal load profile: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void saveProfile() {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();

            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name & Email wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(this, "Format email tidak valid.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = Koneksi.getKoneksi()) {
                if (!pass.isEmpty()) {
                    String hashed = sha256(pass);
                    try (PreparedStatement pst = conn.prepareStatement("UPDATE users SET name = ?, email = ?, password = ?, photo = ? WHERE id = ?")) {
                        pst.setString(1, name);
                        pst.setString(2, email);
                        pst.setString(3, hashed);
                        pst.setString(4, photoPath);
                        pst.setInt(5, userId);
                        int u = pst.executeUpdate();
                        if (u > 0) { JOptionPane.showMessageDialog(this, "Profile & password berhasil disimpan."); dispose(); }
                        else JOptionPane.showMessageDialog(this, "Gagal menyimpan profile.");
                    }
                } else {
                    try (PreparedStatement pst = conn.prepareStatement("UPDATE users SET name = ?, email = ?, photo = ? WHERE id = ?")) {
                        pst.setString(1, name);
                        pst.setString(2, email);
                        pst.setString(3, photoPath);
                        pst.setInt(4, userId);
                        int u = pst.executeUpdate();
                        if (u > 0) { JOptionPane.showMessageDialog(this, "Profile berhasil disimpan."); dispose(); }
                        else JOptionPane.showMessageDialog(this, "Gagal menyimpan profile.");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saat simpan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private String sha256(String input) throws Exception {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) sb.append(String.format("%02x", b));
            return sb.toString();
        }
    }
}
