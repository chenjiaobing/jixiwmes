# WMS 自动化功能部署检查清单

## 📋 部署前准备

### 一、环境检查

#### 1.1 开发环境

- [ ] Node.js 版本 ≥ 14.x
- [ ] npm/yarn/pnpm 已安装
- [ ] IDE（VSCode/WebStorm）已配置
- [ ] Git 版本控制已配置
- [ ] 浏览器开发者工具可用

**检查命令**:
```bash
node -v
npm -v
git --version
```

---

#### 1.2 测试环境

- [ ] 测试服务器已就绪
- [ ] 测试数据库已初始化
- [ ] 后端服务已启动
- [ ] 网络连通性正常
- [ ] 测试账号已准备

**访问地址**: 
- 前端：http://test-server:端口
- 后端 API: http://api-server:端口
- 数据库：host:port

---

#### 1.3 生产环境

- [ ] 生产服务器已就绪
- [ ] 域名已解析
- [ ] SSL 证书已配置（如需要）
- [ ] CDN 已配置（可选）
- [ ] 监控告警已配置
- [ ] 备份策略已制定

---

## 二、数据库配置

### 2.1 表结构变更

执行以下 SQL 脚本扩展现有表：

```sql
-- 1. 扩展 base_yuku_conf 表
ALTER TABLE base_yuku_conf 
ADD COLUMN rule_type VARCHAR(50) COMMENT '规则类型',
ADD COLUMN forecast_cycle VARCHAR(20) COMMENT '预测周期',
ADD COLUMN forecast_algorithm VARCHAR(20) COMMENT '预测算法',
ADD COLUMN safety_stock_threshold DECIMAL(10,2) COMMENT '安全库存阈值',
ADD COLUMN auto_audit_amount_limit DECIMAL(10,2) COMMENT '自动审核金额上限',
ADD COLUMN min_stock_warning_line DECIMAL(10,2) COMMENT '最低库存警戒线',
ADD COLUMN max_stock_upper_limit DECIMAL(10,2) COMMENT '最高库存上限';
```

**验证**:
```sql
DESC base_yuku_conf;
-- 确认新增字段存在
```

---

### 2.2 字典数据配置

执行 `WMS_自动化功能字典配置.md` 中的 SQL 脚本：

- [ ] automation_rule_type
- [ ] forecast_cycle
- [ ] forecast_algorithm
- [ ] stock_status
- [ ] audit_status（可选）
- [ ] task_type（可选）

**验证**:
```sql
SELECT * FROM sys_dict WHERE dict_code IN ('automation_rule_type', 'forecast_cycle', ...);
SELECT * FROM sys_dict_item WHERE dict_id IN (...);
-- 确认字典项已插入
```

---

### 2.3 权限配置

在系统管理后台配置以下权限：

| 权限标识 | 权限名称 | 分配角色 |
|---------|---------|---------|
| admin:kcxxAutoWarning | 库存自动预警 | 仓库管理员 |
| admin:kcxxHealthAnalysis | 库存健康度分析 | 仓库主管 |
| admin:kcxxAutoPlan | 自动生成补货计划 | 计划员 |
| admin:jhglAutoGenerate | 计划自动生成 | 计划员 |
| admin:jhglAutoAudit | 计划批量自动审核 | 采购经理 |
| admin:rkAutoInbound | 启用自动入库 | 仓库管理员 |

**验证步骤**:
1. 登录系统管理后台
2. 进入角色管理
3. 为对应角色勾选权限
4. 保存并刷新缓存

---

## 三、前端部署

### 3.1 代码部署（开发环境）

```bash
# 1. 进入项目目录
cd rbWeb

# 2. 安装依赖（首次）
npm install
# 或
yarn install
# 或
pnpm install

# 3. 启动开发服务器
npm run dev

# 4. 访问应用
# http://localhost:端口
```

**检查项**:
- [ ] 编译无错误
- [ ] 无严重警告
- [ ] 页面可正常访问

---

### 3.2 生产打包

```bash
# 1. 清理旧的构建文件
rm -rf dist/

# 2. 执行生产构建
npm run build

# 3. 检查构建产物
ls -la dist/
```

