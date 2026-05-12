#!/bin/bash
# ============================================
# AIOT平台停止脚本
# ============================================
# 功能: 优雅停止AIOT平台所有Docker容器
# 说明: 停止前会等待容器正常关闭，不会强制kill

# 设置脚本退出模式
set -e

# ============================================
# 颜色定义
# ============================================
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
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
# 停止Docker-Compose函数
# ============================================
stop_docker_compose() {
    print_message "$BLUE" "正在停止AIOT平台所有服务..."
    print_line

    # 获取脚本所在目录
    SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
    PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

    # 切换到项目根目录
    cd "$PROJECT_DIR"

    # 停止并删除容器，但保留数据卷
    docker-compose down

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ AIOT平台已成功停止"
    else
        print_message "$RED" "✗ 停止过程中出现错误"
        exit 1
    fi
}

# ============================================
# 强制停止函数（备选）
# ============================================
force_stop() {
    print_message "$YELLOW" "正在强制停止AIOT平台..."
    print_line

    # 获取脚本所在目录
    SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
    PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

    # 切换到项目根目录
    cd "$PROJECT_DIR"

    # 强制停止并删除容器
    docker-compose down --remove-orphans

    print_message "$YELLOW" "注意: 使用强制停止，数据卷可能未正确清理"
}

# ============================================
# 清理函数（可选）
# ============================================
cleanup_volumes() {
    print_message "$YELLOW" "正在清理数据卷（可选）..."
    print_line

    read -p "是否删除所有数据卷？（此操作不可恢复，输入YES确认）: " confirm

    if [ "$confirm" = "YES" ]; then
        print_message "$RED" "开始删除所有AIOT数据卷..."

        # 删除AIOT相关的数据卷
        docker volume rm $(docker volume ls -qf name=aiot) 2>/dev/null || true

        print_message "$GREEN" "✓ 数据卷清理完成"
    else
        print_message "$BLUE" "跳过数据卷清理"
    fi
}

# ============================================
# 显示停止前的状态
# ============================================
show_status_before_stop() {
    print_message "$BLUE" "当前容器运行状态:"
    print_line
    echo ""

    docker ps --filter "name=aiot-" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

    echo ""
}

# ============================================
# 主函数
# ============================================
main() {
    clear
    print_line
    print_message "$YELLOW" "  AIOT工业物联网平台 - 停止脚本"
    print_message "$YELLOW" "  版本: 1.0.0"
    print_line
    echo ""

    # 检查Docker是否安装
    if ! command -v docker &> /dev/null; then
        print_message "$RED" "错误: Docker未安装"
        exit 1
    fi

    # 显示当前状态
    show_status_before_stop

    # 确认是否停止
    read -p "确认停止AIOT平台所有服务？(y/n): " confirm

    if [ "$confirm" != "y" ] && [ "$confirm" != "Y" ]; then
        print_message "$BLUE" "操作已取消"
        exit 0
    fi

    echo ""

    # 执行停止
    stop_docker_compose

    echo ""

    # 显示停止后的状态
    print_message "$BLUE" "停止后容器状态:"
    print_line
    echo ""

    docker ps --filter "name=aiot-" --format "table {{.Names}}\t{{.Status}}"

    echo ""

    print_line
    print_message "$GREEN" "✓ AIOT平台已完全停止"
    print_line
    echo ""
    print_message "$YELLOW" "数据卷状态:"
    echo "  所有数据卷已保留，可使用以下命令查看:"
    echo "  docker volume ls | grep aiot"
    echo ""
    print_message "$YELLOW" "提示:"
    echo "  如需完全清理，请运行: ./deploy/scripts/stop-all.sh --clean"
    echo "  如需重新启动，请运行: ./deploy/scripts/start-all.sh"
    echo ""
}

# ============================================
# 脚本入口
# ============================================
# 处理命令行参数
if [ "$1" = "--clean" ]; then
    # 显示警告
    echo ""
    print_message "$RED" "警告: 此操作将删除所有数据！"
    echo ""

    main

    # 询问是否清理数据卷
    cleanup_volumes
elif [ "$1" = "--force" ]; then
    # 强制停止
    force_stop
else
    # 正常停止
    main
fi
