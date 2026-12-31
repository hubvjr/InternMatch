package com.internmatch.model;

import java.util.List;

/** One vacancy in the Recommended Vacancies list, with its TF-IDF match score and matched skills. */
public class RecommendedVacancy {
    private final Vacancy vacancy;
    private final int matchPercent;
    private final List<String> matchedSkills;

    public RecommendedVacancy(Vacancy vacancy, int matchPercent, List<String> matchedSkills) {
        this.vacancy = vacancy;
        this.matchPercent = matchPercent;
        this.matchedSkills = matchedSkills;
    }

    public Vacancy getVacancy() { return vacancy; }
    public int getMatchPercent() { return matchPercent; }
    public List<String> getMatchedSkills() { return matchedSkills; }

    /** Label shown on the card: Strong (40% and above), Good (20-39%), Fair (below 20%). */
    public String getMatchLevel() {
        if (matchPercent >= 40) return "Strong match";
        if (matchPercent >= 20) return "Good match";
        return "Fair match";
    }

    /** CSS class for the badge colour. */
    public String getLevelClass() {
        if (matchPercent >= 40) return "strong";
        if (matchPercent >= 20) return "good";
        return "fair";
    }
}