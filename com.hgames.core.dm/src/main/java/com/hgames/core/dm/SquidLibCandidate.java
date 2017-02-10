package com.hgames.core.dm;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indicates that this type is considered for being moved in squidlib. Usually
 * preceded by {@link InNextCommitToSquidLib}.
 */
@Retention(RetentionPolicy.CLASS)
@Target({
// ElementType.ANNOTATION_TYPE,
// ElementType.CONSTRUCTOR,
// ElementType.FIELD,
// ElementType.METHOD,
ElementType.TYPE })
@Documented
public @interface SquidLibCandidate {
}
