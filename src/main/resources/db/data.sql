USE repair_work;

INSERT IGNORE INTO sys_role (id, role_code, role_name) VALUES
(1, 'ADMIN', '系统管理员'),
(2, 'DISPATCHER', '调度人员'),
(3, 'TECHNICIAN', '维修人员'),
(4, 'FINANCE', '财务人员'),
(5, 'USER', '普通用户');

INSERT IGNORE INTO sys_user (id, username, password, real_name, phone, status) VALUES
(1, 'admin', '$2a$10$A0w78Q3iKdRZw0YKGQ.4zO72/AcHRjD2WwXJdPxu4Fn19W0oCQwyG', '系统管理员', '13800000000', 1),
(2, 'dispatcher', '$2a$10$sBHH3mfqa9upV9wvy912Z.MH.SdPA2pxo54eCeWdTDr9uTNNOtCym', '张调度', '13800000001', 1),
(3, 'technician', '$2a$10$IEN5WrBsk.HRtEybXiYGKeWdHgbAr3B7u5XixsSKFwXEZ/NpU1l9.', '李师傅', '13800000002', 1),
(4, 'finance', '$2a$10$MbH1ExUwxCwf38Ti2gzJueQeSA2U24XbhWPSILbCMvrGsxaP6Vh8q', '王财务', '13800000003', 1);

INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4);

INSERT IGNORE INTO station (id, station_name, address, phone) VALUES
(1, '北京维修站', '北京市朝阳区维修园区 A 座', '010-88886666'),
(2, '石家庄维修站', '石家庄市桥西区维修园区 B 座', '0311-88887777');

INSERT IGNORE INTO customer (id, customer_name, phone, address) VALUES
(1, '张三', '13900000001', '北京市朝阳区望京街道'),
(2, '李四', '13900000002', '北京市海淀区中关村街道'),
(3, '王五', '13900000003', '石家庄市桥西区红旗街道'),
(4, '赵六', '13900000004', '北京市丰台区方庄街道'),
(5, '孙七', '13900000005', '石家庄市长安区中山东路');

INSERT IGNORE INTO technician (id, technician_name, phone, station_id, skill, status) VALUES
(1, '李师傅', '13700000001', 1, '空调、冰箱、洗衣机', 'AVAILABLE'),
(2, '周师傅', '13700000002', 1, '空调、热水器', 'BUSY'),
(3, '吴师傅', '13700000003', 2, '冰箱、洗衣机、电视', 'AVAILABLE');

INSERT IGNORE INTO work_order
(id, order_no, customer_id, appliance_type, brand, fault_description, station_id, technician_id, status, warranty_type, amount, remark)
VALUES
(1, 'GD202612180001', 1, '空调', '格力', '开机不制冷，室内机有异响', 1, NULL, 'PENDING_ASSIGN', 'OUT_OF_WARRANTY', 0.00, '客户希望周末上门'),
(2, 'GD202612180002', 2, '洗衣机', '海尔', '排水异常，脱水时噪音较大', 1, 1, 'REPAIRING', 'IN_WARRANTY', 0.00, '已联系客户取机'),
(3, 'GD202612180003', 3, '冰箱', '美的', '冷藏室温度偏高', 2, 3, 'PENDING_QC', 'OUT_OF_WARRANTY', 180.00, '维修完成待质检'),
(4, 'GD202612180004', 4, '热水器', '万家乐', '无法点火', 1, NULL, 'PENDING_RECEIVE', 'IN_WARRANTY', 0.00, '待寄收'),
(5, 'GD202612180005', 5, '电视', '海信', '屏幕花屏', 2, NULL, 'RECEIVED', 'OUT_OF_WARRANTY', 0.00, '已到石家庄站'),
(6, 'GD202612180006', 1, '空调', '格力', '遥控器无法控制', 1, 2, 'COMPLETED', 'OUT_OF_WARRANTY', 80.00, '已维修完成并返款'),
(7, 'GD202612180007', 2, '冰箱', '西门子', '冷冻室结冰严重', 1, NULL, 'PENDING_PAYMENT', 'OUT_OF_WARRANTY', 260.00, '待财务返款'),
(8, 'GD202612180008', 3, '洗衣机', '小天鹅', '进水不止', 2, 3, 'CANCELLED', 'OUT_OF_WARRANTY', 0.00, '客户取消维修');

INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 1, 2, NULL, 'PENDING_RECEIVE', '创建工单'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 1 AND operator_id = 2 AND from_status IS NULL AND to_status = 'PENDING_RECEIVE' AND content = '创建工单');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 1, 2, 'PENDING_RECEIVE', 'PENDING_ASSIGN', '确认收件，等待派单'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 1 AND operator_id = 2 AND from_status = 'PENDING_RECEIVE' AND to_status = 'PENDING_ASSIGN' AND content = '确认收件，等待派单');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 2, 2, NULL, 'PENDING_RECEIVE', '创建工单'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 2 AND operator_id = 2 AND from_status IS NULL AND to_status = 'PENDING_RECEIVE' AND content = '创建工单');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 2, 2, 'PENDING_RECEIVE', 'REPAIRING', '派单给李师傅并开始维修'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 2 AND operator_id = 2 AND from_status = 'PENDING_RECEIVE' AND to_status = 'REPAIRING' AND content = '派单给李师傅并开始维修');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 3, 2, NULL, 'PENDING_RECEIVE', '创建工单'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 3 AND operator_id = 2 AND from_status IS NULL AND to_status = 'PENDING_RECEIVE' AND content = '创建工单');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 3, 3, 'REPAIRING', 'PENDING_QC', '维修完成，提交质检'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 3 AND operator_id = 3 AND from_status = 'REPAIRING' AND to_status = 'PENDING_QC' AND content = '维修完成，提交质检');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 6, 2, NULL, 'PENDING_RECEIVE', '创建工单'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 6 AND operator_id = 2 AND from_status IS NULL AND to_status = 'PENDING_RECEIVE' AND content = '创建工单');
INSERT INTO work_order_log (order_id, operator_id, from_status, to_status, content)
SELECT 6, 4, 'PENDING_PAYMENT', 'COMPLETED', '返款完成，工单关闭'
WHERE NOT EXISTS (SELECT 1 FROM work_order_log WHERE order_id = 6 AND operator_id = 4 AND from_status = 'PENDING_PAYMENT' AND to_status = 'COMPLETED' AND content = '返款完成，工单关闭');
