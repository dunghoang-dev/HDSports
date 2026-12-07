-- HDSPORTS — PUBLIC DATABASE DEMO
-- Contains full table structures, indexes and foreign keys (14 tables).
-- Intentionally excludes all users, orders, order items, payment transactions,
-- order status history and testimonials (unverified celebrity endorsements).
-- Database must be created separately and selected before importing.
-- Only import into a fresh, EMPTY database. Do not import over the live hdsports DB.
-- Upload paths in products are retained as metadata; those files are NOT in this SQL.
-- For live cloud use, upload/demo-image storage must be configured separately.

-- phpMyAdmin SQL Dump
-- version 5.2.0
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 06, 2026 at 02:26 PM
-- Server version: 10.4.27-MariaDB
-- PHP Version: 7.4.33

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `hdsports`
--

-- --------------------------------------------------------

--
-- Table structure for table `banners`
--

CREATE TABLE `banners` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `title` varchar(160) NOT NULL,
  `image` varchar(255) NOT NULL,
  `link` varchar(255) NOT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `active` tinyint(1) NOT NULL DEFAULT 1
) ;

--
-- Dumping data for table `banners`
--

INSERT INTO `banners` (`id`, `title`, `image`, `link`, `sort_order`, `active`) VALUES
(1, 'Bộ sưu tập thể thao 1', 'assets/images/banners/banner-01.webp', '/category?id=1', 1, 1),
(2, 'Bộ sưu tập thể thao 2', 'assets/images/banners/banner-02.webp', '/category?id=2', 2, 1),
(3, 'Bộ sưu tập thể thao 3', 'assets/images/banners/banner-03.webp', '/category?id=3', 3, 1);

-- --------------------------------------------------------

--
-- Table structure for table `brands`
--

CREATE TABLE `brands` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(120) NOT NULL,
  `logo` varchar(255) NOT NULL,
  `is_featured` tinyint(1) NOT NULL DEFAULT 0
) ;

--
-- Dumping data for table `brands`
--

INSERT INTO `brands` (`id`, `name`, `logo`, `is_featured`) VALUES
(1, 'HDSports', 'assets/images/brands/hdsports-select.svg', 1),
(2, 'Nike', 'assets/images/brands/nike.svg', 1),
(3, 'Adidas', 'assets/images/brands/adidas.svg', 1),
(4, 'Puma', 'assets/images/brands/puma.svg', 1),
(5, 'Asics', 'assets/images/brands/asics.svg', 1),
(6, 'Yonex', 'assets/images/brands/yonex.svg', 1),
(7, 'Mizuno', 'assets/images/brands/mizuno.svg', 0),
(8, 'Speedo', 'assets/images/brands/speedo.svg', 0),
(9, 'Wilson', 'assets/images/brands/wilson.svg', 0),
(10, 'Li-Ning', 'assets/images/brands/li-ning.svg', 0);

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

CREATE TABLE `categories` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(120) NOT NULL,
  `slug` varchar(140) NOT NULL,
  `image` varchar(255) NOT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `show_on_home` tinyint(1) NOT NULL DEFAULT 0
) ;

--
-- Dumping data for table `categories`
--

INSERT INTO `categories` (`id`, `name`, `slug`, `image`, `sort_order`, `show_on_home`) VALUES
(1, 'Bóng đá', 'bong-da', 'assets/images/categories/bong-da.webp', 1, 1),
(2, 'Cầu lông', 'cau-long', 'assets/images/categories/cau-long.webp', 2, 1),
(3, 'Pickleball', 'pickleball', 'assets/images/categories/pickleball.webp', 3, 1),
(4, 'Bơi lội', 'boi-loi', 'assets/images/categories/boi-loi.webp', 4, 1),
(5, 'Chạy bộ', 'chay-bo', 'assets/images/categories/chay-bo.webp', 5, 0),
(6, 'Tennis', 'tennis', 'assets/images/categories/tennis.webp', 6, 0),
(7, 'Bóng rổ', 'bong-ro', 'assets/images/categories/bong-ro.webp', 7, 0),
(8, 'Gym & Yoga', 'gym-yoga', 'assets/images/categories/gym-yoga.webp', 8, 0);

-- --------------------------------------------------------

--
-- Table structure for table `coupons`
--

CREATE TABLE `coupons` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `code` varchar(30) NOT NULL,
  `discount_percent` int(11) NOT NULL,
  `max_discount` decimal(12,0) DEFAULT NULL,
  `min_order` decimal(12,0) NOT NULL DEFAULT 0,
  `expires_at` datetime NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1
) ;

--
-- Dumping data for table `coupons`
--

INSERT INTO `coupons` (`id`, `code`, `discount_percent`, `max_discount`, `min_order`, `expires_at`, `active`) VALUES
(1, 'HD10', 10, '100000', '500000', '2035-12-31 23:59:59', 1),
(2, 'GIAM5', 5, NULL, '0', '2035-12-31 23:59:59', 1),
(3, 'HETHAN', 20, '200000', '0', '2020-01-01 00:00:00', 1);

-- --------------------------------------------------------

--
-- Table structure for table `orders`
--

