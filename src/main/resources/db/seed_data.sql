-- =============================================================
-- SEED DATA FOR MEDICAL APPOINTMENT SYSTEM
-- Database: PostgreSQL
-- Password for all accounts: Admin@123
-- BCrypt Hash: $2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa
-- =============================================================

-- 1. Xóa dữ liệu cũ (theo thứ tự ngược lại của khóa ngoại)
TRUNCATE TABLE password_resets, medical_records, appointments, doctors, patients, specialties, users RESTART IDENTITY CASCADE;

-- 2. SPECIALTIES (5 chuyên khoa)
INSERT INTO specialties (name, description) VALUES
('Tim mạch', 'Chuyên khám và điều trị các bệnh lý về tim và mạch máu'),
('Nhi khoa', 'Chăm sóc sức khỏe toàn diện cho trẻ em từ sơ sinh đến 15 tuổi'),
('Da liễu', 'Điều trị các bệnh về da, tóc, móng và các bệnh lây qua đường tình dục'),
('Thần kinh', 'Chẩn đoán và điều trị các rối loạn của hệ thần kinh'),
('Sản phụ khoa', 'Chăm sóc sức khỏe phụ nữ, thai sản và kế hoạch hóa gia đình');

-- 3. USERS & ADMIN (1 Admin)
INSERT INTO users (email, password, role, status, created_at) VALUES
('admin@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'ADMIN', 'ACTIVE', NOW());

-- 4. DOCTORS (10 tài khoản users + 10 profile doctors)
-- Users cho Doctors (IDs: 2 - 11)
INSERT INTO users (email, password, role, status, created_at) VALUES
('doctor1@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor2@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor3@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor4@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor5@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor6@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor7@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor8@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor9@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW()),
('doctor10@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'DOCTOR', 'ACTIVE', NOW());

-- Profiles cho Doctors
INSERT INTO doctors (id, full_name, specialty_id, phone, experience_years, biography, consultation_fee, rating, total_reviews) VALUES
(2, 'BS. Nguyễn Văn Nam', 1, '0901234001', 15, 'Chuyên gia Tim mạch cấp cao, nguyên trưởng khoa BV Bạch Mai', 500000, 4.8, 120),
(3, 'BS. Lê Thị Hồng', 1, '0901234002', 12, 'Bác sĩ nội trú Tim mạch, tu nghiệp tại Pháp', 450000, 4.9, 85),
(4, 'BS. Phạm Minh Tuấn', 2, '0901234003', 10, 'Bác sĩ Nhi khoa, chuyên gia dinh dưỡng trẻ em', 300000, 4.7, 150),
(5, 'BS. Hoàng Thu Trang', 2, '0901234004', 8, 'Tận tâm với bệnh nhi, có nhiều năm kinh nghiệm tại BV Nhi Trung ương', 250000, 4.6, 95),
(6, 'BS. Ngô Gia Bảo', 3, '0901234005', 20, 'Chuyên gia Da liễu thẩm mỹ, điều trị mụn và sẹo chuyên sâu', 600000, 5.0, 210),
(7, 'BS. Đặng Kim Chi', 3, '0901234006', 7, 'Điều trị các bệnh lý về da liễu và bệnh lây qua đường tình dục', 350000, 4.5, 60),
(8, 'BS. Vũ Đức Anh', 4, '0901234007', 18, 'Chuyên khoa Thần kinh, điều trị đau nửa đầu và mất ngủ', 550000, 4.9, 140),
(9, 'BS. Bùi Tuyết Mai', 4, '0901234008', 9, 'Bác sĩ chuyên khoa Thần kinh học lâm sàng', 400000, 4.7, 75),
(10, 'BS. Trần Tiến Dũng', 5, '0901234009', 14, 'Chuyên khoa Sản phụ khoa, hỗ trợ sinh sản và thai sản trọn gói', 500000, 4.8, 180),
(11, 'BS. Phan Thúy Vy', 5, '0901234010', 11, 'Chăm sóc sức khỏe phụ nữ và tầm soát ung thư cổ tử cung', 400000, 4.6, 110);

-- 5. PATIENTS (20 tài khoản users + 20 profile patients)
-- Users cho Patients (IDs: 12 - 31)
INSERT INTO users (email, password, role, status, created_at) VALUES
('patient1@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient2@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient3@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient4@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient5@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient6@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient7@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient8@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient9@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient10@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient11@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient12@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient13@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient14@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient15@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient16@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient17@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient18@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient19@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW()),
('patient20@medical.com', '$2a$12$p/mj/1Lz9nLpCRbnGeQs9uS.dYkDXDzVbpkqKmBpsW7oqSVfyNBBa', 'PATIENT', 'ACTIVE', NOW());

-- Profiles cho Patients
INSERT INTO patients (id, full_name, phone, date_of_birth, gender, address) VALUES
(12, 'Nguyễn Văn An', '0912000001', '1990-05-15', 'MALE', '123 Lê Lợi, Quận 1, TPHCM'),
(13, 'Trần Thị Bình', '0912000002', '1985-08-20', 'FEMALE', '456 Nguyễn Huệ, Quận 1, TPHCM'),
(14, 'Lê Văn Cường', '0912000003', '1992-12-10', 'MALE', '789 Cách Mạng Tháng 8, Quận 3, TPHCM'),
(15, 'Phạm Thị Dung', '0912000004', '1998-03-25', 'FEMALE', '101 Hai Bà Trưng, Quận 1, TPHCM'),
(16, 'Hoàng Văn Em', '0912000005', '1975-01-30', 'MALE', '202 Lý Tự Trọng, Quận 1, TPHCM'),
(17, 'Vũ Thị Phương', '0912000006', '1988-11-05', 'FEMALE', '303 Nam Kỳ Khởi Nghĩa, Quận 3, TPHCM'),
(18, 'Đỗ Văn Giang', '0912000007', '1995-07-12', 'MALE', '404 Võ Văn Tần, Quận 3, TPHCM'),
(19, 'Bùi Thị Hạnh', '0912000008', '2000-09-18', 'FEMALE', '505 Nguyễn Đình Chiểu, Quận 3, TPHCM'),
(20, 'Lý Văn Hùng', '0912000009', '1982-04-02', 'MALE', '606 Điện Biên Phủ, Quận Bình Thạnh, TPHCM'),
(21, 'Ngô Thị Kim', '0912000010', '1993-06-22', 'FEMALE', '707 Phan Xích Long, Quận Phú Nhuận, TPHCM'),
(22, 'Phan Văn Long', '0912000011', '1980-10-14', 'MALE', '808 Lê Văn Sỹ, Quận Tân Bình, TPHCM'),
(23, 'Trịnh Thị Mai', '0912000012', '1997-02-28', 'FEMALE', '909 Nguyễn Kiệm, Quận Gò Vấp, TPHCM'),
(24, 'Đặng Văn Ninh', '0912000013', '1987-12-01', 'MALE', '111 Quang Trung, Quận Gò Vấp, TPHCM'),
(25, 'Mai Thị Oanh', '0912000014', '1994-08-08', 'FEMALE', '222 Cộng Hòa, Quận Tân Bình, TPHCM'),
(26, 'Hồ Văn Phát', '0912000015', '1991-04-19', 'MALE', '333 Trường Chinh, Quận Tân Bình, TPHCM'),
(27, 'Trương Thị Quỳnh', '0912000016', '1989-05-30', 'FEMALE', '444 Tân Kỳ Tân Quý, Quận Tân Phú, TPHCM'),
(28, 'Cao Văn Sơn', '0912000017', '1996-11-20', 'MALE', '555 Lũy Bán Bích, Quận Tân Phú, TPHCM'),
(29, 'Võ Thị Tâm', '0912000018', '1984-09-03', 'FEMALE', '666 Âu Cơ, Quận Tân Bình, TPHCM'),
(30, 'Lương Văn Uy', '0912000019', '1999-01-15', 'MALE', '777 Nguyễn Oanh, Quận Gò Vấp, TPHCM'),
(31, 'Tạ Thị Vân', '0912000020', '1978-07-22', 'FEMALE', '888 Phan Văn Trị, Quận Gò Vấp, TPHCM');

-- Cập nhật sequence cho các bảng auto-increment (Dành cho PostgreSQL)
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('specialties_id_seq', (SELECT MAX(id) FROM specialties));
