package com.exoverse.topics.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * The stable identity of a scientific source: a DOI, else an arXiv id, else a canonical URL.
 *
 * <p>The identity feeds the measurement hash, so it must be the same in every environment.
 * That is why it is built only from natural identifiers, never from a database id and never
 * from a display label such as "Agol et al. 2021". A malformed identifier is rejected rather
 * than skipped, so a data error cannot silently switch a source to a different identity.
 *
 * <p>Changing the identity rules, or a source gaining a higher-priority identifier after its
 * measurements were hashed, changes the hash. That must be a deliberate, versioned re-hash.
 */
public final class SourceIdentity {

    private static final Pattern DOI_PREFIX =
            Pattern.compile("^(?:https?://(?:dx\\.)?doi\\.org/|doi:)", Pattern.CASE_INSENSITIVE);
    private static final Pattern DOI = Pattern.compile("^10\\.\\d{4,9}/\\S+$");

    private static final Pattern ARXIV_PREFIX = Pattern.compile("^arxiv:", Pattern.CASE_INSENSITIVE);
    private static final Pattern ARXIV_VERSION = Pattern.compile("v\\d+$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ARXIV_NEW = Pattern.compile("^\\d{4}\\.\\d{4,5}$");
    private static final Pattern ARXIV_OLD = Pattern.compile("^[a-z]+(?:-[a-z]+)*(?:\\.[a-z]{2})?/\\d{7}$");

    private final String value;

    private SourceIdentity(String value) {
        this.value = value;
    }

    /**
     * Picks the identity in priority order DOI, arXiv id, URL. Blank arguments count as absent.
     * The first non-blank one is validated and used.
     *
     * @throws UnidentifiableSourceException if all are absent, or the chosen one is malformed
     */
    public static SourceIdentity of(String doi, String arxivId, String url) {
        if (!isBlank(doi)) {
            return new SourceIdentity("doi:" + normaliseDoi(doi));
        }
        if (!isBlank(arxivId)) {
            return new SourceIdentity("arxiv:" + normaliseArxiv(arxivId));
        }
        if (!isBlank(url)) {
            return new SourceIdentity("url:" + normaliseUrl(url));
        }
        throw new UnidentifiableSourceException("A source needs a DOI, an arXiv id or a URL to have an identity");
    }

    /** The identity as it enters the hash, for example {@code doi:10.3847/psj/abd022}. */
    public String value() {
        return value;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String normaliseDoi(String raw) {
        String doi = DOI_PREFIX.matcher(raw.trim()).replaceFirst("").toLowerCase(Locale.ROOT);
        if (!DOI.matcher(doi).matches()) {
            throw new UnidentifiableSourceException("Malformed DOI: " + raw);
        }
        return doi;
    }

    private static String normaliseArxiv(String raw) {
        String id = ARXIV_PREFIX.matcher(raw.trim()).replaceFirst("");
        id = ARXIV_VERSION.matcher(id).replaceFirst("").toLowerCase(Locale.ROOT);
        if (!ARXIV_NEW.matcher(id).matches() && !ARXIV_OLD.matcher(id).matches()) {
            throw new UnidentifiableSourceException("Malformed arXiv id: " + raw);
        }
        return id;
    }

    private static String normaliseUrl(String raw) {
        URI uri;
        try {
            uri = new URI(raw.trim().replace(" ", "%20"));
        } catch (URISyntaxException e) {
            throw new UnidentifiableSourceException("Malformed URL: " + raw);
        }
        String scheme = uri.getScheme() == null ? null : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            throw new UnidentifiableSourceException("Source URL must be absolute http or https: " + raw);
        }
        if (uri.getHost() == null || uri.getUserInfo() != null) {
            throw new UnidentifiableSourceException("Source URL needs a host and no credentials: " + raw);
        }
        int port = uri.getPort();
        boolean defaultPort = port == -1 || ("http".equals(scheme) && port == 80)
                || ("https".equals(scheme) && port == 443);
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        if (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return scheme + "://" + uri.getHost().toLowerCase(Locale.ROOT) + (defaultPort ? "" : ":" + port) + path
                + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SourceIdentity that && value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
