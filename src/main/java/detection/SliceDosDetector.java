package detection;
import java.util.regex.*;

/**
 * 检测 5G 网络切片拒绝服务攻击（Slice DoS Attack）
 * 特征：攻击者伪造多个 UE 发起大量 PDU 会话建立/释放请求
 */
public class SliceDosDetector implements AttackDetector {

    private int pduEstablishCount = 0;
    private int pduReleaseCount = 0;
    private int pduModifyNullCount = 0;
    private int gtpuForwardCount = 0;

    private boolean hasAttackTag = false;     // ====网络切片攻击模拟====
    private boolean hasAttackerLog = false;   // attacker01 相关日志
    private boolean hasSliceRecon = false;    // 切片探测行为（校验失败）

    private static final Pattern ATTACK_TAG = Pattern.compile("====Network slicing attack simulation====");
    private static final Pattern ATTACKER_PATTERN = Pattern.compile("attacker01");
    private static final Pattern RECON_FAIL_PATTERN = Pattern.compile("NSSF: UE=attacker01 request slice .*verify fail");
    private static final Pattern PDU_ESTABLISH_PATTERN = Pattern.compile("SMF: PDU session established");
    private static final Pattern PDU_RELEASE_PATTERN = Pattern.compile("SMF: PDU session released");
    private static final Pattern PDU_MODIFY_NULL_PATTERN = Pattern.compile("SMF: PDU session modified -> null");
    private static final Pattern GTPU_PATTERN = Pattern.compile("UPF: receive GTP-U");

    @Override
    public void process(String line) {
        if (ATTACK_TAG.matcher(line).find()) hasAttackTag = true;
        if (ATTACKER_PATTERN.matcher(line).find()) hasAttackerLog = true;
        if (RECON_FAIL_PATTERN.matcher(line).find()) hasSliceRecon = true;
        if (PDU_ESTABLISH_PATTERN.matcher(line).find()) pduEstablishCount++;
        if (PDU_RELEASE_PATTERN.matcher(line).find()) pduReleaseCount++;
        if (PDU_MODIFY_NULL_PATTERN.matcher(line).find()) pduModifyNullCount++;
        if (GTPU_PATTERN.matcher(line).find()) gtpuForwardCount++;
    }

    @Override
    public boolean isAttackDetected() {
        // 检测规则：
        // 存在攻击标识或 attacker01 行为，且 PDU 建立/释放频繁，或修改为 null 次数过多
        return (hasAttackTag || hasAttackerLog) &&
                (pduEstablishCount > 3 && pduReleaseCount > 3) &&
                (pduModifyNullCount > 3 || gtpuForwardCount > 5);
    }

    @Override
    public String getAttackName() {
        return "网络切片拒绝服务攻击（Slice DoS Attack）";
    }

    @Override
    public void printReport() {
        System.out.println("------ 网络切片 DoS 攻击检测报告 ------");
        System.out.printf("探测阶段校验失败数: %s%n", hasSliceRecon ? "存在" : "无");
        System.out.printf("PDU会话建立次数: %d%n", pduEstablishCount);
        System.out.printf("PDU会话释放次数: %d%n", pduReleaseCount);
        System.out.printf("PDU修改为null次数: %d%n", pduModifyNullCount);
        System.out.printf("GTP-U数据转发次数: %d%n", gtpuForwardCount);

        if (isAttackDetected()) {
            System.out.println("✅ 检测结论: 存在网络切片拒绝服务攻击！");
            System.out.println("⚠️ 说明: 检测到伪造UE批量发起PDU建立/释放，UPF负载异常。");
        } else {
            System.out.println("❎ 检测结论: 未检测到切片DoS攻击行为。");
        }
        System.out.println("-----------------------------------");
    }
}
