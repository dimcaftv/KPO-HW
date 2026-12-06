package ftv.common.dto;

import java.time.Instant;

public record SubmissionDto(
        String id,
        String studentId,
        String assignmentId,
        String artifactId,
        Instant createdAt
) {
}
