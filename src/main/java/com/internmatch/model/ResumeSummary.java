package com.internmatch.model;

import java.sql.Timestamp;

/** One row in the coordinator's Student Resumes list (FR-RES-13). */
public class ResumeSummary {
    private int studentId;
    private String fullName;
    private String email;
    private String matricNo;
    private String programme;
    private Integer qualityScore;   // null if the AI score was never generated
    private Timestamp confirmedDate;
    private String skills;          // comma-separated, from the NLP analysis

    public int getStudentId() { return studentId; }
    public void setStudentId(int v) { studentId = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getMatricNo() { return matricNo; }
    public void setMatricNo(String v) { matricNo = v; }
    public String getProgramme() { return programme; }
    public void setProgramme(String v) { programme = v; }
    public Integer getQualityScore() { return qualityScore; }
    public void setQualityScore(Integer v) { qualityScore = v; }
    public Timestamp getConfirmedDate() { return confirmedDate; }
    public void setConfirmedDate(Timestamp v) { confirmedDate = v; }
    public String getSkills() { return skills; }
    public void setSkills(String v) { skills = v; }

    /** First few skills for the list view. */
    public String getTopSkills() {
        if (skills == null || skills.trim().isEmpty()) return "";
        String[] parts = skills.split(",");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(4, parts.length); i++) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(parts[i].trim());
        }
        if (parts.length > 4) sb.append(" +").append(parts.length - 4);
        return sb.toString();
    }
}
