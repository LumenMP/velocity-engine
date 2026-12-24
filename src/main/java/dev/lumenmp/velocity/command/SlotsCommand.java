package dev.lumenmp.velocity.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.velocity.TranslationKeys;
import dev.lumenmp.velocity.VelocityEngine;
import dev.lumenmp.velocity.command.annotation.RequiredWeight;
import dev.lumenmp.velocity.player.LumenPlayer;
import revxrsal.commands.annotation.Command;

import static net.kyori.adventure.text.Component.text;

@RequiredWeight(201)
public final class SlotsCommand {

    private static final TranslationKey SLOTS_KEY = TranslationKeys.COMMAND_KEY.append("slots");

    private final VelocityEngine engine;

    public SlotsCommand(final VelocityEngine engine) {
        this.engine = engine;
    }

    @Command("slots")
    public void current(final LumenPlayer sender) {
        sender.sendMessage(SLOTS_KEY.append("current_slots"), text(this.engine.slots()));
    }

    @Command("slots")
    public void set(final LumenPlayer sender, final String value) {
        final int slots;
        try {
            slots = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            sender.sendMessage(SLOTS_KEY.append("invalid_value"));
            return;
        }

        if (slots < 0) {
            sender.sendMessage(SLOTS_KEY.append("invalid_value"));
            return;
        }

        sender.sendMessage(SLOTS_KEY.append("success"), text(this.engine.slots()), text(slots));
        this.engine.slots(slots);
    }
}
