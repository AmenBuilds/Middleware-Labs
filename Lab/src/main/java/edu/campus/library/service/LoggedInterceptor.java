package edu.campus.library.service;

import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import java.util.logging.Logger;

@Logged
@Interceptor
public class LoggedInterceptor {
    private static final Logger LOGGER = Logger.getLogger(LoggedInterceptor.class.getName());

    @AroundInvoke
    public Object logInvocation(InvocationContext context) throws Exception {
        LOGGER.info(() -> "Calling " + context.getMethod().getName());
        try {
            return context.proceed();
        } finally {
            LOGGER.info(() -> "Finished " + context.getMethod().getName());
        }
    }
}
