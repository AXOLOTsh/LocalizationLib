package org.axolotsh.localizationlib.providers;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

import org.axolotsh.localizationlib.LocalizationEntry;
import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import com.google.gson.reflect.TypeToken;

import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
@Builder(toBuilder = true)
public class JsonProvider implements ILocalizationEntriesProvider {
    static final Gson DEFAULT_GSON = new GsonBuilder()
            .setStrictness(Strictness.LENIENT)
            .create();

    private String json;
    private Locale locale;

    @Builder.Default
    private Gson gson = DEFAULT_GSON;

    public Collection<ILocalizationEntry> provide() {
        return provide(locale, json, gson);
    }

    public static Collection<ILocalizationEntry> provide(Locale locale, String json, Gson gson) {
        var mapType = new TypeToken<Map<String, String>>() {
        }.getType();
        Map<String, String> map = gson.fromJson(json, mapType);
        if (map == null)
            return Collections.emptySet();

        Collection<ILocalizationEntry> result = new HashSet<>();
        map.forEach((key, value) -> {
            result.add(new LocalizationEntry(locale, key, value));
        });

        return result;
    }
}
