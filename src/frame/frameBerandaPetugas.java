package frame;

import crud.crud;
import java.awt.*;
import java.io.File;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Beranda petugas: melihat semua pengaduan, memberi tanggapan, dan mengubah status.
 */
public class frameBerandaPetugas extends JFrame {

    private final crud Perintah;
    private final int idPetugas;
    private final String nama, jabatan;

    private JTable tabel;
    private JTextArea txtDetail, txtTanggapan;
    private JComboBox<String> cmbFilter, cmbStatus;
    private JLabel lblStatistik;

    public frameBerandaPetugas(int idPetugas, String nama, String jabatan) {
        this.idPetugas = idPetugas;
        this.nama = nama;
        this.jabatan = (jabatan == null) ? "Petugas" : jabatan;
        Perintah = new crud();
        initComponents();
        this.setLocationRelativeTo(null);
        tampilPengaduan();
    }

    private void initComponents() {
        setTitle("Beranda Petugas");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // ----- header -----
        JLabel lblSelamat = new JLabel("Petugas: " + nama + " (" + jabatan + ")");
        lblSelamat.setFont(lblSelamat.getFont().deriveFont(Font.BOLD, 14f));
        JButton btnData = new JButton("Data Masyarakat");
        btnData.addActionListener(e -> new frameMasyarakat().setVisible(true));
        JButton btnKeluar = new JButton("Keluar");
        btnKeluar.addActionListener(e -> {
            new frameLogin().setVisible(true);
            dispose();
        });
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        kanan.add(btnData);
        kanan.add(btnKeluar);
        lblStatistik = new JLabel(" ");
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        header.add(lblSelamat, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        header.add(lblStatistik, BorderLayout.SOUTH);

        // ----- filter + tabel -----
        cmbFilter = new JComboBox<>(new String[]{"Semua", "Menunggu", "Diproses", "Selesai"});
        cmbFilter.addActionListener(e -> tampilPengaduan());
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> tampilPengaduan());
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Filter status:"));
        filter.add(cmbFilter);
        filter.add(btnRefresh);

        tabel = new JTable();
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilDetail();
            }
        });
        JScrollPane spTabel = new JScrollPane(tabel);
        spTabel.setPreferredSize(new Dimension(700, 170));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(filter, BorderLayout.NORTH);
        atas.add(spTabel, BorderLayout.CENTER);

        // ----- detail + tanggapan -----
        txtDetail = new JTextArea(9, 40);
        txtDetail.setEditable(false);
        txtDetail.setLineWrap(true);
        txtDetail.setWrapStyleWord(true);
        JButton btnFoto = new JButton("Lihat Foto");
        btnFoto.addActionListener(e -> lihatFoto());
        JPanel panelDetail = new JPanel(new BorderLayout(5, 5));
        panelDetail.setBorder(BorderFactory.createTitledBorder("Detail Pengaduan"));
        panelDetail.add(new JScrollPane(txtDetail), BorderLayout.CENTER);
        panelDetail.add(btnFoto, BorderLayout.SOUTH);

        txtTanggapan = new JTextArea(4, 40);
        txtTanggapan.setLineWrap(true);
        txtTanggapan.setWrapStyleWord(true);
        cmbStatus = new JComboBox<>(new String[]{"Diproses", "Selesai"});
        JButton btnKirim = new JButton("Kirim Tanggapan");
        btnKirim.addActionListener(e -> kirimTanggapan());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        aksi.add(new JLabel("Ubah status menjadi:"));
        aksi.add(cmbStatus);
        aksi.add(btnKirim);
        JPanel panelTanggapan = new JPanel(new BorderLayout(5, 5));
        panelTanggapan.setBorder(BorderFactory.createTitledBorder("Beri Tanggapan"));
        panelTanggapan.add(new JScrollPane(txtTanggapan), BorderLayout.CENTER);
        panelTanggapan.add(aksi, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new BorderLayout(5, 5));
        tengah.add(panelDetail, BorderLayout.CENTER);
        tengah.add(panelTanggapan, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(5, 5));
        isi.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(tengah, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(header, BorderLayout.NORTH);
        getContentPane().add(isi, BorderLayout.CENTER);
        pack();
    }

    private void tampilPengaduan() {
        try {
            DefaultTableModel model = crud.modelTabel("ID", "Tanggal", "Pelapor", "Isi Laporan", "Status");
            String filter = cmbFilter.getSelectedItem().toString();
            String sql = "SELECT p.id_pengaduan, p.tgl_pengaduan, m.nama, p.isi_laporan, p.status "
                    + "FROM pengaduan p JOIN masyarakat m ON p.nik=m.nik "
                    + (filter.equals("Semua") ? "" : "WHERE p.status=? ")
                    + "ORDER BY p.id_pengaduan DESC";
            PreparedStatement p = Perintah.koneksidb.prepareStatement(sql);
            if (!filter.equals("Semua")) {
                p.setString(1, filter);
            }
            ResultSet r = p.executeQuery();
            while (r.next()) {
                model.addRow(new Object[]{r.getString(1), r.getString(2), r.getString(3),
                    r.getString(4), r.getString(5)});
            }
            tabel.setModel(model);
            txtDetail.setText(null);
            txtTanggapan.setText(null);
            lblStatistik.setText("Total: " + Perintah.hitungPengaduan(null)
                    + "   |   Menunggu: " + Perintah.hitungPengaduan("Menunggu")
                    + "   |   Diproses: " + Perintah.hitungPengaduan("Diproses")
                    + "   |   Selesai: " + Perintah.hitungPengaduan("Selesai"));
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

    private void kirimTanggapan() {
        long id = idTerpilih();
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pengaduan terlebih dahulu");
            return;
        }
        String isi = txtTanggapan.getText().trim();
        if (isi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggapan belum diisi");
            txtTanggapan.requestFocus();
            return;
        }
        if (Perintah.beriTanggapan(id, idPetugas, isi, cmbStatus.getSelectedItem().toString())) {
            JOptionPane.showMessageDialog(this, "Tanggapan berhasil dikirim");
            tampilPengaduan();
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
