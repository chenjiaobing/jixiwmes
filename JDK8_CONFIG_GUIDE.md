# JDK 8 环境配置指南

**JDK 路径**: `C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot`  
**更新时间**: 2026-04-01

---

## ✅ **已完成的配置**

### 1. **启动脚本已更新**

以下脚本已经配置为使用指定的 JDK 8 路径:

#### ✅ `start-all.bat` (批处理脚本)

```batch
:: 设置 JDK8 路径
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%

:: 使用指定路径的 Java
"%JAVA_HOME%\bin\java.exe" -version
```

#### ✅ `start-all-services-jdk8.ps1` (PowerShell 脚本)

```powershell
# 设置 JDK8 路径
$JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot"
$JAVA_BIN = "$JAVA_HOME\bin\java.exe"

# 检查 Java 环境
if (Test-Path $JAVA_BIN) {
    & $JAVA_BIN -version
}
```

---

## 🎯 **使用方法**

### 方式一：直接使用脚本 (推荐) ⭐⭐⭐⭐⭐

现在您可以直接运行启动脚本，无需手动配置环境变量:

```bash
# 双击运行
d:\项目代码\jixiwmes\start-all.bat

# 或者 PowerShell
cd d:\项目代码\jixiwmes
.\start-all-services-jdk8.ps1
```

**优点**:
- ✅ 自动使用正确的 JDK 8
- ✅ 无需配置环境变量
- ✅ 不受系统 Java 版本影响

---

### 方式二：配置系统环境变量 (可选)

如果您希望在所有地方都能使用这个 JDK 8，建议配置环境变量。

#### Step 1: 打开环境变量设置

```
右键"此电脑" → "属性" → "高级系统设置" → "环境变量"
```

---

#### Step 2: 新建 JAVA_HOME

在"系统变量"区域:
```
点击"新建":
变量名：JAVA_HOME
变量值：C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot
```

---

#### Step 3: 更新 Path

在"系统变量"区域找到 `Path`:
```
编辑 Path:
新建：%JAVA_HOME%\bin
```

---

#### Step 4: 验证配置

打开新的命令行窗口:

```bash
java -version
```

应该看到:
```
openjdk version "1.8.0_482"
OpenJDK Runtime Environment (Temurin)(build 1.8.0_482-b08)
OpenJDK 64-Bit Server VM (build 25.482-b08, mixed mode)
```

---

## 🔍 **验证 JDK 配置**

### 快速验证命令

```powershell
# 1. 检查 Java 版本
java -version

# 2. 检查 Java 路径
where java

# 3. 检查 JAVA_HOME
echo %JAVA_HOME%

# 4. 编译测试
javac -version
```

---

### 详细验证

创建测试文件 `TestJava.java`:

```java
public class TestJava {
    public static void main(String[] args) {
        System.out.println("Java Version: " + System.getProperty("java.version"));
        System.out.println("Java Vendor: " + System.getProperty("java.vendor"));
        System.out.println("Java Home: " + System.getProperty("java.home"));
    }
}
```

编译并运行:

```bash
javac TestJava.java
java TestJava
```

期望输出:
```
Java Version: 1.8.0_482
Java Vendor: Eclipse Adoptium
Java Home: C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot
```

---

## 📊 **JDK 信息**

### 当前配置的 JDK

| 属性 | 值 |
|------|-----|
| **路径** | `C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot` |
| **版本** | JDK 8 (1.8.0_482) |
| **供应商** | Eclipse Adoptium |
| **虚拟机** | HotSpot |
| **架构** | 64 位 |

---

### 兼容性说明

✅ **适用于本项目**: JIXIWMS 微服务项目必须使用 JDK 8

