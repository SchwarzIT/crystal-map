package com.schwarz.crystalprocessor.util

import java.util.ArrayList
import java.util.Arrays
import javax.lang.model.element.TypeElement
import javax.lang.model.type.DeclaredType
import javax.lang.model.type.TypeKind
import javax.lang.model.type.TypeMirror
import javax.lang.model.type.TypeVariable

object ElementUtil {
    /**
     * Source representation of [typeMirror] without type annotations. Since JDK 19 javac includes them in
     * `toString()` (e.g. `@org.jetbrains.annotations.Nullable T`), which breaks the name based lookups below.
     */
    fun typeString(typeMirror: TypeMirror): String =
        when (typeMirror.kind) {
            TypeKind.TYPEVAR -> (typeMirror as TypeVariable).asElement().simpleName.toString()
            TypeKind.DECLARED -> {
                val declared = typeMirror as DeclaredType
                val name = (declared.asElement() as TypeElement).qualifiedName.toString()
                if (declared.typeArguments.isEmpty()) {
                    name
                } else {
                    declared.typeArguments.joinToString(",", "$name<", ">") { typeString(it) }
                }
            }
            else -> typeMirror.toString()
        }

    fun splitGenericIfNeeded(name: String): List<String> {
        val result = ArrayList<String>()
        if (name.contains("<")) {
            result.add(name.substring(0, name.indexOf("<")).trim { it <= ' ' })

            for (item in Arrays.asList(
                *name
                    .substring(
                        name.indexOf("<") + 1,
                        name.indexOf(">"),
                    ).split(",".toRegex())
                    .dropLastWhile {
                        it.isEmpty()
                    }.toTypedArray(),
            )) {
                result.add(item.trim { it <= ' ' })
            }
        } else {
            result.add(name)
        }

        return result
    }
}
