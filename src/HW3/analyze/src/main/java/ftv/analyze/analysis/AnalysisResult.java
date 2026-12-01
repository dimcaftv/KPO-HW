package ftv.analyze.analysis;

import ftv.common.dto.BuildStatus;
import ftv.common.dto.CheckResultDto;

import java.util.List;

public record AnalysisResult(BuildStatus status, List<CheckResultDto> checks) {
}
