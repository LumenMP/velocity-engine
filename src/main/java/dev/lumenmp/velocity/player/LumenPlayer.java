package dev.lumenmp.velocity.player;

import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.translation.GlobalTranslator;

import java.util.Optional;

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
        this.player.sendMessage(this.render(key));
    }

    public Component render(final TranslationKey key) {
        final Optional<Profile> profileOptional = this.client.profileService().findProfileById(this.player.getUniqueId());
        final TranslatableComponent translatable = Component.translatable(key.key());
        return profileOptional.map(profile -> GlobalTranslator.render(translatable, profile.locale())).orElse(translatable);
    }
}
