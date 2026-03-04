package controller;

import java.io.*;
import java.util.*;

public class AttackController {

    // 三个子项目 jar 的路径
    private static final String SLICE_JAR = "jars/5g-analog-communication-slice.jar";
    private static final String BROADCAST_JAR = "jars/5g-analog-communication-BroadcastAttack-1.0-SNAPSHOT.jar";
    private static final String FAKE5GMM_JAR = "jars/5g-analog-communication-5gMM.jar";

    private static final String DETECTION_JAR = "jars/AttackDetectionSystem.jar";

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printHelp();
            return;
        }

        boolean runDetection = Arrays.asList(args).contains("--detect");
        String cmd = args[0].toLowerCase(Locale.ROOT);
        switch (cmd) {
            case "dos":
                runJar(SLICE_JAR, "dos");
                break;
            case "iot":
                runJar(SLICE_JAR, "iot");
                break;
            case "mitm":
                runJar(SLICE_JAR, "mitm");
                break;
            case "broadcast":
                runJar(BROADCAST_JAR,"broadcast");
                break;
            case "suci":
                runJar(BROADCAST_JAR,"suci");
                break;
            case "fake5gmm":
                runJar(FAKE5GMM_JAR);
                break;
            default:
                printHelp();
                break;
        }

        if (runDetection) {
            runJar(DETECTION_JAR);
        }

        System.exit(0);
    }

    /** 启动指定 jar 并传入参数 */
    private static void runJar(String jarPath, String... params) throws Exception {
        List<String> command = new ArrayList<>();
        command.add("java");
        command.add("-jar");
        command.add(jarPath);
        command.addAll(Arrays.asList(params));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.inheritIO(); // 让子进程输出显示到当前控制台
        Process process = pb.start();
        // 等待攻击程序结束
        int exitCode = process.waitFor();
        System.out.println("攻击进程退出，返回码: " + exitCode);
    }

    private static void printHelp() {
        System.out.println(
                "用法: java -jar AttackController.jar <攻击类型>\n" +
                        "可选攻击类型:\n" +
                        "  dos         —— 启动切片DoS攻击仿真\n" +
                        "  iot         —— 启动IoT资源滥用攻击\n" +
                        "  mitm        —— 启动MITM+AKA攻击\n" +
                        "  broadcast   —— 启动广播重放攻击\n" +
                        "  fake5gmm    —— 启动5GMM拒绝欺骗攻击\n" +
                        "示例:\n" +
                        "  java -jar AttackController.jar dos\n"
        );
    }

}
