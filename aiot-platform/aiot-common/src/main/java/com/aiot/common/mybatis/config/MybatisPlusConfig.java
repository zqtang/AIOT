package com.aiot.common.mybatis.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus配置类
 * 配置分页插件和自动填充处理器
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 配置MyBatis-Plus分页插件
     *
     * @return MybatisPlusInterceptor实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件，支持MySQL分页
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /**
     * 配置自动填充处理器
     * 用于自动填充创建时间、更新时间等字段
     *
     * @return MetaObjectHandler实例
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            /**
             * 插入操作时自动填充
             */
            @Override
            public void insertFill(MetaObject metaObject) {
                // 获取当前时间
                LocalDateTime now = LocalDateTime.now();
                // 设置创建时间
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
                // 设置更新时间
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
                // 设置租户ID（如果存在）
                this.strictInsertFill(metaObject, "tenantId", Long.class, 1L);
            }

            /**
             * 更新操作时自动填充
             */
            @Override
            public void updateFill(MetaObject metaObject) {
                // 设置更新时间
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}
