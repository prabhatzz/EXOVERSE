package com.exoverse.seed;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.seed.ExperienceBundle.Experience;
import com.exoverse.seed.SeedBundle.Approval;
import com.exoverse.seed.SeedBundleReader.Fields;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads an experience bundle directory (one file, {@code experiences.json}) into an
 * {@link ExperienceBundle}. It is as strict as {@link SeedBundleReader}, whose parsing it reuses:
 * an unknown field, a duplicate JSON key, a missing or blank required field and an unknown
 * {@code evidenceLabel} are all errors, and nothing is defaulted.
 */
public final class ExperienceBundleReader {

    public static final String EXPERIENCES_FILE = "experiences.json";

    private ExperienceBundleReader() {
    }

    public static ExperienceBundle read(Path directory) {
        byte[] bytes = SeedBundleReader.bytes(directory.resolve(EXPERIENCES_FILE));
        Fields root = Fields.of(SeedBundleReader.parse(bytes, EXPERIENCES_FILE), EXPERIENCES_FILE);
        int version = root.requiredInteger("bundleVersion");
        Fields approvalFields = root.object("approval");
        Approval approval = new Approval(approvalFields.string("reference"), approvalFields.date("date", true));
        approvalFields.done();
        List<Experience> experiences = root.objects("experiences").stream()
                .map(ExperienceBundleReader::experience).toList();
        root.done();
        return new ExperienceBundle(version, SeedBundleReader.checksum(bytes), approval, experiences);
    }

    private static Experience experience(Fields f) {
        Experience experience = new Experience(f.string("slug"), f.string("title"), f.string("experienceType"),
                f.enumValue("evidenceLabel", EvidenceLabel.class), f.string("description"), f.strings("topics"));
        f.done();
        return experience;
    }
}
