package app.trader.diskusi;

import app.config.Koneksi;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * DiskusiTrader
 * - menampilkan daftar thread (root messages) dari tabel `diskusi`
 * - trader bisa post new question (parent_id = NULL)
 * - trader bisa membuka thread untuk melihat replies & membalas
 *
 * Perbaikan:
 * - loadMessagesForThread mengambil semua descendant (BFS)
 * - renderMessagesIntoPanel merender ulang panel dan bisa dipanggil setelah post reply
 * - openReplyDialogInThread menerima callback refresh sehingga thread yang sedang terbuka
 *   langsung menampilkan balasan baru tanpa perlu ditutup/dibuka ulang.
 */
public class DiskusiTrader extends JFrame {

    private final int currentUserId;
    private final DefaultListModel<ThreadItem> listModel = new DefaultListModel<>();
    private final JList<ThreadItem> listThreads = new JList<>(listModel);
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnNew = new JButton("New Question");

    public DiskusiTrader(int currentUserId) {
        this.currentUserId = currentUserId;
        initUI();
        loadThreads();
    }

    private void initUI() {
        setTitle("Diskusi - Tanya Mentor");
        setSize(720, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(btnRefresh);
        top.add(btnNew);

        listThreads.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listThreads.setCellRenderer(new ThreadCellRenderer());
        JScrollPane sp = new JScrollPane(listThreads);

        add(top, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);

        // actions
        btnRefresh.addActionListener(e -> loadThreads());
        btnNew.addActionListener(e -> openNewQuestionDialog());

        listThreads.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ThreadItem sel = listThreads.getSelectedValue();
                    if (sel != null) openThreadWindow(sel.id);
                }
            }
        });
    }

    // load root threads (parent_id IS NULL) with preview
    private void loadThreads() {
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            String sql = "SELECT id, author, pertanyaan, gambar, created_at FROM diskusi WHERE parent_id IS NULL ORDER BY created_at DESC";
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ThreadItem it = new ThreadItem();
                    it.id = rs.getInt("id");
                    it.author = rs.getString("author");
                    String text = rs.getString("pertanyaan");
                    it.preview = (text == null ? "" : (text.length() > 140 ? text.substring(0, 140) + "..." : text));
                    it.createdAt = rs.getTimestamp("created_at");
                    it.gambar = rs.getString("gambar");
                    listModel.addElement(it);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal load diskusi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // New question dialog (root)
    private void openNewQuestionDialog() {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = makeModalDialog(parentWindow, "New Question");
        dlg.setSize(600, 420);
        dlg.setLocationRelativeTo(parentWindow);
        JPanel p = new JPanel(null);

        JLabel lTxt = new JLabel("Pertanyaan:");
        lTxt.setBounds(12, 12, 80, 24); p.add(lTxt);
        JTextArea ta = new JTextArea();
        JScrollPane sp = new JScrollPane(ta);
        sp.setBounds(100, 12, 480, 240);
        p.add(sp);

        JLabel lG = new JLabel("Gambar (path):");
        lG.setBounds(12, 270, 100, 24); p.add(lG);
        JTextField txtG = new JTextField();
        txtG.setBounds(120, 270, 380, 24); p.add(txtG);
        JButton bBrowse = new JButton("Browse");
        bBrowse.setBounds(510, 270, 70, 24); p.add(bBrowse);
        bBrowse.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                txtG.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JButton bPost = new JButton("Post");
        bPost.setBounds(380, 320, 90, 30);
        JButton bCancel = new JButton("Cancel");
        bCancel.setBounds(490, 320, 90, 30);
        p.add(bPost); p.add(bCancel);

        bCancel.addActionListener(ev -> dlg.dispose());

        bPost.addActionListener(ev -> {
            String text = ta.getText().trim();
            String g = txtG.getText().trim();
            if (text.isEmpty()) { JOptionPane.showMessageDialog(dlg, "Pertanyaan kosong."); return; }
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
                loadThreads();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dlg, "Error saat post: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.add(p);
        dlg.setVisible(true);
    }

    // ---------------------------
    // Helpers: load & render messages
    // ---------------------------

    /**
     * Load all messages for a thread (root + all descendants) using BFS.
     * Returns chronological list sorted by created_at ASC.
     */
    private List<Message> loadMessagesForThread(int threadId) throws SQLException {
        List<Message> result = new ArrayList<>();

        try (Connection conn = Koneksi.getKoneksi()) {
            // get the root row
            String fetchById = "SELECT id, user_id, author, parent_id, pertanyaan, gambar, created_at FROM diskusi WHERE id = ?";
            try (PreparedStatement pst = conn.prepareStatement(fetchById)) {
                pst.setInt(1, threadId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        Message root = mapRowToMessage(rs);
                        result.add(root);
                    } else {
                        return result; // no such thread
                    }
                }
            }

            // BFS over parent-child relation: iteratively fetch children
            Deque<Integer> queue = new ArrayDeque<>();
            queue.add(threadId);
            Set<Integer> seen = new HashSet<>();
            seen.add(threadId);
            String fetchChildren = "SELECT id, user_id, author, parent_id, pertanyaan, gambar, created_at FROM diskusi WHERE parent_id = ? ORDER BY created_at ASC";
            try (PreparedStatement pstChild = conn.prepareStatement(fetchChildren)) {
                while (!queue.isEmpty()) {
                    int pid = queue.poll();
                    pstChild.setInt(1, pid);
                    try (ResultSet crs = pstChild.executeQuery()) {
                        while (crs.next()) {
                            int cid = crs.getInt("id");
                            if (seen.contains(cid)) continue;
                            Message cm = mapRowToMessage(crs);
                            result.add(cm);
                            seen.add(cid);
                            queue.add(cid);
                        }
                    }
                }
            }
        }

        // Ensure chronological order across all messages
        result.sort((a,b) -> {
            Timestamp ta = a.createdAt, tb = b.createdAt;
            if (ta == null && tb == null) return 0;
            if (ta == null) return -1;
            if (tb == null) return 1;
            return ta.compareTo(tb);
        });

        return result;
    }

    private Message mapRowToMessage(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.id = rs.getInt("id");
        m.userId = rs.getObject("user_id") == null ? -1 : rs.getInt("user_id");
        m.author = rs.getString("author");
        m.parentId = rs.getObject("parent_id") == null ? -1 : rs.getInt("parent_id");
        m.text = rs.getString("pertanyaan");
        m.gambar = rs.getString("gambar");
        m.createdAt = rs.getTimestamp("created_at");
        return m;
    }

    // render list of messages into panel (flat chronological list but visual indent for parent-child)
    private void renderMessagesIntoPanel(List<Message> messages, JPanel panel, JDialog ownerDialog, int threadId) {
        panel.removeAll();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        // Build maps for parent->children to render hierarchy
        Map<Integer, List<Message>> children = new HashMap<>();
        Message root = null;
        for (Message m : messages) {
            children.computeIfAbsent(m.parentId, k -> new ArrayList<>()).add(m);
            if (m.parentId == -1) root = m;
        }
        // sort children lists by createdAt
        for (List<Message> lst : children.values()) {
            lst.sort(Comparator.comparing(a -> a.createdAt == null ? new Timestamp(0) : a.createdAt));
        }

        if (root != null) {
            renderMessageRecursive(panel, root, 0, children, ownerDialog, threadId);
        } else {
            panel.add(new JLabel("Thread tidak ditemukan."));
        }

        panel.revalidate();
        panel.repaint();
    }

    // recursive render helper (uses indent level)
    private void renderMessageRecursive(JPanel parentPanel, Message m, int indentLevel, Map<Integer, List<Message>> childrenMap, JDialog dlg, int threadId) {
        JPanel pMsg = new JPanel(new BorderLayout());
        pMsg.setBorder(new EmptyBorder(8, 8 + indentLevel * 24, 8, 8));
        pMsg.setBackground(new Color(250, 250, 250));
        pMsg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));

        String author = (m.author == null || m.author.isBlank()) ? fetchUserName(m.userId) : m.author;
        String time = m.createdAt == null ? "" : m.createdAt.toString();
        JLabel meta = new JLabel("<html><b>" + escapeHtml(author) + "</b> &nbsp; <i>" + time + "</i></html>");
        JTextArea taBody = new JTextArea(m.text == null ? "" : m.text);
        taBody.setEditable(false);
        taBody.setLineWrap(true);
        taBody.setWrapStyleWord(true);
        taBody.setBackground(new Color(250, 250, 250));
        taBody.setBorder(new EmptyBorder(6, 6, 6, 6));
        taBody.setFocusable(false);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightActions.setOpaque(false);
        JButton btnReply = new JButton("Reply");
        JButton btnImage = new JButton("Image");
        JButton btnCopy = new JButton("Copy");
        rightActions.add(btnReply); rightActions.add(btnImage); rightActions.add(btnCopy);

        pMsg.add(meta, BorderLayout.NORTH);
        pMsg.add(taBody, BorderLayout.CENTER);
        pMsg.add(rightActions, BorderLayout.EAST);

        // image preview behavior
        if (m.gambar != null && !m.gambar.isBlank()) {
            try {
                File f = new File(m.gambar);
                if (f.exists()) {
                    ImageIcon ic = new ImageIcon(m.gambar);
                    int w = Math.min(ic.getIconWidth(), 180);
                    int h = ic.getIconWidth() == 0 ? w : (int) ((double) ic.getIconHeight() / ic.getIconWidth() * w);
                    Image scaled = ic.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
                    JLabel pic = new JLabel(new ImageIcon(scaled));
                    pic.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                    pMsg.add(pic, BorderLayout.SOUTH);
                    btnImage.addActionListener(ev -> {
                        JLabel big = new JLabel(new ImageIcon(m.gambar));
                        JScrollPane isp = new JScrollPane(big);
                        isp.setPreferredSize(new Dimension(Math.min(ic.getIconWidth() + 20, 900), Math.min(ic.getIconHeight() + 20, 600)));
                        JOptionPane.showMessageDialog(dlg, isp, "Preview Gambar", JOptionPane.PLAIN_MESSAGE);
                    });
                } else {
                    btnImage.addActionListener(ev -> JOptionPane.showMessageDialog(dlg, "File gambar tidak ditemukan: " + m.gambar));
                }
            } catch (Exception ignore) {
                btnImage.addActionListener(ev -> JOptionPane.showMessageDialog(dlg, "Error preview gambar"));
            }
        } else {
            btnImage.addActionListener(ev -> JOptionPane.showMessageDialog(dlg, "Tidak ada gambar pada pesan ini."));
        }

        btnCopy.addActionListener(ev -> {
            StringSelection sel = new StringSelection(m.text == null ? "" : m.text);
            Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
            cb.setContents(sel, null);
            JOptionPane.showMessageDialog(dlg, "Teks disalin ke clipboard.");
        });

        // open reply dialog with a refresh callback that will reload this thread and re-render panel
        btnReply.addActionListener(ev -> openReplyDialogInThread(dlg, threadId, m.id, () -> {
            try {
                List<Message> refreshed = loadMessagesForThread(threadId);
                renderMessagesIntoPanel(refreshed, parentPanel, dlg, threadId);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }));

        parentPanel.add(pMsg);
        parentPanel.add(Box.createVerticalStrut(8));

        List<Message> kids = childrenMap.get(m.id);
        if (kids != null) {
            kids.sort(Comparator.comparing(a -> a.createdAt == null ? new Timestamp(0) : a.createdAt));
            for (Message child : kids) {
                renderMessageRecursive(parentPanel, child, indentLevel + 1, childrenMap, dlg, threadId);
            }
        }
    }

    // ---------------------------
    // Thread window / Reply dialog (menggunakan helpers)
    // ---------------------------

    private void openThreadWindow(int threadId) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = makeModalDialog(parentWindow, "Thread #" + threadId);
        dlg.setSize(760, 560);
        dlg.setLocationRelativeTo(parentWindow);
        dlg.setLayout(new BorderLayout());

        JPanel panel = new JPanel();
        JScrollPane sp = new JScrollPane(panel);
        sp.getVerticalScrollBar().setUnitIncrement(16);

        // initial load + render
        try {
            List<Message> messages = loadMessagesForThread(threadId);
            renderMessagesIntoPanel(messages, panel, dlg, threadId);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load thread: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // bottom: reply to root + close
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnReplyRoot = new JButton("Reply to Thread");
        JButton btnClose = new JButton("Close");
        bottom.add(btnReplyRoot);
        bottom.add(btnClose);

        btnReplyRoot.addActionListener(ev -> openReplyDialogInThread(dlg, threadId, threadId, () -> {
            try {
                List<Message> refreshed = loadMessagesForThread(threadId);
                renderMessagesIntoPanel(refreshed, panel, dlg, threadId);
            } catch (Exception ex) { ex.printStackTrace(); }
        }));

        btnClose.addActionListener(ev -> dlg.dispose());

        dlg.add(sp, BorderLayout.CENTER);
        dlg.add(bottom, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    /**
     * open reply dialog where parentId is the message being replied to
     * refreshCallback will be invoked after successful insert (on EDT)
     */
    private void openReplyDialogInThread(Component ownerComponent, int threadId, int parentId, Runnable refreshCallback) {
        Window parentWindow = SwingUtilities.getWindowAncestor(ownerComponent);
        JDialog dlg = makeModalDialog(parentWindow, "Reply to #" + parentId);
        dlg.setSize(560, 360);
        dlg.setLocationRelativeTo(parentWindow);
        JPanel p = new JPanel(null);

        JLabel lTxt = new JLabel("Balasan:");
        lTxt.setBounds(12, 12, 80, 24); p.add(lTxt);
        JTextArea ta = new JTextArea();
        JScrollPane sp = new JScrollPane(ta);
        sp.setBounds(100, 12, 420, 200); p.add(sp);

        JLabel lG = new JLabel("Gambar (path):");
        lG.setBounds(12, 230, 100, 24); p.add(lG);
        JTextField txtG = new JTextField();
        txtG.setBounds(120, 230, 320, 24); p.add(txtG);
        JButton bBrowse = new JButton("Browse");
        bBrowse.setBounds(450, 230, 70, 24); p.add(bBrowse);
        bBrowse.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                txtG.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        JButton bPost = new JButton("Post Reply");
        bPost.setBounds(330, 270, 120, 30);
        JButton bCancel = new JButton("Cancel");
        bCancel.setBounds(460, 270, 70, 30);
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
                // refresh thread UI via callback on EDT
                if (refreshCallback != null) SwingUtilities.invokeLater(refreshCallback);
                // refresh threads list
                loadThreads();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dlg, "Error saat post reply: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.add(p);
        dlg.setVisible(true);
    }

    // overload without callback (keamanan backward compatibility)
    private void openReplyDialogInThread(Component ownerComponent, int threadId, int parentId) {
        openReplyDialogInThread(ownerComponent, threadId, parentId, null);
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

    // utility to create a modal JDialog from arbitrary Window safely
    private JDialog makeModalDialog(Window parent, String title) {
        if (parent instanceof Frame) {
            return new JDialog((Frame) parent, title, true);
        } else if (parent instanceof Dialog) {
            return new JDialog((Dialog) parent, title, true);
        } else {
            return new JDialog((Frame) null, title, true);
        }
    }

    // small holders & renderers

    private static class ThreadItem {
        int id;
        String author;
        String preview;
        Timestamp createdAt;
        String gambar;

        @Override
        public String toString() {
            return "#" + id + " - " + (author == null ? "Anonymous" : author) + " : " + (preview == null ? "" : preview);
        }
    }

    private static class Message {
        int id;
        int userId;
        String author;
        int parentId;
        String text;
        String gambar;
        Timestamp createdAt;
    }

    private static class ThreadCellRenderer extends JLabel implements ListCellRenderer<ThreadItem> {
        ThreadCellRenderer() { setOpaque(true); setBorder(new EmptyBorder(6,6,6,6)); }
        @Override
        public Component getListCellRendererComponent(JList<? extends ThreadItem> list, ThreadItem value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) return this;
            String when = value.createdAt == null ? "" : value.createdAt.toString();
            String meta = "<html><b>" + (value.author == null ? "Anon" : escapeHtml(value.author)) + "</b> &nbsp; <i>" + when + "</i><br/>"
                    + escapeHtml(value.preview == null ? "" : value.preview) + "</html>";
            setText(meta);
            setBackground(isSelected ? new Color(200,220,255) : Color.WHITE);
            setForeground(Color.BLACK);
            return this;
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

}
