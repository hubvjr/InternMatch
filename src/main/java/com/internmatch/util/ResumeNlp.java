package com.internmatch.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Java-based NLP for uploaded resumes (FR-RES-08):
 * text preprocessing, dictionary-based skill extraction, keyword extraction (term frequency),
 * and detection of education and experience lines.
 */
public class ResumeNlp {

    public static class Result {
        public final List<String> skills = new ArrayList<>();
        public final List<String> keywords = new ArrayList<>();
        public final List<String> education = new ArrayList<>();
        public final List<String> experience = new ArrayList<>();
    }

    // ---------------------------------------------------------------- skill dictionary
    // Display name -> regular expression (matched case-insensitively, as a whole word).
    private static final LinkedHashMap<String, String> SKILLS = new LinkedHashMap<>();
    static {
        // Programming languages
        s("Java", "java"); s("Python", "python"); s("C++", "c\\+\\+"); s("C#", "c#");
        s("JavaScript", "javascript"); s("TypeScript", "typescript"); s("PHP", "php");
        s("Kotlin", "kotlin"); s("Swift", "swift"); s("Dart", "dart"); s("SQL", "sql");
        // Web
        s("HTML", "html5?"); s("CSS", "css3?"); s("JSP", "jsp"); s("Java Servlets", "(java\\s+)?servlets?");
        s("Spring Boot", "spring\\s*boot"); s("Hibernate", "hibernate"); s("React", "react(\\.js|js)?");
        s("Angular", "angular(js)?"); s("Vue.js", "vue(\\.js|js)?"); s("Node.js", "node\\.?js");
        s("Express.js", "express(\\.js|js)?"); s("Laravel", "laravel"); s("Django", "django"); s("Flask", "flask");
        s("Bootstrap", "bootstrap"); s("Tailwind CSS", "tailwind(\\s*css)?"); s("jQuery", "jquery");
        s("REST API", "rest(ful)?\\s*apis?"); s("JSON", "json"); s("XML", "xml");
        // Databases
        s("MySQL", "mysql"); s("PostgreSQL", "postgre(s|sql)"); s("Oracle Database", "oracle(\\s+database)?");
        s("MongoDB", "mongo\\s*db"); s("Firebase", "firebase"); s("SQLite", "sqlite");
        // Tools and platforms
        s("Git", "git"); s("GitHub", "github"); s("Docker", "docker"); s("Kubernetes", "kubernetes");
        s("AWS", "aws|amazon\\s+web\\s+services"); s("Microsoft Azure", "azure"); s("Google Cloud", "google\\s+cloud|gcp");
        s("Linux", "linux"); s("Apache Tomcat", "(apache\\s+)?tomcat"); s("XAMPP", "xampp");
        s("NetBeans", "netbeans"); s("Eclipse", "eclipse"); s("IntelliJ IDEA", "intellij(\\s+idea)?");
        s("Visual Studio Code", "visual\\s+studio\\s+code|vs\\s*code"); s("Maven", "maven");
        s("Microsoft Office", "microsoft\\s+office|ms\\s+office"); s("Microsoft Excel", "(microsoft\\s+|ms\\s+)?excel");
        s("Power BI", "power\\s*bi"); s("Tableau", "tableau"); s("Figma", "figma"); s("Canva", "canva");
        // Data and AI
        s("Machine Learning", "machine\\s+learning"); s("Deep Learning", "deep\\s+learning");
        s("Natural Language Processing", "nlp|natural\\s+language\\s+processing");
        s("Data Analysis", "data\\s+analy(sis|tics)"); s("TensorFlow", "tensorflow"); s("PyTorch", "pytorch");
        s("Pandas", "pandas"); s("NumPy", "numpy"); s("MATLAB", "matlab");
        // Mobile, design, networks
        s("Android", "android"); s("Flutter", "flutter"); s("UI/UX Design", "ui\\s*/\\s*ux|ux\\s*/\\s*ui");
        s("Networking", "network(ing)?\\s+(configuration|administration)|networking");
        s("Cybersecurity", "cyber\\s*security"); s("Agile", "agile"); s("Scrum", "scrum");
        // Soft skills
        s("Communication", "communication"); s("Teamwork", "team\\s*work|collaborat(ive|ion|ively)");
        s("Problem Solving", "problem[\\s-]solving"); s("Leadership", "leadership");
        s("Time Management", "time\\s+management");
    }
    private static void s(String name, String regex) { SKILLS.put(name, regex); }

    private static final Map<String, Pattern> SKILL_PATTERNS = new LinkedHashMap<>();
    static {
        for (Map.Entry<String, String> e : SKILLS.entrySet()) {
            SKILL_PATTERNS.put(e.getKey(), Pattern.compile(
                "(?<![A-Za-z0-9+#.])(?:" + e.getValue() + ")(?![A-Za-z0-9+#])", Pattern.CASE_INSENSITIVE));
        }
    }

