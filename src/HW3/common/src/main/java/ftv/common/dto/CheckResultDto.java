package ftv.common.dto;

public record CheckResultDto(
        String name,
        boolean passed,
        String details
) {
}
