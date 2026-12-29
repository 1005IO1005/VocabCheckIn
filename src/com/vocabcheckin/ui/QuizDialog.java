package com.vocabcheckin.ui;

import com.vocabcheckin.entity.Word;
import com.vocabcheckin.service.ServiceException;
import com.vocabcheckin.service.WordService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.List;

/**
 * 随机抽词自测独立弹窗：显示英文、输入中文释义自动判分，
 * 可顺手将未掌握单词标记为已掌握，结束后输出本轮正确率。
 */
@SuppressWarnings("this-escape")
public class QuizDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final transient WordService service;
    private final transient Runnable onDataChanged;
    private final transient List<Word> questions;

    private int index = 0;
    private int correct = 0;

    private final JLabel progressLabel = new JLabel();
    private final JLabel wordLabel = new JLabel("", javax.swing.SwingConstants.CENTER);
    private final JLabel resultLabel = new JLabel("", javax.swing.SwingConstants.CENTER);
    private final JTextField answerField = new JTextField(20);
    private final JButton submitBtn = Theme.primaryButton("提交答案");
    private final JButton nextBtn = Theme.primaryButton("下一题");
    private final JButton masterBtn = Theme.plainButton("标记为已掌握");
    private final JButton finishBtn = Theme.primaryButton("完成");

    /**
     * @param owner         主窗口引用
     * @param service       业务服务对象
     * @param onDataChanged 数据变更后的刷新回调
     */
    public QuizDialog(JFrame owner, WordService service, Runnable onDataChanged) {
        super(owner, "随机抽取单词自测", true);
        this.service = service;
        this.onDataChanged = onDataChanged;
        this.questions = service.sampleWords(5); // 最多抽 5 题，构造时即完成抽题
        initUI();
        showQuestion();
    }

    private void initUI() {
        setSize(520, 380);
        setMinimumSize(new Dimension(440, 340));
        setLocationRelativeTo(getOwner());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.PANEL);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.PANEL);
        top.setBorder(BorderFactory.createEmptyBorder(14, 18, 4, 18));
        progressLabel.setFont(Theme.BOLD);
        progressLabel.setForeground(Theme.PRIMARY);
        top.add(progressLabel, BorderLayout.WEST);
        JLabel hint = new JLabel("输入中文释义后提交判分");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        top.add(hint, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 12));
        center.setBackground(Theme.PANEL);
        center.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));

        wordLabel.setFont(Theme.WORD);
        wordLabel.setForeground(Theme.TEXT);
        center.add(wordLabel, BorderLayout.CENTER);

        JPanel answerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        answerRow.setBackground(Theme.PANEL);
        answerField.setFont(Theme.MAIN);
        answerField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        answerRow.add(new JLabel("中文释义："));
        answerRow.add(answerField);
        center.add(answerRow, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.BG);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));

        resultLabel.setFont(Theme.MAIN);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(8, 14, 4, 14));
        bottom.add(resultLabel, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setBackground(Theme.BG);
        actions.add(masterBtn);
        actions.add(finishBtn);
        actions.add(nextBtn);
        actions.add(submitBtn);
        bottom.add(actions, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        submitBtn.addActionListener(e -> handleSubmit());
        answerField.addActionListener(e -> handleSubmit());
        nextBtn.addActionListener(e -> handleNext());
        masterBtn.addActionListener(e -> handleMarkMastered());
        finishBtn.addActionListener(e -> dispose());
    }

    /** 显示当前题目并重置答题控件 */
    private void showQuestion() {
        Word word = questions.get(index);
        progressLabel.setText("第 " + (index + 1) + " / " + questions.size() + " 题");
        wordLabel.setText(word.getEnglish());
        answerField.setText("");
        resultLabel.setText("请输入中文释义后点击「提交答案」");
        resultLabel.setForeground(Theme.MUTED);
        submitBtn.setVisible(true);
        nextBtn.setVisible(false);
        masterBtn.setVisible(false);
        finishBtn.setVisible(false);
        answerField.requestFocusInWindow();
    }

    /** 判分：去除首尾空白后与数据库释义精确比对 */
    private void handleSubmit() {
        String answer = answerField.getText().trim();
        if (answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入中文释义再提交！",
                    "输入校验", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Word word = questions.get(index);
        boolean ok = answer.equals(word.getChinese().trim());
        if (ok) {
            correct++;
            resultLabel.setText("回答正确！");
            resultLabel.setForeground(Theme.SUCCESS);
        } else {
            resultLabel.setText("回答错误，正确答案：" + word.getChinese());
            resultLabel.setForeground(Theme.DANGER);
        }
        submitBtn.setVisible(false);
        nextBtn.setText(index == questions.size() - 1 ? "查看结果" : "下一题");
        nextBtn.setVisible(true);
        masterBtn.setVisible(!word.isMastered());
        masterBtn.setEnabled(true);
        masterBtn.setText("标记为已掌握");
    }

    /** 在自测中直接把当前未掌握词标记为已掌握 */
    private void handleMarkMastered() {
        Word word = questions.get(index);
        try {
            service.setMastered(word.getId(), true);
            word.setMastered(true);
            masterBtn.setEnabled(false);
            masterBtn.setText("已标记为已掌握");
            onDataChanged.run();
        } catch (ServiceException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** 进入下一题或展示本轮统计 */
    private void handleNext() {
        if (index < questions.size() - 1) {
            index++;
            showQuestion();
        } else {
            showSummary();
        }
    }

    private void showSummary() {
        progressLabel.setText("自测完成");
        answerField.setText("");
        answerField.setEnabled(false);
        wordLabel.setText("本轮结束");
        wordLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        resultLabel.setText(String.format("共 %d 题，答对 %d 题，正确率 %.1f%%",
                questions.size(), correct, correct * 100.0 / questions.size()));
        resultLabel.setForeground(Theme.PRIMARY);
        submitBtn.setVisible(false);
        nextBtn.setVisible(false);
        masterBtn.setVisible(false);
        finishBtn.setVisible(true);
        onDataChanged.run();
    }
}
