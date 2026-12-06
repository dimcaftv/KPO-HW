package ftv.analyze.service;

import ftv.analyze.analysis.ProjectAnalyzer;
import ftv.analyze.client.StoreClient;
import ftv.analyze.models.AnalysisResult;
import ftv.analyze.models.ReportsList;
import ftv.analyze.repositories.ReportsRepository;
import ftv.common.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ReportService {

    private final StoreClient storeClient;
    private final ProjectAnalyzer analyzer;
    private final ReportsRepository reportsRepository;
    private final ReportsList reports;

    public ReportService(StoreClient storeClient, ProjectAnalyzer analyzer, ReportsRepository reportsRepository) {
        this.storeClient = storeClient;
        this.analyzer = analyzer;
        this.reportsRepository = reportsRepository;

        reports = reportsRepository.load();
    }

    public static BuildReportDto createReport(SubmissionDto submission, AnalysisResult analysisResult) {
        return new BuildReportDto(
                UUID.randomUUID().toString(),
                submission.id(),
                submission.studentId(),
                submission.assignmentId(),
                analysisResult.status(),
                analysisResult.checks()
        );
    }

    public BuildReportDto create(String submissionId) {
        SubmissionDto submission = storeClient.getSubmission(submissionId);
        Optional<byte[]> artifact = storeClient.getArtifact(submission.artifactId());

        AnalysisResult result = new AnalysisResult(BuildStatus.ERROR,
                List.of(new CheckResultDto("artifact", false, "artifact not found: " + submission.artifactId())));
        if (artifact.isPresent())
            result = analyzer.analyze(artifact.get());

        BuildReportDto report = createReport(submission, result);

        reports.addReport(report);
        reportsRepository.save(reports);

        return report;
    }

    public AssignmentReportsDto getAssignmentReports(String assignmentId) {
        List<BuildReportDto> assignmentReports = reports.findByAssignment(assignmentId);
        long passed = assignmentReports.stream()
                .filter(report -> report.status() == BuildStatus.PASSED)
                .count();
        double passedRatio = assignmentReports.isEmpty() ? 0.0 : (double) passed / assignmentReports.size();

        return new AssignmentReportsDto(
                assignmentId,
                new AssignmentReportsMetadataDto(assignmentReports.size(), passedRatio),
                assignmentReports);
    }
}
