package com.hgames.core.dm;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indicates that this type should be the next one to be moved in squidlib.
 */
@Retention(RetentionPolicy.CLASS)
@Target({
// ElementType.ANNOTATION_TYPE,
// ElementType.CONSTRUCTOR,
// ElementType.FIELD,
// ElementType.METHOD,
ElementType.TYPE })
@Documented
public @interface InNextCommitToSquidLib {
}
