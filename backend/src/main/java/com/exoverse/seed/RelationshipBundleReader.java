package com.exoverse.seed;

import com.exoverse.seed.RelationshipBundle.Relationship;
import com.exoverse.seed.RelationshipBundle.RelationshipType;
import com.exoverse.seed.SeedBundle.Approval;
import com.exoverse.seed.SeedBundleReader.Fields;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads a relationship bundle directory (one file, {@code relationships.json}) into a
 * {@link RelationshipBundle}. It is as strict as {@link SeedBundleReader}, whose parsing it
 * reuses: an unknown field, a duplicate JSON key, a missing or blank required field and a
 * missing explicit {@code displayPriority} are all errors, and nothing is defaulted.
 */
public final class RelationshipBundleReader {

    public static final String RELATIONSHIPS_FILE = "relationships.json";

    private RelationshipBundleReader() {
    }

    public static RelationshipBundle read(Path directory) {
        byte[] bytes = SeedBundleReader.bytes(directory.resolve(RELATIONSHIPS_FILE));
        Fields root = Fields.of(SeedBundleReader.parse(bytes, RELATIONSHIPS_FILE), RELATIONSHIPS_FILE);
        String version = root.string("bundleVersion");
        Fields approvalFields = root.object("approval");
        Approval approval = new Approval(approvalFields.string("reference"), approvalFields.date("date", true));
        approvalFields.done();
        List<RelationshipType> types = root.objects("relationshipTypes").stream()
                .map(RelationshipBundleReader::type).toList();
        List<Relationship> relationships = root.objects("relationships").stream()
                .map(RelationshipBundleReader::relationship).toList();
        root.done();
        return new RelationshipBundle(version, SeedBundleReader.checksum(bytes), approval, types, relationships);
    }

    private static RelationshipType type(Fields f) {
        RelationshipType type = new RelationshipType(f.string("code"), f.string("label"), f.string("inverseLabel"));
        f.done();
        return type;
    }

    private static Relationship relationship(Fields f) {
        Relationship relationship = new Relationship(f.string("sourceTopic"), f.string("targetTopic"),
                f.string("type"), f.string("explanation"), f.requiredInteger("displayPriority"),
                f.string("sourceIdentity"));
        f.done();
        return relationship;
    }
}
