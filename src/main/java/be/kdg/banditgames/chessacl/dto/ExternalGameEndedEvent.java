package be.kdg.banditgames.chessacl.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
public class ExternalGameEndedEvent {
    private UUID gameId;
    private UUID whitePlayerId;
    private UUID blackPlayerId;
    private String winner;
    private int totalMoves;
}