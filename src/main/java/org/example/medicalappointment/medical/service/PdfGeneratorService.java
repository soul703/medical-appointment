package org.example.medicalappointment.medical.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.example.medicalappointment.appointment.entity.Appointment;
import org.example.medicalappointment.exception.BusinessException;
import org.example.medicalappointment.medical.entity.MedicalRecord;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

/**
 * Generates and persists PDF medical record documents.
 *
 * <p>Uses Liberation Sans (SIL OFL) for full Vietnamese/Unicode support.
 * PDFs are both returned as byte arrays and saved to a configurable directory.</p>
 */
@Service
@Slf4j
public class PdfGeneratorService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color PRIMARY = new Color(0, 102, 153);
    private static final Color DARK_GRAY = new Color(64, 64, 64);
    private static final Color LIGHT_BG = new Color(245, 245, 245);
    private static final Color BORDER_COLOR = new Color(200, 200, 200);

    @Value("${app.pdf.storage-dir:./generated-pdfs}")
    private String storageDir;

    private BaseFont bfRegular;
    private BaseFont bfBold;

    @PostConstruct
    void initFonts() {
        try {
            bfRegular = loadFont("fonts/LiberationSans-Regular.ttf");
            bfBold = loadFont("fonts/LiberationSans-Bold.ttf");
            log.info("PDF fonts loaded successfully (Liberation Sans, Vietnamese support).");
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load PDF fonts from classpath", e);
        }
    }

    private BaseFont loadFont(String classpathLocation) throws IOException, DocumentException {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        byte[] fontBytes = resource.getInputStream().readAllBytes();
        return BaseFont.createFont(
            classpathLocation, BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
            true, fontBytes, null);
    }

    /**
     * Generates a PDF, saves it to disk, and returns the byte content.
     *
     * @return the PDF bytes
     */
    public byte[] generateAndSave(MedicalRecord record) {
        byte[] pdfBytes = generate(record);
        saveToDisk(record.getAppointment().getAppointmentCode(), pdfBytes);
        return pdfBytes;
    }

    /**
     * Returns the stored PDF from disk, or regenerates if missing.
     */
    public byte[] getOrGenerate(MedicalRecord record) {
        Path filePath = resolveFilePath(record.getAppointment().getAppointmentCode());
        if (Files.exists(filePath)) {
            try {
                return Files.readAllBytes(filePath);
            } catch (IOException e) {
                log.warn("Failed to read stored PDF {}, regenerating.", filePath, e);
            }
        }
        return generateAndSave(record);
    }

    /**
     * Resolves the expected file path for a given appointment code.
     */
    public Path resolveFilePath(String appointmentCode) {
        return Paths.get(storageDir).resolve(appointmentCode + ".pdf");
    }

    // ================================ PDF Generation ================================

    private byte[] generate(MedicalRecord record) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 50, 50, 40, 40);

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();

            Appointment apt = record.getAppointment();

            addHeader(doc);
            addPatientDoctorInfo(doc, apt);
            addDiagnosisSection(doc, record);
            addPrescriptionSection(doc, record);
            addNotesSection(doc, record);
            addFooter(doc, record);

            doc.close();
        } catch (DocumentException e) {
            throw new BusinessException("PDF_GENERATION_FAILED",
                "Tạo file PDF thất bại");
        }

        return out.toByteArray();
    }

    private void addHeader(Document doc) throws DocumentException {
        // Hospital/system name
        Paragraph systemName = new Paragraph(
            "HỆ THỐNG ĐẶT LỊCH KHÁM BỆNH", font(bfBold, 10, DARK_GRAY));
        systemName.setAlignment(Element.ALIGN_CENTER);
        doc.add(systemName);

        // Title
        Paragraph title = new Paragraph("KẾT QUẢ KHÁM BỆNH", font(bfBold, 20, PRIMARY));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(8);
        title.setSpacingAfter(5);
        doc.add(title);

        // Separator line
        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorderWidthBottom(2f);
        lineCell.setBorderColorBottom(PRIMARY);
        lineCell.setBorderWidthTop(0);
        lineCell.setBorderWidthLeft(0);
        lineCell.setBorderWidthRight(0);
        lineCell.setFixedHeight(3);
        line.addCell(lineCell);
        line.setSpacingAfter(15);
        doc.add(line);
    }

    private void addPatientDoctorInfo(Document doc, Appointment apt) throws DocumentException {
        // Two-column layout: patient info (left) + doctor info (right)
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setWidths(new float[]{1, 1});
        infoTable.setSpacingAfter(15);

        // Left column - patient
        PdfPCell leftCell = new PdfPCell();
        leftCell.setBorder(0);
        leftCell.setPaddingRight(10);
        leftCell.addElement(new Paragraph("THÔNG TIN BỆNH NHÂN", font(bfBold, 11, PRIMARY)));
        leftCell.addElement(labelValue("Họ tên:", apt.getPatient().getFullName()));
        leftCell.addElement(labelValue("SĐT:", orEmpty(apt.getPatient().getPhone())));
        leftCell.addElement(labelValue("Địa chỉ:", orEmpty(apt.getPatient().getAddress())));
        infoTable.addCell(leftCell);

        // Right column - doctor + appointment
        PdfPCell rightCell = new PdfPCell();
        rightCell.setBorder(0);
        rightCell.setPaddingLeft(10);
        rightCell.addElement(new Paragraph("THÔNG TIN KHÁM BỆNH", font(bfBold, 11, PRIMARY)));
        rightCell.addElement(labelValue("Mã lịch:", apt.getAppointmentCode()));
        rightCell.addElement(labelValue("Ngày khám:", apt.getAppointmentDate().format(DATE_FMT)));
        rightCell.addElement(labelValue("Khung giờ:", apt.getTimeSlot().getDisplay()));
        rightCell.addElement(labelValue("Bác sĩ:", apt.getDoctor().getFullName()));
        rightCell.addElement(labelValue("Chuyên khoa:", apt.getDoctor().getSpecialty().getName()));
        infoTable.addCell(rightCell);

        doc.add(infoTable);
    }

    private void addDiagnosisSection(Document doc, MedicalRecord record)
            throws DocumentException {
        addSectionBox(doc, "CHẨN ĐOÁN", record.getDiagnosis());
    }

    private void addPrescriptionSection(Document doc, MedicalRecord record)
            throws DocumentException {
        if (record.getPrescription() != null && !record.getPrescription().isBlank()) {
            addSectionBox(doc, "ĐƠN THUỐC", record.getPrescription());
        }
    }

    private void addNotesSection(Document doc, MedicalRecord record)
            throws DocumentException {
        if (record.getDoctorNote() != null && !record.getDoctorNote().isBlank()) {
            addSectionBox(doc, "GHI CHÚ BÁC SĨ", record.getDoctorNote());
        }
        if (record.getFollowUpDate() != null) {
            Paragraph followUp = new Paragraph();
            followUp.setSpacingBefore(8);
            followUp.add(new Chunk("Ngày tái khám: ", font(bfBold, 11, Color.BLACK)));
            followUp.add(new Chunk(record.getFollowUpDate().format(DATE_FMT),
                font(bfRegular, 11, PRIMARY)));
            doc.add(followUp);
        }
    }

    private void addFooter(Document doc, MedicalRecord record) throws DocumentException {
        Paragraph footer = new Paragraph();
        footer.setSpacingBefore(30);
        footer.setAlignment(Element.ALIGN_RIGHT);
        footer.add(new Chunk(
            "Ngày tạo hồ sơ: " + record.getCreatedAt().format(DATETIME_FMT),
            font(bfRegular, 9, Color.GRAY)));
        doc.add(footer);

        Paragraph disclaimer = new Paragraph(
            "Tài liệu này được tạo tự động từ hệ thống. Vui lòng liên hệ cơ sở y tế nếu cần xác nhận.",
            font(bfRegular, 8, Color.GRAY));
        disclaimer.setAlignment(Element.ALIGN_CENTER);
        disclaimer.setSpacingBefore(15);
        doc.add(disclaimer);
    }

    // ================================ PDF Helpers ================================

    /**
     * Creates a bordered section box with header and content.
     */
    private void addSectionBox(Document doc, String header, String content)
            throws DocumentException {
        PdfPTable box = new PdfPTable(1);
        box.setWidthPercentage(100);
        box.setSpacingBefore(10);
        box.setSpacingAfter(5);

        // Header cell (colored background)
        PdfPCell headerCell = new PdfPCell(new Phrase(header, font(bfBold, 11, Color.WHITE)));
        headerCell.setBackgroundColor(PRIMARY);
        headerCell.setPadding(8);
        headerCell.setBorderColor(PRIMARY);
        box.addCell(headerCell);

        // Content cell
        PdfPCell contentCell = new PdfPCell(new Phrase(content, font(bfRegular, 11, DARK_GRAY)));
        contentCell.setPadding(10);
        contentCell.setBackgroundColor(LIGHT_BG);
        contentCell.setBorderColor(BORDER_COLOR);
        contentCell.setBorderWidthTop(0);
        box.addCell(contentCell);

        doc.add(box);
    }

    private Paragraph labelValue(String label, String value) {
        Paragraph p = new Paragraph();
        p.setSpacingBefore(3);
        p.add(new Chunk(label + " ", font(bfBold, 10, DARK_GRAY)));
        p.add(new Chunk(value, font(bfRegular, 10, Color.BLACK)));
        return p;
    }

    private Font font(BaseFont bf, float size, Color color) {
        return new Font(bf, size, Font.NORMAL, color);
    }

    private String orEmpty(String s) {
        return s != null ? s : "—";
    }

    // ================================ File Storage ================================

    private void saveToDisk(String appointmentCode, byte[] pdfBytes) {
        try {
            Path dir = Paths.get(storageDir);
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
            Path filePath = dir.resolve(appointmentCode + ".pdf");
            Files.write(filePath, pdfBytes);
            log.info("PDF saved: {}", filePath.toAbsolutePath());
        } catch (IOException e) {
            // Non-fatal: PDF was already generated and will be sent via email.
            // Log warning but don't block the email flow.
            log.warn("Failed to save PDF to disk for {}: {}", appointmentCode, e.getMessage());
        }
    }
}
