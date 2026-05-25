package com.NetworkClash.demo.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Memperbaiki baris lama di tabel players yang punya nilai NULL
 * pada kolom progress (maxLevelSysadmin, maxLevelOmega, coins, dll).
 *
 * Dijalankan SETELAH Hibernate selesai update schema, sehingga
 * kolom-kolom tersebut sudah dipastikan ada.
 */
@Component
public class DataMigrationRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DataMigrationRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            // Cek apakah kolom sudah ada (untuk keamanan)
            jdbcTemplate.execute(
                "UPDATE players SET max_level_sysadmin = 1   WHERE max_level_sysadmin IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET max_level_omega    = 1   WHERE max_level_omega    IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET coins              = 900 WHERE coins              IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET sysadmin_collection = '' WHERE sysadmin_collection IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET omega_collection    = '' WHERE omega_collection    IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET sysadmin_deck       = '' WHERE sysadmin_deck       IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE players SET omega_deck          = '' WHERE omega_deck          IS NULL"
            );
            System.out.println("[DataMigration] Berhasil memperbaiki NULL pada baris lama di tabel players.");
        } catch (Exception e) {
            // Abaikan jika kolom belum ada atau tidak ada baris lama
            System.out.println("[DataMigration] Lewati migrasi: " + e.getMessage());
        }
    }
}
