package de.phlup.circuitchaos.client.gui;

import lombok.Getter;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Getter
public class TextSupplier {

    public static final Map<String, Properties> LANGUAGES = new HashMap<>();

    private static final String LANGUAGE_RESOURCE_PATTERN = "classpath*:languages/messages_*.properties";
    private static final String DEFAULT_LANGUAGE          = "en";

    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);

    private String selectedLanguage;

    public TextSupplier(ResourcePatternResolver resourcePatternResolver, String defaultLanguage) {
        if (LANGUAGES.isEmpty()) {
            loadLanguages(resourcePatternResolver);
        }
        selectedLanguage = LANGUAGES.containsKey(defaultLanguage) ? defaultLanguage : DEFAULT_LANGUAGE;
    }

    private void loadLanguages(ResourcePatternResolver resourcePatternResolver) {
        try {
            Resource[] resources = resourcePatternResolver.getResources(LANGUAGE_RESOURCE_PATTERN);
            Arrays.stream(resources).forEach(this::loadLanguage);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load help languages", e);
        }
    }

    private void loadLanguage(Resource resource) {
        Properties properties = new Properties();
        try (InputStream input = resource.getInputStream(); InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            properties.load(reader);
            String code = properties.getProperty("language.code");
            if (code == null) {
                throw new IllegalStateException("Missing language.code in " + resource);
            }
            LANGUAGES.put(code, properties);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load help language " + resource, e);
        }
    }

    public String get(String key) {
        Properties properties = LANGUAGES.get(selectedLanguage);

        String value = properties.getProperty(key);

        if (value == null && !DEFAULT_LANGUAGE.equals(selectedLanguage)) {
            value = LANGUAGES.get(DEFAULT_LANGUAGE).getProperty(key);
        }

        return value != null ? value : key;
    }

    public void setLanguage(String language) {
        if (!LANGUAGES.containsKey(language) || language.equals(selectedLanguage)) {
            return;
        }

        String oldLanguage = selectedLanguage;
        selectedLanguage = language;

        changes.firePropertyChange("language", oldLanguage, language);
    }

    public void addLanguageChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("language", listener);
    }

    public void removeLanguageChangeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener("language", listener);
    }

}
