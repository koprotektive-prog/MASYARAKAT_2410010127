package frame;

import crud.crud;
import java.awt.*;
import java.io.File;
import java.sql.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Beranda masyarakat: membuat pengaduan dan melihat riwayat + tanggapan petugas.
 */
public class frameBerandaMasyarakat extends JFrame {

    private final crud Perintah;
    private final long nik;
    private final String nama;

    private JTextArea txtIsi, txtDetail;
    private JTextField txtFoto;
    private File fotoDipilih;
    private JTable tabel;

    public frameBerandaMasyarakat(long nik, String nama) {
        this.nik = nik;
        this.nama = nama;
        Perintah = new crud();
        initComponents();
        this.setLocationRelativeTo(null);
        tampilRiwayat();
    }

    private void initComponents() {
        setTitle("Beranda Masyarakat");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // ----- header -----
        JLabel lblSelamat = new JLabel("Selamat datang, " + nama);
        lblSelamat.setFont(lblSelamat.getFont().deriveFont(Font.BOLD, 14f));
        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.addActionListener(e -> {
            new frameLogin().setVisible(true);
            dispose();
        });
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        header.add(lblSelamat, BorderLayout.WEST);
        header.add(btnKeluar, BorderLayout.EAST);

        // ----- tab buat pengaduan -----
        txtIsi = new JTextArea(8, 40);
        txtIsi.setLineWrap(true);
        txtIsi.setWrapStyleWord(true);
        txtFoto = new JTextField(25);
        txtFoto.setEditable(false);
        JButton btnPilih = new JButton("Pilih Foto...");
        btnPilih.addActionListener(e -> pilihFoto());
        JButton btnKirim = new JButton("Kirim Pengaduan");
        btnKirim.addActionListener(e -> kirimPengaduan());

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT));
        baris.add(new JLabel("Foto (opsional)"));
        baris.add(txtFoto);
        baris.add(btnPilih);
        JPanel bawahBuat = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawahBuat.add(btnKirim);
        JPanel selatan = new JPanel(new BorderLayout());
        selatan.add(baris, BorderLayout.NORTH);
        selatan.add(bawahBuat, BorderLayout.SOUTH);

        JPanel tabBuat = new JPanel(new BorderLayout(5, 5));
        tabBuat.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        tabBuat.add(new JLabel("Isi laporan / pengaduan Anda:"), BorderLayout.NORTH);
        tabBuat.add(new JScrollPane(txtIsi), BorderLayout.CENTER);
        tabBuat.add(selatan, BorderLayout.SOUTH);

        // ----- tab riwayat -----
        tabel = new JTable();
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilDetail();
            }
        });
        txtDetail = new JTextArea(10, 40);
        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> tampilRiwayat());
        JButton btnHapus = new JButton("Hapus Pengaduan");
        btnHapus.addActionListener(e -> hapusPengaduan());
        JButton btnFoto = new JButton("Lihat Foto");
        btnFoto.addActionListener(e -> lihatFoto());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnRefresh);
        tombol.add(btnFoto);
        tombol.add(btnHapus);

        JScrollPane spTabel = new JScrollPane(tabel);
        spTabel.setPreferredSize(new Dimension(600, 160));
        JPanel tabRiwayat = new JPanel(new BorderLayout(5, 5));
        tabRiwayat.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        tabRiwayat.add(spTabel, BorderLayout.NORTH);
        tabRiwayat.add(new JScrollPane(txtDetail), BorderLayout.CENTER);
        tabRiwayat.add(tombol, BorderLayout.SOUTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Buat Pengaduan", tabBuat);
        tab.addTab("Riwayat & Tanggapan", tabRiwayat);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(tab, BorderLayout.CENTER);
        pack();
    }

    private void pilihFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (jpg, jpeg, png)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            fotoDipilih = fc.getSelectedFile();
            txtFoto.setText(fotoDipilih.getName());
        }
    }

    private void kirimPengaduan() {
        String isi = txtIsi.getText().trim();
        if (isi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi laporan belum diisi");
            txtIsi.requestFocus();
            return;
        }
        try {
            String namaFoto = (fotoDipilih != null) ? Perintah.simpanFoto(fotoDipilih) : null;
            if (Perintah.tambahPengaduan(nik, isi, namaFoto)) {
                JOptionPane.showMessageDialog(this, "Pengaduan berhasil dikirim");
                txtIsi.setText(null);
                txtFoto.setText(null);
                fotoDipilih = null;
                tampilRiwayat();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan foto: " + e.getMessage());
        }
    }

    private void tampilRiwayat() {
        try {
            DefaultTableModel model = crud.modelTabel("ID", "Tanggal", "Isi Laporan", "Status");
            PreparedStatement p = Perintah.koneksidb.prepareStatement(
                    "SELECT * FROM pengaduan WHERE nik=? ORDER BY id_pengaduan DESC");
            p.setLong(1, nik);
            ResultSet r = p.executeQuery();
            while (r.next()) {
                model.addRow(new Object[]{r.getString("id_pengaduan"), r.getString("tgl_pengaduan"),
                    r.getString("isi_laporan"), r.getString("status")});
            }
            tabel.setModel(model);
            txtDetail.setText(null);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private long idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return -1;
        }
        return Long.parseLong(tabel.getValueAt(baris, 0).toString());
    }

    private void tampilDetail() {
        long id = idTerpilih();
        if (id > 0) {
            txtDetail.setText(Perintah.detailPengaduan(id));
            txtDetail.setCaretPosition(0);
        }
    }

    private void hapusPengaduan() {
        long id = idTerpilih();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengaduan terlebih dahulu");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Yakin hapus pengaduan ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            if (Perintah.hapusPengaduan(id, nik)) {
                JOptionPane.showMessageDialog(this, "Pengaduan dihapus");
                tampilRiwayat();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Pengaduan hanya bisa dihapus jika statusnya masih Menunggu");
            }
        }
    }

    private void lihatFoto() {
        long id = idTerpilih();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengaduan terlebih dahulu");
            return;
        }
        String foto = Perintah.fotoPengaduan(id);
        if (foto == null) {
            JOptionPane.showMessageDialog(this, "Pengaduan ini tidak memiliki foto");
            return;
        }
        try {
            Desktop.getDesktop().open(new File("foto_pengaduan", foto));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Foto tidak bisa dibuka: " + e.getMessage());
        }
    }

}
