package com.internmatch.model;

import java.sql.Timestamp;

/** An uploaded resume (FR-RES-06 to FR-RES-12). */
public class Resume {
    private int resumeId;
    private int studentId;
    private String fileName;      // original name shown to the user
    private String fileType;      // PDF or DOCX
    private String filePath;      // where the file is stored on the server
    private String extractedText;
    private Timestamp uploadDate;
    private String resumeStatus;  // UPLOADED or CONFIRMED
    private Timestamp confirmedDate;

    public int getResumeId() { return resumeId; }
    public void setResumeId(int v) { resumeId = v; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int v) { studentId = v; }
    public String getFileName() { return fileName; }
    public void setFileName(String v) { fileName = v; }
    public String getFileType() { return fileType; }
    public void setFileType(String v) { fileType = v; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String v) { filePath = v; }
    public String getExtractedText() { return extractedText; }
    public void setExtractedText(String v) { extractedText = v; }
    public Timestamp getUploadDate() { return uploadDate; }
    public void setUploadDate(Timestamp v) { uploadDate = v; }
    public String getResumeStatus() { return resumeStatus; }
    public void setResumeStatus(String v) { resumeStatus = v; }
    public Timestamp getConfirmedDate() { return confirmedDate; }
    public void setConfirmedDate(Timestamp v) { confirmedDate = v; }
    public boolean isConfirmed() { return "CONFIRMED".equals(resumeStatus); }
}