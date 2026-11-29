package io.github.xoage.steamtracker.steam;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** DTO ответа GetNumberOfCurrentPlayers.*/
@JsonIgnoreProperties(ignoreUnknown = true)
record CurrentPlayersResponse(Payload response) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Payload(@JsonProperty("player_count") Integer playerCount, Integer result) {
    }
}
