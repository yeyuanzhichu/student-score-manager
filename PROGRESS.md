# 开发进度：已完成

> 本项目已完成 JavaEE8 迁移并通过端到端测试（教师登录、成绩录入/清除、学生查询、
> 平均分/及格率统计、学生/课程增删、CSV 导出、角色权限隔离）。

## 当前状态

- 项目位置：`C:\Users\缘\Desktop\zy\项目\student-score-manager`
- 技术栈：JavaEE8（`javax.*`）+ Tomcat 9.0.124 + JDK 11 + MySQL 8.4.13
- 构建产物：`target\student-score-manager.war`（约 4.5 MB）
- 数据库：MySQL，库名 `student_score`（启动时自动建表并初始化演示数据）
- 运行与部署说明：见 [README.md](README.md) 与 [DEPLOY.md](DEPLOY.md)

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 教师 | `teacher` | `123456` |
| 学生 | `2024010101` | `123456` |
| 学生 | `2024010102` | `123456` |

首次启动自动生成 3 个班级、30 名学生、5 门课程、117 条成绩。
数据库连接参数可用 `-Dscore.db.url/user/password` 或环境变量 `SCORE_DB_URL/USER/PASSWORD` 覆盖。
