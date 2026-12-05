package frame;

import crud.crud;
import java.awt.*;
import javax.swing.*;

/**
 * Halaman login (Masyarakat / Petugas) dan pendaftaran akun masyarakat.
 */
public class frameLogin extends JFrame {

    private crud Perintah;
    private JComboBox<String> cmbPeran;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public frameLogin() {
        initComponents();
        this.setLocationRelativeTo(null);
        Perintah = new crud();
    }

    private void initComponents() {
        setTitle("Login - Pengaduan Masyarakat");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel judul = new JLabel("APLIKASI PENGADUAN MASYARAKAT", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 16f));

        cmbPeran = new JComboBox<>(new String[]{"Masyarakat", "Petugas"});
        txtUsername = new JTextField(18);
        txtPassword = new JPasswordField(18);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        String[] label = {"Masuk sebagai", "Username", "Password"};
        JComponent[] field = {cmbPeran, txtUsername, txtPassword};
        for (int i = 0; i < label.length; i++) {
            g.gridx = 0;
            g.gridy = i;
            form.add(new JLabel(label[i]), g);
            g.gridx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            form.add(field[i], g);
        }

        JButton btnMasuk = new JButton("Masuk");
        JButton btnDaftar = new JButton("Daftar Akun Masyarakat");
        btnMasuk.addActionListener(e -> proseLogin());
        btnDaftar.addActionListener(e -> dialogDaftar());
        getRootPane().setDefaultButton(btnMasuk);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnMasuk);
        tombol.add(btnDaftar);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        isi.add(judul, BorderLayout.NORTH);
        isi.add(form, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);
        getContentPane().add(isi);
        pack();
    }

    private void proseLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password harus diisi");
            return;
        }
        if (Perintah.koneksidb == null) {
            JOptionPane.showMessageDialog(this, "Database belum terkoneksi");
            return;
        }
        if (cmbPeran.getSelectedItem().equals("Masyarakat")) {
            String[] hasil = Perintah.loginMasyarakat(user, pass);
            if (hasil == null) {
                JOptionPane.showMessageDialog(this, "Username atau Password salah");
                return;
            }
            new frameBerandaMasyarakat(Long.parseLong(hasil[0]), hasil[1]).setVisible(true);
        } else {
            String[] hasil = Perintah.loginPetugas(user, pass);
            if (hasil == null) {
                JOptionPane.showMessageDialog(this, "Username atau Password salah");
                return;
            }
            new frameBerandaPetugas(Integer.parseInt(hasil[0]), hasil[1], hasil[2]).setVisible(true);
        }
        dispose();
    }

    private void dialogDaftar() {
        JTextField nik = new JTextField(18);
        JTextField nama = new JTextField(18);
        JTextField user = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JTextField telp = new JTextField(18);
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("NIK (16 digit)"));
        p.add(nik);
        p.add(new JLabel("Nama"));
        p.add(nama);
        p.add(new JLabel("Username"));
        p.add(user);
        p.add(new JLabel("Password"));
        p.add(pass);
        p.add(new JLabel("No. Telp"));
        p.add(telp);

        int ok = JOptionPane.showConfirmDialog(this, p, "Daftar Akun Masyarakat",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        if (!nik.getText().trim().matches("\\d{1,16}") || nama.getText().trim().isEmpty()
                || user.getText().trim().isEmpty() || pass.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this,
                    "NIK (angka), Nama, Username, dan Password wajib diisi dengan benar");
            return;
        }
        Perintah.simpanMasyarakat(Long.parseLong(nik.getText().trim()), nama.getText().trim(),
                user.getText().trim(), new String(pass.getPassword()), telp.getText().trim(), "");
    }

}
