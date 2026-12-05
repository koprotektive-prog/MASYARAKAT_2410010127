package praktekpbo;

import frame.frameLogin;

/**
 * Kelas utama aplikasi Pengaduan Masyarakat.
 */
public class Praktekpbo {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frameLogin().setVisible(true));
    }

}
