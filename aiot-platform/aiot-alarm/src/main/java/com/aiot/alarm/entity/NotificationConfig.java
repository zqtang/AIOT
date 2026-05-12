package com.aiot.alarm.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 告警通知配置实体类
 * 用于存储告警通知方式配置
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notification_config")
public class NotificationConfig extends BaseEntity {
    
    /**
     * 通知类型：EMAIL-邮件，SMS-短信，DINGTALK-钉钉，WECHAT-微信
     */
    private String type;
    
    /**
     * 配置JSON（如邮箱服务器、钉钉机器人URL等）
     */
    private String configJson;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled;
    
    /**
     * 通知名称
     */
    private String name;
}