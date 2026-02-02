package detection;

/**
 * 攻击检测系统的日志回调接口
 * 允许外部系统（如可视化 GUI）注册监听器获取检测输出
 */
public interface DetectionLogListener {
    void onLog(String message);       // 普通信息输出
    void onReport(String message);    // 攻击检测报告输出（高亮）
}
