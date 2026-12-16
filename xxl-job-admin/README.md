# XXL-JOB 管理端

本模块基于仓库历史集成的 XXL-JOB 3.4.0 管理端恢复，配置文件使用 `application.yaml`。

## 首次启动

1. 在 MySQL 中执行 `src/main/resources/db/tables_xxl_job.sql`，初始化独立的 `xxl_job` 数据库。
2. 设置 `XXL_JOB_DATASOURCE_URL`、`XXL_JOB_DB_USERNAME`、`XXL_JOB_DB_PASSWORD`。管理端和执行器使用相同的 `XXL_JOB_ACCESS_TOKEN`；除本地隔离开发外应设置非空令牌。
3. 从仓库根目录运行 `mvn -pl diary-xxljob-admin -am spring-boot:run`。
4. 访问 `http://localhost:8088/xxl-job-admin`。初始化账号为 `admin`，密码为 `123456`，首次登录后请立即修改。

## 接入执行器

从仓库根目录运行 `mvn -pl diary-xxljob-executor -am spring-boot:run` 启动示例执行器。执行器使用同一个 `XXL_JOB_ACCESS_TOKEN`，并将 `XXL_JOB_ADMIN_ADDRESSES` 指向管理端地址。登录管理页面后，新增执行器，AppName 填 `diary-xxljob-executor`，选择自动注册。新增 BEAN 任务时，JobHandler 填 `heartbeatJob` 可验证执行器连通性。

自定义定时任务应实现为执行器中的 `@XxlJob` handler。管理端负责配置和触发任务，不直接运行业务代码。
