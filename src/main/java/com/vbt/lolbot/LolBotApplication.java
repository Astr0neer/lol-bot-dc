package com.vbt.lolbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * League of Legends matchup Discord botunun giriş noktası.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class LolBotApplication {

    public static void main(String[] args) {
        SpringApplication.run(LolBotApplication.class, args);
    }
}
