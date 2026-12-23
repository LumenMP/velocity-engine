package dev.lumenmp.velocity.player;

import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;

public final class LumenPlayer {

    private final Player player;
    private final LumenClient client;

    public LumenPlayer(final Player player, final LumenClient client) {
        this.player = player;
        this.client = client;
    }

    public static LumenPlayer player(final Player player) {
        return LumenPlayerHolder.instance().player(player);
    }

    public Player player() {
        return this.player;
    }

    public void sendMessage(final TranslationKey key) {
        this.client
                .profileService()
                .findProfileById(this.player.getUniqueId())
                .ifPresent(profile -> this.player.sendMessage(
                        GlobalTranslator.render(Component.translatable(key.key()), profile.locale())));
    }
}
