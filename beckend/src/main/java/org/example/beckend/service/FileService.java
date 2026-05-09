package org.example.beckend.service;


import lombok.RequiredArgsConstructor;
import org.example.beckend.dto.FileResponse;
import org.example.beckend.entity.User;
import org.example.beckend.entity.UserFile;
import org.example.beckend.repository.FileRepository;
import org.example.beckend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public List<FileResponse> getUserFiles(String login) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return fileRepository.findByUser(user).stream()
                .map(f -> FileResponse.builder()
                        .filename(f.getFilename())
                        .originalFilename(f.getOriginalFilename())
                        .size(f.getSize())
                        .contentType(f.getContentType())
                        .uploadDate(f.getUploadDate())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public FileResponse uploadFile(String login, MultipartFile file) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String storedFilename = fileStorageService.store(file, login);

        UserFile userFile = UserFile.builder()
                .user(user)
                .filename(storedFilename)
                .originalFilename(file.getOriginalFilename())
                .size(file.getSize())
                .contentType(file.getContentType())
                .build();

        fileRepository.save(userFile);

        return FileResponse.builder()
                .filename(storedFilename)
                .originalFilename(file.getOriginalFilename())
                .size(file.getSize())
                .contentType(file.getContentType())
                .uploadDate(userFile.getUploadDate())
                .build();
    }

    @Transactional
    public void deleteFile(String login, String filename) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("User not found"));

        fileRepository.deleteByUserAndFilename(user, filename);
        fileStorageService.delete(login, filename);
    }
}