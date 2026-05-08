-- ============================================
-- HỆ THỐNG QUẢN LÝ SINH VIÊN
-- Database: student_management
-- ============================================

CREATE DATABASE IF NOT EXISTS student_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE student_management;

-- ============================================
-- 1. Bảng khoa
-- ============================================
CREATE TABLE IF NOT EXISTS khoa (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_khoa VARCHAR(20) NOT NULL UNIQUE,
    ten_khoa VARCHAR(150) NOT NULL,
    mo_ta TEXT
);

-- ============================================
-- 2. Bảng lớp học
-- ============================================
CREATE TABLE IF NOT EXISTS lop_hoc (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_lop VARCHAR(20) NOT NULL UNIQUE,
    ten_lop VARCHAR(100) NOT NULL,
    khoa_id INT,
    nam_hoc VARCHAR(20),
    si_so INT DEFAULT 0,
    FOREIGN KEY (khoa_id) REFERENCES khoa(id) ON DELETE SET NULL
);

-- ============================================
-- 3. Bảng sinh viên
-- ============================================
CREATE TABLE IF NOT EXISTS sinh_vien (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_sv VARCHAR(20) NOT NULL UNIQUE,
    ho_ten VARCHAR(150) NOT NULL,
    ngay_sinh DATE,
    gioi_tinh VARCHAR(10) DEFAULT 'Nam',
    dia_chi TEXT,
    email VARCHAR(150),
    so_dien_thoai VARCHAR(20),
    lop_id INT,
    khoa_id INT,
    nam_nhap_hoc INT,
    trang_thai VARCHAR(30) DEFAULT 'Đang học',
    FOREIGN KEY (lop_id) REFERENCES lop_hoc(id) ON DELETE SET NULL,
    FOREIGN KEY (khoa_id) REFERENCES khoa(id) ON DELETE SET NULL
);

-- ============================================
-- 4. Bảng môn học
-- ============================================
CREATE TABLE IF NOT EXISTS mon_hoc (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ma_mon VARCHAR(20) NOT NULL UNIQUE,
    ten_mon VARCHAR(150) NOT NULL,
    so_tin_chi INT NOT NULL DEFAULT 3,
    khoa_id INT,
    mo_ta TEXT,
    FOREIGN KEY (khoa_id) REFERENCES khoa(id) ON DELETE SET NULL
);

-- ============================================
-- 5. Bảng điểm
-- ============================================
CREATE TABLE IF NOT EXISTS diem (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sinh_vien_id INT NOT NULL,
    mon_hoc_id INT NOT NULL,
    hoc_ky VARCHAR(20) NOT NULL,
    diem_giua_ky DOUBLE DEFAULT 0,
    diem_cuoi_ky DOUBLE DEFAULT 0,
    diem_tong_ket DOUBLE DEFAULT 0,
    xep_loai VARCHAR(20),
    FOREIGN KEY (sinh_vien_id) REFERENCES sinh_vien(id) ON DELETE CASCADE,
    FOREIGN KEY (mon_hoc_id) REFERENCES mon_hoc(id) ON DELETE CASCADE,
    UNIQUE KEY uq_sv_mon_hk (sinh_vien_id, mon_hoc_id, hoc_ky)
);

-- ============================================
-- 6. Bảng tài khoản
-- ============================================
CREATE TABLE IF NOT EXISTS tai_khoan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(100) NOT NULL UNIQUE,
    mat_khau VARCHAR(255) NOT NULL,
    ho_ten VARCHAR(150),
    vai_tro VARCHAR(20) NOT NULL DEFAULT 'Giao vien',
    trang_thai VARCHAR(20) NOT NULL DEFAULT 'Hoạt động'
);

-- ============================================
-- DỮ LIỆU MẪU
-- ============================================

-- Khoa
INSERT INTO khoa (ma_khoa, ten_khoa, mo_ta) VALUES
('CNTT', 'Công nghệ thông tin', 'Khoa CNTT đào tạo kỹ sư phần mềm'),
('KTKT', 'Kỹ thuật kinh tế', 'Khoa Kinh tế và Quản trị kinh doanh'),
('DTVT', 'Điện tử viễn thông', 'Khoa Điện tử và Truyền thông'),
('NGONNGU', 'Ngoại ngữ', 'Khoa Ngoại ngữ');

-- Lớp học
INSERT INTO lop_hoc (ma_lop, ten_lop, khoa_id, nam_hoc, si_so) VALUES
('CNTT-K21A', 'CNTT Khóa 21 - Lớp A', 1, '2021-2025', 35),
('CNTT-K21B', 'CNTT Khóa 21 - Lớp B', 1, '2021-2025', 33),
('KTKT-K22A', 'KTKT Khóa 22 - Lớp A', 2, '2022-2026', 40),
('DTVT-K21A', 'ĐTVT Khóa 21 - Lớp A', 3, '2021-2025', 30);

-- Sinh viên
INSERT INTO sinh_vien (ma_sv, ho_ten, ngay_sinh, gioi_tinh, email, so_dien_thoai, lop_id, khoa_id, nam_nhap_hoc) VALUES
('SV001', 'Nguyễn Văn An', '2003-05-12', 'Nam', 'an@gmail.com', '0901234567', 1, 1, 2021),
('SV002', 'Trần Thị Bình', '2003-08-20', 'Nữ', 'binh@gmail.com', '0912345678', 1, 1, 2021),
('SV003', 'Lê Hoàng Nam', '2003-03-15', 'Nam', 'nam@gmail.com', '0923456789', 2, 1, 2021),
('SV004', 'Phạm Thị Lan', '2004-01-25', 'Nữ', 'lan@gmail.com', '0934567890', 3, 2, 2022),
('SV005', 'Võ Minh Khoa', '2003-11-08', 'Nam', 'khoa@gmail.com', '0945678901', 4, 3, 2021);

-- Môn học
INSERT INTO mon_hoc (ma_mon, ten_mon, so_tin_chi, khoa_id) VALUES
('LTJAVA', 'Lập trình Java', 4, 1),
('CSDL', 'Cơ sở dữ liệu', 3, 1),
('LTMANG', 'Lập trình mạng', 3, 1),
('KTPHAN', 'Kinh tế phân tích', 3, 2),
('DTVCO', 'Điện tử cơ bản', 3, 3);

-- Điểm
INSERT INTO diem (sinh_vien_id, mon_hoc_id, hoc_ky, diem_giua_ky, diem_cuoi_ky, diem_tong_ket, xep_loai) VALUES
(1, 1, 'HK1-2024', 7.5, 8.0, 7.85, 'Khá'),
(1, 2, 'HK1-2024', 8.5, 9.0, 8.80, 'Giỏi'),
(2, 1, 'HK1-2024', 6.0, 6.5, 6.30, 'Trung bình'),
(2, 2, 'HK1-2024', 7.0, 7.5, 7.30, 'Khá'),
(3, 1, 'HK1-2024', 9.0, 9.5, 9.30, 'Xuất sắc');

-- Tài khoản (mật khẩu: admin123 và gv123)
INSERT INTO tai_khoan (ten_dang_nhap, mat_khau, ho_ten, vai_tro) VALUES
('admin', 'admin123', 'Quản trị viên', 'Admin'),
('giaovien', 'gv123', 'Giáo viên Minh', 'Giao vien');
