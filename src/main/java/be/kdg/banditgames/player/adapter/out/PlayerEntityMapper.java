package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PlayerEntityMapper {

    public Player toDomain(PlayerEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Player(
                new PlayerId(entity.getId()),
                new Username(entity.getUsername()),
                new Email(entity.getEmail()),
                entity.getCreatedAt(),
                entity.getFavoriteGameIds().stream()
                        .map(GameId::new) // Convert UUID -> GameId
                        .collect(Collectors.toList())
        );
    }

    public PlayerEntity toEntity(Player player) {
        if (player == null) {
            return null;
        }

        PlayerEntity entity = new PlayerEntity();
        entity.setId(player.getId().value());
        entity.setUsername(player.getUsername().value());
        entity.setEmail(player.getEmail().value());
        entity.setCreatedAt(player.getCreatedAt());
        entity.setFavoriteGameIds(player.getFavoriteGames()
                .stream().map(GameId::value)
                .collect(Collectors.toList()));

        return entity;
    }
}
