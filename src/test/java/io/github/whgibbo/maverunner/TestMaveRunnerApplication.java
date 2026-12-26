package io.github.whgibbo.maverunner;

import org.springframework.boot.SpringApplication;

/** Runs the app locally against throwaway containers: {@code ./mvnw spring-boot:test-run}. */
class TestMaveRunnerApplication {

    public static void main(String[] args) {
        SpringApplication.from(MaveRunnerApplication::main).with(TestcontainersConfiguration.class).run(args);
    }
}
