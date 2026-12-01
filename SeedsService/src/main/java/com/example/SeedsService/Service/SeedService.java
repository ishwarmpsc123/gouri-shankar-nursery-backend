package com.example.SeedsService.Service;

import com.example.SeedsService.Dtos.AddSeedDto;
import com.example.SeedsService.Repo.SeedRepo;
import com.example.SeedsService.seeds.Seeds;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SeedService {
    private final SeedRepo seedRepo;
    public SeedService(SeedRepo seedRepo) {
this.seedRepo = seedRepo;    }
    public String addSeeds(AddSeedDto addSeedDto) {
        Seeds seed=new Seeds();
        seed.setCategory(addSeedDto.getCategory());
        seed.setDescription(addSeedDto.getDescription());
        seed.setPrice(addSeedDto.getPrice());
        seed.setDiscount(addSeedDto.getDiscount());
        seed.setName(addSeedDto.getName());
        seed.setImage(addSeedDto.getImage());
        seedRepo.save(seed);
        return "Seed added successfully";
    }
    public Seeds getSeeds(Long id) {

        Optional<Seeds> seeds = seedRepo.findById(id);

        if (seeds.isPresent()) {
            return seeds.get();
        }

        return null;
    }
    public String deleteSeeds(Long id) {
        Optional<Seeds> seeds = seedRepo.findById(id);
        if (seeds.isPresent()) {
            seedRepo.deleteById(id);
        }
        return "Seed removed successfully";
    }
    public String updateSeeds(AddSeedDto addSeedDto, Long id) {
        Optional<Seeds> seeds = seedRepo.findById(id);
        if (seeds.isPresent()) {
            Seeds seed = seeds.get();
            seed.setCategory(addSeedDto.getCategory());
            seed.setDescription(addSeedDto.getDescription());
            seed.setPrice(addSeedDto.getPrice());
            seed.setDiscount(addSeedDto.getDiscount());
            seed.setName(addSeedDto.getName());
            seed.setImage(addSeedDto.getImage());
            seedRepo.save(seed);
            return "Seed updated successfully";
        }
        return "Seed not found";
    }
    public List<Seeds> getAllSeeds() {
        return seedRepo.findAll();
    }
    }

