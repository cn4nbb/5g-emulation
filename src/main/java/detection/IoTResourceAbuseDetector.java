package detection;
import java.util.regex.*;

public class IoTResourceAbuseDetector implements AttackDetector {

    private int sessionCreateCount = 0;
    private int sessionReleaseCount = 0;
    private int attackCycleCount = 0;
    private boolean attackDetected = false;

    @Override
    public void process(String line) {
        // 统计SMF行为
        if (line.contains("SMF: PDU session established")) {
            sessionCreateCount++;
        }

        if (line.contains("SMF: PDU session released")) {
            sessionReleaseCount++;
        }

        if (line.contains("IoT attack UE") && line.contains("complete a resource abuse cycle")) {
            attackCycleCount++;
        }

        // 检测阈值
        if (sessionCreateCount > 10 && sessionReleaseCount > 10 && attackCycleCount >= 3) {
            attackDetected = true;
        }
    }

    @Override
    public boolean isAttackDetected() {
        return attackDetected;
    }

    @Override
    public String getAttackName() {
        return "IoT 资源滥用攻击";
    }

    @Override
    public void printReport() {
        System.out.println("===== IoT 资源滥用攻击检测报告 =====");
        System.out.println("PDU 会话建立次数: " + sessionCreateCount);
        System.out.println("PDU 会话释放次数: " + sessionReleaseCount);
        System.out.println("攻击循环检测次数: " + attackCycleCount);
        System.out.println("检测结果: " + (attackDetected ? "⚠️ 检测到 IoT 资源滥用攻击" : "✅ 未检测到异常"));
        System.out.println("=================================");
    }
}
