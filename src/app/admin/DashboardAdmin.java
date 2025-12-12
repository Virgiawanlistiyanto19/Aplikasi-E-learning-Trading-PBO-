package app.admin;

import app.base.Dashboard;
import app.config.Koneksi;
import app.home.Home;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * DashboardAdmin:
 */
public class DashboardAdmin extends Dashboard {

    // Menambahkan field untuk currentUserId supaya Login dapat memanggil DashboardAdmin(userId)
    private int currentUserId = -1;

    private JTable tableUsers;
    private DefaultTableModel tableModel;

    private JTextField txtId, txtName, txtEmail, txtRole;
    private JButton btnEdit, btnSave, btnResetPassword, btnDelete, btnRefresh, btnLogout;

    public DashboardAdmin() {
        setTitle("PROFIDEMY | Dashboard Admin");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // panggil kontrak abstract dari base
        buildMenu();
        loadDataUsers();
    }

    /**
     * Konstruktor tambahan agar bisa dipanggil dengan userId dari Login.
     * Memanggil konstruktor no-arg untuk re-use inisialisasi, lalu menyimpan currentUserId.
     */
    public DashboardAdmin(int userId) {
        this(); 
        this.currentUserId = userId;
        // 
    }

    @Override
    public void buildMenu() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header dengan gradient 
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                Color c1 = new Color(2, 6, 23);
                Color c2 = new Color(15, 23, 42);
                g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setPreferredSize(new Dimension(0, 70));
        header.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("ADMIN PANEL - Manage Users");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));
        header.add(lblTitle, BorderLayout.WEST);

        btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Logout 
        btnLogout.addActionListener(e -> {
            try {
                new Home().setVisible(true);
            } catch (Exception ex) {
                // fallback
                JOptionPane.showMessageDialog(this, "Gagal membuka Home: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
            dispose();
        });

        JPanel hdrRight = new JPanel();
        hdrRight.setOpaque(false);
        hdrRight.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 16));
        hdrRight.add(btnLogout);
        header.add(hdrRight, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Tabel di tengah
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email", "Role"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableUsers = new JTable(tableModel);
        tableUsers.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(tableUsers);
        // konten area 
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(new Color(241, 245, 249));
        centerWrapper.add(scroll, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        // Panel form kanan
        JPanel form = new JPanel(null);
        form.setPreferredSize(new Dimension(320, 0));
        form.setBackground(new Color(241, 245, 249));

        JLabel lId = new JLabel("ID");
        lId.setBounds(12, 16, 80, 24);
        form.add(lId);
        txtId = new JTextField();
        txtId.setBounds(100, 16, 200, 24);
        txtId.setEditable(false);
        form.add(txtId);

        JLabel lName = new JLabel("Name");
        lName.setBounds(12, 52, 80, 24);
        form.add(lName);
        txtName = new JTextField();
        txtName.setBounds(100, 52, 200, 24);
        txtName.setEditable(false);
        form.add(txtName);

        JLabel lEmail = new JLabel("Email");
        lEmail.setBounds(12, 88, 80, 24);
        form.add(lEmail);
        txtEmail = new JTextField();
        txtEmail.setBounds(100, 88, 200, 24);
        txtEmail.setEditable(false);
        form.add(txtEmail);

        JLabel lRole = new JLabel("Role");
        lRole.setBounds(12, 124, 80, 24);
        form.add(lRole);
        txtRole = new JTextField();
        txtRole.setBounds(100, 124, 200, 24);
        txtRole.setEditable(false);
        form.add(txtRole);

        btnEdit = new JButton("Edit");
        btnEdit.setBounds(20, 170, 120, 36);
        form.add(btnEdit);

        btnSave = new JButton("Simpan");
        btnSave.setBounds(180, 170, 120, 36);
        btnSave.setEnabled(false);
        form.add(btnSave);

        btnResetPassword = new JButton("Reset Password");
        btnResetPassword.setBounds(20, 220, 280, 36);
        form.add(btnResetPassword);

        btnDelete = new JButton("Hapus User");
        btnDelete.setBounds(20, 270, 280, 36);
        form.add(btnDelete);

        btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(20, 320, 280, 36);
        form.add(btnRefresh);

        add(form, BorderLayout.EAST);

        // Selection listener tabel
        tableUsers.getSelectionModel().addListSelectionListener(e -> {
            int r = tableUsers.getSelectedRow();
            if (r != -1) {
                int modelRow = tableUsers.convertRowIndexToModel(r);
                txtId.setText(String.valueOf(tableModel.getValueAt(modelRow, 0)));
                txtName.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
                txtEmail.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
                txtRole.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
                txtName.setEditable(false);
                txtEmail.setEditable(false);
                txtRole.setEditable(false);
                btnSave.setEnabled(false);
                btnEdit.setEnabled(true);
            }
        });

        // tombol action
        btnEdit.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih user terlebih dahulu.");
                return;
            }
            txtName.setEditable(true);
            txtEmail.setEditable(true);
            txtRole.setEditable(true);
            btnSave.setEnabled(true);
            btnEdit.setEnabled(false);
        });

        btnSave.addActionListener(e -> updateUser());
        btnResetPassword.addActionListener(e -> resetPassword());
        btnDelete.addActionListener(e -> deleteUser());
        btnRefresh.addActionListener(e -> loadDataUsers());
    }

    private void loadDataUsers() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            try (Connection conn = Koneksi.getKoneksi();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, name, email, role FROM users ORDER BY id DESC")) {

                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("role")
                    });
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengambil data pengguna:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
    }

    private void updateUser() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih user terlebih dahulu.");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String role = txtRole.getText().trim();

        if (name.isEmpty() || email.isEmpty() || role.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Email, dan Role wajib diisi.");
            return;
        }

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement(
                     "UPDATE users SET name = ?, email = ?, role = ? WHERE id = ?")) {
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, role);
            pst.setInt(4, id);
            int updated = pst.executeUpdate();
            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Perubahan berhasil disimpan.");
                loadDataUsers();
                txtName.setEditable(false);
                txtEmail.setEditable(false);
                txtRole.setEditable(false);
                btnSave.setEnabled(false);
                btnEdit.setEnabled(true);
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan perubahan.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saat update: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void resetPassword() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih user terlebih dahulu.");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Reset password user ini ke nilai default 'password123'?",
                "Konfirmasi Reset Password",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String defaultPassword = "password123";
        try {
            String hashed = sha256(defaultPassword);
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
                pst.setString(1, hashed);
                pst.setInt(2, id);
                int up = pst.executeUpdate();
                if (up > 0) {
                    JOptionPane.showMessageDialog(this, "Password di-reset. Informasikan password default kepada user.");
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal reset password.");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saat reset password: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void deleteUser() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih user terlebih dahulu.");
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus user ini? Tindakan tidak bisa dibatalkan.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            pst.setInt(1, id);
            int del = pst.executeUpdate();
            if (del > 0) {
                JOptionPane.showMessageDialog(this, "User berhasil dihapus.");
                loadDataUsers();
                txtId.setText("");
                txtName.setText("");
                txtEmail.setText("");
                txtRole.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus user.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saat menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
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
