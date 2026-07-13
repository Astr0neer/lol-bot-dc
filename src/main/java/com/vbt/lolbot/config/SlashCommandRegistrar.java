package com.vbt.lolbot.config;

import com.vbt.lolbot.command.SlashCommand;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Tüm SlashCommand bean'lerinin komut verisini Discord'a upsert eder.
 *
 * <p>guild-id ayarlıysa (geliştirme) guild-scoped register yapılır — anında
 * yayılır. Boşsa (production) global register yapılır — yayılması ~1 saat sürebilir.
 */
@Component
public class SlashCommandRegistrar {

    private static final Logger log = LoggerFactory.getLogger(SlashCommandRegistrar.class);

    private final JDA jda;
    private final BotProperties properties;
    private final List<SlashCommand> commands;

    public SlashCommandRegistrar(JDA jda, BotProperties properties, List<SlashCommand> commands) {
        this.jda = jda;
        this.properties = properties;
        this.commands = commands;
        register();
    }

    private void register() {
        List<CommandData> data = commands.stream()
                .map(SlashCommand::getData)
                .toList();

        if (StringUtils.hasText(properties.guildId())) {
            Guild guild = jda.getGuildById(properties.guildId());
            if (guild == null) {
                log.warn("guild-id={} bulunamadı; global register'a düşülüyor", properties.guildId());
                jda.updateCommands().addCommands(data).queue();
                return;
            }
            log.info("{} komut guild-scoped register ediliyor (guildId={})", data.size(), properties.guildId());
            guild.updateCommands().addCommands(data).queue();
        } else {
            log.info("{} komut global register ediliyor", data.size());
            jda.updateCommands().addCommands(data).queue();
        }
    }
}
