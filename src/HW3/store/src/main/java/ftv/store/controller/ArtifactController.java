package ftv.store.controller;

import ftv.store.storage.FileStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Store: artifacts")
@RestController
@RequestMapping("/api/artifacts")
public class ArtifactController {

    private final FileStore store;

    public ArtifactController(FileStore store) {
        this.store = store;
    }

    @Operation(summary = "Download artifact bytes")
    @GetMapping("/{artifactId}")
    public ResponseEntity<Resource> download(@PathVariable String artifactId) {
        Resource artifact = store.findArtifact(artifactId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Artifact not found: " + artifactId));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(artifact);
    }
}
