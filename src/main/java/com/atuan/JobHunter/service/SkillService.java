package com.atuan.JobHunter.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.atuan.JobHunter.domain.Skill;
import com.atuan.JobHunter.domain.response.ResPaginationDTO;
import com.atuan.JobHunter.repository.SkillRepository;
import com.atuan.JobHunter.util.exceptionHandler.NotExistsException;

@Service
public class SkillService {
    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public boolean isNameExists(String name) {
        return this.skillRepository.existsByName(name);
    }

    public Skill handlGetSkillById(long id) {
        Skill skill = this.skillRepository.findById(id).orElse(null);
        if (skill == null) {
            throw new NotExistsException("Skill này không tồn tại");
        }
        return skill;
    }

    public Skill handleSaveSkill(Skill skill) {
        return this.skillRepository.save(skill);
    }

    public Skill handleUpdateSkill(Skill skill, long id) {
        Skill currentSkillDB = this.handlGetSkillById(id);
        currentSkillDB.setName(skill.getName());
        return this.skillRepository.save(currentSkillDB);
    }

    public ResPaginationDTO handleGetAllSkill(Pageable pageable) {
        Page<Skill> pageSkill = this.skillRepository.findAll(pageable);
        ResPaginationDTO responsePaginationDTO = new ResPaginationDTO();
        ResPaginationDTO.Meta meta = new ResPaginationDTO.Meta();
        meta.setCurrentPage(pageable.getPageNumber());
        meta.setLimit(pageable.getPageSize());
        meta.setTotalPage(pageSkill.getTotalPages());
        meta.setTotalElements(pageSkill.getTotalElements());

        responsePaginationDTO.setMeta(meta);
        responsePaginationDTO.setResult(pageSkill.getContent());
        return responsePaginationDTO;
    }
}