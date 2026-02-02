package detection;
import java.util.regex.*;

/**
 * 中间人+AKA攻击检测器
 * 实现AttackDetector接口
 */
public class MitmAkaDetector implements AttackDetector {

    private int mitmInterceptCount = 0;
    private int randCount = 0;
    private int autnCount = 0;
    private int xresCount = 0;
    private boolean attackDetected = false;

    @Override
    public void process(String line) {
        // 检查关键字
        if (line.contains("MITM: Intercepted NGAP message")) {
            mitmInterceptCount++;
        }
        if (line.contains("RAND=")) {
            randCount++;
        }
        if (line.contains("AUTN=")) {
            autnCount++;
        }
        if (line.contains("XRES=") || line.contains("calculated XRES")) {
            xresCount++;
        }
//         if (line.contains("MITM + AKA 攻击结束")) {
//            attackDetected = true;
//        }

        // 综合判定条件
        if (mitmInterceptCount >= 2 && randCount >= 1 && autnCount >= 1 && xresCount >= 1) {
            attackDetected = true;
        }
    }

    @Override
    public boolean isAttackDetected() {
        return attackDetected;
    }

    @Override
    public String getAttackName() {
        return "MITM + AKA 拦截攻击";
    }

    @Override
    public void printReport() {
        System.out.println("===== MITM + AKA 攻击检测报告 =====");
        System.out.println("NGAP 拦截次数: " + mitmInterceptCount);
        System.out.println("RAND 参数出现次数: " + randCount);
        System.out.println("AUTN 参数出现次数: " + autnCount);
        System.out.println("XRES 计算出现次数: " + xresCount);
        System.out.println("检测结果: " + (attackDetected ? "⚠️ 检测到 MITM + AKA 攻击" : "✅ 未检测到异常"));
        System.out.println("===================================");
    }
}
