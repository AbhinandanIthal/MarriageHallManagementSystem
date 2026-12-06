package com.marriagehall.marriage_hall.config;

import com.marriagehall.marriage_hall.entity.Hall;
import com.marriagehall.marriage_hall.repository.HallRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Fills the Halls table once, on first start-up, so the dropdown has options.
 * Edit the list below (or the Halls table directly) to match your own venues.
 */
@Component
public class HallDataSeeder implements CommandLineRunner {

    private final HallRepository hallRepository;

    public HallDataSeeder(HallRepository hallRepository) {
        this.hallRepository = hallRepository;
    }

    @Override
    public void run(String... args) {
        if (hallRepository.count() > 0) {
            return;
        }
        hallRepository.saveAll(List.of(
                new Hall("Royal Palace Hall", 500, new BigDecimal("150000.00")),
                new Hall("Grand Sapphire Banquet", 300, new BigDecimal("95000.00")),
                new Hall("Lotus Garden Lawn", 800, new BigDecimal("220000.00")),
                new Hall("Silver Jubilee Hall", 200, new BigDecimal("65000.00")),
                new Hall("Pearl Mini Hall", 100, new BigDecimal("40000.00"))
        ));
    }
}
