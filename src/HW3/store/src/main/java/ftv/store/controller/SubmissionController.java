package ftv.store.controller;

import ftv.common.dto.SubmissionDto;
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

    @Operation(summary = "Save artifact and record submission")
    @PostMapping(path = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionDto save(
            @RequestParam("studentId") String studentId,
            @RequestParam("assignmentId") String assignmentId,
            @RequestPart("file") MultipartFile file
    ) {
        // TODO: persist file and submission record
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }

    @Operation(summary = "Get submission by id")
    @GetMapping("/{submissionId}")
    public SubmissionDto get(@PathVariable String submissionId) {
        // TODO: load submission record
        throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
    }
}
