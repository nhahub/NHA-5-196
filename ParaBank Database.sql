-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 02, 2026 at 10:32 PM
-- Server version: 10.11.19-MariaDB
-- PHP Version: 8.3.37

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `parabank`
--

-- --------------------------------------------------------

--
-- Table structure for table `account`
--

CREATE TABLE `account` (
  `id` int(11) NOT NULL,
  `customer_id` int(11) NOT NULL,
  `type` int(11) NOT NULL,
  `balance` decimal(19,4) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account`
--

INSERT INTO `account` (`id`, `customer_id`, `type`, `balance`) VALUES
(12345, 12212, 0, -2300.0000),
(12456, 12212, 0, 10.4500),
(12567, 12212, 0, 100.0000),
(12678, 12212, 1, -100.0000),
(12789, 12212, 0, 100.0000),
(12900, 12212, 0, 0.0000),
(13011, 12212, 0, 100.0000),
(13122, 12212, 0, 1100.0000),
(13233, 12212, 0, 100.0000),
(13344, 12212, 1, 1231.1000),
(13455, 12323, 0, 2014.7600),
(54321, 12212, 0, 1351.1200);

-- --------------------------------------------------------

--
-- Table structure for table `company`
--

CREATE TABLE `company` (
  `symbol` varchar(10) NOT NULL,
  `name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `company`
--

INSERT INTO `company` (`symbol`, `name`) VALUES
('AAR', 'AMR Corporation'),
('BGC', 'General Cable Corporation'),
('CI', 'CIGNA Corporation');

-- --------------------------------------------------------

--
-- Table structure for table `customer`
--

CREATE TABLE `customer` (
  `id` int(11) NOT NULL,
  `first_name` varchar(30) NOT NULL,
  `last_name` varchar(30) NOT NULL,
  `address` varchar(45) NOT NULL,
  `city` varchar(20) NOT NULL,
  `state` varchar(20) NOT NULL,
  `zip_code` varchar(20) NOT NULL,
  `phone_number` varchar(20) NOT NULL,
  `ssn` varchar(15) NOT NULL,
  `username` varchar(20) NOT NULL,
  `password` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `customer`
--

INSERT INTO `customer` (`id`, `first_name`, `last_name`, `address`, `city`, `state`, `zip_code`, `phone_number`, `ssn`, `username`, `password`) VALUES
(12212, 'Noor', 'Younes', '1431 Main St', 'Beverly Hills', 'CA', '90210', '310-447-4121', '622-11-9999', 'noor', 'noor123'),
(12323, 'Sama', 'Taha', '101 E Huntington Dr', 'Monrovia', 'CA', '91016', '626-256-3680', '123-45-6789', 'sama', 'sama123'),
(12434, 'Abdelrahman', 'Tarek', '250 Main St', 'Los Angeles', 'CA', '90001', '213-555-1234', '234-56-7890', 'abdelrahman', 'abdelrahman123'),
(12545, 'Alaa', 'Ashraf', '350 Oak St', 'Pasadena', 'CA', '91101', '626-555-2345', '345-67-8901', 'alaa', 'alaa123'),
(12656, 'Salma', 'Ahmed', '450 Pine St', 'Glendale', 'CA', '91201', '818-555-3456', '456-78-9012', 'salma', 'salma123');

-- --------------------------------------------------------

--
-- Table structure for table `news`
--

CREATE TABLE `news` (
  `id` int(11) NOT NULL,
  `date` date DEFAULT NULL,
  `headline` varchar(50) DEFAULT NULL,
  `story` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `news`
--

INSERT INTO `news` (`id`, `date`, `headline`, `story`) VALUES
(1, '2026-01-01', 'Happy New Year', 'Happy New Year from all of us at ParaBank.'),
(2, '2026-12-02', 'ParaBank 2.0 Coming Soon', 'Our website has been serving our customers for over five years, but it is now time to look ahead to the next generation of online banking. Unfortunately our upgrade means that online banking will temporarily offline.  We apologize for any inconvenience.'),
(3, '2026-12-02', 'ParaBank Is Offline', 'As part of our ongoing commitment to quality for our customers, ParaBank will be offline for the next few weeks as we upgrade our systems. Look for the enhanced \"ParaBank 2.0\" to be available soon.  Again, we apologize for any inconvenience.'),
(4, '2026-12-02', 'New! Online Account Transfers', 'ParaBank is excited to announce our new online account transfer feature. You can now use our award-winning website to transfer money between your accounts.'),
(5, '2026-12-02', 'New! Online Bill Pay', 'ParaBank is excited to announce our new online bill pay feature. Utility payments may now be paid easily through our automated system.'),
(6, '2026-12-02', 'ParaBank Is Now Re-Opened', 'After extensive internal upgrades, ParaBank is ready to announce that their award-winning website is available again. Look for \"ParaBank 2.0\" to be continuously upgraded with all of the latest features you would expect from the leading online demo bank.');

-- --------------------------------------------------------

--
-- Table structure for table `parameter`
--

CREATE TABLE `parameter` (
  `name` varchar(50) NOT NULL,
  `value` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `parameter`
--

INSERT INTO `parameter` (`name`, `value`) VALUES
('endpoint', ''),
('initialBalance', '515.50'),
('minimumBalance', '100.00'),
('loanProvider', 'ws'),
('loanProcessor', 'funds'),
('loanProcessorThreshold', '20'),
('soap_endpoint', ''),
('rest_endpoint', ''),
('accessmode', 'jdbc');

-- --------------------------------------------------------

--
-- Table structure for table `positions`
--

CREATE TABLE `positions` (
  `position_id` int(11) NOT NULL,
  `customer_id` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `symbol` varchar(10) NOT NULL,
  `shares` int(11) NOT NULL,
  `purchase_price` decimal(19,4) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `positions`
--

INSERT INTO `positions` (`position_id`, `customer_id`, `name`, `symbol`, `shares`, `purchase_price`) VALUES
(12345, 12212, 'AMR Corporation', 'AAR', 20, 23.5300),
(12346, 12212, 'General Cable Corporation', 'BGC', 10, 44.6800),
(12347, 12212, 'CIGNA Corporation', 'CI', 45, 42.9500);

-- --------------------------------------------------------

--
-- Table structure for table `sequence`
--

CREATE TABLE `sequence` (
  `name` varchar(15) DEFAULT NULL,
  `next_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sequence`
--

INSERT INTO `sequence` (`name`, `next_id`) VALUES
('Customer', 12434),
('Account', 13566),
('Transaction', 14476),
('Position', 13017),
('Stock', 111);

-- --------------------------------------------------------

--
-- Table structure for table `stock`
--

CREATE TABLE `stock` (
  `id` int(11) NOT NULL,
  `symbol` varchar(10) NOT NULL,
  `date` date DEFAULT NULL,
  `closing_price` decimal(19,4) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaction`
--

CREATE TABLE `transaction` (
  `id` int(11) NOT NULL,
  `account_id` int(11) NOT NULL,
  `type` int(11) NOT NULL,
  `date` date DEFAULT NULL,
  `amount` decimal(19,4) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaction`
--

INSERT INTO `transaction` (`id`, `account_id`, `type`, `date`, `amount`, `description`) VALUES
(12145, 12345, 0, '2025-12-11', 300.0000, 'Check # 1111'),
(12256, 12345, 1, '2025-12-12', 100.0000, 'Check # 1211'),
(12367, 12678, 1, '2026-11-17', 100.0000, 'Funds Transfer Sent'),
(12478, 12789, 0, '2026-11-17', 100.0000, 'Funds Transfer Received'),
(12589, 12345, 1, '2026-11-17', 1000.0000, 'Funds Transfer Sent'),
(12700, 54321, 0, '2026-11-17', 1000.0000, 'Funds Transfer Received'),
(12811, 54321, 1, '2026-11-17', 100.0000, 'Funds Transfer Sent'),
(12922, 12900, 0, '2026-11-17', 100.0000, 'Funds Transfer Received'),
(13033, 12900, 1, '2026-11-17', 100.0000, 'Funds Transfer Sent'),
(13144, 13011, 0, '2026-11-17', 100.0000, 'Funds Transfer Received'),
(13255, 12345, 1, '2026-11-21', 100.0000, 'Funds Transfer Sent'),
(13366, 13122, 0, '2026-11-21', 100.0000, 'Funds Transfer Received'),
(13477, 12345, 1, '2026-11-21', 1000.0000, 'Funds Transfer Sent'),
(13588, 13122, 0, '2026-11-21', 1000.0000, 'Funds Transfer Received'),
(13699, 12345, 1, '2026-11-22', 0.0000, 'Funds Transfer Sent'),
(13810, 13122, 1, '2026-11-22', 0.0000, 'Funds Transfer Received'),
(13921, 12678, 1, '2026-11-24', 100.0000, 'Funds Transfer Sent'),
(14032, 13233, 1, '2026-11-24', 100.0000, 'Funds Transfer Received'),
(14143, 12345, 1, '2026-11-24', 1000.0000, 'Bill Payment to Bank of America Visa'),
(14254, 13344, 1, '2026-11-29', 1000.0000, 'Funds Transfer Sent'),
(14365, 13344, 1, '2026-11-29', 1000.0000, 'Funds Transfer Received');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `account`
--
ALTER TABLE `account`
  ADD PRIMARY KEY (`id`),
  ADD KEY `customer_id` (`customer_id`);

--
-- Indexes for table `company`
--
ALTER TABLE `company`
  ADD PRIMARY KEY (`symbol`);

--
-- Indexes for table `customer`
--
ALTER TABLE `customer`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `news`
--
ALTER TABLE `news`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `positions`
--
ALTER TABLE `positions`
  ADD PRIMARY KEY (`position_id`),
  ADD KEY `customer_id` (`customer_id`);

--
-- Indexes for table `stock`
--
ALTER TABLE `stock`
  ADD PRIMARY KEY (`id`),
  ADD KEY `symbol` (`symbol`);

--
-- Indexes for table `transaction`
--
ALTER TABLE `transaction`
  ADD PRIMARY KEY (`id`),
  ADD KEY `account_id` (`account_id`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `account`
--
ALTER TABLE `account`
  ADD CONSTRAINT `account_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`);

--
-- Constraints for table `positions`
--
ALTER TABLE `positions`
  ADD CONSTRAINT `positions_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`);

--
-- Constraints for table `stock`
--
ALTER TABLE `stock`
  ADD CONSTRAINT `stock_ibfk_1` FOREIGN KEY (`symbol`) REFERENCES `company` (`symbol`);

--
-- Constraints for table `transaction`
--
ALTER TABLE `transaction`
  ADD CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `account` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
