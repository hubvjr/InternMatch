package com.internmatch.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Reads the text from an uploaded PDF or DOCX resume (FR-RES-08). */
public class TextExtractor {

    /** Returns "PDF" or "DOCX" from the file's first bytes, or null if it is neither. */
    public static String detectType(byte[] data) {
        if (data.length > 4 && data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F') return "PDF";
        if (data.length > 4 && data[0] == 'P' && data[1] == 'K' && data[2] == 3 && data[3] == 4) return "DOCX";
        return null;
    }

    public static String extract(byte[] data, String type) throws IOException {
        if ("PDF".equals(type)) {
            try (PDDocument doc = PDDocument.load(data)) {
                if (doc.isEncrypted()) throw new IOException("The PDF is password-protected.");
                return clean(new PDFTextStripper().getText(doc));
            }
        }
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(data));
             XWPFWordExtractor ex = new XWPFWordExtractor(doc)) {
            return clean(ex.getText());
        } catch (RuntimeException e) {   // POI throws runtime exceptions for files that are not real DOCX documents
            throw new IOException("The file is not a valid DOCX document.");
        }
    }

    /** Normalises spaces and removes empty lines. */
    private static String clean(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String line : text.replace('\u00A0', ' ').split("\\r?\\n")) {
            String l = line.replaceAll("[ \\t]+", " ").trim();
            if (!l.isEmpty()) sb.append(l).append('\n');
        }
        return sb.toString().trim();
    }
}
