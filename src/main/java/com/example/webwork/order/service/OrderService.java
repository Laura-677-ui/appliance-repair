package com.example.webwork.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.webwork.common.config.RabbitConfig;
import com.example.webwork.common.exception.BusinessException;
import com.example.webwork.customer.entity.Customer;
import com.example.webwork.customer.mapper.CustomerMapper;
import com.example.webwork.order.entity.OrderStatus;
import com.example.webwork.order.entity.WorkOrder;
import com.example.webwork.order.entity.WorkOrderLog;
import com.example.webwork.order.mapper.WorkOrderLogMapper;
import com.example.webwork.order.mapper.WorkOrderMapper;
import com.example.webwork.technician.entity.Technician;
import com.example.webwork.technician.mapper.TechnicianMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderLogMapper workOrderLogMapper;
    private final CustomerMapper customerMapper;
    private final TechnicianMapper technicianMapper;
    private final RabbitTemplate rabbitTemplate;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.PENDING_RECEIVE, Set.of(OrderStatus.RECEIVED, OrderStatus.CANCELLED),
            OrderStatus.RECEIVED, Set.of(OrderStatus.PENDING_ASSIGN, OrderStatus.CANCELLED),
            OrderStatus.PENDING_ASSIGN, Set.of(OrderStatus.REPAIRING, OrderStatus.CANCELLED),
            OrderStatus.REPAIRING, Set.of(OrderStatus.PENDING_QC, OrderStatus.CANCELLED),
            OrderStatus.PENDING_QC, Set.of(OrderStatus.PENDING_PAYMENT, OrderStatus.CANCELLED),
            OrderStatus.PENDING_PAYMENT, Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    public IPage<WorkOrder> page(long pageNo, long pageSize, String keyword, String status) {
        Page<WorkOrder> page = new Page<>(pageNo, pageSize);
        IPage<WorkOrder> result = workOrderMapper.selectOrderPage(page, keyword, status);
        result.getRecords().forEach(this::decorate);
        return result;
    }

    public WorkOrder getDetail(Long id) {
        WorkOrder order = workOrderMapper.selectOrderDetail(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        decorate(order);
        return order;
    }

    @Transactional
    public void save(WorkOrder order, Long operatorId) {
        if (order.getCustomerId() == null || customerMapper.selectById(order.getCustomerId()) == null) {
            throw new BusinessException("请选择有效客户");
        }
        if (order.getId() == null) {
            order.setOrderNo(generateOrderNo());
            order.setStatus(order.getStatus() == null || order.getStatus().isBlank()
                    ? OrderStatus.PENDING_RECEIVE.getCode() : order.getStatus());
            order.setAmount(order.getAmount() == null ? java.math.BigDecimal.ZERO : order.getAmount());
            workOrderMapper.insert(order);
            writeLog(order.getId(), operatorId, null, order.getStatus(), "创建工单");
            sendOrderCreatedMessage(order);
        } else {
            WorkOrder old = getDetail(order.getId());
            order.setOrderNo(old.getOrderNo());
            order.setStatus(old.getStatus());
            workOrderMapper.updateById(order);
            writeLog(order.getId(), operatorId, old.getStatus(), old.getStatus(), "更新工单资料");
        }
    }

    @Transactional
    public void transition(Long id, String targetCode, Long technicianId, String content, Long operatorId) {
        WorkOrder order = getDetail(id);
        OrderStatus current = OrderStatus.fromCode(order.getStatus());
        OrderStatus target = OrderStatus.fromCode(targetCode);

        if (!ALLOWED_TRANSITIONS.getOrDefault(current, Set.of()).contains(target)) {
            throw new BusinessException("工单状态不能从“" + current.getLabel() + "”变更为“" + target.getLabel() + "”");
        }
        if (target == OrderStatus.REPAIRING) {
            if (technicianId == null || technicianMapper.selectById(technicianId) == null) {
                throw new BusinessException("请选择有效的维修人员");
            }
            order.setTechnicianId(technicianId);
        }
        order.setStatus(target.getCode());
        workOrderMapper.updateById(order);
        writeLog(id, operatorId, current.getCode(), target.getCode(),
                content == null || content.isBlank() ? target.getLabel() : content);
    }

    @Transactional
    public void delete(Long id) {
        WorkOrder order = getDetail(id);
        if (OrderStatus.COMPLETED.getCode().equals(order.getStatus())) {
            throw new BusinessException("已完成的工单不能删除");
        }
        workOrderLogMapper.delete(new LambdaQueryWrapper<WorkOrderLog>()
                .eq(WorkOrderLog::getOrderId, id));
        workOrderMapper.deleteById(id);
    }

    public List<WorkOrderLog> findLogs(Long orderId) {
        return workOrderLogMapper.findByOrderId(orderId);
    }

    public List<OrderStatus> allowedNextStatuses(Long orderId) {
        WorkOrder order = getDetail(orderId);
        OrderStatus current = OrderStatus.fromCode(order.getStatus());
        return ALLOWED_TRANSITIONS.getOrDefault(current, Set.of()).stream().toList();
    }

    public long countAll() {
        return workOrderMapper.countAll();
    }

    public long countByStatus(String status) {
        return workOrderMapper.countByStatus(status);
    }

    private void decorate(WorkOrder order) {
        order.setStatusName(OrderStatus.labelOf(order.getStatus()));
        order.setWarrantyTypeName("IN_WARRANTY".equals(order.getWarrantyType()) ? "保内" : "保外");
    }

    private void writeLog(Long orderId, Long operatorId, String fromStatus, String toStatus, String content) {
        WorkOrderLog log = new WorkOrderLog();
        log.setOrderId(orderId);
        log.setOperatorId(operatorId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setContent(content);
        log.setCreatedAt(LocalDateTime.now());
        workOrderLogMapper.insert(log);
    }

    private void sendOrderCreatedMessage(WorkOrder order) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY,
                    "新工单已创建：" + order.getOrderNo());
            log.info("【RabbitMQ】已发送工单创建消息，工单号：{}", order.getOrderNo());
        } catch (Exception ex) {
            log.warn("工单消息发送失败：{}", ex.getMessage());
        }
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "GD" + timestamp + (int) (Math.random() * 900 + 100);
    }
}
