-- ============================================================
-- 🎬 MOVIE COMPONENT - INITIAL DATA (40 MOVIES BẢN FULL)
-- LƯU Ý: File này chứa toàn bộ dữ liệu về Genres, Movies và Movie_Genres
-- ============================================================

USE cinema_db;
SET FOREIGN_KEY_CHECKS = 0;
SET NAMES utf8mb4;

-- TRUNCATE TABLE genres;
-- TRUNCATE TABLE movies;
-- TRUNCATE TABLE movie_genres;

-- ============================================================
-- 1. GENRES (BỔ SUNG THÊM NHIỀU THỂ LOẠI)
-- ============================================================
INSERT IGNORE INTO genres (id, name, slug) VALUES
(1, 'Hành động', 'hanh-dong'),
(2, 'Khoa học viễn tưởng', 'khoa-hoc-vien-tuong'),
(3, 'Kinh dị', 'kinh-di'),
(4, 'Hài kịch', 'hai-kich'),
(5, 'Tình cảm', 'tinh-cam'),
(6, 'Hoạt hình', 'hoat-hinh'),
(7, 'Phiêu lưu', 'phieu-luu'),
(8, 'Giật gân', 'giat-gan'),
(9, 'Tâm lý', 'tam-ly'),
(10, 'Cổ trang / Thần thoại', 'co-trang-than-thoai'),
(11, 'Gia đình', 'gia-dinh'),
(12, 'Tội phạm', 'toi-pham');

