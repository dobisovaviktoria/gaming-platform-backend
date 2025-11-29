package be.kdg.banditgames.game.adapter.out;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.out.AchievementRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AchievementAdapter implements AchievementRepositoryPort {

    private final AchievementRepository jpaRepo;
    private final AchievementEntityMapper mapper;

    public AchievementAdapter(
            AchievementRepository jpaRepo,
            AchievementEntityMapper mapper
    ) {
        this.jpaRepo = jpaRepo;
        this.mapper = mapper;
    }

    @Override
    public List<Achievement> findByGameId(String gameId) {
        return jpaRepo.findByGameId(gameId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Achievement> findById(UUID id) {
        return jpaRepo.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Achievement save(Achievement achievement) {
        var entity = mapper.toEntity(achievement);
        return mapper.toDomain(jpaRepo.save(entity));
    }
}