⚠️ **其他项目**: 如果您的其他项目需要不同版本的 JDK，建议:
- 使用脚本中指定的绝对路径
- 或者使用工具如 [jEnv](https://www.jenv.be/) 管理多版本 JDK

---

## 🐛 **常见问题**

### Q1: 提示"找不到 Java"

**原因**: 环境变量未生效或路径错误

**解决方案**:
```bash
# 方案 1: 重新打开命令行窗口
# 关闭所有已打开的 cmd/PowerShell，重新打开

# 方案 2: 刷新环境变量
refreshenv  # 如果有 Chocolatey

# 方案 3: 使用完整路径
"C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot\bin\java.exe" -version
```

---

### Q2: 多个 Java 版本冲突

**现象**: 系统中安装了多个 Java 版本

**解决方案**:
```bash
# 查看当前使用的 Java
where java

# 如果显示多个路径，第一个就是当前使用的
# 例如:
# C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot\bin\java.exe  ← 使用这个
# C:\Program Files\Java\jdk-11\bin\java.exe  ← 这个会被忽略
```

**永久解决**:
1. 编辑环境变量 Path
2. 确保 `%JAVA_HOME%\bin` 在其他 Java 路径之前
3. 或者直接删除其他 Java 路径

---

### Q3: Maven 使用错误的 JDK

**现象**: `mvn -version` 显示的 Java 版本不是 1.8

**解决方案**:

**方案 A: 配置 MAVEN_OPTS**
```bash
# 在环境变量中添加:
MAVEN_OPTS=-Djava.home="C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot"
```

**方案 B: 修改 Maven 配置**
编辑 `settings.xml`,添加:
```xml
<profiles>
  <profile>
    <id>jdk-1.8</id>
    <properties>
      <maven.compiler.source>1.8</maven.compiler.source>
      <maven.compiler.target>1.8</maven.compiler.target>
    </properties>
  </profile>
</profiles>
```

---

## 📝 **Maven 构建配置**

项目中的 Maven 配置已经指定使用 JDK 8:

### pom.xml 配置

```xml
<properties>
    <maven.compiler.source>1.8</maven.compiler.source>
    <maven.compiler.target>1.8</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
```

### 构建命令

```bash
# 使用 JDK 8 编译
mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8
```

---

## 🎯 **最佳实践**

### 1. 使用启动脚本

强烈建议使用提供的启动脚本:
- ✅ `start-all.bat`
- ✅ `start-all-services-jdk8.ps1`

这些脚本已经硬编码了正确的 JDK 路径，不会受到环境变量的影响。

---

### 2. IDEA 配置

如果您使用 IDEA 开发:

**配置项目 JDK**:
```
File → Project Structure → Project → Project SDK
→ 选择或添加：1.8 Eclipse Adoptium
```

**配置 Maven**:
```
File → Settings → Build, Execution, Deployment → Build Tools → Maven
→ Runner JRE: 选择 1.8
```

---

### 3. 多版本管理

如果您需要管理多个 JDK 版本:

**推荐使用 jEnv (Windows)**:
```bash
# 安装 jEnv
choco install jenv

# 添加 JDK
jenv add "C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot"
jenv add "C:\Program Files\Java\jdk-11"

# 切换版本
jenv global 1.8  # 全局使用 JDK 8
jenv local 1.8   # 当前目录使用 JDK 8
```

---

## 📚 **相关文档**

- 📖 [启动指南](STARTUP_GUIDE_JDK8.md) - 完整的启动教程
- 📖 [错误修复指南](STARTUP_TROUBLESHOOTING.md) - 常见问题排查
- 📖 [Gateway 配置](java/base-cloud-module/base-cloud-gateway/GATEWAY_CONFIG_SUMMARY.md) - Gateway 配置详解

---

## ✅ **总结**

### 已完成的工作

- ✅ 更新 `start-all.bat` 使用指定 JDK 8 路径
- ✅ 更新 `start-all-services-jdk8.ps1` 使用指定 JDK 8 路径
- ✅ 创建了本配置指南

### 下一步

1. **立即测试**: 运行启动脚本验证 JDK 配置
   ```bash
   d:\项目代码\jixiwmes\start-all.bat
   ```

2. **(可选) 配置环境变量**: 如果希望全局使用此 JDK

3. **开始开发**: 享受稳定的 JDK 8 环境!

---

**配置状态**: ✅ **已完成**  
**JDK 路径**: `C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot`  
**下次检查**: 如遇问题，请参考本文档
