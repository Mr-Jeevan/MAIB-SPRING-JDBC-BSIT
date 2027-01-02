package com.maib.scheduler;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.maib.service.AuthTokenService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@DisallowConcurrentExecution
@RequiredArgsConstructor
public class TokenCleanupJob implements Job {

	private final AuthTokenService authTokenService;

	@Value("${maib.cleanup.tokens.batch-size:500}")
	private int batchSize;

	@Value("${maib.cleanup.tokens.max-batches:20}")
	private int maxBatches;

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException{
		try {
			int deleted = authTokenService.purgeExpiredTokensInBatches(batchSize, maxBatches);
			log.info("token cleanup finished / deleted={} ", deleted);
		} catch (Exception e) {
			log.error("token cleanup failed", e);
			throw new JobExecutionException(e, false);
		}
	}
}
