package ftv.gateway.controller;

import ftv.common.dto.BuildReportDto;
import ftv.gateway.service.SubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Submissions")
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @Operation(summary = "Save artifact, run analysis and return build report")
    @PostMapping(path = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BuildReportDto submit(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestPart("file") MultipartFile file
    ) {
        if (studentId.isBlank() || assignmentId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "studentId and assignmentId must not be blank");
        }
        return submissionService.submit(studentId.strip(), assignmentId.strip(), file);
    }
}
