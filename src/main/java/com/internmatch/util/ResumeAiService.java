package com.internmatch.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** FR-RES-09: AI resume quality score, strengths and improvement suggestions. */
public class ResumeAiService {

    public static class AiResult {
        public int score;
        public final List<String> strengths = new ArrayList<>();
        public final List<String> suggestions = new ArrayList<>();
    }

    private static final int MAX_CHARS = 15000;

    private static final String STATES =
        "johor|kedah|kelantan|melaka|malacca|negeri sembilan|pahang|perak|perlis|pulau pinang|penang|sabah|"
      + "sarawak|selangor|terengganu|kuala lumpur|putrajaya|labuan";

    /**
     * Removes personal details before the text leaves the system (FR-RES-09, NFR-SEC-03):
     * the student's name, email, phone and IC numbers, links and address lines.
     */
    public static String anonymise(String text, String fullName) {
        if (text == null) return "";
        String t = text;
        // student's name (each part of at least 3 letters, e.g. "Satishwaran", "Jai", "Sankar")
        if (fullName != null) {
            for (String part : fullName.split("[\\s/]+")) {
                if (part.length() >= 3 && !part.matches("(?i)bin|binti|bte|anak|a/l|a/p")) {
                    t = t.replaceAll("(?i)\\b" + java.util.regex.Pattern.quote(part) + "\\b", "[name]");
                }
            }
        }
        t = t.replaceAll("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", "[email]");
        t = t.replaceAll("(https?://|www\\.)\\S+", "[link]");
        t = t.replaceAll("\\b\\d{6}-?\\d{2}-?\\d{4}\\b", "[id]");                       // Malaysian IC number
        t = t.replaceAll("(\\+?6?0)[\\s-]?1\\d[\\s-]?\\d{3,4}[\\s-]?\\d{4}", "[phone]");  // Malaysian mobile
        t = t.replaceAll("\\+?\\d[\\d\\s-]{8,}\\d", "[phone]");                           // other phone numbers
        StringBuilder sb = new StringBuilder();
        for (String line : t.split("\\n")) {
            String l = line.trim();
            boolean street = l.matches("(?i).*\\b(jalan|jln|lorong|lrg|taman|tmn|kampung|kg|no\\.\\s*\\d+)\\b.*");
            boolean postcode = l.matches(".*\\b\\d{5}\\b.*");
            boolean townState = l.split("\\s+").length <= 5
                    && l.matches("(?i).*\\b(" + STATES + ")\\s*$")
                    && !l.matches("(?i).*\\b(universiti|university|college|kolej|politeknik|school|sekolah)\\b.*");
            sb.append(street || postcode || townState ? "[address]" : line).append('\n');
        }
        String out = sb.toString();
        return out.length() > MAX_CHARS ? out.substring(0, MAX_CHARS) : out;
    }

    public static AiResult analyse(String resumeText, String fullName) throws IOException {
        String prompt =
            "You are a career advisor helping Malaysian university students in computing apply for industrial "
          + "training (internship) placements. Evaluate the resume text below.\n"
          + "Score it from 0 to 100 based on: clear structure and sections, relevant technical skills, "
          + "projects and work experience with specific details, education details, and grammar and professional tone.\n"
          + "Return JSON only, in exactly this format:\n"
          + "{\"score\": 0, \"strengths\": [\"...\"], \"suggestions\": [\"...\"]}\n"
          + "Give three to five strengths and three to five specific, actionable suggestions. "
          + "Each item must be one short sentence. Personal details have been replaced with placeholders such as "
          + "[email]; do not comment on them.\n\n"
          + "RESUME TEXT:\n" + anonymise(resumeText, fullName);

        String answer = GeminiClient.generate(prompt, true);
        try {
            JsonObject o = JsonParser.parseString(stripFences(answer)).getAsJsonObject();
            AiResult r = new AiResult();
            r.score = Math.max(0, Math.min(100, o.get("score").getAsInt()));
            addAll(o.getAsJsonArray("strengths"), r.strengths);
            addAll(o.getAsJsonArray("suggestions"), r.suggestions);
            if (r.strengths.isEmpty() && r.suggestions.isEmpty()) throw new IOException("Empty AI result.");
            return r;
        } catch (RuntimeException e) {
            throw new IOException("The AI response could not be read.");
        }
    }

    private static void addAll(JsonArray arr, List<String> out) {
        if (arr == null) return;
        for (JsonElement e : arr) {
            String s = e.getAsString().trim().replace('\n', ' ');
            if (!s.isEmpty() && out.size() < 5) out.add(s);
        }
    }

    /** Removes ```json fences if the model adds them. */
    private static String stripFences(String s) {
        String t = s.trim();
        if (t.startsWith("```")) {
            t = t.replaceFirst("^```(json)?", "");
            int end = t.lastIndexOf("```");
            if (end >= 0) t = t.substring(0, end);
        }
        return t.trim();
    }
}
