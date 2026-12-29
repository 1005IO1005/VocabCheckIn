package com.vocabcheckin.ui;

import com.vocabcheckin.db.DBUtil;
import com.vocabcheckin.entity.Word;
import com.vocabcheckin.service.ServiceException;
import com.vocabcheckin.service.StudyStats;
import com.vocabcheckin.service.WordService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.List;

/**
 * 系统主窗口：BorderLayout 分区——北部录入、中部 JTable 列表、南部操作栏与状态栏。
 * 通过按钮事件监听调用 WordService，所有操作均有弹窗反馈并刷新列表。
 */
@SuppressWarnings("this-escape")
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final transient WordService service = new WordService();

    private final JTextField englishField = new JTextField(14);
    private final JTextField chineseField = new JTextField(18);
    private final DefaultTableModel tableModel;
    private final JTable wordTable;
    private final JLabel statsLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();

    private static final String[] COLUMNS = {"编号", "英文", "中文释义", "掌握状态"};

    public MainFrame() {
        super("单词背诵打卡管理系统");
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 列表只读，修改统一走按钮与弹窗
            }
        };
        wordTable = new JTable(tableModel);

        initUI();
        refreshTable();
    }

    /** 构建可视化窗口与界面交互事件 */
    private void initUI() {
        setSize(780, 560);
        setMinimumSize(new Dimension(680, 460));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);

        // NORTH：录入面板（英文 + 中文释义 + 添加按钮）
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        inputPanel.setBackground(Theme.PANEL);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        JLabel title = new JLabel("单词录入");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.TEXT);
        inputPanel.add(title);

        inputPanel.add(new JLabel("英文："));
        styleField(englishField);
        inputPanel.add(englishField);

        inputPanel.add(new JLabel("中文释义："));
        styleField(chineseField);
        inputPanel.add(chineseField);

        JButton addBtn = Theme.primaryButton("添加单词");
        addBtn.addActionListener(this::handleAdd);
        inputPanel.add(addBtn);
        chineseField.addActionListener(this::handleAdd); // 回车快捷添加
        add(inputPanel, BorderLayout.NORTH);

        // CENTER：JTable 四列词表
        styleTable();
        JScrollPane scrollPane = new JScrollPane(wordTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        scrollPane.getViewport().setBackground(Theme.PANEL);
        add(scrollPane, BorderLayout.CENTER);

        // SOUTH：统计条 + 功能按钮栏 + 状态栏
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Theme.PANEL);
        southPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        statsLabel.setFont(Theme.BOLD);
        statsLabel.setForeground(Theme.PRIMARY);
        statsLabel.setBorder(BorderFactory.createEmptyBorder(8, 14, 2, 14));
        southPanel.add(statsLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        buttonPanel.setBackground(Theme.PANEL);
        buttonPanel.add(makeButton("修改释义", this::handleUpdate));
        buttonPanel.add(makeButton("删除单词", this::handleDelete));
        JButton quizBtn = Theme.primaryButton("随机自测");
        quizBtn.addActionListener(e -> handleQuiz());
        buttonPanel.add(quizBtn);
        buttonPanel.add(makeButton("标记已掌握", e -> handleMark(true)));
        buttonPanel.add(makeButton("标记未掌握", e -> handleMark(false)));
        buttonPanel.add(makeButton("查看全部", this::handleListAll));
        buttonPanel.add(makeButton("统计详情", this::handleStats));
        southPanel.add(buttonPanel, BorderLayout.CENTER);

        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.MUTED);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 14, 8, 14));
        southPanel.add(statusLabel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);
    }

    private void styleField(JTextField field) {
        field.setFont(Theme.MAIN);
        field.setBackground(Theme.PANEL);
        field.setForeground(Theme.TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private JButton makeButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = Theme.plainButton(text);
        btn.addActionListener(listener);
        return btn;
    }

    /** 设置 JTable 表头、列宽、行高与掌握状态渲染 */
    private void styleTable() {
        wordTable.setFont(Theme.MAIN);
        wordTable.setRowHeight(30);
        wordTable.setSelectionBackground(Theme.HEADER_BG);
        wordTable.setSelectionForeground(Theme.TEXT);
        wordTable.setGridColor(Theme.BORDER);
        wordTable.getTableHeader().setFont(Theme.BOLD);
        wordTable.getTableHeader().setBackground(Theme.HEADER_BG);
        wordTable.getTableHeader().setForeground(Theme.TEXT);
        wordTable.getTableHeader().setReorderingAllowed(false);

        wordTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        wordTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        wordTable.getColumnModel().getColumn(2).setPreferredWidth(270);
        wordTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        wordTable.getColumnModel().getColumn(0).setCellRenderer(center);

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                                                                    boolean selected, boolean focus,
                                                                    int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("已掌握".equals(value)) {
                    setForeground(Theme.SUCCESS);
                    setFont(Theme.BOLD);
                } else {
                    setForeground(selected ? Theme.TEXT : Theme.MUTED);
                    setFont(Theme.MAIN);
                }
                return this;
            }
        };
        wordTable.getColumnModel().getColumn(3).setCellRenderer(statusRenderer);
    }

    /** 从数据库重新加载词表并刷新统计条与状态栏 */
    private void refreshTable() {
        try {
            List<Word> words = service.listAll();
            tableModel.setRowCount(0);
            for (Word w : words) {
                tableModel.addRow(new Object[]{w.getId(), w.getEnglish(), w.getChinese(), w.getStatusText()});
            }
            StudyStats stats = service.getStats();
            statsLabel.setText(String.format("总词数 %d    |    已掌握 %d    |    未掌握 %d    |    掌握率 %.1f%%",
                    stats.getTotal(), stats.getMastered(), stats.getUnmastered(), stats.getRate()));
            statusLabel.setText("数据库：" + DBUtil.getDescription()
                    + "    |    当前显示 " + words.size() + " 条记录    |    选中行后可进行修改、删除与掌握标记");
        } catch (ServiceException e) {
            showError(e.getMessage());
        }
    }

    /** @return 当前选中行的编号，未选中返回 -1 */
    private int getSelectedId() {
        int row = wordTable.getSelectedRow();
        if (row < 0) {
            showError("请先在列表中选中一个单词！");
            return -1;
        }
        return (int) tableModel.getValueAt(row, 0);
    }

    /** 功能 1：添加英语单词 */
    private void handleAdd(ActionEvent e) {
        try {
            int id = service.addWord(englishField.getText(), chineseField.getText());
            englishField.setText("");
            chineseField.setText("");
            refreshTable();
            JOptionPane.showMessageDialog(this, "添加成功！编号：" + id,
                    "操作结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (ServiceException ex) {
            showError(ex.getMessage());
        }
    }

    /** 功能 2：修改单词释义 */
    private void handleUpdate(ActionEvent e) {
        int id = getSelectedId();
        if (id < 0) {
            return;
        }
        int row = wordTable.getSelectedRow();
        String english = String.valueOf(tableModel.getValueAt(row, 1));
        String oldChinese = String.valueOf(tableModel.getValueAt(row, 2));
        String input = (String) JOptionPane.showInputDialog(this,
                "请输入 \"" + english + "\" 的新中文释义：",
                "修改单词释义", JOptionPane.QUESTION_MESSAGE, null, null, oldChinese);
        if (input == null) {
            return; // 用户取消
        }
        try {
            service.updateChinese(id, input);
            refreshTable();
            JOptionPane.showMessageDialog(this, "修改成功！\"" + english + "\" 的释义已更新为：" + input.trim(),
                    "操作结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (ServiceException ex) {
            showError(ex.getMessage());
        }
    }

    /** 功能 3：删除单词（二次确认） */
    private void handleDelete(ActionEvent e) {
        int id = getSelectedId();
        if (id < 0) {
            return;
        }
        int row = wordTable.getSelectedRow();
        String english = String.valueOf(tableModel.getValueAt(row, 1));
        int choice = JOptionPane.showConfirmDialog(this,
                "确定要删除单词 \"" + english + "\"（编号 " + id + "）吗？此操作不可撤销。",
                "删除确认", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.deleteWord(id);
            refreshTable();
            JOptionPane.showMessageDialog(this, "删除成功！已移除 \"" + english + "\"。",
                    "操作结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (ServiceException ex) {
            showError(ex.getMessage());
        }
    }

    /** 功能 4：打开独立弹窗进行随机抽词自测 */
    private void handleQuiz() {
        try {
            new QuizDialog(this, service, this::refreshTable).setVisible(true);
            refreshTable();
        } catch (ServiceException ex) {
            showError(ex.getMessage());
        }
    }

    /** 功能 5：标记已掌握 / 未掌握 */
    private void handleMark(boolean mastered) {
        int id = getSelectedId();
        if (id < 0) {
            return;
        }
        try {
            service.setMastered(id, mastered);
            refreshTable();
            JOptionPane.showMessageDialog(this,
                    "标记成功！编号 " + id + " 已设为「" + (mastered ? "已掌握" : "未掌握") + "」。",
                    "操作结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (ServiceException ex) {
            showError(ex.getMessage());
        }
    }

    /** 功能 6：查看全部单词列表 */
    private void handleListAll(ActionEvent e) {
        refreshTable();
        int count = tableModel.getRowCount();
        JOptionPane.showMessageDialog(this,
                count == 0 ? "当前词库为空，请点击「添加单词」开始录入。"
                        : "已加载并显示全部 " + count + " 个单词（按编号升序）。",
                "全部单词列表", JOptionPane.INFORMATION_MESSAGE);
    }

    /** 功能 7：统计已掌握单词数量 */
    private void handleStats(ActionEvent e) {
        StudyStats s = service.getStats();
        JOptionPane.showMessageDialog(this,
                String.format("单词总数：%d\n已掌握：%d\n未掌握：%d\n掌握率：%.1f%%",
                        s.getTotal(), s.getMastered(), s.getUnmastered(), s.getRate()),
                "掌握情况统计", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "输入校验 / 错误提示", JOptionPane.ERROR_MESSAGE);
    }
}
