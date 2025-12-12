package app.trader.kuis;

import app.config.Koneksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * KerjakanKuis
 * - Menampilkan soal pilihan ganda (A-D) dari tabel kuis
 * - Navigasi Prev / Next
 * - Submit -> nilai otomatis -> simpan ke hasil_kuis dan update progress
 *
 * Konstruktor: KerjakanKuis(int userId)
 */
public class KerjakanKuis extends JFrame {

    private final int userId;
    private final List<Question> questions = new ArrayList<>();
    private int index = 0;

    // UI
    private final JLabel lblSoalNo = new JLabel();
    private final JTextArea txtSoal = new JTextArea();
    private final JLabel lblImage = new JLabel();
    private final JRadioButton optA = new JRadioButton();
    private final JRadioButton optB = new JRadioButton();
    private final JRadioButton optC = new JRadioButton();
    private final JRadioButton optD = new JRadioButton();
    private final ButtonGroup group = new ButtonGroup();
    private final JButton btnPrev = new JButton("← Sebelumnya");
    private final JButton btnNext = new JButton("Berikutnya →");
    private final JButton btnSubmit = new JButton("Submit");

    public KerjakanKuis(int userId) {
        this.userId = userId;
        setTitle("Kerjakan Kuis");
        setSize(820, 560);
        setMinimumSize(new Dimension(700, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        loadQuestionsFromDB();
        buildUI();

        if (!questions.isEmpty()) {
            showQuestion(0);
        } else {
            JOptionPane.showMessageDialog(this, "Belum ada soal kuis di database.", "Info", JOptionPane.INFORMATION_MESSAGE);
            btnPrev.setEnabled(false);
            btnNext.setEnabled(false);
            btnSubmit.setEnabled(false);
        }

        setVisible(true);
    }

    // -------------------------
    // DATA STRUCT
    // -------------------------
    private static class Question {
        int id;
        String soal;
        String gambar; // path
        String a, b, c, d;
        String kunci;  // expected single letter "A"/"B"/"C"/"D"
        String answerSelected; // letter user selected, null if none
    }

    // -------------------------
    // LOAD FROM DB
    // -------------------------
    private void loadQuestionsFromDB() {
        questions.clear();
        String sql = "SELECT id, soal, gambar, opsi_a, opsi_b, opsi_c, opsi_d, kunci_jawaban FROM kuis ORDER BY id ASC";
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Question q = new Question();
                q.id = rs.getInt("id");
                q.soal = rs.getString("soal");
                q.gambar = rs.getString("gambar");
                q.a = rs.getString("opsi_a");
                q.b = rs.getString("opsi_b");
                q.c = rs.getString("opsi_c");
                q.d = rs.getString("opsi_d");
                String k = rs.getString("kunci_jawaban");
                q.kunci = k == null ? "" : k.trim().toUpperCase();
                q.answerSelected = null;
                questions.add(q);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load soal: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------
    // UI BUILD
    // -------------------------
    private void buildUI() {
        setLayout(new BorderLayout());
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(new EmptyBorder(12, 12, 12, 12));
        add(main, BorderLayout.CENTER);

        // Header: nomor soal
        lblSoalNo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        main.add(lblSoalNo, BorderLayout.NORTH);

        // center: soal + image side-by-side
        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setBackground(Color.WHITE);

        // text area for soal (non-editable)
        txtSoal.setLineWrap(true);
        txtSoal.setWrapStyleWord(true);
        txtSoal.setEditable(false);
        txtSoal.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSoal.setBackground(Color.WHITE);
        JScrollPane soalScroll = new JScrollPane(txtSoal, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        soalScroll.setBorder(null);
        soalScroll.setPreferredSize(new Dimension(420, 220));

        center.add(soalScroll, BorderLayout.CENTER);

        // image on right
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);
        lblImage.setVerticalAlignment(SwingConstants.TOP);
        lblImage.setPreferredSize(new Dimension(300, 220));
        lblImage.setBorder(BorderFactory.createLineBorder(new Color(220,220,220)));
        center.add(lblImage, BorderLayout.EAST);

        main.add(center, BorderLayout.CENTER);

        // options panel
        JPanel opts = new JPanel();
        opts.setLayout(new BoxLayout(opts, BoxLayout.Y_AXIS));
        opts.setBorder(new EmptyBorder(8, 8, 8, 8));
        optA.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        optB.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        optC.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        optD.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        group.add(optA); group.add(optB); group.add(optC); group.add(optD);

        opts.add(optA);
        opts.add(Box.createVerticalStrut(8));
        opts.add(optB);
        opts.add(Box.createVerticalStrut(8));
        opts.add(optC);
        opts.add(Box.createVerticalStrut(8));
        opts.add(optD);

        main.add(opts, BorderLayout.SOUTH);

        // bottom controls
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));
        add(bottom, BorderLayout.SOUTH);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        nav.add(btnPrev);
        nav.add(btnNext);
        bottom.add(nav, BorderLayout.CENTER);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightButtons.add(btnSubmit);
        bottom.add(rightButtons, BorderLayout.EAST);

        // actions
        btnPrev.addActionListener(e -> {
            saveSelectedAnswer();
            if (index > 0) {
                index--;
                showQuestion(index);
            }
        });

        btnNext.addActionListener(e -> {
            saveSelectedAnswer();
            if (index < questions.size() - 1) {
                index++;
                showQuestion(index);
            }
        });

        btnSubmit.addActionListener(e -> {
            saveSelectedAnswer();
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tidak ada soal untuk dinilai.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin submit jawaban? Setelah submit nilai akan disimpan dan tidak dapat diubah.", "Konfirmasi Submit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                submitAndSaveResults();
            }
        });

        // keyboard shortcuts: A-D choose option
        KeyAdapter keyChooser = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int kc = e.getKeyCode();
                if (kc == KeyEvent.VK_A) optA.doClick();
                else if (kc == KeyEvent.VK_B) optB.doClick();
                else if (kc == KeyEvent.VK_C) optC.doClick();
                else if (kc == KeyEvent.VK_D) optD.doClick();
                else if (kc == KeyEvent.VK_RIGHT) btnNext.doClick();
                else if (kc == KeyEvent.VK_LEFT) btnPrev.doClick();
                else if (kc == KeyEvent.VK_ENTER) btnSubmit.doClick();
            }
        };
        // attach to main frame
        this.addKeyListener(keyChooser);
        // also to controls so they can receive keys
        txtSoal.addKeyListener(keyChooser);
        optA.addKeyListener(keyChooser);
        optB.addKeyListener(keyChooser);
        optC.addKeyListener(keyChooser);
        optD.addKeyListener(keyChooser);
    }

    // -------------------------
    // SHOW QUESTION
    // -------------------------
    private void showQuestion(int idx) {
        if (questions.isEmpty()) return;
        Question q = questions.get(idx);
        lblSoalNo.setText("Soal " + (idx + 1) + " / " + questions.size());
        txtSoal.setText(q.soal == null ? "" : q.soal);

        // image
        lblImage.setIcon(null);
        if (q.gambar != null && !q.gambar.isBlank()) {
            try {
                File f = new File(q.gambar);
                if (f.exists()) {
                    BufferedImage img = ImageIO.read(f);
                    Image scaled = img.getScaledInstance(lblImage.getPreferredSize().width, -1, Image.SCALE_SMOOTH);
                    lblImage.setIcon(new ImageIcon(scaled));
                } else {
                    lblImage.setText("<html><i>Gambar tidak ditemukan</i></html>");
                }
            } catch (Exception ex) {
                lblImage.setText("<html><i>Error load gambar</i></html>");
            }
        } else {
            lblImage.setText("<html><i>Tanpa gambar</i></html>");
        }

        // options
        optA.setText("A. " + (q.a == null ? "" : q.a));
        optB.setText("B. " + (q.b == null ? "" : q.b));
        optC.setText("C. " + (q.c == null ? "" : q.c));
        optD.setText("D. " + (q.d == null ? "" : q.d));

        // restore selection if earlier answered
        group.clearSelection();
        if (q.answerSelected != null) {
            switch (q.answerSelected.toUpperCase()) {
                case "A": optA.setSelected(true); break;
                case "B": optB.setSelected(true); break;
                case "C": optC.setSelected(true); break;
                case "D": optD.setSelected(true); break;
            }
        }

        // enable/disable nav buttons
        btnPrev.setEnabled(idx > 0);
        btnNext.setEnabled(idx < questions.size() - 1);
    }

    // -------------------------
    // SAVE CURRENT SELECTION INTO model
    // -------------------------
    private void saveSelectedAnswer() {
        if (questions.isEmpty()) return;
        Question q = questions.get(index);
        if (optA.isSelected()) q.answerSelected = "A";
        else if (optB.isSelected()) q.answerSelected = "B";
        else if (optC.isSelected()) q.answerSelected = "C";
        else if (optD.isSelected()) q.answerSelected = "D";
        else q.answerSelected = null;
    }

    // -------------------------
    // SUBMIT: compute score, persist to hasil_kuis and update progress
    // -------------------------
    private void submitAndSaveResults() {
        // compute score
        int correct = 0;
        for (Question q : questions) {
            String chosen = q.answerSelected == null ? "" : q.answerSelected.trim().toUpperCase();
            String key = q.kunci == null ? "" : q.kunci.trim().toUpperCase();
            if (!key.isEmpty() && key.equals(chosen)) correct++;
        }
        int total = questions.size();
        int persen = (int) Math.round( (100.0 * correct) / (total == 0 ? 1 : total) );

        // save to hasil_kuis
        try (Connection conn = Koneksi.getKoneksi()) {
            // insert hasil_kuis
            try (PreparedStatement pIns = conn.prepareStatement("INSERT INTO hasil_kuis (user_id, skor) VALUES (?, ?)")) {
                pIns.setInt(1, userId);
                pIns.setInt(2, correct);
                pIns.executeUpdate();
            }

            // update or insert progress table
            // if a row for this user exists -> update persen, else insert new
            try (PreparedStatement pCheck = conn.prepareStatement("SELECT id FROM progress WHERE user_id = ?")) {
                pCheck.setInt(1, userId);
                try (ResultSet rs = pCheck.executeQuery()) {
                    if (rs.next()) {
                        try (PreparedStatement pUpd = conn.prepareStatement("UPDATE progress SET persen = ? WHERE user_id = ?")) {
                            pUpd.setInt(1, persen);
                            pUpd.setInt(2, userId);
                            pUpd.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement pIns = conn.prepareStatement("INSERT INTO progress (user_id, persen) VALUES (?, ?)")) {
                            pIns.setInt(1, userId);
                            pIns.setInt(2, persen);
                            pIns.executeUpdate();
                        }
                    }
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal menyimpan hasil: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // show result
        JOptionPane.showMessageDialog(this, String.format("Selesai! Skor Anda: %d / %d\nProgress disimpan: %d%%", correct, total, persen), "Hasil Kuis", JOptionPane.INFORMATION_MESSAGE);

        // disable submit to prevent double submit
        btnSubmit.setEnabled(false);

        // close window (opsional) — user mungkin ingin tetap lihat hasil; biarkan menutup
        dispose();
    }
}
