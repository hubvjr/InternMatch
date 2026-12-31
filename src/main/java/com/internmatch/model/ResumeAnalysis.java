package com.internmatch.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** NLP results (FR-RES-08) and, from Part 3, the AI score, strengths and suggestions (FR-RES-09). */
public class ResumeAnalysis {
    private int analysisId;
    private int resumeId;
    private String extractedSkills;     // comma-separated
    private String keywords;            // comma-separated
    private String extractedEducation;  // one item per line
    private String extractedExperience; // one item per line
    private Integer qualityScore;       // null until the AI score is generated
    private String strengths;
    private String suggestions;
    private Timestamp analysedDate;

    public int getAnalysisId() { return analysisId; }
    public void setAnalysisId(int v) { analysisId = v; }
    public int getResumeId() { return resumeId; }
    public void setResumeId(int v) { resumeId = v; }
    public String getExtractedSkills() { return extractedSkills; }
    public void setExtractedSkills(String v) { extractedSkills = v; }
    public String getKeywords() { return keywords; }
    public void setKeywords(String v) { keywords = v; }
    public String getExtractedEducation() { return extractedEducation; }
    public void setExtractedEducation(String v) { extractedEducation = v; }
    public String getExtractedExperience() { return extractedExperience; }
    public void setExtractedExperience(String v) { extractedExperience = v; }
    public Integer getQualityScore() { return qualityScore; }
    public void setQualityScore(Integer v) { qualityScore = v; }
    public String getStrengths() { return strengths; }
    public void setStrengths(String v) { strengths = v; }
    public String getSuggestions() { return suggestions; }
    public void setSuggestions(String v) { suggestions = v; }
    public Timestamp getAnalysedDate() { return analysedDate; }
    public void setAnalysedDate(Timestamp v) { analysedDate = v; }

    // Lists for the JSP
    public List<String> getSkillList() { return split(extractedSkills, ","); }
    public List<String> getKeywordList() { return split(keywords, ","); }
    public List<String> getEducationList() { return split(extractedEducation, "\n"); }
    public List<String> getExperienceList() { return split(extractedExperience, "\n"); }
    public List<String> getStrengthList() { return split(strengths, "\n"); }
    public List<String> getSuggestionList() { return split(suggestions, "\n"); }

    private static List<String> split(String s, String sep) {
        List<String> out = new ArrayList<>();
        if (s == null) return out;
        for (String p : Arrays.asList(s.split(sep))) if (!p.trim().isEmpty()) out.add(p.trim());
        return out;
    }
}
