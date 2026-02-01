-- Membuat table ruangan
CREATE TABLE IF NOT EXISTS `ruangan` (
  `id_ruangan` int(11) NOT NULL AUTO_INCREMENT,
  `nama_ruangan` varchar(100) NOT NULL,
  `kapasitas` int(11) DEFAULT 0,
  `deskripsi` text DEFAULT NULL,
  `foto` varchar(255) DEFAULT 'default_ruangan.jpg',
  PRIMARY KEY (`id_ruangan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Contoh data untuk testing
INSERT INTO `ruangan` (`nama_ruangan`, `kapasitas`, `deskripsi`, `foto`) VALUES
('Ruang Rapat Utama', 50, 'Ruang rapat dengan AC, proyektor, dan white board', 'default_ruangan.jpg'),
('Lab Komputer 1', 30, 'Laboratorium komputer dengan 30 unit PC', 'default_ruangan.jpg'),
('Aula Serbaguna', 200, 'Aula besar untuk acara dan seminar', 'default_ruangan.jpg'),
('Ruang Kelas 101', 40, 'Ruang kelas reguler dengan pendingin', 'default_ruangan.jpg'),
('Perpustakaan', 100, 'Ruang perpustakaan dengan koleksi buku lengkap', 'default_ruangan.jpg');