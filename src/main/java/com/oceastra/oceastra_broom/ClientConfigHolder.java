package com.oceastra.oceastra_broom;

/**
 * 扫帚飞行配置缓存。
 * <ul>
 *   <li>单人内置服务器和独立服务器在 ServerAboutToStartEvent 时调用
 *       {@link #initFromConfig()}，从 {@link Config} 读取已加载的服务端配置。</li>
 *   <li>远程客户端收到 {@link com.oceastra.oceastra_broom.network.packet.S2CConfigSyncPacket} 时，
 *       通过 {@link #syncFromServer(int, double, double, double)} 更新缓存。</li>
 * </ul>
 * 所有飞行物理代码和客户端渲染代码统一通过此类的 getter 读取配置，不再直接访问 {@link Config}。
 */
public class ClientConfigHolder {

    // 默认值（与 Config.SPEC 的 defineInRange 默认值一致）
    private static int checkInterval = 5;
    private static double maxHorizontalSpeed = 1.5D;
    private static double accLinearFactor = 1.0D;
    private static double accAngularFactor = 1.0D;

    /** 服务端配置加载完成后调用。 */
    public static void initFromConfig() {
        checkInterval = Config.CHECK_INTERVAL.getAsInt();
        maxHorizontalSpeed = Config.MAX_HORIZONTAL_SPEED.get();
        accLinearFactor = Config.ACC_LINEAR_FACTOR.get();
        accAngularFactor = Config.ACC_ANGULAR_FACTOR.get();
    }

    /** 收到服务端同步包时调用，覆盖缓存值。 */
    public static void syncFromServer(int checkInterval, double maxHorizontalSpeed,
                                      double accLinearFactor, double accAngularFactor) {
        ClientConfigHolder.checkInterval = checkInterval;
        ClientConfigHolder.maxHorizontalSpeed = maxHorizontalSpeed;
        ClientConfigHolder.accLinearFactor = accLinearFactor;
        ClientConfigHolder.accAngularFactor = accAngularFactor;
    }

    public static int getCheckInterval() {
        return checkInterval;
    }

    public static double getMaxHorizontalSpeed() {
        return maxHorizontalSpeed;
    }

    public static double getAccLinearFactor() {
        return accLinearFactor;
    }

    public static double getAccAngularFactor() {
        return accAngularFactor;
    }
}
