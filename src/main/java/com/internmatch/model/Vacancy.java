package com.internmatch.model;

import java.sql.Date;
import java.time.LocalDate;

/** An internship vacancy (FR-COORD-05 to FR-COORD-08, used for matching in FR-MATCH-01 to FR-MATCH-07). */
public class Vacancy {
    private int vacancyId;
    private int companyId;
    private String companyName;     // from the companies table, for display
    private String industry;        // from the companies table, for display
    private String jobTitle;
    private String jobDescription;
    private String requiredSkills;
    private String qualifications;
    private String location;
    private String duration;
    private String allowance;
    private String applicationLink;
    private Date deadline;
    private String status;          // OPEN or CLOSED

    public int getVacancyId() { return vacancyId; }
    public void setVacancyId(int v) { vacancyId = v; }
    public int getCompanyId() { return companyId; }
    public void setCompanyId(int v) { companyId = v; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String v) { companyName = v; }
    public String getIndustry() { return industry; }
    public void setIndustry(String v) { industry = v; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String v) { jobTitle = v; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String v) { jobDescription = v; }
    public String getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(String v) { requiredSkills = v; }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String v) { qualifications = v; }
    public String getLocation() { return location; }
    public void setLocation(String v) { location = v; }
    public String getDuration() { return duration; }
    public void setDuration(String v) { duration = v; }
    public String getAllowance() { return allowance; }
    public void setAllowance(String v) { allowance = v; }
    public String getApplicationLink() { return applicationLink; }
    public void setApplicationLink(String v) { applicationLink = v; }
    public Date getDeadline() { return deadline; }
    public void setDeadline(Date v) { deadline = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }

    /** OPEN but the deadline has passed. */
    public boolean isExpired() {
        return deadline != null && deadline.toLocalDate().isBefore(LocalDate.now());
    }

    /** Shown to students: OPEN and not past the deadline. */
    public boolean isAcceptingApplications() {
        return "OPEN".equals(status) && !isExpired();
    }

    /** Required skills as a list, for tags. */
    public java.util.List<String> getSkillList() {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (requiredSkills == null) return out;
        for (String s : requiredSkills.split("[,;\\n]")) if (!s.trim().isEmpty()) out.add(s.trim());
        return out;
    }
}
