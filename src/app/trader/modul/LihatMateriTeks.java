package app.trader.modul;

import app.config.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

public class LihatMateriTeks extends JFrame {

    private int page = 1;
    private final int pageSize = 5;

    private final JPanel contentPanel;
    private final JButton btnPrev, btnNext;
    private final JLabel pageLabel;
    private final JScrollPane outerScroll;

    private final List<MateriItem> materiList = new ArrayList<>();

    public LihatMateriTeks() {
        setTitle("Materi Pembelajaran");
        setSize(900, 640);
        setMinimumSize(new Dimension(780, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // LOAD DATA
        loadDataFromDB();

        // MAIN CONTENT PANEL
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(241, 245, 249));
        contentPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        // OUTER SCROLL (kanan saja)
        outerScroll = new JScrollPane(contentPanel);
        outerScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        outerScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        outerScroll.getVerticalScrollBar().setUnitIncrement(20);
        add(outerScroll, BorderLayout.CENTER);

        // NAVIGATION PANEL
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        nav.setBackground(new Color(241, 245, 249));

        btnPrev = new JButton("← Sebelumnya");
        btnNext = new JButton("Berikutnya →");
        pageLabel = new JLabel("", SwingConstants.CENTER);

        styleButton(btnPrev);
        styleButton(btnNext);

        btnPrev.addActionListener(e -> changePage(-1));
        btnNext.addActionListener(e -> changePage(1));

        nav.add(btnPrev);
        nav.add(pageLabel);
        nav.add(btnNext);

        add(nav, BorderLayout.SOUTH);

        loadPage();
        setVisible(true);
    }

    private void styleButton(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        b.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setPreferredSize(new Dimension(150, 36));
    }

    private void changePage(int delta) {
        int totalPages = (int) Math.ceil((double) materiList.size() / pageSize);

        page += delta;
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        loadPage();
        SwingUtilities.invokeLater(() -> outerScroll.getVerticalScrollBar().setValue(0));
    }

    // Struktur data
    private static class MateriItem {
        String judul, isi, gambar;
    }

    // LOAD DATA FROM DB
    private void loadDataFromDB() {
        materiList.clear();
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement("SELECT judul, isi, gambar FROM materi ORDER BY id ASC");
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                MateriItem m = new MateriItem();
                m.judul = rs.getString("judul");
                m.isi = rs.getString("isi");
                m.gambar = rs.getString("gambar");
                materiList.add(m);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load materi: " + e.getMessage());
        }
    }

    private void loadPage() {
        contentPanel.removeAll();

        int start = (page - 1) * pageSize;
        int end = Math.min(page * pageSize, materiList.size());

        if (materiList.isEmpty()) {
            JLabel empty = new JLabel("Belum ada materi.", SwingConstants.CENTER);
            empty.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            empty.setBorder(new EmptyBorder(40, 0, 40, 0));
            contentPanel.add(empty);
        } else {
            for (int i = start; i < end; i++) {
                contentPanel.add(createMateriCard(materiList.get(i)));
                contentPanel.add(Box.createVerticalStrut(16));
            }
        }

        // Pagination update
        int totalPages = Math.max(1, (int) Math.ceil((double) materiList.size() / pageSize));
        pageLabel.setText("Halaman " + page + " / " + totalPages);

        btnPrev.setEnabled(page > 1);
        btnNext.setEnabled(page < totalPages);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createMateriCard(MateriItem m) {

        JPanel card = new JPanel(new BorderLayout(16, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210,210,210)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // TITLE
        JLabel lblJudul = new JLabel(m.judul);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        card.add(lblJudul, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(20, 10));
        center.setOpaque(false);

        // TEXT SECTION
        JEditorPane txt = new JEditorPane();
        txt.setContentType("text/html");
        txt.setEditable(false);
        txt.setOpaque(false);

        HTMLEditorKit kit = new HTMLEditorKit();
        txt.setEditorKit(kit);

        StyleSheet css = new StyleSheet();
        css.addRule("body { font-family:'Segoe UI'; font-size:14px; color:#333; }");
        kit.getStyleSheet().addStyleSheet(css);

        String html = "<html><body>" + escape(m.isi).replace("\n", "<br><br>") + "</body></html>";
        txt.setText(html);

        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.add(txt, BorderLayout.CENTER);

        // IMAGE SECTION
        JLabel img = new JLabel();
        img.setHorizontalAlignment(SwingConstants.CENTER);
        img.setVerticalAlignment(SwingConstants.TOP);
        img.setPreferredSize(new Dimension(300, 200));

        if (m.gambar != null && !m.gambar.isBlank()) {
            File f = new File(m.gambar);
            if (f.exists()) {
                ImageIcon ic = new ImageIcon(m.gambar);
                Image scaled = scale(ic.getImage(), 300, 200);
                img.setIcon(new ImageIcon(scaled));
            } else {
                img.setText("<html><i>Gambar tidak ditemukan</i></html>");
            }
        } else {
            img.setText("<html><i>Tanpa gambar</i></html>");
        }

        center.add(textPanel, BorderLayout.CENTER);
        center.add(img, BorderLayout.EAST);

        card.add(center, BorderLayout.CENTER);

        return card;
    }

    private Image scale(Image src, int maxW, int maxH) {
        int w = src.getWidth(null);
        int h = src.getHeight(null);
        if (w <= 0 || h <= 0) return src;

        double ratio = Math.min((double) maxW / w, (double) maxH / h);
        int newW = (int) (w * ratio);
        int newH = (int) (h * ratio);

        return src.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}
