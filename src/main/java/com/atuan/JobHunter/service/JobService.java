package com.atuan.JobHunter.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Job;
import com.atuan.JobHunter.domain.Skill;
import com.atuan.JobHunter.domain.response.ResCreateJobDTO;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.repository.JobRepository;
import com.atuan.JobHunter.repository.SkillRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;

    public JobService(JobRepository jobRepository, SkillRepository skillRepository) {
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
    }

    public Job handleGetJobById(long id) {
        Job job = this.jobRepository.findById(id).orElse(null);
        if (job == null) {
            throw new NotExistsException("Job không tồn tại");
        }
        return job;
    }

    public Job handleSaveJob(Job job) {
        if (job.getSkills() != null) {
            List<Long> listId = job.getSkills().stream().map(Skill::getId).collect(Collectors.toList());
            List<Skill> skills = this.skillRepository.findByIdIn(listId);
            job.setSkills(!skills.isEmpty() ? skills : null);
        }
        return this.jobRepository.save(job);
    }

    public Job handleUpdateJob(Job job, long id) {
        Job currentjob = this.handleGetJobById(id);
        currentjob.setName(job.getName());
        currentjob.setLocation(job.getLocation());
        currentjob.setLevel(job.getLevel());
        currentjob.setActive(job.isActive());
        currentjob.setQuantity(job.getQuantity());
        currentjob.setStartDate(job.getStartDate());
        currentjob.setEndDate(job.getEndDate());

        if (job.getSkills() != null) {
            List<Long> listId = job.getSkills().stream().map(skill -> skill.getId()).collect(Collectors.toList());
            List<Skill> skills = this.skillRepository.findByIdIn(listId);
            currentjob.setSkills(skills);
        }
        return this.jobRepository.save(currentjob);
    }

    public ResCreateJobDTO handleCreateJob(Job job) {
        ResCreateJobDTO resCreateJobDTO = new ResCreateJobDTO();
        resCreateJobDTO.setId(job.getId());
        resCreateJobDTO.setName(job.getName());
        resCreateJobDTO.setLocation(job.getLocation());
        resCreateJobDTO.setLevel(job.getLevel());
        resCreateJobDTO.setActive(job.isActive());
        resCreateJobDTO.setQuantity(job.getQuantity());
        resCreateJobDTO.setStartDate(job.getStartDate());
        resCreateJobDTO.setEndDate(job.getEndDate());
        resCreateJobDTO.setCreatedAt(job.getCreatedAt());
        resCreateJobDTO.setCreatedBy(job.getCreatedBy());
        resCreateJobDTO.setUpdatedBy(job.getUpdatedBy());
        resCreateJobDTO.setUpdatedAt(job.getUpdatedAt());

        if (job.getSkills() != null) {
            List<String> listSkills = job.getSkills().stream().map(Skill::getName).collect(Collectors.toList());
            resCreateJobDTO.setSkills(listSkills);
        }
        return resCreateJobDTO;
    }

    public void handleDeleteJob(long id) {
        this.jobRepository.deleteById(id);
    }

    public ResPaginationDTO handleGetAllJob(Pageable pageable) {
        Page<Job> pageJobs = this.jobRepository.findAll(pageable);
        ResPaginationDTO resPaginationDTO = new ResPaginationDTO();
        ResPaginationDTO.Meta meta = new ResPaginationDTO.Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalElements(pageJobs.getTotalElements());
        meta.setTotalPage(pageJobs.getTotalPages());
        resPaginationDTO.setMeta(meta);
        resPaginationDTO.setResult(pageJobs.getContent());
        return resPaginationDTO;
    }
}
