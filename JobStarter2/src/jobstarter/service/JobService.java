package jobstarter.service;

import jobstarter.model.Job;
import jobstarter.model.User;
import jobstarter.repository.JobRepository;

import java.util.Arrays;
import java.util.List;

public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    /** Returns all job postings. */
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    /** Returns all open job postings. */
    public List<Job> getOpenJobs() {
        return jobRepository.findAll().stream()
                .filter(j -> j.getStatus().equalsIgnoreCase("open"))
                .toList();
    }

    /** Finds a job by its ID. */
    public Job getJobById(int id) {
        return jobRepository.findById(id);
    }

    /** Returns all jobs posted by a specific employer. */
    public List<Job> getJobsByEmployer(int employerId) {
        return jobRepository.findAll().stream()
                .filter(j -> j.getEmployerId() == employerId)
                .toList();
    }

    /** Creates a new job posting. */
    public Job createJob(Job job) {

        if (job.getTitle() == null || job.getTitle().isBlank()) {
            throw new IllegalArgumentException("Job title is required");
        }

        if (job.getCompanyName() == null || job.getCompanyName().isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }

        if (job.getProfession() == null || job.getProfession().isBlank()) {
            throw new IllegalArgumentException("Profession is required");
        }

        return jobRepository.save(job);
    }

    /** Updates an existing job posting. */
    public Job updateJob(Job job) {
        return jobRepository.save(job);
    }

    /** Closes a job posting. */
    public void closeJob(int jobId) {

        Job job = jobRepository.findById(jobId);

        if (job != null) {
            job.setStatus("closed");
            jobRepository.save(job);
        }
    }

    /** Deletes a job posting by ID. */
    public boolean deleteJob(int jobId) {
        return jobRepository.delete(jobId);
    }

    /** Returns jobs matching a student's profession and skills. */
    public List<Job> getMatchedJobs(User student) {

        String[] studentSkills = student.getSkills().split(",");

        return getOpenJobs().stream()
                .filter(job -> {

                    boolean professionMatch =
                            job.getProfession().toLowerCase()
                                    .contains(student.getProfession().toLowerCase())
                            || student.getProfession().toLowerCase()
                                    .contains(job.getProfession().toLowerCase());

                    String[] jobSkills =
                            job.getRequiredSkills().split(",");

                    boolean skillMatch =
                            Arrays.stream(jobSkills)
                                    .anyMatch(jobSkill ->
                                            Arrays.stream(studentSkills)
                                                    .anyMatch(skill ->
                                                            skill.trim()
                                                                    .equalsIgnoreCase(
                                                                            jobSkill.trim())));

                    return professionMatch || skillMatch;
                })
                .toList();
    }

    /** Searches jobs by keyword. */
    public List<Job> searchJobs(String keyword) {

        String lower = keyword.toLowerCase();

        return getOpenJobs().stream()
                .filter(j ->
                        j.getTitle().toLowerCase().contains(lower)
                        || j.getCompanyName().toLowerCase().contains(lower)
                        || j.getDescription().toLowerCase().contains(lower))
                .toList();
    }

    /** Filters jobs by profession. */
    public List<Job> filterByProfession(String profession) {

        return getOpenJobs().stream()
                .filter(j ->
                        j.getProfession()
                                .equalsIgnoreCase(profession))
                .toList();
    }

    /** Filters jobs by type. */
    public List<Job> filterByType(String type) {

        return getOpenJobs().stream()
                .filter(j ->
                        j.getType()
                                .equalsIgnoreCase(type))
                .toList();
    }
}