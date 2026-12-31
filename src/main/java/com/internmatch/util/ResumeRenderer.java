package com.internmatch.util;

import com.internmatch.model.BuiltResume;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

/**
 * Builds the resume HTML used for both the preview and the PDF (FR-RES-02, FR-RES-05).
 * Output is well-formed XHTML so that the PDF library can read it.
 */
public class ResumeRenderer {

    public static final List<String> TEMPLATES = Arrays.asList("SIDEBAR", "CLASSIC", "MODERN", "PROFESSIONAL");
    private static final String SIDEBAR_GREY = "#ececec";

    public static boolean isValidTemplate(String t) {
        return t != null && TEMPLATES.contains(t);
    }

    private static String templateOf(BuiltResume r) {
        return isValidTemplate(r.getTemplateName()) ? r.getTemplateName() : "SIDEBAR";
    }

    // =====================================================================
    // CSS
    // =====================================================================

    public static String css(String template) {
        // Shared entry styles (used by every template)
        String common = ".cv{color:#222;line-height:1.35;}"
                + ".cv p{margin:0 0 4px 0;}"
                + ".cv ul{margin:2px 0 0 0;padding-left:18px;}"
                + ".cv li{margin:1px 0;}"
                + ".cv .entry{margin:0 0 8px 0;}"
                + ".cv .entry-title{font-weight:bold;}"
                + ".cv .entry-sub{color:#444;}";

        if ("SIDEBAR".equals(template)) {
            return common
                + ".cv-sidebar{font-family:Helvetica, Arial, sans-serif;font-size:9.5pt;}"
                + ".cv-sidebar table.sb{width:100%;border-collapse:collapse;table-layout:fixed;}"
                + ".cv-sidebar td.sb-left{width:36%;background-color:" + SIDEBAR_GREY + ";vertical-align:top;padding:20px 14px 20px 16px;}"
                + ".cv-sidebar td.sb-right{width:64%;vertical-align:top;padding:22px 20px 20px 18px;}"
                + ".cv-sidebar img.photo{display:block;width:118px;height:118px;margin:0 auto 6px auto;}"
                + ".cv-sidebar h1{font-size:25pt;font-weight:normal;letter-spacing:1px;text-transform:uppercase;line-height:1.08;margin:0;color:#222;}"
                + ".cv-sidebar .headline{font-size:12pt;color:#333;margin:6px 0 4px 0;line-height:1.25;}"
                + ".cv-sidebar h2{font-size:14pt;font-weight:normal;color:#222;margin:14px 0 6px 0;padding:0 0 3px 6px;border-bottom:1px solid #8a8a8a;}"
                + ".cv-sidebar .ci{font-size:8.5pt;margin:5px 0 5px 4px;color:#333;}"
                + ".cv-sidebar .ci-label{display:inline-block;width:14px;font-weight:bold;color:#555;}"
                + ".cv-sidebar .edu{margin:0 0 8px 0;}"
                + ".cv-sidebar .pill{display:inline-block;background-color:#f3d3cc;padding:1px 9px;border-radius:3px;font-size:8pt;margin:0 0 3px 4px;}"
                + ".cv-sidebar .edu-inst{font-size:10.5pt;line-height:1.2;}"
                + ".cv-sidebar .edu-q, .cv-sidebar .edu-x{font-size:8.5pt;}"
                + ".cv-sidebar table.skills{width:100%;border-collapse:collapse;table-layout:fixed;}"
                + ".cv-sidebar table.skills td{vertical-align:top;font-size:8pt;padding:0 4px 6px 0;line-height:1.3;}"
                + ".cv-sidebar .sg{font-weight:bold;font-size:7.5pt;}"
                + ".cv-sidebar .lang{font-size:9.5pt;margin:4px 0 6px 8px;color:#333;}"
                + ".cv-sidebar .about{font-size:8.5pt;color:#444;}"
                + ".cv-sidebar .sb-right .entry{font-size:9.5pt;}";
        }

        String single = common
                + ".cv h1{margin:0;}"
                + ".cv .headline{margin:2px 0 0 0;}"
                + ".cv .contact{font-size:9.5pt;color:#555;margin:4px 0 10px 0;}"
                + ".cv h2{font-size:12pt;margin:14px 0 5px 0;}"
                + ".cv .skill-line b{font-weight:bold;}";
        switch (template) {
            case "MODERN":
                return single
                    + ".cv-modern{font-family:Helvetica, Arial, sans-serif;font-size:10.5pt;}"
                    + ".cv-modern .cv-head{background-color:#1e3a8a;color:#ffffff;padding:12px 14px;}"
                    + ".cv-modern .cv-head h1{font-size:20pt;color:#ffffff;}"
                    + ".cv-modern .cv-head .headline{color:#dbe4ff;}"
                    + ".cv-modern .cv-head .contact{color:#dbe4ff;margin-bottom:0;}"
                    + ".cv-modern h2{color:#1e3a8a;border-left:4px solid #1e3a8a;padding-left:6px;}";
            case "PROFESSIONAL":
                return single
                    + ".cv-professional{font-family:'Times New Roman', Times, serif;font-size:11pt;}"
                    + ".cv-professional h1{font-size:20pt;color:#0f3d3e;letter-spacing:1px;}"
                    + ".cv-professional .headline{color:#0f3d3e;}"
                    + ".cv-professional h2{text-transform:uppercase;color:#0f3d3e;border-bottom:2px solid #c9a227;padding-bottom:2px;}";
            default: // CLASSIC
                return single
                    + ".cv-classic{font-family:'Times New Roman', Times, serif;font-size:11pt;}"
                    + ".cv-classic h1{font-size:22pt;text-align:center;}"
                    + ".cv-classic .headline{text-align:center;}"
                    + ".cv-classic .contact{text-align:center;}"
                    + ".cv-classic h2{text-transform:uppercase;border-bottom:1px solid #333;padding-bottom:2px;}";
        }
    }

