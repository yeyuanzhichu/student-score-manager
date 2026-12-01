# 班级学生成绩管理系统 · 部署说明（DEPLOY.md）

> 本文档的目标：**一个没有参与开发的人，照着本文件可以从零把项目部署起来并访问成功。**
> 适用于课程实验五、实验六的部署复现。

---

## 1. 项目信息

| 项目 | 内容 |
|---|---|
| 项目名称 | 班级学生成绩管理系统（student-score-manager） |
| 技术栈 | JavaEE8（`javax.*`）+ JSP + JSTL 1.2 + JDBC + MySQL8 |
| 容器 | Apache Tomcat 9.0.124 |
| JDK | OpenJDK 11 |
| 构建 | Maven 3.9.12 |
| 数据库 | MySQL 8.4.13，库名 `student_score` |
| 访问地址 | `http://<服务器IP>:8080/student-score-manager/` |
| 演示账号 | 教师 `teacher / 123456`；学生 `2024010101 / 123456` |

> 注意：本项目**不能部署到 Tomcat10+**。Tomcat10 使用 `jakarta.servlet.*`，本项目使用 `javax.servlet.*`，部署后会报 `ClassNotFoundException: javax.servlet.http.HttpServlet`。

---

## 2. 环境要求

| 组件 | 版本要求 | 检查命令 |
|---|---|---|
| 操作系统 | Ubuntu 22.04 / 24.04 / 26.04（64 位） | `lsb_release -a` |
| JDK | 11（8 也可，但本项目按 11 编译） | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| Tomcat | 9.0.x（本文用 9.0.124） | `ls /opt/tomcat9` |
| MySQL | 8.0+（本文用 8.4.13） | `mysql --version` |

---

## 3. 安装依赖（Ubuntu）

```bash
sudo apt update
sudo apt install -y openjdk-11-jdk maven mysql-server wget
```

安装后确认：

```bash
java -version          # 应为 11.x
mvn -version           # Java version 应为 11.x
mysql --version        # 应为 8.x
```

如果 `java -version` 不是 11，设置默认 JDK：

```bash
sudo update-alternatives --config java
sudo update-alternatives --config javac
```

或临时指定：

```bash
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64
export PATH=$JAVA_HOME/bin:$PATH
```

---

## 4. 初始化 MySQL

### 4.1 启动 MySQL

```bash
sudo systemctl enable --now mysql
sudo systemctl status mysql --no-pager
```

### 4.2 设置 root 密码

Ubuntu 新装的 MySQL 中 root 默认使用 `auth_socket`，需要改成密码认证：

```bash
sudo mysql
```

在 `mysql>` 中执行（把密码换成你自己的）：

```sql
ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY '2562498065r';
FLUSH PRIVILEGES;
EXIT;
```

验证：

```bash
mysql -h127.0.0.1 -uroot -p2562498065r -e "SELECT VERSION();"
```

### 4.3 数据库说明

- 应用启动时会自动执行 `schema.sql` 建表；
- 连接 URL 带 `createDatabaseIfNotExist=true`，会自动创建 `student_score` 库；
- 首次启动会自动写入演示数据：3 个班级、30 名学生、5 门课程、117 条成绩；
- 如果数据库已有数据，不会重复初始化。

> 如果自动建库失败，可手动创建：
> ```sql
> CREATE DATABASE student_score DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
> ```

---

## 5. 构建 WAR

进入项目根目录（含 `pom.xml`）：

```bash
mvn clean package -DskipTests
```

成功后产物：

```bash
ls -lh target/student-score-manager.war
# 约 4.5 MB
```

> 如果 Maven 下载依赖很慢，可配置阿里云镜像（`~/.m2/settings.xml`），不影响构建结果。

---

## 6. 安装并启动 Tomcat9

### 6.1 下载 Tomcat9

```bash
cd /tmp
wget https://archive.apache.org/dist/tomcat/tomcat-9/v9.0.124/bin/apache-tomcat-9.0.124.tar.gz
```

### 6.2 解压到 /opt

```bash
sudo tar -xzf apache-tomcat-9.0.124.tar.gz -C /opt
sudo mv /opt/apache-tomcat-9.0.124 /opt/tomcat9
sudo chown -R $USER:$USER /opt/tomcat9
```

### 6.3 指定 JDK11（重要）

```bash
echo 'export JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64' | sudo tee /opt/tomcat9/bin/setenv.sh
```

### 6.4 部署 WAR

```bash
cp target/student-score-manager.war /opt/tomcat9/webapps/
```

### 6.5 启动

```bash
/opt/tomcat9/bin/startup.sh
```

停止：

```bash
/opt/tomcat9/bin/shutdown.sh
```

### 6.6 如果 8080 被占用

先停掉系统自带的 Tomcat10：

```bash
sudo systemctl stop tomcat10
sudo systemctl disable tomcat10
```

检查端口：

```bash
sudo ss -lntp | grep ':8080'
```

---

## 7. 验证部署

### 7.1 本机验证

```bash
curl -I http://localhost:8080/student-score-manager/
```

应返回：

```
HTTP/1.1 200
```

也可以访问健康检查页：

```bash
curl -I http://localhost:8080/student-score-manager/hello
```

### 7.2 浏览器验证

在同一局域网的另一台电脑打开：

