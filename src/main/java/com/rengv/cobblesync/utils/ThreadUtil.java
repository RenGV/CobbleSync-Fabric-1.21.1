package com.rengv.cobblesync.utils;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.rengv.cobblesync.CobbleSync;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class ThreadUtil {

    public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(5,
            new ThreadFactoryBuilder()
                    .setDaemon(true)
                    .setNameFormat("cobblesync_%d")
                    .setUncaughtExceptionHandler(
                            (t, e) -> CobbleSync.LOGGER.error("Uncaught exception in async thread: " + t.getName(), e)
                    ).build());

    public static void runAsync(Runnable runnable) {
        SCHEDULED_EXECUTOR_SERVICE.execute(runnable);
    }
}