**构建产物检查**:
- [ ] dist/ 目录生成
- [ ] index.html 存在
- [ ] static/ 目录包含 JS/CSS
- [ ] 文件大小合理（gzip 后）

---

### 3.3 部署到服务器

#### 方式一：FTP/SFTP 上传

```bash
# 使用 FTP 工具（FileZilla 等）
# 1. 连接服务器
# 2. 上传 dist/ 目录到 web 根目录
# 3. 设置文件权限
chmod -R 755 /var/www/html
```

#### 方式二：Git 自动化部署

```bash
# 在服务器上
cd /var/www/html
git pull origin main

# 安装依赖并构建
npm install
npm run build

# 重启 Nginx/Apache
systemctl restart nginx
```

#### 方式三：Docker 部署

```dockerfile
FROM node:14-alpine as build-stage
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:stable-alpine as production-stage
COPY --from=build-stage /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

```bash
# 构建镜像
docker build -t wms-frontend .

# 运行容器
docker run -d -p 80:80 wms-frontend
```

---

### 3.4 Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /var/www/html/dist;
    index index.html;

    # Gzip 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
    gzip_min_length 1000;

    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    # SPA 路由支持
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API 代理
    location /api/ {
        proxy_pass http://backend-server:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

**验证**:
```bash
# 测试 Nginx 配置
nginx -t

# 重载 Nginx
systemctl reload nginx
```

---

## 四、后端 API 对接

### 4.1 确认已有 API

以下 API 应在 wmsAnalysis.js 中已定义，需确认后端已实现：

| API 路径 | 方法 | 用途 | 状态 |
|---------|------|------|------|
| `/analysis/warning/list` | GET | 获取预警列表 | ⬜ 待确认 |
| `/analysis/warning/execute` | POST | 执行预警分析 | ⬜ 待确认 |
| `/analysis/stockHealth/execute` | POST | 执行健康度分析 | ⬜ 待确认 |
| `/analysis/replenishment/generate` | POST | 生成补货建议 | ⬜ 待确认 |
| `/analysis/demandForecast/execute` | POST | 执行需求预测 | ⬜ 待确认 |
| `/analysis/location/generate` | POST | 库位优化推荐 | ⬜ 待确认 |

**测试方法**:
```bash
# 使用 curl 或 Postman 测试
curl -X GET http://api-server/analysis/warning/list \
  -H "X-Access-Token: YOUR_TOKEN"
```

---

### 4.2 需要新增的 API

以下 API 需要后端开发：

| API 路径 | 方法 | 用途 | 优先级 |
|---------|------|------|--------|
| `/api/wms/automation/rule/save` | POST | 保存规则配置 | P0 |
| `/api/wms/automation/rule/list` | GET | 获取规则列表 | P0 |
| `/api/wms/plan/auto-generate` | POST | 自动生成计划 | P0 |
| `/api/wms/plan/auto-audit` | POST | 批量自动审核 | P0 |

**接口文档模板**:

```markdown
### 保存自动化规则配置

**URL**: POST /api/wms/automation/rule/save

**请求体**:
{
  "ruleType": "FORECAST",
  "forecastCycle": "WEEKLY",
  "forecastAlgorithm": "EXPONENTIAL",
  "safetyStockThreshold": 1.5,
  ...
}

**响应**:
{
  "success": true,
  "message": "保存成功",
  "result": {...}
}
```

---

## 五、功能验证

### 5.1 冒烟测试

部署完成后立即执行：

**BusiStockList**:
- [ ] 页面能正常打开
- [ ] 库存列表数据显示正常
- [ ] "库存健康度分析"按钮可点击
- [ ] "库存预警检查"功能正常
- [ ] "自动生成补货计划"功能正常
- [ ] "预警规则配置"跳转正常

**BaseYukuConfList**:
- [ ] 页面能正常打开
- [ ] 规则类型下拉框显示选项
- [ ] 新增规则配置可保存
- [ ] 编辑功能正常

**BusiPlanList**:
- [ ] 页面能正常打开
- [ ] "自动生成计划"按钮可点击
- [ ] "批量自动审核"功能正常
- [ ] 生成方式和审核状态列显示正确

**QuartzJobList**:
- [ ] 页面能正常打开
- [ ] "添加自动化任务模板"按钮可点击
- [ ] 任务类型列映射正确

---

### 5.2 集成验证

**完整流程测试**:
```
1. 配置规则 (BaseYukuConfList)
   ↓