    // ---------------------------------------------------------------- stop words
    private static final Set<String> STOP = new HashSet<>(Arrays.asList(
        "a","an","the","and","or","but","if","of","at","by","for","with","about","to","from","in","on","into",
        "over","under","is","am","are","was","were","be","been","being","have","has","had","do","does","did",
        "i","me","my","we","our","you","your","he","she","it","its","they","them","their","this","that","these",
        "those","as","so","than","too","very","can","will","just","also","not","no","nor","only","own","same",
        "such","both","each","few","more","most","other","some","any","all","up","down","out","off","again",
        "further","then","once","here","there","when","where","why","how","which","who","whom","what","while",
        "during","before","after","above","below","between","through","until","against","per","via","etc",
        "using","used","use","including","include","new","well","able","currently","present","responsible",
        "malaysia","jalan","lorong","taman","email","phone","tel","com","gmail","yahoo","hotmail","www","http",
        "https","resume","curriculum","vitae","name","address","contact","page"));

    private static final Pattern EDU = Pattern.compile(
        "(?i)\\b(bachelor|diploma|degree|master|phd|doctor|foundation|matriculation|matrikulasi|stpm|spm|"
      + "university|universiti|college|kolej|politeknik|polytechnic|cgpa|gpa|secondary|primary|school|sekolah)\\b");
    private static final Pattern EXP = Pattern.compile(
        "(?i)\\b(intern(ship)?|part[\\s-]?time|full[\\s-]?time|experience|worked|working|assistant|executive|"
      + "developer|engineer|officer|technician|volunteer|freelance|trainee|clerk|cashier|supervisor)\\b");
    private static final Pattern TOKEN = Pattern.compile("[a-z][a-z0-9+#.]*");

    private static final Set<String> HEADINGS = new HashSet<>(Arrays.asList(
        "education", "work experience", "experience", "employment history", "academic background",
        "education background", "internship", "working experience"));

    /** Skips section headings and sentence fragments from paragraphs (for example, the About Me text). */
    private static boolean looksLikeEntry(String l) {
        if (HEADINGS.contains(l.toLowerCase().replaceAll("[:\\s]+$", ""))) return false;
        char c = l.charAt(0);
        if (Character.isLowerCase(c) || c == '(' || c == ',') return false;   // continuation of a sentence
        if (l.matches("(?i)^(i|i'm|i am|my|we)\\b.*")) return false;          // first-person sentence
        if (l.matches(".*\\.\\s+(I|My|We)\\s.*")) return false;                // two sentences on one line
        return l.split("\\s+").length <= 12;                                    // long lines are paragraphs
    }

    // ---------------------------------------------------------------- analysis
    public static Result analyse(String text) {
        Result r = new Result();
        if (text == null) return r;

        // 1. Skills: dictionary matching
        for (Map.Entry<String, Pattern> e : SKILL_PATTERNS.entrySet()) {
            if (e.getValue().matcher(text).find()) r.skills.add(e.getKey());
        }
        // "Java Servlets" already implies servlets; avoid listing "Git" twice when only "GitHub" appears
        if (r.skills.contains("Git") && !Pattern.compile("(?i)(?<![a-z])git(?![a-z])").matcher(text).find()) {
            r.skills.remove("Git");
        }

        // 2. Keywords: preprocessing (lower case, tokenise, remove stop words) + term frequency
        Map<String, Integer> freq = new HashMap<>();
        Matcher m = TOKEN.matcher(text.toLowerCase());
        while (m.find()) {
            String t = m.group().replaceAll("[.]+$", "");
            if (t.length() < 3 || STOP.contains(t) || t.matches(".*\\d.*")) continue;
            freq.merge(t, 1, Integer::sum);
        }
        freq.entrySet().stream()
            .sorted((a, b) -> b.getValue() != a.getValue().intValue() ? b.getValue() - a.getValue() : a.getKey().compareTo(b.getKey()))
            .limit(15)
            .forEach(e -> r.keywords.add(e.getKey()));

        // 3. Education and experience lines
        for (String line : text.split("\\n")) {
            String l = line.trim();
            if (l.length() < 4 || l.length() > 200) continue;
            if (!looksLikeEntry(l)) continue;
            if (EDU.matcher(l).find()) {
                if (r.education.size() < 8 && !r.education.contains(l)) r.education.add(l);
            } else if (EXP.matcher(l).find()) {
                if (r.experience.size() < 8 && !r.experience.contains(l)) r.experience.add(l);
            }
        }
        return r;
    }
}
