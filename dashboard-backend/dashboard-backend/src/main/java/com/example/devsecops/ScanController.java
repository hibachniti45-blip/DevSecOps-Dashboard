package com.example.devsecops;

import com.example.devsecops.ScanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scan")
@CrossOrigin("*")
public class ScanController {

    @Autowired
    private ScanService scanService;

    // =========================
    // FORTIFY API
    // =========================

    @GetMapping("/fortify")
    public String fortifyScan() {

        return scanService.runFortifyScan();
    }

    // =========================
    // NEXUS API
    // =========================

    @GetMapping("/nexus")
    public String nexusScan() {

        return scanService.runNexusScan();
    }
}