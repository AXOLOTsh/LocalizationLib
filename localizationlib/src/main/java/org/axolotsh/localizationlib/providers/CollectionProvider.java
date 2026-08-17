package org.axolotsh.localizationlib.providers;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;

import lombok.Builder;
import lombok.Getter;
import lombok.Singular;
import lombok.experimental.Accessors;

@Getter
@Accessors(chain = true, fluent = true)
@Builder(toBuilder = true)
public class CollectionProvider implements ILocalizationEntriesProvider {
    private Collection<ILocalizationEntry> entries;

    public Collection<ILocalizationEntry> provide() {
        return Collections.unmodifiableCollection(entries);
    }

    public CollectionProvider(ILocalizationEntry... entries) {
        this.entries = Set.of(entries);
    }

    public CollectionProvider(@Singular Collection<ILocalizationEntry> entries) {
        this.entries = entries;
    }
}