CREATE TABLE `orders` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `order_code` varchar(40) NOT NULL,
  `id_user` bigint(20) UNSIGNED NOT NULL,
  `receiver_name` varchar(150) NOT NULL,
  `receiver_phone` varchar(15) NOT NULL,
  `province` varchar(120) NOT NULL,
  `district` varchar(120) NOT NULL,
  `ward` varchar(120) NOT NULL,
  `address` varchar(255) NOT NULL,
  `note` text DEFAULT NULL,
  `payment_method` enum('cod','vnpay') NOT NULL DEFAULT 'cod',
  `subtotal` decimal(12,0) NOT NULL,
  `discount` decimal(12,0) NOT NULL DEFAULT 0,
  `coupon_code` varchar(30) DEFAULT NULL,
  `total` decimal(12,0) NOT NULL,
  `status` varchar(24) NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `payment_status` varchar(24) NOT NULL DEFAULT 'unpaid',
  `reserved_until` datetime DEFAULT NULL
) ;

--
-- Dumping data for table `orders`
--

-- Demo export: rows for orders intentionally omitted.


-- --------------------------------------------------------

--
-- Table structure for table `order_items`
--

CREATE TABLE `order_items` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_order` bigint(20) UNSIGNED NOT NULL,
  `id_product` bigint(20) UNSIGNED DEFAULT NULL,
  `id_variant` bigint(20) UNSIGNED DEFAULT NULL,
  `product_name` varchar(220) NOT NULL,
  `image` varchar(255) NOT NULL,
  `size` varchar(20) NOT NULL,
  `color` varchar(60) NOT NULL,
  `price` decimal(12,0) NOT NULL,
  `quantity` int(11) NOT NULL
) ;

--
-- Dumping data for table `order_items`
--

-- Demo export: rows for order_items intentionally omitted.


-- --------------------------------------------------------

--
-- Table structure for table `order_status_history`
--

CREATE TABLE `order_status_history` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_order` bigint(20) UNSIGNED NOT NULL,
  `actor_user_id` bigint(20) UNSIGNED DEFAULT NULL,
  `old_status` varchar(24) DEFAULT NULL,
  `new_status` varchar(24) NOT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `order_status_history`
--

-- Demo export: rows for order_status_history intentionally omitted.


-- --------------------------------------------------------

--
-- Table structure for table `payment_transactions`
--

CREATE TABLE `payment_transactions` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_order` bigint(20) UNSIGNED NOT NULL,
  `txn_ref` varchar(64) NOT NULL,
  `amount_vnd` bigint(20) NOT NULL,
  `status` varchar(24) NOT NULL DEFAULT 'pending',
  `vnp_transaction_no` varchar(80) DEFAULT NULL,
  `vnp_response_code` varchar(10) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `processed_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `payment_transactions`
--

-- Demo export: rows for payment_transactions intentionally omitted.


-- --------------------------------------------------------

--
-- Table structure for table `popular_searches`
--

CREATE TABLE `popular_searches` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `label` varchar(120) NOT NULL,
  `image` varchar(255) NOT NULL,
  `link` varchar(255) NOT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `popular_searches`
--

INSERT INTO `popular_searches` (`id`, `label`, `image`, `link`, `sort_order`) VALUES
(1, 'Giày đá bóng', 'assets/images/popular/giay-da-bong.webp', '/category?id=1', 1),
(2, 'Vợt cầu lông', 'assets/images/popular/vot-cau-long.webp', '/category?id=2', 2),
(3, 'Vợt Pickleball', 'assets/images/popular/vot-pickleball.webp', '/category?id=3', 3),
(4, 'Đồ bơi', 'assets/images/popular/do-boi.webp', '/category?id=4', 4),
(5, 'Giày chạy bộ', 'assets/images/popular/giay-chay-bo.webp', '/category?id=5', 5),
(6, 'Bóng rổ', 'assets/images/popular/bong-ro.webp', '/category?id=7', 6),
(7, 'Dụng cụ Yoga', 'assets/images/popular/dung-cu-yoga.webp', '/category?id=8', 7);

-- --------------------------------------------------------

--
-- Table structure for table `products`
--

