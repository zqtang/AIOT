package com.aiot.alarm.mapper;

import com.aiot.alarm.entity.AlarmRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 告警规则Mapper接口
 */
public interface AlarmRuleMapper extends BaseMapper<AlarmRule> {
    
    IPage<AlarmRule> selectAlarmRulePage(Page<AlarmRule> page,
                                          @Param("ruleName") String ruleName,
                                          @Param("enabled") Integer enabled);
    
    List<AlarmRule> selectEnabledRules();
}