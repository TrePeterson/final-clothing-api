package org.yearup.controllers;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profiles;
    private final UserService users;

    public ProfileController(ProfileService profiles, UserService users)
    {
        this.profiles = profiles;
        this.users = users;
    }

    @GetMapping
    public Profile get(Principal principal)
    {
        return profiles.getByUserId(users.getIdByUsername(principal.getName()));
    }

    @PutMapping
    public Profile update(Principal principal, @Valid @RequestBody Profile profile)
    {
        return profiles.update(users.getIdByUsername(principal.getName()), profile);
    }
}
