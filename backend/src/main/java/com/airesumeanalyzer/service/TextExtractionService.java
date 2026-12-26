package com.airesumeanalyzer.service;

import com.airesumeanalyzer.exception.ApiException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;

@Service
public class TextExtractionService {

    private static final Map<String, String> IMAGE_MIME_TYPES = Map.of(
            "PNG", "image/png",
            "JPG", "image/jpeg",
            "JPEG", "image/jpeg",
            "WEBP", "image/webp"
    );

    private final GeminiClientService geminiClientService;

    public TextExtractionService(GeminiClientService geminiClientService) {
        this.geminiClientService = geminiClientService;
    }

    public String extractText(byte[] bytes, String fileType) {
        String upper = fileType != null ? fileType.toUpperCase() : "";
        try {
            if ("PDF".equals(upper)) {
                try (PDDocument document = Loader.loadPDF(bytes)) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    String text = stripper.getText(document);
                    return normalizeText(text);
                }
            } else if ("DOCX".equals(upper)) {
                try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes));
                     XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
                    return normalizeText(extractor.getText());
                }
            } else if (IMAGE_MIME_TYPES.containsKey(upper)) {
                String extracted = geminiClientService.extractTextFromImage(bytes, IMAGE_MIME_TYPES.get(upper));
                return normalizeText(extracted);
            } else {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported file type: " + fileType);
            }
        } catch (ApiException e) {
            throw e;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Could not extract text from the uploaded " + fileType + " file. Ensure it is not corrupted or password-protected.");
        }
    }

    private String normalizeText(String raw) {
        if (raw == null) return "";
        return raw.replace("\r\n", "\n")
                  .replaceAll("[ \\t]+", " ")
                  .replaceAll("\\n{3,}", "\n\n")
                  .trim();
    }
}
