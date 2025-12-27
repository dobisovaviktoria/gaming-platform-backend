package be.kdg.banditgames.game.port.out;

import be.kdg.banditgames.game.domain.Game;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadGamePort {
    List<Game> findAll();
    List<Game> findAllApproved();
    List<Game> findAllNotApproved();
    Optional<Game> findById(UUID gameId);
    boolean existsById(UUID gameId);
}
