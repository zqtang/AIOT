# ============================================
# AIOT平台后端Dockerfile
# ============================================
# 描述: AIOT平台Spring Cloud微服务后端容器化配置
# 构建阶段: 使用多阶段构建，Maven构建 + JRE运行

# ============================================
# 第一阶段: 构建阶段
# ============================================
# 使用Maven 3.9 + Eclipse Temurin JDK 17镜像作为构建环境
# Alpine基础镜像体积小、安全性高
FROM maven:3.9-eclipse-temurin-17-alpine AS build

# 设置工作目录
WORKDIR /app

# ============================================
# Maven依赖配置
# ============================================
# 设置Maven镜像仓库加速下载（阿里云镜像）
RUN sed -i 's/dl-cdn.alpinelinux.org/mirrors.aliyun.com/g' /etc/apk/repositories

# ============================================
# 复制POM文件
# ============================================
# 先复制pom.xml，利用Docker缓存层加速构建
COPY pom.xml ./

# ============================================
# 复制微服务模块源码
# ============================================
# 复制公共模块
COPY aiot-common ./aiot-common
# 复制网关模块
COPY aiot-gateway ./aiot-gateway
# 复制设备管理模块
COPY aiot-device ./aiot-device
# 复制数据处理模块
COPY aiot-data ./aiot-data
# 复制规则引擎模块
COPY aiot-rule ./aiot-rule
# 复制告警管理模块
COPY aiot-alarm ./aiot-alarm
# 复制用户管理模块
COPY aiot-user ./aiot-user
# 复制可视化模块
COPY aiot-visual ./aiot-visual

# ============================================
# 后端依赖预下载
# ============================================
# 预下载Maven依赖，加速后续构建
# 使用mvn help:system下载依赖但不构建
RUN mvn dependency:go-offline -B

# ============================================
# 执行Maven构建
# ============================================
# 构建所有模块并跳过测试
# -B: 批处理模式
# -DskipTests: 跳过单元测试
# -U: 强制更新依赖
RUN mvn clean package -B -DskipTests -U

# ============================================
# 第二阶段: 运行阶段
# ============================================
# 使用Eclipse Temurin JRE 17 Alpine镜像作为运行时环境
# JRE比JDK体积小很多，只包含运行时需要的内容
FROM eclipse-temurin:17-jre-alpine

# ============================================
# 安全增强配置
# ============================================
# 创建非root用户运行应用（安全性最佳实践）
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# 设置工作目录
WORKDIR /app

# ============================================
# 文件权限配置
# ============================================
# 创建应用目录并设置权限
RUN mkdir -p /app/logs /app/temp && chown -R appuser:appgroup /app

# ============================================
# 复制构建产物
# ============================================
# 从构建阶段复制Spring Boot JAR包
# 这里以gateway模块为例，实际可根据架构选择需要的服务
COPY --from=build /app/aiot-gateway/target/*.jar app.jar

# 复制日志配置文件
COPY deploy/docker/logback-spring.xml /app/logback-spring.xml

# ============================================
# 环境变量配置
# ============================================
# 设置JVM初始堆内存
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Xmn256m"
# 设置Spring环境
ENV SPRING_PROFILES_ACTIVE=prod
# 设置时区
ENV TZ=Asia/Shanghai

# ============================================
# 端口暴露
# ============================================
# 暴露Spring Boot默认端口
EXPOSE 8080

# ============================================
# 健康检查配置
# ============================================
# 使用wget检查应用健康状态
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# ============================================
# 用户切换
# ============================================
# 切换到非root用户运行应用
USER appuser

# ============================================
# 启动命令
# ============================================
# 使用entrypoint执行启动命令，确保环境变量生效
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

# ============================================
# JVM优化参数说明
# ============================================
# -Xms512m: JVM初始堆内存
# -Xmx1024m: JVM最大堆内存
# -Xmn256m: 年轻代大小
# -XX:+UseG1GC: 使用G1垃圾收集器
# -XX:+HeapDumpOnOutOfMemoryError: 内存溢出时生成堆转储文件

# ============================================
# 镜像元数据
# ============================================
LABEL maintainer="AIOT DevOps Team"
LABEL description="AIOT Platform Backend Application"
LABEL version="1.0.0"
