package com.internmatch.model;

import java.sql.Timestamp;

public class BuiltResume {
    private int builtResumeId;
    private int studentId;
    private String templateName = "SIDEBAR";
    private String fullName, headline, email, phone, address, summary;
    private String education, skills, experience, projects, achievements, languages;
    private byte[] photo;
    private Timestamp lastUpdated;

    public int getBuiltResumeId() { return builtResumeId; }
    public void setBuiltResumeId(int v) { builtResumeId = v; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int v) { studentId = v; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String v) { templateName = v; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getHeadline() { return headline; }
    public void setHeadline(String v) { headline = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { address = v; }
    public String getSummary() { return summary; }
    public void setSummary(String v) { summary = v; }
    public String getEducation() { return education; }
    public void setEducation(String v) { education = v; }
    public String getSkills() { return skills; }
    public void setSkills(String v) { skills = v; }
    public String getExperience() { return experience; }
    public void setExperience(String v) { experience = v; }
    public String getProjects() { return projects; }
    public void setProjects(String v) { projects = v; }
    public String getAchievements() { return achievements; }
    public void setAchievements(String v) { achievements = v; }
    public String getLanguages() { return languages; }
    public void setLanguages(String v) { languages = v; }
    public byte[] getPhoto() { return photo; }
    public void setPhoto(byte[] v) { photo = v; }
    public boolean isHasPhoto() { return photo != null && photo.length > 0; }
    public Timestamp getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Timestamp v) { lastUpdated = v; }
}