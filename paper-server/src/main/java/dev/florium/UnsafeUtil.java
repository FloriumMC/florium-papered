package dev.florium;

import net.minecraft.server.packs.repository.Pack;
import sun.misc.Unsafe;

public class UnsafeUtil {
    static Unsafe unsafe;
    static {
        try {
            unsafe = (Unsafe) Unsafe.class.getField("theUnsafe").get(null);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }
    public static Unsafe getUnsafe() {
        return unsafe;
    }
}
