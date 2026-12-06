package ftv.analyze.models;

import ftv.common.dto.BuildReportDto;

import java.util.ArrayList;
import java.util.List;

public class ReportsList {

    private final List<BuildReportDto> reports;

    public ReportsList() {
        this.reports = new ArrayList<>();
    }

    public ReportsList(List<BuildReportDto> reports) {
        this.reports = reports;
    }

    public void addReport(BuildReportDto report) {
        this.reports.add(report);
    }

    public List<BuildReportDto> getReports() {
        return List.copyOf(reports);
    }

    public List<BuildReportDto> findBySubmission(String submissionId) {
        return reports.stream().filter(report -> report.submissionId().equals(submissionId)).toList();
    }

    public List<BuildReportDto> findByAssignment(String assignmentId) {
        return reports.stream().filter(report -> report.assignmentId().equals(assignmentId)).toList();
    }
}
