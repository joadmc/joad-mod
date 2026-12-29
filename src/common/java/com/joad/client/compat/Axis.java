//? <1.19.3
package com.joad.client.compat;

import com.mojang.math.Vector3f;

/** Antes de 1.19.3 los giros salían de com.mojang.math.Vector3f (XP, YP, ZP...); esta clase imita a com.mojang.math.Axis. */
public final class Axis {
    private Axis() {}
    public static final Vector3f XP = Vector3f.XP;
    public static final Vector3f XN = Vector3f.XN;
    public static final Vector3f YP = Vector3f.YP;
    public static final Vector3f YN = Vector3f.YN;
    public static final Vector3f ZP = Vector3f.ZP;
    public static final Vector3f ZN = Vector3f.ZN;
}
//? end
