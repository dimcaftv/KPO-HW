package ftv.analyze.service;

import ftv.analyze.analysis.AnalysisResult;
import ftv.analyze.analysis.ProjectAnalyzer;
import ftv.analyze.client.StoreClient;
import ftv.analyze.storage.ReportStore;
import ftv.common.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ReportService {

    private final StoreClient storeClient;
    private final ProjectAnalyzer analyzer;
    private final ReportStore reportStore;

    public ReportService(StoreClient storeClient, ProjectAnalyzer analyzer, ReportStore reportStore) {
        this.storeClient = storeClient;
        this.analyzer = analyzer;
        this.reportStore = reportStore;
    }

    public BuildReportDto create(String submissionId) {
        Optional<BuildReportDto> existing = reportStore.findBySubmission(submissionId);
        if (existing.isPresent()) {
            return existing.get();
        }

        SubmissionDto submission = storeClient.getSubmission(submissionId);
        Optional<byte[]> artifact = storeClient.getArtifact(submission.artifactId());

        BuildReportDto report;
        if (artifact.isEmpty()) {
            report = new BuildReportDto(
                    UUID.randomUUID().toString(),
                    submissionId,
                    submission.studentId(),
                    submission.assignmentId(),
                    BuildStatus.ERROR,
                    List.of(new CheckResultDto("artifact", false,
                            "artifact not found: " + submission.artifactId())));
        } else {
            AnalysisResult result = analyzer.analyze(artifact.get());
            report = new BuildReportDto(
                    UUID.randomUUID().toString(),
                    submissionId,
                    submission.studentId(),
                    submission.assignmentId(),
                    result.status(),
                    result.checks());
        }
        return reportStore.save(report);
    }

    public AssignmentReportsDto getAssignmentReports(String assignmentId) {
        List<BuildReportDto> reports = reportStore.findByAssignment(assignmentId);
        long passed = reports.stream()
                .filter(report -> report.status() == BuildStatus.PASSED)
                .count();
        double passedRatio = reports.isEmpty() ? 0.0 : (double) passed / reports.size();
        return new AssignmentReportsDto(
                assignmentId,
                new AssignmentReportsMetadataDto(reports.size(), passedRatio),
                reports);
    }
}
