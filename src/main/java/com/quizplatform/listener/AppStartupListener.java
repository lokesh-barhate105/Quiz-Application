package com.quizplatform.listener;

import com.quizplatform.util.DailyQuizScheduler;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.logging.Logger;

/**
 * AppStartupListener — runs once when Tomcat deploys the app.
 * Triggers the daily quiz scheduler so there's always a challenge ready.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final Logger log = Logger.getLogger(AppStartupListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("QuizPlatform starting up...");
        try {
            boolean scheduled = DailyQuizScheduler.scheduleIfNeeded();
            if (scheduled) {
                log.info("Daily quiz auto-scheduled on startup.");
            }
        } catch (Exception e) {
            // Don't crash the app if scheduling fails
            log.warning("Daily quiz scheduling failed on startup: " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("QuizPlatform shutting down.");
    }
}
