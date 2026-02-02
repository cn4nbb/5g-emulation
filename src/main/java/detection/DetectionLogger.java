package detection;

/**
 * 日志输出到 GUI + 控制台
 */
public class DetectionLogger {

    public static void log(String msg) {
        System.out.println(msg);
        DetectionMonitorUI.append(msg, "info");
    }

    public static void system(String msg) {
        System.out.println(msg);
        DetectionMonitorUI.append(msg, "system");
    }

    public static void report(String msg) {
        System.out.println(msg);
        DetectionMonitorUI.append(msg, "attack");
    }
}
