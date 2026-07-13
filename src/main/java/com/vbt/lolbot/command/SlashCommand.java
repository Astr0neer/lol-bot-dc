package com.vbt.lolbot.command;

import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;

/**
 * Tüm slash komut handler'larının uyguladığı ortak arayüz. Her komut bir
 * Spring bean'idir; listener bunları adına göre otomatik yönlendirir.
 */
public interface SlashCommand {

    /** Discord'daki komut adı (ör. "champion"). */
    String getName();

    /** Register için komut tanımı (options dahil). */
    CommandData getData();

    /** Komut tetiklendiğinde çalışır. */
    void execute(SlashCommandInteractionEvent event);

    /**
     * Autocomplete destekleyen komutlar bunu override eder. Varsayılan olarak
     * boş yanıt döner (autocomplete yok).
     */
    default void autocomplete(CommandAutoCompleteInteractionEvent event) {
        event.replyChoices().queue();
    }
}
