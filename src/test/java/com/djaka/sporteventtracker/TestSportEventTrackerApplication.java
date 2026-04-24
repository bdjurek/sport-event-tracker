package com.djaka.sporteventtracker;

import org.springframework.boot.SpringApplication;

public class TestSportEventTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.from(SportEventTrackerApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
