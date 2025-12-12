package app.trader.modul;

import app.config.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;


public class TontonVideoCourse extends JFrame {

    private final JList<VideoItem> listVideos;
    private final DefaultListModel<VideoItem> listModel;
    private final JButton btnPlay;
    private final JLabel lblTitle;

    public TontonVideoCourse() {
        setTitle("Video Course");
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());


        lblTitle = new JLabel("Daftar Video Pembelajaran", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(lblTitle, BorderLayout.NORTH);


        listModel = new DefaultListModel<>();
        listVideos = new JList<>(listModel);
        listVideos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listVideos.setCellRenderer(new VideoCellRenderer());
        JScrollPane leftScroll = new JScrollPane(listVideos);
        leftScroll.setPreferredSize(new Dimension(340, 0));
        leftScroll.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));


        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(241, 245, 249));
        leftPanel.add(leftScroll, BorderLayout.CENTER);

        btnPlay = new JButton("Play ▶");
        btnPlay.setPreferredSize(new Dimension(120, 36));
        btnPlay.setEnabled(false);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setPreferredSize(new Dimension(100, 36));

        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        leftBottom.setBackground(new Color(241, 245, 249));
        leftBottom.add(btnPlay);
        leftBottom.add(btnRefresh);
        leftPanel.add(leftBottom, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);


        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(255,255,255));
        center.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lblHeading = new JLabel("Preview", SwingConstants.LEFT);
        lblHeading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        center.add(lblHeading, BorderLayout.NORTH);

        JTextArea preview = new JTextArea();
        preview.setEditable(false);
        preview.setLineWrap(true);
        preview.setWrapStyleWord(true);
        preview.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        preview.setBackground(new Color(250,250,250));
        preview.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                new EmptyBorder(10,10,10,10)
        ));

        JScrollPane previewScroll = new JScrollPane(preview,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        center.add(previewScroll, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);


        listVideos.addListSelectionListener(e -> {
            boolean sel = listVideos.getSelectedIndex() >= 0;
            btnPlay.setEnabled(sel);
            if (!e.getValueIsAdjusting() && sel) {
                VideoItem v = listVideos.getSelectedValue();
                lblTitle.setText("Video: " + (v.judul == null ? "-" : v.judul));
                preview.setText(buildPreviewText(v));
            }
        });

        listVideos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && listVideos.getSelectedIndex() >= 0) {
                    openSelectedInBrowser();
                }
            }
        });

        btnPlay.addActionListener(e -> openSelectedInBrowser());
        btnRefresh.addActionListener(e -> {
            loadVideosFromDB();
            JOptionPane.showMessageDialog(TontonVideoCourse.this, "Daftar video diperbarui.");
        });


        loadVideosFromDB();
        if (!listModel.isEmpty()) {
            listVideos.setSelectedIndex(0);
            btnPlay.setEnabled(true);
        }


        setVisible(true);
    }

    private String buildPreviewText(VideoItem v) {
        if (v == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append("Judul: ").append(v.judul == null ? "-" : v.judul).append("\n\n");
        sb.append("URL: ").append(v.url == null ? "-" : v.url).append("\n\n");
        sb.append("Petunjuk:\nKlik Play.\n");
        return sb.toString();
    }

    private void openSelectedInBrowser() {
        VideoItem v = listVideos.getSelectedValue();
        if (v == null) return;
        String url = v.url;
        if (url == null || url.isBlank()) {
            JOptionPane.showMessageDialog(this, "URL video kosong.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String normalized = normalizeYoutubeUrl(url);

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(normalized));
            } else {

                Runtime.getRuntime().exec(new String[] { "cmd", "/c", "start", normalized });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuka browser: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private String normalizeYoutubeUrl(String raw) {
        if (raw == null) return "";
        raw = raw.trim();
        try {
            if (raw.contains("youtube.com/watch") || raw.contains("youtube.com/embed") || raw.contains("youtu.be/")) {

                if (raw.contains("youtube.com/embed/")) {
                    String id = raw.substring(raw.indexOf("embed/") + 6);
                    int q = id.indexOf("?");
                    if (q > -1) id = id.substring(0, q);
                    return "https://www.youtube.com/watch?v=" + id;
                }
                return raw;
            }

            if (raw.matches("^[A-Za-z0-9_-]{8,}$")) {
                return "https://www.youtube.com/watch?v=" + raw;
            }

            return raw;
        } catch (Exception e) {
            return raw;
        }
    }


    private void loadVideosFromDB() {
        listModel.clear();
        List<VideoItem> tmp = new ArrayList<>();

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement("SELECT id, judul, url FROM video ORDER BY id DESC");
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                VideoItem v = new VideoItem();
                v.id = rs.getInt("id");
                v.judul = rs.getString("judul");
                v.url = rs.getString("url");
                tmp.add(v);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal load daftar video: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (VideoItem v : tmp) listModel.addElement(v);

        if (!listModel.isEmpty()) {
            listVideos.setSelectedIndex(0);
            btnPlay.setEnabled(true);
        } else {
            btnPlay.setEnabled(false);
        }
    }

    
    private static class VideoItem {
        int id;
        String judul;
        String url;

        @Override
        public String toString() {
            return judul == null ? "(tanpa judul)" : judul;
        }
    }

    
    private static class VideoCellRenderer extends JPanel implements ListCellRenderer<VideoItem> {
        private final JLabel title = new JLabel();
        private final JLabel url = new JLabel();

        VideoCellRenderer() {
            setLayout(new BorderLayout(6, 2));
            title.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            url.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            url.setForeground(Color.DARK_GRAY);
            add(title, BorderLayout.NORTH);
            add(url, BorderLayout.SOUTH);
            setBorder(new EmptyBorder(8, 8, 8, 8));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends VideoItem> list, VideoItem value, int index, boolean isSelected, boolean cellHasFocus) {
            title.setText(value == null ? "" : (value.judul == null ? "(tanpa judul)" : value.judul));
            url.setText(value == null ? "" : (value.url == null ? "" : value.url));
            setBackground(isSelected ? new Color(220, 235, 255) : Color.WHITE);
            return this;
        }
    }
}
