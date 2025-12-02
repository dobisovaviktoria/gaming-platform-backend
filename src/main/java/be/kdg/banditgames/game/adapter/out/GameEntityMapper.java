package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Game;
import be.kdg.banditgames.game.domain.valueObject.GameId;
import be.kdg.banditgames.game.domain.valueObject.OwnerId;
import org.springframework.stereotype.Component;

@Component
public class GameEntityMapper {
    
    public Game toDomain(GameEntity entity) {
        return new Game(
            new GameId(entity.getId()),
            new OwnerId(entity.getOwner()),
            entity.getGame_name(),
            entity.getUrl(),
            entity.getPicture_url(),
            entity.getDescription(),
            entity.getRules(),
            entity.getMax_players()
        );
    }
    
    public GameEntity toEntity(Game game) {
        GameEntity entity = new GameEntity();
        entity.setId(game.getId().id());
        entity.setOwner(game.getOwner().id());
        entity.setGame_name(game.getName());
        entity.setUrl(game.getUrl());
        entity.setPicture_url(game.getPictureUrl());
        entity.setDescription(game.getDescription());
        entity.setRules(game.getRules());
        entity.setMax_players(game.getMaxPlayers());
        return entity;
    }
}
