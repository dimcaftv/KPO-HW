package ftv.analyze.analysis;

import ftv.analyze.analysis.checks.CompileCheck;
import ftv.analyze.analysis.checks.SourceCheck;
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
        try {
            for (BuildCheck check : checks) {
                CheckResultDto result = check.run(source);
                results.add(result);
                if (!result.passed()) {
                    return new AnalysisResult(BuildStatus.FAILED, List.copyOf(results));
                }
            }
            return new AnalysisResult(BuildStatus.PASSED, List.copyOf(results));
        } catch (AnalysisException e) {
            results.add(new CheckResultDto(e.checkName(), false, e.getMessage()));
            return new AnalysisResult(BuildStatus.ERROR, List.copyOf(results));
        }
    }
}
