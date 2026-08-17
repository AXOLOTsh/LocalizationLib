package org.axolotsh.localizationlib.abstraction;

import java.util.Locale;

public interface ILocalizationEntry {
    public Locale locale();

    public String key();

    public String value();
}
