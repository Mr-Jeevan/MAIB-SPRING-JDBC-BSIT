//package com.maib.service;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.time.format.DateTimeFormatter;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.maib.model.User;
//import com.maib.model.UserStatus;
//import com.maib.repository.UserRepository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class ScheduledDepositService {
//
//	private final static ZoneId ZONE = ZoneId.of("Asia/Kolkata");
//	private final static DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
//
//	private static final String SQL_SCHEDULED_INSERT = """
//			INSERT INTO transactions (
//			    user_id,account_number,
//			    transaction_type,
//			    amount
//			    balance_after,
//			    reference_number,
//			    channel,
//			    remarks,
//			    status,
//			    reference_key
//			) VALUES (?, ?, 'DEPOSIT', ?, ?, ?, ?, ?, 'SUCCESS', ?)
//			""";
//	private final JdbcTemplate jdbcTemplate;
//	private final UserRepository userRepository;
//
//	@Value("${maib.schedule.deposit.account-number}")
//	private String accountNumber;
//
//	@Value("${maib.schedule.deposit.amount}")
//	private BigDecimal amount;
//
//	@Value("${maib.schedule.deposit.channel:SCHEDULED}")
//	private String channel;
//
//	@Value("${maib.schedule.deposit.remarks:Scheduled 5-minute deposit}")
//	private String remarks;
//
//	@Transactional
//	public void executeScheduledDeposit() {
//		if (amount == null || amount.compareTo(BigDecimal.ONE) < 0) { // amount.compareTo(BigDecimal.ONE)<0
//			log.warn("skipping this deposit: invalid amount");
//			return;
//		}
//
//		User user = userRepository.findByAccountNumber(accountNumber).orElse(null);
//
//		if (user == null) {
//			log.warn("account not found");
//			return;
//		}
//
//		if (user.getStatus() != UserStatus.ACTIVE) {
//			log.warn("user not active");
//			return;
//		}
//
//		String slotKey = buildFifteenSecondSlotKey(LocalDateTime.now(ZONE));
//		String referenceKey = "SCHED-" + accountNumber + "-" + slotKey;
//
//		BigDecimal currentBal = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
//		BigDecimal newBal = currentBal.add(amount);
//		String referenceNumber = "MAIB-TXN-" + slotKey + "-" + user.getId();
//
//		try {
//			jdbcTemplate.update(SQL_SCHEDULED_INSERT, user.getId(), user.getAccountNumber(), amount, newBal,
//					referenceNumber, channel, remarks,
//					referenceKey);
//
//			userRepository.updateBalance(user.getId(), newBal);
//			log.info("sched deposit inserted: ", accountNumber, amount, newBal);
//		} catch (Exception e) {
//			System.out.print(e);
//		}
//
//	}
//
//	private String buildFifteenSecondSlotKey(LocalDateTime now) {
//		int flooredSecond = (now.getSecond() / 15) * 15;
//		LocalDateTime slotTime = now.withSecond(flooredSecond).withNano(0);
//		return slotTime.format(FORMAT);
//	}
//}