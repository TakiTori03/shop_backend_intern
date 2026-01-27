-- 1. Chèn Roles (Quyền hạn hệ thống)
INSERT INTO `roles` (`name`, `permission`)
VALUES ('ADMIN', 'ALL_PRIVILEGES'),
       ('USER', 'USER_PRIVILEGES');

-- 2. Chèn 10 Brands mẫu (Thương hiệu đồ điện tử)
INSERT INTO `brands` (`name`, `slug`, `description`, `created_at`)
VALUES ('Apple', 'apple', 'Hệ sinh thái iPhone, iPad, MacBook đỉnh cao', NOW()),
       ('Samsung', 'samsung', 'Gã khổng lồ công nghệ Hàn Quốc: Smartphone, TV, Gia dụng', NOW()),
       ('Sony', 'sony', 'Đỉnh cao âm thanh, hình ảnh và máy chơi game PlayStation', NOW()),
       ('Asus', 'asus', 'Laptop văn phòng và linh kiện gaming ROG hàng đầu', NOW()),
       ('Dell', 'dell', 'Dòng laptop bền bỉ và màn hình đồ họa chuyên nghiệp', NOW()),
       ('Logitech', 'logitech', 'Phụ kiện máy tính, chuột và bàn phím số 1 thế giới', NOW()),
       ('Xiaomi', 'xiaomi', 'Hệ sinh thái thông minh, smartphone cấu hình cao giá rẻ', NOW()),
       ('LG', 'lg', 'Dẫn đầu công nghệ màn hình OLED và đồ gia dụng thông minh', NOW()),
       ('MSI', 'msi', 'Thương hiệu chuyên biệt cho Laptop Gaming và Card đồ họa', NOW()),
       ('Marshall', 'marshall', 'Biểu tượng âm thanh cổ điển với chất âm đặc trưng', NOW());

-- 3. Chèn 10 Categories mẫu (Danh mục đồ điện tử)
INSERT INTO `categories` (`name`, `slug`, `description`, `created_at`, `thumbnail`)
VALUES ('Điện thoại', 'dien-thoai', 'Smartphone, điện thoại phổ thông và máy tính bảng', NOW(),
        'https://static.vecteezy.com/system/resources/thumbnails/006/795/445/small/smartphone-icon-cellphone-mobile-phone-sign-symbol-vector.jpg'),
       ('Laptop', 'laptop', 'Máy tính xách tay văn phòng, gaming và workstation', NOW(),
        'https://png.pngtree.com/png-vector/20190927/ourmid/pngtree-laptop-icon-png-image_1753317.jpg'),
       ('Màn hình', 'man-hinh', 'Màn hình máy tính từ văn phòng đến đồ họa 4K', NOW(),
        'https://cdn.vectorstock.com/i/500p/61/13/led-tv-icon-modern-display-vector-60966113.jpg'),
       ('Âm thanh', 'am-thanh', 'Tai nghe, loa bluetooth và dàn âm thanh gia đình', NOW(),
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSSOe7r1OLG6MLnKLgjGw7xgGkNSzHXXH8EkA&s'),
       ('Linh kiện PC', 'linh-kien-pc', 'CPU, RAM, VGA và các bộ phận lắp ráp máy tính', NOW(),
        'https://png.pngtree.com/png-vector/20201206/ourmid/pngtree-transistors-and-computer-components-glyph-isometric-icons-png-image_2512839.jpg'),
       ('Đồng hồ thông minh', 'smartwatch', 'Apple Watch, Galaxy Watch và vòng đeo tay sức khỏe', NOW(),
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQd0z7SHDdwyv6csumYElcdSnIgIDUddjO-LA&s'),
       ('Máy ảnh', 'may-anh', 'Máy ảnh Mirrorless, DSLR và phụ kiện nhiếp ảnh', NOW(),
        'https://static.vecteezy.com/system/resources/thumbnails/006/998/431/small/photo-camera-icons-photo-camera-icon-design-illustration-photo-camera-simple-sign-photo-camera-image-vector.jpg'),
       ('Thiết bị mạng', 'thiet-bi-mang', 'Router Wifi, bộ kích sóng và thiết bị mạng chuyên dụng', NOW(),
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTAEWEI9wBzGGoe4Aq4kAcmT9Ha-Tnk6J5Q1g&s'),
       ('Chuột & Bàn phím', 'chuot-ban-phim', 'Các loại chuột gaming, bàn phím cơ và combo văn phòng', NOW(),
        'https://www.shutterstock.com/image-vector/vector-illustration-wireless-mouse-keyboard-260nw-2313943651.jpg'),
       ('Máy chơi game', 'console', 'PlayStation, Nintendo Switch và các máy cầm tay', NOW(),
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQ1AVhbjeg24GC_tWIM3DFLXnbzBXoTFUv8SQ&s');

-- 4. Chèn một User Admin mặc định (Password: 123456)
INSERT INTO `users` (`email`, `password`, `name`, `role_name`, `status`, `is_deleted`, `created_at`, `avatar`)
VALUES ('admin@localhost.com', '$2a$10$0aaW2D63onwTcelon50dF.RKusf7bNbyYYKMPD1iz8qcCSNYq9BFG', 'Admin', 'ADMIN',
        1, 0, NOW(),
        'https://media.istockphoto.com/id/954805524/vector/gear-icon-vector-male-user-person-profile-avatar-symbol-on-cog-wheel-for-settings-and.jpg?s=612x612&w=0&k=20&c=-3RDhk49KIK3XUwbjB9P6UkQ0NLWRgBdnB7hrieR-pA=');