CREATE TABLE `products` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_category` bigint(20) UNSIGNED NOT NULL,
  `id_type` bigint(20) UNSIGNED NOT NULL,
  `id_brand` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(220) NOT NULL,
  `image` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `price` decimal(12,0) NOT NULL,
  `old_price` decimal(12,0) DEFAULT NULL,
  `gender` enum('male','female','unisex') NOT NULL DEFAULT 'unisex',
  `status` enum('normal','new','hot') NOT NULL DEFAULT 'normal',
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `products`
--

INSERT INTO `products` (`id`, `id_category`, `id_type`, `id_brand`, `name`, `image`, `description`, `price`, `old_price`, `gender`, `status`, `active`, `created_at`) VALUES
(1, 1, 1, 1, 'Quần Áo bóng đá HDSports BulBal', 'uploads/products/product-b6f46f1af54c4741a47b3c26b06ea5b9.jpg', 'Quần Áo bóng đá nữ HDSports BulBal.', '149000', NULL, 'female', 'hot', 1, '2026-11-22 08:14:41'),
(2, 1, 2, 3, 'Quần bóng đá HDSports 02', 'assets/images/products/san-pham-02-quan-bong-da.webp', 'Quần bóng đá HDSports 02 thuộc bộ môn Bóng đá. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '289000', NULL, 'unisex', 'normal', 0, '2026-11-22 08:14:41'),
(3, 1, 3, 3, 'Giày đá bóng Adidas F50 Pro', 'uploads/products/product-0b238af65aca483ca733bea2e88b3698.webp', 'Giày đá bóng Adidas F50 Pro. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '1590000', NULL, 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(4, 1, 4, 5, 'Quả bóng đá Asics sea 2', 'assets/images/products/san-pham-04-bong-da.webp', 'Quả bóng đá Asics sea 2. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '650000', '812000', 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(5, 1, 5, 1, 'Tất bóng đá cổ cao HDSports', 'assets/images/products/san-pham-05-phu-kien-bong-da.webp', 'Phụ kiện Tất bóng đá cổ cao HDSports. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '89000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(6, 1, 1, 1, 'Quần Áo bóng đá HDSports Fire 5', 'assets/images/products/san-pham-06-ao-bong-da.webp', 'Quần Áo bóng đá HDSports Fire 5. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '200000', NULL, 'male', 'hot', 1, '2026-11-22 08:14:41'),
(7, 1, 2, 8, 'Quần bóng đá HDSports 07', 'assets/images/products/san-pham-07-quan-bong-da.webp', 'Quần bóng đá HDSports 07 thuộc bộ môn Bóng đá. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '1890000', NULL, 'female', 'new', 0, '2026-11-22 08:14:41'),
(8, 1, 3, 2, 'Giày đá bóng Nike Phantom 6', 'uploads/products/product-ab60b177182341368620004356ea0912.jpg', 'Giày đá bóng Nike Phantom 6. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '850000', '1000000', 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(9, 1, 4, 2, 'Quả bóng đá World Cup 2026', 'assets/images/products/san-pham-09-bong-da.webp', 'Quả bóng đá World Cup 2026.', '559000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(10, 1, 5, 1, 'Phụ kiện bóng đá Ốp Bảo Vệ ống đồng HDSports', 'assets/images/products/san-pham-10-phu-kien-bong-da.webp', 'Phụ kiện bóng đá Ốp Bảo Vệ ống đồng HDSports.', '990000', NULL, 'female', 'new', 1, '2026-11-22 08:14:41'),
(11, 1, 1, 4, 'Quần Áo bóng đá Bồ Đào Nha 2026', 'uploads/products/product-f317ac5886994f5194475047d8826bb0.jpg', 'Quần Áo bóng đá Bồ Đào Nha 2026. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '250000', '300000', 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(12, 1, 2, 3, 'Quần bóng đá HDSports 12', 'assets/images/products/san-pham-12-quan-bong-da.webp', 'Quần bóng đá HDSports 12 thuộc bộ môn Bóng đá. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '259000', '324000', 'male', 'hot', 0, '2026-11-22 08:14:41'),
(13, 1, 3, 4, 'Giày đá bóng Puma Future 9', 'uploads/products/product-666dd174c77c439f9a8dbe37ea2c4889.jpg', 'Giày đá bóng Puma Future 9. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '600000', NULL, 'male', 'new', 1, '2026-11-22 08:14:41'),
(14, 1, 4, 3, 'Quả bóng UEFA Champions League 2021/22', 'assets/images/products/san-pham-14-bong-da.webp', 'Quả bóng UEFA Champions League 2021/22. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '400000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(15, 2, 6, 6, 'Vợt cầu lông Yonex Astrox 70', 'assets/images/products/san-pham-15-vot-cau-long.webp', 'Vợt cầu lông Yonex Astrox 70.', '399000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(16, 2, 7, 7, 'Giày cầu lông Li-ning Destroy Plus', 'assets/images/products/san-pham-16-giay-cau-long.webp', 'Giày cầu lông HDSports 16 thuộc bộ môn Cầu lông. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '1350000', '1500000', 'male', 'new', 1, '2026-11-22 08:14:41'),
(17, 2, 8, 6, 'Áo cầu lông Yonex pink', 'assets/images/products/san-pham-17-ao-cau-long.webp', 'Áo cầu lông Yonex pink.', '250000', NULL, 'female', 'normal', 1, '2026-11-22 08:14:41'),
(18, 2, 9, 9, 'Cầu lông Li-ning', 'assets/images/products/san-pham-18-cau-long.webp', 'Vợt cầu lông Li-ning Alpha 6', '350000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(19, 2, 6, 10, 'Vợt cầu lông Li-ning Alpha 6', 'assets/images/products/san-pham-19-vot-cau-long.webp', 'Vợt cầu lông Li-ning Alpha 6', '1890000', NULL, 'female', 'new', 1, '2026-11-22 08:14:41'),
(20, 2, 7, 1, 'Giày cầu lông Yonex Strates', 'assets/images/products/san-pham-20-giay-cau-long.webp', 'Giày cầu lông Yonex Strates 2026.', '1500000', '1770000', 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(21, 2, 8, 6, 'Áo cầu lông Yonex Red 8', 'assets/images/products/san-pham-21-ao-cau-long.webp', 'Áo cầu lông Yonex Red 8', '459000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(22, 2, 9, 6, 'Cầu lông Yonex', 'assets/images/products/san-pham-22-cau-long.webp', 'Cầu lông HDSports 22 thuộc bộ môn Cầu lông. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '400000', NULL, 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(23, 3, 10, 9, 'Vợt Pickleball Wilson Cadence 16', 'assets/images/products/san-pham-23-vot-pickleball.webp', 'Vợt Pickleball Wilson Cadence 16.', '1450000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(24, 3, 11, 7, 'Giày Pickleball Mizuno Classic', 'assets/images/products/san-pham-24-giay-pickleball.webp', 'Giày Pickleball Mizuno Classic', '890000', '1000000', 'male', 'hot', 1, '2026-11-22 08:14:41'),
(25, 3, 12, 6, 'Bóng Pickleball Yonex', 'assets/images/products/san-pham-25-bong-pickleball.webp', 'Bóng Pickleball Yonex', '149000', NULL, 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(26, 3, 13, 7, 'Phụ kiện Pickleball HDSports 26', 'assets/images/products/san-pham-26-phu-kien-pickleball.webp', 'Phụ kiện Pickleball HDSports 26 thuộc bộ môn Pickleball. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '289000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(27, 3, 10, 1, 'Vợt Pickleball HDSports Pro', 'assets/images/products/san-pham-27-vot-pickleball.webp', 'Vợt Pickleball HDSports Pro.', '399000', NULL, 'female', 'hot', 1, '2026-11-22 08:14:41'),
(28, 3, 11, 1, 'Giày Pickleball HDSports Lite', 'assets/images/products/san-pham-28-giay-pickleball.webp', 'Giày Pickleball HDSports Lite.', '650000', '812000', 'female', 'new', 1, '2026-11-22 08:14:41'),
(29, 3, 12, 1, 'Bóng Pickleball HDSports Alpha', 'assets/images/products/san-pham-29-bong-pickleball.webp', 'Bóng Pickleball HDSports Alpha.', '150000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(30, 3, 13, 6, 'Cuốn cán Pickleball Yonex', 'assets/images/products/san-pham-30-phu-kien-pickleball.webp', 'Phụ kiện Pickleball HDSports 30 thuộc bộ môn Pickleball. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '60000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(31, 4, 14, 3, 'Kính bơi Adidas Blue Light', 'assets/images/products/san-pham-31-kinh-boi.webp', 'Kính bơi Adidas Blue Light.', '1890000', NULL, 'female', 'new', 1, '2026-11-22 08:14:41'),
(32, 4, 15, 2, 'Đồ bơi Nike Black 2', 'assets/images/products/san-pham-32-do-boi.webp', 'Đồ bơi Nike Black 2', '175000', '219000', 'female', 'hot', 1, '2026-11-22 08:14:41'),
(33, 4, 16, 4, 'Mũ bơi Puma 50', 'assets/images/products/san-pham-33-mu-boi.webp', 'Mũ bơi Puma 50 thuộc bộ môn Bơi lội. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '459000', NULL, 'male', 'hot', 1, '2026-11-22 08:14:41'),
(34, 4, 17, 5, 'Ván tập bơi Asics', 'assets/images/products/san-pham-34-phu-kien-boi.webp', 'Phụ kiện bơi HDSports 34 thuộc bộ môn Bơi lội. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '990000', NULL, 'unisex', 'new', 1, '2026-11-22 08:14:41'),
(35, 4, 14, 8, 'Kính bơi Speedo Deep', 'assets/images/products/san-pham-35-kinh-boi.webp', 'Kính bơi HDSports 35 thuộc bộ môn Bơi lội. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '1450000', NULL, 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(36, 4, 15, 7, 'Đồ bơi Mizuno', 'assets/images/products/san-pham-36-do-boi.webp', 'Mũ bơi Speedo thuộc bộ môn Bơi lội. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '259000', '324000', 'male', 'hot', 1, '2026-11-22 08:14:41'),
(37, 4, 16, 8, 'Mũ bơi Speedo', 'assets/images/products/san-pham-37-mu-boi.webp', 'Mũ bơi Speedo', '149000', NULL, 'female', 'new', 1, '2026-11-22 08:14:41'),
(38, 4, 17, 1, 'Phụ kiện nút bịch tai bóng nước HDSports', 'assets/images/products/san-pham-38-phu-kien-boi.webp', 'Phụ kiện nút bịch tai bóng nước HDSports. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '150000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(39, 5, 18, 2, 'Giày chạy bộ Nike Blade 2', 'assets/images/products/san-pham-39-giay-chay-bo.webp', 'Giày chạy bộ Nike Blade 2', '399000', NULL, 'male', 'hot', 1, '2026-11-22 08:14:41'),
(40, 5, 19, 2, 'Áo chạy bộ Nike Việt Nam', 'assets/images/products/san-pham-40-ao-chay-bo.webp', 'Áo chạy bộ Nike Việt Nam', '650000', '812000', 'male', 'new', 1, '2026-11-22 08:14:41'),
(41, 6, 21, 9, 'Vợt Tennis Wilson Six', 'assets/images/products/san-pham-41-vot-tennis.webp', 'Vợt Tennis Wilson Six', '890000', NULL, 'unisex', 'normal', 1, '2026-11-22 08:14:41'),
(42, 6, 22, 3, 'Giày Tennis Adidas GameCourt 3', 'assets/images/products/san-pham-42-giay-tennis.webp', 'Giày Tennis Adidas GameCourt 3 chính hãng.', '1290000', NULL, 'female', 'hot', 1, '2026-11-22 08:14:41'),
(43, 7, 24, 10, 'Giày bóng rổ Li-ning Bombom', 'assets/images/products/san-pham-43-giay-bong-ro.webp', 'Giày bóng rổ Li-ning Bombom', '1890000', NULL, 'male', 'new', 1, '2026-11-22 08:14:41'),
(44, 7, 25, 5, 'Bóng rổ NBA Asics Authentic', 'assets/images/products/san-pham-44-bong-ro.webp', 'Bóng rổ Asics Authentic', '675000', '819000', 'unisex', 'hot', 1, '2026-11-22 08:14:41'),
(45, 8, 27, 1, 'Thảm Yoga HDSports', 'assets/images/products/san-pham-45-tham-yoga.webp', 'Thảm Yoga HDSports 45 thuộc bộ môn Gym & Yoga. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '459000', NULL, 'female', 'hot', 1, '2026-11-22 08:14:41'),
(46, 8, 28, 1, 'Tạ tập 5/10/15 kg HDSports', 'assets/images/products/san-pham-46-ta-tap.webp', 'Tạ tập 5/10/15 kg HDSports thuộc bộ môn Gym & Yoga. Bạn có thể xem giá bán, lựa chọn kích thước và màu sắc có sẵn trước khi đặt hàng.', '990000', NULL, 'female', 'new', 1, '2026-11-22 08:14:41'),
(47, 1, 1, 3, 'Quần Áo Bóng Đá Argentina 2026', 'uploads/products/product-0a09a47faca54f26ac4d264ab0e472cc.webp', 'Áo đấu Messi thi đấu World Cup 2026', '250000', '350000', 'unisex', 'hot', 1, '2026-11-26 04:56:21'),
(48, 8, 32, 1, 'Bóng tập Yoga & Gym HDSports', 'uploads/products/product-7593ce1f4d2740bfb55f3648170c6fbd.jpg', 'Bóng tập Yoga & Gym', '200000', NULL, 'unisex', 'hot', 1, '2026-11-27 14:58:07'),
(49, 5, 18, 7, 'Giày chạy bộ Mizuno Wave Ex', 'uploads/products/product-b9717e7816f54f3e8c2bc43863b4904e.webp', 'Giày chạy bộ Mizuno Wave Ex', '1750000', '1999000', 'male', 'new', 1, '2026-11-27 15:13:10');

-- --------------------------------------------------------

--
-- Table structure for table `product_types`
--

CREATE TABLE `product_types` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_category` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(140) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `product_types`
--

