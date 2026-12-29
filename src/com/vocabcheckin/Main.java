package com.vocabcheckin;

import com.vocabcheckin.db.DBUtil;
import com.vocabcheckin.db.DbInitializer;
import com.vocabcheckin.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

/**
 * 系统启动类：配置数据库连接 → 加载 JDBC 驱动并初始化表 → 启动 Swing 主窗口。
 * 可选参数 --preview 启用内嵌 H2 的 MySQL 兼容模式用于无 MySQL 密码时的界面预览。
 */
public class Main {
    public static void main(String[] args) {
        DBUtil.configure(args);
        try {
            DbInitializer.initialize();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "数据库连接失败：" + e.getMessage()
                            + "\n\n请确认 MySQL 服务已启动，并在 db.properties 中填写正确的用户名与密码。",
                    "系统启动失败", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
