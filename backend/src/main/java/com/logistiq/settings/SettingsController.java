package com.logistiq.settings;

import com.logistiq.exception.AppException;
import com.logistiq.organisation.Organisation;
import com.logistiq.organisation.OrganisationRepository;
import com.logistiq.security.SecurityUtils;
import com.logistiq.user.User;
import com.logistiq.user.UserRepository;
import com.logistiq.user.RoleRepository;
import com.logistiq.audit.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
public class SettingsController {
    private final UserRepository users;
    private final OrganisationRepository organisations;
    private final RoleRepository roles;
    private final AuditService audit;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    @Value("${logistiq.frontend-url}") private String frontendUrl;
    @Value("${logistiq.mail-from}") private String mailFrom;
    public record Profile(String firstName, String lastName, String email, String phone) {}
    public record OrganisationSettings(@NotBlank @Size(max=150) String name, @NotBlank @Email @Size(max=150) String email, @Size(max=40) String phone, @Size(max=300) String address, @Size(max=80) String city, @Size(max=80) String province, @NotBlank @Size(max=80) String country, @NotBlank @Pattern(regexp="[A-Z]{3}") String currency) {}
    public record UpdateProfile(@NotBlank @Size(max=80) String firstName, @NotBlank @Size(max=80) String lastName, @Size(max=40) String phone) {}
    public record Member(UUID id, String firstName, String lastName, String email, String phone, String role, boolean active) {}
    public record MemberUpdate(@NotBlank String role, boolean active) {}
    public record CreateMember(@NotBlank @Size(max=80) String firstName, @NotBlank @Size(max=80) String lastName, @NotBlank @Email @Size(max=150) String email, @NotBlank String role) {}

    @GetMapping("/profile")
    public Profile profile() { return users.findById(SecurityUtils.currentUserId()).map(u -> new Profile(u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhone())).orElseThrow(() -> AppException.unauthorized("User account not found.")); }
    @PutMapping("/profile")
    public Profile updateProfile(@Valid @RequestBody UpdateProfile req) { User u = users.findById(SecurityUtils.currentUserId()).orElseThrow(() -> AppException.unauthorized("User account not found.")); u.setFirstName(req.firstName().trim()); u.setLastName(req.lastName().trim()); u.setPhone(req.phone()); users.save(u); return profile(); }
    @GetMapping("/organisation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public OrganisationSettings organisation() { return org(); }
    @PutMapping("/organisation")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public OrganisationSettings updateOrg(@Valid @RequestBody OrganisationSettings req) { Organisation o = organisations.findById(SecurityUtils.currentOrgId()).orElseThrow(() -> AppException.notFound("Organisation", SecurityUtils.currentOrgId())); o.setName(req.name().trim()); o.setEmail(req.email().trim().toLowerCase()); o.setPhone(req.phone()); o.setAddress(req.address()); o.setCity(req.city()); o.setProvince(req.province()); o.setCountry(req.country().trim()); o.setCurrency(req.currency()); organisations.save(o); return org(); }
    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public List<Member> users() { return users.findByOrganisationId(SecurityUtils.currentOrgId(), org.springframework.data.domain.Pageable.unpaged()).getContent().stream().filter(u -> !"SUPER_ADMIN".equals(u.getRole().getName())).map(u -> new Member(u.getId(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhone(), u.getRole().getName(), u.isActive())).toList(); }
    @PostMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    @Transactional
    public Member createUser(@Valid @RequestBody CreateMember req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw AppException.conflict("An account with this email already exists.");
        if ("SUPER_ADMIN".equals(req.role())) throw AppException.forbidden("Organisation admins cannot assign the super admin role.");
        var role = roles.findByName(req.role()).orElseThrow(() -> AppException.badRequest("Unknown role."));
        var org = organisations.findById(SecurityUtils.currentOrgId()).orElseThrow(() -> AppException.notFound("Organisation", SecurityUtils.currentOrgId()));
        User created = users.saveAndFlush(User.builder().organisation(org).role(role).firstName(req.firstName().trim()).lastName(req.lastName().trim()).email(email).passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()+UUID.randomUUID())).active(true).resetToken(UUID.randomUUID().toString()).resetTokenExp(Instant.now().plus(1, ChronoUnit.HOURS)).build());
        SimpleMailMessage mail = new SimpleMailMessage(); mail.setFrom(mailFrom); mail.setTo(email); mail.setSubject("You have been invited to LOGISTIQ"); mail.setText("Your organisation invited you to LOGISTIQ. Set your password within one hour: " + frontendUrl.replaceAll("/$", "") + "/reset-password?token=" + created.getResetToken()); mailSender.send(mail);
        audit.log(org.getId(), SecurityUtils.currentUserId(), "USER_INVITED", "USER", created.getId().toString(), "Created organisation user invitation");
        return new Member(created.getId(), created.getFirstName(), created.getLastName(), created.getEmail(), created.getPhone(), role.getName(), true);
    }
    @PutMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN')")
    public Member updateUser(@PathVariable UUID id, @Valid @RequestBody MemberUpdate req) {
        UUID orgId = SecurityUtils.currentOrgId();
        User target = users.findById(id).filter(u -> orgId.equals(u.getOrganisation().getId())).orElseThrow(() -> AppException.notFound("User", id));
        if ("SUPER_ADMIN".equals(req.role())) throw AppException.forbidden("Organisation admins cannot assign the super admin role.");
        var role = roles.findByName(req.role()).orElseThrow(() -> AppException.badRequest("Unknown role."));
        if ("ADMIN".equals(target.getRole().getName()) && target.isActive() && (!req.active() || !"ADMIN".equals(req.role()))) {
            long otherActiveAdmins = users.findByOrganisationId(orgId, org.springframework.data.domain.Pageable.unpaged()).getContent().stream().filter(u -> !u.getId().equals(id) && u.isActive() && "ADMIN".equals(u.getRole().getName())).count();
            if (otherActiveAdmins == 0) throw AppException.badRequest("Keep at least one active organisation admin.");
        }
        target.setRole(role); target.setActive(req.active()); users.save(target);
        audit.log(orgId, SecurityUtils.currentUserId(), "USER_ACCESS_UPDATED", "USER", target.getId().toString(), "Updated organisation user access");
        return new Member(target.getId(), target.getFirstName(), target.getLastName(), target.getEmail(), target.getPhone(), role.getName(), target.isActive());
    }
    private OrganisationSettings org() { Organisation o = organisations.findById(SecurityUtils.currentOrgId()).orElseThrow(() -> AppException.notFound("Organisation", SecurityUtils.currentOrgId())); return new OrganisationSettings(o.getName(), o.getEmail(), o.getPhone(), o.getAddress(), o.getCity(), o.getProvince(), o.getCountry(), o.getCurrency()); }
}
