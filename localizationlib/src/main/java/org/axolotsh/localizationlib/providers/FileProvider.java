package org.axolotsh.localizationlib.providers;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

import org.axolotsh.localizationlib.LocalizationEntry;
import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;
import org.jetbrains.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
@Builder(toBuilder = true)
public class FileProvider implements ILocalizationEntriesProvider {
    private File file;
    @Builder.Default
    private Charset charset = Charset.defaultCharset();

    @Nullable
    private Locale locale;

    @Nullable
    private Runnable onEmptyInitializer;
    @Builder.Default
    private Gson gson = JsonProvider.DEFAULT_GSON;

    public Collection<ILocalizationEntry> provide() {
        if (isEmptyFile())
            onEmptyInitializer.run();

        var fileLocale = locale == null ? Locale.forLanguageTag(fileName()) : locale;

        try (var reader = new FileReader(file, charset)) {
            var mapType = new TypeToken<Map<String, String>>() {
            }.getType();
            Map<String, String> map = gson.fromJson(reader, mapType);
            if (map == null)
                return Collections.emptySet();

            Collection<ILocalizationEntry> result = new HashSet<>();
            map.forEach((key, value) -> {
                result.add(new LocalizationEntry(fileLocale, key, value));
            });

            return result;
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private String fileName() {
        var fileName = file.getName();
        var dotIndex = fileName.lastIndexOf('.');

        return (dotIndex == -1) ? fileName : fileName.substring(0, dotIndex);
    }

    private boolean isEmptyFile() {
        if (file == null || !file.exists())
            return true;
        return false;
    }
}
