package com.vocabcheckin.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 单词实体类，封装 words 表中的一条记录，作为各层之间传递的数据载体。
 */
public class Word implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;                 // 单词编号（主键）
    private String english;         // 英文单词
    private String chinese;         // 中文释义
    private boolean mastered;       // 掌握状态：true 已掌握，false 未掌握
    private LocalDateTime createdAt;// 录入时间

    public Word() {
    }

    public Word(String english, String chinese) {
        this.english = english;
        this.chinese = chinese;
        this.mastered = false;
    }

    public Word(int id, String english, String chinese, boolean mastered, LocalDateTime createdAt) {
        this.id = id;
        this.english = english;
        this.chinese = chinese;
        this.mastered = mastered;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEnglish() {
        return english;
    }

    public void setEnglish(String english) {
        this.english = english;
    }

    public String getChinese() {
        return chinese;
    }

    public void setChinese(String chinese) {
        this.chinese = chinese;
    }

    public boolean isMastered() {
        return mastered;
    }

    public void setMastered(boolean mastered) {
        this.mastered = mastered;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** @return 用于列表展示的掌握状态文字 */
    public String getStatusText() {
        return mastered ? "已掌握" : "未掌握";
    }
}
