package org.example.beckend.repository;

import org.example.beckend.entity.User;
import org.example.beckend.entity.UserFile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<UserFile, Long> {
    List<UserFile> findByUser(User user);
    Optional<UserFile> findByUserAndFilename(User user, String filename);
    void deleteByUserAndFilename(User user, String filename);
}
