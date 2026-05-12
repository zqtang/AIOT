#!/bin/bash
# ============================================
# AIOT平台一键启动脚本
# ============================================
# 功能: 启动AIOT平台所有Docker容器
# 适用环境: 生产环境

# 设置脚本退出模式
set -e

# ============================================
# 颜色定义
# ============================================
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

# ============================================
# 打印函数
# ============================================
print_message() {
    local color=$1
    local message=$2
    echo -e "${color}${message}${NC}"
}

print_line() {
    echo "=================================================="
}

# ============================================
# Docker-Compose启动函数
# ============================================
start_docker_compose() {
    local compose_file=$1
    local env_name=$2

    print_message "$BLUE" "正在使用 $env_name 启动AIOT平台..."
    print_line

    # 使用指定compose文件启动
    docker-compose -f "$compose_file" up -d

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ $env_name 启动命令执行成功"
    else
        print_message "$RED" "✗ $env_name 启动失败"
        exit 1
    fi
}

# ============================================
# 等待服务健康检查
# ============================================
wait_for_healthy() {
    print_message "$BLUE" "正在等待服务启动并检查健康状态..."
    print_line

    local max_wait=300  # 最大等待时间（秒）
    local waited=0

    # 等待关键服务健康
    while [ $waited -lt $max_wait ]; do
        # 检查MySQL
        if docker inspect --format='{{.State.Health.Status}}' aiot-mysql 2>/dev/null | grep -q "healthy"; then
            print_message "$GREEN" "  ✓ MySQL服务已就绪"
            break
        fi
        echo -n "."
        sleep 2
        waited=$((waited + 2))
    done

    echo ""
    print_message "$GREEN" "服务健康检查完成"
}

# ============================================
# 显示服务访问信息
# ============================================
show_access_info() {
    print_line
    print_message "$CYAN" "  AIOT工业物联网平台已成功启动！"
    print_line
    echo ""
    print_message "$YELLOW" "服务访问地址:"
    echo ""
    echo "  ┌─────────────────────────────────────────────┐"
    echo "  │  服务名称          │  访问地址              │"
    echo "  ├─────────────────────────────────────────────┤"
    echo "  │  AIOT前端          │  http://localhost      │"
    echo "  │  Nacos控制台       │  http://localhost:8848/nacos  │"
    echo "  │  API网关           │  http://localhost:8080  │"
    echo "  │  MySQL数据库       │  localhost:3306        │"
    echo "  │  Redis缓存         │  localhost:6379        │"
    echo "  │  Kafka消息队列     │  localhost:9092        │"
    echo "  │  InfluxDB时序库    │  localhost:8086        │"
    echo "  └─────────────────────────────────────────────┘"
    echo ""
    print_message "$YELLOW" "默认账号信息:"
    echo ""
    echo "  ┌─────────────────────────────────────────────┐"
    echo "  │  服务              │  账号/密码              │"
    echo "  ├─────────────────────────────────────────────┤"
    echo "  │  Nacos控制台       │  nacos / nacos         │"
    echo "  │  MySQL数据库       │  aiot_user / aiot_password_2024 │"
    echo "  │  Redis             │  (密码认证)            │"
    echo "  │  InfluxDB          │  admin / aiot_influxdb_2024    │"
    echo "  └─────────────────────────────────────────────┘"
    echo ""
}

# ============================================
# 容器状态检查函数
# ============================================
check_container_status() {
    print_message "$BLUE" "正在检查容器运行状态..."
    print_line
    echo ""

    # 检查所有容器状态
    docker ps --filter "name=aiot-" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

    echo ""
}

# ============================================
# 主函数
# ============================================
main() {
    clear
    print_line
    print_message "$YELLOW" "  AIOT工业物联网平台 - 一键启动脚本"
    print_message "$YELLOW" "  版本: 1.0.0"
    print_line
    echo ""

    # 检查Docker是否安装
    if ! command -v docker &> /dev/null; then
        print_message "$RED" "错误: Docker未安装，请先安装Docker"
        exit 1
    fi

    # 检查Docker是否运行
    if ! docker info &> /dev/null; then
        print_message "$RED" "错误: Docker未运行，请先启动Docker服务"
        exit 1
    fi

    # 检查docker-compose是否安装
    if ! command -v docker-compose &> /dev/null; then
        print_message "$RED" "错误: docker-compose未安装，请先安装docker-compose"
        exit 1
    fi

    # 获取脚本所在目录
    SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
    PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

    # 切换到项目根目录
    cd "$PROJECT_DIR"

    # 检查docker-compose文件是否存在
    if [ ! -f "docker-compose.yml" ]; then
        print_message "$RED" "错误: docker-compose.yml文件不存在"
        exit 1
    fi

    print_message "$GREEN" "环境检查通过，开始启动AIOT平台..."
    echo ""

    # 停止已有容器（如有）
    print_message "$YELLOW" "正在停止已有容器..."
    docker-compose down 2>/dev/null || true

    # 启动所有服务
    start_docker_compose "docker-compose.yml" "生产环境配置"

    # 等待服务健康
    wait_for_healthy

    # 检查容器状态
    check_container_status

    # 显示访问信息
    show_access_info

    print_message "$GREEN" "启动完成！"
    echo ""
    print_message "$YELLOW" "常用命令:"
    echo "  查看日志: docker-compose logs -f [服务名]"
    echo "  进入容器: docker exec -it [容器名] /bin/sh"
    echo "  停止服务: ./deploy/scripts/stop-all.sh"
    echo "  备份数据: ./deploy/scripts/backup.sh"
    echo ""
}

# ============================================
# 脚本入口
# ============================================
main "$@"
