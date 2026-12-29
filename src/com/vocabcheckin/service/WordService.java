package com.vocabcheckin.service;

import com.vocabcheckin.dao.WordDao;
import com.vocabcheckin.entity.Word;

import java.sql.SQLException;
import java.util.List;

/**
 * 业务逻辑层：负责输入校验、调用 DAO 完成持久化，并把 SQL 异常转为友好提示。
 */
public class WordService {
    private final WordDao dao;

    public WordService() {
        this.dao = new WordDao();
    }

    /** 校验英文单词：非空、长度不超过 100 */
    private String checkEnglish(String english) {
        if (english == null || english.trim().isEmpty()) {
            throw new ServiceException("英文单词不能为空，请重新输入！");
        }
        String value = english.trim();
        if (value.length() > 100) {
            throw new ServiceException("英文单词长度不能超过 100 个字符！");
        }
        return value;
    }

    /** 校验中文释义：非空、长度不超过 255 */
    private String checkChinese(String chinese) {
        if (chinese == null || chinese.trim().isEmpty()) {
            throw new ServiceException("中文释义不能为空，请重新输入！");
        }
        String value = chinese.trim();
        if (value.length() > 255) {
            throw new ServiceException("中文释义长度不能超过 255 个字符！");
        }
        return value;
    }

    /** 校验编号：必须为正整数 */
    private void checkId(int id) {
        if (id <= 0) {
            throw new ServiceException("编号无效，请先选中一个单词！");
        }
    }

    /**
     * 添加英语单词。
     *
     * @param english 英文单词
     * @param chinese 中文释义
     * @return 新单词的编号
     */
    public int addWord(String english, String chinese) {
        String en = checkEnglish(english);
        String cn = checkChinese(chinese);
        try {
            if (dao.existsEnglish(en)) {
                throw new ServiceException("单词 \"" + en + "\" 已存在，请勿重复添加！");
            }
            return dao.insert(new Word(en, cn));
        } catch (SQLException e) {
            throw new ServiceException("添加失败：数据库操作异常（" + e.getMessage() + "）", e);
        }
    }

    /**
     * 修改单词中文释义。
     *
     * @param id      单词编号
     * @param chinese 新中文释义
     */
    public void updateChinese(int id, String chinese) {
        checkId(id);
        String cn = checkChinese(chinese);
        try {
            if (dao.findById(id) == null) {
                throw new ServiceException("编号 " + id + " 对应的单词不存在！");
            }
            dao.updateChinese(id, cn);
        } catch (SQLException e) {
            throw new ServiceException("修改失败：数据库操作异常（" + e.getMessage() + "）", e);
        }
    }

    /**
     * 删除单词。
     *
     * @param id 单词编号
     */
    public void deleteWord(int id) {
        checkId(id);
        try {
            if (dao.findById(id) == null) {
                throw new ServiceException("编号 " + id + " 对应的单词不存在！");
            }
            dao.delete(id);
        } catch (SQLException e) {
            throw new ServiceException("删除失败：数据库操作异常（" + e.getMessage() + "）", e);
        }
    }

    /**
     * 标记掌握状态。
     *
     * @param id       单词编号
     * @param mastered true 已掌握 / false 未掌握
     */
    public void setMastered(int id, boolean mastered) {
        checkId(id);
        try {
            if (dao.findById(id) == null) {
                throw new ServiceException("编号 " + id + " 对应的单词不存在！");
            }
            dao.updateMastered(id, mastered);
        } catch (SQLException e) {
            throw new ServiceException("标记失败：数据库操作异常（" + e.getMessage() + "）", e);
        }
    }

    /**
     * 查询全部单词列表。
     *
     * @return 按编号升序排列的 Word 列表
     */
    public List<Word> listAll() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw new ServiceException("读取单词列表失败：" + e.getMessage(), e);
        }
    }

    /**
     * 随机抽取单词用于自测。
     *
     * @param count 抽取数量，自动限制在 1~min(5, 词库总数)
     * @return 随机 Word 列表
     */
    public List<Word> sampleWords(int count) {
        try {
            int total = dao.stats().getTotal();
            if (total == 0) {
                throw new ServiceException("词库为空，请先添加单词再开始自测！");
            }
            int size = Math.max(1, Math.min(count, Math.min(5, total)));
            return dao.randomWords(size);
        } catch (SQLException e) {
            throw new ServiceException("抽题失败：" + e.getMessage(), e);
        }
    }

    /**
     * 统计已掌握单词数量与掌握率。
     *
     * @return StudyStats 统计对象
     */
    public StudyStats getStats() {
        try {
            return dao.stats();
        } catch (SQLException e) {
            throw new ServiceException("统计失败：" + e.getMessage(), e);
        }
    }
}
