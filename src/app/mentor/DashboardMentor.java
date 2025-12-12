package app.mentor;

import app.base.Dashboard;
import app.config.Koneksi;
import app.home.Home;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.sql.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * DashboardMentor (role-first header) + Sidebar managers:
 * - Kelola Materi  -> table materi (id, judul, isi, gambar)
 * - Kelola Video   -> table video  (id, judul, url)
 * - Kelola Kuis    -> table kuis   (id, soal, jawaban, opsi_a..d, kunci_jawaban, gambar)
 * - Diskusi Forum  -> threaded diskusi (id, user_id, author, parent_id, pertanyaan, gambar, created_at)
 *
 * NOTE: Pastikan kolom id pada tabel memiliki AUTO_INCREMENT agar INSERT tidak error.
 */
public class DashboardMentor extends Dashboard {

    private final int currentUserId;
    private JLabel profileIcon;
    private JLabel lblRoleMain;   // now shows role (primary)
    private JLabel lblNameSmall;  // shows user name (secondary)

    public DashboardMentor() {
        this(-1);
    }

    public DashboardMentor(int userId) {
        this.currentUserId = userId;
        setTitle("PROFIDEMY | Dashboard Mentor");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        buildMenu();
    }

    @Override
    public void buildMenu() {
        initUI();
        loadProfileToHeader();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Header (same as before)
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 84));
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

        JLabel appTitle = new JLabel("PROFIDEMY | MENTOR PANEL");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appTitle.setBorder(new EmptyBorder(8, 12, 8, 12));
        headerPaint.add(appTitle, BorderLayout.WEST);

        // Right side: avatar + role/name + logout
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        rightBox.setOpaque(false);

        profileIcon = new JLabel("", SwingConstants.CENTER);
        profileIcon.setPreferredSize(new Dimension(48, 48));
        profileIcon.setOpaque(true);
        profileIcon.setBackground(Color.WHITE);
        profileIcon.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        profileIcon.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JPanel roleNameStack = new JPanel(new GridLayout(2, 1, 0, 0));
        roleNameStack.setOpaque(false);

        lblRoleMain = new JLabel("Role", SwingConstants.RIGHT);
        lblRoleMain.setForeground(Color.WHITE);
        lblRoleMain.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblNameSmall = new JLabel("User", SwingConstants.RIGHT);
        lblNameSmall.setForeground(new Color(200, 200, 210));
        lblNameSmall.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        roleNameStack.add(lblRoleMain);
        roleNameStack.add(lblNameSmall);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);

        rightBox.add(profileIcon);
        rightBox.add(roleNameStack);
        rightBox.add(btnLogout);

        headerPaint.add(rightBox, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Sidebar (WEST)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new GridBagLayout());
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(12, 38, 63));
        sidebar.setBorder(new EmptyBorder(12, 12, 12, 12));

        GridBagConstraints sc = new GridBagConstraints();
        sc.gridx = 0; sc.gridy = 0; sc.weightx = 1; sc.fill = GridBagConstraints.HORIZONTAL; sc.insets = new Insets(6, 6, 6, 6);

        JLabel menuTitle = new JLabel("Kelola Konten");
        menuTitle.setForeground(Color.WHITE);
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        menuTitle.setHorizontalAlignment(SwingConstants.CENTER);
        menuTitle.setOpaque(false);
        sidebar.add(menuTitle, sc);

        sc.gridy++;
        JButton btnMateri = createSidebarButton("Kelola Materi");
        sidebar.add(btnMateri, sc);

        sc.gridy++;
        JButton btnVideo = createSidebarButton("Kelola Video");
        sidebar.add(btnVideo, sc);

        sc.gridy++;
        JButton btnKuis = createSidebarButton("Kelola Kuis");
        sidebar.add(btnKuis, sc);

        sc.gridy++;
        JButton btnDiskusi = createSidebarButton("Forum Diskusi");
        sidebar.add(btnDiskusi, sc);

        sc.gridy++;
        sidebar.add(Box.createVerticalGlue(), sc);

        add(sidebar, BorderLayout.WEST);

        // Main content
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(241, 245, 249));
        content.setBorder(new EmptyBorder(28, 28, 28, 28));

        JLabel welcome = new JLabel("Selamat datang di Dashboard Mentor", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(new Color(34, 34, 34));
        content.add(welcome, BorderLayout.NORTH);

        JLabel subtitle = new JLabel("Kelola materi, video, kuis dan diskusi untuk para trader.", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(80, 82, 85));
        subtitle.setBorder(new EmptyBorder(12, 60, 24, 60));
        content.add(subtitle, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // listeners
        btnLogout.addActionListener(e -> {
            try {
                new Home().setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            dispose();
        });

        MouseAdapter openProfile = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                EditProfileDialog dlg = new EditProfileDialog(DashboardMentor.this, currentUserId);
                dlg.setVisible(true);
                loadProfileToHeader();
            }
        };
        profileIcon.addMouseListener(openProfile);
        lblRoleMain.addMouseListener(openProfile);
        lblNameSmall.addMouseListener(openProfile);

        // sidebar actions
        btnMateri.addActionListener(e -> { new MateriManager(DashboardMentor.this).setVisible(true); });
        btnVideo.addActionListener(e -> { new VideoManager(DashboardMentor.this).setVisible(true); });
        btnKuis.addActionListener(e -> { new KuisManager(DashboardMentor.this).setVisible(true); });
        // pass currentUserId to DiskusiManager so we know who posts
        btnDiskusi.addActionListener(e -> { new DiskusiManager(DashboardMentor.this, currentUserId).setVisible(true); });
    }

    private JButton createSidebarButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(20, 52, 90));
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(160, 40));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return b;
    }

    private void loadProfileToHeader() {
        SwingUtilities.invokeLater(() -> {
            String name = "User";
            String photo = null;
            String role = "User";

            if (currentUserId > 0) {
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("SELECT name, photo, role FROM users WHERE id = ?")) {
                    pst.setInt(1, currentUserId);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            name = rs.getString("name");
                            photo = rs.getString("photo");
                            role = rs.getString("role");
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                role = "Mentor";
                name = "Guest";
            }

            lblRoleMain.setText(role == null ? "" : role);
            lblNameSmall.setText(name == null ? "" : name);

            if (photo != null && !photo.isBlank()) {
                boolean loaded = false;
                try {
                    File f = new File(photo);
                    if (f.exists()) {
                        ImageIcon ic = new ImageIcon(photo);
                        Image scaled = ic.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
                        profileIcon.setIcon(new ImageIcon(scaled));
                        profileIcon.setText("");
                        loaded = true;
                    } else {
                        ImageIcon ic = new ImageIcon(photo);
                        if (ic.getIconWidth() > 0) {
                            Image scaled = ic.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
                            profileIcon.setIcon(new ImageIcon(scaled));
                            profileIcon.setText("");
                            loaded = true;
                        }
                    }
                } catch (Exception ex) {
                }
                if (!loaded) {
                    profileIcon.setIcon(null);
                    profileIcon.setText(getInitial(name));
                }
            } else {
                profileIcon.setIcon(null);
                profileIcon.setText(getInitial(name));
            }
        });
    }

    private String getInitial(String name) {
        if (name == null || name.isBlank()) return "U";
        return name.substring(0, 1).toUpperCase();
    }

    // -----------------------
    // Managers (inner classes)
    // -----------------------

    // ---------- Materi ----------
    private static class MateriManager extends JDialog {
        private final DefaultTableModel model;
        private final JTable table;

        MateriManager(JFrame owner) {
            super(owner, "Kelola Materi", true);
            setSize(700, 420);
            setLocationRelativeTo(owner);

            model = new DefaultTableModel(new Object[]{"ID", "Judul", "Isi", "Gambar"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            table = new JTable(model);
            refreshList();

            JScrollPane jsp = new JScrollPane(table);
            add(jsp, BorderLayout.CENTER);

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton bAdd = new JButton("Add");
            JButton bDelete = new JButton("Delete");
            bottom.add(bAdd); bottom.add(bDelete);
            add(bottom, BorderLayout.SOUTH);

            bAdd.addActionListener(e -> openAddDialog());
            bDelete.addActionListener(e -> deleteSelected());
        }

        private void refreshList() {
            model.setRowCount(0);
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT id, judul, isi, gambar FROM materi")) {
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Vector<Object> row = new Vector<>();
                        row.add(rs.getInt("id"));
                        row.add(rs.getString("judul"));
                        row.add(rs.getString("isi"));
                        row.add(rs.getString("gambar"));
                        model.addRow(row);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal load materi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void openAddDialog() {
            JDialog dlg = new JDialog(this, "Tambah Materi", true);
            dlg.setSize(480, 360);
            dlg.setLocationRelativeTo(this);
            JPanel p = new JPanel(null);

            JLabel lJudul = new JLabel("Judul:"); lJudul.setBounds(12,12,80,24); p.add(lJudul);
            JTextField txtJudul = new JTextField(); txtJudul.setBounds(100,12,350,24); p.add(txtJudul);

            JLabel lIsi = new JLabel("Isi:"); lIsi.setBounds(12,52,80,24); p.add(lIsi);
            JTextArea txtIsi = new JTextArea(); JScrollPane spIsi = new JScrollPane(txtIsi); spIsi.setBounds(100,52,350,180); p.add(spIsi);

            JLabel lGambar = new JLabel("Gambar:"); lGambar.setBounds(12,250,80,24); p.add(lGambar);
            JTextField txtGambar = new JTextField(); txtGambar.setBounds(100,250,260,24); p.add(txtGambar);
            JButton bChoose = new JButton("Browse"); bChoose.setBounds(370,250,80,24); p.add(bChoose);
            bChoose.addActionListener(ev -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    txtGambar.setText(fc.getSelectedFile().getAbsolutePath());
                }
            });

            JButton bSave = new JButton("Save"); bSave.setBounds(260,290,90,30); p.add(bSave);
            JButton bCancel = new JButton("Cancel"); bCancel.setBounds(360,290,90,30); p.add(bCancel);

            bSave.addActionListener(ev -> {
                String judul = txtJudul.getText().trim();
                String isi = txtIsi.getText().trim();
                String gambar = txtGambar.getText().trim();
                if (judul.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Judul wajib diisi."); return; }
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("INSERT INTO materi(judul, isi, gambar) VALUES(?,?,?)")) {
                    pst.setString(1, judul);
                    pst.setString(2, isi);
                    pst.setString(3, gambar.isBlank() ? null : gambar);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dlg, "Materi ditambahkan.");
                    dlg.dispose();
                    refreshList();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            bCancel.addActionListener(ev -> dlg.dispose());

            dlg.add(p);
            dlg.setVisible(true);
        }

        private void deleteSelected() {
            int r = table.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(this, "Pilih materi yang akan dihapus."); return; }
            int id = (int) model.getValueAt(r, 0);
            int ok = JOptionPane.showConfirmDialog(this, "Hapus materi ID " + id + " ?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("DELETE FROM materi WHERE id = ?")) {
                pst.setInt(1, id);
                int u = pst.executeUpdate();
                if (u > 0) {
                    JOptionPane.showMessageDialog(this, "Terhapus.");
                    refreshList();
                } else JOptionPane.showMessageDialog(this, "Gagal menghapus.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ---------- Video ----------
    private static class VideoManager extends JDialog {
        private final DefaultTableModel model;
        private final JTable table;

        VideoManager(JFrame owner) {
            super(owner, "Kelola Video", true);
            setSize(600, 420);
            setLocationRelativeTo(owner);

            model = new DefaultTableModel(new Object[]{"ID", "Judul", "URL"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            table = new JTable(model);
            refreshList();

            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton bAdd = new JButton("Add"), bDelete = new JButton("Delete");
            bottom.add(bAdd); bottom.add(bDelete);
            add(bottom, BorderLayout.SOUTH);

            bAdd.addActionListener(e -> {
                JTextField txtJudul = new JTextField();
                JTextField txtUrl = new JTextField();
                Object[] form = {"Judul:", txtJudul, "URL:", txtUrl};
                int res = JOptionPane.showConfirmDialog(this, form, "Tambah Video", JOptionPane.OK_CANCEL_OPTION);
                if (res == JOptionPane.OK_OPTION) {
                    String judul = txtJudul.getText().trim();
                    String url = txtUrl.getText().trim();
                    if (judul.isEmpty() || url.isEmpty()) { JOptionPane.showMessageDialog(this, "Judul & URL wajib."); return; }
                    try (Connection conn = Koneksi.getKoneksi();
                         PreparedStatement pst = conn.prepareStatement("INSERT INTO video(judul, url) VALUES(?,?)")) {
                        pst.setString(1, judul); pst.setString(2, url);
                        pst.executeUpdate();
                        refreshList();
                    } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
                }
            });

            bDelete.addActionListener(e -> {
                int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this,"Pilih baris."); return; }
                int id = (int) model.getValueAt(r,0);
                if (JOptionPane.showConfirmDialog(this,"Hapus video ID " + id + "?", "Konf", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try (Connection conn = Koneksi.getKoneksi();
                         PreparedStatement pst = conn.prepareStatement("DELETE FROM video WHERE id = ?")) {
                        pst.setInt(1, id); pst.executeUpdate(); refreshList();
                    } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
                }
            });
        }

        private void refreshList() {
            model.setRowCount(0);
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT id, judul, url FROM video")) {
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) model.addRow(new Object[]{rs.getInt("id"), rs.getString("judul"), rs.getString("url")});
                }
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Gagal load: "+ex.getMessage()); }
        }
    }

    // ---------- Kuis ----------
    private static class KuisManager extends JDialog {
        private final DefaultTableModel model;
        private final JTable table;

        KuisManager(JFrame owner) {
            super(owner, "Kelola Kuis", true);
            setSize(900, 420);
            setLocationRelativeTo(owner);

            // tambahkan kolom Gambar di tabel
            model = new DefaultTableModel(new Object[]{"ID", "Soal", "Jawaban Kunci", "Gambar"}, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            table = new JTable(model);
            refreshList();

            add(new JScrollPane(table), BorderLayout.CENTER);

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton bAdd = new JButton("Add"), bDelete = new JButton("Delete"), bDetail = new JButton("Edit/View");
            bottom.add(bDetail); bottom.add(bAdd); bottom.add(bDelete);
            add(bottom, BorderLayout.SOUTH);

            bAdd.addActionListener(e -> openAddDialog());
            bDelete.addActionListener(e -> deleteSelected());
            bDetail.addActionListener(e -> viewDetail());
        }

        private void refreshList() {
            model.setRowCount(0);
            try (Connection conn = Koneksi.getKoneksi();
                 // ambil juga kolom gambar
                 PreparedStatement pst = conn.prepareStatement("SELECT id, soal, kunci_jawaban, gambar FROM kuis")) {
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        model.addRow(new Object[]{
                                rs.getInt("id"),
                                rs.getString("soal"),
                                rs.getString("kunci_jawaban"),
                                rs.getString("gambar")
                        });
                    }
                }
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Gagal load: "+ex.getMessage()); }
        }

        private void openAddDialog() {
            JDialog dlg = new JDialog(this, "Tambah Soal", true);
            dlg.setSize(760, 520);
            dlg.setLocationRelativeTo(this);
            JPanel p = new JPanel(null);

            JLabel lSoal = new JLabel("Soal:"); lSoal.setBounds(12,12,80,24); p.add(lSoal);
            JTextArea txtSoal = new JTextArea(); JScrollPane spSoal = new JScrollPane(txtSoal); spSoal.setBounds(100,12,640,160); p.add(spSoal);

            JLabel lOpsiA = new JLabel("Opsi A:"); lOpsiA.setBounds(12,190,80,24); p.add(lOpsiA);
            JTextField txtA = new JTextField(); txtA.setBounds(100,190,300,24); p.add(txtA);

            JLabel lOpsiB = new JLabel("Opsi B:"); lOpsiB.setBounds(420,190,80,24); p.add(lOpsiB);
            JTextField txtB = new JTextField(); txtB.setBounds(500,190,240,24); p.add(txtB);

            JLabel lOpsiC = new JLabel("Opsi C:"); lOpsiC.setBounds(12,225,80,24); p.add(lOpsiC);
            JTextField txtC = new JTextField(); txtC.setBounds(100,225,300,24); p.add(txtC);

            JLabel lOpsiD = new JLabel("Opsi D:"); lOpsiD.setBounds(420,225,80,24); p.add(lOpsiD);
            JTextField txtD = new JTextField(); txtD.setBounds(500,225,240,24); p.add(txtD);

            JLabel lKunci = new JLabel("Kunci:"); lKunci.setBounds(12,260,80,24); p.add(lKunci);
            JTextField txtKunci = new JTextField(); txtKunci.setBounds(100,260,40,24); p.add(txtKunci);

            JLabel lJawab = new JLabel("Jawaban (opsional):"); lJawab.setBounds(160,260,160,24); p.add(lJawab);
            JTextField txtJawab = new JTextField(); txtJawab.setBounds(320,260,420,24); p.add(txtJawab);

            // Gambar upload
            JLabel lGambar = new JLabel("Gambar (opsional):"); lGambar.setBounds(12,300,120,24); p.add(lGambar);
            JTextField txtGambar = new JTextField(); txtGambar.setBounds(140,300,420,24); p.add(txtGambar);
            JButton bBrowse = new JButton("Browse"); bBrowse.setBounds(570,300,80,24); p.add(bBrowse);
            bBrowse.addActionListener(ev -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    txtGambar.setText(fc.getSelectedFile().getAbsolutePath());
                }
            });

            // preview kecil
            JLabel lPreview = new JLabel();
            lPreview.setBounds(640,12,100,100);
            lPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            p.add(lPreview);

            txtGambar.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    String path = txtGambar.getText().trim();
                    if (!path.isBlank()) {
                        try {
                            ImageIcon ic = new ImageIcon(path);
                            if (ic.getIconWidth() > 0) {
                                Image scaled = ic.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                                lPreview.setIcon(new ImageIcon(scaled));
                            } else {
                                lPreview.setIcon(null);
                            }
                        } catch (Exception ex) {
                            lPreview.setIcon(null);
                        }
                    } else {
                        lPreview.setIcon(null);
                    }
                }
            });

            JButton bSave = new JButton("Save"); bSave.setBounds(520,420,90,30); p.add(bSave);
            JButton bCancel = new JButton("Cancel"); bCancel.setBounds(620,420,90,30); p.add(bCancel);

            bSave.addActionListener(ev -> {
                String soal = txtSoal.getText().trim();
                String a = txtA.getText().trim();
                String b = txtB.getText().trim();
                String c = txtC.getText().trim();
                String d = txtD.getText().trim();
                String k = txtKunci.getText().trim();
                String jaw = txtJawab.getText().trim();
                String gambar = txtGambar.getText().trim();

                if (soal.isEmpty() || k.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Soal & Kunci minimal diisi."); return; }
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement(
                             "INSERT INTO kuis(soal, jawaban, opsi_a, opsi_b, opsi_c, opsi_d, kunci_jawaban, gambar) VALUES(?,?,?,?,?,?,?,?)")) {
                    pst.setString(1, soal);
                    pst.setString(2, jaw.isBlank() ? null : jaw);
                    pst.setString(3, a.isBlank() ? null : a);
                    pst.setString(4, b.isBlank() ? null : b);
                    pst.setString(5, c.isBlank() ? null : c);
                    pst.setString(6, d.isBlank() ? null : d);
                    pst.setString(7, k.substring(0,1).toUpperCase());
                    pst.setString(8, gambar.isBlank() ? null : gambar);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dlg, "Soal ditambahkan.");
                    dlg.dispose();
                    refreshList();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(dlg, "Error: "+ex.getMessage()); }
            });

            bCancel.addActionListener(ev -> dlg.dispose());

            dlg.add(p);
            dlg.setVisible(true);
        }

        private void deleteSelected() {
            int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this,"Pilih soal."); return; }
            int id = (int) model.getValueAt(r,0);
            if (JOptionPane.showConfirmDialog(this,"Hapus soal ID " + id + "?", "Konf", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("DELETE FROM kuis WHERE id = ?")) {
                    pst.setInt(1, id); pst.executeUpdate(); refreshList();
                } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
            }
        }

        private void viewDetail() {
            int r = table.getSelectedRow(); if (r < 0) { JOptionPane.showMessageDialog(this,"Pilih soal."); return; }
            int id = (int) model.getValueAt(r,0);
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT * FROM kuis WHERE id = ?")) {
                pst.setInt(1, id);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        String soal = rs.getString("soal");
                        String jaw = rs.getString("jawaban");
                        String a = rs.getString("opsi_a");
                        String b = rs.getString("opsi_b");
                        String c = rs.getString("opsi_c");
                        String d = rs.getString("opsi_d");
                        String k = rs.getString("kunci_jawaban");
                        String gambar = rs.getString("gambar");

                        // build panel with text + optional image preview
                        JPanel panel = new JPanel(new BorderLayout(12,12));
                        JTextArea ta = new JTextArea();
                        ta.setEditable(false);
                        StringBuilder sb = new StringBuilder();
                        sb.append("Soal:\n").append(soal).append("\n\n");
                        sb.append("A: ").append(a).append("\n");
                        sb.append("B: ").append(b).append("\n");
                        sb.append("C: ").append(c).append("\n");
                        sb.append("D: ").append(d).append("\n\n");
                        sb.append("Kunci: ").append(k).append("\n");
                        sb.append("Jawaban tersimpan: ").append(jaw).append("\n");
                        ta.setText(sb.toString());
                        ta.setLineWrap(true);
                        ta.setWrapStyleWord(true);

                        panel.add(new JScrollPane(ta), BorderLayout.CENTER);

                        if (gambar != null && !gambar.isBlank()) {
                            try {
                                ImageIcon ic = new ImageIcon(gambar);
                                if (ic.getIconWidth() > 0) {
                                    Image scaled = ic.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH);
                                    JLabel pic = new JLabel(new ImageIcon(scaled));
                                    pic.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                                    panel.add(pic, BorderLayout.EAST);
                                }
                            } catch (Exception ex) {
                                // ignore image errors
                            }
                        }

                        panel.setPreferredSize(new Dimension(800, 360));
                        JOptionPane.showMessageDialog(this, panel, "Detail Soal ID " + id, JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage()); }
        }
    }

    // ---------- Diskusi (threaded) ----------
    private static class DiskusiManager extends JDialog {
        private final int currentUserId;
        private final JPanel threadPanel;
        private final JScrollPane scrollPane;

        DiskusiManager(JFrame owner, int currentUserId) {
            super(owner, "Forum Diskusi (Threaded)", true);
            this.currentUserId = currentUserId;
            setSize(1000, 620);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());

            ensureTableExists();

            // Top toolbar
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton btnRefresh = new JButton("Refresh");
            JButton btnNew = new JButton("New Thread");
            JButton btnDelete = new JButton("Delete By ID");
            top.add(btnRefresh);
            top.add(btnNew);
            top.add(btnDelete);
            add(top, BorderLayout.NORTH);

            // Center: thread area (vertical)
            threadPanel = new JPanel();
            threadPanel.setLayout(new BoxLayout(threadPanel, BoxLayout.Y_AXIS));
            threadPanel.setBackground(Color.WHITE);
            scrollPane = new JScrollPane(threadPanel);
            add(scrollPane, BorderLayout.CENTER);

            // Bottom: quick help / info
            JLabel info = new JLabel("Click Reply to respond. Preview image or copy text from a message.");
            info.setBorder(new EmptyBorder(6,6,6,6));
            add(info, BorderLayout.SOUTH);

            // events
            btnRefresh.addActionListener(e -> reloadAndRender());
            btnNew.addActionListener(e -> openNewThreadDialog());
            btnDelete.addActionListener(e -> deleteSelectedThread());

            // load & show
            reloadAndRender();
        }

        // Ensure DB table exists
        private void ensureTableExists() {
            String ddl = "CREATE TABLE IF NOT EXISTS diskusi (\n" +
                    "  id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                    "  user_id INT NULL,\n" +
                    "  author VARCHAR(120) NULL,\n" +
                    "  parent_id INT NULL,\n" +
                    "  pertanyaan TEXT NULL,\n" +
                    "  gambar VARCHAR(512) NULL,\n" +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP\n" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement(ddl)) {
                pst.execute();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        // Load all messages and render as threaded view
        private void reloadAndRender() {
            java.util.List<Message> all = new java.util.ArrayList<>();
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT id, user_id, author, parent_id, pertanyaan, gambar, created_at FROM diskusi ORDER BY created_at ASC");
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Message m = new Message();
                    m.id = rs.getInt("id");
                    m.userId = rs.getObject("user_id") == null ? -1 : rs.getInt("user_id");
                    m.author = rs.getString("author");
                    m.parentId = rs.getObject("parent_id") == null ? -1 : rs.getInt("parent_id");
                    m.text = rs.getString("pertanyaan");
                    m.gambar = rs.getString("gambar");
                    m.createdAt = rs.getTimestamp("created_at");
                    all.add(m);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal load diskusi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // build tree map parent -> children
            java.util.Map<Integer, java.util.List<Message>> children = new java.util.HashMap<>();
            java.util.List<Message> roots = new java.util.ArrayList<>();
            for (Message m : all) {
                children.computeIfAbsent(m.parentId, k -> new java.util.ArrayList<>()).add(m);
                if (m.parentId == -1) roots.add(m);
            }

            // render UI
            threadPanel.removeAll();
            threadPanel.revalidate();
            threadPanel.repaint();

            // sort roots by created_at descending (latest top)
            roots.sort((a,b) -> b.createdAt.compareTo(a.createdAt));

            for (Message root : roots) {
                threadPanel.add(makeMessagePanel(root, 0, children));
                threadPanel.add(Box.createVerticalStrut(8));
            }

            // spacer
            threadPanel.add(Box.createVerticalStrut(12));
            SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
        }

        // recursive panel creation for message + its children
        private JPanel makeMessagePanel(Message m, int indent, java.util.Map<Integer, java.util.List<Message>> childrenMap) {
            JPanel p = new JPanel(new BorderLayout());
            p.setBackground(new Color(250,250,250));
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(6, 12 + indent*30, 6, 12),
                    BorderFactory.createLineBorder(new Color(220,220,220))
            ));

            // header: author + time + action buttons
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            String author = m.author != null ? m.author : (m.userId>0 ? ("User#" + m.userId) : "Anonymous");
            JLabel lblMeta = new JLabel("<html><b>" + escapeHtml(author) + "</b> &nbsp; <i>" + m.createdAt + "</i></html>");
            header.add(lblMeta, BorderLayout.WEST);

            JPanel hActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            hActions.setOpaque(false);
            JButton btnReply = new JButton("Reply");
            JButton btnPreview = new JButton("Image");
            JButton btnCopy = new JButton("Copy");
            hActions.add(btnReply);
            hActions.add(btnPreview);
            hActions.add(btnCopy);
            header.add(hActions, BorderLayout.EAST);

            p.add(header, BorderLayout.NORTH);

            // body: text + optional image
            JTextArea ta = new JTextArea(m.text == null ? "" : m.text);
            ta.setLineWrap(true);
            ta.setWrapStyleWord(true);
            ta.setEditable(false);
            ta.setBackground(new Color(250,250,250));
            ta.setBorder(new EmptyBorder(8,8,8,8));

            JPanel body = new JPanel(new BorderLayout());
            body.setOpaque(false);
            body.add(ta, BorderLayout.CENTER);

            if (m.gambar != null && !m.gambar.isBlank()) {
                try {
                    File f = new File(m.gambar);
                    if (f.exists()) {
                        ImageIcon ic = new ImageIcon(m.gambar);
                        Image img = ic.getImage();
                        int w = Math.min(ic.getIconWidth(), 240);
                        int h = (int)((double)ic.getIconHeight() / ic.getIconWidth() * w);
                        Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                        JLabel pic = new JLabel(new ImageIcon(scaled));
                        pic.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                        body.add(pic, BorderLayout.EAST);
                    }
                } catch (Exception ex) {
                    // ignore image errors
                }
            }

            p.add(body, BorderLayout.CENTER);

            // actions listeners
            btnReply.addActionListener(ev -> openReplyDialog(m.id, m));
            btnPreview.addActionListener(ev -> {
                if (m.gambar == null || m.gambar.isBlank()) {
                    JOptionPane.showMessageDialog(this, "Tidak ada gambar pada pesan ini.");
                    return;
                }
                File f = new File(m.gambar);
                if (!f.exists()) { JOptionPane.showMessageDialog(this, "File gambar tidak ditemukan: " + m.gambar); return; }
                ImageIcon ic = new ImageIcon(m.gambar);
                JLabel lbl = new JLabel(ic);
                JScrollPane sp = new JScrollPane(lbl);
                sp.setPreferredSize(new Dimension(Math.min(ic.getIconWidth()+20, 900), Math.min(ic.getIconHeight()+20, 600)));
                JOptionPane.showMessageDialog(this, sp, "Preview Gambar", JOptionPane.PLAIN_MESSAGE);
            });
            btnCopy.addActionListener(ev -> {
                StringSelection sel = new StringSelection(m.text == null ? "" : m.text);
                Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
                cb.setContents(sel, null);
                JOptionPane.showMessageDialog(this, "Teks disalin ke clipboard.");
            });

            // render children (replies)
            java.util.List<Message> kids = childrenMap.getOrDefault(m.id, new java.util.ArrayList<>());
            // sort by created_at ascending so replies appear in order
            kids.sort((a,b) -> a.createdAt.compareTo(b.createdAt));
            if (!kids.isEmpty()) {
                JPanel kidsPanel = new JPanel();
                kidsPanel.setLayout(new BoxLayout(kidsPanel, BoxLayout.Y_AXIS));
                kidsPanel.setOpaque(false);
                for (Message child : kids) {
                    kidsPanel.add(makeMessagePanel(child, indent+1, childrenMap));
                    kidsPanel.add(Box.createVerticalStrut(6));
                }
                p.add(kidsPanel, BorderLayout.SOUTH);
            }

            return p;
        }

        // dialog: new thread
        private void openNewThreadDialog() {
            JDialog dlg = new JDialog(this, "New Thread", true);
            dlg.setSize(640, 420);
            dlg.setLocationRelativeTo(this);
            JPanel p = new JPanel(null);

            JLabel lTxt = new JLabel("Pesan:");
            lTxt.setBounds(12, 12, 80, 24);
            p.add(lTxt);
            JTextArea ta = new JTextArea();
            JScrollPane sp = new JScrollPane(ta);
            sp.setBounds(100, 12, 520, 220);
            p.add(sp);

            JLabel lG = new JLabel("Gambar (path):");
            lG.setBounds(12, 250, 100, 24);
            p.add(lG);
            JTextField txtG = new JTextField();
            txtG.setBounds(120, 250, 380, 24);
            p.add(txtG);
            JButton bBrowse = new JButton("Browse");
            bBrowse.setBounds(510, 250, 110, 24);
            p.add(bBrowse);
            bBrowse.addActionListener(ev -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    File sel = fc.getSelectedFile();
                    // copy to uploads/diskusi and save relative path
                    try {
                        String saved = saveImageFile(sel);
                        txtG.setText(saved);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        txtG.setText(sel.getAbsolutePath());
                    }
                }
            });

            JButton bSave = new JButton("Post");
            bSave.setBounds(420, 320, 90, 30);
            JButton bCancel = new JButton("Cancel");
            bCancel.setBounds(520, 320, 90, 30);
            p.add(bSave); p.add(bCancel);

            bCancel.addActionListener(ev -> dlg.dispose());

            bSave.addActionListener(ev -> {
                String text = ta.getText().trim();
                String g = txtG.getText().trim();
                if (text.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Pesan kosong."); return; }
                // get author name from users table if possible
                String author = fetchUserName(currentUserId);
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("INSERT INTO diskusi(user_id, author, parent_id, pertanyaan, gambar) VALUES(?,?,?,?,?)")) {
                    if (currentUserId > 0) pst.setInt(1, currentUserId); else pst.setNull(1, Types.INTEGER);
                    pst.setString(2, author);
                    pst.setNull(3, Types.INTEGER); // root
                    pst.setString(4, text);
                    pst.setString(5, g.isBlank() ? null : g);
                    pst.executeUpdate();
                    dlg.dispose();
                    reloadAndRender();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dlg, "Error saat post: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            dlg.add(p);
            dlg.setVisible(true);
        }

        // reply dialog: parentId given
        private void openReplyDialog(int parentId, Message parentMessage) {
            JDialog dlg = new JDialog(this, "Reply to #" + parentId, true);
            dlg.setSize(640, 420);
            dlg.setLocationRelativeTo(this);
            JPanel p = new JPanel(null);

            JLabel lTo = new JLabel("Balas untuk:");
            lTo.setBounds(12, 12, 80, 24);
            p.add(lTo);
            JTextArea taParent = new JTextArea(parentMessage.text);
            taParent.setEditable(false);
            JScrollPane spParent = new JScrollPane(taParent);
            spParent.setBounds(100, 12, 520, 120);
            p.add(spParent);

            JLabel lTxt = new JLabel("Jawaban:");
            lTxt.setBounds(12, 150, 80, 24);
            p.add(lTxt);
            JTextArea ta = new JTextArea();
            JScrollPane sp = new JScrollPane(ta);
            sp.setBounds(100, 150, 520, 140);
            p.add(sp);

            JLabel lG = new JLabel("Gambar (path):");
            lG.setBounds(12, 300, 100, 24);
            p.add(lG);
            JTextField txtG = new JTextField();
            txtG.setBounds(120, 300, 380, 24);
            p.add(txtG);
            JButton bBrowse = new JButton("Browse");
            bBrowse.setBounds(510, 300, 110, 24);
            p.add(bBrowse);
            bBrowse.addActionListener(ev -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                    File sel = fc.getSelectedFile();
                    try {
                        String saved = saveImageFile(sel);
                        txtG.setText(saved);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        txtG.setText(sel.getAbsolutePath());
                    }
                }
            });

            JButton bPost = new JButton("Post Reply");
            bPost.setBounds(420, 340, 100, 30);
            JButton bCancel = new JButton("Cancel");
            bCancel.setBounds(530, 340, 90, 30);
            p.add(bPost); p.add(bCancel);

            bCancel.addActionListener(ev -> dlg.dispose());

            bPost.addActionListener(ev -> {
                String text = ta.getText().trim();
                String g = txtG.getText().trim();
                if (text.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Pesan kosong."); return; }
                String author = fetchUserName(currentUserId);
                try (Connection conn = Koneksi.getKoneksi();
                     PreparedStatement pst = conn.prepareStatement("INSERT INTO diskusi(user_id, author, parent_id, pertanyaan, gambar) VALUES(?,?,?,?,?)")) {
                    if (currentUserId > 0) pst.setInt(1, currentUserId); else pst.setNull(1, Types.INTEGER);
                    pst.setString(2, author);
                    pst.setInt(3, parentId);
                    pst.setString(4, text);
                    pst.setString(5, g.isBlank() ? null : g);
                    pst.executeUpdate();
                    dlg.dispose();
                    reloadAndRender();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(dlg, "Error saat post reply: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            dlg.add(p);
            dlg.setVisible(true);
        }

        // delete selected (by id prompt)
        private void deleteSelectedThread() {
            String sid = JOptionPane.showInputDialog(this, "Masukkan ID pesan yang akan dihapus:");
            if (sid == null) return;
            try {
                int id = Integer.parseInt(sid.trim());
                if (JOptionPane.showConfirmDialog(this, "Hapus pesan ID " + id + " dan semua reply-nya?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
                    return;
                deleteRecursive(id);
                reloadAndRender();
                JOptionPane.showMessageDialog(this, "Terhapus.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID tidak valid.");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saat hapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void deleteRecursive(int id) throws SQLException {
            try (Connection conn = Koneksi.getKoneksi()) {
                try (PreparedStatement sel = conn.prepareStatement("SELECT id FROM diskusi WHERE parent_id = ?")) {
                    sel.setInt(1, id);
                    try (ResultSet rs = sel.executeQuery()) {
                        while (rs.next()) {
                            deleteRecursive(rs.getInt("id"));
                        }
                    }
                }
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM diskusi WHERE id = ?")) {
                    del.setInt(1, id);
                    del.executeUpdate();
                }
            }
        }

        // helper: fetch user display name
        private String fetchUserName(int userId) {
            if (userId <= 0) return "Guest";
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT name FROM users WHERE id = ?")) {
                pst.setInt(1, userId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) return rs.getString("name");
                }
            } catch (Exception ex) {
                // ignore
            }
            return "User#" + userId;
        }

        // copy image into uploads/diskusi and return stored path (relative to project dir)
        private String saveImageFile(File src) throws IOException {
            if (src == null || !src.exists()) throw new IOException("File tidak ditemukan");
            Path uploads = Paths.get(System.getProperty("user.dir"), "uploads", "diskusi");
            if (!Files.exists(uploads)) Files.createDirectories(uploads);
            String safeName = System.currentTimeMillis() + "_" + src.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
            Path dest = uploads.resolve(safeName);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            // return relative path so it portable
            return dest.toString();
        }

        // small raw Message holder
        private static class Message {
            int id;
            int userId;
            String author;
            int parentId;
            String text;
            String gambar;
            java.sql.Timestamp createdAt;
        }

        private static String escapeHtml(String s) {
            if (s == null) return "";
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    // -----------------------
    // Edit Profile Dialog (reuse from previous)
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

            lblPhotoPreview = new JLabel("", SwingConstants.CENTER); lblPhotoPreview.setBounds(120, 132, 140, 140);
            lblPhotoPreview.setBorder(BorderFactory.createLineBorder(new Color(200,200,200))); p.add(lblPhotoPreview);

            JButton btnChoose = new JButton("Choose..."); btnChoose.setBounds(270, 132, 150, 30); p.add(btnChoose);
            btnChoose.addActionListener(e -> choosePhoto());

            JButton btnSave = new JButton("Save"); btnSave.setBackground(new Color(34,197,94)); btnSave.setForeground(Color.WHITE); btnSave.setBounds(120, 290, 140, 36); p.add(btnSave);
            JButton btnCancel = new JButton("Cancel"); btnCancel.setBounds(280, 290, 140, 36); p.add(btnCancel);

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
                    Image scaled = ic.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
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
                                Image scaled = ic.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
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
                        if (u > 0) {
                            JOptionPane.showMessageDialog(this, "Profile & password berhasil disimpan.");
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "Gagal menyimpan profile.");
                        }
                    }
                } else {
                    try (PreparedStatement pst = conn.prepareStatement("UPDATE users SET name = ?, email = ?, photo = ? WHERE id = ?")) {
                        pst.setString(1, name);
                        pst.setString(2, email);
                        pst.setString(3, photoPath);
                        pst.setInt(4, userId);
                        int u = pst.executeUpdate();
                        if (u > 0) {
                            JOptionPane.showMessageDialog(this, "Profile berhasil disimpan.");
                            dispose();
                        } else {
                            JOptionPane.showMessageDialog(this, "Gagal menyimpan profile.");
                        }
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
