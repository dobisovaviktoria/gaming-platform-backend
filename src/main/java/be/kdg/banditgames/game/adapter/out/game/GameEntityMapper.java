package be.kdg.banditgames.game.adapter.out.game;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.game.domain.valueobject.OwnerId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GameEntityMapper {
    
    public Game toDomain(GameJpaEntity entity) {
        return Game.retrieve(
            new GameId(entity.getId()),
            new OwnerId(entity.getOwner()),
            entity.getGame_name(),
            entity.getUrl(),
            entity.getPicture_url(),
            entity.getDescription(),
            entity.getRules(),
            entity.getMax_players(),
            entity.isApproved()
        );
    }
    
    public GameJpaEntity toEntity(Game game) {
        return new GameJpaEntity(
                UUID.fromString(game.id().toString()),
                UUID.fromString(game.owner().toString()),
                game.name(),
                game.url(),
                game.pictureUrl(),
                game.description(),
                game.rules(),
                game.maxPlayers(),
                game.approved()
        );
    }
}
