package frame;

import crud.crud;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Form CRUD data masyarakat (tabel: masyarakat).
 */
public class frameMasyarakat extends JFrame {

    private crud Perintah;

    private JTextField txtNik, txtNama, txtUsername, txtTelp, txtFoto;
    private JPasswordField txtPassword;
    private JButton btnSimpan, btnUbah, btnHapus, btnBersih;
    private JTable tableMasyarakat;

    public frameMasyarakat() {
        initComponents();
        this.setLocationRelativeTo(null);
        Perintah = new crud();
        tampilDataMasyarakat();
    }

    private void initComponents() {
        setTitle("Data Masyarakat");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        txtNik = new JTextField(20);
        txtNama = new JTextField(20);
        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);
        txtTelp = new JTextField(20);
        txtFoto = new JTextField(20);

        // tekan ENTER di kolom NIK untuk mencari data
        txtNik.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNikKeyPressed(evt);
            }
        });

        btnSimpan = new JButton("Simpan");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnBersih = new JButton("Bersih");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);
        btnUbah.addActionListener(this::btnUbahActionPerformed);
        btnHapus.addActionListener(this::btnHapusActionPerformed);
        btnBersih.addActionListener(e -> bersihForm());

        tableMasyarakat = new JTable();
        tableMasyarakat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMasyarakatMouseClicked(evt);
            }
        });

        // ===== form input =====
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        String[] label = {"NIK", "Nama", "Username", "Password", "No. Telp", "Foto Profile"};
        JComponent[] field = {txtNik, txtNama, txtUsername, txtPassword, txtTelp, txtFoto};
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            form.add(new JLabel(label[i]), g);
            g.gridx = 1;
            form.add(field[i], g);
        }

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createEmptyBorder(10, 20, 0, 20));
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tableMasyarakat);
        scroll.setPreferredSize(new Dimension(560, 200));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));
        bawah.add(scroll, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(atas, BorderLayout.NORTH);
        getContentPane().add(bawah, BorderLayout.CENTER);
        pack();
    }

    private void tampilDataMasyarakat() {
        try {
            DefaultTableModel model = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            model.addColumn("NIK");
            model.addColumn("Nama");
            model.addColumn("Username");
            model.addColumn("No. Telp");
            model.addColumn("Foto Profile");

            Statement tampilData = Perintah.koneksidb.createStatement();
            ResultSet barisData = tampilData.executeQuery("SELECT * FROM masyarakat");
            while (barisData.next()) {
                Object[] isiBaris = {
                    barisData.getString("nik"),
                    barisData.getString("nama"),
                    barisData.getString("username"),
                    barisData.getString("telp"),
                    barisData.getString("foto_profile")
                };
                model.addRow(isiBaris);
            }
            tableMasyarakat.setModel(model);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void bersihForm() {
        txtNik.setText(null);
        txtNama.setText(null);
        txtUsername.setText(null);
        txtPassword.setText(null);
        txtTelp.setText(null);
        txtFoto.setText(null);
        txtNik.requestFocus();
    }

    /** Validasi isian form. Mengembalikan true jika semua wajib terisi dan NIK berupa angka. */
    private boolean validasi() {
        if (txtNik.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIK Belum Diisi");
            txtNik.requestFocus();
            return false;
        }
        if (!txtNik.getText().trim().matches("\\d{1,16}")) {
            JOptionPane.showMessageDialog(this, "NIK harus berupa angka (maksimal 16 digit)");
            txtNik.requestFocus();
            return false;
        }
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama Belum Diisi");
            txtNama.requestFocus();
            return false;
        }
        if (txtUsername.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username Belum Diisi");
            txtUsername.requestFocus();
            return false;
        }
        if (txtPassword.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Password Belum Diisi");
            txtPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (validasi()) {
                long nik = Long.parseLong(txtNik.getText().trim());
                Perintah.simpanMasyarakat(nik, txtNama.getText().trim(), txtUsername.getText().trim(),
                        new String(txtPassword.getPassword()), txtTelp.getText().trim(),
                        txtFoto.getText().trim());
                if (Perintah.DUPLIKASIDATA) {
                    txtNama.setText(Perintah.VAR_NAMA);
                    txtUsername.setText(Perintah.VAR_USERNAME);
                    txtPassword.setText(Perintah.VAR_PASSWORD);
                    txtTelp.setText(Perintah.VAR_TELP);
                    txtFoto.setText(Perintah.VAR_FOTO);
                }
                tampilDataMasyarakat();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (txtNik.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
                txtNik.requestFocus();
            } else if (validasi()) {
                long nik = Long.parseLong(txtNik.getText().trim());
                Perintah.ubahMasyarakat(nik, txtNama.getText().trim(), txtUsername.getText().trim(),
                        new String(txtPassword.getPassword()), txtTelp.getText().trim(),
                        txtFoto.getText().trim());
                tampilDataMasyarakat();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        try {
            if (txtNik.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Silahkan Pilih Data terlebih dahulu");
                txtNik.requestFocus();
            } else if (!txtNik.getText().trim().matches("\\d{1,16}")) {
                JOptionPane.showMessageDialog(this, "NIK harus berupa angka (maksimal 16 digit)");
            } else {
                int jawab = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?",
                        "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (jawab == JOptionPane.YES_OPTION) {
                    Perintah.hapusMasyarakat(Long.parseLong(txtNik.getText().trim()));
                    bersihForm();
                    tampilDataMasyarakat();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e);
        }
    }

    /** Cari data berdasarkan NIK saat tombol ENTER ditekan di kolom NIK. */
    private void txtNikKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() != java.awt.event.KeyEvent.VK_ENTER) {
            return;
        }
        isiFormDariNik(txtNik.getText().trim());
    }

    private void tableMasyarakatMouseClicked(java.awt.event.MouseEvent evt) {
        try {
            int baris = tableMasyarakat.getSelectedRow();
            if (baris < 0) {
                return;
            }
            isiFormDariNik(tableMasyarakat.getValueAt(baris, 0).toString());
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    /** Isi seluruh kolom form dari database (termasuk password yang tidak ditampilkan di tabel). */
    private void isiFormDariNik(String nik) {
        if (!nik.matches("\\d{1,16}")) {
            return;
        }
        try {
            PreparedStatement cek = Perintah.koneksidb.prepareStatement(
                    "SELECT * FROM masyarakat WHERE nik=?");
            cek.setLong(1, Long.parseLong(nik));
            ResultSet data = cek.executeQuery();
            if (data.next()) {
                txtNik.setText(data.getString("nik"));
                txtNama.setText(data.getString("nama"));
                txtUsername.setText(data.getString("username"));
                txtPassword.setText(data.getString("password"));
                txtTelp.setText(data.getString("telp"));
                txtFoto.setText(data.getString("foto_profile"));
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

}
