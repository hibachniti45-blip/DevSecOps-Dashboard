package com.example.devsecops;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Service
public class ScanService {

    // =========================
    // SONATYPE NEXUS IQ SCAN
    // =========================

    public String runNexusScan() {

        StringBuilder result = new StringBuilder();

        try {

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "cmd.exe",
                    "/c",
                    "curl.exe -u SZRdPXyC:q49pecfFp9wwdXEQNvDSHKOvJgC3ySTGtkWwKNAedhAS " +
                    "https://soft-security:8070/api/v2/applications -k"
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }

            process.waitFor();

            return "NEXUS IQ API SUCCESS\n\n" + result;

        } catch (Exception e) {

            return "NEXUS IQ API FAILED : " + e.getMessage();
        }
    }

    // =========================
    // FORTIFY SSC API
    // =========================

    public String runFortifyScan() {

        StringBuilder result = new StringBuilder();

        try {

            ProcessBuilder processBuilder = new ProcessBuilder(
                    "cmd.exe",
                    "/c",
                    "curl.exe -H \"Authorization: FortifyToken ZmVkZThkOTYtYjBkOC00MjQwLThjMGQtZDllMjc0Y2E1YzA2\" " +
                    "https://soft-security.vermeg.com/ssc/api/v1/projects"
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }

            process.waitFor();

            return "FORTIFY API SUCCESS\n\n" + result;

        } catch (Exception e) {

            return "FORTIFY API FAILED : " + e.getMessage();
        }
    }
}