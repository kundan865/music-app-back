package com.kundan.music_app.repository;

import com.kundan.music_app.entity.VerificationEmail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VerificationEmailRepository extends JpaRepository<VerificationEmail,String> {
    public VerificationEmail findByEmail(String email);
}
