package ftv.analyze.analysis;

import ftv.analyze.models.AnalysisResult;

public interface ProjectAnalyzer {
    AnalysisResult analyze(byte[] source);
}
