package org.reportgenerator;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.VerticalAlignment;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Paths;

/**
 * Common layout of a PDF report (page format, font, logo and title).
 * Close it (or its {@link #getDoc() document}) to finish writing the file.
 */
public class DocTemplate implements AutoCloseable {

    /** Font bundled on the classpath; supports Polish characters. */
    public static final String FONT = "/arial.ttf";
    /** Optional logo on the classpath; the report is generated without it if missing. */
    public static final String LOGO = "/large_taskster1.png";

    private final String destination;
    PdfFont polish_font;
    PdfDocument pdfDoc;
    Document doc;
    Image image;
    Paragraph title;

    public DocTemplate() throws IOException {
        this(defaultDestination());
    }

    public DocTemplate(String destination) throws IOException {
        this.destination = destination;
        File parent = new File(destination).getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create directory " + parent);
        }
        polish_font = PdfFontFactory.createFont(readResource(FONT), "Cp1250",
                PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED);
        pdfDoc = new PdfDocument(new PdfWriter(destination));
        doc = new Document(pdfDoc, PageSize.A4.rotate());

        URL logo = DocTemplate.class.getResource(LOGO);
        if (logo != null) {
            ImageData imageData = ImageDataFactory.create(logo);
            image = new Image(imageData).scaleAbsolute(360, 200);
        }

        title = new Paragraph("Raport Zestawień")
                .setFontSize(20)
                .setBold()
                .setHorizontalAlignment(HorizontalAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.TOP)
                .setFont(polish_font)
                .setTextAlignment(TextAlignment.CENTER);
    }

    /**
     * Report location: system property {@code report.path}, environment variable
     * {@code REPORT_PATH}, otherwise {@code C:/temp/Raport.pdf} on Windows (the
     * original location) and {@code ~/Raport.pdf} elsewhere.
     */
    public static String defaultDestination() {
        String configured = System.getProperty("report.path");
        if (configured == null || configured.isBlank()) {
            configured = System.getenv("REPORT_PATH");
        }
        if (configured != null && !configured.isBlank()) {
            return configured;
        }
        if (System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            return "C:/temp/Raport.pdf";
        }
        return Paths.get(System.getProperty("user.home"), "Raport.pdf").toString();
    }

    private static byte[] readResource(String name) throws IOException {
        try (InputStream in = DocTemplate.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IOException("Missing resource " + name);
            }
            return in.readAllBytes();
        }
    }

    public Paragraph getTitle() {
        return title;
    }

    /** The logo, or {@code null} if no logo is bundled. */
    public Image getImage() {
        return image;
    }

    public PdfFont getPolish_font() {
        return polish_font;
    }

    public void setPolish_font(PdfFont polish_font) {
        this.polish_font = polish_font;
    }

    public Document getDoc() {
        return doc;
    }

    public void setDoc(Document doc) {
        this.doc = doc;
    }

    public String getDestination() {
        return destination;
    }

    @Override
    public void close() {
        doc.close();
    }
}
