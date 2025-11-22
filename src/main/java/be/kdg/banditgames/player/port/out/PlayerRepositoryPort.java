package be.kdg.banditgames.player.port.out;

import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;

import java.util.Optional;

public interface PlayerRepositoryPort {
    Optional<Player> findByAuthId(String authId);
    Optional<Player> findById(PlayerId playerId);
    Player save(Player player, String authId);
}
