package com.aiot.alarm.mapper;

import com.aiot.alarm.dto.AlarmStatisticsDTO;
import com.aiot.alarm.entity.AlarmRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 告警记录Mapper接口
 */
public interface AlarmRecordMapper extends BaseMapper<AlarmRecord> {
    
    IPage<AlarmRecord> selectAlarmRecordPage(Page<AlarmRecord> page,
                                              @Param("deviceId") String deviceId,
                                              @Param("severity") String severity,
                                              @Param("status") String status);
    
    List<AlarmStatisticsDTO> selectAlarmStatistics(@Param("startTime") Long startTime,
                                                    @Param("endTime") Long endTime);
}