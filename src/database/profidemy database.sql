-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 11, 2025 at 11:57 PM
-- Server version: 8.0.42
-- PHP Version: 8.1.10

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `profidemy`
--

-- --------------------------------------------------------

--
-- Table structure for table `diskusi`
--

CREATE TABLE `diskusi` (
  `id` int NOT NULL,
  `pertanyaan` text,
  `jawaban` text,
  `gambar` varchar(255) DEFAULT NULL,
  `user_id` int DEFAULT NULL,
  `author` varchar(120) DEFAULT NULL,
  `parent_id` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `diskusi`
--

INSERT INTO `diskusi` (`id`, `pertanyaan`, `jawaban`, `gambar`, `user_id`, `author`, `parent_id`, `created_at`) VALUES
(1, 'Hallo Mentor Izin bertanya soal SND', NULL, NULL, 23, 'harley', NULL, '2025-12-11 23:16:33'),
(2, 'Snd itu merupakan supply and demand, itu contohnya dimana bila membuat snd kita bisa tunggu atau kita tandakan sebagai OB(Order Blok) karena harga bakal memantul disitu', NULL, 'C:\\Users\\Virgiawan Listiyanto\\Downloads\\Profidemy\\uploads\\diskusi\\1765495094519_snd.jpg', 21, 'Ipul', 1, '2025-12-11 23:19:04'),
(4, 'Terima kasih mentor', NULL, NULL, 23, 'harley', 2, '2025-12-11 23:45:03');

-- --------------------------------------------------------

--
-- Table structure for table `hasil_kuis`
--

CREATE TABLE `hasil_kuis` (
  `id` int NOT NULL,
  `user_id` int DEFAULT NULL,
  `skor` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `hasil_kuis`
--

INSERT INTO `hasil_kuis` (`id`, `user_id`, `skor`) VALUES
(1, 23, 1),
(2, 23, 0);

-- --------------------------------------------------------

--
-- Table structure for table `kuis`
--

CREATE TABLE `kuis` (
  `id` int NOT NULL,
  `soal` text,
  `jawaban` varchar(100) DEFAULT NULL,
  `gambar` varchar(255) DEFAULT NULL,
  `opsi_a` varchar(100) DEFAULT NULL,
  `opsi_b` varchar(100) DEFAULT NULL,
  `opsi_c` varchar(100) DEFAULT NULL,
  `opsi_d` varchar(100) DEFAULT NULL,
  `kunci_jawaban` char(1) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `kuis`
--

INSERT INTO `kuis` (`id`, `soal`, `jawaban`, `gambar`, `opsi_a`, `opsi_b`, `opsi_c`, `opsi_d`, `kunci_jawaban`) VALUES
(3, 'Ketika harga berhasil breakout menembus resistance, maka level resistance tersebut biasanya berubah menjadi:', 'Support baru', 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\breakout.png', 'Trendline', 'Supply Zone', 'Fibonacci Level', 'Support baru', 'D');

-- --------------------------------------------------------

--
-- Table structure for table `materi`
--

CREATE TABLE `materi` (
  `id` int NOT NULL,
  `judul` varchar(200) DEFAULT NULL,
  `isi` text,
  `gambar` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `materi`
--

INSERT INTO `materi` (`id`, `judul`, `isi`, `gambar`) VALUES
(8, 'Apa itu SNR', 'SNR adalah Support And Resisten \nSupport (S)\n\nSupport adalah area harga bawah di mana tekanan beli biasanya muncul sehingga harga memantul naik.\n\nCiri-ciri support:\n\nHarga sering tertahan di area tersebut.\n\nCandlestick sering memantul (rejection).\n\nBuyer mulai lebih kuat.\n\nResistance (R)\n\nResistance adalah area harga atas di mana tekanan jual muncul sehingga harga tertolak dan turun.\n\nCiri-ciri resistance:\n\nHarga sulit menembus level itu.\n\nSering terjadi rejection ke bawah.\n\nSeller lebih dominan.', 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\snr.jpg');

-- --------------------------------------------------------

--
-- Table structure for table `progress`
--

CREATE TABLE `progress` (
  `id` int NOT NULL,
  `user_id` int DEFAULT NULL,
  `persen` int DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `progress`
--

INSERT INTO `progress` (`id`, `user_id`, `persen`) VALUES
(1, 23, 0);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `verified` tinyint(1) DEFAULT '0',
  `verification_token` varchar(255) DEFAULT NULL,
  `photo` varchar(255) DEFAULT NULL,
  `role` enum('Trader','Mentor','Admin') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `password`, `verified`, `verification_token`, `photo`, `role`) VALUES
(1, 'admin', 'admin@gmail.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 1, NULL, 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\download.png', 'Admin'),
(20, 'ucup', 'ucup2@gmail.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 1, NULL, 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\download.png', 'Trader'),
(21, 'Ipul', 'ipul123@gmail.com', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 1, NULL, 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\download.png', 'Mentor'),
(22, 'salman', 'salman@gmail.com', '5994471abb01112afcc18159f6cc74b4f511b99806da59b3caf5a9c173cacfc5', 1, NULL, 'C:\\Users\\Virgiawan Listiyanto\\OneDrive\\Documents\\Gambar\\download.png', 'Trader'),
(23, 'harley', 'harley12@gmail.com', 'a665a45920422f9d417e4867efdc4fb8a04a1f3fff1fa07e998e86f7f7a27ae3', 1, NULL, NULL, 'Trader');

-- --------------------------------------------------------

--
-- Table structure for table `video`
--

CREATE TABLE `video` (
  `id` int NOT NULL,
  `judul` varchar(200) DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `video`
--

INSERT INTO `video` (`id`, `judul`, `url`) VALUES
(5, 'SNR', 'https://youtu.be/7J0KqYyp440?si=kX_hQwVVtYddfJeX');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `diskusi`
--
ALTER TABLE `diskusi`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `hasil_kuis`
--
ALTER TABLE `hasil_kuis`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `kuis`
--
ALTER TABLE `kuis`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `materi`
--
ALTER TABLE `materi`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `progress`
--
ALTER TABLE `progress`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- Indexes for table `video`
--
ALTER TABLE `video`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `diskusi`
--
ALTER TABLE `diskusi`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `hasil_kuis`
--
ALTER TABLE `hasil_kuis`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `kuis`
--
ALTER TABLE `kuis`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `materi`
--
ALTER TABLE `materi`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `progress`
--
ALTER TABLE `progress`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=24;

--
-- AUTO_INCREMENT for table `video`
--
ALTER TABLE `video`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