-- ============================================================
-- 2. MOVIES (BỘ DỮ LIỆU ĐỦ CHUẨN 40 PHIM)
-- ============================================================
INSERT IGNORE INTO movies (id, title, slug, original_title, description, duration_minutes, release_date, end_date, poster_url, trailer_url, age_limit, is_3d, language, subtitle, country, status) VALUES
-- 1 - 5 (Phim gốc của bạn)
(1, 'Lật Mặt 7: Một Điều Ước', 'lat-mat-7', 'Lật Mặt 7', 'Một câu chuyện cảm động về tình cảm gia đình và sự hy sinh của người mẹ.', 130, '2026-04-30', '2026-08-30', 'https://example.com/poster/lm7.jpg', 'https://youtube.com/lm7', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'NOW_SHOWING'),
(2, 'Avengers: Secret Wars', 'avengers-secret-wars', 'Avengers: Secret Wars', 'Trận chiến cuối cùng định đoạt số phận của toàn bộ đa vũ trụ Marvel...', 180, '2026-05-01', '2026-07-30', 'https://example.com/poster/avengers.jpg', 'https://youtube.com/avengers', 16, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(3, 'Dune: Part Three', 'dune-part-three', 'Dune: Messiah', 'Hành trình của Paul Atreides vươn lên ngôi vương đa vũ trụ cát tiếp tục...', 160, '2026-11-20', '2027-01-10', 'https://example.com/poster/dune3.jpg', 'https://youtube.com/dune3', 18, 0, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(4, 'Deadpool 3', 'deadpool-3', 'Deadpool 3', 'Sự trở lại bựa nhây của thánh lầy Deadpool phối hợp cùng Wolverine...', 120, '2026-02-14', '2026-05-30', 'https://example.com/poster/dp3.jpg', 'https://youtube.com/dp3', 18, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(5, 'Mai (Re-release)', 'mai-re', 'Mai', 'Phim tình cảm phá đảo mọi kỷ lục doanh thu phòng vé Việt Nam của Trấn Thành.', 135, '2026-01-01', '2026-05-01', 'https://example.com/poster/mai.jpg', 'https://youtube.com/mai', 18, 0, 'Vietnamese', 'English', 'Vietnam', 'ENDED'),

-- 6 - 10
(6, 'Interstellar 2', 'interstellar-2', 'Interstellar: Beyond Time', 'Hành trình khám phá hố đen mới để cứu lấy nhân loại ở dòng thời gian song song.', 165, '2026-09-15', '2026-11-15', 'https://example.com/poster/interstellar2.jpg', 'https://youtube.com/interstellar2', 13, 0, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(7, 'Thám Tử Lừng Danh Conan: Movie 30', 'conan-movie-30', 'Detective Conan: Movie 30', 'Trận chiến cân não giữa Conan và Tổ Chức Áo Đen tại hòn đảo hoang vắng.', 110, '2026-07-05', '2026-09-05', 'https://example.com/poster/conan30.jpg', 'https://youtube.com/conan30', 12, 0, 'Japanese', 'Vietnamese', 'Japan', 'COMING_SOON'),
(8, 'John Wick: Chapter 5', 'john-wick-5', 'John Wick: Chapter 5', 'Sát thủ huyền thoại trỗi dậy từ cõi chết để thanh trừng Hội Đồng Tối Cao.', 145, '2026-05-10', '2026-08-10', 'https://example.com/poster/johnwick5.jpg', 'https://youtube.com/johnwick5', 18, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(9, 'Kẻ Kiến Tạo', 'ke-kien-tao', 'The Creator 2', 'Cuộc chiến khốc liệt giữa loài người và trí tuệ nhân tạo AI thế hệ mới.', 130, '2026-04-12', '2026-07-12', 'https://example.com/poster/creator2.jpg', 'https://youtube.com/creator2', 16, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(10, 'Chị Trợ Lý Của Tôi', 'chi-tro-ly-cua-toi', 'My Perfect Assistant', 'Câu chuyện hài hước, lãng mạn nơi công sở của một tổng tài tài ba.', 115, '2026-05-20', '2026-07-20', 'https://example.com/poster/assistant.jpg', 'https://youtube.com/assistant', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'NOW_SHOWING'),

-- 11 - 15
(11, 'Spider-Man: Beyond the Spider-Verse', 'spiderman-beyond-spiderverse', 'Spider-Man: Beyond the Spider-Verse', 'Miles Morales phải đối mặt với phiên bản hắc ám của chính mình ở vũ trụ khác.', 140, '2026-06-01', '2026-08-01', 'https://example.com/poster/spiderman.jpg', 'https://youtube.com/spiderman', 13, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(12, 'Avatar 3: Dòng Chảy Lửa', 'avatar-3', 'Avatar: The Seed Bearer', 'Jake Sully gặp gỡ bộ tộc tro tàn dữ tợn sử dụng sức mạnh nguyên tố lửa.', 190, '2026-12-18', '2027-03-18', 'https://example.com/poster/avatar3.jpg', 'https://youtube.com/avatar3', 13, 1, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(13, 'Quỷ Quyệt: Phần Cuối', 'quy-quyet-phan-cuoi', 'Insidious: The Dark Realm', 'Gia đình Lambert một lần nữa phải dấn thân vào cõi vô định The Further.', 105, '2026-05-30', '2026-07-30', 'https://example.com/poster/insidious.jpg', 'https://youtube.com/insidious', 18, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(14, 'Nghề Siêu Dễ (Phần 2)', 'nghe-sieu-de-2', 'Extremely Easy Job 2', 'Xóm lao động nghèo lập chuyên án phá đường dây buôn lậu quốc tế trá hình.', 120, '2026-03-01', '2026-05-15', 'https://example.com/poster/nghesieude2.jpg', 'https://youtube.com/nghesieude2', 16, 0, 'Vietnamese', 'English', 'Vietnam', 'ENDED'),
(15, 'Gozilla x Kong: Đế Chế Mới', 'godzilla-x-kong', 'Godzilla x Kong: The New Empire', 'Hai siêu quái vật cổ đại bắt tay chống lại hiểm họa từ sâu trong lòng Trái Đất.', 115, '2026-04-15', '2026-06-30', 'https://example.com/poster/gkx.jpg', 'https://youtube.com/gkx', 13, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),

-- 16 - 20
(16, 'Vùng Đất Câm Lặng: Ngày Một', 'vung-dat-cam-lang', 'A Quiet Place: Day One', 'Quá khứ kinh hoàng vào ngày đầu tiên thế giới bị xâm chiếm bởi quái vật thính giác.', 100, '2026-06-25', '2026-08-25', 'https://example.com/poster/aquietplace.jpg', 'https://youtube.com/aqp', 16, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(17, 'Đất Rừng Phương Nam: Phần 2', 'dat-rung-phuong-nam-2', 'Southern Horizon 2', 'Hành trình trưởng thành của An và Cò giữa sóng gió miền Tây Nam Bộ.', 140, '2026-10-20', '2026-12-30', 'https://example.com/poster/drpn2.jpg', 'https://youtube.com/drpn2', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'COMING_SOON'),
(18, 'Despicable Me 5', 'despicable-me-5', 'Despicable Me 5', 'Quái kiệt Gru và biệt đội Minions chuối vàng quậy phá trong phi vụ trộm mặt trăng mới.', 95, '2026-07-10', '2026-09-10', 'https://example.com/poster/dm5.jpg', 'https://youtube.com/dm5', 9, 1, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(19, 'Bóng Đè 2', 'bong-de-2', 'Sleep Paralysis 2', 'Hiện tượng tâm linh huyền bí xảy ra trong một gia đình tại ngôi nhà cổ Huế.', 110, '2026-05-05', '2026-07-05', 'https://example.com/poster/bongde2.jpg', 'https://youtube.com/bongde2', 18, 0, 'Vietnamese', 'English', 'Vietnam', 'NOW_SHOWING'),
(20, 'Fast & Furious X: Part 2', 'fast-furious-10-2', 'Fast X: Part 2', 'Chặng đường cuối cùng của Dom Toretto và gia đình chống lại ác nhân Dante.', 150, '2026-06-15', '2026-08-30', 'https://example.com/poster/fast10.jpg', 'https://youtube.com/fast10', 16, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),

-- 21 - 25
(21, 'Tấm Cám: Chuyện Chưa Kể 2', 'tam-cam-2', 'The Untold Story 2', 'Cuộc chiến vương quyền khốc liệt và ma mị hơn tại kinh thành Đại Việt cổ đại.', 125, '2026-08-19', '2026-10-19', 'https://example.com/poster/tamcam2.jpg', 'https://youtube.com/tamcam2', 16, 0, 'Vietnamese', 'English', 'Vietnam', 'COMING_SOON'),
(22, 'The Conjuring: Last Rites', 'the-conjuring-4', 'The Conjuring: Last Rites', 'Vụ án tâm linh cuối cùng đầy ghê rợn trong sự nghiệp của hai vợ chồng nhà Warren.', 120, '2026-09-05', '2026-11-05', 'https://example.com/poster/conjuring4.jpg', 'https://youtube.com/conjuring4', 18, 0, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(23, 'Inside Out 3', 'inside-out-3', 'Inside Out 3', 'Riley bước vào cánh cửa đại học cùng với những cảm xúc trưởng thành vô cùng phức tạp.', 105, '2026-06-10', '2026-08-15', 'https://example.com/poster/insideout3.jpg', 'https://youtube.com/insideout3', 0, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(24, 'Chàng Vợ Của Em (Phần 2)', 'chang-vo-cua-em-2', 'My Mr. Wife 2', 'Sự đảo lộn vai trò nam nữ hài hước trong đời sống hôn nhân thời hiện đại.', 115, '2026-02-10', '2026-04-20', 'https://example.com/poster/changvo2.jpg', 'https://youtube.com/changvo2', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'ENDED'),
(25, 'The Batman: Part II', 'the-batman-2', 'The Batman: Part II', 'Hiệp sĩ bóng đêm Bruce Wayne đối đầu với băng đảng tội phạm nguy hiểm mới của Gotham.', 155, '2026-10-02', '2026-12-15', 'https://example.com/poster/batman2.jpg', 'https://youtube.com/batman2', 16, 0, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),

-- 26 - 30
(26, 'Kung Fu Panda 5', 'kung-fu-panda-5', 'Kung Fu Panda 5', 'Thần Long Đại Hiệp Po đi tìm và huấn luyện thế hệ võ sĩ bảo vệ thung lũng mới.', 98, '2026-03-25', '2026-06-15', 'https://example.com/poster/kfp5.jpg', 'https://youtube.com/kfp5', 0, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(27, 'Hương Ga: Tái Xuất', 'huong-ga-tai-xuat', 'Huong Ga: The Return', 'Bà trùm đất cảng trở lại vạch trần thế giới ngầm hiểm ác.', 130, '2026-08-02', '2026-10-02', 'https://example.com/poster/huongga2.jpg', 'https://youtube.com/huongga2', 18, 0, 'Vietnamese', 'English', 'Vietnam', 'COMING_SOON'),
(28, 'Mission: Impossible 9', 'mission-impossible-9', 'Mission: Impossible 9', 'Ethan Hunt thực hiện chuỗi nhiệm vụ nguy hiểm nhất để giải cứu an ninh toàn cầu.', 148, '2026-05-25', '2026-08-25', 'https://example.com/poster/mi9.jpg', 'https://youtube.com/mi9', 16, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(29, 'Ngôi Đền Kỳ Quái 5', 'ngoi-den-ky-quai-5', 'Pee Nak 5', 'Lời nguyền rùng rợn bám riết lấy nhóm bạn lầy lội tại ngôi chùa cổ Thái Lan.', 112, '2026-04-05', '2026-06-20', 'https://example.com/poster/peenak5.jpg', 'https://youtube.com/peenak5', 16, 0, 'Thai', 'Vietnamese', 'Thailand', 'NOW_SHOWING'),
(30, 'Em Và Trịnh: Khúc Ca Tình Cảm', 'em-va-trinh-khuc-ca', 'Em and Trinh: Melody', 'Những góc khuất lãng mạn chưa từng công bố về cuộc đời cố nhạc sĩ Trịnh Công Sơn.', 135, '2026-01-15', '2026-04-15', 'https://example.com/poster/emvatrinh2.jpg', 'https://youtube.com/emvatrinh2', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'ENDED'),

-- 31 - 35
(31, 'Transformers: Kỷ Nguyên Mới', 'transformers-new-era', 'Transformers: Rise of New Era', 'Cuộc chiến khốc liệt phe Autobots bảo vệ Trái Đất trước mối đe dọa vũ trụ cổ xưa.', 142, '2026-06-12', '2026-08-20', 'https://example.com/poster/tf_new.jpg', 'https://youtube.com/tf_new', 13, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(32, 'Gái Già Lắm Chiêu 6', 'gai-gia-lam-chieu-6', 'The Royal Bride 6', 'Cuộc chiến thượng lưu hào nhoáng đầy mưu mô của các nàng dâu hoàng gia xứ Huế.', 122, '2026-07-25', '2026-09-25', 'https://example.com/poster/gaigia6.jpg', 'https://youtube.com/gaigia6', 16, 0, 'Vietnamese', 'English', 'Vietnam', 'COMING_SOON'),
(33, ' Joker: Điên Có Đôi', 'joker-2', 'Joker: Folie à Deux', 'Sự kết hợp điên rồ và đẫm máu giữa Arthur Fleck và nữ quái Harley Quinn.', 138, '2026-05-18', '2026-07-30', 'https://example.com/poster/joker2.jpg', 'https://youtube.com/joker2', 18, 0, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING'),
(34, 'Tèo Em: Trở Lại', 'teo-em-2', 'Teo Em Return', 'Chuyến hành trình dở khóc dở cười xuyên Việt của hai anh em Tí và Tèo.', 110, '2026-04-01', '2026-06-15', 'https://example.com/poster/teoem2.jpg', 'https://youtube.com/teoem2', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'NOW_SHOWING'),
(35, 'Ma Da: Tiếng Oán Dưới Sông', 'ma-da-2', 'Ma Da: The River Whisper', 'Lời nguyền dân gian vùng sông nước miền Tây bắt đầu săn lùng những mạng người tiếp theo.', 108, '2026-08-15', '2026-10-15', 'https://example.com/poster/mada2.jpg', 'https://youtube.com/mada2', 18, 0, 'Vietnamese', 'English', 'Vietnam', 'COMING_SOON'),

-- 36 - 40
(36, 'Mắt Biếc (Bản Giao Hưởng)', 'mat-biec-giao-huong', 'Dreamy Eyes: Symphony', 'Phim tình cảm lãng mạn tái hiện lại dưới nền nhạc giao hưởng da diết.', 120, '2026-02-01', '2026-04-01', 'https://example.com/poster/matbiec.jpg', 'https://youtube.com/matbiec', 13, 0, 'Vietnamese', 'English', 'Vietnam', 'ENDED'),
(37, 'Blade', 'blade-2026', 'Blade: The Vampire Hunter', 'Thợ săn ma cà rồng nửa người nửa quỷ bảo vệ thế giới bóng đêm.', 125, '2026-11-05', '2027-01-05', 'https://example.com/poster/blade.jpg', 'https://youtube.com/blade', 18, 0, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(38, 'Chuyện Ma Gần Nhà: Chương 2', 'chuyen-ma-gan-nha-2', 'Vietnamese Horror Story 2', 'Tập hợp các truyền thuyết đô thị ghê rợn, giật gân tại Việt Nam.', 115, '2026-06-19', '2026-08-19', 'https://example.com/poster/cmgn2.jpg', 'https://youtube.com/cmgn2', 18, 0, 'Vietnamese', 'English', 'Vietnam', 'NOW_SHOWING'),
(39, 'Shrek 5', 'shrek-5', 'Shrek 5', 'Chằn tinh Shrek và lừa Donkey tái xuất trong cuộc phiêu lưu bảo vệ vương quốc Far Far Away.', 102, '2026-07-15', '2026-09-15', 'https://example.com/poster/shrek5.jpg', 'https://youtube.com/shrek5', 0, 1, 'English', 'Vietnamese', 'USA', 'COMING_SOON'),
(40, 'Kẻ Hủy Diệt: Khởi Đầu Mới', 'ke-huy-diet-7', 'Terminator: New Dawn', 'Dòng thời gian hỗn loạn, các người máy sinh học tối tân đối đầu nhau bảo vệ tương lai.', 135, '2026-05-22', '2026-08-22', 'https://example.com/poster/terminator7.jpg', 'https://youtube.com/terminator7', 16, 1, 'English', 'Vietnamese', 'USA', 'NOW_SHOWING')
ON DUPLICATE KEY UPDATE
title = VALUES(title), slug = VALUES(slug), original_title = VALUES(original_title),
description = VALUES(description), duration_minutes = VALUES(duration_minutes),
release_date = VALUES(release_date), end_date = VALUES(end_date), status = VALUES(status);

-- ============================================================
-- 3. MOVIE_GENRES_MAPPING (ÁNH XẠ THỂ LOẠI CHO 40 PHIM)
-- Bảng trung gian giải quyết mối quan hệ Nhiều - Nhiều (Many-to-Many)
-- ============================================================
INSERT IGNORE INTO movie_genres (movie_id, genre_id) VALUES
-- 1. Lật Mặt 7 (Gia đình, Tình cảm)
(1,4), (1,5), (1,11),
-- 2. Avengers: Secret Wars (Hành động, Khoa học viễn tưởng, Phiêu lưu)
(2,1), (2,2), (2,7),
-- 3. Dune: Part Three (Khoa học viễn tưởng, Phiêu lưu)
(3,2), (3,7),
-- 4. Deadpool 3 (Hành động, Hài kịch)
(4,1), (4,4),
-- 5. Mai (Tình cảm, Tâm lý)
(5,5), (5,9),
-- 6. Interstellar 2 (Khoa học viễn tưởng, Tâm lý)
(6,2), (6,9),
-- 7. Conan Movie 30 (Hoạt hình, Tội phạm, Giật gân)
(7,6), (7,12), (7,8),
-- 8. John Wick 5 (Hành động, Tội phạm, Giật gân)
(8,1), (8,12), (8,8),
-- 9. Kẻ Kiến Tạo 2 (Hành động, Khoa học viễn tưởng)
(9,1), (9,2),
-- 10. Chị Trợ Lý Của Tôi (Hài kịch, Tình cảm)
(10,4), (10,5),
-- 11. Spider-Man (Hoạt hình, Hành động, Khoa học viễn tưởng)
(11,6), (11,1), (11,2),
-- 12. Avatar 3 (Hành động, Khoa học viễn tưởng, Phiêu lưu)
(12,1), (12,2), (12,7),
-- 13. Quỷ Quyệt: Phần Cuối (Kinh dị, Giật gân)
(13,3), (13,8),
-- 14. Nghề Siêu Dễ 2 (Hài kịch, Tội phạm)
(14,4), (14,12),
-- 15. Godzilla x Kong (Hành động, Phiêu lưu)
(15,1), (15,7),
-- 16. Vùng Đất Câm Lặng (Kinh dị, Khoa học viễn tưởng)
(16,3), (16,2),
-- 17. Đất Rừng Phương Nam 2 (Cổ trang, Tâm lý, Gia đình)
(17,10), (17,9), (17,11),
-- 18. Despicable Me 5 (Hoạt hình, Hài kịch, Gia đình)
(18,6), (18,4), (18,11),
-- 19. Bóng Đè 2 (Kinh dị)
(19,3),
-- 20. Fast & Furious X: Part 2 (Hành động, Tội phạm, Giật gân)
(20,1), (20,12), (20,8),
-- 21. Tấm Cám 2 (Cổ trang, Thần thoại, Kinh dị)
(21,10), (21,3),
-- 22. The Conjuring 4 (Kinh dị, Giật gân)
(22,3), (22,8),
-- 23. Inside Out 3 (Hoạt hình, Gia đình, Tâm lý)
(23,6), (23,11), (23,9),
-- 24. Chàng Vợ Của Em 2 (Hài kịch, Tình cảm)
(24,4), (24,5),
-- 25. The Batman: Part II (Hành động, Tội phạm, Giật gân)
(25,1), (25,12), (25,8),
-- 26. Kung Fu Panda 5 (Hoạt hình, Hành động, Hài kịch)
(26,6), (26,1), (26,4),
-- 27. Hương Ga 2 (Hành động, Tội phạm)
(27,1), (27,12),
-- 28. Mission Invisible 9 (Hành động, Giật gân)
(28,1), (28,8),
-- 29. Ngôi Đền Kỳ Quái 5 (Kinh dị, Hài kịch)
(29,3), (29,4),
-- 30. Em Và Trịnh 2 (Tình cảm, Tâm lý)
(30,5), (30,9),
-- 31. Transformers (Hành động, Khoa học viễn tưởng)
(31,1), (31,2),
-- 32. Gái Già Lắm Chiêu 6 (Hài kịch, Tâm lý)
(32,4), (32,9),
-- 33. Joker 2 (Tội phạm, Tâm lý, Giật gân)
(33,12), (33,9), (33,8),
-- 34. Tèo Em 2 (Hài kịch, Gia đình)
(34,4), (34,11),
-- 35. Ma Da 2 (Kinh dị)
(35,3),
-- 36. Mắt Biếc: Symphony (Tình cảm, Tâm lý)
(36,5), (36,9),
-- 37. Blade (Hành động, Kinh dị)
(37,1), (37,3),
-- 38. Chuyện Ma Gần Nhà 2 (Kinh dị)
(38,3),
-- 39. Shrek 5 (Hoạt hình, Hài kịch, Phiêu lưu)
(39,6), (39,4), (39,7),
-- 40. Kẻ Hủy Diệt 7 (Hành động, Khoa học viễn tưởng)
(40,1), (40,2);

SET FOREIGN_KEY_CHECKS = 1;
-- ============================================================
-- 🎬 END OF MOVIE COMPONENT DATA
-- ============================================================