package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Candidate;
import com.hrms.entity.Recruitment;
import com.hrms.mapper.CandidateMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 候选人管理服务
 */
@Service
public class CandidateService extends ServiceImpl<CandidateMapper, Candidate> {

    @Resource
    private RecruitmentService recruitmentService;

    /**
     * 分页查询候选人
     */
    public PageResult<Candidate> pageList(long page, long size, Long recruitmentId, String status, String keyword) {
        LambdaQueryWrapper<Candidate> wrapper = new LambdaQueryWrapper<Candidate>()
                .eq(recruitmentId != null, Candidate::getRecruitmentId, recruitmentId)
                .eq(StringUtils.hasText(status), Candidate::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w
                        .like(Candidate::getName, keyword)
                        .or().like(Candidate::getPhone, keyword))
                .orderByDesc(Candidate::getId);

        Page<Candidate> result = page(new Page<>(page, size), wrapper);
        fillDisplay(result.getRecords());
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    private void fillDisplay(List<Candidate> list) {
        if (list == null || list.isEmpty()) return;
        Map<Long, Recruitment> recMap = recruitmentService.list(new LambdaQueryWrapper<Recruitment>()).stream()
                .collect(Collectors.toMap(Recruitment::getId, r -> r));
        list.forEach(c -> {
            Recruitment r = recMap.get(c.getRecruitmentId());
            c.setPositionName(r == null ? "" : r.getPosition());
        });
    }

    @Override
    public boolean save(Candidate candidate) {
        validate(candidate);
        return super.save(candidate);
    }

    @Override
    public boolean updateById(Candidate candidate) {
        validate(candidate);
        return super.updateById(candidate);
    }

    private void validate(Candidate candidate) {
        if (candidate.getRecruitmentId() == null) {
            throw new BusinessException("请选择应聘职位");
        }
        if (recruitmentService.getById(candidate.getRecruitmentId()) == null) {
            throw new BusinessException("应聘职位不存在");
        }
        if (!StringUtils.hasText(candidate.getName())) {
            throw new BusinessException("候选人姓名不能为空");
        }
        if (candidate.getStatus() == null) candidate.setStatus("待筛选");
    }
}
