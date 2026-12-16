package com.teratech.isis.converter;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.hibernate.proxy.HibernateProxy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.temporal.Temporal;
import java.util.*;

public class GenericShallowConverter {

    private static final Logger LOG = LoggerFactory.getLogger(GenericShallowConverter.class);

    public <T> T toBasicCopy(T source) {
        return convert(source, 0, 1, Collections.newSetFromMap(new IdentityHashMap<>()));
    }
    public <T> List<T> toBasicCopy(List<T> source) {
        List<T> output = new ArrayList<>(source.size());
        for (T item : source) {
            output.add(toBasicCopy(item));
        }
        return output;
    }

    /**
     * @param maxManyToOneDepth profondeur max des sous-objets ManyToOne (ex: 1 = seulement la cible directe en version "basic")
     */
    public <T> T toBasicCopy(T source, int maxManyToOneDepth) {
        return convert(source, 0, maxManyToOneDepth, Collections.newSetFromMap(new IdentityHashMap<>()));
    }

    @SuppressWarnings("unchecked")
    private <T> T convert(T source, int currentDepth, int maxDepth, Set<Object> visited) {
        if (source == null) {
            return null;
        }

        Object unwrapped = unwrapProxy(source);
        if (unwrapped == null) {
            return null;
        }

        if (isBasicValue(unwrapped)) {
            return (T) unwrapped;
        }

        if (visited.contains(unwrapped)) {
            return null;
        }
        visited.add(unwrapped);

        Class<?> targetClass = unwrapped.getClass();
        T copy = (T) instantiate(targetClass);
        if (copy == null) {
            return null;
        }

        copyBasicFields(unwrapped, copy);

        if (currentDepth < maxDepth) {
            copyManyToOneTargets(unwrapped, copy, currentDepth, maxDepth, visited);
        }

        return copy;
    }

    private void copyBasicFields(Object source, Object target) {
        ReflectionUtils.doWithFields(source.getClass(), field -> {
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
                return;
            }
            if (isIgnoredCollectionOrRelation(field)) {
                return;
            }
            LOG.info(String.format("Copying field %s from %s to %s", field.getName(), source.getClass().getName(), target.getClass().getName()));
            ReflectionUtils.makeAccessible(field);
            Object value = field.get(source);
            if (value == null) {
                return;
            }

            // Garde-fou supplémentaire si l'implémentation runtime est une collection/map/tableau
            if (value instanceof Collection<?> || value instanceof Map<?, ?> || value.getClass().isArray()) {
                return;
            }

            Object unwrappedValue = unwrapProxy(value);
            if (unwrappedValue != null && isBasicValue(unwrappedValue)) {
                Field targetField = ReflectionUtils.findField(target.getClass(), field.getName());
                if (targetField != null && !Modifier.isFinal(targetField.getModifiers())) {
                    ReflectionUtils.makeAccessible(targetField);
                    targetField.set(target, unwrappedValue);
                }
            }
        });
    }

    private void copyManyToOneTargets(Object source,
                                      Object target,
                                      int currentDepth,
                                      int maxDepth,
                                      Set<Object> visited) {
        ReflectionUtils.doWithFields(source.getClass(), field -> {
            if (Modifier.isStatic(field.getModifiers())) {
                return;
            }
            if (!isManyToOneOrOneToOne(field)) {
                return;
            }

            ReflectionUtils.makeAccessible(field);
            Object related = field.get(source);
            if (related == null) {
                return;
            }

            Object relatedCopy = convert(related, currentDepth + 1, maxDepth, visited);
            if (relatedCopy != null) {
                Field targetField = ReflectionUtils.findField(target.getClass(), field.getName());
                if (targetField != null && !Modifier.isFinal(targetField.getModifiers())) {
                    ReflectionUtils.makeAccessible(targetField);
                    targetField.set(target, relatedCopy);
                }
            }
        });
    }

    private boolean isIgnoredCollectionOrRelation(Field field) {
        return Collection.class.isAssignableFrom(field.getType())
                || Map.class.isAssignableFrom(field.getType())
                || field.getType().isArray()
                || field.isAnnotationPresent(OneToMany.class)
                || field.isAnnotationPresent(ManyToMany.class)
                || field.isAnnotationPresent(ElementCollection.class);
    }

    private boolean isManyToOneOrOneToOne(Field field) {
        return field.isAnnotationPresent(ManyToOne.class)
                || field.isAnnotationPresent(OneToOne.class);
    }

    private boolean isBasicValue(Object obj) {
        Class<?> type = obj.getClass();
        return type.isPrimitive()
                || type == String.class
                || type == Boolean.class
                || type == Character.class
                || Number.class.isAssignableFrom(type)
                || type == BigDecimal.class
                || type == BigInteger.class
                || type == UUID.class
                || type == Date.class
                || Temporal.class.isAssignableFrom(type)
                || type.isEnum();
    }

    private Object unwrapProxy(Object obj) {
        if (obj instanceof HibernateProxy proxy) {
            if (proxy.getHibernateLazyInitializer().isUninitialized()) {
                return null;
            }
            return proxy.getHibernateLazyInitializer().getImplementation();
        }
        return obj;
    }

    private Object instantiate(Class<?> clazz) {
        try {
            Constructor<?> ctor = clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (Exception e) {
            return null;
        }
    }
}