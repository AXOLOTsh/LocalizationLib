package org.axolotsh.localizationlib.providers;

import java.util.Collection;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;

public interface ILocalizationEntriesProvider {
    public Collection<ILocalizationEntry> provide();
}
