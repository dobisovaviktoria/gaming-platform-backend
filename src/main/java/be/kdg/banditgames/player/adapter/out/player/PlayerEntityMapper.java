package be.kdg.banditgames.player.adapter.out.player;

import be.kdg.banditgames.player.domain.Player;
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

        return Player.retrieve(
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
        entity.setId(player.id().value());
        entity.setUsername(player.username().value());
        entity.setEmail(player.email().value());
        entity.setCreatedAt(player.createdAt());
        entity.setFavoriteGameIds(player.favoriteGames()
                .stream().map(GameId::value)
                .collect(Collectors.toList()));

        return entity;
    }
}
