package org.leodreamer.wildcard_pattern.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData;
import org.objectweb.asm.Type;

public class ReflectUtils {
    public static <T> T getFieldValue(Object obj, String fieldName, Class<T> fieldType) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return fieldType.cast(field.get(obj));
        } catch (Exception exception) {
            throw new RuntimeException("Failed to get field value: " + fieldName, exception);
        }
    }

    public static List<Class<?>> getClassesWithAnnotation(Class<? extends Annotation> annotation) {
        List<Class<?>> classes = new ArrayList<>();
        Type annoType = Type.getType(annotation);

        for (ModFileScanData data : ModList.get().getAllScanData()) {
            for (AnnotationData annoData : data.getAnnotations()) {
                Type a = annoData.annotationType();
                if (Objects.equals(a, annoType)) {
                    try {
                        classes.add(Class.forName(annoData.memberName()));
                    } catch (ClassNotFoundException exception) {
                        throw new RuntimeException(exception);
                    }
                }
            }
        }

        return classes;
    }

    public static <A extends Annotation, F> Map<A, F> getStaticFieldsWithAnnotation(Class<?> clazz, Class<A> annotationType, Class<F> fieldType) {
        Map<A, F> result = new HashMap<>();

        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(annotationType)) {
                A anno = field.getAnnotation(annotationType);
                field.setAccessible(true);

                try {
                    F key = fieldType.cast(field.get(null));
                    if (key == null) {
                        throw new RuntimeException(
                            "Field " + field.getName() + " in class " + clazz.getName() + " is null. Probably not initialized yet as it is not static."
                        );
                    }

                    result.put(anno, key);
                } catch (IllegalAccessException exception) {
                    throw new RuntimeException(exception);
                }
            }
        }

        return result;
    }
}
