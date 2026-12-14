package dev.illedrabomb.agrigenesis.createcompat;

/** Geometry for the small inner bearing gap; no world access or chunk loading. */
public final class InnerSweep {
    private static final double REACH_SQUARED = 0.72D * 0.72D;
    private InnerSweep() {}

    /** Test the actor's current tick segment against a crop block's center. */
    public static boolean touches(double fromX, double fromZ, double toX, double toZ,
                                  double cropX, double cropZ) {
        double dx = toX - fromX, dz = toZ - fromZ;
        double length = dx * dx + dz * dz;
        if (length < 1.0e-12D) return false;
        double t = Math.max(0.0D, Math.min(1.0D,
                ((cropX - fromX) * dx + (cropZ - fromZ) * dz) / length));
        double x = fromX + t * dx - cropX, z = fromZ + t * dz - cropZ;
        return x * x + z * z <= REACH_SQUARED;
    }
}
