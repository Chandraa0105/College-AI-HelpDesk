package com.chandra.helpdesk;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {
    private final UserRepository users;
    private final TicketRepository tickets;
    private final JwtService jwt;

    public FacultyController(UserRepository users, TicketRepository tickets, JwtService jwt) {
        this.users = users;
        this.tickets = tickets;
        this.jwt = jwt;
    }

    private void check(String auth) {
        boolean faculty = users.findByUsername(jwt.username(auth))
                .map(u -> "FACULTY".equals(u.role)).orElse(false);
        if (!faculty) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private Ticket find(Long id) {
        return tickets.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/tickets")
    public List<Ticket> all(@RequestHeader("Authorization") String auth) {
        check(auth);
        return tickets.findAll();
    }

    @PutMapping("/tickets/{id}/reply")
    public Ticket reply(@RequestHeader("Authorization") String auth, @PathVariable Long id,
                        @RequestBody Map<String, String> body) {
        check(auth);
        String text = body.getOrDefault("reply", "").trim();
        if (text.isEmpty() || text.length() > 2000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Ticket t = find(id);
        t.reply = text;
        return tickets.save(t);
    }

    @PutMapping("/tickets/{id}/close")
    public Ticket close(@RequestHeader("Authorization") String auth, @PathVariable Long id) {
        check(auth);
        Ticket t = find(id);
        t.status = "Closed";
        return tickets.save(t);
    }
}