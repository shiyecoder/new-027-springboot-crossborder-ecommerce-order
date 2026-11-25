package com.cbec.config;

import com.cbec.common.LoginUser;
import com.cbec.common.OpLog;
import com.cbec.entity.SysOperationLog;
import com.cbec.mapper.SysOperationLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 操作日志切面：把所有标注 @OpLog 的写操作记入 sys_operation_log
 * 入参做截断与脱敏（密码类字段直接打码），避免日志表被大字段撑爆
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Resource
    private SysOperationLogMapper logMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint pjp, OpLog opLog) throws Throwable {
        long start = System.currentTimeMillis();
        Object result;
        try {
            result = pjp.proceed();
        } finally {
            long cost = System.currentTimeMillis() - start;
            try {
                save(pjp, opLog, cost);
            } catch (Exception e) {
                log.warn("写操作日志失败: {}", e.getMessage());
            }
        }
        return result;
    }

    private void save(ProceedingJoinPoint pjp, OpLog opLog, long cost) {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return;
        }
        HttpServletRequest req = attrs.getRequest();
        SysOperationLog row = new SysOperationLog();
        row.setOperatorId(LoginUser.id());
        row.setModule(opLog.module());
        row.setAction(opLog.action());
        row.setRequestUri(req.getRequestURI());
        row.setRequestMethod(req.getMethod());
        row.setParams(mask(pjp));
        row.setIp(clientIp(req));
        row.setCostMs((int) cost);
        row.setCreateTime(LocalDateTime.now());
        logMapper.insert(row);
    }

    private String mask(ProceedingJoinPoint pjp) {
        try {
            MethodSignature sig = (MethodSignature) pjp.getSignature();
            String[] names = sig.getParameterNames();
            Object[] args = pjp.getArgs();
            StringBuilder sb = new StringBuilder("{");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                String name = names == null || i >= names.length ? "arg" + i : names[i];
                String value = String.valueOf(args[i]);
                if (name.toLowerCase().contains("password")) {
                    value = "***";
                }
                if (value.length() > 120) {
                    value = value.substring(0, 120) + "...";
                }
                sb.append('"').append(name).append("\":\"").append(value.replace("\"", "'")).append('"');
            }
            return sb.append('}').toString();
        } catch (Exception e) {
            return Arrays.toString(pjp.getArgs());
        }
    }

    private String clientIp(HttpServletRequest req) {
        String ip = req.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty()) {
            return ip.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
