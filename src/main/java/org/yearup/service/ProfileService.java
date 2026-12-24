package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
    }

    @Transactional
    public Profile update(int userId, Profile submitted)
    {
        Profile profile = getByUserId(userId);
        profile.setFirstName(submitted.getFirstName());
        profile.setLastName(submitted.getLastName());
        profile.setEmail(submitted.getEmail());
        profile.setPhone(submitted.getPhone());
        profile.setAddress(submitted.getAddress());
        profile.setCity(submitted.getCity());
        profile.setState(submitted.getState());
        profile.setZip(submitted.getZip());
        return profile;
    }
}
