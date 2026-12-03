package com.exoverse.topics.search.service;

/**
 * The single place where a raw search query becomes the normalized query. Validation, the
 * controller and the service all call {@link #normalize(String)}, so they cannot disagree.
 *
 * <p>Normalization strips leading and trailing characters that are either
 * {@link Character#isWhitespace(int)} or {@link Character#isSpaceChar(int)}. The second test is
 * needed because {@link String#strip()} leaves non-breaking spaces (U+00A0, U+2007, U+202F) intact.
 * Internal characters are never changed.
 */
public final class SearchQueryNormalizer {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 80;

    private SearchQueryNormalizer() {}

    public static String normalize(String value) {
        int len = value.length();
        int start = 0;
        while (start < len) {
            int cp = value.codePointAt(start);
            if (!isBlank(cp)) {
                break;
            }
            start += Character.charCount(cp);
        }
        int end = len;
        while (end > start) {
            int cp = value.codePointBefore(end);
            if (!isBlank(cp)) {
                break;
            }
            end -= Character.charCount(cp);
        }
        return (start == 0 && end == len) ? value : value.substring(start, end);
    }

    /** True when the normalized query length is within the 2..80 bounds (Blueprint v0.3 section 7). */
    public static boolean hasValidLength(String normalized) {
        return normalized.length() >= MIN_LENGTH && normalized.length() <= MAX_LENGTH;
    }

    private static boolean isBlank(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp);
    }
}
