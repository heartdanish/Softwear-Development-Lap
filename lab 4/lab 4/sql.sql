-- Database: `secure_login`
-- --------------------------------------------------------

-- Table structure for table `users`
CREATE TABLE `users` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Dumping data for table `users`
INSERT INTO `users` (`id`, `username`, `password_hash`, `full_name`, `email`) VALUES
(1, 'Gajini', '$2a$12$ukBS6vNYWrr3uph/yVgireiztt64adNA.TjYZHQ5X/vJCcYe8cLqW', 'gajini prasanth', 'gajiniprasanth291@gmail.com');