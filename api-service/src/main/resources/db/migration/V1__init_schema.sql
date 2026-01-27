-- 1. Table structure for table `roles`
CREATE TABLE `roles`
(
    `name`       varchar(20) NOT NULL,
    `permission` varchar(255) DEFAULT NULL,
    PRIMARY KEY (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 2. Table structure for table `user`
CREATE TABLE `users`
(
    `id`            bigint       NOT NULL AUTO_INCREMENT,
    `created_at`    datetime(6)                    DEFAULT NULL,
    `updated_at`    datetime(6)                    DEFAULT NULL,
    `deleted_at`    datetime(6)                    DEFAULT NULL,
    `is_deleted`    bit(1)       NOT NULL,
    `address`       varchar(200)                   DEFAULT NULL,
    `avatar`        varchar(256)                   DEFAULT NULL,
    `date_of_birth` datetime(6)                    DEFAULT NULL,
    `email`         varchar(100) NOT NULL,
    `gender`        enum ('FEMALE','MALE','OTHER') DEFAULT NULL,
    `name`          varchar(100) NOT NULL,
    `password`      varchar(100) NOT NULL,
    `phone_number`  varchar(15)                    DEFAULT NULL,
    `status`        tinyint      NOT NULL,
    `role_name`     varchar(50)                    DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKob8kqyqqgmefl0aco34akdtpe` (`email`),
    CONSTRAINT `FKon1ivjsd49tglh6pt44jkouib` FOREIGN KEY (`role_name`) REFERENCES `roles` (`name`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 3. Table structure for table `brands`
CREATE TABLE `brands`
(
    `id`          bigint       NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT NULL,
    `updated_at`  datetime(6)  DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `name`        varchar(255) NOT NULL,
    `slug`        varchar(255) NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKpnhnc9urm6fro7oseu9vka70q` (`slug`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 4. Table structure for table `categories`
CREATE TABLE `categories`
(
    `id`          bigint       NOT NULL AUTO_INCREMENT,
    `created_at`  datetime(6)  DEFAULT NULL,
    `updated_at`  datetime(6)  DEFAULT NULL,
    `description` varchar(255) DEFAULT NULL,
    `name`        varchar(255) NOT NULL,
    `slug`        varchar(255) NOT NULL,
    `thumbnail`   varchar(255) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKoul14ho7bctbefv8jywp5v3i2` (`slug`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 5. Table structure for table `products`
CREATE TABLE `products`
(
    `id`            bigint         NOT NULL AUTO_INCREMENT,
    `created_at`    datetime(6)  DEFAULT NULL,
    `updated_at`    datetime(6)  DEFAULT NULL,
    `deleted_at`    datetime(6)  DEFAULT NULL,
    `is_deleted`    bit(1)         NOT NULL,
    `description`   longtext,
    `name`          varchar(350)   NOT NULL,
    `price`         decimal(19, 2) NOT NULL,
    `product_stock` int            NOT NULL,
    `sku`           varchar(100)   NOT NULL,
    `slug`          varchar(255)   NOT NULL,
    `status`        tinyint        NOT NULL,
    `thumbnail`     varchar(255) DEFAULT NULL,
    `view_count`    bigint       DEFAULT NULL,
    `brand_id`      bigint       DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKfhmd06dsmj6k0n90swsh8ie9g` (`sku`),
    UNIQUE KEY `UKostq1ec3toafnjok09y9l7dox` (`slug`),
    KEY `idx_product_slug` (`slug`),
    KEY `idx_product_sku` (`sku`),
    KEY `idx_product_status` (`status`),
    CONSTRAINT `FKa3a4mpsfdf4d2y6r8ra3sc8mv` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 6. Table structure for table `comments`
CREATE TABLE `comments`
(
    `id`         bigint NOT NULL AUTO_INCREMENT,
    `created_at` datetime(6)  DEFAULT NULL,
    `updated_at` datetime(6)  DEFAULT NULL,
    `content`    varchar(255) DEFAULT NULL,
    `rate`       int          DEFAULT NULL,
    `reply`      varchar(255) DEFAULT NULL,
    `product_id` bigint       DEFAULT NULL,
    `user_id`    bigint       DEFAULT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `FK6uv0qku8gsu6x1r2jkrtqwjtn` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `FKqi14bvepnwtjbbaxm7m4v44yg` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 7. Table structure for table `product_category`
CREATE TABLE `product_category`
(
    `product_id`  bigint NOT NULL,
    `category_id` bigint NOT NULL,
    PRIMARY KEY (`product_id`, `category_id`),
    CONSTRAINT `FK5w81wp3eyugvi2lii94iao3fm` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `FKdswxvx2nl2032yjv609r29sdr` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 8. Table structure for table `product_images`
CREATE TABLE `product_images`
(
    `product_id` bigint NOT NULL,
    `image_url`  varchar(255) DEFAULT NULL,
    CONSTRAINT `FKqnq71xsohugpqwf3c9gxmsuy` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- 9. Table structure for table `user_sessions`
CREATE TABLE `user_sessions`
(
    `id`             bigint       NOT NULL AUTO_INCREMENT,
    `created_at`     datetime(6)  DEFAULT NULL,
    `updated_at`     datetime(6)  DEFAULT NULL,
    `acc_expires_at` datetime(6)  NOT NULL,
    `device_id`      varchar(255) NOT NULL,
    `ip_address`     varchar(45)  DEFAULT NULL,
    `jti`            varchar(255) NOT NULL,
    `ref_expires_at` datetime(6)  NOT NULL,
    `user_agent`     varchar(255) DEFAULT NULL,
    `user_id`        bigint       NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `UKijeu37aypirrg8upfuhu1cds8` (`jti`),
    CONSTRAINT `FKh3cxjwm8mcg11cppqjm0ien4u` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;