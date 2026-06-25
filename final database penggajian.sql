-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Jun 25, 2026 at 04:36 AM
-- Server version: 8.0.30
-- PHP Version: 8.1.10

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `penggajian`
--

-- --------------------------------------------------------

--
-- Table structure for table `jabatan`
--

CREATE TABLE `jabatan` (
  `id_jabatan` int NOT NULL,
  `nama_jabatan` varchar(100) NOT NULL,
  `gaji_pokok` decimal(12,2) NOT NULL DEFAULT '0.00'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `jabatan`
--

INSERT INTO `jabatan` (`id_jabatan`, `nama_jabatan`, `gaji_pokok`) VALUES
(1, 'Direktur', '15000000.00'),
(2, 'HRD', '8000000.00'),
(3, 'Staf IT', '6000000.00'),
(4, 'Staf Keuangan', '6000000.00'),
(5, 'OB', '3500000.00');

-- --------------------------------------------------------

--
-- Table structure for table `pegawai`
--

CREATE TABLE `pegawai` (
  `id_pegawai` int NOT NULL,
  `id_jabatan` int NOT NULL,
  `id_user` int NOT NULL,
  `nama` varchar(100) NOT NULL,
  `nik` varchar(30) NOT NULL,
  `alamat` text,
  `no_tlpn` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `jenis_kelamin` enum('Laki-laki','Perempuan') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `pegawai`
--

INSERT INTO `pegawai` (`id_pegawai`, `id_jabatan`, `id_user`, `nama`, `nik`, `alamat`, `no_tlpn`, `email`, `jenis_kelamin`) VALUES
(1, 2, 3, 'Angelika', '3201010102', 'Jl. Mawar No.7', '081234567891', 'angelika@gmail.com', 'Perempuan'),
(2, 3, 2, 'Charmanta', '3201010103', 'Jl. Melati No.3', '081234567892', 'charmanta@gmail.com', 'Laki-laki'),
(3, 4, 4, 'Salsa', '3201010104', 'Jl. Kenanga No.7', '081234567893', 'salsa@gmail.com', 'Laki-laki'),
(4, 5, 5, 'Febiola', '3201010105', 'Jl. Dahlia No.9', '081234567894', 'febiola@gmail.com', 'Perempuan');

-- --------------------------------------------------------

--
-- Table structure for table `penggajian`
--

CREATE TABLE `penggajian` (
  `id_penggajian` int NOT NULL,
  `id_presensi` int DEFAULT NULL,
  `periode` varchar(20) NOT NULL,
  `total_kehadiran` int NOT NULL DEFAULT '0',
  `tunjangan` decimal(12,2) NOT NULL DEFAULT '0.00',
  `potongan` decimal(12,2) NOT NULL DEFAULT '0.00',
  `total_gaji` decimal(12,2) NOT NULL DEFAULT '0.00',
  `status` enum('menunggu','diverifikasi') NOT NULL DEFAULT 'menunggu',
  `verified_by` int DEFAULT NULL,
  `verified_at` timestamp NULL DEFAULT NULL,
  `id_pegawai` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `penggajian`
--

INSERT INTO `penggajian` (`id_penggajian`, `id_presensi`, `periode`, `total_kehadiran`, `tunjangan`, `potongan`, `total_gaji`, `status`, `verified_by`, `verified_at`, `id_pegawai`) VALUES
(1, NULL, '2026-06', 17, '975000.00', '170000.00', '8965000.00', 'diverifikasi', NULL, NULL, 1),
(2, NULL, '2026-06', 15, '925000.00', '270000.00', '6785000.00', 'diverifikasi', NULL, NULL, 2),
(3, NULL, '2026-06', 15, '925000.00', '175000.00', '6890000.00', 'diverifikasi', NULL, NULL, 3),
(4, NULL, '2026-06', 16, '950000.00', '170000.00', '4420000.00', 'diverifikasi', NULL, NULL, 4),
(17, NULL, '2026-05', 17, '500000.00', '0.00', '15500000.00', 'diverifikasi', NULL, NULL, 1),
(18, NULL, '2026-05', 18, '300000.00', '0.00', '8300000.00', 'diverifikasi', NULL, NULL, 2),
(19, NULL, '2026-05', 17, '200000.00', '100000.00', '6100000.00', 'diverifikasi', NULL, NULL, 3),
(20, NULL, '2026-05', 18, '200000.00', '50000.00', '6150000.00', 'diverifikasi', NULL, NULL, 4);

-- --------------------------------------------------------

--
-- Table structure for table `presensi`
--

CREATE TABLE `presensi` (
  `id_presensi` int NOT NULL,
  `id_pegawai` int NOT NULL,
  `tgl_presensi` date NOT NULL,
  `jam_masuk` time DEFAULT NULL,
  `jam_pulang` time DEFAULT NULL,
  `status_presensi` enum('hadir','terlambat','izin','alpha','sakit') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `presensi`
--

INSERT INTO `presensi` (`id_presensi`, `id_pegawai`, `tgl_presensi`, `jam_masuk`, `jam_pulang`, `status_presensi`) VALUES
(417, 1, '2026-06-01', '07:55:00', '17:00:00', 'hadir'),
(418, 1, '2026-06-02', '08:10:00', '17:00:00', 'terlambat'),
(419, 1, '2026-06-03', '07:50:00', '17:00:00', 'hadir'),
(420, 1, '2026-06-04', NULL, NULL, 'izin'),
(421, 1, '2026-06-05', '07:48:00', '17:00:00', 'hadir'),
(422, 1, '2026-06-08', '08:20:00', '17:00:00', 'terlambat'),
(423, 1, '2026-06-09', '07:55:00', '17:00:00', 'hadir'),
(424, 1, '2026-06-10', '07:52:00', '17:00:00', 'hadir'),
(425, 1, '2026-06-11', NULL, NULL, 'izin'),
(426, 1, '2026-06-12', '07:45:00', '17:00:00', 'hadir'),
(427, 1, '2026-06-15', '07:58:00', '17:00:00', 'hadir'),
(428, 1, '2026-06-16', '08:15:00', '17:00:00', 'terlambat'),
(429, 1, '2026-06-17', '07:50:00', '17:00:00', 'hadir'),
(430, 1, '2026-06-18', '07:55:00', '17:00:00', 'hadir'),
(431, 1, '2026-06-22', '07:48:00', '17:00:00', 'hadir'),
(432, 1, '2026-06-23', '08:25:00', '17:00:00', 'terlambat'),
(438, 2, '2026-06-01', NULL, NULL, 'alpha'),
(439, 2, '2026-06-02', '07:50:00', '17:00:00', 'hadir'),
(440, 2, '2026-06-03', '08:25:00', '17:00:00', 'terlambat'),
(441, 2, '2026-06-04', '07:45:00', '17:00:00', 'hadir'),
(442, 2, '2026-06-05', NULL, NULL, 'izin'),
(443, 2, '2026-06-08', '07:55:00', '17:00:00', 'hadir'),
(444, 2, '2026-06-09', '08:10:00', '17:00:00', 'terlambat'),
(445, 2, '2026-06-10', '07:48:00', '17:00:00', 'hadir'),
(446, 2, '2026-06-12', '07:52:00', '17:00:00', 'hadir'),
(447, 2, '2026-06-15', '07:55:00', '17:00:00', 'hadir'),
(448, 2, '2026-06-16', '08:20:00', '17:00:00', 'terlambat'),
(449, 2, '2026-06-17', '07:50:00', '17:00:00', 'hadir'),
(450, 2, '2026-06-18', '07:45:00', '17:00:00', 'hadir'),
(451, 2, '2026-06-19', '08:15:00', '17:00:00', 'terlambat'),
(452, 2, '2026-06-22', '07:58:00', '17:00:00', 'hadir'),
(453, 2, '2026-06-23', NULL, NULL, 'izin'),
(459, 3, '2026-06-01', '08:15:00', '17:00:00', 'terlambat'),
(460, 3, '2026-06-02', '07:50:00', '17:00:00', 'hadir'),
(461, 3, '2026-06-03', '07:55:00', '17:00:00', 'hadir'),
(462, 3, '2026-06-04', NULL, NULL, 'izin'),
(463, 3, '2026-06-05', '07:48:00', '17:00:00', 'hadir'),
(464, 3, '2026-06-08', '07:52:00', '17:00:00', 'hadir'),
(465, 3, '2026-06-10', '08:30:00', '17:00:00', 'terlambat'),
(466, 3, '2026-06-11', '07:45:00', '17:00:00', 'hadir'),
(467, 3, '2026-06-12', '07:55:00', '17:00:00', 'hadir'),
(468, 3, '2026-06-15', '07:50:00', '17:00:00', 'hadir'),
(469, 3, '2026-06-16', '08:10:00', '17:00:00', 'terlambat'),
(470, 3, '2026-06-17', '07:48:00', '17:00:00', 'hadir'),
(471, 3, '2026-06-18', '07:55:00', '17:00:00', 'hadir'),
(472, 3, '2026-06-19', NULL, NULL, 'izin'),
(473, 3, '2026-06-22', '07:52:00', '17:00:00', 'hadir'),
(474, 3, '2026-06-23', '08:20:00', '17:00:00', 'terlambat'),
(479, 4, '2026-06-01', '07:52:00', '17:00:00', 'hadir'),
(480, 4, '2026-06-02', '08:20:00', '17:00:00', 'terlambat'),
(481, 4, '2026-06-03', '07:48:00', '17:00:00', 'hadir'),
(482, 4, '2026-06-04', '07:55:00', '17:00:00', 'hadir'),
(483, 4, '2026-06-05', '08:10:00', '17:00:00', 'terlambat'),
(484, 4, '2026-06-08', '07:50:00', '17:00:00', 'hadir'),
(485, 4, '2026-06-09', '07:45:00', '17:00:00', 'hadir'),
(486, 4, '2026-06-10', NULL, NULL, 'izin'),
(487, 4, '2026-06-11', '07:55:00', '17:00:00', 'hadir'),
(488, 4, '2026-06-12', '07:52:00', '17:00:00', 'hadir'),
(489, 4, '2026-06-16', '08:25:00', '17:00:00', 'terlambat'),
(490, 4, '2026-06-17', '07:48:00', '17:00:00', 'hadir'),
(491, 4, '2026-06-18', '07:55:00', '17:00:00', 'hadir'),
(492, 4, '2026-06-19', NULL, NULL, 'izin'),
(493, 4, '2026-06-22', '07:50:00', '17:00:00', 'hadir'),
(494, 4, '2026-06-23', '08:15:00', '17:00:00', 'terlambat'),
(582, 1, '2026-05-01', '07:55:00', '17:00:00', 'hadir'),
(583, 1, '2026-05-04', '08:10:00', '17:00:00', 'terlambat'),
(584, 1, '2026-05-05', '07:50:00', '17:00:00', 'hadir'),
(585, 1, '2026-05-06', NULL, NULL, 'izin'),
(586, 1, '2026-05-07', '07:48:00', '17:00:00', 'hadir'),
(587, 1, '2026-05-08', '08:20:00', '17:00:00', 'terlambat'),
(588, 1, '2026-05-11', '07:55:00', '17:00:00', 'hadir'),
(589, 1, '2026-05-12', '07:52:00', '17:00:00', 'hadir'),
(590, 1, '2026-05-13', NULL, NULL, 'izin'),
(591, 1, '2026-05-14', '07:45:00', '17:00:00', 'hadir'),
(592, 1, '2026-05-15', '07:58:00', '17:00:00', 'hadir'),
(593, 1, '2026-05-18', '08:15:00', '17:00:00', 'terlambat'),
(594, 1, '2026-05-19', '07:50:00', '17:00:00', 'hadir'),
(595, 1, '2026-05-20', '07:55:00', '17:00:00', 'hadir'),
(596, 1, '2026-05-22', '07:48:00', '17:00:00', 'hadir'),
(597, 1, '2026-05-25', '08:25:00', '17:00:00', 'terlambat'),
(598, 1, '2026-05-26', '07:52:00', '17:00:00', 'hadir'),
(599, 1, '2026-05-27', NULL, NULL, 'izin'),
(600, 1, '2026-05-28', '07:45:00', '17:00:00', 'hadir'),
(601, 1, '2026-05-29', '07:55:00', '17:00:00', 'hadir'),
(602, 2, '2026-05-01', '07:58:00', '17:00:00', 'hadir'),
(603, 2, '2026-05-04', '07:50:00', '17:00:00', 'hadir'),
(604, 2, '2026-05-05', '08:25:00', '17:00:00', 'terlambat'),
(605, 2, '2026-05-06', '07:45:00', '17:00:00', 'hadir'),
(606, 2, '2026-05-07', NULL, NULL, 'izin'),
(607, 2, '2026-05-08', '07:55:00', '17:00:00', 'hadir'),
(608, 2, '2026-05-11', '08:10:00', '17:00:00', 'terlambat'),
(609, 2, '2026-05-12', '07:48:00', '17:00:00', 'hadir'),
(610, 2, '2026-05-14', '07:52:00', '17:00:00', 'hadir'),
(611, 2, '2026-05-15', '07:55:00', '17:00:00', 'hadir'),
(612, 2, '2026-05-18', '08:20:00', '17:00:00', 'terlambat'),
(613, 2, '2026-05-19', '07:50:00', '17:00:00', 'hadir'),
(614, 2, '2026-05-20', '07:45:00', '17:00:00', 'hadir'),
(615, 2, '2026-05-21', '08:15:00', '17:00:00', 'terlambat'),
(616, 2, '2026-05-22', '07:58:00', '17:00:00', 'hadir'),
(617, 2, '2026-05-25', NULL, NULL, 'izin'),
(618, 2, '2026-05-26', '07:52:00', '17:00:00', 'hadir'),
(619, 2, '2026-05-27', '07:48:00', '17:00:00', 'hadir'),
(620, 2, '2026-05-28', '08:05:00', '17:00:00', 'terlambat'),
(621, 2, '2026-05-29', '07:55:00', '17:00:00', 'hadir'),
(622, 3, '2026-05-01', NULL, NULL, 'alpha'),
(623, 3, '2026-05-04', '07:50:00', '17:00:00', 'hadir'),
(624, 3, '2026-05-05', '07:55:00', '17:00:00', 'hadir'),
(625, 3, '2026-05-06', NULL, NULL, 'izin'),
(626, 3, '2026-05-07', '07:48:00', '17:00:00', 'hadir'),
(627, 3, '2026-05-08', '07:52:00', '17:00:00', 'hadir'),
(628, 3, '2026-05-12', '08:30:00', '17:00:00', 'terlambat'),
(629, 3, '2026-05-13', '07:45:00', '17:00:00', 'hadir'),
(630, 3, '2026-05-14', '07:55:00', '17:00:00', 'hadir'),
(631, 3, '2026-05-15', '07:50:00', '17:00:00', 'hadir'),
(632, 3, '2026-05-18', '08:10:00', '17:00:00', 'terlambat'),
(633, 3, '2026-05-19', '07:48:00', '17:00:00', 'hadir'),
(634, 3, '2026-05-20', '07:55:00', '17:00:00', 'hadir'),
(635, 3, '2026-05-21', NULL, NULL, 'izin'),
(636, 3, '2026-05-22', '07:52:00', '17:00:00', 'hadir'),
(637, 3, '2026-05-25', '08:20:00', '17:00:00', 'terlambat'),
(638, 3, '2026-05-26', '07:50:00', '17:00:00', 'hadir'),
(639, 3, '2026-05-27', '07:45:00', '17:00:00', 'hadir'),
(640, 3, '2026-05-29', '07:58:00', '17:00:00', 'hadir'),
(641, 4, '2026-05-01', NULL, NULL, 'alpha'),
(642, 4, '2026-05-04', '08:20:00', '17:00:00', 'terlambat'),
(643, 4, '2026-05-05', '07:48:00', '17:00:00', 'hadir'),
(644, 4, '2026-05-06', '07:55:00', '17:00:00', 'hadir'),
(645, 4, '2026-05-07', '08:10:00', '17:00:00', 'terlambat'),
(646, 4, '2026-05-08', '07:50:00', '17:00:00', 'hadir'),
(647, 4, '2026-05-11', '07:45:00', '17:00:00', 'hadir'),
(648, 4, '2026-05-12', NULL, NULL, 'izin'),
(649, 4, '2026-05-13', '07:55:00', '17:00:00', 'hadir'),
(650, 4, '2026-05-14', '07:52:00', '17:00:00', 'hadir'),
(651, 4, '2026-05-18', '08:25:00', '17:00:00', 'terlambat'),
(652, 4, '2026-05-19', '07:48:00', '17:00:00', 'hadir'),
(653, 4, '2026-05-20', '07:55:00', '17:00:00', 'hadir'),
(654, 4, '2026-05-21', NULL, NULL, 'izin'),
(655, 4, '2026-05-22', '07:50:00', '17:00:00', 'hadir'),
(656, 4, '2026-05-25', '08:15:00', '17:00:00', 'terlambat'),
(657, 4, '2026-05-26', '07:45:00', '17:00:00', 'hadir'),
(658, 4, '2026-05-27', '07:52:00', '17:00:00', 'hadir'),
(659, 4, '2026-05-28', '07:58:00', '17:00:00', 'hadir'),
(660, 4, '2026-05-29', '08:05:00', '17:00:00', 'terlambat'),
(661, 1, '2026-06-19', '07:55:00', '17:00:00', 'hadir'),
(662, 1, '2026-06-06', '07:55:00', '17:00:00', 'hadir'),
(673, 2, '2026-06-25', NULL, NULL, 'izin'),
(674, 4, '2026-06-25', NULL, NULL, 'izin'),
(675, 1, '2026-06-24', NULL, NULL, 'alpha'),
(676, 2, '2026-06-24', NULL, NULL, 'alpha'),
(677, 3, '2026-06-24', NULL, NULL, 'alpha'),
(678, 4, '2026-06-24', NULL, NULL, 'alpha');

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

CREATE TABLE `user` (
  `id_user` int NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `hak_akses` enum('admin','pegawai','pemilik','hrd') NOT NULL DEFAULT 'pegawai'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`id_user`, `username`, `password`, `hak_akses`) VALUES
(1, 'bambang', 'pass123', 'pemilik'),
(2, 'charmanta', '123456', 'pegawai'),
(3, 'angelika', '123456', 'hrd'),
(4, 'salsa', '123456', 'pegawai'),
(5, 'febiola', '123456', 'pegawai');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `jabatan`
--
ALTER TABLE `jabatan`
  ADD PRIMARY KEY (`id_jabatan`);

--
-- Indexes for table `pegawai`
--
ALTER TABLE `pegawai`
  ADD PRIMARY KEY (`id_pegawai`),
  ADD UNIQUE KEY `uk_nik` (`nik`),
  ADD UNIQUE KEY `uk_email` (`email`),
  ADD KEY `fk_pegawai_jabatan` (`id_jabatan`),
  ADD KEY `fk_pegawai_user` (`id_user`);

--
-- Indexes for table `penggajian`
--
ALTER TABLE `penggajian`
  ADD PRIMARY KEY (`id_penggajian`),
  ADD KEY `fk_penggajian_presensi` (`id_presensi`),
  ADD KEY `fk_penggajian_verifier` (`verified_by`);

--
-- Indexes for table `presensi`
--
ALTER TABLE `presensi`
  ADD PRIMARY KEY (`id_presensi`),
  ADD UNIQUE KEY `uk_presensi_per_hari` (`id_pegawai`,`tgl_presensi`),
  ADD UNIQUE KEY `uq_pegawai_tgl` (`id_pegawai`,`tgl_presensi`);

--
-- Indexes for table `user`
--
ALTER TABLE `user`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `uk_username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `jabatan`
--
ALTER TABLE `jabatan`
  MODIFY `id_jabatan` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `pegawai`
--
ALTER TABLE `pegawai`
  MODIFY `id_pegawai` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT for table `penggajian`
--
ALTER TABLE `penggajian`
  MODIFY `id_penggajian` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT for table `presensi`
--
ALTER TABLE `presensi`
  MODIFY `id_presensi` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=679;

--
-- AUTO_INCREMENT for table `user`
--
ALTER TABLE `user`
  MODIFY `id_user` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `pegawai`
--
ALTER TABLE `pegawai`
  ADD CONSTRAINT `fk_pegawai_jabatan` FOREIGN KEY (`id_jabatan`) REFERENCES `jabatan` (`id_jabatan`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_pegawai_user` FOREIGN KEY (`id_user`) REFERENCES `user` (`id_user`) ON DELETE RESTRICT ON UPDATE CASCADE;

--
-- Constraints for table `penggajian`
--
ALTER TABLE `penggajian`
  ADD CONSTRAINT `fk_penggajian_presensi` FOREIGN KEY (`id_presensi`) REFERENCES `presensi` (`id_presensi`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_penggajian_verifier` FOREIGN KEY (`verified_by`) REFERENCES `user` (`id_user`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `presensi`
--
ALTER TABLE `presensi`
  ADD CONSTRAINT `fk_presensi_pegawai` FOREIGN KEY (`id_pegawai`) REFERENCES `pegawai` (`id_pegawai`) ON DELETE RESTRICT ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
