package ftv.gateway.controller;

import ftv.common.dto.BuildReportDto;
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

    @Operation(summary = "Save artifact, run analysis and return submission with build report")
    @PostMapping(path = "/submit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public BuildReportDto submit(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestPart("file") MultipartFile file
    ) {
        // TODO: store (POST /api/submissions/save) -> analyze (POST /api/reports/create) -> BuildReportDto
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }
}