2. 执行预警检查 (BusiStockList)
   ↓
3. 生成补货计划 (BusiStockList → BusiPlanList)
   ↓
4. 自动审核计划 (BusiPlanList)
   ↓
5. 配置定时任务 (QuartzJobList)
```

每个环节都需要验证：
- [ ] 数据正确传递
- [ ] 状态正确更新
- [ ] 界面上有反馈
- [ ] 无控制台错误

---

## 六、性能优化

### 6.1 前端优化

**代码分割**:
```javascript
// vue.config.js 或 vite.config.js
module.exports = {
  configureWebpack: {
    optimization: {
      splitChunks: {
        chunks: 'all',
        cacheGroups: {
          vendors: {
            name: 'chunk-vendors',
            test: /[\\/]node_modules[\\/]/,
            priority: -10,
            chunks: 'initial'
          }
        }
      }
    }
  }
}
```

**Gzip 压缩**:
```bash
# 安装 compression-webpack-plugin
npm install --save-dev compression-webpack-plugin

# 在 webpack 配置中添加
const CompressionPlugin = require('compression-webpack-plugin')

plugins: [
  new CompressionPlugin({
    test: /\.(js|css|html|svg)$/,
    threshold: 10240,
    minRatio: 0.8
  })
]
```

**图片优化**:
- [ ] 使用 WebP 格式
- [ ] 压缩图片大小
- [ ] 使用 CDN 加载图片

---

### 6.2 缓存策略

**HTTP 缓存头**:
```nginx
# 静态资源缓存 1 年
location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf)$ {
    expires 1y;
    add_header Cache-Control "public, immutable";
}

# HTML 不缓存
location ~* \.html$ {
    expires -1;
    add_header Cache-Control "no-cache, no-store, must-revalidate";
}
```

**API 缓存**:
```javascript
// 对不常变动的数据使用缓存
const config = await getAction('/base/baseYukuConf/list')
localStorage.setItem('ruleConfig', JSON.stringify(config))
```

---

## 七、监控告警

### 7.1 前端监控

**错误监控**:
```javascript
// main.js
import Vue from 'vue'

Vue.config.errorHandler = function (err, vm, info) {
  // 上报错误到监控系统
  console.error('Vue Error:', err, info)
  // 发送到 Sentry/神策等
}
```

**性能监控**:
```javascript
// 监听页面加载时间
window.addEventListener('load', () => {
  const timing = performance.timing
  const loadTime = timing.loadEventEnd - timing.navigationStart
  console.log('Page Load Time:', loadTime)
})
```

---

### 7.2 业务监控

**关键指标**:
- [ ] 每日 API 调用次数
- [ ] 预警触发频率
- [ ] 自动审核通过率
- [ ] 预测准确率
- [ ] 页面加载时长

**告警阈值**:
| 指标 | 阈值 | 告警方式 |
|-----|------|---------|
| API 错误率 | > 5% | 邮件 + 短信 |
| 页面加载时间 | > 5 秒 | 邮件 |
| 预警次数 | > 50 次/小时 | 邮件 |
| 服务器 CPU | > 80% | 短信 |

---

## 八、备份策略

### 8.1 数据库备份

```bash
# MySQL 备份脚本
#!/bin/bash
BACKUP_DIR="/backup/mysql"
DATE=$(date +%Y%m%d_%H%M%S)
mysqldump -u root -p database_name > $BACKUP_DIR/wms_$DATE.sql
# 保留最近 30 天的备份
find $BACKUP_DIR -name "*.sql" -mtime +30 -delete
```

**备份计划**:
- [ ] 每日增量备份（凌晨 2 点）
- [ ] 每周全量备份（周日凌晨）
- [ ] 每月离线备份（月初）

---

### 8.2 代码备份

```bash
# Git 远程仓库备份
git remote add backup git@backup-server:wms-frontend.git
git push backup main
```

---

## 九、回滚方案

### 9.1 快速回滚步骤

如果部署失败，执行回滚：

```bash
# 1. 停止当前服务
systemctl stop nginx

