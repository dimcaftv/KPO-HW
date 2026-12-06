package ftv.common.dto;

import java.util.List;

public record BuildReportDto(
        String id,
        String submissionId,
        String studentId,
        String assignmentId,
        BuildStatus status,
        List<CheckResultDto> checks
) {
}
