package ftv.analyze.analysis.analyzers;

import ftv.analyze.analysis.AnalysisException;
import ftv.analyze.analysis.BuildCheck;
import ftv.analyze.analysis.ProjectAnalyzer;
import ftv.analyze.analysis.checks.CompileCheck;
import ftv.analyze.analysis.checks.SourceCheck;
import ftv.analyze.models.AnalysisResult;
import ftv.common.dto.BuildStatus;
import ftv.common.dto.CheckResultDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CProjectAnalyzer implements ProjectAnalyzer {

    private final List<BuildCheck> checks;

    public CProjectAnalyzer(SourceCheck sourceCheck, CompileCheck compileCheck) {
        this.checks = List.of(sourceCheck, compileCheck);
    }

    @Override
    public AnalysisResult analyze(byte[] source) {
        List<CheckResultDto> results = new ArrayList<>();
        for (BuildCheck check : checks) {
            CheckResultDto result;
            try {
                result = check.run(source);
            } catch (AnalysisException e) {
                results.add(new CheckResultDto(check.name(), false, e.getMessage()));
                return new AnalysisResult(BuildStatus.ERROR, results);
            }
            results.add(result);
            if (!result.passed()) {
                return new AnalysisResult(BuildStatus.FAILED, results);
            }
        }
        return new AnalysisResult(BuildStatus.PASSED, results);
    }
}
