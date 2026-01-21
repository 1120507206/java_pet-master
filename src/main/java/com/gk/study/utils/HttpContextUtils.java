package com.gk.study.utils;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.gk.study.entity.User;
import com.gk.study.service.UserService;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Component
public class HttpContextUtils implements ApplicationContextAware {

    private static UserService userService;
    
    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        HttpContextUtils.applicationContext = applicationContext;
        HttpContextUtils.userService = applicationContext.getBean(UserService.class);
    }

    public static HttpServletRequest getHttpServletRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if(requestAttributes == null){
            return null;
        }

        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    public static Map<String, String> getParameterMap(HttpServletRequest request) {
        Enumeration<String> parameters = request.getParameterNames();

        Map<String, String> params = new HashMap<>();
        while (parameters.hasMoreElements()) {
            String parameter = parameters.nextElement();
            String value = request.getParameter(parameter);
            if (StringUtils.isNotBlank(value)) {
                params.put(parameter, value);
            }
        }

        return params;
    }

    public static String getDomain(){
        HttpServletRequest request = getHttpServletRequest();
        StringBuffer url = request.getRequestURL();
        return url.delete(url.length() - request.getRequestURI().length(), url.length()).toString();
    }

    public static String getOrigin(){
        HttpServletRequest request = getHttpServletRequest();
        return request.getHeader(HttpHeaders.ORIGIN);
    }

    public static String getUserId() {
        HttpServletRequest request = getHttpServletRequest();
        if (request == null) {
            return null;
        }
        String token = request.getHeader("TOKEN");
        if (StringUtils.isBlank(token)) {
            return null;
        }
        if (userService == null && applicationContext != null) {
            userService = applicationContext.getBean(UserService.class);
        }
        if (userService == null) {
            return null;
        }
        User user = userService.getUserByToken(token);
        if (user != null) {
            return user.getId();
        }
        return null;
    }
}
