package org.axolotsh.localizationlib;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;
import org.axolotsh.localizationlib.abstraction.ILocalizationFactory;
import org.axolotsh.localizationlib.abstraction.ILocalizationService;
import org.axolotsh.localizationlib.providers.CollectionProvider;
import org.axolotsh.localizationlib.providers.ILocalizationEntriesProvider;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
public class LocalizationFactory implements ILocalizationFactory {
    public static final Locale DEFAULT_LOCALE = Locale.US;

    @Getter(AccessLevel.NONE)
    private Collection<ILocalizationEntriesProvider> providers;

    private volatile Map<Locale, Map<String, String>> storage = Collections.emptyMap();
    private Locale defaultLocale = DEFAULT_LOCALE;

    @Builder(toBuilder = true)
    public LocalizationFactory(Collection<ILocalizationEntriesProvider> providers, Locale defaultLocale) {
        this.providers = providers != null ? Set.copyOf(providers) : Collections.emptySet();

        if (defaultLocale != null)
            this.defaultLocale = defaultLocale;
    }

    public static class LocalizationFactoryBuilder {
        public LocalizationFactoryBuilder provider(ILocalizationEntry... entries) {
            return provider(new CollectionProvider(entries));
        }

        public LocalizationFactoryBuilder provider(ILocalizationEntriesProvider provider) {
            if (providers == null)
                providers = new HashSet<>();
            this.providers.add(provider);
            return this;
        }
    }

    public synchronized LocalizationFactory reloadProviders() {
        Map<Locale, Map<String, String>> newStorage = new HashMap<>();

        for (ILocalizationEntriesProvider provider : providers) {
            for (ILocalizationEntry entry : provider.provide()) {
                var locale = entry.locale() != null ? entry.locale() : defaultLocale;

                newStorage.computeIfAbsent(locale, k -> new HashMap<>())
                        .put(entry.key(), entry.value());
            }
        }

        newStorage.replaceAll((k, v) -> Collections.unmodifiableMap(v));
        this.storage = Collections.unmodifiableMap(newStorage);

        return this;
    }

    public ILocalizationService service() {
        return service(defaultLocale);
    }

    public ILocalizationService service(Locale locale) {
        return service(locale, defaultLocale);
    }

    public ILocalizationService service(Locale locale, Locale fallbackLocale) {
        return new LocalizationService(this, locale, fallbackLocale);
    }
}
