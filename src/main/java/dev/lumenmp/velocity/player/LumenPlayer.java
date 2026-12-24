package dev.lumenmp.velocity.player;

import com.velocitypowered.api.proxy.Player;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.LumenClient;
import dev.lumenmp.client.profile.Profile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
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

    public void sendMessage(final TranslationKey key, final ComponentLike... args) {
        this.player.sendMessage(this.render(key, args));
    }

    public Component render(final TranslationKey key, final ComponentLike... args) {
        return this.render(Component.translatable(key.key()).arguments(args));
    }

    public Component render(final TranslatableComponent component) {
        final Optional<Profile> profileOptional =
                this.client.profileService().findProfileById(this.player.getUniqueId());
        return profileOptional
                .map(profile -> GlobalTranslator.render(component, profile.locale()))
                .orElse(component);
    }
}
