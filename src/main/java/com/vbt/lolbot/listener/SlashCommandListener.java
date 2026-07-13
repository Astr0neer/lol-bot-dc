package com.vbt.lolbot.listener;

import com.vbt.lolbot.command.SlashCommand;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Gelen slash komut olaylarını adına göre doğru handler'a yönlendirir.
 * İş mantığı içermez — yalnızca dispatch ve üst düzey hata yakalama yapar.
 */
@Component
public class SlashCommandListener extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(SlashCommandListener.class);

    private final Map<String, SlashCommand> commands;

    public SlashCommandListener(List<SlashCommand> commandList) {
        this.commands = commandList.stream()
                .collect(Collectors.toUnmodifiableMap(SlashCommand::getName, Function.identity()));
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        SlashCommand command = commands.get(event.getName());
        if (command == null) {
            log.warn("Bilinmeyen komut: {}", event.getName());
            return;
        }

        try {
            command.execute(event);
        } catch (Exception e) {
            log.error("'{}' komutu işlenirken hata", event.getName(), e);
            respondWithError(event);
        }
    }

    @Override
    public void onCommandAutoCompleteInteraction(CommandAutoCompleteInteractionEvent event) {
        SlashCommand command = commands.get(event.getName());
        if (command == null) {
            return;
        }
        try {
            command.autocomplete(event);
        } catch (Exception e) {
            log.error("'{}' komutu için autocomplete hatası", event.getName(), e);
        }
    }

    private void respondWithError(SlashCommandInteractionEvent event) {
        String message = "Bir hata oluştu, lütfen daha sonra tekrar dene.";
        if (event.isAcknowledged()) {
            event.getHook().sendMessage(message).setEphemeral(true).queue();
        } else {
            event.reply(message).setEphemeral(true).queue();
        }
    }
}
