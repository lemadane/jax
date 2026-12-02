package com.lemadane.jax.reflect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
* Metadata holding reflection details for a Java record class.
*/
public final class RecordMetadata {

  final Class<?> recordType;
  final String recordSimpleName;
  final String decodedRecordName;
  final Constructor<?> canonicalConstructor;
  final List<ComponentMetadata> components;

  /**
   * Creates metadata for a record and its ordered components.
   * @param recordType record class
   * @param recordSimpleName Java simple class name
   * @param decodedRecordName decoded data name
   * @param canonicalConstructor constructor accepting all components
   * @param components ordered component metadata
   */
  public RecordMetadata(
      Class<?> recordType,
      String recordSimpleName,
      String decodedRecordName,
      Constructor<?> canonicalConstructor,
      List<ComponentMetadata> components
  ) {
    this.recordType = recordType;
    this.recordSimpleName = recordSimpleName;
    this.decodedRecordName = decodedRecordName;
    this.canonicalConstructor = canonicalConstructor;
    this.components = Collections.unmodifiableList(components);
  }

  /**
   * Returns the record class.
   * @return the record class
   */
  public Class<?> recordType() {
    return recordType;
  }

  /**
   * Returns the Java simple class name.
   * @return the Java simple class name
   */
  public String recordSimpleName() {
    return recordSimpleName;
  }

  /**
   * Returns the decoded record data name.
   * @return the decoded record data name
   */
  public String decodedRecordName() {
    return decodedRecordName;
  }

  /**
   * Returns the constructor accepting all components in declaration order.
   * @return the constructor accepting all components in declaration order
   */
  public Constructor<?> canonicalConstructor() {
    return canonicalConstructor;
  }

  /**
   * Returns an unmodifiable list of components in declaration order.
   * @return an unmodifiable list of components in declaration order
   */
  public List<ComponentMetadata> components() {
    return components;
  }

  /**
  * Metadata holding details for a single record component.
  */
  public static final class ComponentMetadata {
    final String name;
    final String decodedName;
    final Class<?> type;
    final Type genericType;
    final Method accessor;
    final boolean isList;
    final Class<?> listElementType;
    final boolean isOptional;
    final Class<?> optionalValueType;

    /**
     * Creates metadata for one record component.
     * @param name Java component name
     * @param decodedName decoded data name
     * @param type raw component class
     * @param genericType declared generic component type
     * @param accessor record accessor method
     */
    public ComponentMetadata(
        String name,
        String decodedName,
        Class<?> type,
        Type genericType,
        Method accessor
    ) {
      this.name = name;
      this.decodedName = decodedName;
      this.type = type;
      this.genericType = genericType;
      this.accessor = accessor;
      this.isList = List.class.isAssignableFrom(type);
      this.listElementType = isList ? resolveGenericTypeArgument(genericType) : null;
      this.isOptional = Optional.class.isAssignableFrom(type);
      this.optionalValueType = isOptional ? resolveGenericTypeArgument(genericType) : null;
    }

    static Class<?> resolveGenericTypeArgument(Type type) {
      if (type instanceof ParameterizedType pt) {
        Type[] args = pt.getActualTypeArguments();
        if (args.length > 0) {
          if (args[0] instanceof Class<?> clazz) {
            return clazz;
          } else if (args[0] instanceof ParameterizedType nestedPt && nestedPt.getRawType() instanceof Class<?> rawClazz) {
            return rawClazz;
          }
        }
      }
      return Object.class;
    }

    /**
     * Returns the Java component name.
     * @return the Java component name
     */
    public String name() {
      return name;
    }

    /**
     * Returns the decoded component data name.
     * @return the decoded component data name
     */
    public String decodedName() {
      return decodedName;
    }

    /**
     * Returns the raw component class.
     * @return the raw component class
     */
    public Class<?> type() {
      return type;
    }

    /**
     * Returns the declared generic component type.
     * @return the declared generic component type
     */
    public Type genericType() {
      return genericType;
    }

    /**
     * Returns the record accessor method.
     * @return the record accessor method
     */
    public Method accessor() {
      return accessor;
    }

    /**
     * Returns whether the component is a list.
     * @return whether the component is a list
     */
    public boolean isList() {
      return isList;
    }

    /**
     * Returns the resolved list element class, or null for non-list components.
     * @return the resolved list element class, or null for non-list components
     */
    public Class<?> listElementType() {
      return listElementType;
    }

    /**
     * Returns the first generic argument, or Object when unavailable.
     * @return the first generic argument, or Object when unavailable
     */
    public Type listElementGenericType() {
      return genericTypeArgument(genericType);
    }

    /**
     * Returns the first generic argument, or Object when unavailable.
     * @return the first generic argument, or Object when unavailable
     */
    public Type optionalValueGenericType() {
      return genericTypeArgument(genericType);
    }

    static Type genericTypeArgument(Type type) {
      if (type instanceof ParameterizedType parameterizedType
          && parameterizedType.getActualTypeArguments().length > 0) {
        return parameterizedType.getActualTypeArguments()[0];
      }
      return Object.class;
    }

    /**
     * Returns whether the component is an Optional.
     * @return whether the component is an Optional
     */
    public boolean isOptional() {
      return isOptional;
    }

    /**
     * Returns the resolved optional value class, or null for non-optional components.
     * @return the resolved optional value class, or null for non-optional components
     */
    public Class<?> optionalValueType() {
      return optionalValueType;
    }

  }
}