```
http://<服务器IP>:8080/student-score-manager/
```

登录：

| 角色 | 账号 | 密码 |
|---|---|---|
| 教师 | `teacher` | `123456` |
| 学生 | `2024010101` | `123456` |

### 7.3 查看日志

```bash
tail -80 /opt/tomcat9/logs/catalina.out
```

关键成功日志：

```
Deployment of web application archive [/opt/tomcat9/webapps/student-score-manager.war] has finished
成绩数据库已就绪: jdbc:mysql://127.0.0.1:3306/student_score...
```

---

## 8. 配置项（可选）

默认连接 `127.0.0.1:3306/student_score`，用户 `root`，密码 `2562498065r`。
建议通过 JVM 参数或环境变量覆盖，不要直接改代码：

| 配置 | JVM 参数 | 环境变量 |
|---|---|---|
| JDBC URL | `-Dscore.db.url=...` | `SCORE_DB_URL` |
| 用户名 | `-Dscore.db.user=...` | `SCORE_DB_USER` |
| 密码 | `-Dscore.db.password=...` | `SCORE_DB_PASSWORD` |

写入 Tomcat 的 `setenv.sh`：

```bash
cat >> /opt/tomcat9/bin/setenv.sh <<'EOF'
export SCORE_DB_URL="jdbc:mysql://127.0.0.1:3306/student_score?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true"
export SCORE_DB_USER="root"
export SCORE_DB_PASSWORD="你的密码"
EOF
```

修改后重启 Tomcat9。

---

## 9. 常见问题（Troubleshooting）

### 9.1 `ClassNotFoundException: javax.servlet.http.HttpServlet`

**原因**：部署到了 Tomcat10+，它只提供 `jakarta.servlet.*`。
**解决**：改用 Tomcat9（本项目基线）。

### 9.2 `ERROR 1698 (28000): Access denied for user 'root'@'localhost'`

**原因**：root 仍使用 `auth_socket` 插件。
**解决**：

```sql
ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY '你的密码';
FLUSH PRIVILEGES;
```

### 9.3 `Access denied for user 'root'@'localhost' (using password: YES)`

**原因**：密码错误，或 `root@127.0.0.1` 与 `root@localhost` 不匹配。
**解决**：确认密码；必要时创建 `root@'127.0.0.1'` 或专用应用账号并授权。

### 9.4 访问 404

**检查**：

- WAR 是否在 `/opt/tomcat9/webapps/`；
- 是否已解压出 `student-score-manager/` 目录；
- 访问路径是否为 `/student-score-manager/`（区分大小写）；
- 查看 `catalina.out` 是否有部署失败日志。

### 9.5 端口 8080 被占用

```bash
sudo ss -lntp | grep ':8080'
```

停掉占用进程，或修改 `/opt/tomcat9/conf/server.xml` 中的 Connector 端口。

### 9.6 中文乱码

- 项目源码、JSP、数据库均为 UTF-8；
- JDBC URL 已带 `characterEncoding=UTF-8`；
- MySQL 库/表使用 `utf8mb4`；
- 检查 Tomcat 启动参数是否设置了错误的 `file.encoding`。

### 9.7 数据库连接失败

```bash
mysql -h127.0.0.1 -uroot -p你的密码 -e "SELECT 1;"
```

确认 MySQL 正在运行、端口 3306 可访问、密码正确、`student_score` 库存在。

---

## 10. 目录结构（关键文件）

```
student-score-manager/
├── pom.xml
├── DEPLOY.md
├── README.md
├── src/main/java/com/example/score/
│   ├── config/          # Database、DatabaseInitializer、AppContextListener
│   ├── dao/             # ClassDao、StudentDao、CourseDao、ScoreDao、UserDao
│   ├── service/         # AuthService、GradeService
│   ├── model/           # 实体与视图模型
│   ├── util/            # PasswordUtil、WebUtil、Flash
│   └── web/             # Servlet 控制器与过滤器
├── src/main/resources/db/schema.sql
└── src/main/webapp/
    ├── WEB-INF/web.xml
    ├── WEB-INF/views/   # JSP
    └── assets/          # CSS / JS / 图标
```

---

## 11. 停止与重启

```bash
# 停止
/opt/tomcat9/bin/shutdown.sh

# 启动
/opt/tomcat9/bin/startup.sh

# 重启
/opt/tomcat9/bin/shutdown.sh && sleep 2 && /opt/tomcat9/bin/startup.sh

# 查看日志
tail -f /opt/tomcat9/logs/catalina.out
```

---

## 12. 部署检查清单

- [ ] JDK 11 已安装，`java -version` 为 11
- [ ] Maven 可用，`mvn -version` 显示 Java 11
- [ ] MySQL 8 正在运行，root 可用密码登录
- [ ] `mvn clean package -DskipTests` 构建成功
- [ ] Tomcat9 已解压，`setenv.sh` 指向 JDK11
- [ ] WAR 已复制到 `/opt/tomcat9/webapps/`
- [ ] Tomcat9 启动无报错
- [ ] `curl -I http://localhost:8080/student-score-manager/` 返回 200
- [ ] 浏览器可打开登录页
- [ ] `teacher / 123456` 可登录
- [ ] 数据库 `student_score` 已自动建表并初始化

全部通过即部署成功。
