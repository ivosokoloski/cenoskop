package com.cenoskop.core.jobs;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Without @EnableScheduling, Spring ignores every @Scheduled annotation. */
@Configuration
@EnableScheduling
class SchedulingConfig {}
