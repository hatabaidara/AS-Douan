package com.asdouan.mysql;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api")
public class MemberController {

    private final MemberRepository repository;
    private final Map<String, Long> adminSessions = new ConcurrentHashMap<>();

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.password:Admin@2026}")
    private String adminPassword;

    @Value("${app.admin.session-minutes:240}")
    private long sessionMinutes;

    public MemberController(MemberRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> body) {
        String username = body.getOrDefault("username", "");
        String password = body.getOrDefault("password", "");
        if (!adminUsername.equals(username) || !adminPassword.equals(password)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Identifiants admin invalides."));
        }
        String token = UUID.randomUUID().toString();
        long expiresAt = System.currentTimeMillis() + (sessionMinutes * 60_000L);
        adminSessions.put(token, expiresAt);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/membres")
    public ResponseEntity<?> add(@RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
                                 @RequestBody Member member) {
        if (!isAdminAuthenticated(adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Connexion admin requise."));
        }
        if (member.getNom() == null || member.getNom().isBlank()
            || member.getPrenom() == null || member.getPrenom().isBlank()
            || member.getAge() == null
            || member.getVille() == null || member.getVille().isBlank()
            || member.getEmail() == null || member.getEmail().isBlank() || !member.getEmail().contains("@")
            || member.getTelephone() == null || member.getTelephone().isBlank()
            || member.getNumeroLicence() == null || member.getNumeroLicence().isBlank()
            || member.getPhotoBase64() == null || member.getPhotoBase64().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tous les champs sont obligatoires."));
        }
        repository.insert(member);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("ok", true));
    }

    @GetMapping("/membres")
    public List<Member> list(@RequestParam(value = "q", required = false) String q) {
        if (q == null || q.isBlank()) return repository.findAll();
        return repository.searchByNomOrLicence(q.trim());
    }

    @GetMapping("/membres/count")
    public Map<String, Long> count() {
        long total = repository.count();
        Map<String, Long> out = new LinkedHashMap<>();
        out.put("total", total);
        return out;
    }

    @PutMapping("/membres/{id}")
    public ResponseEntity<?> update(@RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
                                    @PathVariable long id,
                                    @RequestBody Member member) {
        if (!isAdminAuthenticated(adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Connexion admin requise."));
        }
        if (member.getNom() == null || member.getNom().isBlank()
            || member.getPrenom() == null || member.getPrenom().isBlank()
            || member.getAge() == null
            || member.getVille() == null || member.getVille().isBlank()
            || member.getEmail() == null || member.getEmail().isBlank() || !member.getEmail().contains("@")
            || member.getTelephone() == null || member.getTelephone().isBlank()
            || member.getNumeroLicence() == null || member.getNumeroLicence().isBlank()
            || member.getPhotoBase64() == null || member.getPhotoBase64().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tous les champs sont obligatoires."));
        }
        boolean ok = repository.update(id, member);
        if (!ok) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Membre introuvable."));
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @DeleteMapping("/membres/{id}")
    public ResponseEntity<?> delete(@RequestHeader(value = "X-Admin-Token", required = false) String adminToken,
                                    @PathVariable long id) {
        if (!isAdminAuthenticated(adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Connexion admin requise."));
        }
        boolean ok = repository.delete(id);
        if (!ok) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Membre introuvable."));
        }
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private boolean isAdminAuthenticated(String token) {
        if (token == null || token.isBlank()) return false;
        Long expires = adminSessions.get(token);
        if (expires == null) return false;
        if (expires < System.currentTimeMillis()) {
            adminSessions.remove(token);
            return false;
        }
        return true;
    }
}
