package com.example.webwork.customer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.webwork.common.exception.BusinessException;
import com.example.webwork.customer.entity.Customer;
import com.example.webwork.customer.mapper.CustomerMapper;
import com.example.webwork.order.entity.WorkOrder;
import com.example.webwork.order.mapper.WorkOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final WorkOrderMapper workOrderMapper;

    @Cacheable(cacheNames = "customerList")
    public List<Customer> findAll() {
        return customerMapper.selectList(new LambdaQueryWrapper<Customer>()
                .orderByDesc(Customer::getId));
    }

    public Customer getById(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        return customer;
    }

    @CacheEvict(cacheNames = "customerList", allEntries = true)
    public void save(Customer customer) {
        if (customer.getId() == null) {
            customerMapper.insert(customer);
        } else {
            customerMapper.updateById(customer);
        }
    }

    @CacheEvict(cacheNames = "customerList", allEntries = true)
    public void delete(Long id) {
        if (workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getCustomerId, id)) > 0) {
            throw new BusinessException("该客户仍有工单记录，不能删除");
        }
        customerMapper.deleteById(id);
    }
}
