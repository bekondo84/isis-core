package com.teratech.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MetaDataConf {
    Action action() default @Action("defaultAction");
    boolean canCreate() default true;
    boolean canDelete() default true;
    boolean canUpdate() default true;
    int columns() default 2;
}
