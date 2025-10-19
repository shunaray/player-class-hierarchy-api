package com.example.playerclasses.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect to handle logging of method parameters.
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Logs method parameters before method execution for all methods annotated with @LogMethodParam.
     *
     * @param joinPoint The join point providing access to method signature and arguments
     */
    @Before("@annotation(com.example.playerclasses.annotation.LogMethodParam)")
    public void logMethodParameters(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getMethod().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();
        String[] parameterNames = signature.getParameterNames();

        StringBuilder logMessage = new StringBuilder();
        logMessage.append("Method: ").append(className).append(".").append(methodName).append(" | Parameters: ");

        if (args.length == 0) {
            logMessage.append("none");
        } else {
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    logMessage.append(", ");
                }
                String paramName = parameterNames != null && i < parameterNames.length
                        ? parameterNames[i]
                        : "arg" + i;
                logMessage.append(paramName).append("=").append(formatArgument(args[i]));
            }
        }

        log.info(logMessage.toString());
    }

    /**
     * Formats an argument for logging, handling arrays and objects appropriately.
     *
     * @param arg The argument to format
     * @return String representation of the argument
     */
    private String formatArgument(Object arg) {
        if (arg == null) {
            return "null";
        }
        if (arg.getClass().isArray()) {
            return Arrays.toString((Object[]) arg);
        }
        return arg.toString();
    }
}
