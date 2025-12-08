package be.kdg.banditgames.player.adapter.out.player;

import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.domain.valueobject.Username;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PlayerEntityMapper {

    public Player toDomain(PlayerJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Player.retrieve(
                PlayerId.fromString(entity.getId().toString()),
                new Username(entity.getUsername().trim()),
                new Email(entity.getEmail().trim()),
                entity.getCreatedAt(),
                entity.getFavoriteGameIds().stream()
                        .map(GameId::new) // Convert UUID -> GameId
                        .collect(Collectors.toList())
        );
    }

    public PlayerJpaEntity toEntity(Player player) {
        if (player == null) {
            return null;
        }

        PlayerJpaEntity entity = new PlayerJpaEntity();
        entity.setId(player.id().value());
        entity.setUsername(player.username().value());
        entity.setEmail(player.email().value());
        entity.setCreatedAt(player.createdAt());
        entity.setFavoriteGameIds(player.favoriteGames()
                .stream().map(GameId::id)
                .collect(Collectors.toList()));

        return entity;
    }
}
