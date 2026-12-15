package com.pet.userservice.chat.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

public final class ChatFrames {

	private ChatFrames() {
	}

	public enum Type {
		HELLO,
		SELECT_DOMAIN,
		USER_MESSAGE,
		BOT_MESSAGE,
		ERROR,
		DOMAIN_ACK,
		HISTORY_SYNC
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record InboundFrame(Type type, String sessionId, String domain, @JsonAlias("text") String content) {
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record DomainInfo(String id, String label) {
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record HistoryEntry(String role, String content, String timestamp) {
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public record OutboundFrame(
			Type type,
			String sessionId,
			String domain,
			String content,
			String text,
			String timestamp,
			String code,
			List<DomainInfo> domains,
			List<HistoryEntry> messages) {

		public static OutboundFrame hello(String sessionId, List<DomainInfo> domains) {
			return new OutboundFrame(Type.HELLO, sessionId, null, null, null, null, null, domains, null);
		}

		public static OutboundFrame domainAck(String sessionId, String domain) {
			return new OutboundFrame(Type.DOMAIN_ACK, sessionId, domain, null, null, null, null, null, null);
		}

		public static OutboundFrame botMessage(String sessionId, String content, Instant timestamp) {
			return new OutboundFrame(
					Type.BOT_MESSAGE,
					sessionId,
					null,
					content,
					null,
					timestamp.toString(),
					null,
					null,
					null);
		}

		public static OutboundFrame historySync(String sessionId, String domain, List<HistoryEntry> messages) {
			return new OutboundFrame(Type.HISTORY_SYNC, sessionId, domain, null, null, null, null, null, messages);
		}

		public static OutboundFrame error(String sessionId, String code, String text) {
			return new OutboundFrame(Type.ERROR, sessionId, null, null, text, null, code, null, null);
		}

	}

}