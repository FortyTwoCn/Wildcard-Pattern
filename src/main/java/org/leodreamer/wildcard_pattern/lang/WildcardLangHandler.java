package org.leodreamer.wildcard_pattern.lang;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import java.util.Map;
import java.util.Map.Entry;
import org.leodreamer.wildcard_pattern.util.ReflectUtils;

public class WildcardLangHandler {
    public static void init(RegistrateLangProvider provider) {
        for (Class<?> clazz : ReflectUtils.getClassesWithAnnotation(DataGenScanned.class)) {
            Map<RegisterLanguage, String> langMap = ReflectUtils.getStaticFieldsWithAnnotation(clazz, RegisterLanguage.class, String.class);

            for (Entry<RegisterLanguage, String> entry : langMap.entrySet()) {
                String key = entry.getValue();
                String translation = entry.getKey().value();
                provider.add(key, translation);
            }
        }
    }
}
