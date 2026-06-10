package jobstarter.service;

import jobstarter.model.Application;
import jobstarter.model.ApplicationStatus;
import jobstarter.repository.ApplicationRepository;
import jobstarter.repository.JobRepository;
import jobstarter.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobRepository jobRepository,
            UserRepository userRepository) {

        this.applicationRepository = applicationRepository;
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<Application> getApplicationsByUser(int userId) {
        return applicationRepository.findByUserId(userId);
    }

    public List<Application> getApplicationsByJob(int jobId) {
        return applicationRepository.findAll().stream()
                .filter(a -> a.getJobId() == jobId)
                .toList();
    }

    public Application getApplicationById(int id) {
        return applicationRepository.findById(id);
    }

    public Application applyForJob(int userId,
                                   int jobId,
                                   String coverLetter) {

        boolean alreadyApplied =
                applicationRepository.findAll().stream()
                        .anyMatch(a ->
                                a.getUserId() == userId
                                && a.getJobId() == jobId);

        if (alreadyApplied) {
            throw new IllegalStateException(
                    "You have already applied to this job.");
        }

        Application app = new Application(
                0,
                userId,
                jobId,
                coverLetter
        );

        app.setStatus(ApplicationStatus.PENDING);
        app.setCoverLetter(coverLetter);

        return applicationRepository.save(app);
    }

    public Application scheduleInterview(
            int applicationId,
            String interviewDate,
            String notes) {

        Application app =
                applicationRepository.findById(applicationId);

        if (app == null) {
            throw new IllegalArgumentException(
                    "Application not found: " + applicationId);
        }

        app.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        app.setInterviewDate(interviewDate);
        app.setInterviewNotes(notes);

        return applicationRepository.save(app);
    }

    public Application acceptApplication(int applicationId) {

        Application app =
                applicationRepository.findById(applicationId);

        if (app == null) {
            throw new IllegalArgumentException(
                    "Application not found: " + applicationId);
        }

        app.setStatus(ApplicationStatus.ACCEPTED);

        return applicationRepository.save(app);
    }

    public Application rejectApplication(
            int applicationId,
            String reason) {

        Application app =
                applicationRepository.findById(applicationId);

        if (app == null) {
            throw new IllegalArgumentException(
                    "Application not found: " + applicationId);
        }

        app.setStatus(ApplicationStatus.REJECTED);
        app.setRejectionReason(reason);

        return applicationRepository.save(app);
    }

    public Application withdrawApplication(int applicationId) {

        Application app =
                applicationRepository.findById(applicationId);

        if (app == null) {
            throw new IllegalArgumentException(
                    "Application not found: " + applicationId);
        }

        app.setStatus(ApplicationStatus.WITHDRAWN);

        return applicationRepository.save(app);
    }

    public Map<String, Long> getStatusCounts() {

        return applicationRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Application::getStatus,
                        Collectors.counting()));
    }

    public String getJobHistorySummary(int userId) {

        List<Application> apps =
                getApplicationsByUser(userId);

        long accepted =
                apps.stream()
                        .filter(a -> a.getStatus().equals("accepted"))
                        .count();

        long rejected =
                apps.stream()
                        .filter(a -> a.getStatus().equals("rejected"))
                        .count();

        long pending =
                apps.stream()
                        .filter(a ->
                                a.getStatus().equals("pending")
                                || a.getStatus().equals("interview_scheduled"))
                        .count();

        return String.format(
                "Total: %d | Accepted: %d | Rejected: %d | In Progress: %d",
                apps.size(),
                accepted,
                rejected,
                pending
        );
    }
}