INSERT INTO `product_types` (`id`, `id_category`, `name`) VALUES
(1, 1, 'Bộ đồ bóng đá'),
(4, 1, 'Bóng đá'),
(3, 1, 'Giày đá bóng'),
(5, 1, 'Phụ kiện bóng đá'),
(2, 1, 'Quần bóng đá'),
(8, 2, 'Áo cầu lông'),
(9, 2, 'Cầu lông'),
(7, 2, 'Giày cầu lông'),
(6, 2, 'Vợt cầu lông'),
(12, 3, 'Bóng Pickleball'),
(11, 3, 'Giày Pickleball'),
(13, 3, 'Phụ kiện Pickleball'),
(10, 3, 'Vợt Pickleball'),
(15, 4, 'Đồ bơi'),
(14, 4, 'Kính bơi'),
(16, 4, 'Mũ bơi'),
(17, 4, 'Phụ kiện bơi'),
(19, 5, 'Áo chạy bộ'),
(18, 5, 'Giày chạy bộ'),
(20, 5, 'Quần chạy bộ'),
(23, 6, 'Bóng Tennis'),
(22, 6, 'Giày Tennis'),
(21, 6, 'Vợt Tennis'),
(26, 7, 'Áo bóng rổ'),
(25, 7, 'Bóng rổ'),
(24, 7, 'Giày bóng rổ'),
(32, 8, 'Bóng yoga'),
(29, 8, 'Dây kháng lực'),
(28, 8, 'Tạ tập'),
(27, 8, 'Thảm Yoga');

