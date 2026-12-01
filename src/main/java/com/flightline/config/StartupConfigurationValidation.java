package com.flightline.config;

import com.flightline.catalogue.repository.ExerciseConfigurationRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class StartupConfigurationValidation implements ApplicationRunner {
    private final ExerciseConfigurationRepository repository;
    private final ConfigurationValidator validator;
    public StartupConfigurationValidation(ExerciseConfigurationRepository repository, ConfigurationValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }
    @Override @Transactional(readOnly = true)
    public void run(ApplicationArguments args) {
        // Historical versions remain immutable audit data and can use a retired
        // schema. Only the versions that this release can serve must be valid.
        repository.findLatestForEachExercise().forEach(config -> validator.parseAny(config.getConfigurationJson(), config.getVersion()));
    }
}