    // =====================================================================
    // HTML
    // =====================================================================

    public static String body(BuiltResume r) {
        return "SIDEBAR".equals(templateOf(r)) ? sidebarBody(r) : singleColumnBody(r);
    }

    /** Complete A4 document for the PDF. */
    public static String fullDocument(BuiltResume r) {
        String t = templateOf(r);
        String page = "SIDEBAR".equals(t)
                ? "@page{size:A4;margin:0;}body{margin:0;}"
                  // grey strip behind the sidebar so it reaches the bottom of every page
                  + ".sb-bg{position:fixed;left:0;top:0;width:36%;height:100%;background-color:" + SIDEBAR_GREY + ";z-index:-1;}"
                  + ".cv-sidebar{position:relative;z-index:1;}"
                : "@page{size:A4;margin:18mm;}body{margin:0;}";
        String bg = "SIDEBAR".equals(t) ? "<div class=\"sb-bg\"></div>" : "";
        String after = "SIDEBAR".equals(t) ? ".cv-sidebar td.sb-left{background-color:transparent;}" : "";
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/><style>" + page + css(t) + after
             + "</style></head><body>" + bg + body(r) + "</body></html>";
    }

    // ---------- SIDEBAR template (two columns with photo) ----------

    private static String sidebarBody(BuiltResume r) {
        StringBuilder sb = new StringBuilder("<div class=\"cv cv-sidebar\"><table class=\"sb\"><tr>");

        // ----- left column -----
        sb.append("<td class=\"sb-left\">");
        if (r.isHasPhoto()) {
            sb.append("<img class=\"photo\" src=\"data:image/png;base64,")
              .append(Base64.getEncoder().encodeToString(r.getPhoto())).append("\" alt=\"Photo\"/>");
        }
        if (notBlank(r.getPhone()) || notBlank(r.getEmail()) || notBlank(r.getAddress())) {
            sb.append("<h2>Contact</h2>");
            contactLine(sb, "&#8226;", r.getPhone());
            contactLine(sb, "&#8226;", r.getEmail());
            contactLine(sb, "&#8226;", r.getAddress());
        }
        List<String[]> edu = education(r.getEducation());
        if (!edu.isEmpty()) {
            sb.append("<h2>Education</h2>");
            for (String[] e : edu) {
                sb.append("<div class=\"edu\">");
                if (notBlank(e[0])) sb.append("<span class=\"pill\">").append(esc(e[0])).append("</span>");
                sb.append("<div class=\"edu-inst\">").append(esc(e[1])).append("</div>");
                if (notBlank(e[2])) sb.append("<div class=\"edu-q\">").append(esc(e[2])).append("</div>");
                if (notBlank(e[3])) sb.append("<div class=\"edu-x\">").append(esc(e[3])).append("</div>");
                sb.append("</div>");
            }
        }
        List<String[]> groups = skillGroups(r.getSkills());
        if (!groups.isEmpty()) {
            sb.append("<h2>Technical Skills</h2><table class=\"skills\">");
            for (int i = 0; i < groups.size(); i += 2) {
                sb.append("<tr>");
                for (int j = i; j < i + 2; j++) {
                    sb.append("<td>");
                    if (j < groups.size()) {
                        String[] g = groups.get(j);
                        if (notBlank(g[0])) sb.append("<div class=\"sg\">").append(esc(g[0])).append("</div>");
                        for (String item : g[1].split(",")) {
                            if (notBlank(item)) sb.append(esc(item.trim())).append("<br/>");
                        }
                    }
                    sb.append("</td>");
                }
                sb.append("</tr>");
            }
            sb.append("</table>");
        }
        List<String> langs = lines(r.getLanguages());
        if (!langs.isEmpty()) {
            sb.append("<h2>Language</h2>");
            for (String l : langs) sb.append("<div class=\"lang\">").append(esc(l)).append("</div>");
        }
        sb.append("</td>");

        // ----- right column -----
        sb.append("<td class=\"sb-right\">");
        sb.append("<h1>").append(esc(r.getFullName())).append("</h1>");
        if (notBlank(r.getHeadline())) sb.append("<div class=\"headline\">").append(esc(r.getHeadline())).append("</div>");
        if (notBlank(r.getSummary())) {
            sb.append("<h2>About Me</h2><div class=\"about\">").append(esc(r.getSummary().trim())).append("</div>");
        }
        entries(sb, "Academic Projects", r.getProjects());
        entries(sb, "Work Experience", r.getExperience());
        bullets(sb, "Achievements", r.getAchievements());
        sb.append("</td></tr></table></div>");
        return sb.toString();
    }

