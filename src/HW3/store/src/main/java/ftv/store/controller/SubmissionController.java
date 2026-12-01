package ftv.store.controller;

import ftv.common.dto.SubmissionDto;
import ftv.store.storage.FileStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Store: submissions")
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final FileStore store;

    public SubmissionController(FileStore store) {
        this.store = store;
    }

    @Operation(summary = "Save artifact and record submission")
    @PostMapping(path = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionDto save(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestPart("file") MultipartFile file
    ) {
        if (studentId.isBlank() || assignmentId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "studentId and assignmentId must not be blank");
        }
        return store.save(studentId.strip(), assignmentId.strip(), file);
    }

    @Operation(summary = "Get submission by id")
    @GetMapping("/{submissionId}")
    public SubmissionDto get(@PathVariable String submissionId) {
        return store.findSubmission(submissionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Submission not found: " + submissionId));
    }
}
