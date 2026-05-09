package org.example.beckend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class FileResponse {
    private String filename;
    private String originalFilename;
    private long size;
    private String contentType;
    private LocalDateTime uploadDate;
}