package be.kdg.banditgames.game.adapter.out.data;

import be.kdg.banditgames.game.adapter.out.achievement.AchievementJpaEntity;
import be.kdg.banditgames.game.domain.GeneratedData;
import be.kdg.banditgames.game.port.out.LoadGeneratedDataPort;
import be.kdg.banditgames.game.port.out.SaveGeneratedDataPort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeneratedDataJpaAdapter implements SaveGeneratedDataPort, LoadGeneratedDataPort {

    private final GeneratedDataJpaRepository repository;
    private final GeneratedDataEntityMapper mapper;

    public GeneratedDataJpaAdapter(
            GeneratedDataJpaRepository repository,
            GeneratedDataEntityMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public GeneratedData save(GeneratedData generatedData) {
        GeneratedDataEntity entity = mapper.toEntity(generatedData);
        GeneratedDataEntity savedEntity = repository.save(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public List<GeneratedData> loadGeneratedData() {
        List<GeneratedDataEntity> entities = repository.findAll();
        return entities.stream().map(mapper::toDomain).toList();
    }
}
