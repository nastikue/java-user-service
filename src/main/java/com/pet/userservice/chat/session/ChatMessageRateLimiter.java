package com.pet.userservice.chat.session;

import com.pet.userservice.chat.config.ChatProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatMessageRateLimiter {

	private final int messagesPerMinute;

	private final Map<String, Deque<Long>> timestampsBySession = new ConcurrentHashMap<>();

	public ChatMessageRateLimiter(ChatProperties chatProperties) {
		this.messagesPerMinute = Math.max(1, chatProperties.getMessagesPerMinute());
	}

	public boolean tryAcquire(String sessionId) {
		long now = System.currentTimeMillis();
		long windowStart = now - Duration.ofMinutes(1).toMillis();
		Deque<Long> timestamps = timestampsBySession.computeIfAbsent(sessionId, ignored -> new ArrayDeque<>());
		synchronized (timestamps) {
			while (!timestamps.isEmpty() && timestamps.peekFirst() < windowStart) {
				timestamps.removeFirst();
			}
			if (timestamps.size() >= messagesPerMinute) {
				return false;
			}
			timestamps.addLast(now);
			return true;
		}
	}

	public void clear(String sessionId) {
		timestampsBySession.remove(sessionId);
	}

}