package ftv.analyze.controller;

import ftv.analyze.service.ReportService;
import ftv.common.dto.AssignmentReportsDto;
import ftv.common.dto.BuildReportDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Analyze: reports")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Compile a C submission and save build report")
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public BuildReportDto create(@RequestParam("submissionId") String submissionId) {
        if (submissionId == null || submissionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "submissionId must not be blank");
        }
        return reportService.create(submissionId);
    }

    @Operation(summary = "Get all build reports and summary for an assignment")
    @GetMapping("/assignment/{assignmentId}")
    public AssignmentReportsDto getAssignmentReports(@PathVariable("assignmentId") String assignmentId) {
        return reportService.getAssignmentReports(assignmentId);
    }
}
