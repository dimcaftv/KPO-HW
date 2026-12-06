package ftv.gateway.controller;

import ftv.gateway.client.AnalyzeClient;
import ftv.gateway.client.StoreClient;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/api-docs")
public class OpenApiDocsController {

    private final StoreClient storeClient;
    private final AnalyzeClient analyzeClient;

    public OpenApiDocsController(StoreClient storeClient, AnalyzeClient analyzeClient) {
        this.storeClient = storeClient;
        this.analyzeClient = analyzeClient;
    }

    @GetMapping(value = "/store", produces = MediaType.APPLICATION_JSON_VALUE)
    public String store() {
        return storeClient.openApiDocs();
    }

    @GetMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public String analyze() {
        return analyzeClient.openApiDocs();
    }
}
