package ftv.gateway.service;

import ftv.common.dto.BuildReportDto;
import ftv.common.dto.SubmissionDto;
import ftv.gateway.client.AnalyzeClient;
import ftv.gateway.client.StoreClient;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubmissionService {

    private final StoreClient storeClient;
    private final AnalyzeClient analyzeClient;

    public SubmissionService(StoreClient storeClient, AnalyzeClient analyzeClient) {
        this.storeClient = storeClient;
        this.analyzeClient = analyzeClient;
    }

    public BuildReportDto submit(String studentId, String assignmentId, MultipartFile file) {
        SubmissionDto submission = storeClient.save(studentId, assignmentId, file);
        try {
            return analyzeClient.createReport(submission.id());
        } catch (ResponseStatusException e) {
            throw new ResponseStatusException(e.getStatusCode(),
                    "submission " + submission.id() + " saved, but analysis failed: " + e.getReason(), e);
        }
    }
}
