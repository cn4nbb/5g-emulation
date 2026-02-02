package detection;

/**
 * 攻击检测器接口
 */
public interface AttackDetector {
    void process(String line);
    boolean isAttackDetected();
    String getAttackName();
    void printReport();
}
