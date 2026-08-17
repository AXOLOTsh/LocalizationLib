package org.axolotsh.localizationlib.providers;

import java.io.File;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;
import org.jetbrains.annotations.Nullable;

import com.google.gson.Gson;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
@Builder(toBuilder = true)
public class DirectoryProvider implements ILocalizationEntriesProvider {
    @NonNull
    private File directory;
    @Builder.Default
    private Charset charset = Charset.defaultCharset();
    @Builder.Default
    private Gson gson = JsonProvider.DEFAULT_GSON;

    @Nullable
    private Runnable onEmptyInitializer;

    public Collection<ILocalizationEntry> provide() {
        if (isEmptyDirectory()) {
            if (onEmptyInitializer == null)
                return Collections.emptySet();
            onEmptyInitializer.run();
        }

        var files = directory.listFiles();
        Collection<ILocalizationEntry> allEntries = new HashSet<>();

        for (var file : files) {
            if (file.isFile()) {
                var fileProvider = FileProvider.builder()
                        .file(file)
                        .charset(this.charset)
                        .gson(this.gson)
                        .build();

                allEntries.addAll(fileProvider.provide());
            }
        }

        return allEntries;
    }

    private boolean isEmptyDirectory() {
        if (directory == null || !directory.exists())
            return true;
        if (directory.isDirectory()) {
            var files = directory.listFiles();
            return files == null || files.length == 0;
        }
        return false;
    }
}
