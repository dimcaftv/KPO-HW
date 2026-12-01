package ftv.analyze.controller;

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

    @Operation(summary = "Analyze artifact and save build report")
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public BuildReportDto create(@RequestParam String submissionId) {
        // TODO: fetch artifact from store (GET /api/artifacts/{id}), run checks, save report
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }

    @Operation(summary = "Get all build reports and summary for an assignment")
    @GetMapping("/assignment/{assignmentId}")
    public AssignmentReportsDto getAssignmentReports(@PathVariable String assignmentId) {
        // TODO: load reports by assignment, compute passed/failed
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }
}
