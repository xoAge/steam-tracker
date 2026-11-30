package io.github.xoage.steamtracker.notification.telegram;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import io.github.xoage.steamtracker.domain.NotificationException;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class TelegramNotifierTest {

    private static final String TOKEN = "123:SECRET";
    private static final String URL = "https://api.telegram.org/bot" + TOKEN + "/sendMessage";

    private MockRestServiceServer server;
    private TelegramNotifier notifier;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.telegram.org/bot" + TOKEN);
        server = MockRestServiceServer.bindTo(builder).build();
        notifier = new TelegramNotifier(builder.build(), "42");
    }

    @Test
    void postsMessageToChat() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("\"chat_id\":\"42\"")))
                .andExpect(content().string(containsString("\"text\":\"hello\"")))
                .andRespond(withSuccess("{\"ok\":true}", MediaType.APPLICATION_JSON));

        notifier.send("hello");

        server.verify();
    }

    @Test
    void httpErrorBecomesNotificationExceptionWithoutToken() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> notifier.send("hello"))
                .isInstanceOf(NotificationException.class)
                .hasMessageContaining("401")
                .hasMessageNotContaining("SECRET");
    }

    @Test
    void networkErrorBecomesNotificationExceptionWithoutToken() {
        server.expect(requestTo(URL)).andRespond(withException(new IOException("обрыв")));

        assertThatThrownBy(() -> notifier.send("hello"))
                .isInstanceOf(NotificationException.class)
                .hasMessageNotContaining("SECRET");
    }
}