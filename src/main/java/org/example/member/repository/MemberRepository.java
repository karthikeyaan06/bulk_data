package org.example.member.repository;

import org.example.member.model.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MemberRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    // RowMapper to convert database rows to Member objects
    private final RowMapper<Member> memberRowMapper = new MemberRowMapper();

    public MemberRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // --- Inner Class for Mapping ---
    private static class MemberRowMapper implements RowMapper<Member> {
        @Override
        public Member mapRow(ResultSet rs, int rowNum) throws SQLException {
            Member m = new Member();
            m.setId(rs.getLong("id"));
            m.setName(rs.getString("name"));
            m.setEmail(rs.getString("email"));
            m.setPhone(rs.getString("phone"));
            // JDBC handles SQL TIMESTAMP to LocalDateTime conversion
            m.setJoinDate(rs.getObject("join_date", LocalDateTime.class));
            m.setStatus(rs.getString("status"));
            return m;
        }
    }

    // --- Standard CRUD Operations ---

    public List<Member> findAll() {
        String sql = "SELECT * FROM member";
        return jdbcTemplate.query(sql, memberRowMapper);
    }

    public Optional<Member> findById(Long id) {
        String sql = "SELECT * FROM member WHERE id = :id";
        Map<String, Object> params = Map.of("id", id);
        List<Member> results = jdbcTemplate.query(sql, params, memberRowMapper);
        return results.stream().findFirst();
    }

    public Member save(Member member) {
        if (member.getId() == null) {
            // INSERT (CREATE)
            String sql = "INSERT INTO member (name, email, phone, join_date, status) " +
                    "VALUES (:name, :email, :phone, :joinDate, :status)";

            KeyHolder keyHolder = new GeneratedKeyHolder();

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("name", member.getName())
                    .addValue("email", member.getEmail())
                    .addValue("phone", member.getPhone())
                    .addValue("joinDate", member.getJoinDate())
                    .addValue("status", member.getStatus());

            jdbcTemplate.update(sql, params, keyHolder, new String[]{"id"});
            member.setId(keyHolder.getKeyAs(Long.class));
            return member;
        } else {
            // UPDATE
            String sql = "UPDATE member SET name = :name, email = :email, phone = :phone, status = :status " +
                    "WHERE id = :id";
            Map<String, Object> params = new HashMap<>();
            params.put("id", member.getId());
            params.put("name", member.getName());
            params.put("email", member.getEmail());
            params.put("phone", member.getPhone());
            params.put("status", member.getStatus());

            jdbcTemplate.update(sql, params);
            return member;
        }
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM member WHERE id = :id";
        Map<String, Object> params = Map.of("id", id);
        jdbcTemplate.update(sql, params);
    }

    // --- Pagination (Manual Implementation simplified) ---

    public Page<Member> findAll(Pageable pageable) {
        String countSql = "SELECT COUNT(*) FROM member";
        Long total = jdbcTemplate.queryForObject(countSql, new HashMap<>(), Long.class);

        // Uses SQL LIMIT and OFFSET for pagination
        String contentSql = "SELECT * FROM member";

        // Add sorting (simple example)
        if (pageable.getSort().isSorted()) {
            // Note: This simple approach assumes safe sorting properties and uses standard SQL syntax
            String orderBy = pageable.getSort().toString().replace(":", "");
            contentSql += " ORDER BY " + orderBy;
        }

        contentSql += " LIMIT :size OFFSET :offset";

        Map<String, Object> params = new HashMap<>();
        params.put("size", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        List<Member> members = jdbcTemplate.query(contentSql, params, memberRowMapper);

        return new PageImpl<>(members, pageable, total);
    }

    // --- Custom Uniqueness Checks ---

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(id) FROM member WHERE email = :email";
        Long count = jdbcTemplate.queryForObject(sql, Map.of("email", email), Long.class);
        return count > 0;
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(id) FROM member WHERE phone = :phone";
        Long count = jdbcTemplate.queryForObject(sql, Map.of("phone", phone), Long.class);
        return count > 0;
    }
}