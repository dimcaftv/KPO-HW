package ftv.analyze.analysis;

public class AnalysisException extends RuntimeException {

    private final String checkName;

    public AnalysisException(String checkName, String message) {
        super(message);
        this.checkName = checkName;
    }

    public String checkName() {
        return checkName;
    }
}
