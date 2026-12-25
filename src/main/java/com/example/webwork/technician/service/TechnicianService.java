package com.example.webwork.technician.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.webwork.common.exception.BusinessException;
import com.example.webwork.order.entity.WorkOrder;
import com.example.webwork.order.mapper.WorkOrderMapper;
import com.example.webwork.station.mapper.StationMapper;
import com.example.webwork.technician.entity.Technician;
import com.example.webwork.technician.mapper.TechnicianMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TechnicianService {

    private final TechnicianMapper technicianMapper;
    private final StationMapper stationMapper;
    private final WorkOrderMapper workOrderMapper;

    @Cacheable(cacheNames = "technicianList")
    public List<Technician> findAll() {
        List<Technician> list = technicianMapper.selectList(new LambdaQueryWrapper<Technician>()
                .orderByAsc(Technician::getId));
        list.forEach(item -> item.setStationName(
                item.getStationId() == null ? "" : stationMapper.selectById(item.getStationId()).getStationName()));
        return list;
    }

    public Technician getById(Long id) {
        Technician technician = technicianMapper.selectById(id);
        if (technician == null) {
            throw new BusinessException("维修人员不存在");
        }
        return technician;
    }

    @CacheEvict(cacheNames = "technicianList", allEntries = true)
    public void save(Technician technician) {
        if (technician.getStationId() != null && stationMapper.selectById(technician.getStationId()) == null) {
            throw new BusinessException("所选站点不存在");
        }
        if (technician.getId() == null) {
            technicianMapper.insert(technician);
        } else {
            technicianMapper.updateById(technician);
        }
    }

    @CacheEvict(cacheNames = "technicianList", allEntries = true)
    public void delete(Long id) {
        if (workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getTechnicianId, id)) > 0) {
            throw new BusinessException("该维修人员仍有工单记录，不能删除");
        }
        technicianMapper.deleteById(id);
    }
}
