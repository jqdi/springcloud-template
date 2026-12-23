package com.company.job.aspect;

import java.util.Map;

import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.company.framework.constant.HeaderConstants;
import com.company.framework.context.HeaderContextUtil;
import com.company.framework.util.HostUtil;
import com.google.common.collect.Maps;
import com.xxl.job.core.handler.annotation.XxlJob;

import cn.hutool.system.SystemUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * HeaderContext切面
 *
 * @author JQ棣
 */
@Slf4j
@Aspect
@Component("headerContextAspect")
@Order(10)
public class HeaderContextAspect {

	// 在jobHander执行之前塞入HeaderContext
    @Before("@annotation(com.xxl.job.core.handler.annotation.XxlJob)")
    public void setHeaderContext(XxlJob xxlJob) {
        Map<String, String> headerMap = Maps.newHashMap();
        headerMap.put(HeaderConstants.HEADER_APPCODE, "JOB");
        headerMap.put(HeaderConstants.HEADER_PLATFORM, "job");
        headerMap.put(HeaderConstants.HEADER_OPERATOR, SystemUtil.getOsInfo().getName());
        headerMap.put(HeaderConstants.HEADER_VERSION, "1.0.0");
        headerMap.put(HeaderConstants.HEADER_DEVICEID, xxlJob.value());
        headerMap.put(HeaderConstants.HEADER_CHANNEL, "job");
        headerMap.put(HeaderConstants.HEADER_REQUESTIP, HostUtil.ip());
        headerMap.put(HeaderConstants.HEADER_SOURCE, "job");

        headerMap.put(HeaderConstants.HEADER_CURRENT_USER_ID, "-1"); // -1代表job
        headerMap.put(HeaderConstants.HEADER_CURRENT_DEVICE, "JOB");

        HeaderContextUtil.setHeaderMap(headerMap);
        log.info("初始化HeaderContext");
    }

	// 执行完毕之后清理HeaderContext
	@After("@annotation(com.xxl.job.core.handler.annotation.XxlJob)")
	public void clearHeaderContext() {
		log.info("清除HeaderContext");
        HeaderContextUtil.remove();
	}

}
