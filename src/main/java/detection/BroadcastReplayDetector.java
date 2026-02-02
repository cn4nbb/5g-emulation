package detection;
import java.util.regex.*;

/**
 * 广播重放攻击检测器
 */
public class BroadcastReplayDetector implements AttackDetector {

    private int replayCount = 0;
    private int syncFailureCount = 0;

    private static final Pattern REPLAY_PATTERN =
            Pattern.compile("Attack: towards UEChannel .* replay Authentication Request");
    private static final Pattern SYNCFAIL_PATTERN =
            Pattern.compile("SEC: SQN Verification failed");

    @Override
    public void process(String line) {
        if (REPLAY_PATTERN.matcher(line).find()) {
            replayCount++;
        }
        if (SYNCFAIL_PATTERN.matcher(line).find()) {
            syncFailureCount++;
        }
    }

    @Override
    public boolean isAttackDetected() {
        // 检测规则：短时间内存在大量重放 + SQN不同步（同步失败）
        return replayCount > 3 && syncFailureCount > 3;
    }

    @Override
    public String getAttackName() {
        return "广播重放攻击（Broadcast Replay Attack）";
    }

    @Override
    public void printReport() {
        System.out.printf("重放请求次数: %d，SQN同步失败次数: %d%n",
                replayCount, syncFailureCount);
        if (isAttackDetected()) {
            System.out.println("✅ 判断结果: 广播重放攻击成立");
        } else {
            System.out.println("❎ 未发现广播重放行为");
        }
    }
}
