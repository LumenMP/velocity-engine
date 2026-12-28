package dev.lumenmp.velocity.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.command.annotation.RequiredWeight;
import dev.lumenmp.velocity.player.LumenPlayer;
import dev.lumenmp.velocity.i18n.TranslationService;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;

import static net.kyori.adventure.text.Component.text;

@Command("vlumen")
@RequiredWeight(200)
public final class LumenCommand {

    private static final TranslationKey RELOAD_KEY =
            TranslationKeys.COMMAND_KEY.append("vlumen").append("translation").append("reload");

    private final VelocityEngine engine;
    private final TranslationService translationService;

    public LumenCommand(final VelocityEngine engine, final TranslationService translationService) {
        this.engine = engine;
        this.translationService = translationService;
    }

    @Subcommand("translation reload")
    public void reloadTranslations(final LumenPlayer sender) {
        this.engine
                .server()
                .getScheduler()
                .buildTask(this.engine, () -> this.reload(sender))
                .schedule();
    }

    private void reload(final LumenPlayer sender) {
        final int count;
        try {
            count = this.translationService.reload();
        } catch (final RuntimeException e) {
            this.engine.logger().error("Failed to reload translations", e);
            sender.sendMessage(RELOAD_KEY.append("failure"));
            return;
        }

        this.engine.logger().info("Reloaded {} translations", count);
        sender.sendMessage(RELOAD_KEY.append("success"), text(count));
    }
}
