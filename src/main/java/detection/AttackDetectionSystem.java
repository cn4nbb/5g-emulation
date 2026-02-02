package detection;
import java.io.*;
import java.util.*;

/**
 * 攻击检测系统
 */
public class AttackDetectionSystem {

    private static final List<AttackDetector> detectors = List.of(
            new BroadcastReplayDetector(),
            new FakeRejectAttackDetector(),
            new SliceDosDetector(),
            new IoTResourceAbuseDetector(),
            new MitmAkaDetector()
    );

    public static void main(String[] args) throws Exception {
        // === 启动检测可视化界面 ===
        DetectionMonitorUI.launch();
        DetectionLogger.system("攻击检测系统启动中...");

        File logFile = new File("log/simulation.log");
        if (!logFile.exists()) {
            DetectionLogger.report("❌ 未找到日志文件 simulation.log，请先运行攻击仿真系统。");
            return;
        }

        DetectionLogger.system("=== 正在分析 simulation.log ===");

        try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                for (AttackDetector detector : detectors) {
                    detector.process(line);
                }
            }
        }

        DetectionLogger.system("=== 分析报告 ===");
        boolean found = false;

        for (AttackDetector detector : detectors) {
            if (detector.isAttackDetected()) {
                found = true;
                DetectionLogger.report("⚠️ 检测到攻击类型: " + detector.getAttackName());
                captureDetectorReport(detector);
            }
        }
    }

    /** 捕获 printReport 输出内容 */
    private static void captureDetectorReport(AttackDetector detector) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream ps = new PrintStream(baos, true, "UTF-8");

            PrintStream oldOut = System.out;
            System.setOut(ps);
            detector.printReport();
            System.out.flush();
            System.setOut(oldOut);

            String reportText = baos.toString("UTF-8").trim();
            if (!reportText.isEmpty()) {
                DetectionLogger.report(reportText);
            }
        } catch (Exception e) {
            DetectionLogger.report("⚠️ 报告捕获失败: " + e.getMessage());
        }
    }
}
