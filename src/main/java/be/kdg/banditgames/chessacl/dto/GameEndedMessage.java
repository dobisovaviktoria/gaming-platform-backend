package be.kdg.banditgames.chessacl.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameEndedMessage {
    @JsonProperty("gameId")
    private UUID gameId;
    
    @JsonProperty("whitePlayerId")
    private UUID whitePlayerId;
    
    @JsonProperty("blackPlayerId")
    private UUID blackPlayerId;
    
    private String winner;
    
    @JsonProperty("totalMoves")
    private int totalMoves;
}