package com.example.inventorysystem;


import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Utility class to export table data to PDF and CSV.
 * Reusable for all report screens.
 */
public class ReportExporter {

    // === UNIVERSAL CSV EXPORTER ===
    public static <T> void exportTableToCSV(Stage stage, TableView<T> table, String reportTitle) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save " + reportTitle + " as CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName(reportTitle.replaceAll("\\s+", "_") + ".csv");
        java.io.File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                // Header
                for (TableColumn<T, ?> column : table.getColumns()) {
                    writer.write(column.getText() + ",");
                }
                writer.write("\n");

                // Rows
                for (T item : table.getItems()) {
                    for (TableColumn<T, ?> column : table.getColumns()) {
                        Object cellData = column.getCellData(item);
                        writer.write((cellData == null ? "" : cellData.toString()) + ",");
                    }
                    writer.write("\n");
                }

                new Alert(Alert.AlertType.INFORMATION, "✅ CSV file saved successfully!").show();
            } catch (IOException e) {
                new Alert(Alert.AlertType.ERROR, "❌ Error saving CSV: " + e.getMessage()).show();
            }
        }
    }

    // === UNIVERSAL PDF EXPORTER ===
    public static <T> void exportTableToPDF(Stage stage, TableView<T> table, String reportTitle) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save " + reportTitle + " as PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        fileChooser.setInitialFileName(reportTitle.replaceAll("\\s+", "_") + ".pdf");
        java.io.File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try {
                Document document = new Document(PageSize.A4);
                PdfWriter.getInstance(document, new FileOutputStream(file));
                document.open();

                // Title
                Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLUE);
                Paragraph title = new Paragraph(reportTitle + "\n\n", titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                document.add(title);

                // Table
                PdfPTable pdfTable = new PdfPTable(table.getColumns().size());
                pdfTable.setWidthPercentage(100);
                pdfTable.setSpacingBefore(10f);

                // Headers
                for (TableColumn<T, ?> column : table.getColumns()) {
                    PdfPCell cell = new PdfPCell(new Phrase(column.getText(),
                            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    pdfTable.addCell(cell);
                }

                // Rows
                for (T item : table.getItems()) {
                    for (TableColumn<T, ?> column : table.getColumns()) {
                        Object cellData = column.getCellData(item);
                        PdfPCell cell = new PdfPCell(new Phrase(
                                cellData == null ? "" : cellData.toString(),
                                FontFactory.getFont(FontFactory.HELVETICA, 11)
                        ));
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        pdfTable.addCell(cell);
                    }
                }

                document.add(pdfTable);
                document.close();
                new Alert(Alert.AlertType.INFORMATION, "✅ PDF file saved successfully!").show();

            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "❌ Error saving PDF: " + e.getMessage()).show();
            }
        }
    }
}
