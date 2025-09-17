-- 최상위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(1, '상의', 1, null),
(2, '하의', 1, null),
(3, '아우터', 1, null),
(4, '신발', 1, null),
(5, '가방', 1, null),
(6, '악세서리', 1, null);

-- 상의 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(10, '티셔츠', 2, 1),
(11, '셔츠', 2, 1),
(12, '니트', 2, 1),
(13, '후드', 2, 1),
(14, '맨투맨', 2, 1);

-- 하의 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(20, '청바지', 2, 2),
(21, '슬랙스', 2, 2),
(22, '면바지', 2, 2),
(23, '반바지', 2, 2),
(24, '트레이닝', 2, 2);

-- 아우터 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(30, '코트', 2, 3),
(31, '자켓', 2, 3),
(32, '패딩', 2, 3),
(33, '가디건', 2, 3),
(34, '블레이저', 2, 3);

-- 신발 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(40, '운동화', 2, 4),
(41, '구두', 2, 4),
(42, '샌들', 2, 4),
(43, '부츠', 2, 4),
(44, '슬리퍼', 2, 4);

-- 가방 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(50, '백팩', 2, 5),
(51, '크로스백', 2, 5),
(52, '토트백', 2, 5),
(53, '클러치', 2, 5),
(54, '지갑', 2, 5);

-- 악세서리 하위 카테고리
INSERT INTO categories (id, name, level, parent_id) VALUES
(60, '모자', 2, 6),
(61, '시계', 2, 6),
(62, '벨트', 2, 6),
(63, '안경', 2, 6),
(64, '쥬얼리', 2, 6);

-- 3레벨 카테고리 (티셔츠 하위)
INSERT INTO categories (id, name, level, parent_id) VALUES
(100, '반팔 티셔츠', 3, 10),
(101, '긴팔 티셔츠', 3, 10),
(102, '나시', 3, 10);

-- 3레벨 카테고리 (청바지 하위)
INSERT INTO categories (id, name, level, parent_id) VALUES
(200, '스키니진', 3, 20),
(201, '와이드진', 3, 20),
(202, '스트레이트진', 3, 20);

-- 3레벨 카테고리 (운동화 하위)
INSERT INTO categories (id, name, level, parent_id) VALUES
(400, '런닝화', 3, 40),
(401, '농구화', 3, 40),
(402, '스니커즈', 3, 40);