package com.chandra.helpdesk;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HelpdeskController {
    private final UserRepository users;
    private final TicketRepository tickets;
    private final JwtService jwt;
    private final AiService ai;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public HelpdeskController(UserRepository users, TicketRepository tickets, JwtService jwt, AiService ai) {
        this.users = users;
        this.tickets = tickets;
        this.jwt = jwt;
        this.ai = ai;
    }

    public record Login(String username, String password) {}
    public record Question(String question) {}

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Login in) {
        if (in.username() == null || in.username().isBlank() || in.password() == null || in.password().length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username and 6+ character password needed");
        if (users.findByUsername(in.username()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
        User u = new User();
        u.username = in.username();
        u.passwordHash = encoder.encode(in.password());
        users.save(u);
        return Map.of("token", jwt.create(u.username));
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Login in) {
        User u = users.findByUsername(in.username())
                .filter(x -> in.password() != null && encoder.matches(in.password(), x.passwordHash))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password"));
        return Map.of("token", jwt.create(u.username));
    }

    @PostMapping("/tickets")
    public Ticket ask(@RequestHeader("Authorization") String auth, @RequestBody Question in) {
        String name = jwt.username(auth);
        if (in.question() == null || in.question().isBlank() || in.question().length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Question must be 1 to 1000 characters");
        Ticket t = new Ticket();
        t.studentName = name;
        t.question = in.question();
        t.answer = ai.answer(in.question());
        return tickets.save(t);
    }

    @GetMapping("/tickets")
    public List<Ticket> mine(@RequestHeader("Authorization") String auth) {
        return tickets.findByStudentName(jwt.username(auth));
    }

    @PutMapping("/tickets/{id}/close")
    public Ticket close(@RequestHeader("Authorization") String auth, @PathVariable Long id) {
        String name = jwt.username(auth);
        Ticket t = tickets.findById(id).filter(x -> x.studentName.equals(name))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        t.status = "Closed";
        return tickets.save(t);
    }
}
