package com.vocabcheckin.service;

/**
 * 学习统计值对象，承载单词总数、已掌握数、未掌握数与掌握率。
 */
public class StudyStats {
    private int total;
    private int mastered;
    private int unmastered;
    private double rate;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
        this.unmastered = Math.max(0, total - this.mastered);
        this.rate = total == 0 ? 0.0 : this.mastered * 100.0 / total;
    }

    public int getMastered() {
        return mastered;
    }

    public void setMastered(int mastered) {
        this.mastered = mastered;
        this.unmastered = Math.max(0, this.total - mastered);
        this.rate = this.total == 0 ? 0.0 : mastered * 100.0 / this.total;
    }

    /** 同时设置总数与已掌握数，避免调用顺序影响派生字段 */
    public void setValues(int total, int mastered) {
        this.total = total;
        this.mastered = mastered;
        this.unmastered = Math.max(0, total - mastered);
        this.rate = total == 0 ? 0.0 : mastered * 100.0 / total;
    }

    public int getUnmastered() {
        return unmastered;
    }

    public double getRate() {
        return rate;
    }

    @Override
    public String toString() {
        return String.format("单词总数 %d，已掌握 %d，未掌握 %d，掌握率 %.1f%%",
                total, mastered, unmastered, rate);
    }
}
