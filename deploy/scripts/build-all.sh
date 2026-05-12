#!/bin/bash
# ============================================
# AIOT平台一键构建脚本
# ============================================
# 功能: 构建AIOT平台所有Docker镜像
# 适用环境: 生产环境

# 设置脚本退出模式
# -e: 命令失败时立即退出
# -u: 使用未定义的变量时报错
set -e

# ============================================
# 颜色定义（用于终端输出）
# ============================================
RED='\033[0;31m'      # 红色 - 错误
GREEN='\033[0;32m'    # 绿色 - 成功
YELLOW='\033[1;33m'   # 黄色 - 警告
BLUE='\033[0;34m'     # 蓝色 - 信息
NC='\033[0m'          # 无色 - 重置

# ============================================
# 打印带颜色的消息
# ============================================
print_message() {
    local color=$1
    local message=$2
    echo -e "${color}${message}${NC}"
}

# ============================================
# 打印分隔线
# ============================================
print_line() {
    echo "=================================================="
}

# ============================================
# 主机构建函数
# ============================================
build_backend() {
    print_message "$BLUE" "正在构建AIOT后端服务镜像..."
    print_line

    cd "$(dirname "$0")/.."

    # 构建后端Docker镜像
    docker build \
        --tag aiot-backend:latest \
        --file aiot-platform/Dockerfile \
        ./aiot-platform

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ AIOT后端服务镜像构建成功"
    else
        print_message "$RED" "✗ AIOT后端服务镜像构建失败"
        exit 1
    fi
}

# ============================================
# 前端构建函数
# ============================================
build_frontend() {
    print_message "$BLUE" "正在构建AIOT前端服务镜像..."
    print_line

    cd "$(dirname "$0")/.."

    # 构建前端Docker镜像
    docker build \
        --tag aiot-frontend:latest \
        --file aiot-web/Dockerfile \
        ./aiot-web

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ AIOT前端服务镜像构建成功"
    else
        print_message "$RED" "✗ AIOT前端服务镜像构建失败"
        exit 1
    fi
}

# ============================================
# 显示构建进度
# ============================================
show_progress() {
    print_message "$BLUE" "AIOT平台镜像构建进度"
    print_line
    echo "1. AIOT后端服务 (Spring Cloud微服务)"
    echo "2. AIOT前端服务 (Vue.js + Nginx)"
    echo ""
}

# ============================================
# 主函数
# ============================================
main() {
    clear
    print_line
    print_message "$YELLOW" "  AIOT工业物联网平台 - Docker镜像构建脚本"
    print_message "$YELLOW" "  版本: 1.0.0"
    print_line
    echo ""

    # 显示构建进度
    show_progress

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

    print_message "$GREEN" "环境检查通过，开始构建..."
    echo ""

    # 构建后端镜像
    build_backend
    echo ""

    # 构建前端镜像
    build_frontend
    echo ""

    # 显示构建完成信息
    print_line
    print_message "$GREEN" "✓ AIOT平台所有镜像构建完成！"
    print_line
    echo ""
    echo "构建的镜像列表:"
    docker images | grep aiot
    echo ""
    print_message "$YELLOW" "下一步操作:"
    print_message "$YELLOW" "  启动平台: ./deploy/scripts/start-all.sh"
    print_message "$YELLOW" "  查看日志: docker-compose logs -f"
    print_message "$YELLOW" "  停止平台: ./deploy/scripts/stop-all.sh"
    echo ""
}

# ============================================
# 脚本入口
# ============================================
main "$@"
