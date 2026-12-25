package com.company.framework.i18n;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.support.MessageSourceAccessor;

@Configuration(proxyBeanMethods = false)
public class I18nAutoConfiguration {
    private static final String CACHE_NAME = "i18n";

    /**
     * 替换默认的MessageSource，将默认MessageSource设置为本MessageSource的ParentMessageSource
     */
    @Primary
    @Bean
    @ConditionalOnBean(MessageSourceResolver.class)
    public MessageSource mysqlMessageSource(MessageSource messageSource, MessageSourceResolver messageSourceResolver,
        CacheManager cacheManager) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        MysqlMessageSource mysqlMessageSource = new MysqlMessageSource(messageSourceResolver, cache);
        mysqlMessageSource.setParentMessageSource(messageSource);
        return mysqlMessageSource;
    }

    /**
     * 简化MessageSource的API调用，避免重复传Locale
     */
    @Bean
    @ConditionalOnMissingBean
    public MessageSourceAccessor messageSourceAccessor(MessageSource messageSource) {
        return new MessageSourceAccessor(messageSource);
    }

    /**
     * 如果不想覆盖默认的MessageSource，可以使用以下方式初始化MessageSourceAccessor
     */
//    @Bean
    @ConditionalOnBean(MessageSourceResolver.class)
    @ConditionalOnMissingBean
    public MessageSourceAccessor messageSourceAccessorBak(MessageSource messageSource, MessageSourceResolver messageSourceResolver,
        CacheManager cacheManager) {
        Cache cache = cacheManager.getCache(CACHE_NAME);
        MysqlMessageSource mysqlMessageSource = new MysqlMessageSource(messageSourceResolver, cache);
        mysqlMessageSource.setParentMessageSource(messageSource);
        return new MessageSourceAccessor(mysqlMessageSource);
    }
}