-- --------------------------------------------------------

--
-- Table structure for table `product_variants`
--

CREATE TABLE `product_variants` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `id_product` bigint(20) UNSIGNED NOT NULL,
  `size` varchar(20) NOT NULL DEFAULT 'FREE',
  `color` varchar(60) NOT NULL,
  `color_hex` char(7) NOT NULL,
  `stock` int(11) NOT NULL DEFAULT 0
) ;

--
-- Dumping data for table `product_variants`
--

INSERT INTO `product_variants` (`id`, `id_product`, `size`, `color`, `color_hex`, `stock`) VALUES
(1, 1, 'S', 'Trắng', '#eeeeee', 0),
(2, 1, 'M', 'Xanh', '#1d68be', 10),
(3, 1, 'L', 'Đỏ', '#d52e36', 11),
(4, 1, 'XL', 'Đen', '#222222', 12),
(5, 2, 'S', 'Xanh', '#1d68be', 2),
(6, 2, 'M', 'Đỏ', '#d52e36', 11),
(7, 2, 'L', 'Đen', '#222222', 12),
(8, 2, 'XL', 'Trắng', '#eeeeee', 13),
(9, 3, '38', 'Đỏ', '#d52e36', 10),
(10, 3, '39', 'Đen', '#222222', 12),
(11, 3, '40', 'Trắng', '#eeeeee', 13),
(12, 3, '41', 'Xanh', '#1d68be', 14),
(13, 4, 'FREE', 'Đen', '#222222', 12),
(14, 5, 'FREE', 'Trắng', '#eeeeee', 13),
(15, 6, 'S', 'Xanh', '#1d68be', 12),
(16, 6, 'M', 'Đỏ', '#d52e36', 15),
(17, 6, 'L', 'Đen', '#222222', 16),
(18, 6, 'XL', 'Trắng', '#eeeeee', 17),
(19, 7, 'S', 'Đỏ', '#d52e36', 15),
(20, 7, 'M', 'Đen', '#222222', 16),
(21, 7, 'L', 'Trắng', '#eeeeee', 17),
(22, 7, 'XL', 'Xanh', '#1d68be', 18),
(23, 8, '38', 'Đen', '#222222', 15),
(24, 8, '39', 'Trắng', '#eeeeee', 17),
(26, 8, '41', 'Đỏ', '#d52e36', 19),
(27, 9, 'FREE', 'Trắng', '#eeeeee', 14),
(28, 10, 'FREE', 'Xanh', '#1d68be', 17),
(29, 11, 'S', 'Đỏ', '#d52e36', 19),
(30, 11, 'M', 'Đen', '#222222', 20),
(31, 11, 'L', 'Trắng', '#eeeeee', 21),
(32, 11, 'XL', 'Xanh', '#1d68be', 8),
(33, 12, 'S', 'Đen', '#222222', 14),
(34, 12, 'M', 'Trắng', '#eeeeee', 20),
(35, 12, 'L', 'Xanh', '#1d68be', 7),
(36, 12, 'XL', 'Đỏ', '#d52e36', 9),
(37, 13, '38', 'Trắng', '#eeeeee', 21),
(38, 13, '39', 'Xanh', '#1d68be', 8),
(39, 13, '40', 'Đỏ', '#d52e36', 9),
(40, 13, '41', 'Đen', '#222222', 10),
(42, 15, 'FREE', 'Đỏ', '#d52e36', 9),
(43, 16, '38', 'Đen', '#222222', 10),
(44, 16, '39', 'Trắng', '#eeeeee', 11),
(45, 16, '40', 'Xanh', '#1d68be', 12),
(46, 16, '41', 'Đỏ', '#d52e36', 13),
(47, 17, 'S', 'Trắng', '#eeeeee', 11),
(48, 17, 'M', 'Xanh', '#1d68be', 12),
(49, 17, 'L', 'Đỏ', '#d52e36', 13),
(50, 17, 'XL', 'Đen', '#222222', 14),
(51, 18, 'FREE', 'Xanh', '#1d68be', 12),
(52, 19, 'FREE', 'Đỏ', '#d52e36', 13),
(53, 20, '38', 'Đen', '#222222', 14),
(54, 20, '39', 'Trắng', '#eeeeee', 15),
(55, 20, '40', 'Xanh', '#1d68be', 16),
(56, 20, '41', 'Đỏ', '#d52e36', 17),
(57, 21, 'S', 'Trắng', '#eeeeee', 14),
(58, 21, 'M', 'Xanh', '#1d68be', 16),
(59, 21, 'L', 'Đỏ', '#d52e36', 17),
(60, 21, 'XL', 'Đen', '#222222', 18),
(61, 22, 'FREE', 'Xanh', '#1d68be', 16),
(63, 24, '38', 'Đen', '#222222', 18),
(64, 24, '39', 'Trắng', '#eeeeee', 19),
(65, 24, '40', 'Xanh', '#1d68be', 20),
(66, 24, '41', 'Đỏ', '#d52e36', 21),
(67, 25, 'FREE', 'Trắng', '#eeeeee', 19),
(68, 26, 'FREE', 'Xanh', '#1d68be', 20),
(69, 27, 'FREE', 'Đỏ', '#d52e36', 21),
(70, 28, '38', 'Đen', '#222222', 8),
(71, 28, '39', 'Trắng', '#eeeeee', 9),
(72, 28, '40', 'Xanh', '#1d68be', 10),
(73, 28, '41', 'Đỏ', '#d52e36', 11),
(74, 29, 'FREE', 'Trắng', '#eeeeee', 9),
(75, 30, 'FREE', 'Xanh', '#1d68be', 10),
(76, 31, 'FREE', 'Đỏ', '#d52e36', 11),
(77, 32, 'S', 'Đen', '#222222', 12),
(78, 32, 'M', 'Trắng', '#eeeeee', 13),
(79, 32, 'L', 'Xanh', '#1d68be', 14),
(80, 32, 'XL', 'Đỏ', '#d52e36', 15),
(81, 33, 'FREE', 'Trắng', '#eeeeee', 13),
(82, 34, 'FREE', 'Xanh', '#1d68be', 14),
(83, 35, 'FREE', 'Đỏ', '#d52e36', 15),
(84, 36, 'S', 'Đen', '#222222', 16),
(85, 36, 'M', 'Trắng', '#eeeeee', 17),
(86, 36, 'L', 'Xanh', '#1d68be', 18),
(87, 36, 'XL', 'Đỏ', '#d52e36', 19),
(88, 37, 'FREE', 'Trắng', '#eeeeee', 17),
(89, 38, 'FREE', 'Xanh', '#1d68be', 18),
(90, 39, '38', 'Đỏ', '#d52e36', 19),
(91, 39, '39', 'Đen', '#222222', 20),
(92, 39, '40', 'Trắng', '#eeeeee', 21),
(93, 39, '41', 'Xanh', '#1d68be', 8),
(94, 40, 'S', 'Đen', '#222222', 20),
(95, 40, 'M', 'Trắng', '#eeeeee', 21),
(96, 40, 'L', 'Xanh', '#1d68be', 8),
(97, 40, 'XL', 'Đỏ', '#d52e36', 9),
(98, 41, 'FREE', 'Trắng', '#eeeeee', 21),
(99, 42, '38', 'Xanh', '#1d68be', 8),
(100, 42, '39', 'Đỏ', '#d52e36', 9),
(101, 42, '40', 'Đen', '#222222', 10),
(102, 42, '41', 'Trắng', '#eeeeee', 11),
(103, 43, '38', 'Đỏ', '#d52e36', 9),
(104, 43, '39', 'Đen', '#222222', 10),
(105, 43, '40', 'Trắng', '#eeeeee', 11),
(106, 43, '41', 'Xanh', '#1d68be', 12),
(107, 44, 'FREE', 'Đen', '#222222', 10),
(108, 45, 'FREE', 'Trắng', '#eeeeee', 10),
(109, 46, 'FREE', 'Xanh', '#1d68be', 12),
(110, 47, 'M', 'Trắng Xanh', '#212121', 8),
(111, 47, 'L', 'Trắng Xanh', '#212121', 10),
(112, 47, 'XL', 'Trắng Xanh', '#212121', 10),
(115, 47, 'XXL', 'Trắng Xanh', '#222222', 5),
(116, 14, 'FREE', 'Cam', '#222222', 10),
(117, 48, 'FREE', 'Xanh', '#212121', 20),
(118, 49, '40', 'Xanh', '#212121', 15),
(119, 49, '41', 'Xanh', '#212121', 25),
(120, 49, '42', 'Xanh', '#222222', 10),
(121, 49, '43', 'Xanh', '#222222', 10),
(122, 49, '39', 'Xanh', '#222222', 10),
(123, 49, '38', 'Xanh', '#222222', 10),
(124, 23, 'FREE', 'Xanh', '#0f0d87', 16),
(125, 8, '39', 'Đen', '#222222', 10),
(126, 8, '40', 'Đen', '#222222', 10),
(127, 8, '41', 'Đen', '#222222', 10),
(129, 8, '40', 'Trắng', '#ffffff', 10),
(130, 8, '41', 'Trắng', '#ffffff', 10),
(131, 8, '42', 'Trắng', '#ffffff', 10),
(132, 8, '43', 'Trắng', '#ffffff', 10),
(133, 8, '41', 'Xanh', '#4acf53', 10),
(134, 8, '42', 'Xanh', '#46b937', 10),
(135, 8, '43', 'Xanh', '#549f23', 10),
(136, 8, '44', 'Xanh', '#2fa237', 9),
(137, 8, '45', 'Xanh', '#3fb33d', 10),
(138, 8, '36', 'Hồng', '#f471bd', 10),
(139, 8, '37', 'Hồng', '#ec88d2', 10),
(140, 8, '38', 'Hồng', '#c7669e', 10),
(141, 8, '39', 'Hồng', '#d56ca4', 10);

