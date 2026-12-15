package com.pet.userservice.chat;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.pet.userservice.chat.config.ChatProperties;
import com.pet.userservice.chat.model.ChatFrames;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ChatWebSocketIntegrationTest {

	@LocalServerPort
	private int port;

	@Autowired
	private ChatProperties chatProperties;

	@Autowired
	private JsonMapper jsonMapper;

	@MockitoBean
	private ChatModel chatModel;

	@Test
	void websocketChatProtocol() throws Exception {
		when(chatModel.getOptions()).thenReturn(ChatOptions.builder().model("test-model").build());
		when(chatModel.call(any(Prompt.class)))
				.thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Mock assistant reply")))));

		List<String> inbound = new CopyOnWriteArrayList<>();
		CompletableFuture<Void> connected = new CompletableFuture<>();

		StandardWebSocketClient client = new StandardWebSocketClient();
		WebSocketSession socketSession = client.execute(new TextWebSocketHandler() {
			@Override
			public void afterConnectionEstablished(WebSocketSession session) {
				connected.complete(null);
			}

			@Override
			protected void handleTextMessage(WebSocketSession session, TextMessage message) {
				inbound.add(message.getPayload());
			}
		}, "ws://localhost:" + port + chatProperties.getWebsocketPath()).get(5, TimeUnit.SECONDS);

		connected.get(5, TimeUnit.SECONDS);
		waitForFrames(inbound, 1);

		JsonNode hello = jsonMapper.readTree(inbound.get(0));
		assertThat(hello.get("type").asText()).isEqualTo("HELLO");
		assertThat(hello.get("sessionId").asText()).isNotBlank();
		assertThat(hello.get("domains").isArray()).isTrue();
		assertThat(hello.get("domains")).hasSize(5);

		socketSession.sendMessage(new TextMessage("{\"type\":\"SELECT_DOMAIN\",\"domain\":\"GENERAL\"}"));
		socketSession.sendMessage(new TextMessage("{\"type\":\"USER_MESSAGE\",\"content\":\"How do I list users?\"}"));

		waitForFrames(inbound, 3);

		JsonNode domainAck = jsonMapper.readTree(inbound.get(1));
		assertThat(domainAck.get("type").asText()).isEqualTo("DOMAIN_ACK");
		assertThat(domainAck.get("domain").asText()).isEqualTo("GENERAL");

		JsonNode bot = jsonMapper.readTree(inbound.get(2));
		assertThat(bot.get("type").asText()).isEqualTo(ChatFrames.Type.BOT_MESSAGE.name());
		assertThat(bot.get("content").asText()).isEqualTo("Mock assistant reply");
		assertThat(bot.get("timestamp").asText()).isNotBlank();
		Instant.parse(bot.get("timestamp").asText());

		socketSession.close();
	}

	@Test
	void acceptsUserMessageWithTextAlias() throws Exception {
		when(chatModel.getOptions()).thenReturn(ChatOptions.builder().model("test-model").build());
		when(chatModel.call(any(Prompt.class)))
				.thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Alias ok")))));

		List<String> inbound = new CopyOnWriteArrayList<>();
		StandardWebSocketClient client = new StandardWebSocketClient();
		WebSocketSession socketSession = client.execute(new TextWebSocketHandler() {
			@Override
			protected void handleTextMessage(WebSocketSession session, TextMessage message) {
				inbound.add(message.getPayload());
			}
		}, "ws://localhost:" + port + chatProperties.getWebsocketPath()).get(5, TimeUnit.SECONDS);

		waitForFrames(inbound, 1);
		socketSession.sendMessage(new TextMessage("{\"type\":\"SELECT_DOMAIN\",\"domain\":\"PET_CARE\"}"));
		socketSession.sendMessage(new TextMessage("{\"type\":\"USER_MESSAGE\",\"text\":\"Feeding tips?\"}"));
		waitForFrames(inbound, 3);

		JsonNode bot = jsonMapper.readTree(inbound.get(2));
		assertThat(bot.get("content").asText()).isEqualTo("Alias ok");

		socketSession.close();
	}

	@Test
	void resumesPersistedSessionAfterReconnect() throws Exception {
		when(chatModel.getOptions()).thenReturn(ChatOptions.builder().model("test-model").build());
		when(chatModel.call(any(Prompt.class)))
				.thenReturn(new ChatResponse(List.of(new Generation(new AssistantMessage("Persisted reply")))));

		List<String> firstConnection = new CopyOnWriteArrayList<>();
		StandardWebSocketClient client = new StandardWebSocketClient();
		WebSocketSession first = client.execute(new TextWebSocketHandler() {
			@Override
			protected void handleTextMessage(WebSocketSession session, TextMessage message) {
				firstConnection.add(message.getPayload());
			}
		}, "ws://localhost:" + port + chatProperties.getWebsocketPath()).get(5, TimeUnit.SECONDS);

		waitForFrames(firstConnection, 1);
		String sessionId = jsonMapper.readTree(firstConnection.get(0)).get("sessionId").asText();

		first.sendMessage(new TextMessage("{\"type\":\"SELECT_DOMAIN\",\"domain\":\"GENERAL\"}"));
		first.sendMessage(new TextMessage("{\"type\":\"USER_MESSAGE\",\"content\":\"Remember this\"}"));
		waitForFrames(firstConnection, 3);
		first.close();

		List<String> secondConnection = new CopyOnWriteArrayList<>();
		WebSocketSession second = client.execute(new TextWebSocketHandler() {
			@Override
			protected void handleTextMessage(WebSocketSession session, TextMessage message) {
				secondConnection.add(message.getPayload());
			}
		}, "ws://localhost:" + port + chatProperties.getWebsocketPath()).get(5, TimeUnit.SECONDS);

		waitForFrames(secondConnection, 1);
		second.sendMessage(new TextMessage("{\"type\":\"HELLO\",\"sessionId\":\"" + sessionId + "\"}"));
		waitForFrames(secondConnection, 3);

		JsonNode resumedHello = jsonMapper.readTree(secondConnection.get(1));
		assertThat(resumedHello.get("type").asText()).isEqualTo("HELLO");
		assertThat(resumedHello.get("sessionId").asText()).isEqualTo(sessionId);

		JsonNode history = jsonMapper.readTree(secondConnection.get(2));
		assertThat(history.get("type").asText()).isEqualTo(ChatFrames.Type.HISTORY_SYNC.name());
		assertThat(history.get("domain").asText()).isEqualTo("GENERAL");
		assertThat(history.get("messages").isArray()).isTrue();
		assertThat(history.get("messages")).hasSize(2);

		second.sendMessage(new TextMessage("{\"type\":\"USER_MESSAGE\",\"content\":\"Follow up\"}"));
		waitForFrames(secondConnection, 4);

		JsonNode bot = jsonMapper.readTree(secondConnection.get(3));
		assertThat(bot.get("type").asText()).isEqualTo(ChatFrames.Type.BOT_MESSAGE.name());
		assertThat(bot.get("content").asText()).isEqualTo("Persisted reply");

		second.close();
	}

	private static void waitForFrames(List<String> inbound, int expected) throws InterruptedException {
		long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);
		while (inbound.size() < expected && System.currentTimeMillis() < deadline) {
			Thread.sleep(50);
		}
		assertThat(new ArrayList<>(inbound)).hasSize(expected);
	}

}