package com.asdouan.mysql;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Member> mapper = (rs, rowNum) -> {
        Member m = new Member();
        m.setId(rs.getLong("id"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));
        m.setAge(rs.getInt("age"));
        m.setVille(rs.getString("ville"));
        m.setEmail(rs.getString("email"));
        m.setTelephone(rs.getString("telephone"));
        m.setNumeroLicence(rs.getString("numero_licence"));
        m.setPhotoBase64(rs.getString("photo_base64"));
        return m;
    };

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        ensureOptionalColumns();
    }

    private void ensureOptionalColumns() {
        addColumnIfMissing("email", "VARCHAR(120)");
        addColumnIfMissing("photo_base64", "LONGTEXT");
    }

    private void addColumnIfMissing(String columnName, String definition) {
        String existsSql = """
            SELECT COUNT(*)
            FROM information_schema.columns
            WHERE table_schema = DATABASE()
              AND table_name = 'membres'
              AND column_name = ?
            """;
        Integer exists = jdbcTemplate.queryForObject(existsSql, Integer.class, columnName);
        if (exists == null || exists == 0) {
            jdbcTemplate.execute("ALTER TABLE membres ADD COLUMN " + columnName + " " + definition);
        }
    }

    public void insert(Member m) {
        String sql = "INSERT INTO membres (nom, prenom, age, ville, email, telephone, numero_licence, photo_base64) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, m.getNom(), m.getPrenom(), m.getAge(), m.getVille(), m.getEmail(), m.getTelephone(), m.getNumeroLicence(), m.getPhotoBase64());
    }

    public long count() {
        Long value = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM membres", Long.class);
        return value == null ? 0L : value;
    }

    public List<Member> findAll() {
        return jdbcTemplate.query("SELECT id, nom, prenom, age, ville, email, telephone, numero_licence, photo_base64 FROM membres ORDER BY id DESC", mapper);
    }

    public List<Member> searchByNomOrLicence(String query) {
        String sql = """
            SELECT id, nom, prenom, age, ville, telephone, numero_licence
                   , email, photo_base64
            FROM membres
            WHERE LOWER(nom) LIKE LOWER(?) OR LOWER(numero_licence) LIKE LOWER(?)
            ORDER BY id DESC
            """;
        String q = "%" + query + "%";
        return jdbcTemplate.query(sql, mapper, q, q);
    }

    public Optional<Member> findById(long id) {
        String sql = "SELECT id, nom, prenom, age, ville, email, telephone, numero_licence, photo_base64 FROM membres WHERE id = ?";
        List<Member> rows = jdbcTemplate.query(sql, mapper, id);
        if (rows.isEmpty()) return Optional.empty();
        return Optional.of(rows.get(0));
    }

    public boolean update(long id, Member m) {
        String sql = """
            UPDATE membres
            SET nom = ?, prenom = ?, age = ?, ville = ?, email = ?, telephone = ?, numero_licence = ?, photo_base64 = ?
            WHERE id = ?
            """;
        return jdbcTemplate.update(sql, m.getNom(), m.getPrenom(), m.getAge(), m.getVille(), m.getEmail(), m.getTelephone(), m.getNumeroLicence(), m.getPhotoBase64(), id) > 0;
    }

    public boolean delete(long id) {
        String sql = "DELETE FROM membres WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }
}