-- --------------------------------------------------------

--
-- Table structure for table `testimonials`
--

CREATE TABLE `testimonials` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `customer_name` varchar(140) NOT NULL,
  `location` varchar(140) NOT NULL,
  `content` text NOT NULL,
  `image` varchar(255) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1
) ;

--
-- Dumping data for table `testimonials`
--

-- Demo export: rows for testimonials intentionally omitted.


-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(150) NOT NULL,
  `email` varchar(190) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `password` char(60) NOT NULL,
  `role` enum('user','admin') NOT NULL DEFAULT 'user',
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

--
-- Dumping data for table `users`
--

-- Demo export: rows for users intentionally omitted.


--
-- Indexes for dumped tables
--

--
-- Indexes for table `banners`
--
ALTER TABLE `banners`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_banner_active` (`active`,`sort_order`);

--
-- Indexes for table `brands`
--
ALTER TABLE `brands`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_brand_name` (`name`),
  ADD KEY `idx_brand_featured` (`is_featured`);

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_categories_name` (`name`),
  ADD UNIQUE KEY `uq_categories_slug` (`slug`),
  ADD KEY `idx_categories_home` (`show_on_home`,`sort_order`);

--
-- Indexes for table `coupons`
--
ALTER TABLE `coupons`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_coupon_code` (`code`);

