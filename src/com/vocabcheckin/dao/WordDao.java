package com.vocabcheckin.dao;

import com.vocabcheckin.db.DBUtil;
import com.vocabcheckin.entity.Word;
import com.vocabcheckin.service.StudyStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 单词数据访问层：所有 SQL 均使用 PreparedStatement 绑定参数，防止 SQL 注入。
 */
public class WordDao {

    /** 将当前结果集行映射为 Word 对象 */
    private Word mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Word(
                rs.getInt("id"),
                rs.getString("english"),
                rs.getString("chinese"),
                rs.getInt("mastered") == 1,
                ts == null ? null : ts.toLocalDateTime()
        );
    }

    /**
     * 判断英文单词是否已存在（忽略大小写）。
     *
     * @param english 英文单词
     * @return true 表示已存在
     */
    public boolean existsEnglish(String english) throws SQLException {
        String sql = "SELECT COUNT(*) FROM words WHERE LOWER(english) = LOWER(?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, english);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * 新增单词。
     *
     * @param word 含英文与中文释义的 Word 对象
     * @return 数据库生成的主键编号
     */
    public int insert(Word word) throws SQLException {
        String sql = "INSERT INTO words(english, chinese, mastered) VALUES(?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, word.getEnglish());
            ps.setString(2, word.getChinese());
            ps.setInt(3, word.isMastered() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return -1;
        }
    }

    /**
     * 按编号查询单个单词。
     *
     * @param id 单词编号
     * @return 找到返回 Word，否则返回 null
     */
    public Word findById(int id) throws SQLException {
        String sql = "SELECT id, english, chinese, mastered, created_at FROM words WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 查询全部单词，按编号升序。
     *
     * @return Word 列表（可能为空）
     */
    public List<Word> findAll() throws SQLException {
        String sql = "SELECT id, english, chinese, mastered, created_at FROM words ORDER BY id ASC";
        List<Word> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * 随机抽取若干单词（SQL 层 ORDER BY RAND() LIMIT ?）。
     *
     * @param count 抽取数量
     * @return 随机 Word 列表
     */
    public List<Word> randomWords(int count) throws SQLException {
        String sql = "SELECT id, english, chinese, mastered, created_at FROM words ORDER BY RAND() LIMIT ?";
        List<Word> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, count);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * 修改中文释义。
     *
     * @param id      单词编号
     * @param chinese 新中文释义
     * @return 受影响行数
     */
    public int updateChinese(int id, String chinese) throws SQLException {
        String sql = "UPDATE words SET chinese = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, chinese);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    /**
     * 修改掌握状态。
     *
     * @param id       单词编号
     * @param mastered true 已掌握 / false 未掌握
     * @return 受影响行数
     */
    public int updateMastered(int id, boolean mastered) throws SQLException {
        String sql = "UPDATE words SET mastered = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mastered ? 1 : 0);
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    /**
     * 按编号删除单词。
     *
     * @param id 单词编号
     * @return 受影响行数
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM words WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * 统计总数与已掌握数。
     *
     * @return 填充完成的 StudyStats 对象
     */
    public StudyStats stats() throws SQLException {
        String sql = "SELECT COUNT(*) AS total, COALESCE(SUM(mastered), 0) AS mastered FROM words";
        StudyStats stats = new StudyStats();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setValues(rs.getInt("total"), rs.getInt("mastered"));
            }
        }
        return stats;
    }
}
