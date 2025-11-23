package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.GameId;
import org.springframework.stereotype.Component;

@Component
public class GameEntityMapper {
    
    public Game toDomain(GameEntity entity) {
        return Game.crateGame(
            new GameId(entity.getId()),
            entity.getMaxPlayers(),
            entity.getDescription(),
            entity.isAvailable()
        );
    }
    
    public GameEntity toEntity(Game game) {
        GameEntity entity = new GameEntity();
        entity.setId(game.getId().value());
        entity.setMaxPlayers(game.getMaxPlayers());
        entity.setDescription(game.getDescription());
        entity.setAvailable(game.isAvailable());
        return entity;
    }
}
