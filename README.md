# 家电维修工单管理系统

基于 Spring Boot + Thymeleaf 的企业级工单管理系统，覆盖工单、客户、维修人员、站点和权限管理。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 3.3.13、Java 17 |
| Web / 视图 | Spring MVC、Thymeleaf、Thymeleaf-extras-SpringSecurity6 |
| 安全 | Spring Security 6 |
| 持久层 | MyBatis-Plus 3.5.7、JDBC |
| 数据库 | MySQL 8.x |
| 构建 | Maven |
| 其他 | Lombok、Spring Validation |

## 功能模块

- **工作台**：工单数量、状态分布等统计
- **工单管理**：新增、编辑、删除、详情、状态流转、操作日志
- **客户管理**：客户信息的增删改查、分页、模糊查询
- **维修人员管理**：维修人员信息、技能、状态、所属站点
- **站点管理**：维修站点信息维护
- **用户管理**：用户与角色分配（仅管理员）
- **注册 / 登录**：基于 Spring Security 的认证与授权

## 角色与权限

| 角色 | 说明 | 主要权限 |
| --- | --- | --- |
| ADMIN | 系统管理员 | 全部功能，含用户管理、站点管理 |
| DISPATCHER | 调度人员 | 工单创建/编辑、客户与维修人员查看 |
| TECHNICIAN | 维修人员 | 工单处理、客户与维修人员查看 |
| FINANCE | 财务人员 | 费用相关、客户与维修人员查看 |

工单状态流转：

```
待接单 → 待分配 → 维修中 → 待质检 → 待支付 → 已完成
```

支持在任意阶段取消工单，状态变更会写入 `work_order_log` 操作日志，且与状态更新处于同一事务。

## 数据库

- 地址：`127.0.0.1:3306`
- 库名：`repair_work`
- 账号 / 密码：`root` / `rootroot`

共 8 张表：

```
sys_user        用户
sys_role        角色
sys_user_role   用户-角色关联
station         维修站点
customer        客户
technician      维修人员
work_order      工单
work_order_log  工单操作日志
```

建表脚本与初始数据位于 `src/main/resources/db/` 下的 `schema.sql` 和 `data.sql`，项目启动时由 Spring Boot 自动执行（`INSERT IGNORE` 防重复插入）。也可手动导入 `database/repair_work.sql`。

## 测试账号

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| admin | Admin123! | 管理员 |
| dispatcher | Dispatch123! | 调度人员 |
| technician | Tech123! | 维修人员 |
| finance | Finance123! | 财务人员 |

## 运行方式

### 环境要求

- JDK 17（本机：`D:\JAVA`）
- MySQL 8.x（本机由 phpStudy 提供，需先启动 MySQL）
- Maven（或使用项目自带的 `mvnw`）

### 方式一：IDEA 启动（推荐）

1. 确认 MySQL 已启动，且存在 `repair_work` 数据库
2. 打开项目 `D:\IDEA\web-work`
3. 等待 Maven 依赖下载完成
4. 运行 `com.example.webwork.WebWorkApplication` 的 `main` 方法（绿色三角）
5. 浏览器访问：<http://127.0.0.1:8092>

### 方式二：命令行启动

```bash
cd D:\IDEA\web-work
mvn spring-boot:run
```

### 方式三：打包运行

```bash
mvn clean package -DskipTests
java -jar target/web-work-1.0.0.jar
```

打包后访问：<http://127.0.0.1:8092>

## 常见问题

**1. 启动报 `Port xxxx was already in use`**

端口被占用。IDEA 启动读的是 `application.yml` 里的 8092；如果用旧的 jar 包启动，里面写的是 8090。

- 关闭上一次启动的实例（IDEA Run 窗口的红色方块）
- 任务管理器结束所有 `javaw.exe` 进程
- 若在 IDEA 运行配置里配置了 `--server.port=8090`，删除或改为 8092
- 重新打包：旧 jar 会保留旧端口，改端口后需 `mvn clean package`

**2. 启动报数据库连接失败**

确认 MySQL 已启动、账号密码为 `root/rootroot`、且已创建 `repair_work` 数据库。

**3. 访问 403**

当前账号没有该功能的权限，请用对应角色登录，例如用户/站点管理需要 admin。

## 项目结构

```
src/main/java/com/example/webwork/
├── common/       公共配置、实体基类、异常处理
├── customer/     客户模块（controller/entity/mapper/service）
├── home/         工作台
├── order/        工单模块（含状态枚举、操作日志）
├── station/      站点模块
├── technician/   维修人员模块
└── user/         用户、认证、权限配置
src/main/resources/
├── application.yml   应用配置（端口、数据库、Thymeleaf）
├── db/               建表与初始数据脚本
├── static/css/       样式
└── templates/        页面模板
```

## 测试

```bash
mvn test
```
## 界面预览

![登录页](screenshots/login.png)
![工作台](screenshots/dashboard.png)
![工单管理](screenshots/order-list.png)
![新建工单](screenshots/order-form.png)
![用户管理](screenshots/user-list.png)
![站点管理](screenshots/station-list.png)
