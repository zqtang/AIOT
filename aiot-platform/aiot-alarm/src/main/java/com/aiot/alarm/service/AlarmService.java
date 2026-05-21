package com.aiot.alarm.service;

import com.aiot.alarm.dto.AlarmRuleCreateDTO;
import com.aiot.alarm.dto.AlarmRuleDetailDTO;
import com.aiot.alarm.dto.AlarmRecordDetailDTO;
import com.aiot.alarm.dto.AlarmStatisticsDTO;
import com.aiot.common.core.page.PageResult;

import java.util.List;

/**
 * 告警服务接口
 * 定义告警规则管理和告警处理业务逻辑
 */
public interface AlarmService {
    
    /**
     * 创建告警规则
     * @param dto 创建请求
     * @return 规则ID
     */
    Long createAlarmRule(AlarmRuleCreateDTO dto);
    
    /**
     * 更新告警规则
     * @param id 规则ID
     * @param dto 更新请求
     */
    void updateAlarmRule(Long id, AlarmRuleCreateDTO dto);
    
    /**
     * 删除告警规则
     * @param id 规则ID
     */
    void deleteAlarmRule(Long id);
    
    /**
     * 获取告警规则详情
     * @param id 规则ID
     * @return 规则详情
     */
    AlarmRuleDetailDTO getAlarmRule(Long id);
    
    /**
     * 查询告警规则列表
     * @param ruleName 规则名称
     * @param enabled 是否启用
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 规则分页列表
     */
    PageResult<AlarmRuleDetailDTO> listAlarmRules(String ruleName, Integer enabled, Integer pageNum, Integer pageSize);
    
    /**
     * 触发告警
     * @param deviceId 设备ID
     * @param deviceName 设备名称
     * @param metricName 指标名称
     * @param metricValue 指标值
     */
    void triggerAlarm(String deviceId, String deviceName, String metricName, Double metricValue);
    
    /**
     * 查询告警记录列表
     * @param deviceId 设备ID
     * @param severity 严重程度
     * @param status 告警状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 告警记录分页列表
     */
    PageResult<AlarmRecordDetailDTO> listAlarmRecords(String deviceId, String severity, String status, Integer pageNum, Integer pageSize);
    
    /**
     * 确认告警
     * @param id 告警记录ID
     * @param userId 确认人ID
     */
    void acknowledgeAlarm(Long id, Long userId);
    
    /**
     * 清除告警
     * @param id 告警记录ID
     */
    void clearAlarm(Long id);
    
    /**
     * 获取告警统计
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    List<AlarmStatisticsDTO> getAlarmStatistics(Long startTime, Long endTime);
}