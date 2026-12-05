CREATE DATABASE IF NOT EXISTS db_pengaduan_masyarakat;
USE db_pengaduan_masyarakat;

-- 1. Tabel masyarakat
CREATE TABLE masyarakat (
    nik BIGINT NOT NULL,
    nama VARCHAR(35) NOT NULL,
    username VARCHAR(25) NOT NULL,
    password VARCHAR(225) NOT NULL,
    telp VARCHAR(13),
    foto_profile VARCHAR(225),
    PRIMARY KEY (nik),
    UNIQUE KEY uk_masyarakat_username (username)
) ENGINE=InnoDB;

-- 2. Tabel petugas
CREATE TABLE petugas (
    id_petugas INT NOT NULL AUTO_INCREMENT,
    nama_petugas VARCHAR(35) NOT NULL,
    username VARCHAR(25) NOT NULL,
    password VARCHAR(225) NOT NULL,
    telp VARCHAR(13),
    jabatan VARCHAR(25),
    foto_profile VARCHAR(225),
    PRIMARY KEY (id_petugas),
    UNIQUE KEY uk_petugas_username (username)
) ENGINE=InnoDB;

-- 3. Tabel pengaduan
CREATE TABLE pengaduan (
    id_pengaduan BIGINT NOT NULL AUTO_INCREMENT,
    tgl_pengaduan DATE NOT NULL,
    nik BIGINT NOT NULL,
    isi_laporan TEXT NOT NULL,
    foto VARCHAR(255),
    status VARCHAR(25) NOT NULL,
    PRIMARY KEY (id_pengaduan),
    CONSTRAINT fk_pengaduan_masyarakat
        FOREIGN KEY (nik) REFERENCES masyarakat(nik)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- 4. Tabel tanggapan
CREATE TABLE tanggapan (
    id_tanggapan INT NOT NULL AUTO_INCREMENT,
    id_pengaduan BIGINT NOT NULL,
    tgl_tanggapan DATE NOT NULL,
    tanggapan TEXT NOT NULL,
    id_petugas INT NOT NULL,
    PRIMARY KEY (id_tanggapan),
    CONSTRAINT fk_tanggapan_pengaduan
        FOREIGN KEY (id_pengaduan) REFERENCES pengaduan(id_pengaduan)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_tanggapan_petugas
        FOREIGN KEY (id_petugas) REFERENCES petugas(id_petugas)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Contoh data masyarakat
INSERT INTO masyarakat
(nik, nama, username, password, telp, foto_profile)
VALUES
(6300000000000001, 'Budi', 'budi', 'password', '081234567890', 'budi.jpg');

-- Contoh data petugas
INSERT INTO petugas
(nama_petugas, username, password, telp, jabatan, foto_profile)
VALUES
('Petugas Desa', 'petugas', 'password', '081234567891', 'Petugas', 'petugas.jpg');

-- Contoh data pengaduan
INSERT INTO pengaduan
(tgl_pengaduan, nik, isi_laporan, foto, status)
VALUES
(CURDATE(), 6300000000000001, 'Lampu jalan di lingkungan desa tidak menyala.', NULL, 'Menunggu');

-- Contoh data tanggapan
INSERT INTO tanggapan
(id_pengaduan, tgl_tanggapan, tanggapan, id_petugas)
VALUES
(1, CURDATE(), 'Pengaduan telah diterima dan akan ditindaklanjuti.', 1);
