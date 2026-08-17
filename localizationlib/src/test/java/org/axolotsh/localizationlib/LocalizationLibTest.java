package org.axolotsh.localizationlib;

import com.google.gson.Gson;

import org.axolotsh.localizationlib.abstraction.ILocalizationEntry;
import org.axolotsh.localizationlib.abstraction.ILocalizationService;
import org.axolotsh.localizationlib.providers.CollectionProvider;
import org.axolotsh.localizationlib.providers.DirectoryProvider;
import org.axolotsh.localizationlib.providers.FileProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class LocalizationLibTest {

    private static final Gson GSON = new Gson();

    @TempDir
    Path tempDir;

    private File enFile;
    private File ruFile;

    @BeforeEach
    public void setup() throws IOException {
        enFile = tempDir.resolve("en.json").toFile();
        ruFile = tempDir.resolve("ru.json").toFile();

        try (FileWriter writer = new FileWriter(enFile, StandardCharsets.UTF_8)) {
            GSON.toJson(Map.of("message.greeting", "Hello World!", "btn.save", "Save"), writer);
        }

        try (FileWriter writer = new FileWriter(ruFile, StandardCharsets.UTF_8)) {
            GSON.toJson(Map.of("message.greeting", "Привет, Мир!"), writer);
        }
    }

    @Test
    public void testLocalizationEntryCreation() {
        LocalizationEntry entry = new LocalizationEntry(Locale.ENGLISH, "key", "value");
        assertEquals(Locale.ENGLISH, entry.locale());
        assertEquals("key", "key");
        assertEquals("value", entry.value());

        LocalizationEntry entryNoLocale = new LocalizationEntry("key2", "value2");
        assertNull(entryNoLocale.locale());

        assertThrows(NullPointerException.class, () -> new LocalizationEntry(null, null));
    }

    @Test
    public void testCollectionProvider() {
        LocalizationEntry entry1 = new LocalizationEntry(Locale.ENGLISH, "k1", "v1");
        LocalizationEntry entry2 = new LocalizationEntry(Locale.ENGLISH, "k2", "v2");

        CollectionProvider provider = new CollectionProvider(entry1, entry2);
        Collection<ILocalizationEntry> entries = provider.provide();

        assertEquals(2, entries.size());
        assertTrue(entries.contains(entry1));

        assertThrows(UnsupportedOperationException.class, () -> entries.add(new LocalizationEntry("k3", "v3")));
    }

    @Test
    public void testFileProviderAutomaticLocale() {
        FileProvider fileProvider = FileProvider.builder()
                .file(enFile)
                .charset(StandardCharsets.UTF_8)
                .gson(GSON)
                .build();

        Collection<ILocalizationEntry> entries = fileProvider.provide();
        assertEquals(2, entries.size());

        ILocalizationEntry greetingEntry = entries.stream()
                .filter(e -> e.key().equals("message.greeting"))
                .findFirst()
                .orElseThrow();

        assertEquals(Locale.ENGLISH, greetingEntry.locale());
        assertEquals("Hello World!", greetingEntry.value());
    }

    @Test
    public void testDirectoryProvider() {
        DirectoryProvider directoryProvider = DirectoryProvider.builder()
                .directory(tempDir.toFile())
                .charset(StandardCharsets.UTF_8)
                .gson(GSON)
                .build();

        Collection<ILocalizationEntry> entries = directoryProvider.provide();
        assertEquals(3, entries.size());
    }

    @Test
    public void testFactoryAndServiceWithCollectionProvider() {
        LocalizationEntry enGreeting = new LocalizationEntry(Locale.US, "message.greeting", "Hello World!");
        LocalizationEntry ruGreeting = new LocalizationEntry(Locale.forLanguageTag("ru"), "message.greeting",
                "Привет, Мир!");

        LocalizationEntry defaultGreeting = new LocalizationEntry("message.fallback", "Default Fallback");

        LocalizationFactory factory = LocalizationFactory.builder()
                .defaultLocale(Locale.US)
                .provider(enGreeting, ruGreeting, defaultGreeting)
                .build();

        assertTrue(factory.storage().isEmpty());

        factory.reloadProviders();
        assertFalse(factory.storage().isEmpty());

        assertEquals("Default Fallback", factory.storage().get(Locale.US).get("message.fallback"));

        ILocalizationService serviceEn = factory.service(Locale.US);
        assertEquals("Hello World!", serviceEn.translate("message.greeting"));

        ILocalizationService serviceRu = factory.service(Locale.forLanguageTag("ru"));
        assertEquals("Привет, Мир!", serviceRu.translate("message.greeting"));
    }

    @Test
    public void testServiceFallbackLogic() {
        CollectionProvider provider = new CollectionProvider(
                new LocalizationEntry(Locale.US, "message.greeting", "Hello World!"),
                new LocalizationEntry(Locale.US, "btn.save", "Save"),
                new LocalizationEntry(Locale.forLanguageTag("ru"), "message.greeting", "Привет, Мир!"));

        LocalizationFactory factory = LocalizationFactory.builder()
                .defaultLocale(Locale.US)
                .provider(provider)
                .build()
                .reloadProviders();

        ILocalizationService service = factory.service(Locale.forLanguageTag("ru"), Locale.US);

        assertEquals("Привет, Мир!", service.translate("message.greeting"));

        assertEquals("Save", service.translate("btn.save"));

        assertEquals("non.existent.key", service.translate("non.existent.key"));
    }

    @Test
    public void testServiceGetOptional() {
        CollectionProvider provider = new CollectionProvider(
                new LocalizationEntry(Locale.US, "message.greeting", "Hello World!"));

        LocalizationFactory factory = LocalizationFactory.builder()
                .defaultLocale(Locale.US)
                .provider(provider)
                .build()
                .reloadProviders();

        ILocalizationService service = factory.service(Locale.US);

        Optional<String> existing = service.get("message.greeting");
        assertTrue(existing.isPresent());
        assertEquals("Hello World!", existing.get());

        Optional<String> nonExisting = service.get("unknown.key");
        assertTrue(nonExisting.isEmpty());
    }
}