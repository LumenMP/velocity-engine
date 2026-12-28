package dev.lumenmp.velocity.i18n;

import com.crowdin.client.Client;
import dev.kurai.i18n4j.TranslationStore;
import dev.kurai.i18n4j.adventure.BuiltinMiniMessageTranslator;
import dev.kurai.i18n4j.crowdin.CrowdinTranslationProvider;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.Translator;

public final class TranslationService {

    private final CrowdinTranslationProvider provider;
    private final Client crowdinClient;

    private volatile TranslationStore store = TranslationStore.translationStore();
    private Translator translator;

    public TranslationService(final CrowdinTranslationProvider provider, final Client crowdinClient) {
        this.provider = provider;
        this.crowdinClient = crowdinClient;
    }

    public synchronized int reload() {
        final var translations = this.provider.provideTranslations(this.crowdinClient);
        final TranslationStore reloadedStore = TranslationStore.translationStore();
        reloadedStore.insertMany(translations);

        final Translator previousTranslator = this.translator;
        this.translator = new BuiltinMiniMessageTranslator(reloadedStore);
        this.store = reloadedStore;

        GlobalTranslator.translator().addSource(this.translator);
        if (previousTranslator != null) {
            GlobalTranslator.translator().removeSource(previousTranslator);
        }
        return translations.size();
    }

    public TranslationStore store() {
        return this.store;
    }
}
