package com.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hrms.common.BusinessException;
import com.hrms.common.PageResult;
import com.hrms.entity.Department;
import com.hrms.entity.Employee;
import com.hrms.entity.Training;
import com.hrms.entity.TrainingRecord;
import com.hrms.mapper.TrainingMapper;
import com.hrms.mapper.TrainingRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 培训管理服务
 */
@Service
public class TrainingService extends ServiceImpl<TrainingMapper, Training> {

    @Resource
    private TrainingRecordMapper trainingRecordMapper;

    @Resource
    private DataDictService dataDictService;

    /**
     * 分页查询培训计划（含参训人数）
     */
    public PageResult<Training> pageList(long page, long size, String keyword, String status) {
        LambdaQueryWrapper<Training> wrapper = new LambdaQueryWrapper<Training>()
                .like(StringUtils.hasText(keyword), Training::getTitle, keyword)
                .eq(StringUtils.hasText(status), Training::getStatus, status)
                .orderByDesc(Training::getId);
        Page<Training> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(t -> {
            Long count = trainingRecordMapper.selectCount(
                    new LambdaQueryWrapper<TrainingRecord>().eq(TrainingRecord::getTrainingId, t.getId()));
            t.setRecordCount(count);
        });
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    /**
     * 某次培训的参训记录
     */
    public List<TrainingRecord> records(Long trainingId) {
        List<TrainingRecord> list = trainingRecordMapper.selectList(
                new LambdaQueryWrapper<TrainingRecord>()
                        .eq(TrainingRecord::getTrainingId, trainingId)
                        .orderByAsc(TrainingRecord::getEmployeeId));
        if (list.isEmpty()) return list;
        Map<Long, Employee> empMap = dataDictService.employeeMap();
        Map<Long, Department> deptMap = dataDictService.departmentMap();
        list.forEach(r -> {
            Employee e = empMap.get(r.getEmployeeId());
            if (e != null) {
                r.setEmployeeName(e.getName());
                r.setEmployeeNo(e.getEmployeeNo());
                Department d = deptMap.get(e.getDepartmentId());
                r.setDepartmentName(d == null ? "" : d.getName());
            }
        });
        return list;
    }

    /**
     * 新增参训记录
     */
    public boolean saveRecord(TrainingRecord record) {
        if (record.getTrainingId() == null || record.getEmployeeId() == null) {
            throw new BusinessException("培训与员工不能为空");
        }
        if (getById(record.getTrainingId()) == null) {
            throw new BusinessException("培训计划不存在");
        }
        if (record.getAttendance() == null) record.setAttendance("出勤");
        return trainingRecordMapper.insert(record) > 0;
    }

    public boolean updateRecord(TrainingRecord record) {
        if (record.getId() == null) {
            throw new BusinessException("记录ID不能为空");
        }
        return trainingRecordMapper.updateById(record) > 0;
    }

    public boolean removeRecord(Long id) {
        return trainingRecordMapper.deleteById(id) > 0;
    }

    @Override
    public boolean save(Training training) {
        validate(training);
        return super.save(training);
    }

    @Override
    public boolean updateById(Training training) {
        validate(training);
        return super.updateById(training);
    }

    private void validate(Training training) {
        if (!StringUtils.hasText(training.getTitle())) {
            throw new BusinessException("培训主题不能为空");
        }
        if (training.getStatus() == null) training.setStatus("计划中");
    }

    @Override
    public boolean removeById(Serializable id) {
        Long tid = (Long) id;
        Long recordCount = trainingRecordMapper.selectCount(
                new LambdaQueryWrapper<TrainingRecord>().eq(TrainingRecord::getTrainingId, tid));
        if (recordCount > 0) {
            throw new BusinessException("该培训已存在参训记录，请先删除记录后再删除计划");
        }
        return super.removeById(id);
    }
}
