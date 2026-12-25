package com.kshrd.admsfileservice.employeemanage.config;

import com.kshrd.admsfileservice.employeemanage.model.entity.AppNotification;
import com.kshrd.admsfileservice.employeemanage.model.entity.AppUser;
import com.kshrd.admsfileservice.employeemanage.model.enums.Role;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class SampleNotifications {
    private SampleNotifications() {
    }

    public static List<AppNotification> forUser(AppUser user, Instant now) {
        Role role = user.getRole() == null ? Role.EMPLOYEE : user.getRole();
        String username = user.getUsername();
        List<Note> notes = switch (role) {
            case ADMIN -> List.of(
                    new Note("Payroll still pending", "2 payroll records are waiting to be marked paid.", false, 1),
                    new Note("Reports are ready", "This year's HR summary is available on the Reports page.", false, 4),
                    new Note("New department created", "IT department now has a manager assigned.", false, 8),
                    new Note("User account created", "Login account hr is active and linked to Sokha Chan.", true, 24),
                    new Note("Attendance correction", "A late check-in was corrected for Support.", true, 48),
                    new Note("Holiday calendar updated", "Khmer New Year (14 Apr 2026) is on the holiday list.", true, 72),
                    new Note("Settings saved", "Company name and leave entitlement are up to date.", true, 96),
                    new Note("Welcome, Admin", "You can manage users, settings, and the full company directory.", true, 144)
            );
            case HR -> List.of(
                    new Note("Leave waiting for decision", "3 pending leave requests need HR review.", false, 1),
                    new Note("Overtime queue", "4 overtime requests are still pending.", false, 3),
                    new Note("New hire in IT", "Dara Kim joined as Software Engineer.", false, 6),
                    new Note("Payroll run", "January payslips are ready to mark paid.", false, 12),
                    new Note("Announcement published", "Office closed Friday is live for all staff.", true, 24),
                    new Note("Performance reviews due", "2 team reviews still need a rating.", true, 48),
                    new Note("Document uploaded", "Employment contract was added for Sreyneang Pich.", true, 72),
                    new Note("Welcome, HR", "You can manage people, payroll, departments, and holidays.", true, 120)
            );
            case MANAGER -> List.of(
                    new Note("Leave request from your team", "Dara Kim requested annual leave 1–3 Mar.", false, 2),
                    new Note("Overtime from your team", "Rithy Sok submitted 3 hours of overtime.", false, 5),
                    new Note("Today's attendance", "Most of your reports have checked in.", false, 7),
                    new Note("Performance review reminder", "Please complete the review for Vicheka Meas.", false, 20),
                    new Note("Holiday next week", "International Women's Day is 8 March.", true, 24),
                    new Note("Payslip available", "Your January payslip is ready to download.", true, 48),
                    new Note("New announcement", "Office closed Friday — read it on Announcements.", true, 72),
                    new Note("Welcome, Manager", "You can approve leave and overtime for your direct reports.", true, 120)
            );
            case EMPLOYEE -> List.of(
                    new Note("Leave approved", "Your annual leave was approved.", false, 1),
                    new Note("Payslip is ready", "Your January payslip is available under Payroll.", false, 5),
                    new Note("Overtime approved", "Your overtime on 1 Sep was approved.", false, 9),
                    new Note("Check-in reminder", "Don't forget to check in when you start work.", false, 26),
                    new Note("Leave submitted", "Your pending leave request is waiting for a decision.", true, 48),
                    new Note("Upcoming holiday", "Khmer New Year is 14 April 2026.", true, 72),
                    new Note("New announcement", "Office closed Friday — see Announcements for details.", true, 96),
                    new Note("Welcome to Employee Hub", "Use Leaves, Attendance, and Payroll for self-service.", true, 144)
            );
        };
        List<AppNotification> items = new java.util.ArrayList<>();
        for (int i = 0; i < notes.size(); i++) {
            Note note = notes.get(i);
            items.add(AppNotification.builder()
                    .id(idFor(username, i))
                    .userId(user.getId())
                    .title(note.title())
                    .message(note.message())
                    .readFlag(note.read())
                    .createdAt(now.minus(Duration.ofHours(note.hoursAgo())))
                    .build());
        }
        return items;
    }

    public static UUID idFor(String username, int index) {
        return UUID.nameUUIDFromBytes(("notice:" + username + ":" + index).getBytes(StandardCharsets.UTF_8));
    }

    private record Note(String title, String message, boolean read, int hoursAgo) {
    }
}