--
-- Indexes for table `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_orders_code` (`order_code`),
  ADD KEY `idx_orders_user_time` (`id_user`,`created_at`),
  ADD KEY `idx_orders_status` (`status`);

--
-- Indexes for table `order_items`
--
ALTER TABLE `order_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_order_items_order` (`id_order`),
  ADD KEY `idx_order_items_product` (`id_product`),
  ADD KEY `idx_order_items_variant` (`id_variant`);

--
-- Indexes for table `order_status_history`
--
ALTER TABLE `order_status_history`
  ADD PRIMARY KEY (`id`),
  ADD KEY `ix_history_order_time` (`id_order`,`created_at`),
  ADD KEY `ix_history_actor` (`actor_user_id`);

--
-- Indexes for table `payment_transactions`
--
ALTER TABLE `payment_transactions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_payment_txn_ref` (`txn_ref`),
  ADD KEY `ix_payment_order` (`id_order`);

--
-- Indexes for table `popular_searches`
--
ALTER TABLE `popular_searches`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_popular_sort` (`sort_order`);

--
-- Indexes for table `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_product_category` (`id_category`,`active`,`status`,`created_at`),
  ADD KEY `idx_product_brand` (`id_brand`,`active`),
  ADD KEY `idx_product_type_category` (`id_type`,`id_category`),
  ADD KEY `idx_product_gender` (`gender`,`active`),
  ADD KEY `idx_product_price` (`price`,`active`);

--
-- Indexes for table `product_types`
--
ALTER TABLE `product_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_type_category` (`id`,`id_category`),
  ADD UNIQUE KEY `uq_type_name_category` (`id_category`,`name`);

--
-- Indexes for table `product_variants`
--
ALTER TABLE `product_variants`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_variant_product_size_color` (`id_product`,`size`,`color`),
  ADD KEY `idx_variant_product_stock` (`id_product`,`stock`);