# 2. 恢复旧版本代码
cd /var/www/html
git reset --hard HEAD~1

# 3. 重新构建
npm install
npm run build

# 4. 重启服务
systemctl start nginx

# 5. 验证服务
curl http://your-domain.com
```

---

### 9.2 数据库回滚

```sql
-- 如果有表结构变更，准备回滚 SQL
ALTER TABLE base_yuku_conf 
DROP COLUMN rule_type,
DROP COLUMN forecast_cycle,
...

-- 删除新增的字典数据
DELETE FROM sys_dict_item WHERE ...
DELETE FROM sys_dict WHERE ...
```

**注意**: 执行回滚前先备份当前数据！

---

## 十、上线检查清单

### 10.1 上线前检查（Go-Live Checklist）

- [ ] 所有 P0、P1 缺陷已修复
- [ ] 测试报告已签署
- [ ] 用户手册已编写
- [ ] 运维手册已交付
- [ ] 监控系统已配置
- [ ] 备份策略已落实
- [ ] 回滚方案已验证
- [ ] 相关人员已培训

---

### 10.2 上线当天步骤

**T-1 天（前一天）**:
- [ ] 发布通知告知用户
- [ ] 确认所有人员就位
- [ ] 准备应急联系方式

**T 日（上线日）**:
```
时间安排:
22:00 - 停止服务
22:30 - 部署新版本
23:00 - 执行数据库脚本
23:30 - 启动服务
00:00 - 冒烟测试
00:30 - 验证核心功能
01:00 - 确认无问题，通知用户
```

**T+1 天（第二天）**:
- [ ] 收集用户反馈
- [ ] 监控系统运行状态
- [ ] 处理突发问题
- [ ] 记录问题和解决方案

---

### 10.3 上线后跟踪

**第一周**:
- [ ] 每日查看系统日志
- [ ] 收集用户使用反馈
- [ ] 统计功能使用率
- [ ] 优化性能瓶颈

**第一个月**:
- [ ] 输出运行报告
- [ ] 评估业务价值
- [ ] 规划后续迭代

---

## 十一、文档交付

确保以下文档已交付：

### 技术文档
- [x] WMS_自动化功能实施文档.md
- [x] WMS_自动化功能快速参考.md
- [x] WMS_自动化功能字典配置.md
- [x] WMS_自动化功能测试清单.md
- [x] WMS_自动化功能部署检查清单.md（本文档）

### 用户文档
- [ ] 用户操作手册（待编写）
- [ ] 常见问题 FAQ（待编写）
- [ ] 视频教程（可选）

### 运维文档
- [ ] 系统运维手册（待编写）
- [ ] 故障处理手册（待编写）
- [ ] 巡检清单（待编写）

---

## 十二、验收签字

### 部署验收

**部署完成确认**:
- [ ] 前端代码已部署
- [ ] 数据库脚本已执行
- [ ] 字典数据已配置
- [ ] 权限已分配
- [ ] 冒烟测试通过

**验收人员签字**:

| 角色 | 姓名 | 日期 | 意见 |
|-----|------|------|------|
| 开发负责人 | | | |
| 测试负责人 | | | |
| 运维负责人 | | | |
| 产品经理 | | | |
| 项目经理 | | | |

---

## 附录：常用命令速查

### 前端命令
```bash
# 开发环境
npm run dev

# 生产打包
npm run build

# 代码检查
npm run lint

# 运行测试
npm run test
```

### 数据库命令
```bash
# MySQL 备份
mysqldump -u root -p database > backup.sql

# MySQL 恢复
mysql -u root -p database < backup.sql
```

### 服务器命令
```bash
# Nginx
systemctl start nginx
systemctl stop nginx
systemctl restart nginx
systemctl status nginx

# 查看日志
tail -f /var/log/nginx/access.log
tail -f /var/log/nginx/error.log
```

---

**文档版本**: v1.0  
**创建日期**: 2026-03-18  
**维护人员**: 运维团队  
**审查周期**: 每次部署后更新
