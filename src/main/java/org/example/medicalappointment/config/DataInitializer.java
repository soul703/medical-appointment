package org.example.medicalappointment.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.appointment.enums.AppointmentStatus;
import org.example.medicalappointment.appointment.enums.TimeSlot;
import org.example.medicalappointment.appointment.repository.AppointmentRepository;
import org.example.medicalappointment.doctor.entity.Doctor;
import org.example.medicalappointment.doctor.entity.Specialty;
import org.example.medicalappointment.doctor.repository.DoctorRepository;
import org.example.medicalappointment.doctor.repository.SpecialtyRepository;
import org.example.medicalappointment.facility.entity.MedicalFacility;
import org.example.medicalappointment.facility.repository.MedicalFacilityRepository;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import org.example.medicalappointment.medical.repository.MedicalRecordRepository;
import org.example.medicalappointment.patient.entity.Patient;
import org.example.medicalappointment.patient.enums.Gender;
import org.example.medicalappointment.patient.repository.PatientRepository;
import org.example.medicalappointment.user.entity.User;
import org.example.medicalappointment.user.enums.UserRole;
import org.example.medicalappointment.user.enums.UserStatus;
import org.example.medicalappointment.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Seeds comprehensive sample data on application startup for development/demo.
 *
 * <p>Data includes: specialties, facilities, admin, doctors (with training/achievements),
 * patients, appointments (all statuses), and medical records for completed appointments.</p>
 *
 * <p>All accounts use password: {@code Admin@123}</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final SpecialtyRepository specialtyRepository;
    private final MedicalFacilityRepository facilityRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PasswordEncoder passwordEncoder;

    private String encodedPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Dữ liệu đã tồn tại, bỏ qua khởi tạo.");
            return;
        }

        log.info("=== Bắt đầu khởi tạo dữ liệu mẫu ===");
        encodedPassword = passwordEncoder.encode("Admin@123");

        List<Specialty> specialties = seedSpecialties();
        List<MedicalFacility> facilities = seedFacilities();
        seedAdmin();
        List<Doctor> doctors = seedDoctors(specialties, facilities);
        List<Patient> patients = seedPatients();
        seedAppointmentsAndRecords(doctors, patients);

        log.info("=== Khởi tạo dữ liệu mẫu hoàn tất ===");
        log.info("Tài khoản mẫu (password: Admin@123):");
        log.info("  Admin:   admin@medical.com");
        log.info("  Doctor:  doctor1@medical.com -> doctor10@medical.com");
        log.info("  Patient: patient1@medical.com -> patient20@medical.com");
    }

    // ========================== SPECIALTIES ==========================

    private List<Specialty> seedSpecialties() {
        String[][] data = {
            {"Tim mạch",      "Khám và điều trị các bệnh lý tim mạch, tăng huyết áp, rối loạn nhịp tim"},
            {"Nhi khoa",      "Chăm sóc sức khỏe trẻ em từ sơ sinh đến 16 tuổi"},
            {"Da liễu",       "Điều trị các bệnh lý về da, tóc, móng và thẩm mỹ da"},
            {"Thần kinh",     "Chẩn đoán và điều trị rối loạn thần kinh, đau đầu, động kinh"},
            {"Sản phụ khoa",  "Chăm sóc sức khỏe phụ nữ, thai sản và sinh sản"},
            {"Tai Mũi Họng",  "Khám và điều trị các bệnh lý tai, mũi, họng, thanh quản"},
            {"Mắt",           "Khám và điều trị các bệnh lý về mắt, đo khúc xạ"},
            {"Cơ xương khớp", "Điều trị viêm khớp, thoái hóa, loãng xương, đau lưng"}
        };

        List<Specialty> list = new ArrayList<>();
        for (String[] row : data) {
            list.add(specialtyRepository.save(
                Specialty.builder().name(row[0]).description(row[1]).build()));
        }
        log.info("Đã tạo {} chuyên khoa.", list.size());
        return list;
    }

    // ========================== FACILITIES ==========================

    private List<MedicalFacility> seedFacilities() {
        Object[][] data = {
            {"Bệnh viện Việt Đức",
             "40 Tràng Thi, Hoàn Kiếm, Hà Nội", "Hà Nội",
             "7:00 - 17:00 (Thứ 2 - Thứ 7)",
             "Mang theo CMND/CCCD và sổ khám bệnh",
             350000, "Bệnh viện hạng đặc biệt chuyên ngoại khoa hàng đầu Việt Nam", true},

            {"Bệnh viện Chợ Rẫy",
             "201B Nguyễn Chí Thanh, Quận 5, TPHCM", "TPHCM",
             "6:30 - 17:00 (Thứ 2 - Thứ 7)",
             "Đăng ký trực tuyến để giảm thời gian chờ",
             300000, "Bệnh viện đa khoa hạng đặc biệt, trung tâm y tế lớn nhất phía Nam", true},

            {"Bệnh viện Bạch Mai",
             "78 Giải Phóng, Đống Đa, Hà Nội", "Hà Nội",
             "7:00 - 16:30 (Thứ 2 - Thứ 6)",
             "Khám theo số thứ tự, đến sớm để lấy số",
             250000, "Bệnh viện đa khoa hạng đặc biệt tuyến trung ương", true},

            {"Bệnh viện Đại học Y Dược TPHCM",
             "215 Hồng Bàng, Quận 5, TPHCM", "TPHCM",
             "7:00 - 17:00 (Thứ 2 - Thứ 7)",
             "Có dịch vụ khám VIP và khám ngoài giờ",
             400000, "Bệnh viện thực hành hàng đầu gắn liền với đào tạo y khoa", true},

            {"Bệnh viện Trung ương Huế",
             "16 Lê Lợi, TP Huế", "Huế",
             "7:00 - 16:30 (Thứ 2 - Thứ 6)",
             "Liên hệ tổng đài 1900.xxxx để đặt lịch trước",
             200000, "Bệnh viện hạng đặc biệt khu vực miền Trung", true},

            {"Phòng khám Đa khoa Quốc tế Thu Cúc",
             "286 Thụy Khuê, Tây Hồ, Hà Nội", "Hà Nội",
             "7:30 - 20:00 (Hàng ngày)",
             "Nhận BHYT, có bãi đỗ xe rộng",
             500000, "Phòng khám đa khoa quốc tế tiêu chuẩn 5 sao", false}
        };

        List<MedicalFacility> list = new ArrayList<>();
        for (Object[] row : data) {
            list.add(facilityRepository.save(MedicalFacility.builder()
                .name((String) row[0]).address((String) row[1]).region((String) row[2])
                .workingHours((String) row[3]).importantNotes((String) row[4])
                .baseCost(BigDecimal.valueOf((int) row[5]))
                .description((String) row[6]).featured((boolean) row[7])
                .build()));
        }
        log.info("Đã tạo {} cơ sở y tế ({} featured).", list.size(),
            list.stream().filter(MedicalFacility::getFeatured).count());
        return list;
    }

    // ========================== ADMIN ==========================

    private void seedAdmin() {
        User admin = User.builder()
            .email("admin@medical.com")
            .password(encodedPassword)
            .role(UserRole.ADMIN)
            .status(UserStatus.ACTIVE)
            .build();
        userRepository.save(admin);
        log.info("Đã tạo Admin: admin@medical.com");
    }

    // ========================== DOCTORS ==========================

    private List<Doctor> seedDoctors(List<Specialty> specialties, List<MedicalFacility> facilities) {
        String[][] doctorData = {
            // fullName, phone, expYears, fee, biography, training, achievements, managedSpecialties
            {"TS.BS Nguyễn Văn An",     "0901000001", "15", "350000",
             "Chuyên gia tim mạch hàng đầu với 15 năm kinh nghiệm. Nguyên Phó Trưởng khoa Tim mạch BV Bạch Mai.",
             "2005-2011: ĐH Y Hà Nội\n2011-2014: Nội trú Tim mạch BV Bạch Mai\n2014-2017: Nghiên cứu sinh tại Pháp",
             "Giải nhất Hội nghị Tim mạch toàn quốc 2020\n5 bài báo ISI về tim mạch can thiệp",
             "Tim mạch can thiệp, Siêu âm tim"},

            {"PGS.TS Trần Thị Bình",    "0901000002", "20", "400000",
             "Phó Giáo sư chuyên ngành Nhi khoa. Chuyên gia dinh dưỡng trẻ em và phát triển tâm vận động.",
             "2000-2006: ĐH Y Dược TPHCM\n2006-2009: CK2 Nhi khoa BV Nhi Đồng 1\n2012-2015: Tiến sĩ tại Nhật Bản",
             "Giáo trình Nhi khoa được sử dụng tại 10 trường Y\nHuân chương Lao động Hạng Ba",
             "Nhi tổng quát, Dinh dưỡng trẻ em"},

            {"BS.CK2 Lê Hoàng Cường",   "0901000003", "12", "300000",
             "Bác sĩ da liễu chuyên sâu về điều trị mụn trứng cá, nám và các bệnh da mãn tính.",
             "2008-2014: ĐH Y Dược Huế\n2014-2017: CK1 Da liễu BV Da liễu TW\n2017-2020: CK2 tại Hàn Quốc",
             "Chứng chỉ Dermatology Board Hàn Quốc\n200+ ca điều trị laser thành công/năm",
             "Da liễu thẩm mỹ, Laser trị liệu"},

            {"TS.BS Phạm Minh Đức",     "0901000004", "18", "450000",
             "Tiến sĩ Thần kinh học. Chuyên gia đau đầu, động kinh và bệnh Parkinson.",
             "2003-2009: ĐH Y Hà Nội\n2009-2012: Nội trú Thần kinh BV Việt Đức\n2015-2018: PhD tại Đức",
             "Top 100 bác sĩ Thần kinh Châu Á 2023\nThành viên Hội Thần kinh học Quốc tế",
             "Thần kinh tổng quát, Động kinh"},

            {"BS.CK2 Ngô Thị Hoa",      "0901000005", "14", "380000",
             "Chuyên gia sản phụ khoa, kinh nghiệm phong phú trong thai kỳ nguy cơ cao và vô sinh.",
             "2006-2012: ĐH Y Dược Cần Thơ\n2012-2015: CK1 Sản phụ khoa BV Từ Dũ\n2018-2021: CK2 tại Singapore",
             "1000+ ca đỡ đẻ an toàn\nBằng khen Bộ Y tế về thành tích nổi bật 2022",
             "Thai kỳ nguy cơ cao, IVF"},

            {"ThS.BS Vũ Đình Giang",    "0901000006", "10", "280000",
             "Thạc sĩ Tai Mũi Họng, chuyên điều trị viêm xoang, viêm amidan và các rối loạn giọng nói.",
             "2010-2016: ĐH Y Hà Nội\n2016-2019: ThS Tai Mũi Họng BV Tai Mũi Họng TW",
             "Chứng chỉ phẫu thuật nội soi xoang quốc tế\n100+ ca phẫu thuật amidan/năm",
             "Nội soi TMH, Phẫu thuật amidan"},

            {"BS.CK1 Hoàng Thu Hà",     "0901000007", "8",  "320000",
             "Bác sĩ Nhãn khoa chuyên khúc xạ, bệnh lý võng mạc và phẫu thuật Lasik.",
             "2012-2018: ĐH Y Dược TPHCM\n2018-2021: CK1 Nhãn khoa BV Mắt TPHCM",
             "Chứng chỉ Lasik quốc tế từ Singapore National Eye Centre",
             "Khúc xạ, Lasik, Võng mạc"},

            {"PGS.TS Đỗ Văn Khoa",      "0901000008", "22", "500000",
             "Phó Giáo sư Cơ xương khớp. Chuyên gia hàng đầu về thoái hóa khớp và loãng xương.",
             "1998-2004: ĐH Y Hà Nội\n2004-2008: Nội trú BV Bạch Mai\n2010-2013: PhD tại Mỹ",
             "Chủ tịch Hội Cơ xương khớp Việt Nam 2020-2024\n10 bài báo quốc tế về loãng xương",
             "Thoái hóa khớp, Loãng xương"},

            {"BS.CK2 Lý Thị Mai",       "0901000009", "16", "360000",
             "Bác sĩ Tim mạch chuyên sâu siêu âm tim và điện tâm đồ gắng sức.",
             "2004-2010: ĐH Y Dược TPHCM\n2010-2013: CK1 BV Chợ Rẫy\n2016-2019: CK2 tại Úc",
             "Fellow of the Australian Heart Foundation\n300+ ca siêu âm tim/năm",
             "Siêu âm tim, Điện tâm đồ"},

            {"ThS.BS Bùi Quang Nam",     "0901000010", "9",  "250000",
             "Thạc sĩ Nhi khoa, chuyên về bệnh lý hô hấp trẻ em và dị ứng miễn dịch.",
             "2011-2017: ĐH Y Hà Nội\n2017-2020: ThS Nhi khoa BV Nhi TW",
             "Nghiên cứu hen suyễn trẻ em được công bố tại Lancet Regional Health",
             "Hô hấp nhi, Dị ứng miễn dịch"}
        };

        // Specialty assignment: doctor index → specialty index
        int[] specialtyMapping = {0, 1, 2, 3, 4, 5, 6, 7, 0, 1};
        BigDecimal[] ratings = {
            new BigDecimal("4.80"), new BigDecimal("4.90"), new BigDecimal("4.60"),
            new BigDecimal("4.75"), new BigDecimal("4.85"), new BigDecimal("4.50"),
            new BigDecimal("4.65"), new BigDecimal("4.95"), new BigDecimal("4.70"),
            new BigDecimal("4.55")
        };
        int[] reviews = {156, 203, 98, 175, 142, 67, 89, 221, 134, 45};

        List<Doctor> doctors = new ArrayList<>();
        for (int i = 0; i < doctorData.length; i++) {
            String[] d = doctorData[i];
            User user = userRepository.save(User.builder()
                .email("doctor" + (i + 1) + "@medical.com")
                .password(encodedPassword)
                .role(UserRole.DOCTOR)
                .status(UserStatus.ACTIVE)
                .build());

            Doctor doctor = doctorRepository.save(Doctor.builder()
                .user(user)
                .fullName(d[0])
                .specialty(specialties.get(specialtyMapping[i]))
                .facility(facilities.get(i % facilities.size()))
                .phone(d[1])
                .experienceYears(Integer.parseInt(d[2]))
                .consultationFee(new BigDecimal(d[3]))
                .biography(d[4])
                .trainingProcess(d[5])
                .achievements(d[6])
                .managedSpecialties(d[7])
                .rating(ratings[i])
                .totalReviews(reviews[i])
                .build());
            doctors.add(doctor);
        }
        log.info("Đã tạo {} bác sĩ.", doctors.size());
        return doctors;
    }

    // ========================== PATIENTS ==========================

    private List<Patient> seedPatients() {
        String[][] patientData = {
            // fullName, phone, birthYear offset, gender(M/F), address
            {"Nguyễn Thị Lan",    "0911000001", "28", "F", "12 Nguyễn Huệ, Quận 1, TPHCM"},
            {"Trần Văn Minh",     "0911000002", "35", "M", "45 Lê Lợi, Quận 3, TPHCM"},
            {"Lê Thị Hương",      "0911000003", "42", "F", "78 Trần Hưng Đạo, Hoàn Kiếm, Hà Nội"},
            {"Phạm Đức Anh",      "0911000004", "25", "M", "23 Bà Triệu, Hai Bà Trưng, Hà Nội"},
            {"Hoàng Thị Mai",     "0911000005", "55", "F", "156 Nguyễn Trãi, Quận 5, TPHCM"},
            {"Vũ Minh Tuấn",      "0911000006", "31", "M", "89 Hai Bà Trưng, Quận 1, TPHCM"},
            {"Đặng Thị Ngọc",     "0911000007", "38", "F", "34 Lý Thường Kiệt, Đống Đa, Hà Nội"},
            {"Bùi Quốc Việt",     "0911000008", "47", "M", "67 Phan Đình Phùng, Ba Đình, Hà Nội"},
            {"Ngô Thị Bích",      "0911000009", "29", "F", "120 Nguyễn Văn Linh, Quận 7, TPHCM"},
            {"Lý Hoàng Long",     "0911000010", "33", "M", "5 Lê Duẩn, TP Huế"},
            {"Trương Thị Thanh",  "0911000011", "41", "F", "90 Trưng Trắc, TP Huế"},
            {"Cao Minh Khải",     "0911000012", "22", "M", "15 Hùng Vương, Quận 5, TPHCM"},
            {"Đinh Thị Phượng",   "0911000013", "36", "F", "200 Cách Mạng Tháng 8, Quận 3, TPHCM"},
            {"Phan Anh Dũng",     "0911000014", "50", "M", "88 Giải Phóng, Đống Đa, Hà Nội"},
            {"Hồ Thị Kim",        "0911000015", "27", "F", "33 Pasteur, Quận 1, TPHCM"},
            {"Tạ Quang Huy",      "0911000016", "44", "M", "71 Đội Cấn, Ba Đình, Hà Nội"},
            {"Mai Thị Duyên",     "0911000017", "32", "F", "48 Nguyễn Huệ, TP Đà Nẵng"},
            {"Lương Đình Tùng",   "0911000018", "39", "M", "102 Hải Phòng, TP Đà Nẵng"},
            {"Châu Thị Yến",      "0911000019", "26", "F", "7 Lê Lợi, TP Huế"},
            {"Đoàn Bá Phúc",      "0911000020", "58", "M", "300 Xô Viết Nghệ Tĩnh, Bình Thạnh, TPHCM"}
        };

        List<Patient> patients = new ArrayList<>();
        for (int i = 0; i < patientData.length; i++) {
            String[] p = patientData[i];
            User user = userRepository.save(User.builder()
                .email("patient" + (i + 1) + "@medical.com")
                .password(encodedPassword)
                .role(UserRole.PATIENT)
                .status(UserStatus.ACTIVE)
                .build());

            patients.add(patientRepository.save(Patient.builder()
                .user(user)
                .fullName(p[0])
                .phone(p[1])
                .dateOfBirth(LocalDate.now().minusYears(Integer.parseInt(p[2])))
                .gender("M".equals(p[3]) ? Gender.MALE : Gender.FEMALE)
                .address(p[4])
                .build()));
        }
        log.info("Đã tạo {} bệnh nhân.", patients.size());
        return patients;
    }

    // ========================== APPOINTMENTS & MEDICAL RECORDS ==========================

    private void seedAppointmentsAndRecords(List<Doctor> doctors, List<Patient> patients) {
        TimeSlot[] slots = TimeSlot.values();
        LocalDate today = LocalDate.now();
        int aptCount = 0;
        int recordCount = 0;

        // --- Group 1: COMPLETED appointments (past) with medical records ---
        // Creates 20 completed appointments spread across doctors/patients
        String[][] diagnoses = {
            {"Tăng huyết áp giai đoạn 1",
             "1. Amlodipine 5mg x 1 lần/ngày\n2. Chế độ ăn giảm muối\n3. Tập thể dục 30 phút/ngày",
             "Huyết áp 150/95. Cần theo dõi hàng tháng."},
            {"Viêm họng cấp do virus",
             "1. Paracetamol 500mg khi sốt\n2. Súc họng nước muối 3 lần/ngày\n3. Uống nhiều nước ấm",
             "Bệnh nhẹ, tự khỏi sau 5-7 ngày."},
            {"Viêm da cơ địa mức độ trung bình",
             "1. Kem Hydrocortisone 1% x 2 lần/ngày (7 ngày)\n2. Kem dưỡng ẩm Cetaphil\n3. Tránh xà phòng có hương liệu",
             "Tái khám sau 2 tuần. Nếu không đỡ cần đổi thuốc."},
            {"Đau nửa đầu Migraine",
             "1. Sumatriptan 50mg khi đau\n2. Paracetamol 1g x 2 lần/ngày\n3. Tránh stress, ngủ đủ giấc",
             "Tần suất đau 3 lần/tuần. Cần theo dõi nhật ký đau đầu."},
            {"Thai kỳ 12 tuần - khám định kỳ",
             "1. Acid Folic 5mg x 1 viên/ngày\n2. Sắt Fumarate 200mg x 1 viên/ngày\n3. Canxi 500mg x 2 lần/ngày",
             "Siêu âm bình thường. Đo độ mờ da gáy 1.2mm (bình thường)."},
            {"Viêm xoang mạn tính",
             "1. Xịt mũi Fluticasone x 2 lần/ngày\n2. Rửa mũi nước muối sinh lý\n3. Amoxicillin-Clavulanate 625mg x 3 lần/ngày (10 ngày)",
             "CT scan xoang cho thấy viêm xoang hàm 2 bên. Tái khám sau 2 tuần."},
            {"Cận thị -3.00D hai mắt",
             "1. Kính cận mới -3.00D\n2. Nhỏ mắt nhân tạo khi khô mắt\n3. Khám lại sau 6 tháng",
             "Đáy mắt bình thường. Tư vấn về Lasik khi đủ 21 tuổi."},
            {"Thoái hóa khớp gối",
             "1. Glucosamine 1500mg/ngày\n2. Meloxicam 7.5mg x 1 lần/ngày (khi đau)\n3. Tập vật lý trị liệu",
             "X-quang: hẹp khe khớp gối phải độ 2. Chưa cần phẫu thuật."},
            {"Rối loạn nhịp tim - ngoại tâm thu",
             "1. Bisoprolol 2.5mg x 1 lần/sáng\n2. Giảm caffeine\n3. Holter ECG 24h sau 1 tháng",
             "ECG: ngoại tâm thu thất đơn dạng. Siêu âm tim EF 65% bình thường."},
            {"Viêm phế quản cấp",
             "1. Amoxicillin 500mg x 3 lần/ngày x 7 ngày\n2. Bromhexin 8mg x 3 lần/ngày\n3. Paracetamol khi sốt",
             "Ho có đờm vàng 5 ngày. Phổi ran ngáy 2 bên. Tái khám nếu không đỡ."}
        };

        for (int i = 0; i < 20; i++) {
            Doctor doctor = doctors.get(i % doctors.size());
            Patient patient = patients.get(i % patients.size());
            LocalDate aptDate = today.minusDays(30 - i); // Past dates
            TimeSlot slot = slots[i % slots.length];
            String[] diag = diagnoses[i % diagnoses.length];

            Appointment apt = appointmentRepository.save(Appointment.builder()
                .appointmentCode(generateCode())
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(aptDate)
                .timeSlot(slot)
                .symptoms("Triệu chứng ban đầu: " + diag[0].toLowerCase())
                .consultationFee(doctor.getConsultationFee())
                .status(AppointmentStatus.COMPLETED)
                .build());

            medicalRecordRepository.save(MedicalRecord.builder()
                .appointment(apt)
                .diagnosis(diag[0])
                .prescription(diag[1])
                .doctorNote(diag[2])
                .followUpDate(aptDate.plusWeeks(2))
                .build());

            aptCount++;
            recordCount++;
        }

        // --- Group 2: CONFIRMED appointments (upcoming) ---
        for (int i = 0; i < 8; i++) {
            Doctor doctor = doctors.get(i % doctors.size());
            Patient patient = patients.get((i + 5) % patients.size());
            LocalDate aptDate = today.plusDays(3 + i);
            TimeSlot slot = slots[(i + 2) % slots.length];

            appointmentRepository.save(Appointment.builder()
                .appointmentCode(generateCode())
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(aptDate)
                .timeSlot(slot)
                .symptoms("Cần tư vấn và kiểm tra sức khỏe định kỳ")
                .consultationFee(doctor.getConsultationFee())
                .status(AppointmentStatus.CONFIRMED)
                .build());
            aptCount++;
        }

        // --- Group 3: PENDING appointments (upcoming, chờ xác nhận) ---
        for (int i = 0; i < 10; i++) {
            Doctor doctor = doctors.get((i + 3) % doctors.size());
            Patient patient = patients.get((i + 10) % patients.size());
            LocalDate aptDate = today.plusDays(5 + i);
            TimeSlot slot = slots[(i + 4) % slots.length];

            String[] symptoms = {
                "Đau đầu kéo dài 3 ngày, chóng mặt khi đứng lên",
                "Ho khan 1 tuần, sốt nhẹ buổi chiều 37.5 độ",
                "Nổi mẩn đỏ vùng tay, ngứa nhiều về đêm",
                "Đau bụng dưới bên phải, buồn nôn",
                "Mất ngủ kéo dài, hay lo lắng, mệt mỏi",
                "Đau khớp gối khi leo cầu thang, sưng nhẹ",
                "Mờ mắt khi đọc sách, hay nhức mắt cuối ngày",
                "Đau tai phải, ù tai 2 ngày, giảm thính lực",
                "Tức ngực khi gắng sức, khó thở khi nằm",
                "Sốt cao 39 độ, đau họng, nuốt đau"
            };

            appointmentRepository.save(Appointment.builder()
                .appointmentCode(generateCode())
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(aptDate)
                .timeSlot(slot)
                .symptoms(symptoms[i])
                .note(i % 3 == 0 ? "Dị ứng Penicillin" : null)
                .consultationFee(doctor.getConsultationFee())
                .status(AppointmentStatus.PENDING)
                .build());
            aptCount++;
        }

        // --- Group 4: CANCELLED appointments ---
        for (int i = 0; i < 5; i++) {
            Doctor doctor = doctors.get((i + 2) % doctors.size());
            Patient patient = patients.get((i + 15) % patients.size());
            LocalDate aptDate = today.minusDays(5 + i);

            String[] reasons = {
                "Bệnh nhân bận việc đột xuất không thể đến khám",
                "Bác sĩ có lịch hội thảo, chuyển sang tuần sau",
                "Bệnh nhân đã khỏi bệnh, không cần tái khám",
                "Trùng lịch với bệnh viện khác",
                "Lý do cá nhân"
            };
            Appointment.CancelledBy[] cancelledByArr = {
                Appointment.CancelledBy.PATIENT,
                Appointment.CancelledBy.DOCTOR,
                Appointment.CancelledBy.PATIENT,
                Appointment.CancelledBy.PATIENT,
                Appointment.CancelledBy.SYSTEM
            };

            appointmentRepository.save(Appointment.builder()
                .appointmentCode(generateCode())
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(aptDate)
                .timeSlot(slots[(i + 1) % slots.length])
                .symptoms("Khám tổng quát")
                .consultationFee(doctor.getConsultationFee())
                .status(AppointmentStatus.CANCELLED)
                .cancelledBy(cancelledByArr[i])
                .cancelReason(reasons[i])
                .build());
            aptCount++;
        }

        log.info("Đã tạo {} lịch khám (20 COMPLETED + 8 CONFIRMED + 10 PENDING + 5 CANCELLED).", aptCount);
        log.info("Đã tạo {} hồ sơ bệnh án cho lịch COMPLETED.", recordCount);
    }

    // ========================== HELPER ==========================

    private String generateCode() {
        int year = Year.now().getValue();
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return String.format("APT-%d-%s", year, uuid);
    }
}
