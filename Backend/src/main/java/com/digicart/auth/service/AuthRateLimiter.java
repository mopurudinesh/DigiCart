package com.digicart.auth.service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class AuthRateLimiter {
    private record Window(long start, AtomicInteger count) { }
    private final ConcurrentHashMap<String,Window> windows=new ConcurrentHashMap<>();
    public synchronized boolean allow(String kind, HttpServletRequest request, int limit, long seconds) {
        long now=Instant.now().getEpochSecond(); String ip=request.getRemoteAddr(); String key=kind+":"+ip;
        Window w=windows.get(key);
        if (w==null || now-w.start()>=seconds) { w=new Window(now,new AtomicInteger()); windows.put(key,w); }
        if(windows.size()>10000) windows.entrySet().removeIf(e->now-e.getValue().start()>3600);
        return w.count().incrementAndGet()<=limit;
    }
}
