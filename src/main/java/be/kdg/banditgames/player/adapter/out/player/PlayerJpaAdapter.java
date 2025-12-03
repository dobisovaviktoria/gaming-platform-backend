package be.kdg.banditgames.player.adapter.out.player;

import be.kdg.banditgames.player.domain.exceptions.PlayerNotFoundException;
import be.kdg.banditgames.player.domain.Player;
import be.kdg.banditgames.player.domain.valueobject.GameId;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerPort;
import be.kdg.banditgames.player.port.out.SavePlayerPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PlayerJpaAdapter implements LoadPlayerPort, SavePlayerPort {

    private final PlayerRepository playerRepository;
    private final PlayerEntityMapper playerEntityMapper;

    public PlayerJpaAdapter(PlayerRepository playerRepository, PlayerEntityMapper playerEntityMapper) {
        this.playerRepository = playerRepository;
        this.playerEntityMapper = playerEntityMapper;
    }

    @Override
    public Optional<Player> findByAuthId(String authId) {
        return playerRepository.findByAuthId(authId)
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Optional<Player> findByPlayerId(PlayerId playerId) {
        return playerRepository.findById(playerId.value())
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Player savePlayer(Player player, String authId) {
        PlayerEntity entity = playerEntityMapper.toEntity(player);
        entity.setAuthId(authId);
        PlayerEntity savedEntity = playerRepository.save(entity);
        return playerEntityMapper.toDomain(savedEntity);
    }

    @Override
    public List<Player> findAllPlayers() {
        return playerRepository.findAll().stream()
                .map(playerEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updatePlayer(Player player) {
        PlayerEntity existingEntity = playerRepository.findById(player.id().value())
                .orElseThrow(() -> new PlayerNotFoundException(player.id()));

        existingEntity.setUsername(player.username().value());
        existingEntity.setEmail(player.email().value());

        existingEntity.setFavoriteGameIds(
                player.favoriteGames().stream()
                        .map(GameId::value)
                        .collect(Collectors.toList())
        );

        playerRepository.save(existingEntity);
    }

    @Override
    public boolean existsPlayerWithId(PlayerId playerId) {
        return playerRepository.existsById(playerId.value());
    }
}