    private static void contactLine(StringBuilder sb, String label, String value) {
        if (notBlank(value)) {
            sb.append("<div class=\"ci\"><span class=\"ci-label\">").append(label).append("</span>")
              .append(esc(value.trim())).append("</div>");
        }
    }

    // ---------- CLASSIC / MODERN / PROFESSIONAL (one column) ----------

    private static String singleColumnBody(BuiltResume r) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"cv cv-").append(templateOf(r).toLowerCase()).append("\">");
        sb.append("<div class=\"cv-head\"><h1>").append(esc(r.getFullName())).append("</h1>");
        if (notBlank(r.getHeadline())) sb.append("<div class=\"headline\">").append(esc(r.getHeadline())).append("</div>");
        StringBuilder contact = new StringBuilder();
        for (String c : new String[]{r.getEmail(), r.getPhone(), r.getAddress()}) {
            if (notBlank(c)) {
                if (contact.length() > 0) contact.append(" | ");
                contact.append(esc(c.trim()));
            }
        }
        sb.append("<div class=\"contact\">").append(contact).append("</div></div>");

        if (notBlank(r.getSummary())) sb.append("<h2>About Me</h2><p>").append(esc(r.getSummary().trim())).append("</p>");

        List<String[]> edu = education(r.getEducation());
        if (!edu.isEmpty()) {
            sb.append("<h2>Education</h2>");
            for (String[] e : edu) {
                sb.append("<div class=\"entry\"><div class=\"entry-title\">").append(esc(e[1])).append("</div>");
                StringBuilder sub = new StringBuilder();
                if (notBlank(e[2])) sub.append(esc(e[2]));
                if (notBlank(e[0])) sub.append(sub.length() > 0 ? " | " : "").append(esc(e[0]));
                if (sub.length() > 0) sb.append("<div class=\"entry-sub\">").append(sub).append("</div>");
                if (notBlank(e[3])) sb.append("<div>").append(esc(e[3])).append("</div>");
                sb.append("</div>");
            }
        }
        List<String[]> groups = skillGroups(r.getSkills());
        if (!groups.isEmpty()) {
            sb.append("<h2>Skills</h2>");
            for (String[] g : groups) {
                sb.append("<p class=\"skill-line\">");
                if (notBlank(g[0])) sb.append("<b>").append(esc(g[0])).append(":</b> ");
                sb.append(esc(g[1])).append("</p>");
            }
        }
        entries(sb, "Academic Projects", r.getProjects());
        entries(sb, "Work Experience", r.getExperience());
        bullets(sb, "Achievements", r.getAchievements());
        List<String> langs = lines(r.getLanguages());
        if (!langs.isEmpty()) sb.append("<h2>Languages</h2><p>").append(esc(String.join(", ", langs))).append("</p>");
        sb.append("</div>");
        return sb.toString();
    }

    // =====================================================================
    // Parsing the form text
    // =====================================================================

    /** Non-empty, trimmed lines. */
    private static List<String> lines(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        for (String l : text.split("\\r?\\n")) if (notBlank(l)) out.add(l.trim());
        return out;
    }

    /** Education, one per line: Years | Institution | Qualification | Extra. Returns {years, inst, qual, extra}. */
    private static List<String[]> education(String text) {
        List<String[]> out = new ArrayList<>();
        for (String l : lines(text)) {
            String[] p = l.split("\\|", -1);
            if (p.length == 1) out.add(new String[]{"", p[0].trim(), "", ""});
            else out.add(new String[]{p[0].trim(), at(p, 1), at(p, 2), at(p, 3)});
        }
        return out;
    }

    /** Skills, one group per line: Group: item, item. Returns {group, items}. */
    private static List<String[]> skillGroups(String text) {
        List<String[]> out = new ArrayList<>();
        for (String l : lines(text)) {
            int c = l.indexOf(':');
            if (c > 0) out.add(new String[]{l.substring(0, c).trim(), l.substring(c + 1).trim()});
            else out.add(new String[]{"", l});
        }
        return out;
    }

    /** Entries separated by a blank line: line 1 = title, line 2 = date or technologies, the rest = bullets. */
    private static void entries(StringBuilder sb, String title, String text) {
        if (!notBlank(text)) return;
        sb.append("<h2>").append(title).append("</h2>");
        for (String block : text.trim().split("\\r?\\n\\s*\\r?\\n")) {
            List<String> ls = lines(block);
            if (ls.isEmpty()) continue;
            sb.append("<div class=\"entry\"><div class=\"entry-title\">").append(esc(ls.get(0))).append("</div>");
            if (ls.size() > 1) sb.append("<div class=\"entry-sub\">").append(esc(ls.get(1))).append("</div>");
            if (ls.size() > 2) {
                sb.append("<ul>");
                for (int i = 2; i < ls.size(); i++) sb.append("<li>").append(esc(stripBullet(ls.get(i)))).append("</li>");
                sb.append("</ul>");
            }
            sb.append("</div>");
        }
    }

    private static void bullets(StringBuilder sb, String title, String text) {
        List<String> ls = lines(text);
        if (ls.isEmpty()) return;
        sb.append("<h2>").append(title).append("</h2><ul>");
        for (String l : ls) sb.append("<li>").append(esc(stripBullet(l))).append("</li>");
        sb.append("</ul>");
    }

    private static String stripBullet(String s) {
        return s.replaceFirst("^[-*\u2022]\\s*", "");
    }

    private static String at(String[] p, int i) {
        return i < p.length ? p[i].trim() : "";
    }

    private static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
