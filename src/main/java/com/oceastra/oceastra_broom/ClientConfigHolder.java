package com.oceastra.oceastra_broom;

/**
 * 客户端配置缓存 — 存储服务端同步过来的配置值。
 * <p>
 * 初始化顺序：
 * <ol>
 *   <li>{@link #initFromConfig()} 在 {@link ModMain#commonSetup} 中调用，
 *       从 {@link Config} 读取当前值（单人或服务端直接生效，远程客户端读取的是 Spec 默认值）</li>
 *   <li>{@link #syncFromServer(int, double, double, double)} 在
 *       {@link network.packet.S2CConfigSyncPacket} 到达时调用，
 *       远程客户端通过此方法获得服务端的真实配置值</li>
 * </ol>
 * 所有飞行物理代码和客户端渲染代码统一通过此类的 getter 读取配置，不再直接访问 {@link Config}。
 */
public class ClientConfigHolder {

    // ========================================
    // 默认值（与 Config.SPEC 的 defineInRange 默认值一致）
    // ========================================
    private static int checkInterval = 5;
    private static double maxHorizontalSpeed = 1.5D;
    private static double accLinearFactor = 1.0D;
    private static double accAngularFactor = 1.0D;

    // ========================================
    // 初始化
    // ========================================

    /** 在 commonSetup 中调用，从 Config 加载当前值。 */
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

    // ========================================
    // Getters — 所有代码统一通过此处读取
    // ========================================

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
