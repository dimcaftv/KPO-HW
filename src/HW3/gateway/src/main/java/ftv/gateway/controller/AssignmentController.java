package ftv.gateway.controller;

import ftv.common.dto.AssignmentReportsDto;
import ftv.gateway.client.AnalyzeClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Assignments")
@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AnalyzeClient analyzeClient;

    public AssignmentController(AnalyzeClient analyzeClient) {
        this.analyzeClient = analyzeClient;
    }

    @Operation(summary = "Get all build reports and summary for an assignment")
    @GetMapping("/{assignmentId}/reports")
    public AssignmentReportsDto getAssignmentReports(@PathVariable String assignmentId) {
        return analyzeClient.getAssignmentReports(assignmentId);
    }
}
