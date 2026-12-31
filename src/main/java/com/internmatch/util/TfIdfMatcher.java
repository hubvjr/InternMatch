package com.internmatch.util;

import java.util.*;

/**
 * UC-03 Recommended Vacancies: TF-IDF + Cosine Similarity.
 * Compares one resume text with many vacancy texts and ranks the vacancies from most to least similar.
 *
 * Steps:
 *  1. Pre-process: lower-case, split into words, remove stop words (keeps tech words like c++, c#, node.js).
 *  2. TF  (term frequency)          = times the word appears in the document / total words in the document.
 *  3. IDF (inverse document freq.)  = ln((N + 1) / (df + 1)) + 1, where N = number of documents and
 *                                     df = number of documents containing the word. Rare words weigh more.
 *  4. Each document becomes a vector of TF x IDF weights.
 *  5. Cosine similarity = (A . B) / (|A| x |B|), from 0 (nothing in common) to 1 (same direction).
 */
public final class TfIdfMatcher {

    private TfIdfMatcher() {}

    /** One ranked result: the document id and its similarity (0.0 to 1.0). */
    public static final class Result {
        private final int id;
        private final double score;
        Result(int id, double score) { this.id = id; this.score = score; }
        public int getId() { return id; }
        public double getScore() { return score; }
        /** Score as a whole percentage, e.g. 0.437 -> 44. */
        public int getPercent() { return (int) Math.round(score * 100); }
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a","an","and","are","as","at","be","been","by","for","from","has","have","he","her","his","i","in","into",
        "is","it","its","of","on","or","our","she","that","the","their","them","they","this","to","was","we","were",
        "will","with","you","your","my","me","can","able","also","etc","who","which","what","when","where","how",
        "all","any","both","each","more","most","other","some","such","than","too","very","should","would","could",
        "must","may","about","above","after","before","during","under","over","between","through","per","using",
        "use","used","work","working","based","including","include","includes","strong","good","excellent","well",
        "intern","interns","internship","student","students","candidate","candidates","job","role","responsibilities",
        "requirement","requirements","required","preferred","minimum","month","months","year","years","new","help",
        "learn","team","company","skills","skill","knowledge","experience","ability","de","di","dan","yang","untuk"));

    /** Lower-case words; keeps "c++", "c#", ".net", "node.js"; drops stop words, numbers and single letters (except c and r). */
    public static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        String cleaned = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#.\\s]", " ");
        for (String raw : cleaned.split("\\s+")) {
            String w = raw.replaceAll("^\\.+|\\.+$", "");          // trim dots at the ends ("java." -> "java")
            if (w.isEmpty() || STOP_WORDS.contains(w)) continue;
            if (w.matches("[0-9.]+")) continue;                     // pure numbers
            if (w.length() < 2 && !w.equals("c") && !w.equals("r")) continue;
            out.add(w);
        }
        return out;
    }

    /**
     * Ranks the documents against the resume, highest similarity first.
     * @param resumeText the student's resume text
     * @param documents  vacancy id -> vacancy text
     */
    public static List<Result> rank(String resumeText, Map<Integer, String> documents) {
        List<String> resumeTokens = tokenize(resumeText);
        Map<Integer, List<String>> docTokens = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> e : documents.entrySet()) docTokens.put(e.getKey(), tokenize(e.getValue()));

        // Document frequency over the whole corpus (all vacancies + the resume)
        int n = docTokens.size() + 1;
        Map<String, Integer> df = new HashMap<>();
        addDf(df, resumeTokens);
        for (List<String> t : docTokens.values()) addDf(df, t);

        Map<String, Double> resumeVec = tfIdf(resumeTokens, df, n);
        List<Result> results = new ArrayList<>();
        for (Map.Entry<Integer, List<String>> e : docTokens.entrySet()) {
            results.add(new Result(e.getKey(), cosine(resumeVec, tfIdf(e.getValue(), df, n))));
        }
        results.sort((a, b) -> Double.compare(b.score, a.score));
        return results;
    }

    private static void addDf(Map<String, Integer> df, List<String> tokens) {
        for (String w : new HashSet<>(tokens)) df.merge(w, 1, Integer::sum);
    }

    private static Map<String, Double> tfIdf(List<String> tokens, Map<String, Integer> df, int n) {
        Map<String, Double> vec = new HashMap<>();
        if (tokens.isEmpty()) return vec;
        Map<String, Integer> counts = new HashMap<>();
        for (String w : tokens) counts.merge(w, 1, Integer::sum);
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            double tf = (double) e.getValue() / tokens.size();
            double idf = Math.log((n + 1.0) / (df.getOrDefault(e.getKey(), 0) + 1.0)) + 1.0;
            vec.put(e.getKey(), tf * idf);
        }
        return vec;
    }

    private static double cosine(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        Map<String, Double> small = a.size() <= b.size() ? a : b, large = small == a ? b : a;
        double dot = 0;
        for (Map.Entry<String, Double> e : small.entrySet()) {
            Double other = large.get(e.getKey());
            if (other != null) dot += e.getValue() * other;
        }
        return dot / (norm(a) * norm(b));
    }

    private static double norm(Map<String, Double> v) {
        double s = 0;
        for (double x : v.values()) s += x * x;
        return Math.sqrt(s);
    }

    /** Skills from the vacancy that also appear in the resume (case-insensitive), for "Matched skills". */
    public static List<String> matchedSkills(List<String> vacancySkills, String resumeText) {
        List<String> out = new ArrayList<>();
        if (vacancySkills == null || resumeText == null) return out;
        String hay = " " + resumeText.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#.]+", " ") + " ";
        for (String s : vacancySkills) {
            String needle = s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#.]+", " ").trim();
            if (!needle.isEmpty() && hay.contains(" " + needle + " ")) out.add(s.trim());
        }
        return out;
    }
}