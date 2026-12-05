package crud;

import java.sql.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Kelas koneksi database dan operasi CRUD untuk tabel masyarakat
 * (database: db_pengaduan_masyarakat).
 */
public class crud {

    private String username = "root";
    private String password = "";
    private String urlDatabase = "jdbc:mysql://localhost:3306/db_pengaduan_masyarakat";
    public Connection koneksidb;

    // variabel penampung data jika terjadi duplikasi NIK
    public String VAR_NAMA, VAR_USERNAME, VAR_PASSWORD, VAR_TELP, VAR_FOTO = null;
    public boolean DUPLIKASIDATA = false;

    public crud() {
        konek(this.username, this.password);
    }

    public crud(String username, String password) {
        konek(username, password);
    }

    private void konek(String user, String pass) {
        try {
            Driver driverku = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driverku);
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, user, pass);
            System.out.println("database terkoneksi");
        } catch (SQLException e) {
            String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            JOptionPane.showMessageDialog(null, msg);
        }
    }

    /** Simpan data masyarakat (dengan pengecekan duplikasi NIK). */
    public void simpanMasyarakat(long nik, String nama, String username, String password,
            String telp, String foto) {
        try {
            String sqlSimpan = "INSERT INTO masyarakat (nik,nama,username,password,telp,foto_profile) "
                    + "VALUES (?,?,?,?,?,?)";
            String duplikasi = "SELECT * FROM masyarakat WHERE nik=?";

            PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
            cekduplikasi.setLong(1, nik);
            ResultSet data = cekduplikasi.executeQuery();
            if (data.next()) {
                this.VAR_NAMA = data.getString("nama");
                this.VAR_USERNAME = data.getString("username");
                this.VAR_PASSWORD = data.getString("password");
                this.VAR_TELP = data.getString("telp");
                this.VAR_FOTO = data.getString("foto_profile");
                this.DUPLIKASIDATA = true;
                JOptionPane.showMessageDialog(null, "NIK sudah terdaftar (data duplikasi)");
            } else {
                PreparedStatement perintah = this.koneksidb.prepareStatement(sqlSimpan);
                perintah.setLong(1, nik);
                perintah.setString(2, nama);
                perintah.setString(3, username);
                perintah.setString(4, password);
                perintah.setString(5, telp);
                perintah.setString(6, foto);
                perintah.executeUpdate();
                JOptionPane.showMessageDialog(null, "Data berhasil disimpan");
                this.DUPLIKASIDATA = false;
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    /** Ubah data masyarakat berdasarkan NIK. */
    public void ubahMasyarakat(long nik, String nama, String username, String password,
            String telp, String foto) {
        try {
            String sqlUbah = "UPDATE masyarakat SET nama=?, username=?, password=?, telp=?, "
                    + "foto_profile=? WHERE nik=?";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlUbah);
            perintah.setString(1, nama);
            perintah.setString(2, username);
            perintah.setString(3, password);
            perintah.setString(4, telp);
            perintah.setString(5, foto);
            perintah.setLong(6, nik);
            int hasil = perintah.executeUpdate();
            if (hasil > 0) {
                JOptionPane.showMessageDialog(null, "Data berhasil diubah");
            } else {
                JOptionPane.showMessageDialog(null, "NIK tidak ditemukan");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    /** Hapus data masyarakat berdasarkan NIK. */
    public void hapusMasyarakat(long nik) {
        try {
            String sqlHapus = "DELETE FROM masyarakat WHERE nik = ?";
            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setLong(1, nik);
            int hasil = perintah.executeUpdate();
            if (hasil > 0) {
                JOptionPane.showMessageDialog(null, "Data berhasil dihapus");
            } else {
                JOptionPane.showMessageDialog(null, "NIK tidak ditemukan");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }


    // =====================================================================
    //  LOGIN
    // =====================================================================

    /** Login masyarakat. Hasil: {nik, nama} atau null jika gagal. */
    public String[] loginMasyarakat(String user, String pass) {
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "SELECT nik, nama FROM masyarakat WHERE username=? AND password=?");
            p.setString(1, user);
            p.setString(2, pass);
            ResultSet r = p.executeQuery();
            if (r.next()) {
                return new String[]{r.getString("nik"), r.getString("nama")};
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return null;
    }

    /** Login petugas. Hasil: {id_petugas, nama_petugas, jabatan} atau null jika gagal. */
    public String[] loginPetugas(String user, String pass) {
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "SELECT id_petugas, nama_petugas, jabatan FROM petugas WHERE username=? AND password=?");
            p.setString(1, user);
            p.setString(2, pass);
            ResultSet r = p.executeQuery();
            if (r.next()) {
                return new String[]{r.getString("id_petugas"), r.getString("nama_petugas"),
                    r.getString("jabatan")};
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        return null;
    }

    // =====================================================================
    //  PENGADUAN
    // =====================================================================

    /** Model tabel yang selnya tidak bisa diedit. */
    public static DefaultTableModel modelTabel(String... kolom) {
        DefaultTableModel m = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (String k : kolom) {
            m.addColumn(k);
        }
        return m;
    }

    /** Salin foto ke folder foto_pengaduan, mengembalikan nama file baru. */
    public String simpanFoto(File sumber) throws Exception {
        File folder = new File("foto_pengaduan");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        String nama = System.currentTimeMillis() + "_" + sumber.getName().replaceAll("\\s+", "_");
        Files.copy(sumber.toPath(), new File(folder, nama).toPath(), StandardCopyOption.REPLACE_EXISTING);
        return nama;
    }

    /** Masyarakat mengirim pengaduan baru (status awal: Menunggu). */
    public boolean tambahPengaduan(long nik, String isi, String foto) {
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "INSERT INTO pengaduan (tgl_pengaduan, nik, isi_laporan, foto, status) VALUES (?,?,?,?,?)");
            p.setDate(1, java.sql.Date.valueOf(java.time.LocalDate.now()));
            p.setLong(2, nik);
            p.setString(3, isi);
            p.setString(4, foto);
            p.setString(5, "Menunggu");
            p.executeUpdate();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    /** Masyarakat hanya boleh menghapus pengaduannya sendiri yang masih berstatus Menunggu. */
    public boolean hapusPengaduan(long idPengaduan, long nik) {
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "DELETE FROM pengaduan WHERE id_pengaduan=? AND nik=? AND status='Menunggu'");
            p.setLong(1, idPengaduan);
            p.setLong(2, nik);
            return p.executeUpdate() > 0;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        }
    }

    /** Petugas memberi tanggapan sekaligus mengubah status pengaduan (dalam satu transaksi). */
    public boolean beriTanggapan(long idPengaduan, int idPetugas, String tanggapan, String status) {
        try {
            this.koneksidb.setAutoCommit(false);
            PreparedStatement t = this.koneksidb.prepareStatement(
                    "INSERT INTO tanggapan (id_pengaduan, tgl_tanggapan, tanggapan, id_petugas) VALUES (?,?,?,?)");
            t.setLong(1, idPengaduan);
            t.setDate(2, java.sql.Date.valueOf(java.time.LocalDate.now()));
            t.setString(3, tanggapan);
            t.setInt(4, idPetugas);
            t.executeUpdate();

            PreparedStatement u = this.koneksidb.prepareStatement(
                    "UPDATE pengaduan SET status=? WHERE id_pengaduan=?");
            u.setString(1, status);
            u.setLong(2, idPengaduan);
            u.executeUpdate();

            this.koneksidb.commit();
            return true;
        } catch (Exception e) {
            try {
                this.koneksidb.rollback();
            } catch (SQLException ex) {
                // abaikan
            }
            JOptionPane.showMessageDialog(null, e.getMessage());
            return false;
        } finally {
            try {
                this.koneksidb.setAutoCommit(true);
            } catch (SQLException ex) {
                // abaikan
            }
        }
    }

    /** Teks detail satu pengaduan beserta seluruh tanggapannya. */
    public String detailPengaduan(long idPengaduan) {
        StringBuilder sb = new StringBuilder();
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "SELECT p.*, m.nama FROM pengaduan p JOIN masyarakat m ON p.nik=m.nik "
                    + "WHERE p.id_pengaduan=?");
            p.setLong(1, idPengaduan);
            ResultSet r = p.executeQuery();
            if (!r.next()) {
                return "";
            }
            sb.append("Pelapor  : ").append(r.getString("nama")).append(" (NIK ")
                    .append(r.getString("nik")).append(")\n");
            sb.append("Tanggal  : ").append(r.getString("tgl_pengaduan")).append("\n");
            sb.append("Status   : ").append(r.getString("status")).append("\n");
            String foto = r.getString("foto");
            sb.append("Foto     : ").append(foto == null || foto.isEmpty() ? "-" : foto).append("\n\n");
            sb.append("LAPORAN:\n").append(r.getString("isi_laporan")).append("\n\n");

            PreparedStatement t = this.koneksidb.prepareStatement(
                    "SELECT t.tgl_tanggapan, t.tanggapan, g.nama_petugas FROM tanggapan t "
                    + "JOIN petugas g ON t.id_petugas=g.id_petugas WHERE t.id_pengaduan=? "
                    + "ORDER BY t.id_tanggapan");
            t.setLong(1, idPengaduan);
            ResultSet rt = t.executeQuery();
            boolean ada = false;
            sb.append("TANGGAPAN PETUGAS:\n");
            while (rt.next()) {
                ada = true;
                sb.append("- [").append(rt.getString("tgl_tanggapan")).append("] ")
                        .append(rt.getString("nama_petugas")).append(": ")
                        .append(rt.getString("tanggapan")).append("\n");
            }
            if (!ada) {
                sb.append("(belum ada tanggapan)\n");
            }
        } catch (Exception e) {
            sb.append("Gagal memuat detail: ").append(e.getMessage());
        }
        return sb.toString();
    }

    /** Nama file foto sebuah pengaduan (null jika tidak ada). */
    public String fotoPengaduan(long idPengaduan) {
        try {
            PreparedStatement p = this.koneksidb.prepareStatement(
                    "SELECT foto FROM pengaduan WHERE id_pengaduan=?");
            p.setLong(1, idPengaduan);
            ResultSet r = p.executeQuery();
            if (r.next()) {
                String f = r.getString("foto");
                return (f == null || f.isEmpty()) ? null : f;
            }
        } catch (Exception e) {
            // abaikan
        }
        return null;
    }

    /** Hitung jumlah pengaduan per status; status null = semua. */
    public int hitungPengaduan(String status) {
        try {
            PreparedStatement p = (status == null)
                    ? this.koneksidb.prepareStatement("SELECT COUNT(*) FROM pengaduan")
                    : this.koneksidb.prepareStatement("SELECT COUNT(*) FROM pengaduan WHERE status=?");
            if (status != null) {
                p.setString(1, status);
            }
            ResultSet r = p.executeQuery();
            return r.next() ? r.getInt(1) : 0;
        } catch (Exception e) {
            return 0;
        }
    }

}
