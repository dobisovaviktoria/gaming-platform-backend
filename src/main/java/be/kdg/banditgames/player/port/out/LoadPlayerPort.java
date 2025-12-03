package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LoadPlayerPort {
    Optional<Player> findByAuthId(String authId);
    Optional<Player> findByPlayerId(PlayerId playerId);
    List<Player> findAllPlayers();
    boolean existsPlayerWithId(PlayerId playerId);
}
