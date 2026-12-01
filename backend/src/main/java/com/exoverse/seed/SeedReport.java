package com.exoverse.seed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a seed run did (or, for a dry run, would do), per table. Contains no credentials.
 */
public final class SeedReport {

    private final boolean applied;
    private final String bundleVersion;
    private final String checksum;
    private final Map<String, int[]> counts = new LinkedHashMap<>();
    private final List<String> notes = new ArrayList<>();

    SeedReport(boolean applied, String bundleVersion, String checksum) {
        this.applied = applied;
        this.bundleVersion = bundleVersion;
        this.checksum = checksum;
    }

    void count(String table, boolean inserted) {
        counts.computeIfAbsent(table, t -> new int[2])[inserted ? 0 : 1]++;
    }

    void note(String note) {
        notes.add(note);
    }

    /** True when the changes were committed; false for a dry run. */
    public boolean applied() {
        return applied;
    }

    /** Rows inserted (apply) or that would be inserted (dry run), over all tables. */
    public int inserted() {
        return counts.values().stream().mapToInt(c -> c[0]).sum();
    }

    /** Rows that already existed with identical content and were left alone. */
    public int unchanged() {
        return counts.values().stream().mapToInt(c -> c[1]).sum();
    }

    public int inserted(String table) {
        return counts.getOrDefault(table, new int[2])[0];
    }

    public int unchanged(String table) {
        return counts.getOrDefault(table, new int[2])[1];
    }

    public List<String> notes() {
        return List.copyOf(notes);
    }

    public String format() {
        StringBuilder out = new StringBuilder();
        out.append(applied ? "APPLIED" : "DRY RUN (nothing was written)").append('\n');
        out.append("bundle version ").append(bundleVersion).append(", checksum ").append(checksum).append('\n');
        counts.forEach((table, c) -> out.append(String.format("  %-22s %s %d, unchanged %d%n", table,
                applied ? "inserted" : "to insert", c[0], c[1])));
        out.append(String.format("  %-22s %s %d, unchanged %d%n", "TOTAL", applied ? "inserted" : "to insert",
                inserted(), unchanged()));
        if (!applied) {
            out.append("  Post-insert checks run only when applying.\n");
        }
        notes.forEach(note -> out.append("  ").append(note).append('\n'));
        return out.toString();
    }
}
