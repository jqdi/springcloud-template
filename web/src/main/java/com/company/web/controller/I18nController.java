package com.company.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.framework.globalresponse.ExceptionUtil;
import com.google.common.collect.Maps;

@RestController
@RequestMapping("/i8n")
public class I18nController {
    @Autowired
    private MessageSourceAccessor messageSource;

    @GetMapping(value = "/accept-language")
    public Map<String, String> acceptLanguage() {
        String hello1 = messageSource.getMessage("test.hello", "Default message");
        String hello2 = messageSource.getMessage("test.hello.name", new Object[] {"zhangsan"}, "Default message");
        Map<String, String> result = Maps.newHashMap();
        result.put("hello1", hello1);
        result.put("hello2", hello2);

        return result;
    }

    @GetMapping(value = "/lang")
    public Map<String, String> lang(String lang) {
        String hello1 = messageSource.getMessage("test.hello", "Default message");
        String hello2 = messageSource.getMessage("test.hello.name", new Object[] {"zhangsan"}, "Default message");
        Map<String, String> result = Maps.newHashMap();
        result.put("hello1", hello1);
        result.put("hello2", hello2);

        return result;
    }

    @GetMapping(value = "/exception")
    public Map<String, String> exception() {
        if (true) {
//            ExceptionUtil.throwException(message.getMessage("ID不能为空"));
        }
        if (true) {
            ExceptionUtil.throwException("ID不能为空");
//            ExceptionUtil.throwException("ID{0}不能为空", 1);
//            ExceptionUtil.throwException("ID，不能为空");
//            ExceptionUtil.throwException("ID 不能为空");// 带空格不起效果
        }
        Map<String, String> result = Maps.newHashMap();
        return result;
    }
}
