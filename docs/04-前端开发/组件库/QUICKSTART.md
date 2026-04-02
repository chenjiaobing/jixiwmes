# JIXIWMS 微服务 - 5 分钟快速开始

## 🚀 快速启动（推荐 Docker Compose）

### 前置条件检查

```bash
# 检查 Docker 版本
docker --version
# 应显示：Docker version 20.10.x+

# 检查 Docker Compose 版本
docker-compose --version
# 应显示：docker-compose version 1.29.x+
```

### 一键启动所有服务

```bash
# 1. 进入项目目录
cd d:\项目代码\jixiwmes\java

# 2. 启动所有基础设施和微服务
docker-compose up -d

# 3. 查看服务状态
docker-compose ps

# 4. 查看日志（可选）
docker-compose logs -f wms-gateway
```

### 验证服务是否正常

**访问 Nacos 控制台**:
```
URL: http://localhost:8848/nacos
用户名：nacos
密码：nacos
```

**查看服务注册情况**:
- 登录后点击"服务管理" -> "服务列表"
- 应该能看到已注册的服务：wms-basic-service, wms-gateway 等

**访问 Sentinel 控制台**:
```
URL: http://localhost:8858
用户名：sentinelAdmin
密码：sentinelAdmin
```

**访问 WMS Gateway Swagger**:
```
URL: http://localhost:8080/doc.html
```

**测试 API 接口**:
```bash
# 查询仓位信息
curl http://localhost:8080/wms/basic/api/base/bin/BIN001

# 返回示例:
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "result": {
    "binNo": "BIN001",
    "binName": "A 区 -01 行 -01 列 -01 层",
    ...
  }
}
```

## 💻 开发模式启动（手动部署）

### 1. 启动基础设施

```bash
# 只启动基础设施服务
docker-compose up -d nacos mysql redis sentinel skywalking-oap skywalking-ui
```

### 2. 编译项目

```bash
cd d:\项目代码\jixiwmes\java

# Maven 清理安装
mvn clean install -DskipTests

# 或者单独编译某个模块
mvn clean package -pl wms-basic-service -am -DskipTests
```

### 3. 启动 WMS Gateway

```bash
cd wms-gateway

# Windows PowerShell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:NACOS_SERVER_ADDR="127.0.0.1:8848"
$env:REDIS_HOST="127.0.0.1"
$env:SENTINEL_DASHBOARD="127.0.0.1:8858"
java -jar target/wms-gateway.jar

# 或者使用命令行参数
java -jar target/wms-gateway.jar \
  --spring.profiles.active=dev \
  --NACOS_SERVER_ADDR=127.0.0.1:8848 \
  --REDIS_HOST=127.0.0.1 \
  --SENTINEL_DASHBOARD=127.0.0.1:8858
```

### 4. 启动 WMS Basic Service

```bash
cd wms-basic-service

# Windows PowerShell
$env:SPRING_PROFILES_ACTIVE="dev"
$env:NACOS_SERVER_ADDR="127.0.0.1:8848"
$env:MYSQL_HOST="127.0.0.1"
$env:MYSQL_PASSWORD="root123"
$env:REDIS_HOST="127.0.0.1"
java -jar target/wms-basic-service.jar
```

## 📊 服务访问地址汇总

| 服务 | URL | 说明 |
|------|-----|------|
| **基础设施** | | |
| Nacos 控制台 | http://localhost:8848/nacos | 服务注册与配置中心 |
| Sentinel 控制台 | http://localhost:8858 | 流量治理监控 |
| SkyWalking UI | http://localhost:8088 | 链路追踪系统 |
| **WMS 微服务** | | |
| WMS Gateway | http://localhost:8080 | 统一网关入口 |
| WMS 基础数据 | http://localhost:8081 | 基础数据服务 |
| WMS 基础数据 Swagger | http://localhost:8081/doc.html | API 文档 |
| WMS Gateway Swagger | http://localhost:8080/doc.html | 聚合 API 文档 |

## 🔧 常用命令

### Docker 相关

```bash
# 查看所有运行中的容器
docker ps

# 查看所有容器（包括停止的）
docker ps -a

# 查看容器日志
docker logs -f <container_id>

# 进入容器内部
docker exec -it <container_id> bash

# 重启某个服务
docker-compose restart wms-gateway

# 停止所有服务
docker-compose down

# 删除所有容器和数据卷（谨慎使用！）
docker-compose down -v
```

### MySQL 相关

```bash
# 连接 MySQL
docker exec -it mysql-master mysql -uroot -proot123

# 查看数据库
SHOW DATABASES;

# 使用 wms_basic 数据库
USE wms_basic;

# 查看表
SHOW TABLES;

# 查询仓位数据
SELECT * FROM base_bin LIMIT 10;
```

### Redis 相关

```bash
# 进入 Redis CLI
docker exec -it redis-master redis-cli

# 查看所有 key
KEYS *

# 查看某个 key
GET mykey

# 退出
exit
```

## 🐛 故障排查

### 问题 1: 服务启动失败

**症状**: 服务无法启动，报错"Connection refused"

**解决方案**:
```bash
# 1. 检查 Nacos 是否正常运行
docker ps | grep nacos

# 2. 查看 Nacos 日志
docker logs nacos-standalone

# 3. 测试网络连通性
docker exec wms-gateway ping nacos-standalone
```

### 问题 2: 数据库连接失败

**症状**: 启动时报数据库连接错误

**解决方案**:
```bash
# 1. 检查 MySQL 是否启动
docker ps | grep mysql

# 2. 查看 MySQL 日志
docker logs mysql-master

# 3. 测试数据库连接
docker exec -it mysql-master mysql -uroot -proot123 -e "SHOW DATABASES;"
```

### 问题 3: 服务注册不到 Nacos

**症状**: Gateway 控制台看不到其他服务

**解决方案**:
```bash
# 1. 检查服务是否正常启动
docker ps | grep wms

# 2. 查看服务日志
docker logs wms-basic-service

# 3. 登录 Nacos 控制台查看
# http://localhost:8848/nacos -> 服务管理 -> 服务列表
```

## 📝 下一步

完成快速启动后，建议继续以下操作:

1. **阅读完整文档**:
   - [微服务重构方案](MICROSERVICE_REFACTORING_PLAN.md)
   - [部署运维指南](DEPLOYMENT_GUIDE.md)
   - [实施总结](IMPLEMENTATION_SUMMARY.md)

2. **开发第一个功能**:
   - 参考 Feign Client 示例代码
   - 创建新的业务接口
   - 编写单元测试

3. **了解监控体系**:
   - 配置 Prometheus 监控指标
   - 设置 Grafana 仪表盘
   - 配置告警规则

4. **学习最佳实践**:
   - 分布式事务处理
   - 服务降级和熔断
   - 性能优化技巧

## 📞 获取帮助

- **技术文档**: 查看项目根目录的 README.md
- **API 文档**: http://localhost:8080/doc.html
- **问题反馈**: GitHub Issues
- **技术支持**: support@jixiwmes.com

---

**祝您使用愉快！** 🎉
