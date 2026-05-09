package org.example.beckend.controller;


import lombok.RequiredArgsConstructor;
import org.example.beckend.dto.FileResponse;
import org.example.beckend.service.FileService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ListController {

    private final FileService fileService;

    @GetMapping("/list")
    public List<FileResponse> getFileList(@RequestAttribute("currentLogin") String login,
                                          @RequestParam(value = "limit", required = false) Integer limit) {
        List<FileResponse> allFiles = fileService.getUserFiles(login);

        if (limit != null && limit > 0 && limit < allFiles.size()) {
            return allFiles.subList(0, limit);
        }
        return allFiles;
    }
}