package org.axolotsh.localizationlib;

import java.util.Locale;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;
import org.jetbrains.annotations.Nullable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;

@Getter
@EqualsAndHashCode
@Accessors(chain = true, fluent = true)
@Builder(toBuilder = true)
@AllArgsConstructor
public class LocalizationEntry implements ILocalizationEntry {
    @Nullable
    private Locale locale;

    @NonNull
    private String key;
    @NonNull
    private String value;

    public LocalizationEntry(String key, String value) {
        this(null, key, value);
    }
}
