package io.github.xoage.steamtracker.steam;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.xoage.steamtracker.domain.TransientFailure;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

class SteamErrorTranslatorTest {

    private static final byte[] NO_BODY = new byte[0];

    private static HttpClientErrorException tooManyRequests(String retryAfter) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.RETRY_AFTER, retryAfter);
        return HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", headers, NO_BODY, null);
    }

    @Test
    void tooManyRequestsIsTransientWithRetryAfter() {
        SteamApiException result = SteamErrorTranslator.translate("сбой", tooManyRequests("7"));

        assertThat(result).isInstanceOfSatisfying(SteamTransientException.class,
                e -> assertThat(e.retryAfter()).isEqualTo(Duration.ofSeconds(7)));
    }

    @Test
    void unparsableRetryAfterMeansNoHint() {
        SteamApiException result = SteamErrorTranslator.translate("сбой", tooManyRequests("скоро"));

        assertThat(result).isInstanceOfSatisfying(SteamTransientException.class,
                e -> assertThat(e.retryAfter()).isEqualTo(Duration.ZERO));
    }

    @Test
    void serverErrorIsTransient() {
        var error = HttpServerErrorException.create(HttpStatus.BAD_GATEWAY, "Bad Gateway",
                new HttpHeaders(), NO_BODY, null);

        assertThat(SteamErrorTranslator.translate("сбой", error)).isInstanceOf(TransientFailure.class);
    }

    @Test
    void networkErrorIsTransient() {
        var error = new ResourceAccessException("timeout");

        assertThat(SteamErrorTranslator.translate("сбой", error)).isInstanceOf(TransientFailure.class);
    }

    @Test
    void otherClientErrorIsPermanent() {
        var error = HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found",
                new HttpHeaders(), NO_BODY, null);

        assertThat(SteamErrorTranslator.translate("сбой", error)).isNotInstanceOf(TransientFailure.class);
    }

    @Test
    void parsingErrorIsPermanent() {
        var error = new RestClientException("битый JSON");

        assertThat(SteamErrorTranslator.translate("сбой", error)).isNotInstanceOf(TransientFailure.class);
    }
}