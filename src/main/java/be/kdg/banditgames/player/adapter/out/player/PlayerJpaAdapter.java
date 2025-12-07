package be.kdg.banditgames.player.adapter.out.player;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.game.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PlayerJpaAdapter implements LoadPlayerPort, SavePlayerPort {

    private final PlayerJpaRepository playerJpaRepository;
    private final PlayerEntityMapper playerEntityMapper;

    public PlayerJpaAdapter(PlayerJpaRepository playerJpaRepository, PlayerEntityMapper playerEntityMapper) {
        this.playerJpaRepository = playerJpaRepository;
        this.playerEntityMapper = playerEntityMapper;
    }

    @Override
    public Optional<Player> findByAuthId(String authId) {
        return playerJpaRepository.findByIdWithFavorites(UUID.fromString(authId))
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Optional<Player> findByPlayerId(PlayerId playerId) {
        return playerJpaRepository.findByIdWithFavorites(playerId.value())
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Player savePlayer(Player player, String authId) {
        PlayerJpaEntity entity = playerEntityMapper.toEntity(player);
        entity.setAuthId(authId);
        PlayerJpaEntity savedEntity = playerJpaRepository.save(entity);
        return playerEntityMapper.toDomain(savedEntity);
    }

    @Override
    public List<Player> findAllPlayers() {
        return playerJpaRepository.findAllWithFavourites().stream()
                .map(playerEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updatePlayer(Player player) {
        PlayerJpaEntity existingEntity = playerJpaRepository.findByIdWithFavorites(player.id().value())
                .orElseThrow(() -> new PlayerNotFoundException(player.id()));

        existingEntity.setUsername(player.username().value());
        existingEntity.setEmail(player.email().value());

        existingEntity.setFavoriteGameIds(
                player.favoriteGames().stream()
                        .map(GameId::id)
                        .collect(Collectors.toList())
        );

        playerJpaRepository.save(existingEntity);
    }

    @Override
    public boolean existsPlayerWithId(PlayerId playerId) {
        return playerJpaRepository.existsById(playerId.value());
    }
}
