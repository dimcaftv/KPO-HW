package ftv.gateway.controller;

import ftv.common.dto.AssignmentReportsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Assignments")
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    @Operation(summary = "Get all build reports and summary for an assignment")
    @GetMapping("/{assignmentId}/reports")
    public AssignmentReportsDto getAssignmentReports(@PathVariable String assignmentId) {
        // TODO: analyze (GET /api/reports/assignment/{assignmentId})
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }
}
