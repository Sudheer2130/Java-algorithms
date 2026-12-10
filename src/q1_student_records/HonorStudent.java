package q1_student_records;

/**
 * Honor student specialization demonstrating runtime polymorphism for GPA weighting
 * and standing evaluation.
 */
public class HonorStudent extends Student {

    private final double honorsBonus;

    public HonorStudent(String id, String name, double honorsBonus) {
        super(id, name);
        if (Double.isNaN(honorsBonus) || Double.isInfinite(honorsBonus) || honorsBonus < 0.0 || honorsBonus > 0.5) {
            throw new InvalidStudentRecordException("honorsBonus must be in [0.0, 0.5]");
        }
        this.honorsBonus = honorsBonus;
    }

    @Override
    public double calculateWeightedGpa() {
        if (getCourseGrades().isEmpty()) {
            return 0.0;
        }
        return Math.min(4.0, super.calculateWeightedGpa() + honorsBonus);
    }

    @Override
    public String getAcademicStanding() {
        if (getCourseGrades().isEmpty()) {
            return "HONORS_PENDING";
        }
        return calculateWeightedGpa() >= 3.7 ? "HONORS_DISTINCTION" : super.getAcademicStanding();
    }

    @Override
    public String getRole() {
        return "HONOR_STUDENT";
    }
}
