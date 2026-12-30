package com.maib.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.maib.service.ScheduledDepositService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledDepositJob {


	private final ScheduledDepositService schedDepositService;

	@Scheduled(cron = "*/10 * * * * *")
	public void runScheduledDeposit() {
		try {
			schedDepositService.executeScheduledDeposit();
			
		} catch (Exception e) {
			log.error("Scheduled deposit job failed", e);
		}
	}
}
