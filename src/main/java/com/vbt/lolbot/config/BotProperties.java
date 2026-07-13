package com.vbt.lolbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Bot konfigürasyonu. Değerler application.yml'den, sırlar ise ortam
 * değişkenlerinden gelir. Token asla koda gömülmez.
 *
 * @param token   Discord bot token'ı (DISCORD_BOT_TOKEN)
 * @param guildId Geliştirmede guild-scoped komut register için guild id;
 *                boş ise global register yapılır
 */
@ConfigurationProperties(prefix = "bot")
public record BotProperties(String token, String guildId) {
}
