# 班级学生成绩管理系统（JavaEE8）

一个基于 **JavaEE8（`javax.servlet`）+ JSP + JSTL 1.2 + JDBC + MySQL 8 + Tomcat 9.0.124** 的网页成绩管理系统，
用于课程设计，覆盖需求：

- 教师录入 / 修改成绩
- 学生查询个人成绩
- 平均分、及格率、优秀率统计
- 班级 / 课程维度的成绩分析与排名
- 学生与课程的基础档案管理

## 技术栈

| 层次 | 技术 |
|---|---|
| 前端 | JSP + JSTL 1.2 + 原生 CSS / JavaScript（无外部 CDN 依赖） |
| 后端 | `javax.servlet` 4.0、JSP 2.3（**Tomcat 9.0.124**） |
| 数据访问 | JDBC，全部使用 `PreparedStatement` 防止 SQL 注入 |
| 数据库 | **MySQL 8.4.13**，库名 `student_score`，启动时自动建表并生成演示数据 |
| 安全 | BCrypt 密码哈希、Session 登录、角色过滤器 |
| 运行环境 | **JDK 11.0.33**、Maven 3.9.12 |

> 本项目**不使用** Jakarta EE 9+，**不使用** Tomcat 10+，代码中不出现 `jakarta.*` 包名。

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 教师 | `teacher` | `123456` |
| 学生 | `2024010101` | `123456` |

首次启动会生成 3 个班级、30 名学生、5 门课程和约 117 条成绩记录。

## 在 IntelliJ IDEA 中运行

1. 用 IDEA 打开本项目目录（`File → Open` 选择 `pom.xml` 所在目录）。
2. 等待 Maven 依赖自动下载完成（首次需联网）。
3. 配置本地 **Tomcat 9.0.x** 运行配置：
   - `Run → Edit Configurations → + → Tomcat Server → Local`
   - `Application server` 选择本机 Tomcat 9 目录
   - `Deployment` 添加 `student-score-manager:war exploded`，`Application context` 填 `/student-score-manager`
   - `Before launch` 保留 `Build artifact`
4. 启动 MySQL，确保 `student_score` 可访问（见下文配置）。
5. 点击运行，浏览器访问：`http://localhost:8080/student-score-manager/`

> 如果 IDEA 提示 JDK 不是 11，请在 `File → Project Structure → Project` 中把 SDK 改为 JDK 11。

## 手动打包与部署

```bash
# 1. 打包（生成的 WAR 在 target/student-score-manager.war）
mvn clean package -DskipTests

# 2. 部署到 Tomcat9
cp target/student-score-manager.war /opt/tomcat9/webapps/

# 3. 启动 Tomcat9
/opt/tomcat9/bin/startup.sh

# 4. 访问
# http://<服务器IP>:8080/student-score-manager/
```

完整的从零部署步骤（环境安装、MySQL 初始化、Tomcat9 安装、故障排查）见 **`DEPLOY.md`**。

## 数据库配置

默认连接：

```
jdbc:mysql://127.0.0.1:3306/student_score
用户名 root，密码 2562498065r
```

建议通过 JVM 参数或环境变量覆盖，不要把密码写死：

| 配置 | JVM 参数 | 环境变量 |
|---|---|---|
| JDBC URL | `-Dscore.db.url=...` | `SCORE_DB_URL` |
| 用户名 | `-Dscore.db.user=...` | `SCORE_DB_USER` |
| 密码 | `-Dscore.db.password=...` | `SCORE_DB_PASSWORD` |

数据库表结构见 `src/main/resources/db/schema.sql`；应用启动时由 `DatabaseInitializer` 自动建表并初始化演示数据。

## 功能说明

- **登录鉴权**：教师与学生在同一个登录框输入账号，系统按账号类型自动区分角色。
- **教师工作台**：学生数、课程数、成绩数、平均分、及格率总览。
- **成绩录入**：选择班级 + 课程，按花名册批量录入，实时校验 0～100 分。
- **学生管理**：新增 / 编辑 / 删除学生，学生以学号登录。
- **课程管理**：课程、学分、任课教师维护。
- **统计分析**：班级平均分、及格率、优秀率、分数段分布、学生排名，支持 CSV 导出。
- **学生查询**：个人成绩单、班级平均分对比、班级排名、已获学分、打印成绩单。
- **健康检查**：`/hello` 返回 200，可用于部署后快速验证。

## 目录结构

```
src/main/java/com/example/score
├── config        # MySQL 连接与数据初始化
├── dao           # 数据访问层
├── model         # 实体与视图模型
├── service       # 业务逻辑
├── util          # 工具类
└── web           # Servlet 控制器与过滤器
src/main/resources/db/schema.sql
src/main/webapp
├── WEB-INF/web.xml
├── WEB-INF/views  # JSP 视图
└── assets         # CSS / JS / 图标
```
