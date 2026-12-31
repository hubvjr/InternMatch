package com.internmatch.model;

/** A company offering internship vacancies (FR-COORD-01 to FR-COORD-04). */
public class Company {
    private int companyId;
    private String companyName;
    private String industry;
    private String address;
    private String contactNumber;
    private String email;
    private String website;
    private int vacancyCount;   // number of vacancies linked to this company (for the list and the delete rule)

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int v) { companyId = v; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String v) { companyName = v; }
    public String getIndustry() { return industry; }
    public void setIndustry(String v) { industry = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { address = v; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String v) { contactNumber = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getWebsite() { return website; }
    public void setWebsite(String v) { website = v; }
    public int getVacancyCount() { return vacancyCount; }
    public void setVacancyCount(int v) { vacancyCount = v; }
}
