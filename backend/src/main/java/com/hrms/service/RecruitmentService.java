package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.entity.Candidate;
import com.hrms.entity.Department;
import com.hrms.entity.Recruitment;
import com.hrms.mapper.CandidateMapper;
import com.hrms.mapper.RecruitmentMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 招聘管理服务
 */
@Service
public class RecruitmentService extends ServiceImpl<RecruitmentMapper, Recruitment> {

    @Resource
    private DataDictService dataDictService;

    @Resource
    private CandidateMapper candidateMapper;

    /**
     * 职位列表（含候选人数量与已录用数）
     */
    public List<Recruitment> listWithCount(String keyword, String status) {
        LambdaQueryWrapper<Recruitment> wrapper = new LambdaQueryWrapper<Recruitment>()
                .like(StringUtils.hasText(keyword), Recruitment::getPosition, keyword)
                .eq(StringUtils.hasText(status), Recruitment::getStatus, status)
                .orderByDesc(Recruitment::getId);
        List<Recruitment> list = list(wrapper);
        if (list.isEmpty()) return list;

        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(r -> {
            Department d = deptMap.get(r.getDepartmentId());
            r.setDepartmentName(d == null ? "" : d.getName());
            Long total = candidateMapper.selectCount(
                    new LambdaQueryWrapper<Candidate>().eq(Candidate::getRecruitmentId, r.getId()));
            Long hired = candidateMapper.selectCount(
                    new LambdaQueryWrapper<Candidate>()
                            .eq(Candidate::getRecruitmentId, r.getId())
                            .eq(Candidate::getStatus, "已录用"));
            r.setCandidateCount(total);
            r.setHiredCount(hired);
        });
        return list;
    }

    @Override
    public boolean save(Recruitment recruitment) {
        validate(recruitment);
        return super.save(recruitment);
    }

    @Override
    public boolean updateById(Recruitment recruitment) {
        validate(recruitment);
        return super.updateById(recruitment);
    }

    private void validate(Recruitment recruitment) {
        if (!StringUtils.hasText(recruitment.getPosition())) {
            throw new BusinessException("招聘职位不能为空");
        }
        if (recruitment.getStatus() == null) recruitment.setStatus("招聘中");
    }

    @Override
    public boolean removeById(Serializable id) {
        Long recId = (Long) id;
        Long candCount = candidateMapper.selectCount(
                new LambdaQueryWrapper<Candidate>().eq(Candidate::getRecruitmentId, recId));
        if (candCount > 0) {
            throw new BusinessException("该职位下存在候选人记录，请先处理候选人后再删除");
        }
        return super.removeById(id);
    }
}
