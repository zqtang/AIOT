package com.aiot.visual.service;

import com.aiot.visual.dto.DashboardCreateDTO;
import com.aiot.visual.dto.DashboardDetailDTO;
import com.aiot.visual.dto.ChartDataDTO;
import com.aiot.common.core.page.PageResult;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务接口
 * 定义仪表盘管理和数据查询业务逻辑
 */
public interface DashboardService {
    
    /**
     * 创建仪表盘
     * @param dto 创建请求
     * @return 仪表盘ID
     */
    Long createDashboard(DashboardCreateDTO dto);
    
    /**
     * 更新仪表盘
     * @param id 仪表盘ID
     * @param dto 更新请求
     */
    void updateDashboard(Long id, DashboardCreateDTO dto);
    
    /**
     * 删除仪表盘
     * @param id 仪表盘ID
     */
    void deleteDashboard(Long id);
    
    /**
     * 获取仪表盘详情
     * @param id 仪表盘ID
     * @return 仪表盘详情
     */
    DashboardDetailDTO getDashboard(Long id);
    
    /**
     * 查询仪表盘列表
     * @param dashboardName 仪表盘名称
     * @param isPublic 是否公开
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 仪表盘分页列表
     */
    PageResult<DashboardDetailDTO> listDashboards(String dashboardName, Integer isPublic, Integer pageNum, Integer pageSize);
    
    /**
     * 查询图表数据
     * @param deviceId 设备ID
     * @param metricNames 指标名称列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param interval 时间间隔
     * @return 图表数据
     */
    ChartDataDTO queryChartData(String deviceId, List<String> metricNames, Long startTime, Long endTime, String interval);
    
    /**
     * 获取设备实时数据
     * @param deviceId 设备ID
     * @return 实时数据
     */
    Map<String, Object> getDeviceRealTimeData(String deviceId);
    
    /**
     * 获取统计数据
     * @param type 统计类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    Map<String, Object> getStatistics(String type, Long startTime, Long endTime);
}