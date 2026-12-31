package com.tripsync.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InitialAdminSeeder implements ApplicationRunner {

    private final InitialAdminService initialAdminService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initialAdminService.createInitialAdmin();
    }
}
