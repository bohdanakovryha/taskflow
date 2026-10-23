package com.taskflow.api.config;

import com.taskflow.core.service.TaskStatusService;
import com.taskflow.core.service.TaskTagService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Registers classes from taskflow-core as Spring beans, so they can be injected into services.
// The core module knows nothing about Spring; this configuration connects the two modules.
@Configuration
public class CoreConfig {

    @Bean
    public TaskStatusService taskStatusService() {
        return new TaskStatusService();
    }

    @Bean
    public TaskTagService taskTagService() {
        return new TaskTagService();
    }
}
