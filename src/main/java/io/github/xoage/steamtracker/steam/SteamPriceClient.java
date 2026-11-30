package io.github.xoage.steamtracker.steam;

import io.github.xoage.steamtracker.domain.PriceLookup;
import io.github.xoage.steamtracker.domain.PriceSource;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Адаптер порта PriceSource к appdetails.*/
@Component
public class SteamPriceClient implements PriceSource {

    private static final String PATH = "/api/appdetails?appids={appId}&cc={country}&filters=price_overview";
    private static final ParameterizedTypeReference<Map<String, AppDetailsEntry>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;
    private final PriceResponseMapper mapper;
    private final SteamStoreProperties props;

    SteamPriceClient(@Qualifier("steamStoreRestClient") RestClient restClient,
                     PriceResponseMapper mapper,
                     SteamStoreProperties props) {
        this.restClient = restClient;
        this.mapper = mapper;
        this.props = props;
    }

    @Override
    public PriceLookup currentPrice(int appId) {
        return mapper.toLookup(appId, fetch(appId));
    }

    /** Сетевые сбои, HTTP-ошибки и битый JSON превращаем в единое SteamApiException. */
    private Map<String, AppDetailsEntry> fetch(int appId) {
        try {
            return restClient.get()
                    .uri(PATH, appId, props.countryCode())
                    .retrieve()
                    .body(RESPONSE_TYPE);
        } catch (RestClientException e) {
            throw SteamErrorTranslator.translate("Не удалось получить цену для appId=" + appId, e);

        }
    }
}