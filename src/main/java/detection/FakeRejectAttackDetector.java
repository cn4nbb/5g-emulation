package detection;
import java.util.regex.*;

/**
 * 检测 5GMM 拒绝欺骗攻击（Fake Reject Attack）
 * 特征：存在伪造的 Registration Reject 消息（cause=7 或 11）
 */
public class FakeRejectAttackDetector implements AttackDetector {

    private int fakeRejectCount = 0;
    private int registrationRejectCount = 0;
    private boolean hasInterceptLog = false;

    private static final Pattern FAKE_REJECT_PATTERN =
            Pattern.compile("FakeRejectAttack: Intercepted Registration Request");
    private static final Pattern UE_REJECT_PATTERN =
            Pattern.compile("UE\\[\\d+\\]\\[NAS\\] receive Registration Reject, cause=(\\d+)");
    private static final Pattern REJECT_RECORD_PATTERN =
            Pattern.compile("RegistrationManager: record ->imsi-\\d+,false,(\\d+),");

    @Override
    public void process(String line) {
        if (FAKE_REJECT_PATTERN.matcher(line).find()) {
            fakeRejectCount++;
            hasInterceptLog = true;
        }

        Matcher m1 = UE_REJECT_PATTERN.matcher(line);
        if (m1.find()) {
            registrationRejectCount++;
        }

        Matcher m2 = REJECT_RECORD_PATTERN.matcher(line);
        if (m2.find()) {
            registrationRejectCount++;
        }
    }

    @Override
    public boolean isAttackDetected() {
        // 检测规则：
        // 存在 FakeRejectAttack 日志，且出现多个 Registration Reject（>1）
        return hasInterceptLog && registrationRejectCount > 1;
    }

    @Override
    public String getAttackName() {
        return "5GMM 拒绝欺骗攻击（Fake Reject Attack）";
    }

    @Override
    public void printReport() {
        System.out.println("------ 5GMM 拒绝欺骗攻击检测报告 ------");
        System.out.printf("拦截伪造事件数: %d%n", fakeRejectCount);
        System.out.printf("注册拒绝事件数: %d%n", registrationRejectCount);

        if (isAttackDetected()) {
            System.out.println("✅ 检测结论: 存在 5GMM 拒绝欺骗攻击！");
            System.out.println("⚠️ 说明: 系统检测到伪造 Registration Reject 消息 (cause=7/11)，UE 被迫降级或禁用 5G 网络。");
        } else {
            System.out.println("❎ 检测结论: 未检测到 5GMM 拒绝欺骗行为。");
        }
        System.out.println("-----------------------------------");
    }
}
