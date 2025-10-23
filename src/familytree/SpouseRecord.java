package familytree;

import java.util.Objects;

final class SpouseRecord {
    final String spouseId;
    final int marriageYear;
    final Integer divorceYear; // nullable

    SpouseRecord(String spouseId, int marriageYear, Integer divorceYear) {
        this.spouseId = Objects.requireNonNull(spouseId);
        this.marriageYear = marriageYear;
        this.divorceYear = divorceYear;
    }

    boolean activeInYear(int year) {
        return year >= marriageYear && (divorceYear == null || year <= divorceYear);
    }
}