--
-- Indexes for table `testimonials`
--
ALTER TABLE `testimonials`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_testimonials_active` (`active`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_users_email` (`email`),
  ADD UNIQUE KEY `uq_users_phone` (`phone`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `banners`
--
ALTER TABLE `banners`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `brands`
--
ALTER TABLE `brands`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `coupons`
--
ALTER TABLE `coupons`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `orders`
--
ALTER TABLE `orders`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `order_items`
--
ALTER TABLE `order_items`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `order_status_history`
--
ALTER TABLE `order_status_history`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=45;

--
-- AUTO_INCREMENT for table `payment_transactions`
--
ALTER TABLE `payment_transactions`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `popular_searches`
--
ALTER TABLE `popular_searches`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `products`
--
ALTER TABLE `products`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `product_types`
--
ALTER TABLE `product_types`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `product_variants`
--
ALTER TABLE `product_variants`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `testimonials`
--
ALTER TABLE `testimonials`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `fk_order_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `order_items`
--
ALTER TABLE `order_items`
  ADD CONSTRAINT `fk_order_item_order` FOREIGN KEY (`id_order`) REFERENCES `orders` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_order_item_product` FOREIGN KEY (`id_product`) REFERENCES `products` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_order_item_variant` FOREIGN KEY (`id_variant`) REFERENCES `product_variants` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `order_status_history`
--
ALTER TABLE `order_status_history`
  ADD CONSTRAINT `fk_history_order` FOREIGN KEY (`id_order`) REFERENCES `orders` (`id`),
  ADD CONSTRAINT `fk_history_user` FOREIGN KEY (`actor_user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `payment_transactions`
--
ALTER TABLE `payment_transactions`
  ADD CONSTRAINT `fk_payment_order` FOREIGN KEY (`id_order`) REFERENCES `orders` (`id`);

--
-- Constraints for table `products`
--
ALTER TABLE `products`
  ADD CONSTRAINT `fk_product_brand` FOREIGN KEY (`id_brand`) REFERENCES `brands` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_product_category` FOREIGN KEY (`id_category`) REFERENCES `categories` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_product_type_category` FOREIGN KEY (`id_type`,`id_category`) REFERENCES `product_types` (`id`, `id_category`) ON UPDATE CASCADE;

--
-- Constraints for table `product_types`
--
ALTER TABLE `product_types`
  ADD CONSTRAINT `fk_type_category` FOREIGN KEY (`id_category`) REFERENCES `categories` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `product_variants`
--
ALTER TABLE `product_variants`
  ADD CONSTRAINT `fk_variant_product` FOREIGN KEY (`id_product`) REFERENCES `products` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
