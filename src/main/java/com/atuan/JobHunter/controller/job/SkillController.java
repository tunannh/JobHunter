package com.atuan.JobHunter.controller.job;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.atuan.JobHunter.domain.Skill;
import com.atuan.JobHunter.domain.response.ResponsePaginationDTO;
import com.atuan.JobHunter.service.SkillService;
import com.atuan.JobHunter.util.annotation.ApiMessage;
import com.atuan.JobHunter.util.exceptionHandler.EmailAlreadyExistsException;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class SkillController {
    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @PostMapping("/skills")
    @ApiMessage("Tạo mới skill thành công")
    public ResponseEntity<Skill> postCreateSkill(@RequestBody @Valid Skill newSkill) {
        if (this.skillService.isNameExists(newSkill.getName())) {
            throw new EmailAlreadyExistsException("Tên skill này đã tồn tại");
        }
        Skill skill = this.skillService.handleSaveSkill(newSkill);
        return ResponseEntity.status(HttpStatus.CREATED).body(skill);
    }

    @PutMapping("/skills/{id}")
    @ApiMessage("Cập nhật skill thành công")
    public ResponseEntity<Skill> putUpdateSkill(@RequestBody @Valid Skill newSkill, @PathVariable("id") long id) {
        Skill skill = this.skillService.handleUpdateSkill(newSkill, id);
        return ResponseEntity.status(HttpStatus.OK).body(skill);
    }

    @GetMapping("/skills")
    @ApiMessage("Lấy tất cả skill")
    public ResponseEntity<ResponsePaginationDTO> getAllSkills(Pageable pageable) {
        ResponsePaginationDTO response = this.skillService.handleGetAllSkill(pageable);
        return ResponseEntity.ok(response);
    }

}
