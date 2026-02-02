package detection;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

/**
 * 攻击检测系统内置可视化界面
 * 实时显示日志输出与检测报告
 */
public class DetectionMonitorUI extends JFrame {

    private static DetectionMonitorUI instance;
    private static JTextPane logPane;
    private static StyledDocument doc;

    private DetectionMonitorUI() {
        super("5G 攻击检测系统 - 实时监控");

        // === 字体防乱码 ===
        UIManager.put("Label.font", new Font("Microsoft YaHei UI", Font.PLAIN, 13));
        UIManager.put("TextPane.font", new Font("Microsoft YaHei UI", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Microsoft YaHei UI", Font.PLAIN, 13));

        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null);

        // === 标题区 ===
        JLabel title = new JLabel("📡 攻击检测系统日志输出", JLabel.CENTER);
        title.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        // === 中部日志输出区域 ===
        logPane = new JTextPane();
        logPane.setEditable(false);
        doc = logPane.getStyledDocument();

        addStyle("info", Color.BLACK);
        addStyle("attack", new Color(200, 0, 0));
        addStyle("system", new Color(0, 70, 200));

        JScrollPane scrollPane = new JScrollPane(logPane);
        scrollPane.setBorder(BorderFactory.createTitledBorder("检测日志"));
        add(scrollPane, BorderLayout.CENTER);

        // === 底部说明 ===
        JTextArea tips = new JTextArea(
                "说明：\n" +
                        " - 本界面显示来自 AttackDetectionSystem 的实时检测输出。\n" +
                        " - 普通日志为黑色，系统信息为蓝色，检测报告为红色。\n" +
                        " - 窗口关闭不会中断检测进程。"
        );
        tips.setEditable(false);
        tips.setBackground(new Color(248, 248, 248));
        tips.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 13));
        tips.setBorder(BorderFactory.createTitledBorder("系统说明"));
        add(tips, BorderLayout.SOUTH);
    }

    /** 初始化并显示界面 */
    public static void launch() {
        if (instance == null) {
            instance = new DetectionMonitorUI();
            instance.setVisible(true);
        }
    }

    /** 向界面追加日志 */
    public static void append(String msg, String style) {
        if (instance == null) return;
        SwingUtilities.invokeLater(() -> {
            try {
                doc.insertString(doc.getLength(), msg + "\n", logPane.getStyle(style));
                logPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    /** 添加样式 */
    private void addStyle(String name, Color color) {
        Style style = logPane.addStyle(name, null);
        StyleConstants.setForeground(style, color);
        StyleConstants.setFontSize(style, 14);
    }
}
