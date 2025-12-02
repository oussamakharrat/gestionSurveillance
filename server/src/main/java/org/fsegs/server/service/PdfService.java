package org.fsegs.server.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.fsegs.server.entity.Enseignant;
import org.fsegs.server.entity.SeanceExamen;
import org.fsegs.server.entity.Voeu;
import org.fsegs.server.repository.EnseignantRepository;
import org.fsegs.server.repository.SeanceExamenRepository;
import org.fsegs.server.repository.VoeuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    @Autowired
    private SeanceExamenRepository seanceExamenRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private VoeuRepository voeuRepository;

    @Autowired
    private ChargeSurveillanceService chargeSurveillanceService;
    
    // Helper method to convert integer time to string format (e.g., 830 -> "08:30")
    private String formatTime(int time) {
        int hours = time / 100;
        int minutes = time % 100;
        return String.format("%02d:%02d", hours, minutes);
    }

    public byte[] generateExamDaysPdf() {
        List<SeanceExamen> seances = seanceExamenRepository.findAll();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Title
        Paragraph title = new Paragraph("Exam Days Schedule")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18);
        document.add(title);

        // Table
        Table table = new Table(UnitValue.createPercentArray(new float[]{1, 2, 3}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Header
        table.addHeaderCell(new Cell().add(new Paragraph("ID")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Date and Time")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Required Supervisors")).setTextAlignment(TextAlignment.CENTER));

        // Data
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (SeanceExamen seance : seances) {
            table.addCell(new Cell().add(new Paragraph(seance.getId().toString())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(seance.getDateHeure().format(formatter))).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(seance.getSurveillantsRequis()))).setTextAlignment(TextAlignment.CENTER));
        }

        document.add(table);
        document.close();

        return baos.toByteArray();
    }

    public byte[] generateTeachersPdf() {
        List<Enseignant> enseignants = enseignantRepository.findAll();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Title
        Paragraph title = new Paragraph("Teachers List")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18);
        document.add(title);

        // Table
        Table table = new Table(UnitValue.createPercentArray(new float[]{1, 2, 2, 2, 2}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Header
        table.addHeaderCell(new Cell().add(new Paragraph("ID")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Last Name")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("First Name")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Grade")).setTextAlignment(TextAlignment.CENTER));
        table.addHeaderCell(new Cell().add(new Paragraph("Teaching Load")).setTextAlignment(TextAlignment.CENTER));

        // Data
        for (Enseignant enseignant : enseignants) {
            table.addCell(new Cell().add(new Paragraph(enseignant.getId().toString())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(enseignant.getNom())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(enseignant.getPrenom())).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(enseignant.getGrade() != null ? enseignant.getGrade().getGrade() : "N/A")).setTextAlignment(TextAlignment.CENTER));
            table.addCell(new Cell().add(new Paragraph(String.valueOf(enseignant.getChargeEnseignement()))).setTextAlignment(TextAlignment.CENTER));
        }

        document.add(table);
        document.close();

        return baos.toByteArray();
    }

    public byte[] generateWishesPdf(Enseignant enseignant) {
        List<Voeu> voeux = voeuRepository.findByEnseignant(enseignant);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        
        // Set page size to landscape for better timetable display
        pdfDoc.setDefaultPageSize(com.itextpdf.kernel.geom.PageSize.A4.rotate());
        
        Document document = new Document(pdfDoc);
        document.setMargins(30, 30, 30, 30);
        document.setFontSize(10);

        // Title
        Paragraph title = new Paragraph("Emploi du Temps - Vœux de Surveillance")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(20)
                .setBold()
                .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(41, 98, 255));
        document.add(title);
        
        // Teacher info in one line
        document.add(new Paragraph(enseignant.getNom() + " " + enseignant.getPrenom() + " - " + 
                (enseignant.getGrade() != null ? enseignant.getGrade().getGrade() : "N/A"))
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(12)
                .setMarginTop(5)
                .setMarginBottom(10));

        // Build timetable grid - using TreeMap to sort days chronologically
        java.util.Set<String> timeSlots = new java.util.TreeSet<>();
        java.util.Map<java.time.LocalDate, java.util.Map<String, java.util.List<Voeu>>> gridByDate = new java.util.TreeMap<>();
        
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("EEEE dd/MM", java.util.Locale.FRENCH);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        for (Voeu voeu : voeux) {
            SeanceExamen seance = voeu.getSeanceExamen();
            
            // Get time slot
            String timeSlot;
            if (seance.getHoraire() != null) {
                timeSlot = formatTime(seance.getHoraire().getHDebut()) + "-" + formatTime(seance.getHoraire().getHFin());
            } else {
                timeSlot = seance.getDateHeure().format(timeFormatter);
            }
            timeSlots.add(timeSlot);
            
            // Get date for sorting
            java.time.LocalDate date = seance.getDateHeure().toLocalDate();
            
            // Initialize grid structure
            gridByDate.putIfAbsent(date, new java.util.LinkedHashMap<>());
            gridByDate.get(date).putIfAbsent(timeSlot, new java.util.ArrayList<>());
            gridByDate.get(date).get(timeSlot).add(voeu);
        }
        
        if (gridByDate.isEmpty()) {
            document.add(new Paragraph("Aucun vœu de surveillance")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(14)
                    .setMarginTop(20));
            document.close();
            return baos.toByteArray();
        }
        
        // Create the timetable table
        int numColumns = timeSlots.size() + 1;
        float[] columnWidths = new float[numColumns];
        columnWidths[0] = 2.5f;
        for (int i = 1; i < numColumns; i++) {
            columnWidths[i] = 3f;
        }
        
        Table table = new Table(UnitValue.createPercentArray(columnWidths));
        table.setWidth(UnitValue.createPercentValue(100));
        
        // Header colors
        com.itextpdf.kernel.colors.Color headerColor = new com.itextpdf.kernel.colors.DeviceRgb(74, 144, 226);
        com.itextpdf.kernel.colors.Color headerTextColor = com.itextpdf.kernel.colors.ColorConstants.WHITE;
        
        // Header row - corner cell
        Cell cornerCell = new Cell()
                .add(new Paragraph("Jour / Horaire").setBold().setFontSize(9).setFontColor(headerTextColor))
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(headerColor)
                .setPadding(5)
                .setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE);
        table.addHeaderCell(cornerCell);
        
        // Time slot headers
        for (String timeSlot : timeSlots) {
            Cell headerCell = new Cell()
                    .add(new Paragraph(timeSlot).setBold().setFontSize(9).setFontColor(headerTextColor))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setBackgroundColor(headerColor)
                    .setPadding(5)
                    .setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE);
            table.addHeaderCell(headerCell);
        }
        
        // Data rows - now sorted chronologically
        com.itextpdf.kernel.colors.Color alternateRowColor = new com.itextpdf.kernel.colors.DeviceRgb(245, 245, 245);
        int rowIndex = 0;
        
        for (java.util.Map.Entry<java.time.LocalDate, java.util.Map<String, java.util.List<Voeu>>> dateEntry : gridByDate.entrySet()) {
            java.time.LocalDate date = dateEntry.getKey();
            java.util.Map<String, java.util.List<Voeu>> daySlots = dateEntry.getValue();
            
            // Format day label
            String dayLabel = date.format(dayFormatter);
            String dayName = dayLabel.split(" ")[0];
            dayLabel = dayName.substring(0, 1).toUpperCase() + dayName.substring(1) + " " + dayLabel.split(" ")[1];
            
            com.itextpdf.kernel.colors.Color rowColor = (rowIndex % 2 == 0) ? 
                    com.itextpdf.kernel.colors.ColorConstants.WHITE : alternateRowColor;
            
            // Day cell
            Cell dayCell = new Cell()
                    .add(new Paragraph(dayLabel).setBold().setFontSize(10))
                    .setTextAlignment(TextAlignment.LEFT)
                    .setBackgroundColor(rowColor)
                    .setPadding(5)
                    .setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE);
            table.addCell(dayCell);
            
            // Time slot cells - ensure ALL time slots are shown
            for (String timeSlot : timeSlots) {
                java.util.List<Voeu> voeuxInSlot = daySlots.get(timeSlot);
                
                Cell slotCell = new Cell()
                        .setBackgroundColor(rowColor)
                        .setPadding(4)
                        .setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE);
                
                if (voeuxInSlot != null && !voeuxInSlot.isEmpty()) {
                    StringBuilder cellContent = new StringBuilder();
                    com.itextpdf.kernel.colors.Color cellColor = rowColor;
                    
                    for (int i = 0; i < voeuxInSlot.size(); i++) {
                        Voeu voeu = voeuxInSlot.get(i);
                        SeanceExamen seance = voeu.getSeanceExamen();
                        
                        // Get exam names
                        StringBuilder examNames = new StringBuilder();
                        if (seance.getEpreuves() != null && !seance.getEpreuves().isEmpty()) {
                            seance.getEpreuves().forEach(epreuve -> {
                                if (examNames.length() > 0) examNames.append(", ");
                                if (epreuve.getMatiere() != null) {
                                    examNames.append(epreuve.getMatiere().getNom());
                                } else if (epreuve.getNom() != null) {
                                    examNames.append(epreuve.getNom());
                                }
                            });
                        }
                        
                        if (examNames.length() == 0) {
                            examNames.append("Examen");
                        }
                        
                        if (i > 0) cellContent.append("\n");
                        cellContent.append(examNames.toString());
                        
                        // Determine cell color based on status
                        switch (voeu.getStatus()) {
                            case APPROVED:
                                cellColor = new com.itextpdf.kernel.colors.DeviceRgb(200, 255, 200);
                                cellContent.append(" ✓");
                                break;
                            case REJECTED:
                                cellColor = new com.itextpdf.kernel.colors.DeviceRgb(255, 200, 200);
                                cellContent.append(" ✗");
                                break;
                            default:
                                cellColor = new com.itextpdf.kernel.colors.DeviceRgb(255, 255, 200);
                                cellContent.append(" ⏳");
                        }
                        
                        if (voeu.getPriorite() == 1) {
                            cellContent.append(" [P1]");
                        }
                    }
                    
                    slotCell.add(new Paragraph(cellContent.toString())
                            .setFontSize(9)
                            .setBold())
                            .setBackgroundColor(cellColor)
                            .setTextAlignment(TextAlignment.CENTER);
                } else {
                    // Empty cell
                    slotCell.add(new Paragraph("-").setFontSize(9).setFontColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY))
                            .setTextAlignment(TextAlignment.CENTER);
                }
                
                table.addCell(slotCell);
            }
            
            rowIndex++;
        }
        
        document.add(table);
        
        // Legend
        document.add(new Paragraph(" ").setFontSize(8));
        document.add(new Paragraph("Légende: ✓ Validé  |  ✗ Rejeté  |  ⏳ En attente  |  [P1] Priorité haute")
                .setFontSize(9)
                .setItalic()
                .setTextAlignment(TextAlignment.CENTER));
        
        // Footer
        document.add(new Paragraph("Document généré le " + 
                java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")))
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(8)
                .setItalic()
                .setMarginTop(5)
                .setFontColor(new com.itextpdf.kernel.colors.DeviceRgb(128, 128, 128)));
        
        document.close();
        return baos.toByteArray();
    }
}