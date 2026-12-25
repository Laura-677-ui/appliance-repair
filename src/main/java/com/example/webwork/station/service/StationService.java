package com.example.webwork.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.webwork.common.exception.BusinessException;
import com.example.webwork.station.entity.Station;
import com.example.webwork.station.mapper.StationMapper;
import com.example.webwork.technician.mapper.TechnicianMapper;
import com.example.webwork.order.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StationService {

    private final StationMapper stationMapper;
    private final TechnicianMapper technicianMapper;
    private final WorkOrderMapper workOrderMapper;

    @Cacheable(cacheNames = "stationList")
    public List<Station> findAll() {
        return stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .orderByAsc(Station::getId));
    }

    public Station getById(Long id) {
        Station station = stationMapper.selectById(id);
        if (station == null) {
            throw new BusinessException("维修站点不存在");
        }
        return station;
    }

    @CacheEvict(cacheNames = "stationList", allEntries = true)
    public void save(Station station) {
        Long count = stationMapper.selectCount(new LambdaQueryWrapper<Station>()
                .eq(Station::getStationName, station.getStationName())
                .ne(station.getId() != null, Station::getId, station.getId()));
        if (count > 0) {
            throw new BusinessException("站点名称已存在");
        }
        if (station.getId() == null) {
            stationMapper.insert(station);
        } else {
            stationMapper.updateById(station);
        }
    }

    @CacheEvict(cacheNames = "stationList", allEntries = true)
    public void delete(Long id) {
        if (technicianMapper.selectCount(new LambdaQueryWrapper<com.example.webwork.technician.entity.Technician>()
                .eq(com.example.webwork.technician.entity.Technician::getStationId, id)) > 0) {
            throw new BusinessException("该站点下仍有维修人员，不能删除");
        }
        if (workOrderMapper.selectCount(new LambdaQueryWrapper<com.example.webwork.order.entity.WorkOrder>()
                .eq(com.example.webwork.order.entity.WorkOrder::getStationId, id)) > 0) {
            throw new BusinessException("该站点仍有工单记录，不能删除");
        }
        stationMapper.deleteById(id);
    }
}
