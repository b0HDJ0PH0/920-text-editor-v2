package com.jecelyin.editor.v2.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CodeFormatter {

    public static String minify(String text) {
        if (text == null || text.isEmpty()) return "";
        Pattern p = Pattern.compile(
            "(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')" +
            "|(/\\*[\\s\\S]*?\\*/|<!--[\\s\\S]*?-->|(?<![:/])//[^\\r\\n]*)",
            Pattern.MULTILINE
        );
        Matcher m = p.matcher(text);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            if (m.group(1) != null) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1)));
            } else {
                m.appendReplacement(sb, " ");
            }
        }
        m.appendTail(sb);

        String noComments = sb.toString();
        Pattern strPat = Pattern.compile("(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*')");
        Matcher sm = strPat.matcher(noComments);
        StringBuilder out = new StringBuilder();
        int last = 0;
        while (sm.find()) {
            out.append(compactChunk(noComments.substring(last, sm.start())));
            out.append(sm.group(1).replaceAll("[\\r\\n]+", " "));
            last = sm.end();
        }
        out.append(compactChunk(noComments.substring(last)));
        return out.toString().trim();
    }

    private static String compactChunk(String s) {
        s = s.replaceAll("\\s+", " ");
        s = s.replaceAll("\\s*([\\{\\}\\(\\)\\[\\];,])\\s*", "$1");
        s = s.replaceAll(">\\s+<", "><");
        return s;
    }

    public static String beautify(String text, int tabSize) {
        if (text == null || text.isEmpty()) return "";
        String indentUnit = "";
        for (int i = 0; i < Math.max(2, tabSize); i++) indentUnit += " ";
        String trimmed = text.trim();
        if (trimmed.startsWith("<") && trimmed.endsWith(">")) {
            return beautifyXml(trimmed, indentUnit);
        }
        return beautifyCode(trimmed, indentUnit);
    }

    private static String beautifyXml(String xml, String indentUnit) {
        String flat = xml.replaceAll(">\\s+<", "><");
        StringBuilder out = new StringBuilder();
        int level = 0;
        int i = 0, len = flat.length();
        while (i < len) {
            if (flat.charAt(i) == '<') {
                int end = flat.indexOf('>', i);
                if (end == -1) { out.append(flat.substring(i)); break; }
                String tag = flat.substring(i, end + 1);
                boolean isClosing = tag.startsWith("</");
                boolean isSelfClosing = tag.endsWith("/>") || tag.startsWith("<?") || tag.startsWith("<!");
                if (isClosing) level = Math.max(0, level - 1);
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                appendIndent(out, level, indentUnit);
                out.append(tag);
                if (!isClosing && !isSelfClosing) {
                    int nextOpen = flat.indexOf('<', end + 1);
                    if (nextOpen > end + 1) {
                        String inner = flat.substring(end + 1, nextOpen).trim();
                        int nextClose = flat.indexOf('>', nextOpen);
                        if (nextClose != -1 && flat.substring(nextOpen, nextClose + 1).startsWith("</")) {
                            out.append(inner).append(flat.substring(nextOpen, nextClose + 1));
                            i = nextClose + 1;
                            continue;
                        }
                    }
                    level++;
                }
                i = end + 1;
            } else {
                int nextTag = flat.indexOf('<', i);
                String chunk = (nextTag == -1 ? flat.substring(i) : flat.substring(i, nextTag)).trim();
                if (!chunk.isEmpty()) {
                    if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                    appendIndent(out, level, indentUnit);
                    out.append(chunk);
                }
                if (nextTag == -1) break;
                i = nextTag;
            }
        }
        return out.toString().trim();
    }

    private static String beautifyCode(String text, String indentUnit) {
        StringBuilder out = new StringBuilder();
        int level = 0, parenDepth = 0;
        boolean inQuote = false, newLinePending = false;
        char quoteChar = 0;
        int len = text.length();

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            char prev = i > 0 ? text.charAt(i - 1) : 0;

            if (inQuote) {
                out.append(c);
                if (c == quoteChar && prev != '\\') inQuote = false;
                continue;
            }
            if (c == '"' || c == '\'') {
                if (newLinePending) { appendIndent(out, level, indentUnit); newLinePending = false; }
                inQuote = true;
                quoteChar = c;
                out.append(c);
                continue;
            }
            if (c == '(') parenDepth++;
            else if (c == ')') parenDepth = Math.max(0, parenDepth - 1);

            if (c == '\r' || c == '\n') {
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') {
                    out.append('\n');
                    newLinePending = true;
                }
                continue;
            }
            if (c == ' ' || c == '\t') {
                if (!newLinePending && out.length() > 0 && out.charAt(out.length() - 1) != ' ') out.append(' ');
                continue;
            }
            if (c == '}' || (c == ']' && parenDepth == 0 && i > 0 && text.charAt(i - 1) == '}')) {
                level = Math.max(0, level - 1);
                trimTrailingSpaces(out);
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                appendIndent(out, level, indentUnit);
                out.append(c);
                if (i + 1 < len && text.charAt(i + 1) != ';' && text.charAt(i + 1) != ',' && text.charAt(i + 1) != ')' && text.charAt(i + 1) != '}') {
                    out.append('\n');
                    newLinePending = true;
                } else {
                    newLinePending = false;
                }
                continue;
            }
            if (newLinePending) { appendIndent(out, level, indentUnit); newLinePending = false; }
            if (c == '{') {
                if (out.length() > 0 && out.charAt(out.length() - 1) != ' ' && out.charAt(out.length() - 1) != '\n') out.append(' ');
                out.append("{\n");
                level++;
                newLinePending = true;
            } else if (c == ';' && parenDepth == 0) {
                out.append(";\n");
                newLinePending = true;
            } else {
                out.append(c);
            }
        }
        return out.toString().trim();
    }

    private static void appendIndent(StringBuilder sb, int level, String unit) {
        for (int i = 0; i < level; i++) sb.append(unit);
    }

    private static void trimTrailingSpaces(StringBuilder sb) {
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') sb.deleteCharAt(sb.length() - 1);
    }
}
