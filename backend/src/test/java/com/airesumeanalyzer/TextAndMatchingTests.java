package com.airesumeanalyzer;

import com.airesumeanalyzer.service.TextExtractionService;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TextAndMatchingTests {

    @Test
    void docxExtractionExtractsParagraphText() throws Exception {
        byte[] docxBytes;
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            doc.createParagraph().createRun().setText("Priya Nair - Java Spring Boot Developer with SQL and REST APIs");
            doc.write(out);
            docxBytes = out.toByteArray();
        }

        TextExtractionService service = new TextExtractionService(null);
        String text = service.extractText(docxBytes, "DOCX");
        assertTrue(text.contains("Java Spring Boot Developer"));
    }
}
