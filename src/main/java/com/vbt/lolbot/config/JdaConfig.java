package com.vbt.lolbot.config;

import com.vbt.lolbot.listener.SlashCommandListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.cache.CacheFlag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * JDA örneğini bir Spring bean'i olarak kurar. Intent'leri en aza indirger
 * (slash komutları için gateway intent gerekmez) ve listener'ları kaydeder.
 */
@Configuration
public class JdaConfig {

    @Bean(destroyMethod = "shutdown")
    public JDA jda(BotProperties properties, SlashCommandListener slashCommandListener) throws InterruptedException {
        JDA jda = JDABuilder.createLight(properties.token(), GatewayIntent.getIntents(0))
                .disableCache(CacheFlag.getPrivileged())
                .setActivity(net.dv8tion.jda.api.entities.Activity.playing("/matchup"))
                .addEventListeners(slashCommandListener)
                .build();

        // Komut register etmeden önce gateway'e bağlanmayı bekle.
        jda.awaitReady();
        return jda;
    }
}
