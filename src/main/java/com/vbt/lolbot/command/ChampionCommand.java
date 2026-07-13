package com.vbt.lolbot.command;

import com.vbt.lolbot.model.Champion;
import com.vbt.lolbot.service.ChampionService;
import com.vbt.lolbot.util.EmbedColors;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * /champion komutu: bir şampiyon için genel rün, çekirdek eşya ve ipucu
 * önerilerini zengin bir embed olarak gösterir. Örnek: /champion vayne
 *
 * <p>"champion" seçeneği autocomplete destekler; kullanıcı yazarken ada göre
 * eşleşen şampiyonlar listelenir.
 */
@Component
public class ChampionCommand implements SlashCommand {

    private static final Logger log = LoggerFactory.getLogger(ChampionCommand.class);

    private static final String COMMAND_NAME = "champion";
    private static final String OPT_CHAMPION = "champion";

    private final ChampionService championService;

    public ChampionCommand(ChampionService championService) {
        this.championService = championService;
    }

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public CommandData getData() {
        // OptionData(type, name, description, required, autoComplete)
        return Commands.slash(COMMAND_NAME, "Bir şampiyon için rün, eşya ve ipucu önerilerini gösterir")
                .addOptions(new OptionData(
                        OptionType.STRING, OPT_CHAMPION, "Şampiyon adı (ör. vayne)", true, true));
    }

    @Override
    public void execute(SlashCommandInteractionEvent event) {
        event.deferReply().queue();

        String query = event.getOption(OPT_CHAMPION).getAsString();

        championService.find(query).ifPresentOrElse(
                champion -> event.getHook().sendMessageEmbeds(buildEmbed(champion)).queue(),
                () -> {
                    log.info("Şampiyon bulunamadı: {}", query);
                    event.getHook()
                            .sendMessage("**%s** için veri bulunamadı. Öneriler için yazarken listeden seç."
                                    .formatted(query))
                            .queue();
                }
        );
    }

    @Override
    public void autocomplete(CommandAutoCompleteInteractionEvent event) {
        if (!OPT_CHAMPION.equals(event.getFocusedOption().getName())) {
            event.replyChoices().queue();
            return;
        }
        String typed = event.getFocusedOption().getValue();
        List<Command.Choice> choices = championService.suggest(typed).stream()
                // Görünen etiket: ad; gönderilen değer: id (execute'ta güvenli arama).
                .map(c -> new Command.Choice(c.name(), c.id()))
                .toList();
        event.replyChoices(choices).queue();
    }

    private static final String PLACEHOLDER = "Yakında eklenecek";

    private MessageEmbed buildEmbed(Champion champion) {
        boolean curated = isCurated(champion);

        EmbedBuilder embed = new EmbedBuilder()
                .setColor(EmbedColors.PRIMARY)
                .setAuthor("Şampiyon Rehberi", null, champion.image())
                .setTitle("%s — %s".formatted(champion.name(), champion.title()))
                .setThumbnail(champion.image());

        String roles = rolesLine(champion.tags());
        if (roles != null) {
            embed.setDescription(roles);
        }

        embed.addField("🔮 Önerilen Rünler", bulletList(champion.recommendedRunes()), true)
                .addField("⚔️ Çekirdek Eşyalar", bulletList(champion.coreItems()), true)
                .addBlankField(true) // 3'lü satırda hizalamayı düzeltir
                .addField("💡 İpuçları", nullToDash(champion.tips()), false)
                // Büyük splash görseli — embed'i belirgin biçimde güzelleştirir.
                .setImage(champion.splashUrl())
                .setFooter(curated ? "League of Legends" : "League of Legends • kürasyon yakında");

        return embed.build();
    }

    /** Kürasyonlu mu? Placeholder rün varsa henüz kürasyon yapılmamıştır. */
    private static boolean isCurated(Champion champion) {
        List<String> runes = champion.recommendedRunes();
        return runes != null && !runes.isEmpty() && !runes.contains(PLACEHOLDER);
    }

    private static String rolesLine(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return "🎭 " + String.join(" • ", tags);
    }

    private static String bulletList(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (String item : items) {
            sb.append("• ").append(item).append('\n');
        }
        return sb.toString().stripTrailing();
    }

    private static String nullToDash(String value) {
        return (value == null || value.isBlank()) ? "-" : value;
    }
}
