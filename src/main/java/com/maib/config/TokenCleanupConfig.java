package com.maib.config;

import java.util.TimeZone;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.maib.scheduler.TokenCleanupJob;

@Configuration
public class TokenCleanupConfig {

	@Value("${maib.cleanup.tokens.cron}")
	private String cron;

	@Value("${maib.cleanup.tokens.zone:Asia/Kolkata}")
	private String zone;

	@Bean
	public JobDetail tokenCleanupJobDetail() {
		return JobBuilder.newJob(TokenCleanupJob.class).withIdentity("tokenCleanupJob", "maib-token-maintenance")
				.storeDurably()
				.build();
	}

	@Bean
	public Trigger tokenCleanupTrigger(JobDetail tokenCleanupJobDetail) {
		CronScheduleBuilder schedule = CronScheduleBuilder.cronSchedule(cron).inTimeZone(TimeZone.getTimeZone(zone))
				.withMisfireHandlingInstructionDoNothing();

		return TriggerBuilder.newTrigger().forJob(tokenCleanupJobDetail)
				.withIdentity("tokenCleanupTrigger", "\"maib-token-maintenance").withSchedule(schedule).build();
	}

}
