package ftv.common.dto;

import java.util.List;

public record AssignmentReportsDto(
        String assignmentId,
        AssignmentReportsMetadataDto metadata,
        List<BuildReportDto> reports
) {
}
