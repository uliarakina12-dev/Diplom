package org.example.beckend.controller;

import lombok.RequiredArgsConstructor;
import org.example.beckend.dto.FileResponse;
import org.example.beckend.service.FileService;
import org.example.beckend.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final FileStorageService fileStorageService;

    @GetMapping
    public List<FileResponse> getFiles(@RequestAttribute("currentLogin") String login) {
        return fileService.getUserFiles(login);
    }

    @PostMapping
    public FileResponse upload(@RequestAttribute("currentLogin") String login,
                               @RequestParam("file") MultipartFile file) {
        return fileService.uploadFile(login, file);
    }

    @DeleteMapping("/{filename}")
    public ResponseEntity<Void> delete(@RequestAttribute("currentLogin") String login,
                                       @PathVariable String filename) {
        fileService.deleteFile(login, filename);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> download(@RequestAttribute("currentLogin") String login,
                                             @PathVariable String filename) {

        try {
            Path filePath = fileStorageService.load(login, filename);
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}