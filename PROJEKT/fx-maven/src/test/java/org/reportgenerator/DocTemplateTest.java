package org.reportgenerator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocTemplateTest {

    @TempDir
    Path tempDir;

    @Test
    void createsMissingDirectoriesAndWritesPdf() throws Exception {
        Path target = tempDir.resolve("nested/dir/Raport.pdf");
        try (DocTemplate doc = new DocTemplate(target.toString())) {
            assertNotNull(doc.getPolish_font());
            doc.getDoc().add(doc.getTitle());
        }
        assertTrue(Files.size(target) > 0);
        byte[] header = Files.readAllBytes(target);
        assertTrue(new String(header, 0, 5).startsWith("%PDF-"));
    }

    @Test
    void defaultDestinationCanBeOverridden() {
        String previous = System.getProperty("report.path");
        try {
            System.setProperty("report.path", "custom/Raport.pdf");
            assertTrue(DocTemplate.defaultDestination().endsWith("custom/Raport.pdf"));
        } finally {
            if (previous == null) {
                System.clearProperty("report.path");
            } else {
                System.setProperty("report.path", previous);
            }
        }
    }
}
